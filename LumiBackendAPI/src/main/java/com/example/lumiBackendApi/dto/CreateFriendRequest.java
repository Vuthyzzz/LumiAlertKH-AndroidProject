package com.example.lumiBackendApi.dto;

import jakarta.validation.constraints.AssertTrue;

public record CreateFriendRequest(Long recipientId, String recipientFirebaseUid) {

    @AssertTrue(message = "Provide exactly one recipient identifier")
    public boolean isValidRecipient() {
        return (recipientId != null) ^ (recipientFirebaseUid != null && !recipientFirebaseUid.isBlank());
    }
}
