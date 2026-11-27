package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.ReportStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(

        @NotNull(message = "Status is required")
        ReportStatus status
) {
}
