package com.example.lumialertkh.data.mock

import android.content.Context
import com.example.lumialertkh.data.model.User
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Offline-only implementation kept for Compose previews.
 * The real app uses [com.example.lumialertkh.data.auth.FirebaseAuthRepository].
 */
class MockAuthRepository(context: Context? = null) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(MockData.sampleUsers.firstOrNull())
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override suspend fun login(email: String, password: String, remember: Boolean): Result<User> {
        val user = MockData.sampleUsers.firstOrNull {
            it.email.equals(email, ignoreCase = true)
        } ?: User(
            id = "user_preview",
            fullName = email.substringBefore("@"),
            email = email,
            phoneNumber = "",
            role = UserRole.USER
        )
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<User> {
        val user = User(
            id = "user_preview",
            fullName = fullName,
            email = email,
            phoneNumber = phone,
            role = UserRole.USER
        )
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> =
        Result.success(_currentUser.value ?: MockData.sampleUsers.first())

    override suspend fun signInWithFacebook(accessToken: String): Result<User> =
        Result.success(_currentUser.value ?: MockData.sampleUsers.first())

    override suspend fun resetPassword(email: String): Result<Unit> = Result.success(Unit)

    override suspend fun refreshProfile() = Unit

    override suspend fun updateProfile(fullName: String, phoneNumber: String): Result<User> {
        val current = _currentUser.value ?: MockData.sampleUsers.first()
        val updated = current.copy(
            fullName = fullName.trim().ifEmpty { current.fullName },
            phoneNumber = phoneNumber.trim()
        )
        _currentUser.value = updated
        return Result.success(updated)
    }

    override suspend fun hasValidSession(): Boolean = _currentUser.value != null

    override suspend fun logout() {
        _currentUser.value = null
    }

    override suspend fun sendEmailOtp(email: String): Result<Unit> = Result.success(Unit)
    override suspend fun verifyEmailOtp(email: String, code: String): Result<Unit> =
        if (code.length == 6) Result.success(Unit) else Result.failure(IllegalArgumentException("Invalid code"))
    override suspend fun sendEmailVerificationLink(): Result<Unit> = Result.success(Unit)
    override suspend fun reloadEmailVerification(): Result<Boolean> = Result.success(true)
}