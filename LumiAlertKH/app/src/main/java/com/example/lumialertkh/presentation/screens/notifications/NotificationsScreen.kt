package com.example.lumialertkh.presentation.screens.notifications

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lumialertkh.R
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.NotificationDto
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Real notification list backed by GET /api/notifications.
 * - Tapping an unread notification marks it as read (PATCH /{id}/read)
 * - "Mark all as read" clears the unread badge (PATCH /read-all)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationApi = ApiClient.notificationApi

    var notifications by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }
    var unreadCount by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    // Bumped to re-fetch after mark-read / mark-all-read.
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        isLoading = true
        try {
            notifications = notificationApi.getMyNotifications()
            unreadCount = notificationApi.unreadCount().unread.toInt()
        } catch (e: Exception) {
            Toast.makeText(context, "មិនអាចទាញយកការជូនដំណឹងបានទេ", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
        }
    }

    fun markRead(notification: NotificationDto) {
        if (notification.read) return
        scope.launch {
            try {
                notificationApi.markRead(notification.id)
                reloadKey++
            } catch (e: Exception) {
                Toast.makeText(context, "មិនអាចកំណត់បានថាបានអានទេ", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun markAllRead() {
        scope.launch {
            try {
                notificationApi.markAllRead()
                reloadKey++
            } catch (e: Exception) {
                Toast.makeText(context, "មិនអាចកំណត់ទាំងអស់បានទេ", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            stringResource(R.string.notifications),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        if (unreadCount > 0) {
                            Text(
                                text = "មិនទាន់អាន $unreadCount",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (unreadCount > 0) {
                        IconButton(onClick = { markAllRead() }) {
                            Icon(
                                Icons.Default.Checklist,
                                contentDescription = "Mark all read",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryBlue
                    )
                } else if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "មិនមានការជូនដំណឹងទេ", fontSize = 14.sp, color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notifications, key = { it.id }) { notif ->
                            NotificationCard(notification = notif, onClick = {
                                markRead(notif)
                                notif.reportId
                                    ?.takeIf(String::isNotBlank)
                                    ?.let { reportId ->
                                        navController.navigate(
                                            Screen.HazardDetails.createRoute(reportId)
                                        )
                                    }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: NotificationDto, onClick: () -> Unit) {
    val icon = when (notification.type) {
        "REPORT_SUBMITTED" -> Icons.Default.NotificationImportant
        "VERIFICATION_MILESTONE" -> Icons.Default.Verified
        else -> Icons.Default.Notifications
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.read) Color.White else PrimaryBlue.copy(alpha = 0.05f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = notification.title,
                        fontWeight = if (notification.read) FontWeight.Normal else FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Text(text = notification.createdAt, fontSize = 11.sp, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = notification.message, fontSize = 13.sp, color = TextSecondary)
                if (!notification.reportId.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.view_report_details),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }

            if (!notification.read) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationCardPreview() {
    RoadPulseKHTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NotificationCard(
                notification = NotificationDto(
                    id = 1L,
                    type = "REPORT_SUBMITTED",
                    title = "របាយការណ៍ថ្មី",
                    message = "របាយការណ៍គ្រឿងចក្រខូចត្រូវបានបញ្ជូនដោយជោគជ័យ។",
                    reportId = "101",
                    reportTitle = "គ្រឿងចក្រខូច",
                    read = false,
                    createdAt = "10 នាទីមុន"
                ),
                onClick = {}
            )
            NotificationCard(
                notification = NotificationDto(
                    id = 2L,
                    type = "VERIFICATION_MILESTONE",
                    title = "ការផ្ទៀងផ្ទាត់ឡើងវិញ",
                    message = "របាយការណ៍ផ្លូវខូចត្រូវបានផ្ទៀងផ្ទាត់ដោយអ្នកប្រើប្រាស់ 5 នាក់។",
                    reportId = "102",
                    reportTitle = "ផ្លូវខូច",
                    read = true,
                    createdAt = "1 ម៉ោងមុន"
                ),
                onClick = {}
            )
        }
    }
}
