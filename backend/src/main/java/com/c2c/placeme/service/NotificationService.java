package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.NotificationDto;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.Notification;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.NotificationRepository;
import com.c2c.placeme.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private static final long SSE_TIMEOUT_MS = 30 * 60 * 1000L;

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final Map<Long, CopyOnWriteArrayList<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    @Transactional
    public void notifyStudentsOnJobPosted(Job job) {
        List<User> students = users.findByRole(User.Role.STUDENT);
        if (students.isEmpty()) return;

        String title = "New Job: " + job.getTitle();
        String message = buildJobMessage(job);
        Instant now = Instant.now();

        List<Notification> batch = students.stream()
                .map(student -> Notification.builder()
                        .recipient(student)
                        .job(job)
                        .title(title)
                        .message(message)
                        .createdAt(now)
                        .build())
                .toList();

        List<Notification> saved = notifications.saveAll(batch);
        List<Map.Entry<Long, NotificationDto>> outbound = new ArrayList<>(saved.size());
        for (Notification n : saved) {
            outbound.add(Map.entry(n.getRecipient().getId(), NotificationDto.from(n)));
        }

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    dispatchAll(outbound);
                }
            });
        } else {
            dispatchAll(outbound);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listForStudent(User student) {
        return notifications.findTop50ByRecipientIdOrderByCreatedAtDescIdDesc(student.getId())
                .stream()
                .map(NotificationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(User student) {
        return notifications.countByRecipientIdAndReadFalse(student.getId());
    }

    @Transactional
    public NotificationDto markRead(User student, Long notificationId) {
        Notification n = notifications.findByIdAndRecipientId(notificationId, student.getId())
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.isRead()) {
            n.setRead(true);
            n = notifications.save(n);
        }
        return NotificationDto.from(n);
    }

    @Transactional
    public int markAllRead(User student) {
        return notifications.markAllReadByRecipientId(student.getId());
    }

    public SseEmitter subscribe(User student) {
        Long studentId = student.getId();
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        CopyOnWriteArrayList<SseEmitter> list =
                emitters.computeIfAbsent(studentId, id -> new CopyOnWriteArrayList<>());
        list.add(emitter);

        Runnable cleanup = () -> removeEmitter(studentId, emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(() -> {
            cleanup.run();
            emitter.complete();
        });
        emitter.onError(e -> cleanup.run());

        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            cleanup.run();
        }
        return emitter;
    }

    private void dispatchAll(List<Map.Entry<Long, NotificationDto>> outbound) {
        for (Map.Entry<Long, NotificationDto> entry : outbound) {
            sendToStudent(entry.getKey(), entry.getValue());
        }
    }

    private void sendToStudent(Long studentId, NotificationDto dto) {
        CopyOnWriteArrayList<SseEmitter> list = emitters.get(studentId);
        if (list == null || list.isEmpty()) return;

        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event()
                        .name("job-notification")
                        .id(String.valueOf(dto.id()))
                        .data(dto));
            } catch (IOException | IllegalStateException e) {
                removeEmitter(studentId, emitter);
            }
        }
    }

    private void removeEmitter(Long studentId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> list = emitters.get(studentId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) {
                emitters.remove(studentId, list);
            }
        }
    }

    private String buildJobMessage(Job job) {
        StringBuilder sb = new StringBuilder();
        sb.append(job.getCompany()).append(" posted ").append(job.getTitle());
        if (job.getCtcLakhs() != null) {
            sb.append(" · CTC ₹").append(job.getCtcLakhs()).append("L");
        }
        if (job.getMinCgpa() != null) {
            sb.append(" · Min CGPA ").append(job.getMinCgpa());
        }
        return sb.toString();
    }
}
