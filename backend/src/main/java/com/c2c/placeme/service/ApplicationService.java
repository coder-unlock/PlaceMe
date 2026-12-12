package com.c2c.placeme.service;

import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.ApplicationRepository;
import com.c2c.placeme.repository.JobRepository;
import com.c2c.placeme.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository apps;
    private final JobRepository jobs;
    private final EligibilityChecker eligibilityChecker;
    private final Notifier notifier;
    private final UserRepository users;
    private final NotificationService notifications;

    public ApplicationService(ApplicationRepository apps,
                              JobRepository jobs,
                              EligibilityChecker eligibilityChecker,
                              Notifier notifier,
                              UserRepository users,
                              NotificationService notifications) {
        this.apps = apps;
        this.jobs = jobs;
        this.eligibilityChecker = eligibilityChecker;
        this.notifier = notifier;
        this.users = users;
        this.notifications = notifications;
    }

    public Application apply(User student, Long jobId) {
        if (apps.existsByStudentIdAndJobId(student.getId(), jobId))
            throw new IllegalArgumentException("Already applied");
        Job job = jobs.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        if (!eligibilityChecker.canApply(student, job)) {
            throw new IllegalArgumentException("Eligibility checker not allowed");
        }
        Application savedApps = apps.save(Application.builder().student(student).job(job).build());

        notifier.send(student.getEmail(), "Applied to +" + jobId, "We have received your application");
        users.findByRoleIn(List.of(User.Role.RECRUITER, User.Role.ADMIN)).forEach(r ->
                notifications.notify(r,
                        student.getFullName() + " applied for " + job.getTitle() + " at " + job.getCompany(),
                        "/jobs/" + job.getId() + "/applicants"));

        return savedApps;
    }

    public List<Application> mine(User student) { return apps.findByStudentId(student.getId()); }

    public List<Application> forJob(Long jobId) { return apps.findByJobId(jobId); }
}
