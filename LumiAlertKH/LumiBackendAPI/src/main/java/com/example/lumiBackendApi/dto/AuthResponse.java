package com.example.lumiBackendApi.dto;

/**
 * Profile returned to the app after a successful Firebase login.
 * The role here is authoritative — the app only displays it.
 */
public record AuthResponse(
        String id,
        String name,
        String email,
        String phoneNumber,
        String role,
        String photoUrl
) {
}
