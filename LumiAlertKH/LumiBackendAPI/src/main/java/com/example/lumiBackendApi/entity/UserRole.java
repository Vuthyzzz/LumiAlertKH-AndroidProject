package com.example.lumiBackendApi.entity;

/**
 * Roles are assigned by the server only.
 * The Android app never decides its own role.
 */
public enum UserRole {
    USER,
    MODERATOR,
    ADMIN
}
