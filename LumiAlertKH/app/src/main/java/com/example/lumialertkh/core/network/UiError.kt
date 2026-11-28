package com.example.lumialertkh.core.network

import androidx.annotation.StringRes
import com.example.lumialertkh.R
import com.google.firebase.auth.FirebaseAuthException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Text pair for an error dialog the user can act on. */
data class UiError(
    @StringRes val titleRes: Int,
    @StringRes val messageRes: Int,
    val retryable: Boolean = false
)

/** No internet on the device itself. */
fun offlineUiError() =
    UiError(R.string.error_no_internet_title, R.string.error_no_internet, retryable = true)

/**
 * Classifies transport-level failures (no internet / server down / timeout)
 * into a message pair. `online` comes from [NetworkStatus].
 */
fun networkUiError(error: Throwable, online: Boolean): UiError = when {
    !online -> offlineUiError()

    (error as? FirebaseAuthException)?.errorCode == "ERROR_NETWORK_REQUEST_FAILED" ->
        offlineUiError()

    error is UnknownHostException -> offlineUiError()

    error is SocketTimeoutException ->
        UiError(R.string.error_server_title, R.string.error_timeout, retryable = true)

    error is ConnectException ->
        UiError(R.string.error_server_title, R.string.error_server_down, retryable = true)

    error is HttpException && error.code() >= 500 ->
        UiError(R.string.error_server_title, R.string.error_server_error, retryable = true)

    error is IOException ->
        UiError(R.string.error_server_title, R.string.error_server_down, retryable = true)

    else -> UiError(R.string.error_server_title, R.string.error_server_down, retryable = true)
}

/** One-line message for inline banners / snackbars. */
fun networkErrorMessageRes(error: Throwable, online: Boolean): Int =
    networkUiError(error, online).messageRes
