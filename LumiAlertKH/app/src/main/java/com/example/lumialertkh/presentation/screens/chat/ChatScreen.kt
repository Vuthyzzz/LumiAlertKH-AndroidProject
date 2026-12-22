package com.example.lumialertkh.presentation.screens.chat

import android.widget.Toast
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.ChatMessageDto
import com.example.lumialertkh.data.remote.ChatMessageRequest
import com.example.lumialertkh.data.remote.CreateFriendRequest
import com.example.lumialertkh.data.remote.FriendDto
import com.example.lumialertkh.data.remote.FriendRequestDecision
import com.example.lumialertkh.data.remote.FriendRequestDto
import com.example.lumialertkh.data.remote.FriendSearchDto
import com.example.lumialertkh.presentation.components.BadgedIcon
import com.example.lumialertkh.presentation.components.rememberUnreadNotificationCount
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

private const val TAG = "ChatScreen"

private data class PersonalConversation(
    val id: String,
    val friendName: String,
    val lastMessage: String,
    val timestamp: String,
    val unreadCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val senderName: String,
    val message: String,
    val timestamp: String,
    val isMe: Boolean = false,
    val isVoiceMessage: Boolean = false
)

@Composable
fun ChatScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var inputMessage by remember { mutableStateOf("") }
    var selectedFriendId by remember { mutableStateOf<Long?>(null) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var friends by remember { mutableStateOf<List<FriendDto>>(emptyList()) }
    var unreadByFriend by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var incomingRequests by remember { mutableStateOf<List<FriendRequestDto>>(emptyList()) }
    var messages by remember { mutableStateOf<List<ChatMessageDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMessages by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var unreadCountError by remember { mutableStateOf(false) }
    var messageError by remember { mutableStateOf(false) }

    val unreadCount = rememberUnreadNotificationCount()
    val addFriendText = stringResource(R.string.add_friend)
    val failedText = stringResource(R.string.chat_load_failed)
    val requestFailedText = stringResource(R.string.friend_request_failed)
    val requestSentText = stringResource(R.string.friend_request_sent)
    val messageFailedText = stringResource(R.string.chat_send_failed)
    val searchTitle = stringResource(R.string.add_friend_dialog_title)

    suspend fun refreshUnreadCounts() {
        try {
            unreadByFriend = ApiClient.chatApi.getUnreadByConversation()
                .associate { it.friendId to it.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt() }
            unreadCountError = false
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            unreadCountError = true
            Log.w(TAG, "Could not refresh unread counts by conversation", exception)
        }
    }

    suspend fun refreshFriends() {
        friends = ApiClient.friendApi.getFriends()
        incomingRequests = ApiClient.friendApi.getIncomingRequests()
        refreshUnreadCounts()
        if (selectedFriendId != null && friends.none { it.id == selectedFriendId }) {
            selectedFriendId = null
        }
        loadError = false
    }

    LaunchedEffect(Unit) {
        try {
            refreshFriends()
        } catch (_: Exception) {
            loadError = true
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(selectedFriendId) {
        val friendId = selectedFriendId ?: run {
            messages = emptyList()
            if (friends.isNotEmpty()) {
                refreshUnreadCounts()
            }
            return@LaunchedEffect
        }
        isLoadingMessages = true
        messageError = false
        while (true) {
            try {
                messages = ApiClient.chatApi.getMessages(friendId)
                unreadByFriend = unreadByFriend - friendId
                messageError = false
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                messageError = true
            } finally {
                isLoadingMessages = false
            }
            delay(5_000)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            refreshUnreadCounts()
        }
    }

    val filteredFriends = friends.filter { it.name.contains(query, ignoreCase = true) }
    val selectedFriend = friends.firstOrNull { it.id == selectedFriendId }

    BackHandler(enabled = selectedFriend != null) {
        selectedFriendId = null
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF005DC7), Color(0xFF0075FF))))
                .statusBarsPadding()
                .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(R.string.messenger_title),
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (selectedFriend == null) {
                IconButton(onClick = { showAddFriendDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = addFriendText,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = {
                    scope.launch {
                        isLoading = true
                        try {
                            refreshFriends()
                        } catch (_: Exception) {
                            loadError = true
                        } finally {
                            isLoading = false
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh_friends),
                        tint = Color.White
                    )
                }
            }

            IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                BadgedIcon(
                    icon = Icons.Default.Notifications,
                    count = unreadCount,
                    tint = Color.White,
                    iconSize = 26.dp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
        ) {
            if (loadError) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(failedText, color = TextSecondary)
                    Button(onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                refreshFriends()
                            } catch (_: Exception) {
                                loadError = true
                            } finally {
                                isLoading = false
                            }
                        }
                    }) { Text(stringResource(R.string.retry)) }
                }
            } else if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                if (selectedFriend == null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (incomingRequests.isNotEmpty()) {
                            item {
                                Text(
                                    stringResource(R.string.friend_requests),
                                    modifier = Modifier.padding(start = 18.dp, top = 12.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlue
                                )
                            }
                            items(incomingRequests, key = { "request-${it.id}" }) { request ->
                                FriendRequestRow(
                                    request = request,
                                    onDecision = { accept ->
                                        scope.launch {
                                            try {
                                                ApiClient.friendApi.decideRequest(
                                                    request.id,
                                                    FriendRequestDecision(if (accept) "ACCEPTED" else "DECLINED")
                                                )
                                                refreshFriends()
                                            } catch (_: Exception) {
                                                Toast.makeText(context, requestFailedText, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        if (unreadCountError) {
                            item {
                                Text(
                                    stringResource(R.string.chat_unread_count_failed),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (friends.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(44.dp))
                                    Text(stringResource(R.string.no_friends_yet), color = DarkBlue, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.no_friends_description), color = TextSecondary)
                                    Button(onClick = { showAddFriendDialog = true }) {
                                        Text(addFriendText)
                                    }
                                }
                            }
                        } else {
                            item {
                                Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    OutlinedTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        placeholder = { Text(stringResource(R.string.chat_search_placeholder), fontSize = 13.sp) },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    )
                                }
                            }
                            items(filteredFriends, key = { it.id }) { friend ->
                                PersonalConversationRow(
                                    conversation = PersonalConversation(
                                        id = friend.id.toString(),
                                        friendName = friend.name,
                                        lastMessage = "",
                                        timestamp = "",
                                        unreadCount = unreadByFriend[friend.id] ?: 0
                                    ),
                                    selected = false,
                                    onClick = { selectedFriendId = friend.id }
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))
                    ) {
                        PersonalThreadHeader(
                            friendName = selectedFriend.name,
                            onBack = { selectedFriendId = null }
                        )
                        if (isLoadingMessages && messages.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                androidx.compose.material3.CircularProgressIndicator()
                            }
                        } else {
                            if (messageError) {
                                Text(messageFailedText, color = TextSecondary, modifier = Modifier.padding(8.dp))
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(messages, key = { it.id }) { message ->
                                    PersonalChatMessageBubble(
                                        ChatMessage(
                                            id = message.id.toString(),
                                            senderName = message.senderName,
                                            message = message.message,
                                            timestamp = message.createdAt.take(16).replace('T', ' '),
                                            isMe = message.mine
                                        )
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.weight(1f).clip(CircleShape).background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                BasicTextField(
                                    value = inputMessage,
                                    onValueChange = { inputMessage = it },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 14.sp),
                                    decorationBox = { innerTextField ->
                                        Box {
                                            if (inputMessage.isEmpty()) {
                                                Text(stringResource(R.string.chat_placeholder), color = TextSecondary, fontSize = 14.sp)
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                enabled = inputMessage.isNotBlank() && !isLoadingMessages,
                                onClick = {
                                    val friendId = selectedFriend.id
                                    val text = inputMessage.trim()
                                    scope.launch {
                                        try {
                                            val sent = ApiClient.chatApi.sendMessage(friendId, ChatMessageRequest(text))
                                            messages = messages + sent
                                            inputMessage = ""
                                        } catch (_: Exception) {
                                            Toast.makeText(context, messageFailedText, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(PrimaryBlue)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.chat_send), tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFriendDialog) {
        AddFriendDialog(
            onDismiss = { showAddFriendDialog = false },
            onRequestSent = {
                scope.launch {
                    try {
                        refreshFriends()
                        Toast.makeText(context, requestSentText, Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, requestFailedText, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun PersonalConversationRow(
    conversation: PersonalConversation,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFFEFF6FF) else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(46.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = conversation.friendName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (conversation.timestamp.isNotBlank()) {
                    Text(
                        text = conversation.timestamp,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = conversation.lastMessage.ifBlank { stringResource(R.string.tap_to_chat) },
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (conversation.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = conversation.unreadCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalThreadHeader(
    friendName: String,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_to_chat_list),
                        tint = DarkBlue
                    )
                }
                Box(modifier = Modifier.size(36.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = friendName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                }
            }

        }
    }
}

@Composable
private fun PersonalChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!message.isMe) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isMe) 18.dp else 4.dp,
                bottomEnd = if (message.isMe) 4.dp else 18.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isMe) PrimaryBlue else Color(0xFFF0F3FA)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth(0.78f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (!message.isMe) {
                    Text(
                        text = message.senderName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                Text(
                    text = message.message,
                    fontSize = 13.sp,
                    color = if (message.isMe) Color.White else TextPrimary
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.timestamp,
                        fontSize = 9.sp,
                        color = if (message.isMe) Color.White.copy(alpha = 0.75f) else TextSecondary
                    )
                    if (message.isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendRequestRow(
    request: FriendRequestDto,
    onDecision: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue)
        Text(
            request.requesterName,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            color = DarkBlue,
            fontWeight = FontWeight.Medium
        )
        Text(
            stringResource(R.string.accept_friend_request),
            modifier = Modifier.clickable { onDecision(true) }.padding(8.dp),
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.decline_friend_request),
            modifier = Modifier.clickable { onDecision(false) }.padding(8.dp),
            color = TextSecondary
        )
    }
}

@Composable
private fun AddFriendDialog(
    onDismiss: () -> Unit,
    onRequestSent: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var contact by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FriendSearchDto>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf(false) }
    var requestError by remember { mutableStateOf(false) }
    val dialogTitle = stringResource(R.string.add_friend_dialog_title)
    val inputHint = stringResource(R.string.friend_name_or_phone)
    val searchText = stringResource(R.string.search_users)
    val cancelText = stringResource(R.string.cancel)
    val requestSentText = stringResource(R.string.friend_request_sent)
    val requestFailedText = stringResource(R.string.friend_request_failed)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = dialogTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.friend_search_help), color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = contact,
                    onValueChange = {
                        contact = it
                        results = emptyList()
                        hasSearched = false
                    },
                    label = { Text(inputHint, fontSize = 13.sp) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
                if (isSearching) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp)
                    )
                }
                if (searchError || requestError) {
                    Text(requestFailedText, color = Color(0xFFB91C1C), fontSize = 12.sp)
                }
                if (hasSearched && !isSearching && results.isEmpty() && !searchError) {
                    Text(stringResource(R.string.no_friend_search_results), color = TextSecondary, fontSize = 13.sp)
                }
                results.forEach { result ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(result.name, color = DarkBlue, fontWeight = FontWeight.Bold)
                            Text(
                                when (result.relationship) {
                                    "FRIENDS" -> stringResource(R.string.already_friends)
                                    "REQUEST_SENT" -> stringResource(R.string.friend_request_pending)
                                    "REQUEST_RECEIVED" -> stringResource(R.string.friend_request_received)
                                    else -> ""
                                },
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (result.relationship == "NONE") {
                            Text(
                                stringResource(R.string.send_friend_request),
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        try {
                                            val requestResult = ApiClient.friendApi.sendRequest(
                                                CreateFriendRequest(recipientId = result.id)
                                            )
                                            results = results.map {
                                                if (it.id == result.id) {
                                                    it.copy(relationship = requestResult.relationship)
                                                } else {
                                                    it
                                                }
                                            }
                                            requestError = false
                                            val statusText = when (requestResult.relationship) {
                                                "FRIENDS" -> context.getString(R.string.activity_already_friends)
                                                "REQUEST_RECEIVED" -> context.getString(R.string.friend_request_received)
                                                else -> requestSentText
                                            }
                                            Toast.makeText(context, statusText, Toast.LENGTH_SHORT).show()
                                            onRequestSent()
                                        } catch (_: Exception) {
                                            requestError = true
                                        }
                                    }
                                }.padding(8.dp),
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        isSearching = true
                        searchError = false
                        hasSearched = false
                        try {
                            results = ApiClient.friendApi.searchUsers(contact.trim())
                            hasSearched = true
                        } catch (_: Exception) {
                            searchError = true
                        } finally {
                            isSearching = false
                        }
                    }
                },
                enabled = contact.isNotBlank() && !isSearching,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(searchText, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(cancelText, color = TextSecondary)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(18.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun ChatScreenPreview() {
    RoadPulseKHTheme {
        ChatScreen(navController = rememberNavController())
    }
}
