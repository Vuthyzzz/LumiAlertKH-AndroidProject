package com.example.lumiBackendApi;

import com.example.lumiBackendApi.dto.ChatMessageRequest;
import com.example.lumiBackendApi.dto.CreateHazardCommentRequest;
import com.example.lumiBackendApi.dto.CreateFriendRequest;
import com.example.lumiBackendApi.entity.DeviceToken;
import com.example.lumiBackendApi.entity.HazardCategory;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.Notification;
import com.example.lumiBackendApi.entity.NotificationType;
import com.example.lumiBackendApi.entity.Severity;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.repository.ChatMessageRepository;
import com.example.lumiBackendApi.repository.DeviceTokenRepository;
import com.example.lumiBackendApi.repository.FriendshipRepository;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import com.example.lumiBackendApi.repository.NotificationRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.service.ChatService;
import com.example.lumiBackendApi.service.FriendService;
import com.example.lumiBackendApi.service.HazardEngagementService;
import com.example.lumiBackendApi.service.UserDataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.Instant;

@SpringBootTest
@Transactional
class FriendChatWorkflowTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private HazardReportRepository hazardReportRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private FriendService friendService;

    @Autowired
    private HazardEngagementService hazardEngagementService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserDataService userDataService;

    @Test
    void usersCanChatOnlyAfterFriendRequestIsAccepted() {
        User sender = userRepository.save(new User("Sender", "sender-workflow@test.example", null));
        sender.setFirebaseUid("firebase-sender-workflow");
        userRepository.save(sender);
        User recipient = new User("Recipient", "recipient-workflow@test.example", null);
        recipient.setFirebaseUid("firebase-recipient-workflow");
        userRepository.save(recipient);

        assertEquals(0, friendService.getAcceptedFriendCount(recipient.getFirebaseUid()));
        assertEquals("NONE", friendService.getRelationship(
                sender.getId(), recipient.getFirebaseUid()).relationship());
        assertThrows(ForbiddenException.class, () -> chatService.getMessages(sender.getId(), recipient.getId()));

        var firstRequest = friendService.sendRequest(
                sender.getId(), new CreateFriendRequest(recipient.getId(), null));
        assertEquals("REQUEST_SENT", firstRequest.relationship());
        assertEquals("REQUEST_SENT", friendService.getRelationship(
                sender.getId(), recipient.getFirebaseUid()).relationship());
        assertEquals("REQUEST_RECEIVED", friendService.getRelationship(
                recipient.getId(), sender.getFirebaseUid()).relationship());
        assertEquals("REQUEST_SENT", friendService.sendRequest(
                sender.getId(), new CreateFriendRequest(null, recipient.getFirebaseUid())).relationship());
        var requests = friendService.getIncomingRequests(recipient.getId());
        assertEquals(1, requests.size());
        assertEquals(sender.getId(), requests.getFirst().requesterId());
        assertTrue(friendService.getFriends(sender.getId()).isEmpty());

        friendService.decideRequest(recipient.getId(), requests.getFirst().id(), "ACCEPTED");
        assertEquals("FRIENDS", friendService.getRelationship(
                sender.getId(), recipient.getFirebaseUid()).relationship());
        assertEquals(1, friendService.getFriends(sender.getId()).size());
        assertEquals(1, friendService.getAcceptedFriendCount(recipient.getFirebaseUid()));
        assertEquals(1, friendService.getAcceptedFriendCount(recipient.getId().toString()));

        var sent = chatService.sendMessage(sender.getId(), recipient.getId(), new ChatMessageRequest("Hello"));
        assertEquals(1, chatService.unreadCount(recipient.getId()));
        assertEquals(0, chatService.unreadCount(sender.getId()));
        assertEquals(sender.getId(), chatService.unreadByConversation(recipient.getId())
                .getFirst().friendId());
        var received = chatService.getMessages(recipient.getId(), sender.getId());

        assertTrue(sent.mine());
        assertEquals(1, received.size());
        assertEquals(0, chatService.unreadCount(recipient.getId()));
        assertTrue(chatService.unreadByConversation(recipient.getId()).isEmpty());
        assertFalse(received.getFirst().mine());
        assertEquals("Hello", received.getFirst().message());
    }

    @Test
    void userClearRemovesFriendshipAndMessages() {
        User sender = new User("Sender", "sender-clear@test.example", null);
        sender.setFirebaseUid("firebase-clear");
        userRepository.save(sender);
        User recipient = userRepository.save(new User("Recipient", "recipient-clear@test.example", null));
        friendService.sendRequest(sender.getId(), new CreateFriendRequest(recipient.getId(), null));
        var request = friendService.getIncomingRequests(recipient.getId()).getFirst();
        friendService.decideRequest(recipient.getId(), request.id(), "ACCEPTED");
        chatService.sendMessage(sender.getId(), recipient.getId(), new ChatMessageRequest("Remove me"));

        String databaseUserId = sender.getId().toString();
        Notification notification = new Notification();
        notification.setRecipientId(databaseUserId);
        notification.setType(NotificationType.STATUS_CHANGED);
        notification.setTitle("Test");
        notification.setMessage("Test notification");
        notification.setCreatedAt(Instant.now());
        notificationRepository.save(notification);

        DeviceToken deviceToken = new DeviceToken();
        deviceToken.setUserId(databaseUserId);
        deviceToken.setToken("test-device-token");
        deviceToken.setUpdatedAt(Instant.now());
        deviceTokenRepository.save(deviceToken);

        HazardReport report = new HazardReport();
        report.setTitle("Shared report");
        report.setDescription("Keep this report");
        report.setCategory(HazardCategory.FLOOD);
        report.setSeverity(Severity.MEDIUM);
        report.setLatitude(11.5);
        report.setLongitude(104.9);
        report.setAddress("Test address");
        report.setReporterId(sender.getFirebaseUid());
        report.setReporterName(sender.getName());
        report.setCreatedAt(Instant.now());
        report.setUpdatedAt(Instant.now());
        HazardReport savedReport = hazardReportRepository.save(report);

        assertEquals(1, chatMessageRepository.count());
        assertEquals(1, friendshipRepository.count());

        userDataService.clearUserData(sender.getId(), sender.getFirebaseUid());

        assertEquals(0, chatMessageRepository.count());
        assertEquals(0, friendshipRepository.count());
        assertTrue(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(databaseUserId).isEmpty());
        assertTrue(deviceTokenRepository.findByUserId(databaseUserId).isEmpty());
        var anonymizedReport = hazardReportRepository.findById(savedReport.getId()).orElseThrow();
        assertEquals("anon", anonymizedReport.getReporterId());
        assertEquals("Anonymous Reporter", anonymizedReport.getReporterName());
        assertTrue(friendService.getFriends(recipient.getId()).isEmpty());
        assertThrows(ForbiddenException.class, () -> chatService.getMessages(recipient.getId(), sender.getId()));
    }

    @Test
    void hazardLikesAreIdempotentAndUserClearRemovesLikesAndComments() {
        User reporter = userRepository.save(new User("Reporter", "reporter-engagement@test.example", null));
        User member = new User("Member", "member-engagement@test.example", null);
        member.setFirebaseUid("firebase-member-engagement");
        userRepository.save(member);

        HazardReport report = new HazardReport();
        report.setTitle("Engagement report");
        report.setDescription("Report for likes and comments");
        report.setCategory(HazardCategory.FLOOD);
        report.setSeverity(Severity.MEDIUM);
        report.setLatitude(11.5);
        report.setLongitude(104.9);
        report.setAddress("Test address");
        report.setReporterId(reporter.getId().toString());
        report.setReporterName(reporter.getName());
        report.setCreatedAt(Instant.now());
        report.setUpdatedAt(Instant.now());
        HazardReport savedReport = hazardReportRepository.save(report);

        var firstLike = hazardEngagementService.like(savedReport.getId(), member.getId());
        assertTrue(firstLike.liked());
        assertEquals(1, firstLike.likesCount());
        assertEquals(1, hazardEngagementService.like(savedReport.getId(), member.getId()).likesCount());

        var comment = hazardEngagementService.addComment(
                savedReport.getId(),
                member.getId(),
                new CreateHazardCommentRequest("Thanks for reporting this.")
        );
        assertEquals("Member", comment.authorName());
        assertEquals(1, hazardEngagementService.getEngagement(savedReport.getId(), reporter.getId()).commentsCount());

        userDataService.clearUserData(member.getId(), member.getFirebaseUid());

        var afterClear = hazardEngagementService.getEngagement(savedReport.getId(), reporter.getId());
        assertEquals(0, afterClear.likesCount());
        assertEquals(0, afterClear.commentsCount());
        assertTrue(hazardEngagementService.getComments(savedReport.getId()).isEmpty());
    }
}
