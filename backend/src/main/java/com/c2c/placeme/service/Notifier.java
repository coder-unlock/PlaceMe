package com.c2c.placeme.service;

public interface Notifier {
    void send(String toEmail, String subject, String body);
}
