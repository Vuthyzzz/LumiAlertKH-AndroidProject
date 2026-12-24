package com.example.lumiBackendApi.dto;

public record ChatMessageResponse(
        Long id,
        String senderName,
        String message,
        String createdAt,
        boolean mine
) {
}
