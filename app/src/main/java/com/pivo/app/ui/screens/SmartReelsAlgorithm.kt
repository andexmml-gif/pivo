package com.pivo.app.data.algorithm

import android.content.Context
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln

data class SmartReelItem(
    val id: String,
    val mediaUrl: String,
    val ownerUid: String = "",
    val hashtags: List<String> = emptyList(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val viewsCount: Int = 0,
    val createdAt: Long = 0L,
    val isFollowedCreator: Boolean = false
)

data class ReelInteractionSignal(
    val reelId: String,
    val ownerUid: String,
    val hashtags: List<String>,
    val watchRatio: Float,      // 0f..1.5f+
    val liked: Boolean = false,
    val commented: Boolean = false,
    val shared: Boolean = false,
    val skippedFast: Boolean = false
)

class ReelsSeenStore(context: Context) {
    private val prefs = context.getSharedPreferences("pivo_reels_seen_v1", Context.MODE_PRIVATE)

    fun getRecentSeenMap(ttlMillis: Long = 48L * 60L * 60L * 1000L): Map<String, Long> {
        val now = System.currentTimeMillis()
        val raw = prefs.getString("seen_entries", "").orEmpty()
        if (raw.isBlank()) return emptyMap()

        val result = LinkedHashMap<String, Long>()
        for (line in raw.lines()) {
            val parts = line.split("|", limit = 2)
            val key = parts.getOrNull(0)?.trim().orEmpty()
            val ts = parts.getOrNull(1)?.toLongOrNull() ?: 0L
            if (key.isNotBlank() && ts > 0L && (now - ts) <= ttlMillis) {
                result[key] = ts
            }
        }
        return result
    }

    fun markSeen(keys: Collection<String>, maxEntries: Int = 500) {
        if (keys.isEmpty()) return
        val now = System.currentTimeMillis()
        val merged = LinkedHashMap(getRecentSeenMap(ttlMillis = 7L * 24L * 60L * 60L * 1000L))
        for (k in keys) {
            val clean = k.trim().lowercase(Locale.ROOT)
            if (clean.isNotBlank()) {
                merged[clean] = now
            }
        }
        val trimmed = merged.entries
            .sortedByDescending { it.value }
            .take(maxEntries)
            .joinToString("\n") { "${it.key}|${it.value}" }

        prefs.edit().putString("seen_entries", trimmed).apply()
    }
}

class UserTasteProfile {
    private val creatorAffinity = HashMap<String, Double>()
    private val tagAffinity = HashMap<String, Double>()

    fun record(signal: ReelInteractionSignal) {
        val owner = signal.ownerUid.trim()
        var delta = when {
            signal.skippedFast -> -18.0
            signal.watchRatio >= 0.85f -> 22.0
            signal.watchRatio >= 0.45f -> 8.0
            else -> -4.0
        }
        if (signal.liked) delta += 16.0
        if (signal.commented) delta += 24.0
        if (signal.shared) delta += 30.0

        if (owner.isNotBlank()) {
            creatorAffinity[owner] = (creatorAffinity[owner] ?: 0.0) + delta
        }
        for (rawTag in signal.hashtags) {
            val tag = rawTag.trim().lowercase(Locale.ROOT)
            if (tag.isNotBlank()) {
                tagAffinity[tag] = (tagAffinity[tag] ?: 0.0) + (delta * 0.5)
            }
        }
    }

    fun creatorScore(ownerUid: String): Double = creatorAffinity[ownerUid.trim()] ?: 0.0

    fun tagScore(tags: List<String>): Double =
        tags.sumOf { tagAffinity[it.trim().lowercase(Locale.ROOT)] ?: 0.0 }
}

object SmartReelsAlgorithm {

    fun rankFeed(
        items: List<SmartReelItem>,
        taste: UserTasteProfile,
        sessionSeenIds: Set<String>,
        persistedSeenMap: Map<String, Long>,
        startVideoId: String? = null,
        sessionSeed: Long = System.currentTimeMillis()
    ): List<SmartReelItem> {
        if (items.isEmpty()) return emptyList()

        // Deduplicate by mediaUrl (fallback id)
        val unique = LinkedHashMap<String, SmartReelItem>()
        for (item in items) {
            val key = item.mediaUrl.trim().substringBefore("?").lowercase(Locale.ROOT)
                .ifBlank { item.id.trim().lowercase(Locale.ROOT) }
            if (key.isBlank()) continue
            val prev = unique[key]
            if (prev == null || item.createdAt > prev.createdAt) unique[key] = item
        }

        val unseen = mutableListOf<SmartReelItem>()
        val seen = mutableListOf<SmartReelItem>()
        for (item in unique.values) {
            val idKey = item.id.trim().lowercase(Locale.ROOT)
            val isSeen = idKey in sessionSeenIds || idKey in persistedSeenMap
            if (isSeen) seen.add(item) else unseen.add(item)
        }

        val now = System.currentTimeMillis()
        val scoredUnseen = unseen.sortedByDescending { item ->
            val ageHours = ((now - item.createdAt).coerceAtLeast(0L)) / 3_600_000.0
            val freshness = 85.0 / (1.0 + ageHours / 18.0)
            val engagement =
                (ln((item.likesCount + 1).toDouble()) * 14.0) +
                    (ln((item.commentsCount + 1).toDouble()) * 20.0) +
                    (ln((item.sharesCount + 1).toDouble()) * 26.0) +
                    (ln((item.viewsCount + 1).toDouble()) * 4.0)
            val followBoost = if (item.isFollowedCreator) 32.0 else 0.0
            val personalAffinity = taste.creatorScore(item.ownerUid) + taste.tagScore(item.hashtags)
            val explorationJitter = (abs((item.id.hashCode().toLong() xor sessionSeed) % 19L)).toDouble()

            freshness + engagement + followBoost + personalAffinity + explorationJitter
        }

        // Inject ~1 discovery slot every 5 items from lower-view/newer pool
        val blended = injectExplorationSlots(scoredUnseen, interval = 5)

        // Diversity pass: avoid same creator back-to-back
        val spaced = spaceCreators(blended)

        // Cooldown fallback: oldest seen first
        val fallbackSeen = seen.sortedBy { persistedSeenMap[it.id.lowercase(Locale.ROOT)] ?: Long.MAX_VALUE }
        val finalList = (spaced + fallbackSeen).toMutableList()

        if (!startVideoId.isNullOrBlank()) {
            val idx = finalList.indexOfFirst { it.id == startVideoId }
            if (idx > 0) {
                val pinned = finalList.removeAt(idx)
                finalList.add(0, pinned)
            }
        }
        return finalList
    }

    private fun injectExplorationSlots(
        ranked: List<SmartReelItem>,
        interval: Int
    ): List<SmartReelItem> {
        if (ranked.size < interval + 2) return ranked
        val mainPool = ranked.toMutableList()
        val discoveryPool = ranked
            .filter { it.viewsCount < 250 && !it.isFollowedCreator }
            .takeLast(maxOf(2, ranked.size / 4))
            .toMutableList()

        if (discoveryPool.isEmpty()) return ranked

        val output = ArrayList<SmartReelItem>(ranked.size)
        var slot = 0
        while (mainPool.isNotEmpty()) {
            val item = mainPool.removeAt(0)
            if (item !in output) output.add(item)
            slot++
            if (slot % interval == 0 && discoveryPool.isNotEmpty()) {
                val candidate = discoveryPool.removeAt(0)
                if (candidate !in output) {
                    output.add(candidate)
                    mainPool.remove(candidate)
                }
            }
        }
        return output
    }

    private fun spaceCreators(items: List<SmartReelItem>): List<SmartReelItem> {
        val pool = items.toMutableList()
        val result = ArrayList<SmartReelItem>(pool.size)
        var lastCreator = ""
        while (pool.isNotEmpty()) {
            val idx = pool.indexOfFirst { it.ownerUid.isBlank() || it.ownerUid != lastCreator }
            val chosen = if (idx >= 0) pool.removeAt(idx) else pool.removeAt(0)
            result.add(chosen)
            lastCreator = chosen.ownerUid
        }
        return result
    }
}
