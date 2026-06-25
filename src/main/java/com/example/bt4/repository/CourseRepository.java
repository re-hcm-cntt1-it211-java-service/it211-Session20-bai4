package com.example.bt4.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt4.entity.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
}
