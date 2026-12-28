package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateHazardCommentRequest(
        @NotBlank
        @Size(max = 1000)
        String content
) {
}

