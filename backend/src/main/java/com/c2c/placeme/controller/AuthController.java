
package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.*;
import com.c2c.placeme.security.LoginRateLimiter;
import com.c2c.placeme.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final LoginRateLimiter loginRateLimiter;

    public AuthController(AuthService auth, LoginRateLimiter loginRateLimiter) {
        this.auth = auth;
        this.loginRateLimiter = loginRateLimiter;
    }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest r) {
        return auth.signup(r);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest r,
            HttpServletRequest request) {

        checkRateLimit(request);
        return auth.login(r);
    }

    @PostMapping("/college/signup")
    public AuthResponse collegeSignup(
            @Valid @RequestBody CollegeSignupRequest r,
            HttpServletRequest request) {

        checkRateLimit(request);
        return auth.collegeSignup(r);
    }

    @PostMapping("/college/login")
    public AuthResponse collegeLogin(
            @Valid @RequestBody LoginRequest r,
            HttpServletRequest request) {

        checkRateLimit(request);
        return auth.collegeLogin(r);
    }

    private void checkRateLimit(HttpServletRequest request) {
        if (!loginRateLimiter.allowed(request.getRemoteAddr())) {
            throw new IllegalArgumentException(
                    "Too many requests - try again later."
            );
        }
    }
}
