package com.example.lumialertkh.data.auth

import android.content.Context
import android.util.Log
import com.example.lumialertkh.data.model.User
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.AuthProfileDto
import com.example.lumialertkh.data.remote.DeviceTokenRequest
import com.example.lumialertkh.data.remote.EmailOtpSendRequest
import com.example.lumialertkh.data.remote.EmailOtpVerifyRequest
import com.example.lumialertkh.data.remote.LoginRequest
import com.example.lumialertkh.data.remote.ProfileUpdateRequest
import com.example.lumialertkh.domain.repository.AuthRepository
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Real authentication:
 *   1. Firebase Auth signs the user in (email/password or Google).
 *   2. The Firebase ID token is exchanged with Spring Boot at /api/auth/login.
 *   3. Spring verifies the token and returns the profile with the server-side role.
 *
 * The app never decides its own role.
 */
class FirebaseAuthRepository(context: Context) : AuthRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences("roadpulse_auth_prefs", Context.MODE_PRIVATE)

    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow(restoreSavedUser())
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // ---------------------------------------------------------------- session

    private fun restoreSavedUser(): User? {
        val email = prefs.getString("user_email", null) ?: return null
        val name = prefs.getString("user_name", "") ?: ""
        val phone = prefs.getString("user_phone", "") ?: ""
        val roleStr = prefs.getString("user_role", "USER") ?: "USER"
        val role = runCatching { UserRole.valueOf(roleStr) }.getOrDefault(UserRole.USER)

        return User(
            id = prefs.getString("user_id", "user_01") ?: "user_01",
            fullName = name,
            email = email,
            phoneNumber = phone,
            role = role,
            profileImageUrl = prefs.getString("user_photo", null)?.takeIf { it.isNotBlank() }
        )
    }

    private fun saveUserToPrefs(user: User) {
        prefs.edit().apply {
            putString("user_id", user.id)
            putString("user_name", user.fullName)
            putString("user_email", user.email)
            putString("user_phone", user.phoneNumber)
            putString("user_role", user.role.name)
            putString("user_photo", user.profileImageUrl ?: "")
            apply()
        }
    }

    private fun clearPrefs() {
        prefs.edit().clear().apply()
    }

    override suspend fun hasValidSession(): Boolean = withContext(Dispatchers.IO) {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            clearPrefs()
            _currentUser.value = null
            return@withContext false
        }
        prefs.getString("user_email", null) != null
    }

    override suspend fun refreshProfile() = withContext(Dispatchers.IO) {
        val firebaseUser = auth.currentUser ?: return@withContext
        try {
            val profile = ApiClient.authApi.me()
            val user = profile.toUser(firebaseUser)
            if (prefs.getString("user_email", null) != null) {
                saveUserToPrefs(user)
            }
            _currentUser.value = user
            registerCurrentPushToken()
        } catch (_: Exception) {
            // Offline: keep the cached profile and role.
        }
    }

    // ------------------------------------------------------------------ login

    override suspend fun login(
        email: String,
        password: String,
        remember: Boolean
    ): Result<User> = withContext(Dispatchers.IO) {
        // Step 1: Firebase credentials. If these fail the sign-in really failed,
        // so clear the half-open session.
        val firebaseUser = try {
            Tasks.await(auth.signInWithEmailAndPassword(email.trim(), password)).user
                ?: error("Firebase returned no user")
        } catch (exception: Exception) {
            runCatching { auth.signOut() }
            return@withContext Result.failure(exception)
        }

        // Step 2: exchange the token with Spring. A network / server error here
        // is not a credential problem, so keep the Firebase session and let the
        // user retry without signing in again.
        try {
            val user = exchangeForProfile(firebaseUser)

            if (remember) saveUserToPrefs(user) else clearPrefs()
            _currentUser.value = user
            registerCurrentPushToken()
            Result.success(user)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val result = Tasks.await(
                auth.createUserWithEmailAndPassword(email.trim(), password)
            )
            val firebaseUser = result.user
                ?: error("Firebase returned no user")

            Tasks.await(
                firebaseUser.updateProfile(
                    UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName.trim())
                        .build()
                )
            )

            val user = exchangeForProfile(firebaseUser, phoneOverride = phone)

            saveUserToPrefs(user)
            _currentUser.value = user
            registerCurrentPushToken()
            Result.success(user)
        } catch (exception: Exception) {
            runCatching { auth.signOut() }
            Result.failure(exception)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> =
        withContext(Dispatchers.IO) {
            val firebaseUser = try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                Tasks.await(auth.signInWithCredential(credential)).user
                    ?: error("Google sign-in returned no user")
            } catch (exception: Exception) {
                runCatching { auth.signOut() }
                return@withContext Result.failure(exception)
            }

            try {
                val user = exchangeForProfile(firebaseUser)

                saveUserToPrefs(user)
                _currentUser.value = user
                registerCurrentPushToken()
                Result.success(user)
            } catch (exception: Exception) {
                // Backend unreachable: keep the Firebase session for a retry.
                Result.failure(exception)
            }
        }

    override suspend fun signInWithFacebook(accessToken: String): Result<User> =
        withContext(Dispatchers.IO) {
            val firebaseUser = try {
                val credential = FacebookAuthProvider.getCredential(accessToken)
                Tasks.await(auth.signInWithCredential(credential)).user
                    ?: error("Facebook sign-in returned no user")
            } catch (exception: Exception) {
                runCatching { auth.signOut() }
                return@withContext Result.failure(exception)
            }

            try {
                val user = exchangeForProfile(firebaseUser)

                saveUserToPrefs(user)
                _currentUser.value = user
                registerCurrentPushToken()
                Result.success(user)
            } catch (exception: Exception) {
                // Backend unreachable: keep the Firebase session for a retry.
                Result.failure(exception)
            }
        }

    override suspend fun resetPassword(email: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Tasks.await(auth.sendPasswordResetEmail(email.trim()))
                Result.success(Unit)
            } catch (exception: Exception) {
                Result.failure(exception)
            }
        }

    override suspend fun updateProfile(
        fullName: String,
        phoneNumber: String
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val firebaseUser = auth.currentUser
                ?: return@withContext Result.failure(IllegalStateException("User not logged in"))

            if (fullName.isNotBlank()) {
                Tasks.await(
                    firebaseUser.updateProfile(
                        UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName.trim())
                            .build()
                    )
                )
            }

            val updatedUser = ApiClient.authApi.updateMe(
                ProfileUpdateRequest(
                    name = fullName.trim().ifEmpty { firebaseUser.displayName.orEmpty() },
                    phoneNumber = phoneNumber.trim()
                )
            ).toUser(firebaseUser)

            saveUserToPrefs(updatedUser)
            _currentUser.value = updatedUser
            Result.success(updatedUser)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun logout() {
        withContext(Dispatchers.IO) {
            unregisterCurrentPushToken()
            runCatching { auth.signOut() }
            clearPrefs()
            _currentUser.value = null
        }
    }

    // --------------------------------------------------------------- helpers

    private suspend fun exchangeForProfile(
        firebaseUser: FirebaseUser,
        phoneOverride: String? = null
    ): User {
        val token = Tasks.await(firebaseUser.getIdToken(true)).token
            ?: error("No Firebase ID token")

        val profile = ApiClient.authApi.login(
            LoginRequest(
                idToken = token,
                phoneNumber = phoneOverride?.takeIf { it.isNotBlank() }
            )
        )

        return profile.toUser(firebaseUser)
    }

    private suspend fun registerCurrentPushToken() {
        try {
            val token = Tasks.await(FirebaseMessaging.getInstance().token)
            if (token.isNotBlank()) {
                ApiClient.notificationApi.registerDeviceToken(DeviceTokenRequest(token))
            }
        } catch (exception: Exception) {
            Log.w(TAG, "Could not register the FCM token with the backend", exception)
        }
    }

    private suspend fun unregisterCurrentPushToken() {
        try {
            val token = Tasks.await(FirebaseMessaging.getInstance().token)
            if (token.isNotBlank()) {
                ApiClient.notificationApi.unregisterDeviceToken(DeviceTokenRequest(token))
            }
        } catch (exception: Exception) {
            Log.w(TAG, "Could not unregister the FCM token from the backend", exception)
        }
    }

    private fun AuthProfileDto.toUser(firebaseUser: FirebaseUser): User {
        val fallbackEmail = firebaseUser.email
        val fallbackName = firebaseUser.displayName
            ?: fallbackEmail?.substringBefore("@")
            ?: "LumiAlert User"

        return User(
            id = id?.takeIf { it.isNotBlank() } ?: firebaseUser.uid,
            fullName = name?.takeIf { it.isNotBlank() } ?: fallbackName,
            email = email?.takeIf { it.isNotBlank() } ?: fallbackEmail.orEmpty(),
            phoneNumber = phoneNumber.orEmpty(),
            role = runCatching { UserRole.valueOf(role.orEmpty()) }
                .getOrDefault(UserRole.USER),
            profileImageUrl = photoUrl?.takeIf { it.isNotBlank() }
                ?: firebaseUser.photoUrl?.toString()
        )
    }

    override suspend fun sendEmailOtp(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            ApiClient.authApi.sendEmailOtp(EmailOtpSendRequest(email.trim()))
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun verifyEmailOtp(email: String, code: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.authApi.verifyEmailOtp(
                EmailOtpVerifyRequest(email.trim(), code.trim())
            )
            if (response.verified == true) Result.success(Unit)
            else Result.failure(IllegalArgumentException("Invalid or expired code"))
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun sendEmailVerificationLink(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = auth.currentUser ?: error("User is not signed in")
            Tasks.await(user.sendEmailVerification())
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun reloadEmailVerification(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val user = auth.currentUser ?: return@withContext Result.failure<Boolean>(
                IllegalStateException("User is not signed in")
            )
            Tasks.await(user.reload())
            Result.success(user.isEmailVerified)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    private companion object {
        const val TAG = "FirebaseAuthRepository"
    }
}
