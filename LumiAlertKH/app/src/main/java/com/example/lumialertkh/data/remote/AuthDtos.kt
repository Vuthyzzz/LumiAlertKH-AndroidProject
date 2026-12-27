package com.example.lumialertkh.data.remote

data class LoginRequest(
    val idToken: String,
    val phoneNumber: String? = null
)

data class ProfileUpdateRequest(
    val name: String,
    val phoneNumber: String
)

data class AuthProfileDto(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null,
    val role: String? = null,
    val photoUrl: String? = null
)

data class AdminUserDto(
    val id: Long = 0,
    val name: String? = null,
    val email: String? = null,
    val age: Int? = null,
    val role: String? = null,
    val photoUrl: String? = null
)

data class RoleUpdateRequest(
    val role: String
)

data class EmailOtpSendRequest(val email: String)
data class EmailOtpVerifyRequest(val email: String, val code: String)
data class EmailOtpResponse(val verified: Boolean? = null, val message: String? = null)