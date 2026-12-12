package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.JobRequest;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.JobRepository;
import com.c2c.placeme.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobs;
    private final UserRepository users;
    private final NotificationService notifications;

    public JobService(JobRepository jobs, UserRepository users, NotificationService notifications) {
        this.jobs = jobs;
        this.users = users;
        this.notifications = notifications;
    }

    public List<Job> list() { return jobs.findAll(); }

    public Job get(Long id) {
        return jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    public Job create(JobRequest r) {
        Job j = Job.builder()
                .title(r.title()).company(r.company())
                .description(r.description()).skills(r.skills())
                .minCgpa(r.minCgpa()).ctcLakhs(r.ctcLakhs())
                .build();
        Job saved = jobs.save(j);
        users.findByRole(User.Role.STUDENT).forEach(s ->
                notifications.notify(s, "New job posted: " + saved.getTitle() + " at " + saved.getCompany(), "/jobs"));
        return saved;
    }
}
