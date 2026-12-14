package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos.DashboardDto;
import com.c2c.placeme.model.College;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final UserRepository users;

    public DashboardController(UserRepository users) { this.users = users; }

    @GetMapping
    @Transactional(readOnly = true)
    public DashboardDto me(@AuthenticationPrincipal Object principal) {
        if (principal instanceof College c) {
            return new DashboardDto(c.getId(), c.getName(), c.getEmail(), User.Role.COLLEGE, null);
        }
        User u = users.findById(((User) principal).getId()).orElseThrow();
        String collegeName = u.getCollege() != null ? u.getCollege().getName() : null;
        return new DashboardDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), collegeName);
    }
}
