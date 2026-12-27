package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.NotNull;

public record VerificationRequest(

        @NotNull(message = "stillPresent is required")
        Boolean stillPresent,

        String comment
) {
}
