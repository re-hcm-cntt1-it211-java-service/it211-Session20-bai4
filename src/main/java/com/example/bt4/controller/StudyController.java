package com.example.bt4.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt4.dto.CertificateResult;
import com.example.bt4.dto.ProgressDto;
import com.example.bt4.service.StudyService;

@RestController
@RequestMapping("/api/elearning/study")
@RequiredArgsConstructor
public class StudyController {
    private final StudyService studyService;

    @GetMapping("/my-progress")
    public ProgressDto myProgress() {
        return studyService.myProgress();
    }

    @PostMapping("/{courseId}/claim-certificate")
    public CertificateResult claimCertificate(@PathVariable Long courseId) {
        return studyService.claimCertificate(courseId);
    }
}
