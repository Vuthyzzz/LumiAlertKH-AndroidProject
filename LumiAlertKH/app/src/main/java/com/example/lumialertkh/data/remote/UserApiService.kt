package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface UserApiService {

    @DELETE("api/users/me/data")
    suspend fun clearMyData()

    @GET("api/users")
    suspend fun getUsers(): List<AdminUserDto>

    @PATCH("api/users/{id}/role")
    suspend fun updateRole(
        @Path("id") id: Long,
        @Body body: RoleUpdateRequest
    ): AdminUserDto
}
