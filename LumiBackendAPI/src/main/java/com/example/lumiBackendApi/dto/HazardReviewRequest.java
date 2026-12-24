package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.HazardReviewAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HazardReviewRequest(
        @NotNull HazardReviewAction action,
        @NotBlank @Size(max = 2000) String message
) {
}

