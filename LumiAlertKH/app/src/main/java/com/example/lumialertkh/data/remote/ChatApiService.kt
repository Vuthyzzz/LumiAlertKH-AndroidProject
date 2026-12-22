package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class ChatMessageDto(
    val id: Long,
    val senderName: String,
    val message: String,
    val createdAt: String,
    val mine: Boolean
)

data class ChatMessageRequest(
    val message: String
)

data class UnreadChatCountDto(
    val unread: Long
)

data class UnreadChatConversationDto(
    val friendId: Long,
    val unread: Long
)

interface ChatApiService {

    @GET("api/chats/unread-count")
    suspend fun getUnreadCount(): UnreadChatCountDto

    @GET("api/chats/unread-by-conversation")
    suspend fun getUnreadByConversation(): List<UnreadChatConversationDto>

    @GET("api/chats/{friendId}/messages")
    suspend fun getMessages(@Path("friendId") friendId: Long): List<ChatMessageDto>

    @POST("api/chats/{friendId}/messages")
    suspend fun sendMessage(
        @Path("friendId") friendId: Long,
        @Body request: ChatMessageRequest
    ): ChatMessageDto
}
