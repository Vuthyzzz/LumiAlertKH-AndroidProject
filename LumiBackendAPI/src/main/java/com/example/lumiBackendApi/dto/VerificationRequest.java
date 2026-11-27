package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VerificationRequest(

        @NotBlank(message = "User id is required")
        String userId,

        @NotNull(message = "stillPresent is required")
        Boolean stillPresent,

        String comment
) {
}
