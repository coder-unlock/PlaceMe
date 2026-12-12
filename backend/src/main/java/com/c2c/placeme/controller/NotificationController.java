package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.NotificationDto;
import com.c2c.placeme.model.User;
import com.c2c.placeme.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
    public List<NotificationDto> list(@AuthenticationPrincipal User me) {
        return notifications.list(me).stream().map(NotificationDto::from).toList();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal User me) {
        return Map.of("count", notifications.unreadCount(me));
    }

    @PutMapping("/{id}/read")
    public NotificationDto markRead(@AuthenticationPrincipal User me, @PathVariable Long id) {
        return NotificationDto.from(notifications.markRead(me, id));
    }

    @PutMapping("/read-all")
    public void markAllRead(@AuthenticationPrincipal User me) {
        notifications.markAllRead(me);
    }
}
