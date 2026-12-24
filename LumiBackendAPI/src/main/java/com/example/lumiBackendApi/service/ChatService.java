package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.ChatMessageRequest;
import com.example.lumiBackendApi.dto.ChatMessageResponse;
import com.example.lumiBackendApi.dto.UnreadChatConversationResponse;
import com.example.lumiBackendApi.entity.ChatMessage;
import com.example.lumiBackendApi.entity.FriendshipStatus;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.ChatMessageRepository;
import com.example.lumiBackendApi.repository.FriendshipRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            FriendshipRepository friendshipRepository,
            UserRepository userRepository
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    public List<ChatMessageResponse> getMessages(Long userId, Long friendId) {
        requireFriendship(userId, friendId);
        chatMessageRepository.markConversationRead(userId, friendId, Instant.now());
        return chatMessageRepository.findConversation(userId, friendId)
                .stream()
                .map(message -> toResponse(message, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return chatMessageRepository.countUnreadForUser(userId);
    }

    @Transactional(readOnly = true)
    public List<UnreadChatConversationResponse> unreadByConversation(Long userId) {
        return chatMessageRepository.countUnreadBySenderForUser(userId);
    }

    public ChatMessageResponse sendMessage(Long userId, Long friendId, ChatMessageRequest request) {
        requireFriendship(userId, friendId);
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User recipient = userRepository.findById(friendId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend not found"));

        ChatMessage message = new ChatMessage();
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setMessage(request.message().trim());
        message.setCreatedAt(Instant.now());
        return toResponse(chatMessageRepository.save(message), userId);
    }

    private void requireFriendship(Long userId, Long friendId) {
        if (userId.equals(friendId)
                || !friendshipRepository.existsBetweenUsersWithStatus(
                userId, friendId, FriendshipStatus.ACCEPTED)) {
            throw new ForbiddenException("Chat is available only between accepted friends");
        }
    }

    private ChatMessageResponse toResponse(ChatMessage message, Long currentUserId) {
        return new ChatMessageResponse(
                message.getId(),
                message.getSender().getName(),
                message.getMessage(),
                message.getCreatedAt().toString(),
                message.getSender().getId().equals(currentUserId)
        );
    }
}
