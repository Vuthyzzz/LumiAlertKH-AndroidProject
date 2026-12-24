package com.example.lumialertkh.data.mock

import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReviewAction
import com.example.lumialertkh.data.model.HazardReviewEntry
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.domain.repository.HazardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MockHazardRepository : HazardRepository {
    private val _hazardsFlow = MutableStateFlow<List<HazardReport>>(MockData.sampleReports)
    private val _offline = MutableStateFlow(false)
    private val reviews = mutableMapOf<String, MutableList<HazardReviewEntry>>()

    override val offline = _offline.asStateFlow()

    override suspend fun refresh(): Boolean = true

    override fun getHazards(): Flow<List<HazardReport>> = _hazardsFlow.asStateFlow()

    override suspend fun getHazardById(id: String): HazardReport? {
        return _hazardsFlow.value.find { it.id == id }
    }

    override suspend fun createHazard(
        title: String,
        description: String,
        category: HazardCategoryEnum,
        severity: Severity,
        latitude: Double,
        longitude: Double,
        address: String,
        imageUrls: List<String>,
        reporterId: String,
        reporterName: String
    ): HazardReport {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val currentTime = dateFormat.format(Date())

        val newReport = HazardReport(
            id = "rep_" + System.currentTimeMillis(),
            title = title,
            description = description,
            category = category,
            severity = severity,
            latitude = latitude,
            longitude = longitude,
            address = address,
            status = ReportStatus.SUBMITTED,
            imageUrls = imageUrls,
            reporterId = reporterId,
            reporterName = reporterName,
            createdAt = currentTime,
            updatedAt = currentTime,
            confirmationCount = 1,
            rejectionCount = 0
        )

        val updatedList = listOf(newReport) + _hazardsFlow.value
        _hazardsFlow.value = updatedList
        return newReport
    }

    override suspend fun submitVerification(
        reportId: String,
        userId: String,
        stillPresent: Boolean,
        comment: String?
    ): Boolean {
        val currentList = _hazardsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reportId }
        if (index != -1) {
            val oldReport = currentList[index]
            val updatedReport = if (stillPresent) {
                oldReport.copy(
                    confirmationCount = oldReport.confirmationCount + 1
                )
            } else {
                oldReport.copy(
                    rejectionCount = oldReport.rejectionCount + 1
                )
            }
            currentList[index] = updatedReport
            _hazardsFlow.value = currentList
            return true
        }
        return false
    }

    override suspend fun uploadImage(fileName: String, mimeType: String, bytes: ByteArray): String = "mock://$fileName"

    override suspend fun submitReviewAction(
        reportId: String,
        action: HazardReviewAction,
        message: String
    ): Boolean {
        val currentList = _hazardsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reportId }
        if (index != -1) {
            val newStatus = when (action) {
                HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW -> ReportStatus.UNDER_REVIEW
                HazardReviewAction.APPROVE -> ReportStatus.VERIFIED
                HazardReviewAction.REJECT -> ReportStatus.REJECTED
                HazardReviewAction.COMPLETE -> ReportStatus.RESOLVED
            }
            currentList[index] = currentList[index].copy(status = newStatus)
            _hazardsFlow.value = currentList
            val entry = HazardReviewEntry(
                id = System.currentTimeMillis().toString(),
                action = action,
                message = message,
                actorName = "Preview staff",
                actorRole = if (action == HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW) UserRole.MODERATOR else UserRole.ADMIN,
                createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            )
            reviews.getOrPut(reportId) { mutableListOf() }.add(entry)
            return true
        }
        return false
    }

    override suspend fun getReviewHistory(reportId: String): List<HazardReviewEntry> = reviews[reportId].orEmpty()
}
