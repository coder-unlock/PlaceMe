package com.c2c.placeme.repository;

import com.c2c.placeme.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentId(Long studentId);
    List<Application> findByJobId(Long jobId);
    List<Application> findByStatus(Application.Status status);
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
}
