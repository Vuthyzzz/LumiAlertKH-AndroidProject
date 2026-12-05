package com.example.lumiBackendApi.dto;

/**
 * JSON shape of one notification returned to the Android app.
 */
public record NotificationResponse(
        Long id,
        String type,
        String title,
        String message,
        String reportId,
        String reportTitle,
        boolean read,
        String createdAt
) {
}
