package com.example.lumialertkh.presentation.screens.hazard

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.lumialertkh.R
import com.example.lumialertkh.BuildConfig
import com.example.lumialertkh.data.model.HazardReviewAction
import com.example.lumialertkh.data.model.HazardReviewEntry
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.screens.activity.ActivityCommentsDialog
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.presentation.screens.home.getStatusDisplayName
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardDetailsScreen(
    reportId: String,
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()
    val isStaff = currentUser?.role == UserRole.MODERATOR || currentUser?.role == UserRole.ADMIN
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var report by remember { mutableStateOf<HazardReport?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }
    var reviewEntries by remember(reportId) { mutableStateOf<List<HazardReviewEntry>>(emptyList()) }
    var reviewDraft by remember(reportId) { mutableStateOf("") }
    var isReviewBusy by remember(reportId) { mutableStateOf(false) }
    var showComments by remember(reportId) { mutableStateOf(false) }

    LaunchedEffect(reportId, attempt) {
        loading = true
        loadFailed = false
        val loaded = hazardRepository.getHazardById(reportId)
        report = loaded
        loadFailed = loaded == null
        if (loaded != null) reviewEntries = hazardRepository.getReviewHistory(reportId)
        loading = false
    }

    val hazardDetailsText = stringResource(R.string.hazard_details)
    val loadingDetailsText = stringResource(R.string.loading_details)
    val loadFailedText = stringResource(R.string.load_failed)
    val retryText = stringResource(R.string.retry)
    val descriptionText = stringResource(R.string.description)
    val reportedByText = stringResource(R.string.reported_by)
    val communityConfirmationsText = stringResource(R.string.community_confirmations)
    val helpVerifyText = stringResource(R.string.help_community_verify)
    val verifyActionText = stringResource(R.string.verify_hazard_action)
    val locationGpsText = stringResource(R.string.location_gps)
    val actionFailedText = stringResource(R.string.action_failed)
    val staffNoteHint = stringResource(R.string.review_note_hint)
    val requiredNoteText = stringResource(R.string.review_note_required)
    val shareTitle = stringResource(R.string.activity_share_post)
    val shareReportText = stringResource(R.string.share_report)
    val reviewSubmittedText = stringResource(R.string.review_action_saved)

    val submitReviewAction: (HazardReviewAction) -> Unit = { action ->
        scope.launch {
            if (reviewDraft.isBlank()) {
                snackbarHostState.showSnackbar(requiredNoteText)
            } else {
                isReviewBusy = true
                val success = hazardRepository.submitReviewAction(reportId, action, reviewDraft.trim())
                isReviewBusy = false
                if (success) {
                    reviewDraft = ""
                    snackbarHostState.showSnackbar(reviewSubmittedText)
                    attempt++
                } else {
                    snackbarHostState.showSnackbar(actionFailedText)
                }
            }
        }
    }
    val currentReport = report

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(hazardDetailsText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
                    IconButton(onClick = {
                        val shareableReport = report
                        if (shareableReport != null) {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${shareableReport.title}\n${shareableReport.description}\n${shareableReport.address}")
                            }
                            context.startActivity(Intent.createChooser(intent, shareTitle))
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = shareReportText, tint = Color.White)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        },
        bottomBar = {
            val bottomReport = report
            val moderatorAction = currentUser?.role == UserRole.MODERATOR && bottomReport?.status == ReportStatus.SUBMITTED
            val adminReview = currentUser?.role == UserRole.ADMIN && bottomReport?.status == ReportStatus.UNDER_REVIEW
            val adminComplete = currentUser?.role == UserRole.ADMIN && bottomReport?.status == ReportStatus.VERIFIED
            if (bottomReport != null && (moderatorAction || adminReview || adminComplete)) {
                androidx.compose.material3.Surface(
                    modifier = Modifier.navigationBarsPadding().imePadding(),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = reviewDraft,
                            onValueChange = { reviewDraft = it.take(2000) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(when {
                                    moderatorAction -> staffNoteHint
                                    adminReview -> stringResource(R.string.admin_decision_note_hint)
                                    else -> stringResource(R.string.completion_reply_hint)
                                })
                            },
                            enabled = !isReviewBusy,
                            minLines = 1,
                            maxLines = 2
                        )
                        when {
                            moderatorAction -> Button(
                                onClick = { submitReviewAction(HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW) },
                                enabled = !isReviewBusy && reviewDraft.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text(stringResource(R.string.submit_for_admin_review), color = Color.White)
                            }
                            adminReview -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { submitReviewAction(HazardReviewAction.APPROVE) },
                                    enabled = !isReviewBusy && reviewDraft.isNotBlank(),
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                                ) { Text(stringResource(R.string.verify), color = Color.White) }
                                androidx.compose.material3.OutlinedButton(
                                    onClick = { submitReviewAction(HazardReviewAction.REJECT) },
                                    enabled = !isReviewBusy && reviewDraft.isNotBlank(),
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.reject), color = DangerRed) }
                            }
                            adminComplete -> Button(
                                onClick = { submitReviewAction(HazardReviewAction.COMPLETE) },
                                enabled = !isReviewBusy && reviewDraft.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkBlue)
                            ) {
                                Text(stringResource(R.string.mark_resolved), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(loadingDetailsText, color = TextSecondary)
                }
            }
        } else if (currentReport == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = loadFailedText,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { attempt++ }) {
                        Text(
                            text = retryText,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            val catName = getCategoryDisplayName(currentReport.category)
            val statusName = getStatusDisplayName(currentReport.status)
            val statusColor = when (currentReport.status) {
                ReportStatus.VERIFIED, ReportStatus.RESOLVED -> SafetyGreen
                ReportStatus.REJECTED -> DangerRed
                ReportStatus.UNDER_REVIEW -> Color(0xFFF59E0B)
                ReportStatus.SUBMITTED -> PrimaryBlue
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Category & Status Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryBlue.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = catName,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusName,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = currentReport.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                if (currentReport.imageUrls.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(currentReport.imageUrls) { imageUrl ->
                            val imageModel = when {
                                imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("content://") -> imageUrl
                                else -> BuildConfig.API_BASE_URL.trimEnd('/') + "/" + imageUrl.trimStart('/')
                            }
                            AsyncImage(
                                model = imageModel,
                                contentDescription = stringResource(R.string.report_photo),
                                modifier = Modifier.size(width = 240.dp, height = 170.dp).clip(RoundedCornerShape(14.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                    }
                }

                // Location Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = currentReport.address, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                            Text(text = "$locationGpsText: ${currentReport.latitude}, ${currentReport.longitude}", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }

                // Description
                Text(text = descriptionText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                Text(text = currentReport.description, fontSize = 14.sp, color = TextSecondary)

                TextButton(onClick = { showComments = true }) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = PrimaryBlue)
                    Text(stringResource(R.string.activity_comments), modifier = Modifier.padding(start = 6.dp))
                }

                // Reporter & Date Info
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "$reportedByText${currentReport.reporterName}", fontSize = 12.sp, color = TextSecondary)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = currentReport.createdAt, fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Verification Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SafetyGreen.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafetyGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${currentReport.confirmationCount} $communityConfirmationsText",
                                fontWeight = FontWeight.Bold,
                                color = SafetyGreen
                            )
                        }
                        Text(
                            text = helpVerifyText,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isStaff && currentReport.status != ReportStatus.RESOLVED &&
                            currentReport.status != ReportStatus.REJECTED
                        ) {
                            Button(
                                onClick = {
                                    navController.navigate(Screen.CommunityVerification.createRoute(currentReport.id))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                            ) {
                                Text(verifyActionText, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (reviewEntries.isNotEmpty()) {
                    Text(stringResource(R.string.review_history), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    reviewEntries.forEach { entry ->
                        val actionLabel = when (entry.action) {
                            HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW -> stringResource(R.string.review_action_submitted)
                            HazardReviewAction.APPROVE -> stringResource(R.string.review_action_approved)
                            HazardReviewAction.REJECT -> stringResource(R.string.review_action_rejected)
                            HazardReviewAction.COMPLETE -> stringResource(R.string.review_action_completed)
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("${entry.actorName} · $actionLabel", fontWeight = FontWeight.Bold, color = DarkBlue, fontSize = 13.sp)
                                Text(entry.createdAt, color = TextSecondary, fontSize = 11.sp)
                                Text(entry.message, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.padding(top = 5.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    if (showComments && currentReport != null) {
        currentReport.id.toLongOrNull()?.let { numericId ->
            ActivityCommentsDialog(
                reportId = numericId,
                onDismiss = { showComments = false },
                onCommentsChanged = { }
            )
        }
    }
}
