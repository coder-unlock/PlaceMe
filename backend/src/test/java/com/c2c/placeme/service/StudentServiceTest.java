package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos;
import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.ApplicationRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

public class StudentServiceTest {

    @Test
    void profileCoutsApplication() {
        ApplicationRepository applicationRepository = Mockito.mock(ApplicationRepository.class);
        Mockito.when(applicationRepository.findByStudentId(Mockito.any()))
                .thenReturn(List.of(mockApplication(), mockApplication()));

        StudentService studentService = new StudentService(applicationRepository);

        User me = User.builder().id(1L).fullName("Priya").email("priya@c2c.io").build();
        Dtos.StudentProfileDto studentProfiles = studentService.getStudentProfile(me);

        Assertions.assertThat(studentProfiles.fullName()).isEqualTo("Priya");
        Assertions.assertThat(studentProfiles.appCount()).isEqualTo(2);
    }

    private Application mockApplication() {
        return Application.builder().build();
    }
}
