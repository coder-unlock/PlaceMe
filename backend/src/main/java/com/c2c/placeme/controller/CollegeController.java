package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.*;
import com.c2c.placeme.model.*;
import com.c2c.placeme.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/college")
@PreAuthorize("hasRole('COLLEGE')")
public class CollegeController {
    private final UserRepository users;
    private final ApplicationRepository apps;
    private final JobRepository jobs;

    public CollegeController(UserRepository users, ApplicationRepository apps, JobRepository jobs) {
        this.users = users; this.apps = apps; this.jobs = jobs;
    }

    @GetMapping("/overview")
    @Transactional(readOnly = true)
    public CollegeOverviewDto overview(@AuthenticationPrincipal College college) {
        Map<Long, List<String>> offeredByStudent = apps.findByStatus(Application.Status.OFFERED).stream()
                .collect(Collectors.groupingBy(a -> a.getStudent().getId(),
                        Collectors.mapping(a -> a.getJob().getCompany(), Collectors.collectingAndThen(
                                Collectors.toList(), list -> list.stream().distinct().toList()))));

        List<StudentPlacementDto> students = users.findByRole(User.Role.STUDENT).stream()
                .filter(s -> s.getCollege() == null || s.getCollege().getId().equals(college.getId()))
                .map(s -> {
                    List<String> companies = offeredByStudent.getOrDefault(s.getId(), List.of());
                    return new StudentPlacementDto(s.getId(), s.getFullName(), s.getEmail(), !companies.isEmpty(), companies);
                })
                .toList();

        List<CompanySummary> companies = jobs.findAll().stream()
                .collect(Collectors.groupingBy(Job::getCompany, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> new CompanySummary(e.getKey(), e.getValue().size(),
                        e.getValue().stream().map(Job::getCtcLakhs).filter(Objects::nonNull).max(Integer::compareTo).orElse(null)))
                .toList();

        return new CollegeOverviewDto(college.getName(), students, companies);
    }
}
