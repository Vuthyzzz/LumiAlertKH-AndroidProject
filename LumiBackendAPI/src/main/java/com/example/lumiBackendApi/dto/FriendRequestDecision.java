package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

public record FriendRequestDecision(
        @NotBlank
        @Pattern(regexp = "ACCEPTED|DECLINED") String decision
) {
}
