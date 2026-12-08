package com.pivo.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pivo.app.core.Constants
import com.pivo.app.data.model.ChatMessage
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.model.Story
import com.pivo.app.data.remote.CloudinaryUploader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class LatestReleaseInfo(
    val latestVersionName: String = "1.0.0",
    val latestVersionCode: Long = 1L,
    val apkUrl: String = "",
    val releaseNotes: String = ""
)

data class PostComment(
    val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

class PivoRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val uploader: CloudinaryUploader = CloudinaryUploader()
) {
    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun signOut() {
        auth.signOut()
    }

    suspend fun signIn(email: String, pass: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, pass).await()
    }

    suspend fun signUp(
        email: String,
        pass: String,
        username: String,
        fullName: String
    ): Result<Unit> = runCatching {
        val cleanHandle = username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
        if (cleanHandle.length < 3) {
            throw IllegalArgumentException("Username kam se kam 3 characters ka hona chahiye")
        }
        if (cleanHandle in Constants.PROTECTED_HANDLES) {
            throw IllegalArgumentException("Ye username reserved hai")
        }

        val reservedSnap = firestore.collection(Constants.COL_RESERVED)
            .document(cleanHandle)
            .get()
            .await()
        if (reservedSnap.exists()) {
            throw IllegalArgumentException("Ye username pehle se reserved hai")
        }

        val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
        val uid = authResult.user?.uid ?: throw IllegalStateException("User ID nahi mili")

        val userProfile = PivoUser(
            uid = uid,
            username = cleanHandle,
            fullName = fullName.trim().ifBlank { cleanHandle },
            coins = 50L
        )

        firestore.collection(Constants.COL_USERS)
            .document(uid)
            .set(userProfile)
            .await()
    }

    fun getCurrentUserFlow(): Flow<PivoUser?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val reg = firestore.collection(Constants.COL_USERS)
            .document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val user = runCatching { snap?.toObject(PivoUser::class.java)?.copy(uid = snap.id) }.getOrNull()
                trySend(user)
            }

        awaitClose { reg.remove() }
    }

    fun getAllUsersFlow(): Flow<List<PivoUser>> = callbackFlow {
        val reg = firestore.collection(Constants.COL_USERS)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap.documents.mapNotNull { doc ->
                    runCatching { doc.toObject(PivoUser::class.java)?.copy(uid = doc.id) }.getOrNull()
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun getPostsFlow(): Flow<List<Post>> = callbackFlow {
        val reg = firestore.collection(Constants.COL_POSTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap.documents.mapNotNull { doc ->
                    runCatching { doc.toObject(Post::class.java)?.copy(id = doc.id) }.getOrNull()
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun getActiveStoriesFlow(): Flow<List<Story>> = callbackFlow {
        val now = System.currentTimeMillis()
        val reg = firestore.collection(Constants.COL_STORIES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap.documents.mapNotNull { doc ->
                    runCatching { doc.toObject(Story::class.java)?.copy(id = doc.id) }.getOrNull()
                }.filter { it.expiresAt == 0L || it.expiresAt > now }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun getMessagesFlow(roomId: String): Flow<List<ChatMessage>> = callbackFlow {
        if (roomId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val reg = firestore.collection(Constants.COL_CHATS)
            .document(roomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val msgs = snap.documents.mapNotNull { doc ->
                    runCatching { doc.toObject(ChatMessage::class.java)?.copy(id = doc.id) }.getOrNull()
                }
                trySend(msgs)
            }
        awaitClose { reg.remove() }
    }

    fun getCommentsFlow(postId: String): Flow<List<PostComment>> = callbackFlow {
        if (postId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val reg = firestore.collection(Constants.COL_POSTS)
            .document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap.documents.mapNotNull { doc ->
                    runCatching {
                        PostComment(
                            id = doc.id,
                            authorId = doc.getString("authorId").orEmpty(),
                            authorUsername = doc.getString("authorUsername").orEmpty().ifBlank { "pivo_user" },
                            text = doc.getString("text").orEmpty(),
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }.getOrNull()
                }
                trySend(list)
            }

        awaitClose { reg.remove() }
    }

    suspend fun addComment(postId: String, text: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val cleanText = text.trim()
        if (postId.isBlank() || cleanText.isBlank()) {
            throw IllegalArgumentException("Comment likho")
        }

        val userDoc = firestore.collection(Constants.COL_USERS).document(uid).get().await()
        val username = userDoc.getString("username").orEmpty().ifBlank { "pivo_user" }

        val postRef = firestore.collection(Constants.COL_POSTS).document(postId)
        val commentRef = postRef.collection("comments").document()

        val commentData = mapOf(
            "authorId" to uid,
            "authorUsername" to username,
            "text" to cleanText,
            "timestamp" to System.currentTimeMillis()
        )

        commentRef.set(commentData).await()
        postRef.update("commentCount", FieldValue.increment(1.0)).await()
    }

    suspend fun sendMessage(roomId: String, text: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val msgRef = firestore.collection(Constants.COL_CHATS)
            .document(roomId)
            .collection("messages")
            .document()

        val msg = ChatMessage(
            id = msgRef.id,
            senderId = uid,
            text = text,
            messageType = "text",
            timestamp = System.currentTimeMillis()
        )
        msgRef.set(msg).await()
    }

    suspend fun createPost(
        context: Context,
        mediaUri: Uri,
        caption: String,
        location: String,
        isReel: Boolean
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val userDoc = firestore.collection(Constants.COL_USERS).document(uid).get().await()
        val user = userDoc.toObject(PivoUser::class.java)

        val now = System.currentTimeMillis()
        if (now - (user?.lastUploadAt ?: 0L) < Constants.UPLOAD_COOLDOWN_MS) {
            throw IllegalStateException("Thodi der ruk kar dobara upload karo")
        }

        val uploadedUrl = uploader.uploadMedia(context, mediaUri, isVideo = isReel)
        val postRef = firestore.collection(Constants.COL_POSTS).document()

        val post = Post(
            id = postRef.id,
            authorId = uid,
            authorUsername = user?.username.orEmpty().ifBlank { "pivo_user" },
            authorAvatar = user?.avatarUrl.orEmpty(),
            authorVerified = user?.isVerified == true,
            mediaUrl = uploadedUrl,
            thumbnailUrl = uploadedUrl,
            mediaType = if (isReel) "video" else "image",
            isReel = isReel,
            isVideo = isReel,
            caption = caption,
            location = location,
            createdAt = Date()
        )

        postRef.set(post).await()

        val reward = if (isReel) Constants.COINS_REEL else Constants.COINS_POST
        firestore.collection(Constants.COL_USERS).document(uid).update(
            mapOf(
                "lastUploadAt" to now,
                "coins" to FieldValue.increment(reward.toDouble())
            )
        ).await()
    }

    suspend fun createStory(context: Context, mediaUri: Uri): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val userDoc = firestore.collection(Constants.COL_USERS).document(uid).get().await()
        val user = userDoc.toObject(PivoUser::class.java)

        val uploadedUrl = uploader.uploadMedia(context, mediaUri, isVideo = false)
        val storyRef = firestore.collection(Constants.COL_STORIES).document()
        val now = System.currentTimeMillis()

        val story = Story(
            id = storyRef.id,
            authorId = uid,
            authorUsername = user?.username.orEmpty().ifBlank { "pivo_user" },
            authorAvatar = user?.avatarUrl.orEmpty(),
            mediaUrl = uploadedUrl,
            createdAt = Date(),
            expiresAt = now + 24L * 60L * 60L * 1000L
        )

        storyRef.set(story).await()
    }

    suspend fun toggleLike(postId: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        if (postId.isBlank()) return@runCatching
        val ref = firestore.collection(Constants.COL_POSTS).document(postId)
        firestore.runTransaction { tx ->
            val snap = tx.get(ref)
            val likedBy = (snap.get("likedBy") as? List<*>)?.filterIsInstance<String>().orEmpty()
            if (likedBy.contains(uid)) {
                tx.update(ref, "likedBy", FieldValue.arrayRemove(uid), "likeCount", FieldValue.increment(-1.0))
            } else {
                tx.update(ref, "likedBy", FieldValue.arrayUnion(uid), "likeCount", FieldValue.increment(1.0))
            }
        }.await()
    }

    suspend fun toggleSave(postId: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        if (postId.isBlank()) return@runCatching
        val ref = firestore.collection(Constants.COL_POSTS).document(postId)
        firestore.runTransaction { tx ->
            val snap = tx.get(ref)
            val savedBy = (snap.get("savedBy") as? List<*>)?.filterIsInstance<String>().orEmpty()
            if (savedBy.contains(uid)) {
                tx.update(ref, "savedBy", FieldValue.arrayRemove(uid))
            } else {
                tx.update(ref, "savedBy", FieldValue.arrayUnion(uid))
            }
        }.await()
    }

    suspend fun toggleFollow(targetUid: String): Result<Unit> = runCatching {
        val myUid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        if (targetUid.isBlank() || myUid == targetUid) return@runCatching

        val myRef = firestore.collection(Constants.COL_USERS).document(myUid)
        val targetRef = firestore.collection(Constants.COL_USERS).document(targetUid)

        firestore.runTransaction { tx ->
            val mySnap = tx.get(myRef)
            val following = (mySnap.get("followingList") as? List<*>)?.filterIsInstance<String>().orEmpty()
            if (following.contains(targetUid)) {
                tx.update(myRef, "followingList", FieldValue.arrayRemove(targetUid))
                tx.update(targetRef, "followersList", FieldValue.arrayRemove(myUid))
            } else {
                tx.update(myRef, "followingList", FieldValue.arrayUnion(targetUid))
                tx.update(targetRef, "followersList", FieldValue.arrayUnion(myUid))
            }
        }.await()
    }

    suspend fun updateProfile(
        fullName: String,
        bio: String,
        website: String,
        isPrivate: Boolean
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        firestore.collection(Constants.COL_USERS).document(uid).update(
            mapOf(
                "fullName" to fullName,
                "bio" to bio,
                "website" to website,
                "isPrivate" to isPrivate
            )
        ).await()
    }

    suspend fun submitVerificationRequest(
        fullName: String,
        category: String,
        reason: String
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val reqRef = firestore.collection(Constants.COL_VERIFY_REQS).document(uid)
        reqRef.set(
            mapOf(
                "uid" to uid,
                "fullName" to fullName,
                "category" to category,
                "reason" to reason,
                "status" to "pending",
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun spinDailyWheel(): Result<Long> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Login zaroori hai")
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val userRef = firestore.collection(Constants.COL_USERS).document(uid)
        val rewards = listOf(10L, 20L, 25L, 50L, 75L, 100L)
        val won = rewards[Random.nextInt(rewards.size)]

        firestore.runTransaction { tx ->
            val snap = tx.get(userRef)
            val savedDate = snap.getString("spinDate").orEmpty()
            val usedToday = if (savedDate == today) (snap.getLong("dailySpinsUsed") ?: 0L).toInt() else 0
            if (usedToday >= Constants.DAILY_SPINS) {
                throw IllegalStateException("Aaj ke daily spins poore ho gaye hain")
            }
            tx.update(
                userRef,
                mapOf(
                    "spinDate" to today,
                    "dailySpinsUsed" to (usedToday + 1),
                    "coins" to FieldValue.increment(won.toDouble())
                )
            )
        }.await()

        won
    }

    suspend fun getLatestReleaseConfig(): Result<LatestReleaseInfo> = runCatching {
        val snap = firestore.document(Constants.DOC_LATEST_APP).get().await()
        LatestReleaseInfo(
            latestVersionName = snap.getString("latestVersionName").orEmpty().ifBlank { "1.0.0" },
            latestVersionCode = snap.getLong("latestVersionCode") ?: 1L,
            apkUrl = snap.getString("apkUrl").orEmpty(),
            releaseNotes = snap.getString("releaseNotes").orEmpty()
        )
    }

    suspend fun reserveHandle(handle: String): Result<Unit> = runCatching {
        val clean = handle.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
        if (clean.isBlank()) throw IllegalArgumentException("Valid handle daalo")
        firestore.collection(Constants.COL_RESERVED).document(clean).set(
            mapOf("handle" to clean, "reservedAt" to System.currentTimeMillis())
        ).await()
    }

    suspend fun grantCoinsToUser(targetUid: String, coins: Long): Result<Unit> = runCatching {
        if (targetUid.isBlank() || coins == 0L) throw IllegalArgumentException("Valid UID aur coins daalo")
        firestore.collection(Constants.COL_USERS).document(targetUid)
            .update("coins", FieldValue.increment(coins.toDouble()))
            .await()
    }

    suspend fun setUserVerified(targetUid: String, verified: Boolean): Result<Unit> = runCatching {
        if (targetUid.isBlank()) throw IllegalArgumentException("Valid UID daalo")
        firestore.collection(Constants.COL_USERS).document(targetUid)
            .update("isVerified", verified)
            .await()
    }
}
