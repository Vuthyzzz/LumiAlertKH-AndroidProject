package com.example.lumialertkh.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class FriendDto(
    val id: Long,
    val name: String,
    val photoUrl: String? = null
)

data class FriendSearchDto(
    val id: Long,
    val name: String,
    val photoUrl: String? = null,
    val relationship: String
)

data class FriendRequestDto(
    val id: Long,
    val requesterId: Long,
    val requesterName: String,
    val requesterPhotoUrl: String? = null,
    val createdAt: String
)

data class CreateFriendRequest(
    val recipientId: Long? = null,
    val recipientFirebaseUid: String? = null
)

data class FriendRelationshipDto(
    val relationship: String
)

data class FriendRequestDecision(
    val decision: String
)

interface FriendApiService {

    @GET("api/friends")
    suspend fun getFriends(): List<FriendDto>

    @GET("api/friends/public/{firebaseUid}/count")
    suspend fun getPublicFriendCount(@Path("firebaseUid") firebaseUid: String): Long

    @GET("api/friends/requests")
    suspend fun getIncomingRequests(): List<FriendRequestDto>

    @GET("api/friends/search")
    suspend fun searchUsers(@Query("contact") contact: String): List<FriendSearchDto>

    @GET("api/friends/relationship/{recipientReference}")
    suspend fun getRelationship(
        @Path("recipientReference") recipientReference: String
    ): FriendRelationshipDto

    @POST("api/friends/requests")
    suspend fun sendRequest(@Body request: CreateFriendRequest): FriendRelationshipDto

    @PATCH("api/friends/requests/{id}")
    suspend fun decideRequest(
        @Path("id") id: Long,
        @Body decision: FriendRequestDecision
    )
}
