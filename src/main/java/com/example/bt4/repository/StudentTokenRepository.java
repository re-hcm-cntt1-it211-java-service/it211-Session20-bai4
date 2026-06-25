package com.example.bt4.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt4.entity.StudentToken;

@Repository
public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    List<StudentToken> findAllByStudentIdAndRevokedFalseAndExpiredFalse(Long studentId);
}
