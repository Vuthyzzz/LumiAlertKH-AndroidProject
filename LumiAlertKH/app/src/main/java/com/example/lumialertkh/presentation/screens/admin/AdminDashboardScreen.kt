package com.example.lumialertkh.presentation.screens.admin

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.NetworkStatus
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.data.mock.MockHazardRepository
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.remote.AdminUserDto
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.RoleUpdateRequest
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.screens.home.StatCard
import com.example.lumialertkh.presentation.screens.home.getRoleDisplayName
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val hazards by hazardRepository.getHazards().collectAsState(initial = emptyList())
    val currentUser by authRepository.currentUser.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current.applicationContext
    val reportsForAdmin = hazards.filter { it.status == ReportStatus.UNDER_REVIEW }
    LaunchedEffect(hazardRepository) {
        while (true) {
            hazardRepository.refresh()
            delay(30_000)
        }
    }

    var users by remember { mutableStateOf<List<AdminUserDto>>(emptyList()) }
    var loadingUsers by remember { mutableStateOf(true) }
    var usersError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var savingUserId by remember { mutableStateOf<Long?>(null) }
    var menuForUserId by remember { mutableStateOf<Long?>(null) }

    val unreachableText = stringResource(R.string.server_unreachable)
    val noInternetText = stringResource(R.string.error_no_internet)
    val actionFailedText = stringResource(R.string.action_failed)
    val retryText = stringResource(R.string.retry)
    val roleLabelText = stringResource(R.string.user_role)
    val youLabelText = stringResource(R.string.you)

    val loadUsers: suspend () -> Unit = {
        loadingUsers = true
        usersError = null
        runCatching { ApiClient.userApi.getUsers() }
            .onSuccess { users = it }
            .onFailure { usersError = if (NetworkStatus.isOnline(context)) unreachableText else noInternetText }
        loadingUsers = false
    }

    LaunchedEffect(Unit) {
        loadUsers()
    }

    val changeRole: (AdminUserDto, UserRole) -> Unit = { target, role ->
        scope.launch {
            savingUserId = target.id
            actionError = null
            runCatching {
                ApiClient.userApi.updateRole(target.id, RoleUpdateRequest(role.name))
            }
                .onSuccess { updated ->
                    users = users.map { if (it.id == updated.id) updated else it }
                }
                .onFailure { actionError = actionFailedText }
            savingUserId = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.system_admin), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = stringResource(R.string.system_stats), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        title = stringResource(R.string.total_reports),
                        value = "${hazards.size}",
                        icon = Icons.Default.Report,
                        accentColor = PrimaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = stringResource(R.string.active_users),
                        value = if (loadingUsers) "…" else "${users.size}",
                        icon = Icons.Default.People,
                        accentColor = SafetyGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "${stringResource(R.string.admin_review_queue)} (${reportsForAdmin.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            if (reportsForAdmin.isEmpty()) {
                item {
                    Text(stringResource(R.string.admin_review_queue_empty), color = TextSecondary, fontSize = 13.sp)
                }
            } else {
                items(reportsForAdmin, key = { "review-${it.id}" }) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            navController.navigate(Screen.HazardDetails.createRoute(report.id))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(getCategoryDisplayName(report.category), color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(report.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(report.description, color = TextSecondary, fontSize = 12.sp, maxLines = 2)
                            Text(stringResource(R.string.open_report_review), color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }

            item {
                Text(text = stringResource(R.string.user_accounts_mgmt), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            actionError?.let { message ->
                item {
                    Text(text = message, color = DangerRed, fontSize = 13.sp)
                }
            }

            when {
                loadingUsers -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    }
                }

                usersError != null -> item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = usersError.orEmpty(), color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = {
                            scope.launch { loadUsers() }
                        }) {
                            Text(text = retryText, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> items(users, key = { it.id }) { user ->
                    val role = runCatching { UserRole.valueOf(user.role.orEmpty()) }
                        .getOrDefault(UserRole.USER)
                    val isSelf = !currentUser?.email.isNullOrBlank() &&
                            currentUser?.email.equals(user.email, ignoreCase = true)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                    text = user.name ?: "-",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = user.email ?: "-",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$roleLabelText: ${getRoleDisplayName(role)}" +
                                            if (isSelf) " ($youLabelText)" else "",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            if (savingUserId == user.id) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = PrimaryBlue
                                )
                            } else if (!isSelf) {
                                Box {
                                    Row(
                                        modifier = Modifier
                                            .clickable { menuForUserId = user.id }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = getRoleDisplayName(role),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = when (role) {
                                                UserRole.ADMIN -> DangerRed
                                                UserRole.MODERATOR -> WarningOrange
                                                else -> SafetyGreen
                                            }
                                        )
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = TextSecondary
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = menuForUserId == user.id,
                                        onDismissRequest = { menuForUserId = null }
                                    ) {
                                        UserRole.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(getRoleDisplayName(option)) },
                                                onClick = {
                                                    menuForUserId = null
                                                    if (option != role) changeRole(user, option)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardScreenPreview() {
    RoadPulseKHTheme {
        AdminDashboardScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            hazardRepository = MockHazardRepository()
        )
    }
}

