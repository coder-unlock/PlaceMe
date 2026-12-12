package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.*;
import com.c2c.placeme.model.College;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.CollegeRepository;
import com.c2c.placeme.repository.UserRepository;
import com.c2c.placeme.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final CollegeRepository colleges;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, CollegeRepository colleges, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.colleges = colleges; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthResponse signup(SignupRequest r) {
        if (r.role() == User.Role.COLLEGE)
            throw new IllegalArgumentException("Use college signup");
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

    public AuthResponse collegeSignup(CollegeSignupRequest r) {
        if (colleges.existsByEmail(r.email()) || users.existsByEmail(r.email()))
            throw new IllegalArgumentException("Email already registered");
        College c = colleges.save(College.builder()
                .name(r.name())
                .email(r.email())
                .passwordHash(encoder.encode(r.password()))
                .build());
        return new AuthResponse(jwt.issue(c.getEmail(), User.Role.COLLEGE.name()),
                                c.getName(), User.Role.COLLEGE);
    }

    public AuthResponse collegeLogin(LoginRequest r) {
        College c = colleges.findByEmail(r.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!encoder.matches(r.password(), c.getPasswordHash()))
            throw new IllegalArgumentException("Invalid credentials");
        return new AuthResponse(jwt.issue(c.getEmail(), User.Role.COLLEGE.name()),
                                c.getName(), User.Role.COLLEGE);
    }
}
