package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class HazardEngagementDto(
    val likesCount: Long,
    val liked: Boolean,
    val commentsCount: Long
)

data class CreateHazardCommentRequest(
    val content: String
)

data class HazardCommentDto(
    val id: Long,
    val authorName: String,
    val content: String,
    val createdAt: String
)

interface HazardEngagementApiService {

    @GET("api/hazards/{reportId}/engagement")
    suspend fun getEngagement(@Path("reportId") reportId: Long): HazardEngagementDto

    @PUT("api/hazards/{reportId}/likes")
    suspend fun like(@Path("reportId") reportId: Long): HazardEngagementDto

    @DELETE("api/hazards/{reportId}/likes")
    suspend fun unlike(@Path("reportId") reportId: Long): HazardEngagementDto

    @GET("api/hazards/{reportId}/comments")
    suspend fun getComments(@Path("reportId") reportId: Long): List<HazardCommentDto>

    @POST("api/hazards/{reportId}/comments")
    suspend fun addComment(
        @Path("reportId") reportId: Long,
        @Body request: CreateHazardCommentRequest
    ): HazardCommentDto
}
