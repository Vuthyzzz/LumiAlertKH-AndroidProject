package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.EmailOtpRequest;
import com.example.lumiBackendApi.dto.EmailOtpVerifyRequest;
import com.example.lumiBackendApi.service.EmailOtpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@RestController
@RequestMapping("/api/otp/email")
public class EmailOtpController {

    private final EmailOtpService otpService;

    public EmailOtpController(EmailOtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> send(
            @Valid @RequestBody EmailOtpRequest request,
            HttpServletRequest httpRequest) {
        otpService.send(request.email(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(Map.of("message", "Verification code sent"));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Boolean>> verify(
            @Valid @RequestBody EmailOtpVerifyRequest request,
            HttpServletRequest httpRequest) {
        boolean valid = otpService.verify(request.email(), request.code(), httpRequest.getRemoteAddr());
        return valid
                ? ResponseEntity.ok(Map.of("verified", true))
                : ResponseEntity.badRequest().body(Map.of("verified", false));
    }
}

