package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.UserRole;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(

        @NotNull(message = "Role is required")
        UserRole role

) {
}
