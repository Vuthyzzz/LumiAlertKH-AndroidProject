package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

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

    @PATCH("api/hazards/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: Long,
        @Body body: StatusUpdateRequest
    ): HazardDto
}
