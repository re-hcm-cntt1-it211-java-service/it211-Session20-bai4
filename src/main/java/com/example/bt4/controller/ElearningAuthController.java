package com.example.bt4.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt4.dto.AuthResponse;
import com.example.bt4.dto.LoginRequest;
import com.example.bt4.dto.MessageResponse;
import com.example.bt4.dto.RefreshTokenRequest;
import com.example.bt4.service.ElearningAuthService;

@RestController
@RequestMapping("/api/elearning/auth")
@RequiredArgsConstructor
public class ElearningAuthController {
    private final ElearningAuthService elearningAuthService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return elearningAuthService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return elearningAuthService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        return elearningAuthService.logout();
    }
}
