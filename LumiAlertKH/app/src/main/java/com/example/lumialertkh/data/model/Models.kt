package com.example.lumialertkh.data.model

enum class UserRole {
    USER,
    MODERATOR,
    ADMIN
}

enum class HazardCategoryEnum(val displayName: String, val iconName: String) {
    FLOOD("Flooded Road", "water_drop"),
    POTHOLE("Pothole / Road Damage", "warning"),
    OBSTACLE("Fallen Tree / Obstacle", "block"),
    CONSTRUCTION("Road Construction", "engineering"),
    ACCIDENT_OBSTRUCTION("Accident Obstruction", "car_crash"),
    OTHER("Other Hazard", "report_problem")
}

enum class Severity(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class ReportStatus(val displayName: String) {
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    VERIFIED("Verified"),
    RESOLVED("Resolved"),
    REJECTED("Rejected")
}

enum class HazardReviewAction {
    SUBMIT_FOR_ADMIN_REVIEW,
    APPROVE,
    REJECT,
    COMPLETE
}

data class HazardReviewEntry(
    val id: String,
    val action: HazardReviewAction,
    val message: String,
    val actorName: String,
    val actorRole: UserRole,
    val createdAt: String
)

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: UserRole = UserRole.USER,
    val profileImageUrl: String? = null
)

data class HazardReport(
    val id: String,
    val title: String,
    val description: String,
    val category: HazardCategoryEnum,
    val severity: Severity,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val status: ReportStatus = ReportStatus.SUBMITTED,
    val imageUrls: List<String> = emptyList(),
    val reporterId: String,
    val reporterName: String = "Anonymous Reporter",
    val createdAt: String,
    val updatedAt: String = createdAt,
    val confirmationCount: Int = 0,
    val rejectionCount: Int = 0
)

data class CommunityVerification(
    val id: String,
    val reportId: String,
    val userId: String,
    val stillPresent: Boolean,
    val comment: String? = null,
    val createdAt: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean = false,
    val createdAt: String
)

data class SavedLocation(
    val id: String,
    val userId: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val address: String
)
