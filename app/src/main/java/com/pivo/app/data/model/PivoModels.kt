package com.pivo.app.data.model

import com.google.firebase.firestore.PropertyName
import java.util.Date

data class PivoUser(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val bio: String = "",
    val website: String = "",
    val avatarUrl: String = "",
    val coins: Long = 0L,
    @get:PropertyName("isAdmin") @set:PropertyName("isAdmin") var isAdmin: Boolean = false,
    @get:PropertyName("isVerified") @set:PropertyName("isVerified") var isVerified: Boolean = false,
    @get:PropertyName("isPrivate") @set:PropertyName("isPrivate") var isPrivate: Boolean = false,
    val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList(),
    val lastUploadAt: Long = 0L,
    val spinDate: String = "",
    val dailySpinsUsed: Int = 0
)

data class Post(
    val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    @get:PropertyName("authorVerified") @set:PropertyName("authorVerified") var authorVerified: Boolean = false,
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val mediaType: String = "image",
    @get:PropertyName("isReel") @set:PropertyName("isReel") var isReel: Boolean = false,
    @get:PropertyName("isVideo") @set:PropertyName("isVideo") var isVideo: Boolean = false,
    val caption: String = "",
    val location: String = "",
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
    val createdAt: Date? = null
)

data class Story(
    val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val mediaUrl: String = "",
    val createdAt: Date? = null,
    val expiresAt: Long = 0L
)

data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val messageType: String = "text",
    val timestamp: Long = 0L,
    val likedBy: List<String> = emptyList()
)
