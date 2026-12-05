package com.example.lumiBackendApi.service;

public record NotificationCreatedEvent(
        String recipientId,
        Long notificationId,
        String type,
        String title,
        String message,
        String reportId
) {
}
