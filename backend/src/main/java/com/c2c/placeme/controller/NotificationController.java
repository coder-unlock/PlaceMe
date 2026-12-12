package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.NotificationDto;
import com.c2c.placeme.dto.Dtos.UnreadCountResponse;
import com.c2c.placeme.model.User;
import com.c2c.placeme.service.NotificationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    public List<NotificationDto> list(@AuthenticationPrincipal User me) {
        return notifications.listForStudent(me);
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasRole('STUDENT')")
    public UnreadCountResponse unreadCount(@AuthenticationPrincipal User me) {
        return new UnreadCountResponse(notifications.unreadCount(me));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("hasRole('STUDENT')")
    public NotificationDto markRead(@AuthenticationPrincipal User me, @PathVariable Long id) {
        return notifications.markRead(me, id);
    }

    @PutMapping("/read-all")
    @PreAuthorize("hasRole('STUDENT')")
    public Map<String, Integer> markAllRead(@AuthenticationPrincipal User me) {
        return Map.of("updated", notifications.markAllRead(me));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public SseEmitter stream(@AuthenticationPrincipal User me, HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return notifications.subscribe(me);
    }
}
