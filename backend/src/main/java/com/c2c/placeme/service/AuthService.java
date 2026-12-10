package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.*;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.UserRepository;
import com.c2c.placeme.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthResponse signup(SignupRequest r) {
        if (users.existsByEmail(r.email()))
            throw new IllegalArgumentException("Email already registered");
        User u = User.builder()
                .fullName(r.fullName())
                .email(r.email())
                .passwordHash(encoder.encode(r.password()))
                .role(r.role() == null ? User.Role.STUDENT : r.role())
                .build();
        users.save(u);
        return new AuthResponse(jwt.issue(u.getEmail(), u.getRole().name()),
                                u.getFullName(), u.getRole());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!encoder.matches(r.password(), u.getPasswordHash()))
            throw new IllegalArgumentException("Invalid credentials");
        return new AuthResponse(jwt.issue(u.getEmail(), u.getRole().name()),
                                u.getFullName(), u.getRole());
    }
}
