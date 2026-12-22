package com.example.lumialertkh.presentation.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.lumialertkh.R
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay


data class BottomNavItem(
    val titleResId: Int,
    val route: String,
    val icon: ImageVector,
    val isEmphasized: Boolean = false
)

private const val TAG = "BottomNavigationBar"

@Composable
fun BottomNavigationBar(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentUser by authRepository.currentUser.collectAsState()
    val currentUserId = currentUser?.id
    val reports by hazardRepository.getHazards().collectAsState(initial = emptyList())
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    var unreadActivityCount by remember(currentUserId) { mutableIntStateOf(0) }
    var unreadChatCount by remember(currentUserId) { mutableIntStateOf(0) }

    val navItems = listOf(
        BottomNavItem(R.string.nav_home, Screen.Home.route, Icons.Default.Home),
        BottomNavItem(R.string.nav_activity, Screen.Activity.route, Icons.AutoMirrored.Filled.Assignment),
        BottomNavItem(R.string.nav_report, Screen.Report.route, Icons.Default.Add, isEmphasized = true),
        BottomNavItem(R.string.nav_chat, Screen.Chat.route, Icons.AutoMirrored.Filled.Chat),
        BottomNavItem(R.string.nav_profile, Screen.Profile.route, Icons.Default.Person)
    )

    val mainRoutes = navItems.map { it.route }
    val latestReportId = reports.mapNotNull { it.id.toLongOrNull() }.maxOrNull() ?: 0L

    LaunchedEffect(currentRoute, lifecycleOwner, hazardRepository) {
        if (currentRoute !in mainRoutes) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(30_000)
                hazardRepository.refresh()
            }
        }
    }

    LaunchedEffect(currentRoute, currentUserId, lifecycleOwner) {
        if (currentRoute !in mainRoutes) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                if (currentUserId.isNullOrBlank()) {
                    unreadChatCount = 0
                } else {
                    try {
                        unreadChatCount = ApiClient.chatApi.getUnreadCount()
                            .unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    } catch (exception: Exception) {
                        Log.w(TAG, "Could not refresh unread chat count", exception)
                    }
                }
                delay(15_000)
            }
        }
    }

    LaunchedEffect(currentUserId, currentRoute, latestReportId, reports) {
        val userId = currentUserId ?: run {
            unreadActivityCount = 0
            return@LaunchedEffect
        }
        val lastSeenId = ActivityPostReadState.lastSeenReportId(context, userId)
        if (currentRoute == Screen.Activity.route) {
            ActivityPostReadState.markSeen(context, userId, latestReportId)
            unreadActivityCount = 0
        } else if (lastSeenId != null) {
            unreadActivityCount = reports.count { report ->
                report.reporterId != userId &&
                    (report.id.toLongOrNull() ?: 0L) > lastSeenId
            }
        } else {
            unreadActivityCount = 0
        }
    }

    if (currentRoute !in mainRoutes) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = currentRoute == item.route
                val titleText = stringResource(item.titleResId)

                if (item.isEmphasized) {
                    // Central Emphasized Blue Report Button
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue)
                            .clickable {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = titleText,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    // Standard Tab Item
                    val tintColor = if (isSelected) PrimaryBlue else Color(0xFF64748B)

                    Column(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                            .padding(vertical = 4.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (
                            item.route == Screen.Activity.route ||
                            item.route == Screen.Chat.route
                        ) {
                            BadgedIcon(
                                icon = item.icon,
                                count = if (item.route == Screen.Activity.route) {
                                    unreadActivityCount
                                } else {
                                    unreadChatCount
                                },
                                tint = tintColor,
                                iconSize = 22.dp
                            )
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = titleText,
                                tint = tintColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = titleText,
                            fontSize = 11.sp,
                            color = tintColor,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

            }
        }
    }
}
