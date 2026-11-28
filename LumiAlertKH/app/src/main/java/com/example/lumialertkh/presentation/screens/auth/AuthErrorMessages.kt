package com.example.lumialertkh.presentation.screens.auth

import androidx.annotation.StringRes
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.UiError
import com.example.lumialertkh.core.network.networkUiError
import com.google.firebase.auth.FirebaseAuthException

/**
 * Turns any network / backend / Firebase failure into a user-facing message.
 * `online` comes from [com.example.lumialertkh.core.network.NetworkStatus]:
 * when the phone itself is offline we always say "no internet",
 * otherwise a failed connection means the backend is down.
 */
fun authUiError(error: Throwable, online: Boolean): UiError {
    val firebaseCode = (error as? FirebaseAuthException)?.errorCode

    val messageRes: Int = when (firebaseCode) {
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND",
        "ERROR_INVALID_EMAIL" -> R.string.auth_invalid_credentials

        "ERROR_EMAIL_ALREADY_IN_USE" -> R.string.auth_email_in_use

        "ERROR_WEAK_PASSWORD" -> R.string.auth_weak_password

        "ERROR_OPERATION_NOT_ALLOWED" -> R.string.auth_provider_disabled

        "ERROR_TOO_MANY_REQUESTS" -> R.string.auth_too_many_requests

        "ERROR_NETWORK_REQUEST_FAILED" -> return networkUiError(error, online)

        // Not a Firebase credential problem: the Spring exchange failed.
        null -> return networkUiError(error, online)

        else -> R.string.auth_failed
    }

    return UiError(R.string.auth_error_title, messageRes)
}

/**
 * Kept for screens that only need the message text.
 * Prefer [authUiError] when a dialog with a title is shown.
 */
@StringRes
fun authErrorMessageRes(error: Throwable): Int = authUiError(error, online = true).messageRes
