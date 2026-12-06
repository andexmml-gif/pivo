package com.pivo.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class PivoUser(
    @DocumentId val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val bio: String = "",
    val website: String = "",
    val avatarUrl: String = "",
    val coins: Long = 0L,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val isPrivate: Boolean = false,
    val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList(),
    val spinDate: String = "",
    val dailySpinsUsed: Long = 0L,
    val lastUploadAt: Long = 0L,
    val dataSaver: Boolean = false
)

data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val authorVerified: Boolean = false,
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val mediaType: String = "image",      // "image" | "video"
    val caption: String = "",
    val location: String = "",
    val isReel: Boolean = false,
    val isVideo: Boolean = false,
    @ServerTimestamp val createdAt: Date? = null,
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val repostOf: String? = null
)

data class Story(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val mediaUrl: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    val expiresAt: Long = 0L // 24 ghante baad ka timestamp
)

data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val messageType: String = "text", // "text" | "image" | "video" | "voice"
    val timestamp: Long = System.currentTimeMillis(),
    val likedBy: List<String> = emptyList()
)
