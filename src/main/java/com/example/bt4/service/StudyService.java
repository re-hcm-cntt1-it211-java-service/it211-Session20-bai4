package com.example.bt4.service;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt4.client.CertificateClient;
import com.example.bt4.dto.CertificateRequest;
import com.example.bt4.dto.CertificateResponse;
import com.example.bt4.dto.CertificateResult;
import com.example.bt4.dto.ProgressDto;
import com.example.bt4.entity.Enrollment;
import com.example.bt4.entity.Student;
import com.example.bt4.exception.CourseNotCompletedException;
import com.example.bt4.repository.EnrollmentRepository;
import com.example.bt4.repository.StudentRepository;

@Service
@RequiredArgsConstructor
public class StudyService {
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateClient certificateClient;

    public ProgressDto myProgress() {
        Student student = currentStudent();
        List<Enrollment> enrollments = enrollmentRepository.findAllByStudentId(student.getId());
        List<Enrollment> completed = enrollments.stream()
                .filter(enrollment -> enrollment.getLessonsCompleted() >= enrollment.getCourse().getTotalLessons())
                .toList();
        int totalCompletedLessons = enrollments.stream()
                .map(Enrollment::getLessonsCompleted)
                .reduce(0, Integer::sum);
        List<String> graduatedCourses = completed.stream()
                .map(enrollment -> enrollment.getCourse().getTitle())
                .toList();
        return new ProgressDto(totalCompletedLessons, graduatedCourses);
    }

    public CertificateResult claimCertificate(Long courseId) {
        Student student = currentStudent();
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học đã đăng ký"));
        if (enrollment.getLessonsCompleted() < enrollment.getCourse().getTotalLessons()) {
            throw new CourseNotCompletedException("Sinh viên chưa hoàn thành 100% khóa học");
        }
        CertificateResponse response = certificateClient.issueCertificate(new CertificateRequest(student.getFullName(), enrollment.getCourse().getTitle()));
        return new CertificateResult("Nhận chứng chỉ thành công", response.certificateUrl());
    }

    private Student currentStudent() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return studentRepository.findByEmail(email).orElseThrow();
    }
}
