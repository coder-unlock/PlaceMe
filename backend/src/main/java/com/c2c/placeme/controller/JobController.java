package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.JobRequest;
import com.c2c.placeme.dto.Dtos.JobStatusRequest;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.service.JobService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService jobs;
    public JobController(JobService jobs) { this.jobs = jobs; }

    @GetMapping
    public List<Job> list() { return jobs.list(); }

    @GetMapping("/{id}")
    public Job get(@PathVariable Long id) { return jobs.get(id); }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public Job create(@Valid @RequestBody JobRequest r) { return jobs.create(r); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public Job updateStatus(@PathVariable Long id, @RequestBody JobStatusRequest r) {
        return jobs.updateStatus(id, r.status());
    }
}
