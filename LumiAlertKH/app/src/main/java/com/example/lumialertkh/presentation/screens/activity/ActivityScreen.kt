package com.example.lumialertkh.presentation.screens.activity

import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.data.mock.MockHazardRepository
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.CreateHazardCommentRequest
import com.example.lumialertkh.data.remote.CreateFriendRequest
import com.example.lumialertkh.data.remote.HazardCommentDto
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.notifications.NotificationPreferences
import com.example.lumialertkh.presentation.components.BadgedIcon
import com.example.lumialertkh.presentation.components.rememberUnreadNotificationCount
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

data class ActivityPost(
    val id: String,
    val authorName: String,
    val authorFirebaseUid: String?,
    val timestamp: String,
    val content: String,
    val likesCount: Long,
    val commentsCount: Long,
    val popularityCount: Int,
    val isOrg: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val hazards by hazardRepository.getHazards().collectAsState(initial = emptyList())
    LaunchedEffect(hazardRepository) {
        while (true) {
            hazardRepository.refresh()
            delay(30_000)
        }
    }
    val currentUser by authRepository.currentUser.collectAsState()
    val unreadNotifications = rememberUnreadNotificationCount()
    val notificationAlertsEnabled = NotificationPreferences.rememberAlertsEnabled()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var friendRelationships by remember(currentUser?.id) {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    val appName = stringResource(R.string.app_name)
    val communityActivityText = stringResource(R.string.community_activity)
    val searchActivityHint = stringResource(R.string.search_activity_hint)
    val friendRequestSentText = stringResource(R.string.activity_friend_request_sent)
    val alreadyFriendsText = stringResource(R.string.activity_already_friends)
    val friendRequestReceivedText = stringResource(R.string.friend_request_received)
    val friendRequestFailedText = stringResource(R.string.friend_request_failed)

    fun sendFriendRequest(authorFirebaseUid: String) {
        scope.launch {
            try {
                val result = ApiClient.friendApi.sendRequest(
                    CreateFriendRequest(recipientFirebaseUid = authorFirebaseUid)
                )
                friendRelationships = friendRelationships + (authorFirebaseUid to result.relationship)
                val message = when (result.relationship) {
                    "FRIENDS" -> alreadyFriendsText
                    "REQUEST_RECEIVED" -> friendRequestReceivedText
                    else -> friendRequestSentText
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(context, friendRequestFailedText, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val livePosts = remember(hazards) {
        hazards.map { report ->
            ActivityPost(
                id = report.id,
                authorName = report.reporterName,
                authorFirebaseUid = report.reporterId
                    .takeIf { it.isNotBlank() && it != "anon" },
                timestamp = report.createdAt,
                content = "${report.title}: ${report.description}",
                likesCount = 0,
                commentsCount = 0,
                popularityCount = report.confirmationCount
            )
        }
    }
    val authorUids = remember(livePosts) {
        livePosts.mapNotNull { it.authorFirebaseUid }.distinct()
    }
    LaunchedEffect(currentUser?.id, authorUids) {
        val userId = currentUser?.id ?: return@LaunchedEffect
        val unknownAuthors = authorUids.filter {
            it != userId && it !in friendRelationships
        }
        var lookupFailed = false
        for (authorUid in unknownAuthors) {
            try {
                val relationship = ApiClient.friendApi.getRelationship(authorUid).relationship
                friendRelationships = friendRelationships + (authorUid to relationship)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                friendRelationships = friendRelationships + (authorUid to "UNKNOWN")
                lookupFailed = true
            }
        }
        if (lookupFailed) {
            Toast.makeText(
                context,
                R.string.activity_relationship_load_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    val feedPosts = livePosts
    val orderedPosts = if (selectedCategoryIndex == 1) {
        feedPosts.sortedByDescending { it.popularityCount }
    } else {
        feedPosts
    }
    val filteredPosts = orderedPosts.filter {
        it.authorName.contains(searchQuery, ignoreCase = true) ||
                it.content.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 0.dp, end = 20.dp, top = 5.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically)
                    {
                        Row(

                        ) {
                            IconButton(
                                onClick = {
                                    if (!navController.popBackStack()) navController.navigate(Screen.Home.route)
                                },
                                modifier = Modifier.size(32.dp).background(Color.White, CircleShape)

                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            }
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
                                text = communityActivityText,
                                fontSize = 12.sp,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC))
        ) {
            // Category Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryChip(
                        title = stringResource(R.string.tab_activity),
                        icon = Icons.Default.Groups,
                        isSelected = selectedCategoryIndex == 0,
                        onClick = { selectedCategoryIndex = 0 }
                    )
                }
                item {
                    CategoryChip(
                        title = stringResource(R.string.tab_popular),
                        icon = Icons.Default.LocalFireDepartment,
                        isSelected = selectedCategoryIndex == 1,
                        onClick = { selectedCategoryIndex = 1 }
                    )
                }
                item {
                    CategoryChip(
                        title = stringResource(R.string.tab_favorite),
                        icon = Icons.Default.Star,
                        isSelected = selectedCategoryIndex == 2,
                        onClick = { selectedCategoryIndex = 2 }
                    )
                }
                item {
                    CategoryChip(
                        title = stringResource(R.string.tab_near_me),
                        icon = Icons.Default.LocationOn,
                        isSelected = selectedCategoryIndex == 3,
                        onClick = { selectedCategoryIndex = 3 }
                    )
                }
            }

            // Search Bar & Filter Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(searchActivityHint, fontSize = 13.sp) },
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
                    onClick = { },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Feed Post Items List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    ActivityPostCard(
                        post = post,
                        currentUserId = currentUser?.id,
                        friendRelationship = post.authorFirebaseUid
                            ?.let(friendRelationships::get)
                            ?: "LOADING",
                        onAddFriend = { authorUid -> sendFriendRequest(authorUid) },
                        onViewReport = { navController.navigate(Screen.HazardDetails.createRoute(post.id)) },
                        onViewProfile = { authorUid ->
                            navController.navigate(Screen.PublicProfile.createRoute(Uri.encode(authorUid)))
                        }
                    )
                }

                if (filteredPosts.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.no_activity_yet),
                            color = TextSecondary,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) PrimaryBlue else Color.White,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else PrimaryBlue,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else TextPrimary
            )
        }
    }
}

@Composable
private fun ActivityPostCard(
    post: ActivityPost,
    currentUserId: String?,
    friendRelationship: String,
    onAddFriend: (String) -> Unit,
    onViewReport: () -> Unit,
    onViewProfile: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reportId = post.id.toLongOrNull()
    var liked by remember(post.id) { mutableStateOf(false) }
    var likesCount by remember(post.id) { mutableLongStateOf(post.likesCount) }
    var commentsCount by remember(post.id) { mutableLongStateOf(post.commentsCount) }
    var engagementLoaded by remember(post.id) { mutableStateOf(false) }
    var engagementFailed by remember(post.id) { mutableStateOf(false) }
    var engagementAttempt by remember(post.id) { mutableIntStateOf(0) }
    var isUpdatingLike by remember(post.id) { mutableStateOf(false) }
    var showComments by remember(post.id) { mutableStateOf(false) }

    LaunchedEffect(post.id, engagementAttempt) {
        val id = reportId
        if (id == null) {
            engagementFailed = true
            return@LaunchedEffect
        }
        engagementLoaded = false
        engagementFailed = false
        try {
            val engagement = ApiClient.hazardEngagementApi.getEngagement(id)
            liked = engagement.liked
            likesCount = engagement.likesCount
            commentsCount = engagement.commentsCount
            engagementLoaded = true
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            engagementFailed = true
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Post Header: Avatar, Name, Timestamp, Privacy & Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val authorUid = post.authorFirebaseUid
                val canViewProfile = !authorUid.isNullOrBlank() && authorUid != currentUserId
                Row(
                    modifier = if (canViewProfile) {
                        Modifier.clickable { authorUid?.let(onViewProfile) }
                    } else {
                        Modifier
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (post.isOrg) Color(0xFFEF4444).copy(alpha = 0.15f) else PrimaryBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (post.isOrg) Color(0xFFEF4444) else PrimaryBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = post.authorName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.timestamp,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Public",
                                tint = TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (
                        !currentUserId.isNullOrBlank() &&
                        !authorUid.isNullOrBlank() &&
                        authorUid != currentUserId &&
                        friendRelationship == "NONE"
                    ) {
                        TextButton(
                            onClick = { onAddFriend(authorUid) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                stringResource(R.string.add_friend),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "Options",
                            tint = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Post Message Text
            Text(
                text = post.content,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary,
                lineHeight = 20.sp
            )

            TextButton(
                onClick = onViewReport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.view_report_details), color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Post Image Attachment Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Post Attachment",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reactions Bar: Likes, Comments, Shares
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        enabled = engagementLoaded && !isUpdatingLike,
                        onClick = {
                            val id = reportId ?: return@IconButton
                            scope.launch {
                                isUpdatingLike = true
                                try {
                                    val result = if (liked) {
                                        ApiClient.hazardEngagementApi.unlike(id)
                                    } else {
                                        ApiClient.hazardEngagementApi.like(id)
                                    }
                                    liked = result.liked
                                    likesCount = result.likesCount
                                    commentsCount = result.commentsCount
                                } catch (exception: CancellationException) {
                                    throw exception
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        R.string.activity_like_failed,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } finally {
                                    isUpdatingLike = false
                                }
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = stringResource(
                                if (liked) R.string.activity_unlike else R.string.activity_like
                            ),
                            tint = if (liked) PrimaryBlue else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = likesCount.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (liked) PrimaryBlue else TextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        enabled = engagementLoaded,
                        onClick = { showComments = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = stringResource(R.string.activity_comments),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = commentsCount.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                TextButton(
                    onClick = {
                        val shareText = "${post.authorName}\n${post.content}"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(
                            Intent.createChooser(
                                sendIntent,
                                context.getString(R.string.activity_share_post)
                            )
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.activity_share_post),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.activity_share_post),
                        modifier = Modifier.padding(start = 4.dp),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            if (engagementFailed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.activity_engagement_failed),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    TextButton(onClick = { engagementAttempt += 1 }) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
    if (showComments && reportId != null) {
        ActivityCommentsDialog(
            reportId = reportId,
            onDismiss = { showComments = false },
            onCommentsChanged = { commentsCount = it }
        )
    }
}

@Composable
fun ActivityCommentsDialog(
    reportId: Long,
    onDismiss: () -> Unit,
    onCommentsChanged: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var comments by remember(reportId) { mutableStateOf<List<HazardCommentDto>>(emptyList()) }
    var commentDraft by remember(reportId) { mutableStateOf("") }
    var isLoading by remember(reportId) { mutableStateOf(true) }
    var isPosting by remember(reportId) { mutableStateOf(false) }
    var failed by remember(reportId) { mutableStateOf(false) }
    var loadAttempt by remember(reportId) { mutableIntStateOf(0) }

    LaunchedEffect(reportId, loadAttempt) {
        isLoading = true
        failed = false
        try {
            comments = ApiClient.hazardEngagementApi.getComments(reportId)
            onCommentsChanged(comments.size.toLong())
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            failed = true
        } finally {
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("${stringResource(R.string.activity_comments)} (${comments.size})")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else if (failed) {
                    Text(
                        text = stringResource(R.string.activity_comment_failed),
                        color = TextSecondary
                    )
                    TextButton(onClick = { loadAttempt += 1 }) {
                        Text(stringResource(R.string.retry))
                    }
                } else if (comments.isEmpty()) {
                    Text(
                        text = stringResource(R.string.activity_no_comments),
                        color = TextSecondary
                    )
                } else {
                    comments.forEach { comment ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = comment.authorName,
                                color = DarkBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = comment.content,
                                color = TextPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it.take(1000) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.activity_write_comment)) },
                    enabled = !isPosting,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = commentDraft.isNotBlank() && !isPosting,
                onClick = {
                    scope.launch {
                        isPosting = true
                        try {
                            val posted = ApiClient.hazardEngagementApi.addComment(
                                reportId,
                                CreateHazardCommentRequest(commentDraft.trim())
                            )
                            val updated = comments + posted
                            comments = updated
                            commentDraft = ""
                            failed = false
                            onCommentsChanged(updated.size.toLong())
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                R.string.activity_comment_failed,
                                Toast.LENGTH_SHORT
                            ).show()
                        } finally {
                            isPosting = false
                        }
                    }
                }
            ) {
                Text(stringResource(R.string.activity_post_comment))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF8FAFC)
@Composable
fun ActivityScreenPreview() {
    RoadPulseKHTheme {
        ActivityScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            hazardRepository = MockHazardRepository()
        )
    }
}
