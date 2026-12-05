package com.example.lumialertkh.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumialertkh.data.remote.ApiClient

/**
 * Fetches the current unread-notification count from GET /api/notifications/unread-count.
 * Re-fetched every time the calling screen enters composition (e.g. when the user
 * navigates back from the Notifications screen), so the badge stays accurate.
 */
@Composable
fun rememberUnreadNotificationCount(): Int {
    var count by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        try {
            count = ApiClient.notificationApi.unreadCount().unread.toInt()
        } catch (e: Exception) {
            // Offline / not signed in -> badge simply stays hidden.
        }
    }
    return count
}

/**
 * Small red rounded badge showing an unread count, e.g. 1, 2, 3, 54.
 * Counts above 99 are displayed as "99+".
 */
@Composable
fun RedCountBadge(count: Int, modifier: Modifier = Modifier) {
    if (count <= 0) return
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(BadgeRed)
            .padding(horizontal = 6.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 12.sp
        )
    }
}

private val BadgeRed = Color(0xFFE53935)
