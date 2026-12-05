package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.DeviceTokenRequest;
import com.example.lumiBackendApi.dto.NotificationResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.FcmPushService;
import com.example.lumiBackendApi.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final FcmPushService fcmPushService;

    public NotificationController(
            NotificationService notificationService,
            FcmPushService fcmPushService
    ) {
        this.notificationService = notificationService;
        this.fcmPushService = fcmPushService;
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

    @PostMapping("/device-token")
    public ResponseEntity<Void> registerDeviceToken(
            HttpServletRequest request,
            @Valid @RequestBody DeviceTokenRequest tokenRequest
    ) {
        AuthUser authUser = Authorization.require(request);
        fcmPushService.registerToken(String.valueOf(authUser.id()), tokenRequest.token());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/device-token")
    public ResponseEntity<Void> unregisterDeviceToken(
            HttpServletRequest request,
            @Valid @RequestBody DeviceTokenRequest tokenRequest
    ) {
        AuthUser authUser = Authorization.require(request);
        fcmPushService.unregisterToken(String.valueOf(authUser.id()), tokenRequest.token());
        return ResponseEntity.noContent().build();
    }
}
