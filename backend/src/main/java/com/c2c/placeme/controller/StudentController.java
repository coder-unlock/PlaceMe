package com.c2c.placeme.controller;

import com.c2c.placeme.dto.Dtos;
import com.c2c.placeme.model.User;
import com.c2c.placeme.service.StudentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public Dtos.StudentProfileDto getMyInfo(@AuthenticationPrincipal User me) {
        return studentService.getStudentProfile(me);
    }
}
