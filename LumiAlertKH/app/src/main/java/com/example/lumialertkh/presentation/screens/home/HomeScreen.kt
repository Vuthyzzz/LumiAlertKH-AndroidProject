package com.example.lumialertkh.presentation.screens.home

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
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
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.components.BadgedIcon
import com.example.lumialertkh.presentation.components.rememberUnreadNotificationCount
import com.example.lumialertkh.notifications.NotificationPreferences
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange
import kotlinx.coroutines.launch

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()
    val hazards by hazardRepository.getHazards().collectAsState(initial = emptyList())
    val offline by hazardRepository.offline.collectAsState()
    val isOnline = rememberIsOnline()
    // Red unread badge on the header bell; re-fetched when the screen
    // re-enters composition (e.g. after returning from Notifications).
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
    val searchHint = stringResource(R.string.search_hint)
    val activeHazardsText = stringResource(R.string.active_hazards)
    val verifiedSafetyText = stringResource(R.string.verified_safety)
    val spotHazardTitle = stringResource(R.string.spot_hazard_title)
    val spotHazardDesc = stringResource(R.string.spot_hazard_desc)
    val liveMapPreview = stringResource(R.string.live_map_preview)
    val openMapText = stringResource(R.string.open_map)
    val ppHazardMap = stringResource(R.string.pp_hazard_map)
    val recentRoadHazards = stringResource(R.string.recent_road_hazards)
    val viewAllText = stringResource(R.string.view_all)
    val noHazardsSearch = stringResource(R.string.no_hazards_search)

    val filteredHazards = hazards.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.address.contains(searchQuery, ignoreCase = true) ||
                it.category.displayName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Avatar",
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = appName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "$helloPrefix${currentUser?.fullName ?: travelerText}",
                                fontSize = 13.sp,
                                color = Color(0xFFE2E8F0)
                            )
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(searchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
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

            // Quick Stats Banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = activeHazardsText,
                        value = "${hazards.count { it.status != ReportStatus.RESOLVED }}",
                        icon = Icons.Default.Warning,
                        accentColor = WarningOrange,
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = verifiedSafetyText,
                        value = "${hazards.count { it.status == ReportStatus.VERIFIED }}",
                        icon = Icons.Default.Shield,
                        accentColor = SafetyGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Action Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.Report.route) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spotHazardTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = spotHazardDesc,
                                fontSize = 12.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Report",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Map Preview Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.Map.route) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = PrimaryBlue
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = liveMapPreview,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = openMapText,
                                fontSize = 13.sp,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE2E8F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = ppHazardMap,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${hazards.size} " + stringResource(R.string.hazards_reported_near),
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Section Header: Recent Hazards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recentRoadHazards,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = viewAllText,
                        fontSize = 13.sp,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { navController.navigate(Screen.Activity.route) }
                    )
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
                    HazardCardItem(report = report) {
                        navController.navigate(Screen.HazardDetails.createRoute(report.id))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                // Category Chip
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

                // Status Badge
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
