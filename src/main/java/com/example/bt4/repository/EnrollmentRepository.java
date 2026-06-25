package com.example.bt4.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt4.entity.Enrollment;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = "course")
    List<Enrollment> findAllByStudentId(Long studentId);

    @EntityGraph(attributePaths = "course")
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
}
