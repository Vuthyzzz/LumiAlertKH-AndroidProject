package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.entity.DeviceToken;
import com.example.lumiBackendApi.repository.DeviceTokenRepository;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.AndroidConfig;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Service
public class FcmPushService {

    private static final Logger log = LoggerFactory.getLogger(FcmPushService.class);

    private final DeviceTokenRepository deviceTokenRepository;
    private final String serviceAccountPath;
    private final String projectId;
    private FirebaseMessaging firebaseMessaging;

    public FcmPushService(
            DeviceTokenRepository deviceTokenRepository,
            @Value("${firebase.admin.service-account:}") String serviceAccountPath,
            @Value("${firebase.project-id:}") String projectId
    ) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.serviceAccountPath = serviceAccountPath;
        this.projectId = projectId;
    }

    @PostConstruct
    void initialize() {
        if (serviceAccountPath.isBlank()) {
            log.warn("FCM push is disabled; configure firebase.admin.service-account to enable delivery");
            return;
        }

        try (FileInputStream credentials = new FileInputStream(serviceAccountPath)) {
            FirebaseOptions.Builder options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(credentials));
            if (!projectId.isBlank()) {
                options.setProjectId(projectId);
            }
            FirebaseApp app = FirebaseApp.getApps().stream()
                    .filter(existing -> FirebaseApp.DEFAULT_APP_NAME.equals(existing.getName()))
                    .findFirst()
                    .orElseGet(() -> FirebaseApp.initializeApp(options.build()));
            firebaseMessaging = FirebaseMessaging.getInstance(app);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not initialize Firebase Admin SDK for FCM", exception);
        }
    }

    public void sendToUser(
            String userId,
            Long notificationId,
            String type,
            String title,
            String body,
            String reportId
    ) {
        if (firebaseMessaging == null) {
            return;
        }

        List<DeviceToken> tokens = deviceTokenRepository.findByUserId(userId);
        for (DeviceToken deviceToken : tokens) {
            Message.Builder message = Message.builder()
                    .setToken(deviceToken.getToken())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .build())
                    .putData("notificationId", notificationId.toString())
                    .putData("type", type)
                    .putData("title", title)
                    .putData("body", body);
            if (reportId != null) {
                message.putData("reportId", reportId);
            }

            try {
                firebaseMessaging.send(message.build());
            } catch (FirebaseMessagingException exception) {
                if (exception.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED) {
                    deviceTokenRepository.delete(deviceToken);
                } else {
                    log.warn("Failed to deliver FCM notification {} to user {}: {}",
                            notificationId, userId, exception.getMessage());
                }
            }
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliverAfterCommit(NotificationCreatedEvent event) {
        sendToUser(
                event.recipientId(),
                event.notificationId(),
                event.type(),
                event.title(),
                event.message(),
                event.reportId()
        );
    }

    public void registerToken(String userId, String token) {
        DeviceToken deviceToken = deviceTokenRepository.findByToken(token)
                .orElseGet(DeviceToken::new);
        deviceToken.setUserId(userId);
        deviceToken.setToken(token);
        deviceToken.setUpdatedAt(Instant.now());
        deviceTokenRepository.save(deviceToken);
    }

    public void unregisterToken(String userId, String token) {
        deviceTokenRepository.deleteByTokenAndUserId(token, userId);
    }
}
