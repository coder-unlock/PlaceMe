package com.c2c.placeme.service;

import org.springframework.stereotype.Component;

@Component("email")
public class EmailNotifier implements Notifier{
    @Override
    public void send(String toEmail, String subject, String body) {
        System.out.println("Sending email to " + toEmail);
    }
}
