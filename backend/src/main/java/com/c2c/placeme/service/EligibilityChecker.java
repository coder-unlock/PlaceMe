package com.c2c.placeme.service;

import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import org.springframework.stereotype.Component;

@Component
public class EligibilityChecker {

    public boolean canApply(User student, Job job) {
        // placeholder : write you own logic
        return job.getMinCgpa() == null || true;
    }
}
