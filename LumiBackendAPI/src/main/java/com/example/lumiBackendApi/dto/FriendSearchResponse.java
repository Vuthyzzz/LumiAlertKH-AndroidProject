package com.example.lumiBackendApi.dto;

public record FriendSearchResponse(
        Long id,
        String name,
        String photoUrl,
        String relationship
) {
}
