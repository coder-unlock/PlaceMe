package com.c2c.placeme.security;

import org.springframework.stereotype.Component;

import java.awt.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX = 5;
    private static final Duration WINDOW = Duration.ofSeconds(60);

    private final Map<String, WindowPeriod> ips = new ConcurrentHashMap<>();

    public boolean allowed(String ip) {
        Instant now = Instant.now();
        WindowPeriod w = ips.compute(ip, (k, v) -> {

            if (v == null || now.isAfter(v.expiry)) return new WindowPeriod(now.plus(WINDOW), 1);
            v.count++;
            return v;
        });
        return w.count <= MAX;
    }

    private static class WindowPeriod {
        Instant expiry;
        int count;

        WindowPeriod(Instant e, int c) {
            expiry = e;
            c = count;
        }
    }
}
