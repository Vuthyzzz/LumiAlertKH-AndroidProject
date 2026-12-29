package com.example.lumialertkh.domain.repository

import com.example.lumialertkh.data.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<User?>

    suspend fun login(email: String, password: String, remember: Boolean = true): Result<User>

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<User>

    suspend fun signInWithGoogle(idToken: String): Result<User>

    suspend fun signInWithFacebook(accessToken: String): Result<User>

    suspend fun resetPassword(email: String): Result<Unit>

    /** Re-reads the profile (and role) from the server. Silent when offline. */
    suspend fun refreshProfile()

    /** Updates user profile details locally and on Firebase. */
    suspend fun updateProfile(fullName: String, phoneNumber: String): Result<User>

    /** True when a remembered session still has a live Firebase account. */
    suspend fun hasValidSession(): Boolean

    suspend fun logout()

    suspend fun sendEmailOtp(email: String): Result<Unit>
    suspend fun verifyEmailOtp(email: String, code: String): Result<Unit>
    suspend fun sendEmailVerificationLink(): Result<Unit>
    suspend fun reloadEmailVerification(): Result<Boolean>
}