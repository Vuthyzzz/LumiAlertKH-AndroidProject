package com.example.lumialertkh.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumialertkh.data.mock.MockData
import com.example.lumialertkh.data.remote.ApiClient

import androidx.compose.runtime.mutableIntStateOf

/**
 * Fetches the current unread-notification count from GET /api/notifications/unread-count.
 * Defaults to sample unread notifications when offline / not signed in so the red alert badge
 * displays properly. Re-fetched every time the calling screen enters composition.
 */
@Composable
fun rememberUnreadNotificationCount(): Int {
    val initialMockCount = remember { MockData.sampleNotifications.count { !it.isRead } }
    var count by remember { mutableIntStateOf(initialMockCount) }
    LaunchedEffect(Unit) {
        count = try {
            ApiClient.notificationApi.unreadCount().unread.toInt()
        } catch (_: Exception) {
            initialMockCount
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

/**
 * An icon with a small red count bubble pinned to its top-right corner,
 * overlapping the icon — the classic "bell with unread count" look
 * (e.g. 1, 2, 3, 54; "99+" above ninety-nine).
 */
@Composable
fun BadgedIcon(
    icon: ImageVector,
    count: Int,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF37474F),
    iconSize: Dp = 24.dp
) {
    Box(modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
        if (count > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp)
                    .clip(CircleShape)
                    .background(BadgeRed)
                    .border(width = 1.5.dp, color = Color.White, shape = CircleShape)
                    .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    color = Color.White,
                    fontSize = if (count > 9) 8.sp else 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
        }
    }
}
