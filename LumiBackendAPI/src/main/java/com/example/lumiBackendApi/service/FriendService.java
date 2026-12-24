package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.FriendRequestResponse;
import com.example.lumiBackendApi.dto.CreateFriendRequest;
import com.example.lumiBackendApi.dto.FriendRelationshipResponse;
import com.example.lumiBackendApi.dto.FriendResponse;
import com.example.lumiBackendApi.dto.FriendSearchResponse;
import com.example.lumiBackendApi.entity.Friendship;
import com.example.lumiBackendApi.entity.FriendshipStatus;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.FriendshipRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class FriendService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendService(FriendshipRepository friendshipRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<FriendResponse> getFriends(Long userId) {
        return friendshipRepository.findForUser(userId, FriendshipStatus.ACCEPTED)
                .stream()
                .map(friendship -> toFriendResponse(otherUser(friendship, userId)))
                .toList();
    }

    @Transactional(readOnly = true)
    public long getAcceptedFriendCount(String firebaseUid) {
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .or(() -> parseDatabaseId(firebaseUid))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return friendshipRepository.countForUser(user.getId(), FriendshipStatus.ACCEPTED);
    }

    @Transactional(readOnly = true)
    public List<FriendRequestResponse> getIncomingRequests(Long userId) {
        return friendshipRepository.findForUser(userId, FriendshipStatus.PENDING)
                .stream()
                .filter(friendship -> friendship.getRecipient().getId().equals(userId))
                .map(friendship -> new FriendRequestResponse(
                        friendship.getId(),
                        friendship.getRequester().getId(),
                        friendship.getRequester().getName(),
                        friendship.getRequester().getPhotoUrl(),
                        friendship.getCreatedAt().toString()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FriendSearchResponse> searchUsers(Long currentUserId, String contact) {
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Search by a registered email or phone number");
        }

        String normalizedContact = contact.trim();
        var match = normalizedContact.contains("@")
                ? userRepository.findByEmailIgnoreCase(normalizedContact)
                : userRepository.findByPhoneNumber(normalizedContact);

        return match
                .filter(user -> !user.getId().equals(currentUserId))
                .map(user -> List.of(new FriendSearchResponse(
                        user.getId(),
                        user.getName(),
                        user.getPhotoUrl(),
                        relationship(currentUserId, user.getId())
                )))
                .orElseGet(List::of);
    }

    @Transactional(readOnly = true)
    public FriendRelationshipResponse getRelationship(Long currentUserId, String recipientReference) {
        User recipient = userRepository.findByFirebaseUid(recipientReference)
                .or(() -> parseDatabaseId(recipientReference))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (currentUserId.equals(recipient.getId())) {
            return new FriendRelationshipResponse("SELF");
        }
        return new FriendRelationshipResponse(relationship(currentUserId, recipient.getId()));
    }

    public FriendRelationshipResponse sendRequest(Long requesterId, CreateFriendRequest request) {
        if (!request.isValidRecipient()) {
            throw new IllegalArgumentException("Provide exactly one recipient identifier");
        }
        User recipient = request.recipientId() != null
                ? userRepository.findById(request.recipientId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"))
                : userRepository.findByFirebaseUid(request.recipientFirebaseUid())
                        .or(() -> parseDatabaseId(request.recipientFirebaseUid()))
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return sendRequest(requesterId, recipient);
    }

    private FriendRelationshipResponse sendRequest(Long requesterId, User recipient) {
        Long recipientId = recipient.getId();
        if (requesterId.equals(recipientId)) {
            throw new IllegalArgumentException("You cannot add yourself as a friend");
        }

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Friendship friendship = friendshipRepository.findBetweenUsers(requesterId, recipientId)
                .orElseGet(Friendship::new);

        if (friendship.getId() != null
                && friendship.getStatus() != FriendshipStatus.DECLINED) {
            return new FriendRelationshipResponse(relationship(requesterId, recipientId));
        }

        friendship.setRequester(requester);
        friendship.setRecipient(recipient);
        friendship.setStatus(FriendshipStatus.PENDING);
        friendship.setCreatedAt(Instant.now());
        friendshipRepository.save(friendship);
        return new FriendRelationshipResponse("REQUEST_SENT");
    }

    public void decideRequest(Long recipientId, Long requestId, String decision) {
        Friendship friendship = friendshipRepository.findByIdAndRecipient_IdAndStatus(
                        requestId, recipientId, FriendshipStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        friendship.setStatus(FriendshipStatus.valueOf(decision));
        friendshipRepository.save(friendship);
    }

    private String relationship(Long currentUserId, Long otherUserId) {
        return friendshipRepository.findBetweenUsers(currentUserId, otherUserId)
                .map(friendship -> switch (friendship.getStatus()) {
                    case ACCEPTED -> "FRIENDS";
                    case PENDING -> friendship.getRequester().getId().equals(currentUserId)
                            ? "REQUEST_SENT"
                            : "REQUEST_RECEIVED";
                    case DECLINED -> "NONE";
                })
                .orElse("NONE");
    }

    private java.util.Optional<User> parseDatabaseId(String reference) {
        try {
            return userRepository.findById(Long.parseLong(reference));
        } catch (NumberFormatException exception) {
            return java.util.Optional.empty();
        }
    }

    private User otherUser(Friendship friendship, Long userId) {
        return friendship.getRequester().getId().equals(userId)
                ? friendship.getRecipient()
                : friendship.getRequester();
    }

    private FriendResponse toFriendResponse(User user) {
        return new FriendResponse(user.getId(), user.getName(), user.getPhotoUrl());
    }
}
