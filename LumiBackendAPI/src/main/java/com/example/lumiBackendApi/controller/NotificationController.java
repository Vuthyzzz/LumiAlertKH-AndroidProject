package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.NotificationResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // MY NOTIFICATIONS (newest first)
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(HttpServletRequest request) {
        AuthUser authUser = Authorization.require(request);
        return ResponseEntity.ok(
                notificationService.getNotificationsFor(String.valueOf(authUser.id()))
        );
    }

    // UNREAD BADGE COUNT
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(HttpServletRequest request) {
        AuthUser authUser = Authorization.require(request);
        return ResponseEntity.ok(Map.of(
                "unread", notificationService.unreadCount(String.valueOf(authUser.id()))
        ));
    }

    // MARK ONE AS READ
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markRead(HttpServletRequest request, @PathVariable Long id) {
        AuthUser authUser = Authorization.require(request);
        notificationService.markRead(id, String.valueOf(authUser.id()));
        return ResponseEntity.noContent().build();
    }

    // MARK ALL AS READ
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllRead(HttpServletRequest request) {
        AuthUser authUser = Authorization.require(request);
        notificationService.markAllRead(String.valueOf(authUser.id()));
        return ResponseEntity.noContent().build();
    }
}
