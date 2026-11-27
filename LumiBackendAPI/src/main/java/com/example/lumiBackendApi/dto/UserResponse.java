package com.example.lumiBackendApi.dto;

public record UserResponse(
        Long id,
        String name,
        String email,
        Integer age,
        String role,
        String photoUrl
) {
}
