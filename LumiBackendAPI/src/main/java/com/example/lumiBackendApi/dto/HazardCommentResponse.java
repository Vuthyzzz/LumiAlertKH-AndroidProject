package com.example.lumiBackendApi.dto;

public record HazardCommentResponse(
        Long id,
        String authorName,
        String content,
        String createdAt
) {
}
