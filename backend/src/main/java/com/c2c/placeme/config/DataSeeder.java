package com.c2c.placeme.config;

import com.c2c.placeme.model.Application;
import com.c2c.placeme.model.College;
import com.c2c.placeme.model.Job;
import com.c2c.placeme.model.User;
import com.c2c.placeme.repository.ApplicationRepository;
import com.c2c.placeme.repository.CollegeRepository;
import com.c2c.placeme.repository.JobRepository;
import com.c2c.placeme.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(UserRepository users, CollegeRepository colleges, JobRepository jobs,
                           ApplicationRepository apps, PasswordEncoder enc) {
        return args -> {
            if (colleges.count() == 0) {
                colleges.save(College.builder().name("C2C Institute").email("college@c2c.io")
                        .passwordHash(enc.encode("pass1234")).build());
            }
            if (users.count() > 0) return;
            College college = colleges.findAll().get(0);
            users.save(User.builder().fullName("Admin").email("admin@c2c.io")
                    .passwordHash(enc.encode("admin123")).role(User.Role.ADMIN).build());
            users.save(User.builder().fullName("Priya Student").email("priya@c2c.io")
                    .passwordHash(enc.encode("pass1234")).role(User.Role.STUDENT).college(college).build());
            User rahul = users.save(User.builder().fullName("Rahul Student").email("rahul@c2c.io")
                    .passwordHash(enc.encode("pass1234")).role(User.Role.STUDENT).college(college).build());
            users.save(User.builder().fullName("Infosys HR").email("hr@infy.com")
                    .passwordHash(enc.encode("pass1234")).role(User.Role.RECRUITER).build());
            users.save(User.builder()
                            .fullName("Ajay Mentor")
                            .email("mentor@c2c.in")
                            .passwordHash(enc.encode("pass1234"))
                            .role(User.Role.MENTOR)
                    .build());

            Job infy = jobs.save(Job.builder().title("SDE-1 Backend").company("Infosys")
                    .description("Spring Boot microservices")
                    .skills("java,spring,sql").minCgpa(7.0).ctcLakhs(6).build());
            jobs.save(Job.builder().title("Frontend Engineer").company("ZS Associates")
                    .description("React, TypeScript")
                    .skills("react,typescript,css").minCgpa(7.5).ctcLakhs(9).build());
            jobs.save(Job.builder().title("Data Engineer").company("Deloitte")
                    .description("Python + SQL + Spark")
                    .skills("python,sql,spark").minCgpa(8.0).ctcLakhs(10).build());

            apps.save(Application.builder().student(rahul).job(infy).status(Application.Status.OFFERED).build());
        };
    }
}
