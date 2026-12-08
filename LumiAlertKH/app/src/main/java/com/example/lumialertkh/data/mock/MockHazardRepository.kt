package com.example.lumialertkh.data.mock

import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.Severity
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
                    confirmationCount = oldReport.confirmationCount + 1,
                    status = if (oldReport.status == ReportStatus.SUBMITTED && oldReport.confirmationCount + 1 >= 3)
                        ReportStatus.VERIFIED else oldReport.status
                )
            } else {
                oldReport.copy(
                    rejectionCount = oldReport.rejectionCount + 1,
                    status = if (oldReport.rejectionCount + 1 >= 3) ReportStatus.RESOLVED else oldReport.status
                )
            }
            currentList[index] = updatedReport
            _hazardsFlow.value = currentList
            return true
        }
        return false
    }

    override suspend fun updateReportStatus(reportId: String, newStatus: ReportStatus): Boolean {
        val currentList = _hazardsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reportId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(status = newStatus)
            _hazardsFlow.value = currentList
            return true
        }
        return false
    }
}
