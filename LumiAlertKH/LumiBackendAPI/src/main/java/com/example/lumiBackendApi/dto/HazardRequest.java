package com.example.lumiBackendApi.dto;

import com.example.lumiBackendApi.entity.HazardCategory;
import com.example.lumiBackendApi.entity.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record HazardRequest(

        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Category is required")
        HazardCategory category,

        @NotNull(message = "Severity is required")
        Severity severity,

        @NotNull(message = "Latitude is required")
        Double latitude,

        @NotNull(message = "Longitude is required")
        Double longitude,

        @NotBlank(message = "Address is required")
        String address,

        List<String> imageUrls,

        @NotBlank(message = "Reporter id is required")
        String reporterId,

        String reporterName
) {
}
