package com.example.lumialertkh.presentation.screens.moderator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.rememberIsOnline
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeratorDashboardScreen(
    navController: NavController,
    hazardRepository: HazardRepository
) {
    val hazards by hazardRepository.getHazards().collectAsState(initial = emptyList())
    val offline by hazardRepository.offline.collectAsState()
    val isOnline = rememberIsOnline()
    val pendingReports = hazards.filter { it.status == ReportStatus.SUBMITTED || it.status == ReportStatus.UNDER_REVIEW }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val actionFailedText = stringResource(R.string.action_failed)
    val serverUnreachableText = stringResource(R.string.server_unreachable)
    val noInternetText = stringResource(R.string.error_no_internet)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mod_queue), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                Text(
                    text = "${stringResource(R.string.pending_approvals)} (${pendingReports.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            if (offline) {
                item {
                    Text(
                        text = if (isOnline) serverUnreachableText else noInternetText,
                        color = DangerRed,
                        fontSize = 12.sp
                    )
                }
            }

            if (pendingReports.isEmpty()) {
                item {
                    Text(text = stringResource(R.string.all_reviewed), color = SafetyGreen, fontWeight = FontWeight.Bold)
                }
            } else {
                items(pendingReports) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = getCategoryDisplayName(report.category), color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = report.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                            Text(text = report.address, fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = report.description, fontSize = 13.sp, color = TextSecondary)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val success = hazardRepository.updateReportStatus(
                                                report.id,
                                                ReportStatus.VERIFIED
                                            )
                                            if (!success) {
                                                snackbarHostState.showSnackbar(actionFailedText)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.verify), color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val success = hazardRepository.updateReportStatus(
                                                report.id,
                                                ReportStatus.REJECTED
                                            )
                                            if (!success) {
                                                snackbarHostState.showSnackbar(actionFailedText)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = DangerRed)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.reject), color = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
