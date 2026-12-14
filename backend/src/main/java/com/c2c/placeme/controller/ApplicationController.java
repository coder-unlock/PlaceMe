package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.ApplicationDto;
import com.c2c.placeme.dto.Dtos.ApplyRequest;
import com.c2c.placeme.model.User;
import com.c2c.placeme.service.ApplicationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService apps;
    public ApplicationController(ApplicationService apps) { this.apps = apps; }

    private final Map<String, ApplicationDto> idempotencyCache = new ConcurrentHashMap<>();

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ApplicationDto apply(@AuthenticationPrincipal User me,
                                @RequestBody ApplyRequest r,
                                @RequestHeader(value = "Idempotency-key", required = false) String idempotencyKey) {
        if (idempotencyKey != null && idempotencyCache.containsKey(idempotencyKey))
            return idempotencyCache.get(idempotencyKey);
        ApplicationDto app = ApplicationDto.from(apps.apply(me, r.jobId()));
        if (idempotencyKey != null) {
            idempotencyCache.put(idempotencyKey, app);
        }

        return app;
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<ApplicationDto> mine(@AuthenticationPrincipal User me) {
        return apps.mine(me).stream().map(ApplicationDto::from).toList();
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public List<ApplicationDto> forJob(@PathVariable Long jobId) {
        return apps.forJob(jobId).stream().map(ApplicationDto::from).toList();
    }
}
