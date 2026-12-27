package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApiService {

    // Exchange a Firebase ID token for the server profile (the role lives in PostgreSQL).
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthProfileDto

    // Current profile; also used to pick up role changes made by an admin.
    @GET("api/auth/me")
    suspend fun me(): AuthProfileDto

    @PUT("api/auth/me")
    suspend fun updateMe(@Body body: ProfileUpdateRequest): AuthProfileDto

    @POST("api/otp/email/send")
    suspend fun sendEmailOtp(@Body body: EmailOtpSendRequest): EmailOtpResponse

    @POST("api/otp/email/verify")
    suspend fun verifyEmailOtp(@Body body: EmailOtpVerifyRequest): EmailOtpResponse
}