package com.c2c.placeme.dto;

import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public class Dtos {

    public record SignupRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @NotBlank String password,
            User.Role role) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record AuthResponse(String token, String fullName, User.Role role) {}

    public record JobRequest(
            @NotBlank String title,
            @NotBlank String company,
            String description,
            String skills,
            Double minCgpa,
            Integer ctcLakhs) {}

    public record ApplyRequest(Long jobId) {}

    public record StudentSummary(Long id, String fullName, String email, User.Role role) {
        public static StudentSummary from(User u) {
            return new StudentSummary(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
        }
    }

    public record JobSummary(Long id, String title, String company) {
        public static JobSummary from(Job j) {
            return new JobSummary(j.getId(), j.getTitle(), j.getCompany());
        }
    }

    public record ApplicationDto(
            Long id,
            StudentSummary student,
            JobSummary job,
            Application.Status status,
            Instant appliedAt) {
        public static ApplicationDto from(Application a) {
            return new ApplicationDto(
                    a.getId(),
                    StudentSummary.from(a.getStudent()),
                    JobSummary.from(a.getJob()),
                    a.getStatus(),
                    a.getAppliedAt());
        }
    }

    public record CollegeSignupRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String password) {}

    public record StudentPlacementDto(Long id, String fullName, String email, boolean placed, List<String> companies) {}

    public record CompanySummary(String company, long openRoles, Integer maxCtcLakhs) {}

    public record CollegeOverviewDto(String collegeName, List<StudentPlacementDto> students, List<CompanySummary> companies) {}

    public record DashboardDto(Long id, String name, String email, User.Role role, String collegeName) {}
}
