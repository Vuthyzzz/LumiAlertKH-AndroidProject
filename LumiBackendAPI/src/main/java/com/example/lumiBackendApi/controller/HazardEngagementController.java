package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.CreateHazardCommentRequest;
import com.example.lumiBackendApi.dto.HazardCommentResponse;
import com.example.lumiBackendApi.dto.HazardEngagementResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.HazardEngagementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hazards/{reportId}")
public class HazardEngagementController {

    private final HazardEngagementService engagementService;

    public HazardEngagementController(HazardEngagementService engagementService) {
        this.engagementService = engagementService;
    }

    @GetMapping("/engagement")
    public ResponseEntity<HazardEngagementResponse> getEngagement(
            HttpServletRequest request,
            @PathVariable Long reportId
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(engagementService.getEngagement(reportId, user.id()));
    }

    @PutMapping("/likes")
    public ResponseEntity<HazardEngagementResponse> like(
            HttpServletRequest request,
            @PathVariable Long reportId
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(engagementService.like(reportId, user.id()));
    }

    @DeleteMapping("/likes")
    public ResponseEntity<HazardEngagementResponse> unlike(
            HttpServletRequest request,
            @PathVariable Long reportId
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(engagementService.unlike(reportId, user.id()));
    }

    @GetMapping("/comments")
    public ResponseEntity<List<HazardCommentResponse>> getComments(
            HttpServletRequest request,
            @PathVariable Long reportId
    ) {
        Authorization.require(request);
        return ResponseEntity.ok(engagementService.getComments(reportId));
    }

    @PostMapping("/comments")
    public ResponseEntity<HazardCommentResponse> addComment(
            HttpServletRequest request,
            @PathVariable Long reportId,
            @Valid @RequestBody CreateHazardCommentRequest body
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(engagementService.addComment(reportId, user.id(), body));
    }
}
