package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.UserRole;

public record HazardReviewResponse(
        Long id,
        String action,
        String message,
        String actorName,
        UserRole actorRole,
        String createdAt
) {
}

