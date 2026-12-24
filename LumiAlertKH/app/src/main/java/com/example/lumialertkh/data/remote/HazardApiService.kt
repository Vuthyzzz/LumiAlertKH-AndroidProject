package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Path
import okhttp3.MultipartBody

interface HazardApiService {

    @GET("api/hazards")
    suspend fun getHazards(): List<HazardDto>

    @GET("api/hazards/{id}")
    suspend fun getHazard(@Path("id") id: Long): HazardDto

    @POST("api/hazards")
    suspend fun createHazard(@Body body: CreateHazardRequest): HazardDto

    @POST("api/hazards/{id}/verifications")
    suspend fun submitVerification(
        @Path("id") id: Long,
        @Body body: VerificationRequest
    ): HazardDto

    @GET("api/hazards/{id}/reviews")
    suspend fun getReviewHistory(@Path("id") id: Long): List<HazardReviewDto>

    @POST("api/hazards/{id}/reviews")
    suspend fun submitReviewAction(
        @Path("id") id: Long,
        @Body body: HazardReviewRequest
    ): HazardDto

    @Multipart
    @POST("api/media/images")
    suspend fun uploadImage(@Part file: MultipartBody.Part): ImageUploadDto
}
