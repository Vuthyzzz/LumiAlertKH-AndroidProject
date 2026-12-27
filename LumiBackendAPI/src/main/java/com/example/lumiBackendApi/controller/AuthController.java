package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.AuthLoginRequest;
import com.example.lumiBackendApi.dto.AuthResponse;
import com.example.lumiBackendApi.dto.ProfileUpdateRequest;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Exchange a Firebase ID token for the app profile (role comes from the DB).
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthLoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request.idToken(), request.phoneNumber())
        );
    }

    // Current profile for the bearer token; also picks up role changes.
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(HttpServletRequest request) {
        AuthUser authUser = Authorization.require(request);
        return ResponseEntity.ok(authService.profile(authUser.id()));
    }

    @PutMapping("/me")
    public ResponseEntity<AuthResponse> updateMe(
            HttpServletRequest request,
            @Valid @RequestBody ProfileUpdateRequest body) {
        AuthUser authUser = Authorization.require(request);
        return ResponseEntity.ok(authService.updateProfile(authUser.id(), body));
    }
}
