package com.example.lumialertkh.presentation.screens.auth

import androidx.annotation.StringRes
import com.example.lumialertkh.R
import com.google.firebase.auth.FirebaseAuthException
import retrofit2.HttpException
import java.io.IOException

/**
 * Maps Firebase / network errors to a Khmer message the user can act on.
 * Returns a string resource so it can be used inside coroutines.
 */
@StringRes
fun authErrorMessageRes(error: Throwable): Int {
    val code = (error as? FirebaseAuthException)?.errorCode

    return when (code) {
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND",
        "ERROR_INVALID_EMAIL" -> R.string.auth_invalid_credentials

        "ERROR_EMAIL_ALREADY_IN_USE" -> R.string.auth_email_in_use

        "ERROR_WEAK_PASSWORD" -> R.string.auth_weak_password

        "ERROR_OPERATION_NOT_ALLOWED" -> R.string.auth_provider_disabled

        "ERROR_TOO_MANY_REQUESTS" -> R.string.auth_too_many_requests

        "ERROR_NETWORK_REQUEST_FAILED" -> R.string.server_unreachable

        else -> when (error) {
            is IOException, is HttpException -> R.string.server_unreachable
            else -> R.string.auth_failed
        }
    }
}
