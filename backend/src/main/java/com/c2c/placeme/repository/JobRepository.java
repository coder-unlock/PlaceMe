package com.c2c.placeme.repository;

import com.c2c.placeme.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCompanyIgnoreCase(String company);
    List<Job> findByMinCgpaLessThanEqual(Double cgpa);
}
