package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.HazardCategory;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.entity.Severity;

import java.util.List;

public record HazardResponse(
        Long id,
        String title,
        String description,
        HazardCategory category,
        Severity severity,
        Double latitude,
        Double longitude,
        String address,
        ReportStatus status,
        List<String> imageUrls,
        String reporterId,
        String reporterName,
        String createdAt,
        String updatedAt,
        Integer confirmationCount,
        Integer rejectionCount
) {
}
