package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 40) String phoneNumber
) {
}
