package com.example.lumiBackendApi.service;

import jakarta.persistence.EntityManager;
import com.example.lumiBackendApi.repository.ChatMessageRepository;
import com.example.lumiBackendApi.repository.DeviceTokenRepository;
import com.example.lumiBackendApi.repository.FriendshipRepository;
import com.example.lumiBackendApi.repository.HazardCommentRepository;
import com.example.lumiBackendApi.repository.HazardLikeRepository;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import com.example.lumiBackendApi.repository.HazardVerificationRepository;
import com.example.lumiBackendApi.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserDataService {

    private final ChatMessageRepository chatMessageRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final FriendshipRepository friendshipRepository;
    private final HazardCommentRepository hazardCommentRepository;
    private final HazardLikeRepository hazardLikeRepository;
    private final HazardVerificationRepository hazardVerificationRepository;
    private final HazardReportRepository hazardReportRepository;
    private final NotificationRepository notificationRepository;
    private final EntityManager entityManager;

    public UserDataService(
            ChatMessageRepository chatMessageRepository,
            DeviceTokenRepository deviceTokenRepository,
            FriendshipRepository friendshipRepository,
            HazardCommentRepository hazardCommentRepository,
            HazardLikeRepository hazardLikeRepository,
            HazardVerificationRepository hazardVerificationRepository,
            HazardReportRepository hazardReportRepository,
            NotificationRepository notificationRepository,
            EntityManager entityManager
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.friendshipRepository = friendshipRepository;
        this.hazardCommentRepository = hazardCommentRepository;
        this.hazardLikeRepository = hazardLikeRepository;
        this.hazardVerificationRepository = hazardVerificationRepository;
        this.hazardReportRepository = hazardReportRepository;
        this.notificationRepository = notificationRepository;
        this.entityManager = entityManager;
    }

    public void clearUserData(Long userId, String firebaseUid) {
        String databaseId = String.valueOf(userId);
        chatMessageRepository.deleteForUser(userId);
        friendshipRepository.deleteForUser(userId);
        hazardCommentRepository.deleteForUser(userId);
        hazardLikeRepository.deleteForUser(userId);
        hazardVerificationRepository.deleteByUser_Id(userId);
        notificationRepository.deleteByRecipientId(databaseId);
        deviceTokenRepository.deleteByUserId(databaseId);
        hazardReportRepository.anonymizeReporter(List.of(databaseId, firebaseUid));
        entityManager.clear();
    }
}
