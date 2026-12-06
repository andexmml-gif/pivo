package com.pivo.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import com.pivo.app.core.Constants
import com.pivo.app.data.model.ChatMessage
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.model.Story
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PivoRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // ==========================================
    // 1. AUTHENTICATION
    // ==========================================

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    suspend fun signIn(email: String, pass: String): Result<FirebaseUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, pass).await()
        result.user ?: throw IllegalStateException("User not found after login")
    }

    suspend fun signUp(
        email: String,
        pass: String,
        username: String,
        fullName: String
    ): Result<FirebaseUser> = runCatching {
        val cleanUsername = username.trim().lowercase()

        if (!cleanUsername.matches(Regex("^[a-z0-9_.]{3,20}$"))) {
            throw IllegalArgumentException("Username must be 3-20 chars, lowercase letters, numbers, or underscores.")
        }

        val isOwnerAdmin = cleanUsername == "rahul"
        if (Constants.PROTECTED_HANDLES.contains(cleanUsername) && !isOwnerAdmin) {
            throw IllegalStateException("This username is reserved for PIVO officials.")
        }

        val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
        val uid = authResult.user?.uid ?: throw IllegalStateException("Auth creation failed")

        db.runTransaction { transaction ->
            val reservedRef = db.collection(Constants.COL_RESERVED).document(cleanUsername)
            val userRef = db.collection(Constants.COL_USERS).document(uid)

            val reservedSnap = transaction.get(reservedRef)
            val existingOwner = reservedSnap.getString("uid").orEmpty()
            if (reservedSnap.exists() && existingOwner.isNotBlank() && existingOwner != uid && !isOwnerAdmin) {
                throw IllegalStateException("Username is already taken!")
            }

            transaction.set(
                reservedRef,
                mapOf(
                    "uid" to uid,
                    "reservedAt" to System.currentTimeMillis()
                )
            )

            val newUser = PivoUser(
                uid = uid,
                username = cleanUsername,
                fullName = fullName.ifBlank { cleanUsername },
                coins = 0L,
                isAdmin = isOwnerAdmin,
                isVerified = isOwnerAdmin,
                isPrivate = false,
                followersList = emptyList(),
                followingList = emptyList()
            )
            transaction.set(userRef, newUser)
        }.await()

        authResult.user!!
    }

    fun signOut() {
        auth.signOut()
    }

    // ==========================================
    // 2. REAL-TIME DATA FLOWS
    // ==========================================

    fun getCurrentUserFlow(): Flow<PivoUser?> = callbackFlow {
        val uid = getCurrentUserId()
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = db.collection(Constants.COL_USERS).document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject<PivoUser>())
            }
        awaitClose { listener.remove() }
    }

    fun getAllUsersFlow(): Flow<List<PivoUser>> = callbackFlow {
        val listener = db.collection(Constants.COL_USERS)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val users = snapshot?.documents?.mapNotNull { it.toObject<PivoUser>() }.orEmpty()
                trySend(users)
            }
        awaitClose { listener.remove() }
    }

    fun getPostsFlow(): Flow<List<Post>> = callbackFlow {
        val listener = db.collection(Constants.COL_POSTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { it.toObject<Post>() }.orEmpty()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    fun getActiveStoriesFlow(): Flow<List<Story>> = callbackFlow {
        val now = System.currentTimeMillis()
        val listener = db.collection(Constants.COL_STORIES)
            .whereGreaterThan("expiresAt", now)
            .orderBy("expiresAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val stories = snapshot?.documents?.mapNotNull { it.toObject<Story>() }.orEmpty()
                trySend(stories)
            }
        awaitClose { listener.remove() }
    }

    fun getMessagesFlow(roomId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = db.collection(Constants.COL_CHATS).document(roomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val msgs = snapshot?.documents?.mapNotNull { it.toObject<ChatMessage>() }.orEmpty()
                trySend(msgs)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(
        roomId: String,
        text: String,
        mediaUrl: String = "",
        messageType: String = "text"
    ): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        if (text.isBlank() && mediaUrl.isBlank()) {
            throw IllegalArgumentException("Empty message")
        }
        val msg = ChatMessage(
            senderId = uid,
            text = text.trim(),
            mediaUrl = mediaUrl,
            messageType = messageType,
            timestamp = System.currentTimeMillis(),
            likedBy = emptyList()
        )
        db.collection(Constants.COL_CHATS).document(roomId)
            .collection("messages")
            .add(msg)
            .await()
    }

    // ==========================================
    // 3. POSTS & STORIES (With Cooldown & Coins)
    // ==========================================

    suspend fun createPostOrStory(
        mediaUrl: String,
        thumbnailUrl: String,
        caption: String,
        location: String,
        isReel: Boolean,
        isStory: Boolean
    ): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val userRef = db.collection(Constants.COL_USERS).document(uid)
        val now = System.currentTimeMillis()
        val rewardCoins = if (isReel) Constants.COINS_REEL else Constants.COINS_POST

        db.runTransaction { transaction ->
            val userSnap = transaction.get(userRef)
            val lastUpload = userSnap.getLong("lastUploadAt") ?: 0L

            if (now - lastUpload < Constants.UPLOAD_COOLDOWN_MS) {
                throw IllegalStateException("Cooldown active! Please wait 10 seconds.")
            }

            val updates = mutableMapOf<String, Any>(
                "lastUploadAt" to now
            )
            if (!isStory) {
                updates["coins"] = FieldValue.increment(rewardCoins.toLong())
            }
            transaction.update(userRef, updates)
        }.await()

        val userProfile = userRef.get().await().toObject<PivoUser>()
            ?: throw IllegalStateException("User profile missing")

        if (isStory) {
            val newStory = Story(
                authorId = uid,
                authorUsername = userProfile.username,
                authorAvatar = userProfile.avatarUrl,
                mediaUrl = mediaUrl,
                createdAt = Date(),
                expiresAt = now + (24 * 60 * 60 * 1000L)
            )
            db.collection(Constants.COL_STORIES).add(newStory).await()
        } else {
            val newPost = Post(
                authorId = uid,
                authorUsername = userProfile.username,
                authorAvatar = userProfile.avatarUrl,
                authorVerified = userProfile.isVerified,
                mediaUrl = mediaUrl,
                thumbnailUrl = thumbnailUrl,
                mediaType = if (isReel) "video" else "image",
                isReel = isReel,
                isVideo = isReel,
                caption = caption,
                location = location,
                createdAt = Date()
            )
            db.collection(Constants.COL_POSTS).add(newPost).await()
        }
    }

    // ==========================================
    // 4. INTERACTIONS (Like, Save, Follow, Comments)
    // ==========================================

    suspend fun toggleLike(postId: String): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val postRef = db.collection(Constants.COL_POSTS).document(postId)

        db.runTransaction { transaction ->
            val snap = transaction.get(postRef)
            @Suppress("UNCHECKED_CAST")
            val likedBy = (snap.get("likedBy") as? List<String>).orEmpty()

            if (likedBy.contains(uid)) {
                transaction.update(
                    postRef,
                    mapOf(
                        "likedBy" to FieldValue.arrayRemove(uid),
                        "likeCount" to FieldValue.increment(-1)
                    )
                )
            } else {
                transaction.update(
                    postRef,
                    mapOf(
                        "likedBy" to FieldValue.arrayUnion(uid),
                        "likeCount" to FieldValue.increment(1)
                    )
                )
            }
        }.await()
    }

    suspend fun toggleSave(postId: String): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val postRef = db.collection(Constants.COL_POSTS).document(postId)

        db.runTransaction { transaction ->
            val snap = transaction.get(postRef)
            @Suppress("UNCHECKED_CAST")
            val savedBy = (snap.get("savedBy") as? List<String>).orEmpty()

            if (savedBy.contains(uid)) {
                transaction.update(postRef, "savedBy", FieldValue.arrayRemove(uid))
            } else {
                transaction.update(postRef, "savedBy", FieldValue.arrayUnion(uid))
            }
        }.await()
    }

    suspend fun toggleFollow(targetUid: String): Result<Unit> = runCatching {
        val myUid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        if (myUid == targetUid) throw IllegalArgumentException("You cannot follow yourself")

        val myRef = db.collection(Constants.COL_USERS).document(myUid)
        val targetRef = db.collection(Constants.COL_USERS).document(targetUid)

        db.runTransaction { transaction ->
            val mySnap = transaction.get(myRef)
            @Suppress("UNCHECKED_CAST")
            val followingList = (mySnap.get("followingList") as? List<String>).orEmpty()

            if (followingList.contains(targetUid)) {
                transaction.update(myRef, "followingList", FieldValue.arrayRemove(targetUid))
                transaction.update(targetRef, "followersList", FieldValue.arrayRemove(myUid))
            } else {
                transaction.update(myRef, "followingList", FieldValue.arrayUnion(targetUid))
                transaction.update(targetRef, "followersList", FieldValue.arrayUnion(myUid))
            }
        }.await()
    }

    suspend fun addComment(postId: String, text: String): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        if (text.isBlank()) throw IllegalArgumentException("Comment cannot be empty")
        val userRef = db.collection(Constants.COL_USERS).document(uid)
        val user = userRef.get().await().toObject<PivoUser>()
            ?: throw IllegalStateException("User not found")

        val commentData = hashMapOf(
            "authorId" to uid,
            "authorUsername" to user.username,
            "authorAvatar" to user.avatarUrl,
            "text" to text.trim(),
            "timestamp" to FieldValue.serverTimestamp()
        )

        db.collection(Constants.COL_POSTS).document(postId).collection("comments").add(commentData).await()
        db.collection(Constants.COL_POSTS).document(postId).update("commentCount", FieldValue.increment(1)).await()
    }

    // ==========================================
    // 5. PIVO COINS & DAILY SPIN
    // ==========================================

    suspend fun performDailySpin(): Result<Int> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val userRef = db.collection(Constants.COL_USERS).document(uid)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        db.runTransaction { transaction ->
            val snap = transaction.get(userRef)
            var used = (snap.getLong("dailySpinsUsed") ?: 0L).toInt()

            if (snap.getString("spinDate") != today) used = 0
            if (used >= Constants.DAILY_SPINS) {
                throw IllegalStateException("You have already used your ${Constants.DAILY_SPINS} spins for today!")
            }

            val rewardPool = listOf(25, 30, 35, 40, 45, 50, 25, 30, 40, 50, 15, 75)
            val earned = rewardPool.random()

            transaction.update(
                userRef,
                mapOf(
                    "coins" to FieldValue.increment(earned.toLong()),
                    "spinDate" to today,
                    "dailySpinsUsed" to (used + 1)
                )
            )
            earned
        }.await()
    }

    // ==========================================
    // 6. PROFILE UPDATES & VERIFICATION
    // ==========================================

    suspend fun updateProfile(
        fullName: String,
        bio: String,
        website: String,
        isPrivate: Boolean,
        newAvatarUrl: String? = null
    ): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val updates = mutableMapOf<String, Any>(
            "fullName" to fullName,
            "bio" to bio,
            "website" to website,
            "isPrivate" to isPrivate
        )
        if (newAvatarUrl != null) updates["avatarUrl"] = newAvatarUrl

        db.collection(Constants.COL_USERS).document(uid).update(updates).await()
    }

    suspend fun submitVerificationRequest(fullName: String, category: String, reason: String): Result<Unit> = runCatching {
        val uid = getCurrentUserId() ?: throw IllegalStateException("Not logged in")
        val user = db.collection(Constants.COL_USERS).document(uid).get().await().toObject<PivoUser>()
            ?: throw IllegalStateException("User not found")

        if (user.isVerified) throw IllegalStateException("You are already verified!")

        val req = hashMapOf(
            "uid" to uid,
            "username" to user.username,
            "fullName" to fullName,
            "category" to category,
            "reason" to reason,
            "status" to "pending",
            "timestamp" to FieldValue.serverTimestamp()
        )
        db.collection(Constants.COL_VERIFY_REQS).document(uid).set(req).await()
    }

    suspend fun getLatestReleaseConfig(): Result> = runCatching {
        val doc = db.document(Constants.DOC_LATEST_APP).get().await()
        doc.data ?: throw IllegalStateException("App config not found")
    }

    // ==========================================
    // 7. ADMIN CONTROLS
    // ==========================================

    suspend fun adminReserveUsername(username: String, uid: String): Result<Unit> = runCatching {
        val cleanUsername = username.trim().lowercase()
        db.collection(Constants.COL_RESERVED).document(cleanUsername)
            .set(mapOf("uid" to uid, "reservedAt" to System.currentTimeMillis())).await()
    }

    suspend fun adminGrantCoins(targetUid: String, amount: Long): Result<Unit> = runCatching {
        if (amount <= 0) throw IllegalArgumentException("Amount must be positive")
        db.collection(Constants.COL_USERS).document(targetUid)
            .update("coins", FieldValue.increment(amount)).await()
    }

    suspend fun adminApproveVerification(targetUid: String, isApproved: Boolean): Result<Unit> = runCatching {
        val status = if (isApproved) "approved" else "rejected"

        db.runTransaction { transaction ->
            val userRef = db.collection(Constants.COL_USERS).document(targetUid)
            val reqRef = db.collection(Constants.COL_VERIFY_REQS).document(targetUid)

            if (isApproved) {
                transaction.update(userRef, "isVerified", true)
            }
            transaction.update(reqRef, "status", status)
        }.await()
    }
}
