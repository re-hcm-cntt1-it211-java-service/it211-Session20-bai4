package com.example.bt4.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt4.dto.CertificateRequest;
import com.example.bt4.dto.CertificateResponse;

@RestController
@RequestMapping("/mock/certificates")
public class MockCertificateController {
    @PostMapping
    public CertificateResponse issueCertificate(@RequestBody CertificateRequest request) {
        String slug = request.studentName().toLowerCase().replace(" ", "-") + "-" + request.courseTitle().toLowerCase().replace(" ", "-");
        return new CertificateResponse("http://localhost:8084/mock/certificates/" + slug + ".pdf");
    }
}
