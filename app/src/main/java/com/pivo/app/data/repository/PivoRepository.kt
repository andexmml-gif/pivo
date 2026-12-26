package com.pivo.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.pivo.app.data.model.PivoUser
import java.util.ArrayList
import java.util.HashMap
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PivoRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // 1. करंट यूज़र का डेटा ("pivo_users" से)
    fun getCurrentUserFlow(): Flow<PivoUser?> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        return firestore.collection("pivo_users")
            .document(uid)
            .snapshots()
            .map { snap ->
                snap.toObject(PivoUser::class.java)?.copy(
                    uid = snap.id.ifBlank { uid }
                )
            }
    }

    // 2. किसी भी यूज़र की प्रोफ़ाइल UID से निकालने के लिए
    fun getUserByIdFlow(userId: String): Flow<PivoUser?> {
        if (userId.isBlank()) return emptyFlow()
        return firestore.collection("pivo_users")
            .document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(PivoUser::class.java)?.copy(
                    uid = snap.id.ifBlank { userId }
                )
            }
    }

    // 3. ऐप के सारे पुराने अकाउंट्स की लिस्ट ("pivo_users")
    fun getAllUsersFlow(): Flow<ArrayList<PivoUser>> {
        return firestore.collection("pivo_users")
            .snapshots()
            .map { snapshot ->
                val list = ArrayList<PivoUser>()
                for (doc in snapshot.documents) {
                    val user = doc.toObject(PivoUser::class.java)?.copy(
                        uid = doc.id
                    )
                    if (user != null) {
                        list.add(user)
                    }
                }
                list
            }
    }

    // 4. पुरानी अपलोड हुई सारी पोस्ट्स ("pivo_posts" से)
    fun getAllPostsFlow(): Flow<ArrayList<HashMap<String, Any>>> {
        return firestore.collection("pivo_posts")
            .snapshots()
            .map { snapshot ->
                val out = ArrayList<HashMap<String, Any>>()
                for (doc in snapshot.documents) {
                    val row = HashMap<String, Any>()
                    row["postId"] = doc.id
                    val raw = doc.data
                    if (raw != null) {
                        for (entry in raw.entries) {
                            val v = entry.value
                            if (v != null) {
                                row[entry.key] = v
                            }
                        }
                    }
                    out.add(row)
                }
                out
            }
    }

    // 5. पुरानी स्टोरीज़ ("pivo_stories" से)
    fun getAllStoriesFlow(): Flow<ArrayList<HashMap<String, Any>>> {
        return firestore.collection("pivo_stories")
            .snapshots()
            .map { snapshot ->
                val out = ArrayList<HashMap<String, Any>>()
                for (doc in snapshot.documents) {
                    val row = HashMap<String, Any>()
                    row["storyId"] = doc.id
                    val raw = doc.data
                    if (raw != null) {
                        for (entry in raw.entries) {
                            val v = entry.value
                            if (v != null) {
                                row[entry.key] = v
                            }
                        }
                    }
                    out.add(row)
                }
                out
            }
    }

    // 5B. सारी अपलोड हुई रील्स ("pivo_reels" से)
    fun getAllReelsFlow(): Flow<ArrayList<HashMap<String, Any>>> {
        return firestore.collection("pivo_reels")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                val out = ArrayList<HashMap<String, Any>>()
                for (doc in snapshot.documents) {
                    val row = HashMap<String, Any>()
                    row["reelId"] = doc.id
                    row["id"] = doc.id
                    val raw = doc.data
                    if (raw != null) {
                        for (entry in raw.entries) {
                            val v = entry.value
                            if (v != null) {
                                row[entry.key] = v
                            }
                        }
                    }
                    out.add(row)
                }
                out
            }
    }

    // 6. डॉक्यूमेंट के अंदर "followersList" एरे से फ़ॉलोअर्स पढ़ना
    fun getFollowersIdsFlow(userId: String? = auth.currentUser?.uid): Flow<ArrayList<String>> {
        val targetUid = userId ?: return emptyFlow()
        return firestore.collection("pivo_users")
            .document(targetUid)
            .snapshots()
            .map { snapshot ->
                val rawList = snapshot.get("followersList") as? List<*>
                val ids = ArrayList<String>()
                if (rawList != null) {
                    for (item in rawList) {
                        if (item is String) {
                            ids.add(item)
                        }
                    }
                }
                ids
            }
    }

    fun getFollowersCountFlow(userId: String? = auth.currentUser?.uid): Flow<Int> {
        return getFollowersIdsFlow(userId).map { list -> list.size }
    }

    // 7. डॉक्यूमेंट के अंदर "followingList" एरे से फ़ॉलोइंग पढ़ना
    fun getFollowingIdsFlow(userId: String? = auth.currentUser?.uid): Flow<ArrayList<String>> {
        val targetUid = userId ?: return emptyFlow()
        return firestore.collection("pivo_users")
            .document(targetUid)
            .snapshots()
            .map { snapshot ->
                val rawList = snapshot.get("followingList") as? List<*>
                val ids = ArrayList<String>()
                if (rawList != null) {
                    for (item in rawList) {
                        if (item is String) {
                            ids.add(item)
                        }
                    }
                }
                ids
            }
    }

    fun getFollowingCountFlow(userId: String? = auth.currentUser?.uid): Flow<Int> {
        return getFollowingIdsFlow(userId).map { list -> list.size }
    }

    // 8. चैट्स ("pivo_chats" से)
    fun getUserChatsFlow(): Flow<ArrayList<HashMap<String, Any>>> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        return firestore.collection("pivo_chats")
            .whereArrayContains("participants", uid)
            .snapshots()
            .map { snapshot ->
                val out = ArrayList<HashMap<String, Any>>()
                for (doc in snapshot.documents) {
                    val row = HashMap<String, Any>()
                    row["chatId"] = doc.id
                    val raw = doc.data
                    if (raw != null) {
                        for (entry in raw.entries) {
                            val v = entry.value
                            if (v != null) {
                                row[entry.key] = v
                            }
                        }
                    }
                    out.add(row)
                }
                out
            }
    }

    fun getChatMessagesFlow(chatId: String): Flow<ArrayList<HashMap<String, Any>>> {
        if (chatId.isBlank()) return emptyFlow()
        return firestore.collection("pivo_chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                val out = ArrayList<HashMap<String, Any>>()
                for (doc in snapshot.documents) {
                    val row = HashMap<String, Any>()
                    row["messageId"] = doc.id
                    val raw = doc.data
                    if (raw != null) {
                        for (entry in raw.entries) {
                            val v = entry.value
                            if (v != null) {
                                row[entry.key] = v
                            }
                        }
                    }
                    out.add(row)
                }
                out
            }
    }

    // 9. Spin & Win कॉइन्स अपडेट
    suspend fun spinDailyWheel(): Result<Long> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            delay(300L)
            val wonCoins = Random.nextInt(10, 51).toLong()
            val userRef = firestore.collection("pivo_users").document(uid)
            firestore.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val spinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L) + 1L
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to (currentCoins + wonCoins),
                        "dailySpinsUsed" to spinsUsed
                    )
                )
            }.await()
            Result.success(wonCoins)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 10. कॉइन रिडेम्पशन
    suspend fun requestCoinRedemption(amount: Long, target: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        if (amount <= 0L) return Result.failure(IllegalArgumentException("Enter valid coins amount"))
        if (target.isBlank()) return Result.failure(IllegalArgumentException("Enter UPI ID or reward handle"))
        return try {
            val userRef = firestore.collection("pivo_users").document(uid)
            val reqRef = firestore.collection("redemption_requests").document()
            firestore.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                require(currentCoins >= amount) { "Not enough coins" }
                tx.update(userRef, "coins", currentCoins - amount)
                tx.set(
                    reqRef,
                    mapOf(
                        "uid" to uid,
                        "amount" to amount,
                        "target" to target,
                        "status" to "pending",
                        "createdAt" to System.currentTimeMillis()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 11. प्रोफ़ाइल अपडेट
    suspend fun updateProfile(
        fullName: String,
        bio: String,
        website: String,
        isPrivate: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            firestore.collection("pivo_users")
                .document(uid)
                .update(
                    mapOf(
                        "fullName" to fullName,
                        "bio" to bio,
                        "website" to website,
                        "isPrivate" to isPrivate
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 12. चैट में असली मैसेज भेजने और Firestore में सेव करने के लिए
    suspend fun sendChatMessage(
        chatId: String,
        peerUid: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanText = text.trim()
        if (cleanText.isEmpty() || chatId.isBlank()) {
            return Result.failure(IllegalArgumentException("Empty message"))
        }
        return try {
            val now = System.currentTimeMillis()
            val chatRef = firestore.collection("pivo_chats").document(chatId)
            val msgRef = chatRef.collection("messages").document()

            val participantsList = if (peerUid.isNotBlank()) listOf(uid, peerUid) else listOf(uid)
            chatRef.set(
                mapOf(
                    "participants" to participantsList,
                    "lastMessage" to cleanText,
                    "lastTimestamp" to now
                ),
                SetOptions.merge()
            ).await()

            msgRef.set(
                mapOf(
                    "senderId" to uid,
                    "text" to cleanText,
                    "timestamp" to now
                )
            ).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 13. Central Notification Writer ("pivo_notifications")
    suspend fun pushNotification(
        recipientId: String,
        type: String,
        message: String,
        title: String = "",
        targetId: String = "",
        targetMediaUrl: String = "",
        actorUsernameOverride: String = "",
        actorAvatarOverride: String = ""
    ): Result<Unit> {
        val actorId = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        if (recipientId.isBlank() || recipientId == actorId) {
            return Result.success(Unit)
        }
        return try {
            val actorSnap = firestore.collection("pivo_users").document(actorId).get().await()
            val actorUsername = actorUsernameOverride.ifBlank {
                actorSnap.getString("username").orEmpty().ifBlank { "pivo_user" }
            }
            val actorAvatar = actorAvatarOverride.ifBlank {
                actorSnap.getString("avatarUrl").orEmpty()
            }
            val notifId = UUID.randomUUID().toString()
            firestore.collection("pivo_notifications")
                .document(notifId)
                .set(
                    hashMapOf(
                        "id" to notifId,
                        "recipientId" to recipientId,
                        "actorId" to actorId,
                        "actorUsername" to actorUsername,
                        "actorAvatarUrl" to actorAvatar,
                        "type" to type,
                        "title" to title,
                        "message" to message,
                        "targetId" to targetId,
                        "targetMediaUrl" to targetMediaUrl,
                        "isRead" to false,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun followUser(targetUid: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        if (targetUid.isBlank() || targetUid == uid) return Result.success(Unit)
        return try {
            firestore.collection("pivo_users").document(uid)
                .update("followingList", FieldValue.arrayUnion(targetUid)).await()
            firestore.collection("pivo_users").document(targetUid)
                .update("followersList", FieldValue.arrayUnion(uid)).await()
            pushNotification(
                recipientId = targetUid,
                type = "follow",
                message = "started following you."
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unfollowUser(targetUid: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        if (targetUid.isBlank() || targetUid == uid) return Result.success(Unit)
        return try {
            firestore.collection("pivo_users").document(uid)
                .update("followingList", FieldValue.arrayRemove(targetUid)).await()
            firestore.collection("pivo_users").document(targetUid)
                .update("followersList", FieldValue.arrayRemove(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun togglePostLike(
        collectionName: String,
        docId: String,
        authorUid: String,
        alreadyLiked: Boolean,
        isReel: Boolean = false,
        thumbnailUrl: String = ""
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            val docRef = firestore.collection(collectionName).document(docId)
            if (alreadyLiked) {
                docRef.update(
                    "likes", FieldValue.arrayRemove(uid),
                    "likesCount", FieldValue.increment(-1L)
                ).await()
                Result.success(false)
            } else {
                docRef.update(
                    "likes", FieldValue.arrayUnion(uid),
                    "likesCount", FieldValue.increment(1L)
                ).await()
                pushNotification(
                    recipientId = authorUid,
                    type = "like",
                    message = if (isReel) "liked your reel." else "liked your post.",
                    targetId = docId,
                    targetMediaUrl = thumbnailUrl
                )
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPostComment(
        collectionName: String,
        docId: String,
        authorUid: String,
        text: String,
        thumbnailUrl: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Empty comment"))
        return try {
            val userSnap = firestore.collection("pivo_users").document(uid).get().await()
            val uname = userSnap.getString("username").orEmpty().ifBlank { "user" }
            firestore.collection(collectionName).document(docId)
                .update(
                    "comments",
                    FieldValue.arrayUnion(
                        mapOf(
                            "uid" to uid,
                            "username" to uname,
                            "text" to cleanText,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                ).await()
            pushNotification(
                recipientId = authorUid,
                type = "comment",
                message = "commented: \"$cleanText\"",
                targetId = docId,
                targetMediaUrl = thumbnailUrl
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun shareContentToChat(
        recipientUid: String,
        authorUid: String,
        authorUsername: String,
        docId: String,
        collectionName: String,
        mediaUrl: String,
        thumbnailUrl: String,
        isReel: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            val chatId = if (uid < recipientUid) "${uid}_$recipientUid" else "${recipientUid}_$uid"
            val now = System.currentTimeMillis()
            val shareLabel = if (isReel) {
                "Shared a Reel by @$authorUsername"
            } else {
                "Shared a Post by @$authorUsername"
            }
            val chatRef = firestore.collection("pivo_chats").document(chatId)
            chatRef.set(
                mapOf(
                    "chatId" to chatId,
                    "participants" to listOf(uid, recipientUid),
                    "lastMessage" to shareLabel,
                    "lastMessageTime" to now,
                    "lastTimestamp" to now,
                    "updatedAt" to now
                ),
                SetOptions.merge()
            ).await()
            chatRef.collection("messages").add(
                mapOf(
                    "senderId" to uid,
                    "receiverId" to recipientUid,
                    "text" to "$shareLabel\n$mediaUrl",
                    "sharedPostId" to docId,
                    "sharedCollection" to collectionName,
                    "mediaUrl" to mediaUrl,
                    "timestamp" to now,
                    "isRead" to false
                )
            ).await()
            pushNotification(
                recipientId = authorUid,
                type = "story_share",
                message = if (isReel) "shared your reel to story/chat." else "shared your post to story/chat.",
                targetId = docId,
                targetMediaUrl = thumbnailUrl
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun notifyFollowersNewReel(
        reelId: String,
        thumbnailUrl: String,
        caption: String
    ): Result<Int> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            val snap = firestore.collection("pivo_users").document(uid).get().await()
            val followers = (snap.get("followersList") as? List<*>)
                ?.mapNotNull { it?.toString() }
                ?.filter { it.isNotBlank() && it != uid }
                ?.distinct()
                ?: emptyList()
            var sent = 0
            for (followerId in followers.take(200)) {
                val res = pushNotification(
                    recipientId = followerId,
                    type = "reel_upload",
                    message = if (caption.isNotBlank()) "uploaded a new reel: $caption" else "uploaded a new reel.",
                    targetId = reelId,
                    targetMediaUrl = thumbnailUrl
                )
                if (res.isSuccess) sent += 1
            }
            Result.success(sent)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendSystemNotice(
        recipientId: String,
        isAppUpdate: Boolean,
        title: String,
        message: String
    ): Result<Unit> {
        return pushNotification(
            recipientId = recipientId,
            type = if (isAppUpdate) "app_update" else "verification",
            title = title,
            message = message,
            actorUsernameOverride = "PIVO Official"
        )
    }

    suspend fun getLatestReleaseConfig(): String {
        return "PIVO App Config Ready"
    }
}
