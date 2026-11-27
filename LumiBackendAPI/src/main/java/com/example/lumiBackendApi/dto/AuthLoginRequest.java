package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * The Android app signs in with Firebase, then sends the Firebase ID token here.
 * The server verifies the token before creating a session/profile.
 */
public record AuthLoginRequest(

        @NotBlank(message = "Firebase ID token is required")
        String idToken,

        // Optional: supplied by the app's sign-up form (Firebase does not know the phone).
        String phoneNumber

) {
}
