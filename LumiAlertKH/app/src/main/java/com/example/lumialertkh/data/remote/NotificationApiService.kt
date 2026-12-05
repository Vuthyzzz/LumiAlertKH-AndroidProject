package com.example.lumialertkh.data.remote

import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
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

data class DeviceTokenRequest(
    val token: String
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

    @POST("api/notifications/device-token")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest)

    @HTTP(method = "DELETE", path = "api/notifications/device-token", hasBody = true)
    suspend fun unregisterDeviceToken(@Body request: DeviceTokenRequest)
}
