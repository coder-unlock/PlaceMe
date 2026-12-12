package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.JobRequest;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.repository.JobRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobs;
    private final NotificationService notifications;

    public JobService(JobRepository jobs, NotificationService notifications) {
        this.jobs = jobs;
        this.notifications = notifications;
    }

    public List<Job> list() {
        return jobs.findAll(Sort.by(Sort.Direction.DESC, "postedAt", "id"));
    }

    public Job get(Long id) {
        return jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    @Transactional
    public Job create(JobRequest r) {
        Job j = Job.builder()
                .title(r.title()).company(r.company())
                .description(r.description()).skills(r.skills())
                .minCgpa(r.minCgpa()).ctcLakhs(r.ctcLakhs())
                .build();
        Job saved = jobs.save(j);
        notifications.notifyStudentsOnJobPosted(saved);
        return saved;
    }
}
