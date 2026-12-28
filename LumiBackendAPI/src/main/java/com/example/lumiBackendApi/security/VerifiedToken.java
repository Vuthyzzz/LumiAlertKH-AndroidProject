package com.example.lumiBackendApi.security;

/**
 * Identity claims read from a verified Firebase ID token.
 */
public record VerifiedToken(
        String uid,
        String email,
        boolean emailVerified,
        String name,
        String picture,
        String phoneNumber
) {
    public boolean hasEmail() {
        return email != null && !email.isBlank();
    }
}
