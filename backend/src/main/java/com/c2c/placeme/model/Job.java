package com.c2c.placeme.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "jobs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String company;

    @Column(length = 2000)
    private String description;

    private String skills;      // CSV e.g. "java,spring,sql"
    private Double minCgpa;
    private Integer ctcLakhs;

    @Builder.Default
    private Instant postedAt = Instant.now();
}
