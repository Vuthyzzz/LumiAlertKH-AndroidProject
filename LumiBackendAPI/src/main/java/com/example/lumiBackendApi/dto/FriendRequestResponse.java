package com.example.lumiBackendApi.dto;

public record FriendRequestResponse(
        Long id,
        Long requesterId,
        String requesterName,
        String requesterPhotoUrl,
        String createdAt
) {
}
