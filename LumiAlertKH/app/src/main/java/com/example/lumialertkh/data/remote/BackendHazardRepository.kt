package com.example.lumialertkh.data.remote

import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReviewAction
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.HazardReviewEntry
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.domain.repository.HazardRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * HazardRepository backed by the Spring Boot REST API.
 * Reports are kept in a StateFlow cache so Compose screens stay reactive.
 */
class BackendHazardRepository(
    private val api: HazardApiService = ApiClient.hazardApi
) : HazardRepository {

    private val _hazards = MutableStateFlow<List<HazardReport>>(emptyList())
    private val _offline = MutableStateFlow(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val offline = _offline.asStateFlow()

    init {
        scope.launch { refresh() }
    }

    override suspend fun refresh(): Boolean = withContext(Dispatchers.IO) {
        val result = runCatching { api.getHazards() }

        result.onSuccess { list ->
            _hazards.value = list.map { it.toModel() }
            _offline.value = false
        }.onFailure {
            _offline.value = true
        }

        result.isSuccess
    }

    override fun getHazards(): Flow<List<HazardReport>> =
        _hazards.asStateFlow().onStart {
            // First screen opened after a failed start-up: try once more.
            if (_hazards.value.isEmpty()) {
                refresh()
            }
        }

    override suspend fun getHazardById(id: String): HazardReport? = withContext(Dispatchers.IO) {
        val cached = _hazards.value.firstOrNull { it.id == id }
        val numericId = id.toLongOrNull() ?: return@withContext cached

        runCatching { api.getHazard(numericId) }
            .map { dto ->
                _offline.value = false
                dto.toModel().also(::replaceInCache)
            }
            .getOrElse {
                _offline.value = true
                cached
            }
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
    ): HazardReport = withContext(Dispatchers.IO) {
        val created = try {
            api.createHazard(
                CreateHazardRequest(
                    title = title,
                    description = description,
                    category = category.name,
                    severity = severity.name,
                    latitude = latitude,
                    longitude = longitude,
                    address = address,
                    imageUrls = imageUrls,
                    reporterId = reporterId,
                    reporterName = reporterName
                )
            ).toModel()
        } catch (exception: Exception) {
            _offline.value = true
            throw exception
        }

        _offline.value = false
        _hazards.update { listOf(created) + it.filterNot { report -> report.id == created.id } }
        created
    }

    override suspend fun submitVerification(
        reportId: String,
        userId: String,
        stillPresent: Boolean,
        comment: String?
    ): Boolean = withContext(Dispatchers.IO) {
        val numericId = reportId.toLongOrNull() ?: return@withContext false

        runCatching {
            api.submitVerification(
                numericId,
                VerificationRequest(
                    userId = userId,
                    stillPresent = stillPresent,
                    comment = comment
                )
            )
        }.onSuccess { dto ->
            _offline.value = false
            replaceInCache(dto.toModel())
        }.onFailure {
            _offline.value = true
        }.isSuccess
    }

    override suspend fun uploadImage(fileName: String, mimeType: String, bytes: ByteArray): String = withContext(Dispatchers.IO) {
        val requestBody = bytes.toRequestBody(mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData("file", fileName, requestBody)
        val uploaded = api.uploadImage(part)
        _offline.value = false
        uploaded.url
    }

    override suspend fun submitReviewAction(
        reportId: String,
        action: HazardReviewAction,
        message: String
    ): Boolean = withContext(Dispatchers.IO) {
        val numericId = reportId.toLongOrNull() ?: return@withContext false

        runCatching {
            api.submitReviewAction(numericId, HazardReviewRequest(action.name, message))
        }.onSuccess { dto ->
            _offline.value = false
            replaceInCache(dto.toModel())
        }.onFailure {
            _offline.value = true
        }.isSuccess
    }

    override suspend fun getReviewHistory(reportId: String): List<HazardReviewEntry> = withContext(Dispatchers.IO) {
        val numericId = reportId.toLongOrNull() ?: return@withContext emptyList()
        runCatching { api.getReviewHistory(numericId).map { it.toModel() } }
            .onSuccess { _offline.value = false }
            .onFailure { _offline.value = true }
            .getOrDefault(emptyList())
    }

    private fun replaceInCache(report: HazardReport) {
        _hazards.update { list ->
            if (list.any { it.id == report.id }) {
                list.map { if (it.id == report.id) report else it }
            } else {
                listOf(report) + list
            }
        }
    }
}
