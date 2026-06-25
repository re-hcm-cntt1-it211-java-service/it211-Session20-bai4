package com.example.bt4;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bt4.entity.Course;
import com.example.bt4.entity.Enrollment;
import com.example.bt4.entity.Student;
import com.example.bt4.repository.CourseRepository;
import com.example.bt4.repository.EnrollmentRepository;
import com.example.bt4.repository.StudentRepository;

@SpringBootApplication
@EnableFeignClients
public class Bt4Application {
    public static void main(String[] args) {
        SpringApplication.run(Bt4Application.class, args);
    }

    @Bean
    CommandLineRunner seedData(StudentRepository studentRepository,
                               CourseRepository courseRepository,
                               EnrollmentRepository enrollmentRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (studentRepository.count() == 0) {
                Student student1 = studentRepository.save(Student.builder()
                        .email("student1@example.com")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Nguyễn Văn Học")
                        .active(true)
                        .build());
                Student student2 = studentRepository.save(Student.builder()
                        .email("student2@example.com")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Trần Thị Thực Hành")
                        .active(true)
                        .build());

                Course course1 = courseRepository.save(Course.builder().title("Kỹ năng giao tiếp chuyên nghiệp").totalLessons(10).build());
                Course course2 = courseRepository.save(Course.builder().title("Quản lý thời gian").totalLessons(8).build());
                Course course3 = courseRepository.save(Course.builder().title("Tư duy phản biện").totalLessons(12).build());

                enrollmentRepository.saveAll(List.of(
                        Enrollment.builder().student(student1).course(course1).lessonsCompleted(10).enrolledDate(LocalDate.now().minusDays(30)).build(),
                        Enrollment.builder().student(student1).course(course2).lessonsCompleted(5).enrolledDate(LocalDate.now().minusDays(14)).build(),
                        Enrollment.builder().student(student1).course(course3).lessonsCompleted(12).enrolledDate(LocalDate.now().minusDays(20)).build(),
                        Enrollment.builder().student(student2).course(course2).lessonsCompleted(8).enrolledDate(LocalDate.now().minusDays(18)).build()
                ));
            }
        };
    }
}
