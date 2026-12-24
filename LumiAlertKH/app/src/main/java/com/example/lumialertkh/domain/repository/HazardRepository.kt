package com.example.lumialertkh.domain.repository

import com.example.lumialertkh.data.model.CommunityVerification
import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReviewAction
import com.example.lumialertkh.data.model.HazardReviewEntry
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.Severity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface HazardRepository {
    /** True when the last server call failed (backend stopped / no network). */
    val offline: StateFlow<Boolean>

    /** Forces a reload from the server; returns true on success. */
    suspend fun refresh(): Boolean

    fun getHazards(): Flow<List<HazardReport>>
    suspend fun getHazardById(id: String): HazardReport?
    suspend fun createHazard(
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
    ): HazardReport

    suspend fun submitVerification(
        reportId: String,
        userId: String,
        stillPresent: Boolean,
        comment: String?
    ): Boolean

    suspend fun uploadImage(fileName: String, mimeType: String, bytes: ByteArray): String
    suspend fun submitReviewAction(
        reportId: String,
        action: HazardReviewAction,
        message: String
    ): Boolean
    suspend fun getReviewHistory(reportId: String): List<HazardReviewEntry>
}
