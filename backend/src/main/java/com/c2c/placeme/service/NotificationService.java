package com.c2c.placeme.service;

import com.c2c.placeme.model.Notification;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public void notify(User recipient, String message, String link) {
        notifications.save(Notification.builder()
                .recipient(recipient)
                .message(message)
                .link(link)
                .build());
    }

    public List<Notification> list(User user) {
        return notifications.findByRecipientIdOrderByCreatedAtDesc(user.getId());
    }

    public long unreadCount(User user) {
        return notifications.countByRecipientIdAndReadFalse(user.getId());
    }

    public Notification markRead(User user, Long id) {
        Notification n = notifications.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.getRecipient().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Not allowed");
        }
        n.setRead(true);
        return notifications.save(n);
    }

    public void markAllRead(User user) {
        List<Notification> unread = notifications.findByRecipientIdAndReadFalse(user.getId());
        unread.forEach(n -> n.setRead(true));
        notifications.saveAll(unread);
    }
}
