package com.pivo.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.pivo.app.data.model.PivoUser
import java.util.ArrayList
import java.util.HashMap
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

    suspend fun getLatestReleaseConfig(): String {
        return "PIVO App Config Ready"
    }
}
