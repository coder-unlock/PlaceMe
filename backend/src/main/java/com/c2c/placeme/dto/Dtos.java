package com.c2c.placeme.dto;

import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.Notification;
import com.c2c.placeme.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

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

    public record NotificationDto(
            Long id,
            Long jobId,
            String jobTitle,
            String company,
            String title,
            String message,
            boolean read,
            Instant createdAt) {
        public static NotificationDto from(Notification n) {
            Job job = n.getJob();
            return new NotificationDto(
                    n.getId(),
                    job != null ? job.getId() : null,
                    job != null ? job.getTitle() : null,
                    job != null ? job.getCompany() : null,
                    n.getTitle(),
                    n.getMessage(),
                    n.isRead(),
                    n.getCreatedAt());
        }
    }

    public record UnreadCountResponse(long unreadCount) {}
}
