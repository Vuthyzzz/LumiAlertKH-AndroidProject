package com.example.lumialertkh.data.auth

import com.example.lumialertkh.BuildConfig
import com.facebook.CallbackManager

object FacebookSignInConfig {
    val callbackManager: CallbackManager by lazy { CallbackManager.Factory.create() }

    fun isConfigured(): Boolean =
        BuildConfig.FACEBOOK_APP_ID.let { it.isNotBlank() && it != "0" }
}
