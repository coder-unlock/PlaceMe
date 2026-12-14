package com.c2c.placeme.repository;

import com.c2c.placeme.model.College;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CollegeRepository extends JpaRepository<College, Long> {
    Optional<College> findByEmail(String email);
    boolean existsByEmail(String email);
}
