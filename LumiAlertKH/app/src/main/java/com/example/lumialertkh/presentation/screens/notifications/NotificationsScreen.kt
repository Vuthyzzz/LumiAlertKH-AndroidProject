package com.example.lumialertkh.presentation.screens.notifications

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lumialertkh.R
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.NotificationDto
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationApi = ApiClient.notificationApi

    var notifications by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }
    var unreadCount by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var isMarkingAllRead by remember { mutableStateOf(false) }
    var hasLoadError by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var reloadKey by remember { mutableIntStateOf(0) }

    val loadFailedText = stringResource(R.string.notifications_load_failed)
    val markReadFailedText = stringResource(R.string.notifications_mark_read_failed)
    val markAllFailedText = stringResource(R.string.notifications_mark_all_failed)

    LaunchedEffect(reloadKey) {
        isLoading = true
        hasLoadError = false
        try {
            notifications = notificationApi.getMyNotifications()
            unreadCount = notificationApi.unreadCount().unread.toInt()
        } catch (exception: Exception) {
            hasLoadError = true
            Toast.makeText(context, loadFailedText, Toast.LENGTH_SHORT).show()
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
            } catch (exception: Exception) {
                Toast.makeText(context, markReadFailedText, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun markAllRead() {
        if (isMarkingAllRead) return
        scope.launch {
            isMarkingAllRead = true
            try {
                notificationApi.markAllRead()
                reloadKey++
            } catch (exception: Exception) {
                Toast.makeText(context, markAllFailedText, Toast.LENGTH_SHORT).show()
            } finally {
                isMarkingAllRead = false
            }
        }
    }

    val visibleNotifications = notifications.filter { notification ->
        when (selectedFilter) {
            1 -> notification.type == "REPORT_SUBMITTED"
            2 -> notification.type == "VERIFICATION_MILESTONE"
            3 -> notification.type != "REPORT_SUBMITTED" && notification.type != "VERIFICATION_MILESTONE"
            else -> true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.notifications), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.notifications_subtitle), color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier.padding(end = 16.dp).size(42.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).size(19.dp).clip(CircleShape).background(DangerRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(unreadCount.coerceAtMost(99).toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF087CF0))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).background(AppBackground)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationFilterChip(
                        title = stringResource(R.string.notifications_filter_all),
                        icon = Icons.Default.Notifications,
                        selected = selectedFilter == 0,
                        badge = unreadCount.takeIf { it > 0 },
                        onClick = { selectedFilter = 0 }
                    )
                    NotificationFilterChip(stringResource(R.string.notifications_filter_reports), Icons.Default.Warning, selectedFilter == 1) { selectedFilter = 1 }
                    NotificationFilterChip(stringResource(R.string.notifications_filter_verified), Icons.Default.Verified, selectedFilter == 2) { selectedFilter = 2 }
                    NotificationFilterChip(stringResource(R.string.notifications_filter_other), Icons.Default.Cloud, selectedFilter == 3) { selectedFilter = 3 }
                }

                when {
                    isLoading -> Box(Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    }
                    hasLoadError -> Column(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(loadFailedText, color = TextSecondary, fontSize = 14.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { reloadKey++ }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                            Text(stringResource(R.string.notifications_retry), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    visibleNotifications.isEmpty() -> Column(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(Modifier.size(86.dp).clip(CircleShape).background(Color(0xFFEAF2FF)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(42.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.notifications_empty_title), color = DarkBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.notifications_empty_body), color = TextSecondary, fontSize = 13.sp)
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(visibleNotifications, key = { it.id }) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = {
                                    markRead(notification)
                                    notification.reportId?.takeIf(String::isNotBlank)?.let { reportId ->
                                        navController.navigate(Screen.HazardDetails.createRoute(reportId))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (unreadCount > 0) {
                Button(
                    onClick = { markAllRead() },
                    enabled = !isMarkingAllRead,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp).height(54.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE7F0FF), contentColor = PrimaryBlue)
                ) {
                    if (isMarkingAllRead) {
                        CircularProgressIndicator(modifier = Modifier.size(19.dp), strokeWidth = 2.dp, color = PrimaryBlue)
                    } else {
                        Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(stringResource(R.string.notifications_mark_all_read), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun NotificationFilterChip(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    badge: Int? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.clip(CircleShape)
            .background(if (selected) PrimaryBlue else Color(0xFFF7F9FD))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.White else PrimaryBlue, modifier = Modifier.size(20.dp))
        Text(title, color = if (selected) Color.White else DarkBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        badge?.let {
            Box(Modifier.size(19.dp).clip(CircleShape).background(DangerRed), contentAlignment = Alignment.Center) {
                Text(it.coerceAtMost(99).toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: NotificationDto, onClick: () -> Unit) {
    val (icon, accent, categoryLabel) = when (notification.type) {
        "REPORT_SUBMITTED" -> Triple(Icons.Default.Warning, DangerRed, stringResource(R.string.notifications_filter_reports))
        "VERIFICATION_MILESTONE" -> Triple(Icons.Default.Verified, SafetyGreen, stringResource(R.string.notifications_filter_verified))
        else -> Triple(Icons.Default.Notifications, PrimaryBlue, stringResource(R.string.notifications_filter_other))
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (notification.read) Color.White else Color(0xFFEAF2FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (notification.read) 1.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(78.dp).clip(RoundedCornerShape(20.dp))
                    .background(accent.copy(alpha = 0.08f)).padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(5.dp))
                Text(
                    categoryLabel,
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.title,
                        color = DarkBlue,
                        fontSize = 16.sp,
                        fontWeight = if (notification.read) FontWeight.SemiBold else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(notification.createdAt, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(5.dp))
                Text(notification.message, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!notification.reportId.isNullOrBlank()) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        stringResource(R.string.view_report_details),
                        color = PrimaryBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            if (!notification.read) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(10.dp).clip(CircleShape).background(PrimaryBlue))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationCardPreview() {
    RoadPulseKHTheme {
        Column(
            modifier = Modifier.fillMaxSize().background(AppBackground).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NotificationCard(
                NotificationDto(
                    id = 1L,
                    type = "REPORT_SUBMITTED",
                    title = "គ្រោះថ្នាក់ចរាចរណ៍",
                    message = "មានគ្រោះថ្នាក់ចរាចរណ៍នៅផ្លូវជាតិលេខ 6 សូមបើកបរដោយប្រុងប្រយ័ត្ន។",
                    reportId = "101",
                    reportTitle = "គ្រោះថ្នាក់ចរាចរណ៍",
                    read = false,
                    createdAt = "09:32 AM"
                ),
                onClick = {}
            )
            NotificationCard(
                NotificationDto(
                    id = 2L,
                    type = "VERIFICATION_MILESTONE",
                    title = "ផ្លូវលិចទឹក",
                    message = "ផ្លូវលិចទឹកត្រូវបានបញ្ជាក់ដោយសហគមន៍។",
                    reportId = "102",
                    reportTitle = "ផ្លូវលិចទឹក",
                    read = true,
                    createdAt = "08:45 AM"
                ),
                onClick = {}
            )
        }
    }
}
