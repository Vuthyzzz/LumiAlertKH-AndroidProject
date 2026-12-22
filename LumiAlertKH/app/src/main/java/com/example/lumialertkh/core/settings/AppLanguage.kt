package com.example.lumialertkh.core.settings

import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import java.util.Locale

object AppLanguage {
    const val ENGLISH = "en"
    const val KHMER = "km-KH"

    private const val PREFERENCES_NAME = "app_language_preferences"
    private const val LANGUAGE_KEY = "language_tag"

    fun currentLanguage(context: Context): String =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_KEY, KHMER) ?: KHMER

    fun setLanguage(context: Context, languageTag: String) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit { putString(LANGUAGE_KEY, languageTag) }
    }

    fun applyTo(context: Context): Context {
        val locale = Locale.forLanguageTag(currentLanguage(context))
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return context.createConfigurationContext(configuration)
    }
}

