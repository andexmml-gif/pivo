package com.pivo.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.pivo.app.data.model.PivoUser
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
    fun getCurrentUserFlow(): Flow<PivoUser?> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        return firestore.collection("users")
            .document(uid)
            .snapshots()
            .map { snap ->
                snap.toObject(PivoUser::class.java)?.copy(
                    uid = snap.id.ifBlank { uid }
                )
            }
    }

    fun getFollowersIdsFlow(userId: String? = auth.currentUser?.uid): Flow<List<String>> {
        val targetUid = userId ?: return emptyFlow()
        return firestore.collection("users")
            .document(targetUid)
            .collection("followers")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id } }
    }

    fun getFollowersCountFlow(userId: String? = auth.currentUser?.uid): Flow<Int> {
        return getFollowersIdsFlow(userId).map { it.size }
    }

    fun getFollowingIdsFlow(userId: String? = auth.currentUser?.uid): Flow<List<String>> {
        val targetUid = userId ?: return emptyFlow()
        return firestore.collection("users")
            .document(targetUid)
            .collection("following")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id } }
    }

    fun getFollowingCountFlow(userId: String? = auth.currentUser?.uid): Flow<Int> {
        return getFollowingIdsFlow(userId).map { it.size }
    }

    fun getUserChatsFlow(): Flow<List>> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        return firestore.collection("chats")
            .whereArrayContains("participants", uid)
            .snapshots()
            .map { snapshot ->
                val resultList = mutableListOf>()
                for (doc in snapshot.documents) {
                    val item = mutableMapOf<String, Any>()
                    item["chatId"] = doc.id
                    val rawData = doc.data
                    if (rawData != null) {
                        for (entry in rawData.entries) {
                            val value = entry.value
                            if (value != null) {
                                item[entry.key] = value
                            }
                        }
                    }
                    resultList.add(item)
                }
                resultList
            }
    }

    fun getChatMessagesFlow(chatId: String): Flow<List>> {
        if (chatId.isBlank()) return emptyFlow()
        return firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                val resultList = mutableListOf>()
                for (doc in snapshot.documents) {
                    val item = mutableMapOf<String, Any>()
                    item["messageId"] = doc.id
                    val rawData = doc.data
                    if (rawData != null) {
                        for (entry in rawData.entries) {
                            val value = entry.value
                            if (value != null) {
                                item[entry.key] = value
                            }
                        }
                    }
                    resultList.add(item)
                }
                resultList
            }
    }

    suspend fun spinDailyWheel(): Result<Long> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            delay(300L)
            val wonCoins = Random.nextInt(10, 51).toLong()
            val userRef = firestore.collection("users").document(uid)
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

    suspend fun requestCoinRedemption(amount: Long, target: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        if (amount <= 0L) return Result.failure(IllegalArgumentException("Enter valid coins amount"))
        if (target.isBlank()) return Result.failure(IllegalArgumentException("Enter UPI ID or reward handle"))
        return try {
            val userRef = firestore.collection("users").document(uid)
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

    suspend fun updateProfile(
        fullName: String,
        bio: String,
        website: String,
        isPrivate: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        return try {
            firestore.collection("users")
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

    suspend fun getLatestReleaseConfig(): String {
        return "PIVO App Config Ready"
    }
}
