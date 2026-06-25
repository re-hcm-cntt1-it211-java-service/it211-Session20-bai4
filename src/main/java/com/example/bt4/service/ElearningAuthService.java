package com.example.bt4.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt4.dto.AuthResponse;
import com.example.bt4.dto.LoginRequest;
import com.example.bt4.dto.MessageResponse;
import com.example.bt4.dto.RefreshTokenRequest;
import com.example.bt4.entity.Student;
import com.example.bt4.entity.StudentToken;
import com.example.bt4.repository.StudentRepository;
import com.example.bt4.repository.StudentTokenRepository;
import com.example.bt4.security.JwtService;

@Service
@RequiredArgsConstructor
public class ElearningAuthService {
    private final AuthenticationManager authenticationManager;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Sai email hoặc mật khẩu");
        }
        Student student = studentRepository.findByEmail(request.email()).orElseThrow();
        revokeAll(student);
        StudentToken token = studentTokenRepository.save(StudentToken.builder()
                .tokenString("pending")
                .revoked(false)
                .expired(false)
                .student(student)
                .createdAt(LocalDateTime.now())
                .build());
        String accessToken = jwtService.generateAccessToken(student, token.getId());
        String refreshToken = jwtService.generateRefreshToken(student, token.getId());
        token.setTokenString(refreshToken);
        studentTokenRepository.save(token);
        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String email = jwtService.extractUsername(request.refreshToken());
        Long sessionId = jwtService.extractSessionId(request.refreshToken());
        Student student = studentRepository.findByEmail(email).orElseThrow();
        StudentToken token = studentTokenRepository.findById(sessionId)
                .filter(item -> !item.isRevoked() && !item.isExpired())
                .filter(item -> item.getTokenString().equals(request.refreshToken()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không hợp lệ"));
        if (!jwtService.isTokenValid(request.refreshToken(), student)) {
            token.setExpired(true);
            studentTokenRepository.save(token);
            throw new IllegalArgumentException("Refresh Token đã hết hạn");
        }
        String accessToken = jwtService.generateAccessToken(student, token.getId());
        return new AuthResponse(accessToken, request.refreshToken(), "Cấp mới Access Token thành công");
    }

    public MessageResponse logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Student student = studentRepository.findByEmail(authentication.getName()).orElseThrow();
            revokeAll(student);
        }
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }

    private void revokeAll(Student student) {
        List<StudentToken> tokens = studentTokenRepository.findAllByStudentIdAndRevokedFalseAndExpiredFalse(student.getId());
        tokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });
        studentTokenRepository.saveAll(tokens);
    }
}
