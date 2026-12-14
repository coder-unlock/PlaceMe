package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final ApplicationRepository applicationRepository;

    public StudentService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Dtos.StudentProfileDto getStudentProfile(User me) {
        long appCount = applicationRepository.findByStudentId(me.getId()).size();
        return new Dtos.StudentProfileDto(me.getId(), me.getFullName(), me.getEmail(), appCount);
    }
}
