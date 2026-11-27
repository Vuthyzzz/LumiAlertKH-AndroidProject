package com.example.lumiBackendApi.security;

/**
 * Minimal identity extracted from a verified Firebase ID token and stored
 * on the request by {@link FirebaseAuthFilter}.
 */
public record AuthUser(Long id, String firebaseUid, com.example.lumiBackendApi.entity.UserRole role) {
}
