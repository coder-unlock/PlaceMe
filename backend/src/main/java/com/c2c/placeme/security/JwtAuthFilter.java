package com.c2c.placeme.security;

import com.c2c.placeme.repository.CollegeRepository;
import com.c2c.placeme.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserRepository users;
    private final CollegeRepository colleges;

    public JwtAuthFilter(JwtService jwt, UserRepository users, CollegeRepository colleges) {
        this.jwt = jwt;
        this.users = users;
        this.colleges = colleges;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                String email = jwt.parseEmail(auth.substring(7));
                users.findByEmail(email).ifPresentOrElse(u -> {
                    var token = new UsernamePasswordAuthenticationToken(
                            u, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
                    SecurityContextHolder.getContext().setAuthentication(token);
                }, () -> colleges.findByEmail(email).ifPresent(c -> {
                    var token = new UsernamePasswordAuthenticationToken(
                            c, null,
                            List.of(new SimpleGrantedAuthority("ROLE_COLLEGE")));
                    SecurityContextHolder.getContext().setAuthentication(token);
                }));
            } catch (Exception ignored) { /* invalid token -> anonymous */ }
        }
        chain.doFilter(req, res);
    }
}
