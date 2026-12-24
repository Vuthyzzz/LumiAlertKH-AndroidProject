package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.ChatMessageRequest;
import com.example.lumiBackendApi.dto.ChatMessageResponse;
import com.example.lumiBackendApi.dto.UnreadChatConversationResponse;
import com.example.lumiBackendApi.dto.UnreadChatCountResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadChatCountResponse> unreadCount(HttpServletRequest request) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(new UnreadChatCountResponse(chatService.unreadCount(user.id())));
    }

    @GetMapping("/unread-by-conversation")
    public ResponseEntity<List<UnreadChatConversationResponse>> unreadByConversation(
            HttpServletRequest request
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(chatService.unreadByConversation(user.id()));
    }

    @GetMapping("/{friendId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            HttpServletRequest request,
            @PathVariable Long friendId
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(chatService.getMessages(user.id(), friendId));
    }

    @PostMapping("/{friendId}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            HttpServletRequest request,
            @PathVariable Long friendId,
            @Valid @RequestBody ChatMessageRequest body
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(chatService.sendMessage(user.id(), friendId, body));
    }
}
