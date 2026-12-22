package com.example.lumialertkh.presentation.screens.profile

import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lumialertkh.R
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.CreateFriendRequest
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.presentation.screens.home.getStatusDisplayName
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    firebaseUid: String,
    currentUserId: String?,
    navController: NavController,
    hazardRepository: HazardRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allReports by hazardRepository.getHazards().collectAsState(initial = emptyList())
    var friendCount by remember(firebaseUid) { mutableStateOf<Long?>(null) }
    var friendCountFailed by remember(firebaseUid) { mutableStateOf(false) }
    var friendCountAttempt by remember(firebaseUid) { mutableIntStateOf(0) }
    var relationship by remember(firebaseUid, currentUserId) { mutableStateOf<String?>(null) }
    var relationshipFailed by remember(firebaseUid, currentUserId) { mutableStateOf(false) }
    var relationshipAttempt by remember(firebaseUid, currentUserId) { mutableIntStateOf(0) }
    var isSendingFriendRequest by remember(firebaseUid, currentUserId) { mutableStateOf(false) }
    val reports = remember(allReports, firebaseUid) {
        allReports
            .filter { it.reporterId == firebaseUid }
            .sortedByDescending { it.createdAt }
    }
    LaunchedEffect(firebaseUid, friendCountAttempt) {
        friendCount = null
        friendCountFailed = false
        try {
            friendCount = ApiClient.friendApi.getPublicFriendCount(firebaseUid)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            friendCountFailed = true
        }
    }
    LaunchedEffect(firebaseUid, currentUserId, relationshipAttempt) {
        if (currentUserId.isNullOrBlank() || currentUserId == firebaseUid) {
            relationship = null
            return@LaunchedEffect
        }
        relationship = null
        relationshipFailed = false
        try {
            relationship = ApiClient.friendApi.getRelationship(firebaseUid).relationship
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            relationshipFailed = true
        }
    }
    val memberName = reports.firstOrNull()?.reporterName
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.public_profile)
    val confirmations = reports.sumOf { it.confirmationCount }
    val rejections = reports.sumOf { it.rejectionCount }
    val totalVotes = confirmations + rejections
    val rating = if (totalVotes > 0) {
        String.format(Locale.getDefault(), "%.1f / 5", confirmations * 5.0 / totalVotes)
    } else {
        stringResource(R.string.public_no_rating)
    }
    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.public_profile),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_home),
                            tint = Color.White
                        )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = memberName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.public_member),
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        if (!currentUserId.isNullOrBlank() && currentUserId != firebaseUid) {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (relationshipFailed) {
                                Text(
                                    text = stringResource(R.string.friend_request_failed),
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                                TextButton(onClick = { relationshipAttempt += 1 }) {
                                    Text(stringResource(R.string.retry))
                                }
                            } else if (relationship == null) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = PrimaryBlue
                                )
                            } else {
                                val relationshipLabel = when (relationship) {
                                    "FRIENDS" -> stringResource(R.string.activity_already_friends)
                                    "REQUEST_SENT" -> stringResource(R.string.activity_friend_request_sent)
                                    "REQUEST_RECEIVED" -> stringResource(R.string.friend_request_received)
                                    else -> stringResource(R.string.add_friend)
                                }
                                Button(
                                    enabled = relationship == "NONE" && !isSendingFriendRequest,
                                    onClick = {
                                        scope.launch {
                                            isSendingFriendRequest = true
                                            try {
                                                relationship = ApiClient.friendApi.sendRequest(
                                                    CreateFriendRequest(
                                                        recipientFirebaseUid = firebaseUid
                                                    )
                                                ).relationship
                                            } catch (exception: CancellationException) {
                                                throw exception
                                            } catch (_: Exception) {
                                                Toast.makeText(
                                                    context,
                                                    R.string.friend_request_failed,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } finally {
                                                isSendingFriendRequest = false
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryBlue
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (relationship == "NONE") {
                                            Icons.Default.PersonAdd
                                        } else {
                                            Icons.Default.Check
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = relationshipLabel,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PublicProfileStat(
                                value = friendCount?.toString() ?: if (friendCountFailed) "—" else "…",
                                label = stringResource(R.string.public_friends_following),
                                modifier = Modifier.weight(1f)
                            )
                            PublicProfileStat(
                                value = rating,
                                label = stringResource(R.string.public_rating),
                                modifier = Modifier.weight(1f)
                            )
                            PublicProfileStat(
                                value = reports.size.toString(),
                                label = stringResource(R.string.public_reports),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = stringResource(R.string.public_rating_explanation),
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        if (friendCountFailed) {
                            Text(
                                text = stringResource(R.string.public_friend_count_failed),
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Button(
                                onClick = { friendCountAttempt += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text(stringResource(R.string.retry), color = Color.White)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.public_recent_activity),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (reports.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.public_no_reports),
                        color = TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    )
                }
            } else {
                items(reports, key = { it.id }) { report ->
                    PublicReportCard(
                        report = report,
                        onClick = {
                            navController.navigate(
                                Screen.HazardDetails.createRoute(Uri.encode(report.id))
                            )
                        }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PublicProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Text(text = label, fontSize = 10.sp, color = TextSecondary, maxLines = 2)
    }
}

@Composable
private fun PublicReportCard(report: HazardReport, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = report.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = getCategoryDisplayName(report.category),
                fontSize = 13.sp,
                color = PrimaryBlue
            )
            Text(
                text = report.description,
                fontSize = 14.sp,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = report.address,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            Text(
                text = "${getStatusDisplayName(report.status)} · ${report.confirmationCount}",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
