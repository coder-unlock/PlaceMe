package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.JobRequest;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobs;

    public JobService(JobRepository jobs) { this.jobs = jobs; }

    public List<Job> list() { return jobs.findAll(); }

    public Job get(Long id) {
        return jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    public Job create(JobRequest r) {
        Job j = Job.builder()
                .title(r.title()).company(r.company())
                .description(r.description()).skills(r.skills())
                .minCgpa(r.minCgpa()).ctcLakhs(r.ctcLakhs())
                .deadline(r.deadline())
                .status(Job.Status.OPEN)
                .build();
        return jobs.save(j);
    }

    public Job updateStatus(Long id, Job.Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        Job j = get(id);
        j.setStatus(status);
        return jobs.save(j);
    }
}
