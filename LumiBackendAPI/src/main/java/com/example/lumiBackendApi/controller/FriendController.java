package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.CreateFriendRequest;
import com.example.lumiBackendApi.dto.FriendRequestDecision;
import com.example.lumiBackendApi.dto.FriendRequestResponse;
import com.example.lumiBackendApi.dto.FriendRelationshipResponse;
import com.example.lumiBackendApi.dto.FriendResponse;
import com.example.lumiBackendApi.dto.FriendSearchResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.FriendService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendService friendService;

    public FriendController(FriendService friendService) {
        this.friendService = friendService;
    }

    @GetMapping
    public ResponseEntity<List<FriendResponse>> getFriends(HttpServletRequest request) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(friendService.getFriends(user.id()));
    }

    @GetMapping("/public/{firebaseUid}/count")
    public ResponseEntity<Long> getPublicFriendCount(
            HttpServletRequest request,
            @PathVariable String firebaseUid
    ) {
        Authorization.require(request);
        return ResponseEntity.ok(friendService.getAcceptedFriendCount(firebaseUid));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendRequestResponse>> getIncomingRequests(HttpServletRequest request) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(friendService.getIncomingRequests(user.id()));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FriendSearchResponse>> searchUsers(
            HttpServletRequest request,
            @RequestParam String contact
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(friendService.searchUsers(user.id(), contact));
    }

    @GetMapping("/relationship/{recipientReference}")
    public ResponseEntity<FriendRelationshipResponse> getRelationship(
            HttpServletRequest request,
            @PathVariable String recipientReference
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(friendService.getRelationship(user.id(), recipientReference));
    }

    @PostMapping("/requests")
    public ResponseEntity<FriendRelationshipResponse> sendRequest(
            HttpServletRequest request,
            @Valid @RequestBody CreateFriendRequest body
    ) {
        AuthUser user = Authorization.require(request);
        return ResponseEntity.ok(friendService.sendRequest(user.id(), body));
    }

    @PatchMapping("/requests/{id}")
    public ResponseEntity<Void> decideRequest(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody FriendRequestDecision body
    ) {
        AuthUser user = Authorization.require(request);
        friendService.decideRequest(user.id(), id, body.decision());
        return ResponseEntity.noContent().build();
    }
}
