package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.*;
import com.c2c.placeme.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest r) { return auth.signup(r); }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) { return auth.login(r); }

    @PostMapping("/college/signup")
    public AuthResponse collegeSignup(@Valid @RequestBody CollegeSignupRequest r) { return auth.collegeSignup(r); }

    @PostMapping("/college/login")
    public AuthResponse collegeLogin(@Valid @RequestBody LoginRequest r) { return auth.collegeLogin(r); }
}
