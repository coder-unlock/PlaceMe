package com.c2c.placeme.service;

import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.ApplicationRepository;
import com.c2c.placeme.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository apps;
    private final JobRepository jobs;

    public ApplicationService(ApplicationRepository apps, JobRepository jobs) {
        this.apps = apps; this.jobs = jobs;
    }

    public Application apply(User student, Long jobId) {
        if (apps.existsByStudentIdAndJobId(student.getId(), jobId))
            throw new IllegalArgumentException("Already applied");
        Job job = jobs.findById(jobId).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        Application a = Application.builder().student(student).job(job).build();
        return apps.save(a);
    }

    public List<Application> mine(User student) { return apps.findByStudentId(student.getId()); }

    public List<Application> forJob(Long jobId) { return apps.findByJobId(jobId); }
}
