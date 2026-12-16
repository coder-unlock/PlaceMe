package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.JobAskResponse;
import com.c2c.placeme.dto.Dtos.JobRequest;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobs;
    private final JobRagService ragService;

    public JobService(JobRepository jobs, JobRagService ragService) {
        this.jobs = jobs;
        this.ragService = ragService;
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
        ragService.indexJobSafely(saved);
        return saved;
    }

    public JobAskResponse ask(Long id, String question) {
        Job job = get(id);
        return ragService.askQuestion(job, question);
    }
}
