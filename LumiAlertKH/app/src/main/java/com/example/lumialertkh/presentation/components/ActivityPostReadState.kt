package com.example.lumialertkh.presentation.components

import android.content.Context

object ActivityPostReadState {
    private const val PREFERENCES_NAME = "activity_post_read_state"

    fun lastSeenReportId(context: Context, userId: String): Long? {
        val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val key = "last_seen_report_$userId"
        return if (preferences.contains(key)) preferences.getLong(key, 0L) else null
    }

    fun markSeen(context: Context, userId: String, reportId: Long) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong("last_seen_report_$userId", reportId)
            .apply()
    }
}
