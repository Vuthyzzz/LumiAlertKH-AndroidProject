package com.example.lumialertkh.data.remote

import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

/**
 * JSON shapes returned by the /api/notifications endpoints
 * of the Spring Boot backend (LumiBackendAPI).
 */
data class NotificationDto(
    val id: Long,
    val type: String,
    val title: String,
    val message: String,
    val reportId: String?,
    val reportTitle: String?,
    val read: Boolean,
    val createdAt: String
)

data class UnreadCountDto(
    val unread: Long
)

interface NotificationApiService {

    @GET("api/notifications")
    suspend fun getMyNotifications(): List<NotificationDto>

    @GET("api/notifications/unread-count")
    suspend fun unreadCount(): UnreadCountDto

    @PATCH("api/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: Long)

    @PATCH("api/notifications/read-all")
    suspend fun markAllRead()
}
