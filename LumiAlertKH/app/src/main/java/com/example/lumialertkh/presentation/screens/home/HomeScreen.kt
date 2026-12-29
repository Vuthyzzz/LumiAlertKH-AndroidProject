package com.example.lumialertkh.presentation.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.rememberIsOnline
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.data.mock.MockHazardRepository
import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.notifications.NotificationPreferences
import com.example.lumialertkh.presentation.components.BadgedIcon
import com.example.lumialertkh.presentation.components.rememberUnreadNotificationCount
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@Composable
fun getCategoryDisplayName(category: HazardCategoryEnum): String {
    return when (category) {
        HazardCategoryEnum.FLOOD -> stringResource(R.string.cat_flood)
        HazardCategoryEnum.POTHOLE -> stringResource(R.string.cat_pothole)
        HazardCategoryEnum.OBSTACLE -> stringResource(R.string.cat_obstacle)
        HazardCategoryEnum.CONSTRUCTION -> stringResource(R.string.cat_construction)
        HazardCategoryEnum.ACCIDENT_OBSTRUCTION -> stringResource(R.string.cat_accident)
        HazardCategoryEnum.OTHER -> stringResource(R.string.cat_other)
    }
}

@Composable
fun getStatusDisplayName(status: ReportStatus): String {
    return when (status) {
        ReportStatus.SUBMITTED -> stringResource(R.string.status_submitted)
        ReportStatus.UNDER_REVIEW -> stringResource(R.string.status_under_review)
        ReportStatus.VERIFIED -> stringResource(R.string.status_verified)
        ReportStatus.RESOLVED -> stringResource(R.string.status_resolved)
        ReportStatus.REJECTED -> stringResource(R.string.status_rejected)
    }
}

@Composable
fun getRoleDisplayName(role: UserRole): String {
    return when (role) {
        UserRole.USER -> stringResource(R.string.role_user)
        UserRole.MODERATOR -> stringResource(R.string.role_mod)
        UserRole.ADMIN -> stringResource(R.string.role_admin)
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun HazardCardItem(
    report: HazardReport,
    onClick: () -> Unit
) {
    val statusColor = when (report.status) {
        ReportStatus.VERIFIED -> SafetyGreen
        ReportStatus.UNDER_REVIEW -> WarningOrange
        ReportStatus.RESOLVED -> Color(0xFF64748B)
        else -> PrimaryBlue
    }

    val categoryName = getCategoryDisplayName(report.category)
    val statusName = getStatusDisplayName(report.status)
    val confirmationsSuffix = stringResource(R.string.confirmations_suffix)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlue.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = categoryName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = report.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = report.description,
                fontSize = 13.sp,
                color = TextSecondary,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.address,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Text(
                    text = "${report.confirmationCount} $confirmationsSuffix",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SafetyGreen
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()
    val hazards by hazardRepository.getHazards().collectAsState(initial = emptyList())
    LaunchedEffect(hazardRepository) {
        while (true) {
            hazardRepository.refresh()
            delay(30_000)
        }
    }
    val offline by hazardRepository.offline.collectAsState()
    val isOnline = rememberIsOnline()
    val unreadNotifications = rememberUnreadNotificationCount()
    val notificationAlertsEnabled = NotificationPreferences.rememberAlertsEnabled()
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val serverUnreachableText = stringResource(R.string.server_unreachable)
    val noInternetText = stringResource(R.string.error_no_internet)
    val retryText = stringResource(R.string.retry)

    val appName = stringResource(R.string.app_name)
    val travelerText = stringResource(R.string.traveler)
    val helloPrefix = stringResource(R.string.hello_prefix)
    val searchEmergencyHint = stringResource(R.string.search_emergency_hint)
    val latestActivitiesText = stringResource(R.string.latest_activities)
    val seeAllText = stringResource(R.string.see_all)
    val noHazardsSearch = stringResource(R.string.no_hazards_search)

    val filteredHazards = hazards.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.address.contains(searchQuery, ignoreCase = true) ||
                it.category.displayName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Box {
                Image(
                    painter = painterResource(R.drawable.home_top_app_bar),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,


                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(DarkBlue.copy(alpha = 0.42f))


                )

            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) { Box(
                            modifier = Modifier.size(44.dp)


                        ) {
                            Box(
                                modifier = Modifier

                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                val profileImage = currentUser?.profileImageUrl
                                if (!profileImage.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profileImage,
                                        contentDescription = currentUser?.fullName ?: travelerText,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = travelerText,
                                        tint = Color.White
                                    )
                                }
                            }
//                            // Green verified checkmark badge
//                            Box(
//                                modifier = Modifier
//                                    .size(16.dp)
//                                    .align(Alignment.BottomEnd)
//                                    .clip(CircleShape)
//                                    .background(Color(0xFF10B981)),
//                                contentAlignment = Alignment.Center
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.CheckCircle,
//                                    contentDescription = "Verified",
//                                    tint = Color.White,
//                                    modifier = Modifier.size(12.dp)
//                                )
//                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = appName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$helloPrefix${currentUser?.fullName ?: travelerText}",
                                    fontSize = 16.sp,
                                    color = Color(0xFFE2E8F0)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    if (notificationAlertsEnabled.value) {
                        IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                            BadgedIcon(
                                icon = Icons.Default.Notifications,
                                count = unreadNotifications,
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. Search Bar & Map Launch Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(searchEmergencyHint, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryBlue) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    IconButton(
                        onClick = { navController.navigate(Screen.Map.route) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Map",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Server connection banner
            if (offline) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E5))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isOnline) serverUnreachableText else noInternetText,
                                color = WarningOrange,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    scope.launch { hazardRepository.refresh() }
                                }
                            ) {
                                Text(
                                    text = retryText,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. Interactive Map Hero Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.Map.route) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFE0F2FE),
                                        Color(0xFFDCFCE7),
                                        Color(0xFFFEE2E2)
                                    )
                                )
                            )
                    ) {
                        // Simulated Map Pins
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue)
                            )
                        }

                        // Pins
                        MapPinIcon(
                            icon = Icons.Default.Warning,
                            color = Color(0xFFEF4444),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 50.dp, top = 40.dp)
                        )
                        MapPinIcon(
                            icon = Icons.Default.Warning,
                            color = WarningOrange,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 60.dp, top = 30.dp)
                        )
                        MapPinIcon(
                            icon = Icons.Default.CheckCircle,
                            color = Color(0xFF10B981),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 70.dp, bottom = 40.dp)
                        )
                        MapPinIcon(
                            icon = Icons.Default.Warning,
                            color = Color(0xFFEF4444),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 30.dp)
                        )

                        // Top-Left Dropdown Pill: [Pin] Phnom Penh ∨
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Text("Phnom Penh", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = DarkBlue, modifier = Modifier.size(14.dp))
                            }
                        }

                        // Top-Right Live Map Button
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clickable { navController.navigate(Screen.Map.route) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Text(stringResource(R.string.live_map_preview), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }

                        // Bottom-Right Locator FAB
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 3.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Location",
                                tint = DarkBlue,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                    }
                }
            }

            // 3. Emergency Alert Banner Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Siren Icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alert",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFEF4444))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.emergency_alert),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text("2 mins ago", fontSize = 10.sp, color = Color(0xFFEF4444))
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = stringResource(R.string.emergency_alert_title),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlue
                            )
                            Text(
                                text = stringResource(R.string.emergency_alert_desc),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 4. 4-Grid Statistics Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCardGridItem(
                            title = stringResource(R.string.active_alerts),
                            value = "${hazards.count { it.status != ReportStatus.RESOLVED }}",
                            icon = Icons.Default.Warning,
                            bgColor = Color(0xFFFEF2F2),
                            accentColor = Color(0xFFEF4444),
                            modifier = Modifier.weight(1f)
                        )
                        StatCardGridItem(
                            title = stringResource(R.string.total_reports),
                            value = hazards.size.toString(),
                            icon = Icons.Default.Warning,
                            bgColor = Color(0xFFEFF6FF),
                            accentColor = PrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. 4 Quick Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionButton(
                        title = stringResource(R.string.report_emergency),
                        icon = Icons.Default.NotificationsActive,
                        bgColor = Color(0xFFFEF2F2),
                        tint = Color(0xFFEF4444),
                        onClick = { navController.navigate(Screen.Report.route) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = stringResource(R.string.chat_community),
                        icon = Icons.AutoMirrored.Filled.Chat,
                        bgColor = Color(0xFFEFF6FF),
                        tint = PrimaryBlue,
                        onClick = { navController.navigate(Screen.Chat.route) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = stringResource(R.string.security_tips),
                        icon = Icons.Default.CheckCircle,
                        bgColor = Color(0xFFECFDF5),
                        tint = Color(0xFF10B981),
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = stringResource(R.string.emergency_contacts),
                        icon = Icons.Default.ContactPhone,
                        bgColor = Color(0xFFFFF7ED),
                        tint = WarningOrange,
                        onClick = { navController.navigate(Screen.EmergencyHotlines.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 6. Section Header: Latest Activities
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = latestActivitiesText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { navController.navigate(Screen.Activity.route) }
                    ) {
                        Text(
                            text = seeAllText,
                            fontSize = 13.sp,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Hazard Cards List
            if (filteredHazards.isEmpty()) {
                item {
                    Text(
                        text = noHazardsSearch,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(filteredHazards) { report ->
                    LatestActivityCardItem(report = report) {
                        navController.navigate(Screen.HazardDetails.createRoute(report.id))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun MapPinIcon(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun StatCardGridItem(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
fun LatestActivityCardItem(
    report: HazardReport,
    onClick: () -> Unit
) {
    val categoryName = getCategoryDisplayName(report.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryBlue)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = categoryName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = report.createdAt,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = report.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = report.description,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("👍 ${report.confirmationCount}", fontSize = 11.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Map Snippet Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "1.2 km",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC)
@Composable
fun HomeScreenPreview() {
    RoadPulseKHTheme {
        HomeScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            hazardRepository = MockHazardRepository()
        )
    }
}
