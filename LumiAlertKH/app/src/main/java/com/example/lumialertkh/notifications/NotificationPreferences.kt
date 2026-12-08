package com.example.lumialertkh.notifications

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object NotificationPreferences {
    private const val PREFERENCES_NAME = "notification_preferences"
    private const val KEY_ALERTS_ENABLED = "alerts_enabled"

    fun areAlertsEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_ALERTS_ENABLED, true)

    fun setAlertsEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_ALERTS_ENABLED, enabled).apply()
    }

    @Composable
    fun rememberAlertsEnabled(): MutableState<Boolean> {
        val context = LocalContext.current.applicationContext
        val preferences = remember(context) { preferences(context) }
        val enabled = remember(preferences) {
            mutableStateOf(areAlertsEnabled(context))
        }

        DisposableEffect(preferences) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_ALERTS_ENABLED) {
                    enabled.value = areAlertsEnabled(context)
                }
            }
            preferences.registerOnSharedPreferenceChangeListener(listener)
            onDispose {
                preferences.unregisterOnSharedPreferenceChangeListener(listener)
            }
        }

        return enabled
    }

    private fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
}
