package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    // Exchange a Firebase ID token for the server profile (the role lives in PostgreSQL).
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthProfileDto

    // Current profile; also used to pick up role changes made by an admin.
    @GET("api/auth/me")
    suspend fun me(): AuthProfileDto
}
