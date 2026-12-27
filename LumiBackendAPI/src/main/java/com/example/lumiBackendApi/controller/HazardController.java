package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.HazardRequest;
import com.example.lumiBackendApi.dto.HazardReviewRequest;
import com.example.lumiBackendApi.dto.HazardReviewResponse;
import com.example.lumiBackendApi.dto.HazardResponse;
import com.example.lumiBackendApi.dto.VerificationRequest;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.service.HazardService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hazards")
public class HazardController {

    private final HazardService hazardService;

    public HazardController(HazardService hazardService) {
        this.hazardService = hazardService;
    }

    // LIST ALL REPORTS (newest first)
    @GetMapping
    public ResponseEntity<List<HazardResponse>> getAllHazards() {
        return ResponseEntity.ok(hazardService.getAllHazards());
    }

    // GET ONE REPORT
    @GetMapping("/{id}")
    public ResponseEntity<HazardResponse> getHazardById(@PathVariable Long id) {
        return ResponseEntity.ok(hazardService.getHazardById(id));
    }

    // SUBMIT A NEW REPORT
    @PostMapping
    public ResponseEntity<HazardResponse> createHazard(
            HttpServletRequest httpRequest,
            @Valid @RequestBody HazardRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(hazardService.createHazard(request, Authorization.require(httpRequest)));
    }

    // COMMUNITY CONFIRMATION / REJECTION
    @PostMapping("/{id}/verifications")
    public ResponseEntity<HazardResponse> submitVerification(
            HttpServletRequest httpRequest,
            @PathVariable Long id,
            @Valid @RequestBody VerificationRequest request) {

        return ResponseEntity.ok(
                hazardService.submitVerification(id, request, Authorization.require(httpRequest))
        );
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<HazardReviewResponse>> getReviewHistory(
            HttpServletRequest request,
            @PathVariable Long id) {
        return ResponseEntity.ok(hazardService.getReviewHistory(id, Authorization.require(request)));
    }

    // Staff action with role-checked transition and immutable audit entry.
    @PostMapping("/{id}/reviews")
    public ResponseEntity<HazardResponse> submitReviewAction(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody HazardReviewRequest body) {

        return ResponseEntity.ok(
                hazardService.submitReviewAction(id, body, Authorization.requireStaff(request))
        );
    }
}
