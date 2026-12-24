package com.example.lumialertkh.data.remote

import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReviewAction
import com.example.lumialertkh.data.model.HazardReviewEntry
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.data.model.UserRole

/**
 * JSON shapes returned by / accepted by the Spring Boot backend (LumiBackendAPI).
 */
data class HazardDto(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val severity: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val status: String,
    val imageUrls: List<String> = emptyList(),
    val reporterId: String,
    val reporterName: String,
    val createdAt: String,
    val updatedAt: String,
    val confirmationCount: Int,
    val rejectionCount: Int
)

data class CreateHazardRequest(
    val title: String,
    val description: String,
    val category: String,
    val severity: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val imageUrls: List<String>,
    val reporterId: String,
    val reporterName: String
)

data class VerificationRequest(
    val userId: String,
    val stillPresent: Boolean,
    val comment: String?
)

data class HazardReviewRequest(
    val action: String,
    val message: String
)

data class HazardReviewDto(
    val id: Long,
    val action: String,
    val message: String,
    val actorName: String,
    val actorRole: String,
    val createdAt: String
)

data class ImageUploadDto(val url: String)

fun HazardReviewDto.toModel(): HazardReviewEntry = HazardReviewEntry(
    id = id.toString(),
    action = runCatching { HazardReviewAction.valueOf(action) }
        .getOrDefault(HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW),
    message = message,
    actorName = actorName,
    actorRole = runCatching { UserRole.valueOf(actorRole) }.getOrDefault(UserRole.USER),
    createdAt = createdAt
)

fun HazardDto.toModel(): HazardReport = HazardReport(
    id = id.toString(),
    title = title,
    description = description,
    category = runCatching { HazardCategoryEnum.valueOf(category) }
        .getOrDefault(HazardCategoryEnum.OTHER),
    severity = runCatching { Severity.valueOf(severity) }
        .getOrDefault(Severity.MEDIUM),
    latitude = latitude,
    longitude = longitude,
    address = address,
    status = runCatching { ReportStatus.valueOf(status) }
        .getOrDefault(ReportStatus.SUBMITTED),
    imageUrls = imageUrls,
    reporterId = reporterId,
    reporterName = reporterName.ifBlank { "Anonymous Reporter" },
    createdAt = createdAt,
    updatedAt = updatedAt,
    confirmationCount = confirmationCount,
    rejectionCount = rejectionCount
)
