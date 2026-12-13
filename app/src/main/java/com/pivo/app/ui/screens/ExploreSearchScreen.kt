package com.pivo.app.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import android.widget.VideoView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val GlowVoidBg = Color(0xFF0B0314)
private val GlowPlumBg = Color(0xFF17052C)
private val GlowCardBg = Color(0xFF1B092E)
private val GlowViolet = Color(0xFFA855F7)
private val GlowMagenta = Color(0xFFD946EF)

private data class RotatingHeadlineStyle(
    val text: String,
    val badge: String,
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val fontWeight: FontWeight,
    val letterSpacingSp: Float,
    val color: Color
)

private val RotatingExploreHeadlines = listOf(
    RotatingHeadlineStyle("Explore World", "COSMIC", FontFamily.SansSerif, FontStyle.Normal, FontWeight.ExtraBold, 0.5f, Color.White),
    RotatingHeadlineStyle("Explore New Gen World", "NEW GEN", FontFamily.SansSerif, FontStyle.Italic, FontWeight.Black, 1.1f, GlowMagenta),
    RotatingHeadlineStyle("Enter Cosmic Vibes", "VIBE", FontFamily.Serif, FontStyle.Normal, FontWeight.Bold, 0.4f, Color(0xFFE9D5FF)),
    RotatingHeadlineStyle("Discover Trend Makers", "TREND", FontFamily.Monospace, FontStyle.Normal, FontWeight.Bold, 0.2f, Color(0xFFF5D0FE)),
    RotatingHeadlineStyle("Next-Gen Reels Hub", "REELS", FontFamily.SansSerif, FontStyle.Normal, FontWeight.Black, 1.4f, Color(0xFFC084FC)),
    RotatingHeadlineStyle("Pulse Of PIVO", "PULSE", FontFamily.Serif, FontStyle.Italic, FontWeight.ExtraBold, 0.8f, Color(0xFFF472B6)),
    RotatingHeadlineStyle("Unleash Viral Drops", "DROPS", FontFamily.Monospace, FontStyle.Italic, FontWeight.Bold, 0.3f, Color(0xFFDDD6FE)),
    RotatingHeadlineStyle("Creator Cosmos Live", "LIVE", FontFamily.SansSerif, FontStyle.Normal, FontWeight.Bold, 0.9f, Color(0xFFE879F9))
)

internal data class UploadedVideoEntry(
    val id: String = "",
    val ownerUid: String = "",
    val username: String = "",
    val avatarUrl: String = "",
    val titleOrCaption: String = "",
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val hashtags: List<String> = emptyList(),
    val likesCount: Int = 0,
    val createdAt: Long = 0L
)

private fun UploadedVideoEntry.toProfileReelItem(): ProfileReelItem = ProfileReelItem(
    id = id,
    videoUrl = mediaUrl,
    thumbnailUrl = thumbnailUrl,
    caption = titleOrCaption,
    createdAt = createdAt
)

private fun lookupDpValue(rawMap: Map<String, String>, lookupKey: String): String {
    if (lookupKey.isBlank()) return ""
    val clean = lookupKey.trim()
    return rawMap[clean]?.trim()
        ?: rawMap[clean.lowercase(Locale.ROOT)]?.trim()
        ?: ""
}

internal fun normalizeExploreImageModel(raw: String): Any? {
    val clean = raw.trim()
    if (clean.isEmpty() || clean.equals("null", ignoreCase = true) || clean.equals("none", ignoreCase = true)) {
        return null
    }
    if (clean.startsWith("data:image", ignoreCase = true)) {
        val base64Part = clean.substringAfter(",", missingDelimiterValue = "")
        if (base64Part.isNotBlank()) {
            return try {
                Base64.decode(base64Part, Base64.DEFAULT)
            } catch (_: Exception) {
                clean
            }
        }
    }
    if (!clean.startsWith("http", ignoreCase = true) &&
        !clean.startsWith("content://", ignoreCase = true) &&
        !clean.startsWith("file://", ignoreCase = true) &&
        !clean.startsWith("android.resource://", ignoreCase = true) &&
        clean.length > 80
    ) {
        return try {
            Base64.decode(clean, Base64.DEFAULT)
        } catch (_: Exception) {
            clean
        }
    }
    return clean
}

private fun cleanImageCandidate(raw: Any?): String {
    val value = raw?.toString()?.trim().orEmpty()
    if (value.isBlank() || value.equals("null", ignoreCase = true) || value.equals("none", ignoreCase = true)) {
        return ""
    }
    return value
}

private fun extractDpFromMap(map: Map<*, *>?, depth: Int = 0): String {
    if (map == null || depth > 3) return ""
    val keys = listOf(
        "avatarUrl", "photoUrl", "profileUrl", "profileImage",
        "profilePic", "profilePicture", "dpUrl", "dp",
        "imageUrl", "image", "avatar", "userAvatar", "userPhoto",
        "ownerAvatar", "creatorAvatar", "authorAvatar", "thumbUrl"
    )
    for (k in keys) {
        val v = cleanImageCandidate(map[k])
        if (v.isNotBlank()) return v
    }
    for ((key, value) in map) {
        val keyName = key?.toString()?.lowercase(Locale.ROOT).orEmpty()
        if (keyName.contains("avatar") || keyName.contains("photo") || keyName.contains("dp") || keyName.contains("profile")) {
            val v = cleanImageCandidate(value)
            if (v.isNotBlank()) return v
        }
        if (value is Map<*, *>) {
            val found = extractDpFromMap(value, depth + 1)
            if (found.isNotBlank()) return found
        }
    }
    return ""
}

private fun extractDpFromDoc(doc: DocumentSnapshot, fallback: String = ""): String {
    val fromMap = extractDpFromMap(doc.data)
    if (fromMap.isNotBlank()) return fromMap
    return cleanImageCandidate(fallback)
}

private fun parseHashtags(text: String): List<String> {
    if (text.isBlank()) return emptyList()
    return Regex("#([A-Za-z0-9_]+)")
        .findAll(text)
        .map { matchResult -> "#" + matchResult.groupValues[1].lowercase(Locale.ROOT) }
        .distinct()
        .toList()
}

private fun makeExploreThumbUrl(videoUrl: String, explicitThumb: String): String {
    val cleanThumb = cleanImageCandidate(explicitThumb)
    if (cleanThumb.isNotBlank()) {
        return cleanThumb
    }
    val cleanVid = videoUrl.trim()
    if (cleanVid.contains("/video/upload/")) {
        return cleanVid
            .replace("/video/upload/", "/video/upload/so_1/")
            .substringBeforeLast(".") + ".jpg"
    }
    return cleanVid
}

private fun parseReelDocs(
    colName: String,
    docs: List<DocumentSnapshot>,
    dpByUid: Map<String, String>,
    dpByUsername: Map<String, String>
): List<UploadedVideoEntry> {
    return docs.mapNotNull { doc ->
        val data = doc.data ?: return@mapNotNull null
        val rawMedia = (data["videoUrl"]?.toString()
            ?: data["mediaUrl"]?.toString()
            ?: data["url"]?.toString()
            ?: "").trim()

        val mediaTypeStr = data["mediaType"]?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
        val isReelFlag = (data["isReelVideo"] as? Boolean == true) ||
            colName == "pivo_reels" ||
            colName == "reels" ||
            mediaTypeStr == "video" ||
            mediaTypeStr == "reel" ||
            rawMedia.contains("/video/upload/", ignoreCase = true) ||
            rawMedia.endsWith(".mp4", ignoreCase = true) ||
            rawMedia.endsWith(".mov", ignoreCase = true) ||
            rawMedia.endsWith(".webm", ignoreCase = true)

        if (!isReelFlag || rawMedia.isBlank() || rawMedia.equals("null", ignoreCase = true)) {
            return@mapNotNull null
        }

        val caption = (data["caption"]?.toString()
            ?: data["title"]?.toString()
            ?: data["description"]?.toString()
            ?: "").trim()

        val extraTags = (data["hashtags"] as? List<*>)
            ?.mapNotNull { it?.toString()?.trim()?.lowercase(Locale.ROOT) }
            ?.map { if (it.startsWith("#")) it else "#$it" }
            .orEmpty()

        val likesList = data["likes"] as? List<*>
        val likesNum = (data["likesCount"] as? Number)?.toInt() ?: likesList?.size ?: 0

        val owner = (data["userId"]?.toString()
            ?: data["uid"]?.toString()
            ?: data["ownerId"]?.toString()
            ?: "").trim()

        val uname = (data["username"]?.toString()
            ?: data["userHandle"]?.toString()
            ?: "pivo_user").trim().removePrefix("@")

        val explicitThumb = (data["thumbnailUrl"]?.toString()
            ?: data["thumbUrl"]?.toString()
            ?: data["coverUrl"]?.toString()
            ?: data["imageUrl"]?.toString()
            ?: "").trim()

        val uidDp = lookupDpValue(dpByUid, owner)
        val unameDp = lookupDpValue(dpByUsername, uname.lowercase(Locale.ROOT))
        val vidDp = extractDpFromDoc(doc).ifBlank { uidDp.ifBlank { unameDp } }

        val createdTs = (data["createdAt"] as? Number)?.toLong()
            ?: (data["timestamp"] as? Number)?.toLong()
            ?: 0L

        UploadedVideoEntry(
            id = (data["reelId"]?.toString() ?: data["postId"]?.toString() ?: data["id"]?.toString() ?: doc.id).ifBlank { doc.id },
            ownerUid = owner,
            username = uname.ifBlank { "pivo_user" },
            avatarUrl = vidDp,
            titleOrCaption = caption.ifBlank { "Uploaded Reel" },
            mediaUrl = rawMedia,
            thumbnailUrl = makeExploreThumbUrl(rawMedia, explicitThumb),
            hashtags = (parseHashtags(caption) + extraTags).distinct(),
            likesCount = likesNum,
            createdAt = createdTs
        )
    }
}

@Composable
fun ExploreSearchScreen(
    repository: PivoRepository,
    onOpenUserProfile: (PivoUser) -> Unit = {},
    onOpenUserProfileById: (String) -> Unit = {},
    onOpenVideo: (videoId: String, mediaUrl: String, caption: String) -> Unit = { _, _, _ -> },
    onOpenReelsFeed: (startVideoId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)
    val followingList: List<String> = currentUser?.followingList ?: emptyList()

    var headlineIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2400L)
            headlineIndex = (headlineIndex + 1) % RotatingExploreHeadlines.size
        }
    }
    val activeHeadline = RotatingExploreHeadlines[headlineIndex]

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterTab by remember { mutableStateOf("All") }
    var reelFeedList by remember { mutableStateOf<List<UploadedVideoEntry>>(emptyList()) }
    var reelStartIndex by remember { mutableStateOf<Int?>(null) }

    var selectedCreator by remember { mutableStateOf<PivoUser?>(null) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var firestoreUsers by remember { mutableStateOf<List<PivoUser>>(emptyList()) }
    var dpByUid by remember { mutableStateOf(emptyMap<String, String>()) }
    var dpByUsername by remember { mutableStateOf(emptyMap<String, String>()) }
    var rawVideosList by remember { mutableStateOf<List<UploadedVideoEntry>>(emptyList()) }

    DisposableEffect(refreshTrigger, currentUid) {
        val regs = mutableListOf<ListenerRegistration>()
        val perCollectionMap = HashMap<String, List<UploadedVideoEntry>>()
        val latestDocsByCollection = HashMap<String, List<DocumentSnapshot>>()
        var latestUidMap = HashMap<String, String>()
        var latestUnameMap = HashMap<String, String>()

        fun recomputeAllVideos() {
            val combined = mutableListOf<UploadedVideoEntry>()
            for ((colName, docs) in latestDocsByCollection) {
                combined.addAll(parseReelDocs(colName, docs, latestUidMap, latestUnameMap))
            }
            perCollectionMap.clear()
            rawVideosList = combined
        }

        regs += firestore.collection("pivo_users").limit(250)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val uidMap = HashMap<String, String>()
                val unameMap = HashMap<String, String>()
                val parsedUsers = mutableListOf<PivoUser>()

                for (doc in snap.documents) {
                    val obj = doc.toObject(PivoUser::class.java) ?: PivoUser()
                    val docUid = obj.uid.trim().ifBlank { doc.id.trim() }
                    val dp = extractDpFromDoc(doc, obj.avatarUrl)

                    val finalUser = obj.copy(
                        uid = docUid,
                        avatarUrl = dp
                    )
                    parsedUsers.add(finalUser)
                    if (docUid.isNotBlank() && dp.isNotBlank()) {
                        uidMap[docUid] = dp
                        uidMap[docUid.lowercase(Locale.ROOT)] = dp
                    }
                    val uKey = finalUser.username.trim().removePrefix("@").lowercase(Locale.ROOT)
                    if (uKey.isNotBlank() && dp.isNotBlank()) {
                        unameMap[uKey] = dp
                    }
                }

                latestUidMap = uidMap
                latestUnameMap = unameMap
                firestoreUsers = parsedUsers
                dpByUid = uidMap
                dpByUsername = unameMap
                recomputeAllVideos()
            }

        val reelCols = listOf("pivo_reels", "reels", "pivo_posts", "posts")
        for (colName in reelCols) {
            regs += firestore.collection(colName).limit(100)
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    latestDocsByCollection[colName] = snap.documents
                    recomputeAllVideos()
                }
        }

        onDispose {
            regs.forEach { it.remove() }
        }
    }

    val mergedAllUsers: List<PivoUser> = remember(allUsers, firestoreUsers, dpByUid, dpByUsername) {
        val byId = LinkedHashMap<String, PivoUser>()
        for (u in (firestoreUsers + allUsers)) {
            val cleanUid = u.uid.trim()
            if (cleanUid.isNotBlank()) {
                val existing = byId[cleanUid]
                val cleanUname = u.username.trim().removePrefix("@")
                    .ifBlank { existing?.username?.removePrefix("@") ?: "" }
                val uidDp = lookupDpValue(dpByUid, cleanUid)
                val unameDp = lookupDpValue(dpByUsername, cleanUname.lowercase(Locale.ROOT))
                val resolvedDp = cleanImageCandidate(u.avatarUrl)
                    .ifBlank { cleanImageCandidate(existing?.avatarUrl) }
                    .ifBlank { uidDp }
                    .ifBlank { unameDp }

                byId[cleanUid] = (existing ?: u).copy(
                    uid = cleanUid,
                    username = cleanUname,
                    fullName = u.fullName.trim().ifBlank { existing?.fullName ?: "" },
                    bio = u.bio.trim().ifBlank { existing?.bio ?: "" },
                    avatarUrl = resolvedDp,
                    isVerified = u.isVerified || (existing?.isVerified == true),
                    followingList = if (u.followingList.isNotEmpty()) u.followingList else (existing?.followingList ?: emptyList()),
                    followersList = if (u.followersList.isNotEmpty()) u.followersList else (existing?.followersList ?: emptyList())
                )
            }
        }
        byId.values.toList()
    }

    val creators: List<PivoUser> = remember(mergedAllUsers, currentUid) {
        mergedAllUsers.filter { it.uid != currentUid && it.uid.isNotBlank() }
    }

    val hydratedVideos: List<UploadedVideoEntry> = remember(rawVideosList, dpByUid, dpByUsername, mergedAllUsers) {
        val userMap = mergedAllUsers.associateBy { it.uid }
        val deduped = LinkedHashMap<String, UploadedVideoEntry>()
        val sortedList: List<UploadedVideoEntry> = rawVideosList.sortedByDescending { item -> item.createdAt }

        for (video in sortedList) {
            val cleanHandle = video.username.removePrefix("@").trim()
            val matchedUser = userMap[video.ownerUid] ?: mergedAllUsers.firstOrNull {
                it.username.isNotBlank() && it.username.equals(cleanHandle, ignoreCase = true)
            }
            val resolvedOwnerUid = video.ownerUid.ifBlank { matchedUser?.uid ?: "" }
            val uidDp = lookupDpValue(dpByUid, resolvedOwnerUid)
            val unameDp = lookupDpValue(dpByUsername, cleanHandle.lowercase(Locale.ROOT))
            val liveDp = cleanImageCandidate(video.avatarUrl)
                .ifBlank { cleanImageCandidate(matchedUser?.avatarUrl) }
                .ifBlank { uidDp }
                .ifBlank { unameDp }

            val hydrated = video.copy(
                ownerUid = resolvedOwnerUid,
                username = cleanHandle.ifBlank { matchedUser?.username ?: "pivo_user" },
                avatarUrl = liveDp
            )
            val key = "${hydrated.mediaUrl.take(70)}_${hydrated.createdAt}"
            if (!deduped.containsKey(key)) {
                deduped[key] = hydrated
            }
        }

        deduped.values.toList()
    }

    val rawLower = searchQuery.trim().lowercase(Locale.ROOT)
    val cleanQuery = rawLower.removePrefix("#")

    val filteredCreators: List<PivoUser> = remember(cleanQuery, creators) {
        if (cleanQuery.isEmpty()) {
            creators
        } else {
            creators.filter { user: PivoUser ->
                user.username.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    user.fullName.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    user.bio.lowercase(Locale.ROOT).contains(cleanQuery)
            }
        }
    }

    val filteredVideos: List<UploadedVideoEntry> = remember(cleanQuery, rawLower, hydratedVideos, selectedFilterTab) {
        if (cleanQuery.isEmpty()) {
            hydratedVideos
        } else {
            hydratedVideos.filter { video ->
                val matchesNameOrUser = video.titleOrCaption.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    video.username.lowercase(Locale.ROOT).contains(cleanQuery)
                val matchesHashtag = video.hashtags.any { tag ->
                    tag.removePrefix("#").contains(cleanQuery) || tag.contains(rawLower)
                }
                if (selectedFilterTab == "Hashtags") matchesHashtag else (matchesNameOrUser || matchesHashtag)
            }
        }
    }

    val videoRows: List<List<UploadedVideoEntry>> = remember(filteredVideos) {
        filteredVideos.chunked(3)
    }

    val trendingHashtags: List<String> = remember(hydratedVideos) {
        val counts = mutableMapOf<String, Int>()
        hydratedVideos.forEach { vid ->
            vid.hashtags.forEach { tag ->
                counts[tag] = (counts[tag] ?: 0) + 1
            }
        }
        if (counts.isEmpty()) {
            listOf("#reels", "#trending", "#pivo", "#creator", "#music", "#gaming")
        } else {
            counts.entries.sortedByDescending { it.value }.map { it.key }.take(8)
        }
    }

    fun openCreatorProfile(targetUser: PivoUser) {
        val resolvedTarget = if (targetUser.uid.isNotBlank()) {
            mergedAllUsers.firstOrNull { it.uid == targetUser.uid } ?: targetUser
        } else {
            mergedAllUsers.firstOrNull {
                it.username.equals(targetUser.username.removePrefix("@"), ignoreCase = true)
            } ?: targetUser
        }
        if (resolvedTarget.uid.isBlank() || resolvedTarget.uid == currentUid) return

        selectedCreator = resolvedTarget
        onOpenUserProfile(resolvedTarget)
        onOpenUserProfileById(resolvedTarget.uid)
    }

    fun openCreatorByHandleOrId(userId: String, username: String) {
        val cleanHandle = username.removePrefix("@").trim()
        val uidDp = lookupDpValue(dpByUid, userId)
        val unameDp = lookupDpValue(dpByUsername, cleanHandle.lowercase(Locale.ROOT))
        val fallbackDp = uidDp.ifBlank { unameDp }
        val matched = mergedAllUsers.firstOrNull { it.uid == userId && userId.isNotBlank() }
            ?: mergedAllUsers.firstOrNull {
                cleanHandle.isNotBlank() && it.username.equals(cleanHandle, ignoreCase = true)
            }
            ?: PivoUser(
                uid = userId,
                username = cleanHandle.ifBlank { userId.take(8) },
                fullName = cleanHandle.ifBlank { userId.take(8) },
                avatarUrl = fallbackDp
            )
        openCreatorProfile(matched)
    }

    fun openScrollableReelsFeed(videoList: List<UploadedVideoEntry>, clickedVideo: UploadedVideoEntry) {
        val idx = videoList.indexOfFirst { it.id == clickedVideo.id && it.mediaUrl == clickedVideo.mediaUrl }
        reelFeedList = videoList
        reelStartIndex = if (idx >= 0) idx else 0
        onOpenVideo(clickedVideo.id, clickedVideo.mediaUrl, clickedVideo.titleOrCaption)
        onOpenReelsFeed(clickedVideo.id)
    }

    fun toggleFollow(targetUser: PivoUser, isFollowed: Boolean) {
        if (currentUid.isBlank() || targetUser.uid.isBlank()) return
        val displayUsername = targetUser.username.ifBlank { targetUser.uid.take(8) }

        scope.launch {
            try {
                val myRef = firestore.collection("pivo_users").document(currentUid)
                val targetRef = firestore.collection("pivo_users").document(targetUser.uid)
                if (isFollowed) {
                    myRef.update("followingList", FieldValue.arrayRemove(targetUser.uid)).await()
                    targetRef.update("followersList", FieldValue.arrayRemove(currentUid)).await()
                    Toast.makeText(context, "Unfollowed @$displayUsername", Toast.LENGTH_SHORT).show()
                } else {
                    myRef.update("followingList", FieldValue.arrayUnion(targetUser.uid)).await()
                    targetRef.update("followersList", FieldValue.arrayUnion(currentUid)).await()
                    Toast.makeText(context, "Following @$displayUsername", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Action failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GlowPlumBg, GlowVoidBg, VoidBlack)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GlowMagenta.copy(alpha = 0.24f),
                            GlowViolet.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(x = 860f, y = 0f),
                        radius = 520f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(GlowCardBg, GlowPlumBg)
                        )
                    )
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(GlowViolet.copy(alpha = 0.3f), GlowMagenta.copy(alpha = 0.22f))),
                        RoundedCornerShape(0.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GlowMagenta.copy(alpha = 0.2f))
                                .border(1.dp, GlowMagenta.copy(alpha = 0.45f), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${activeHeadline.badge} • ${headlineIndex + 1}/8",
                                color = GlowMagenta,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = "${filteredCreators.size} creators • ${hydratedVideos.size} videos",
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                    }

                    AnimatedContent(
                        targetState = activeHeadline,
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically(tween(260)) { -it / 2 }) togetherWith
                                (fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 })
                        },
                        label = "explore_headline_anim"
                    ) { itemStyle ->
                        Text(
                            text = itemStyle.text,
                            color = itemStyle.color,
                            fontFamily = itemStyle.fontFamily,
                            fontStyle = itemStyle.fontStyle,
                            fontWeight = itemStyle.fontWeight,
                            letterSpacing = itemStyle.letterSpacingSp.sp,
                            fontSize = 18.5.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { refreshTrigger += 1 },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GlowCardBg)
                        .border(1.dp, GlowViolet.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = GlowMagenta,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = GlowMagenta)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "Search account, video title, or #hashtag...",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = GlowCardBg.copy(alpha = 0.92f),
                            unfocusedContainerColor = GlowCardBg.copy(alpha = 0.72f),
                            focusedBorderColor = GlowMagenta,
                            unfocusedBorderColor = GlowViolet.copy(alpha = 0.35f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val filterTabs = listOf("All", "Creators", "Videos", "Hashtags")
                        items(filterTabs) { tab ->
                            val active = selectedFilterTab == tab
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(GlowMagenta, GlowViolet))
                                        else Brush.horizontalGradient(listOf(GlowCardBg, GlowCardBg))
                                    )
                                    .border(
                                        1.dp,
                                        if (active) Color.White.copy(alpha = 0.6f) else GlowViolet.copy(alpha = 0.3f),
                                        CircleShape
                                    )
                                    .clickable { selectedFilterTab = tab }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tab,
                                    color = if (active) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(trendingHashtags) { tag ->
                            val selectedTag = rawLower == tag || cleanQuery == tag.removePrefix("#")
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selectedTag) GlowViolet.copy(alpha = 0.32f) else GlowCardBg)
                                    .border(
                                        1.dp,
                                        if (selectedTag) GlowMagenta else GlowViolet.copy(alpha = 0.25f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        searchQuery = if (selectedTag) "" else tag
                                        selectedFilterTab = "Videos"
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tag,
                                    contentDescription = null,
                                    tint = GlowMagenta,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tag.removePrefix("#"),
                                    color = TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (selectedFilterTab == "All" || selectedFilterTab == "Creators") {
                    if (filteredCreators.isNotEmpty()) {
                        item {
                            Text(
                                text = if (cleanQuery.isEmpty()) "Creators" else "Accounts",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(filteredCreators, key = { item: PivoUser -> "u_${item.uid}" }) { creator: PivoUser ->
                            val creatorId: String = creator.uid
                            val isFollowed: Boolean = followingList.contains(creatorId)
                            val followsMe: Boolean = currentUid.isNotBlank() &&
                                (creator.followingList.contains(currentUid) || creator.followersList.contains(currentUid))
                            val displayUsername = creator.username.removePrefix("@").ifBlank { creatorId.take(8) }
                            val initialLetter: String = displayUsername
                                .take(1)
                                .uppercase(Locale.ROOT)
                                .ifBlank { "P" }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(GlowCardBg)
                                    .border(
                                        1.dp,
                                        Brush.horizontalGradient(
                                            listOf(GlowViolet.copy(alpha = 0.42f), GlowMagenta.copy(alpha = 0.24f))
                                        ),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable { openCreatorProfile(creator) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CreatorDpAvatar(
                                    avatarUrl = creator.avatarUrl,
                                    fallbackInitial = initialLetter,
                                    sizeDp = 50,
                                    modifier = Modifier.clickable { openCreatorProfile(creator) }
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { openCreatorProfile(creator) }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = creator.fullName.ifBlank { displayUsername },
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (creator.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Verified",
                                                tint = GlowMagenta,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "@$displayUsername",
                                        color = GlowMagenta.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable { openCreatorProfile(creator) }
                                    )
                                    if (creator.bio.isNotBlank()) {
                                        Text(
                                            text = creator.bio,
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    val actionLabel = when {
                                        isFollowed -> "Following"
                                        followsMe -> "Follow Back"
                                        else -> "Follow"
                                    }
                                    val actionContainerColor = when {
                                        isFollowed -> CosmicSurface
                                        followsMe -> GlowMagenta
                                        else -> PivoViolet
                                    }

                                    Button(
                                        onClick = { toggleFollow(creator, isFollowed) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = actionContainerColor)
                                    ) {
                                        Text(
                                            text = actionLabel,
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { openCreatorProfile(creator) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("View", color = TextPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    } else if (selectedFilterTab == "Creators") {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No matching creators found.", color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                }

                if (selectedFilterTab == "All" || selectedFilterTab == "Videos" || selectedFilterTab == "Hashtags") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = GlowMagenta,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (cleanQuery.isEmpty()) {
                                        "All Uploaded Videos (${filteredVideos.size})"
                                    } else {
                                        "Videos & Hashtags (${filteredVideos.size})"
                                    },
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (filteredVideos.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlowCardBg)
                                    .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No videos uploaded yet.",
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        items(videoRows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (colIndex in 0 until 3) {
                                    val vid = rowItems.getOrNull(colIndex)
                                    if (vid != null) {
                                        ProfileStyleVideoTile(
                                            video = vid,
                                            modifier = Modifier.weight(1f),
                                            onClick = { openScrollableReelsFeed(filteredVideos, vid) },
                                            onUsernameClick = { openCreatorByHandleOrId(vid.ownerUid, vid.username) }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val startIdx = reelStartIndex
        val activeFeed = if (reelFeedList.isNotEmpty()) reelFeedList else filteredVideos
        if (startIdx != null && activeFeed.isNotEmpty()) {
            val safeStart = startIdx.coerceIn(0, activeFeed.lastIndex)
            val pagerState = rememberPagerState(
                initialPage = safeStart,
                pageCount = { activeFeed.size }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidBlack)
                    .navigationBarsPadding()
            ) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val reelItem = activeFeed[page]
                    val isCurrentPage = pagerState.currentPage == page
                    var isBuffering by remember(reelItem.mediaUrl) { mutableStateOf(true) }
                    var isPaused by remember(reelItem.mediaUrl) { mutableStateOf(false) }
                    var loadedUrl by remember(reelItem.mediaUrl) { mutableStateOf("") }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(VoidBlack)
                            .clickable {
                                if (isCurrentPage) {
                                    isPaused = !isPaused
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        mp.setOnInfoListener { _, what, _ ->
                                            when (what) {
                                                MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START,
                                                MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                                                    isBuffering = false
                                                }
                                                MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                                                    if (!isPlaying) isBuffering = true
                                                }
                                            }
                                            true
                                        }
                                        isBuffering = false
                                        if (isCurrentPage && !isPaused) {
                                            start()
                                        }
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        isBuffering = false
                                        true
                                    }
                                }
                            },
                            update = { view ->
                                val targetUri = reelItem.mediaUrl.trim()
                                if (targetUri.isNotBlank() && loadedUrl != targetUri) {
                                    loadedUrl = targetUri
                                    isBuffering = true
                                    view.setVideoURI(Uri.parse(targetUri))
                                }
                                if (isCurrentPage) {
                                    if (!isPaused) {
                                        if (!view.isPlaying) {
                                            view.start()
                                        }
                                    } else if (view.isPlaying) {
                                        view.pause()
                                    }
                                } else if (view.isPlaying) {
                                    view.pause()
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (isBuffering && isCurrentPage) {
                            CircularProgressIndicator(
                                color = GlowMagenta,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        if (isPaused && isCurrentPage) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(VoidBlack.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Paused",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, VoidBlack.copy(alpha = 0.88f))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.clickable {
                                    val itemToOpen = reelItem
                                    reelStartIndex = null
                                    openCreatorByHandleOrId(itemToOpen.ownerUid, itemToOpen.username)
                                }
                            ) {
                                CreatorDpAvatar(
                                    avatarUrl = reelItem.avatarUrl,
                                    fallbackInitial = reelItem.username.removePrefix("@")
                                        .take(1).uppercase(Locale.ROOT).ifBlank { "V" },
                                    sizeDp = 28
                                )
                                Text(
                                    text = "@${reelItem.username.removePrefix("@")} • ${page + 1}/${activeFeed.size}",
                                    color = GlowMagenta,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = reelItem.titleOrCaption,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap to ${if (isPaused) "play" else "pause"} • Swipe up/down for next reel",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { reelStartIndex = null },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VoidBlack.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = { reelStartIndex = null },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VoidBlack.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }

        val activeCreator = selectedCreator
        if (activeCreator != null && activeCreator.uid != currentUid) {
            val creatorVideos = hydratedVideos.filter { video ->
                video.ownerUid == activeCreator.uid ||
                    (activeCreator.username.isNotBlank() &&
                        video.username.equals(activeCreator.username.removePrefix("@"), ignoreCase = true))
            }
            UserProfileScreen(
                targetUserId = activeCreator.uid,
                repository = repository,
                initialUser = activeCreator,
                preloadedReels = creatorVideos.map { it.toProfileReelItem() },
                onBack = { selectedCreator = null },
                onOpenReels = { targetReelId ->
                    val matched = creatorVideos.firstOrNull { it.id == targetReelId } ?: creatorVideos.firstOrNull()
                    selectedCreator = null
                    if (matched != null) {
                        openScrollableReelsFeed(creatorVideos.ifEmpty { filteredVideos }, matched)
                    } else if (filteredVideos.isNotEmpty()) {
                        openScrollableReelsFeed(filteredVideos, filteredVideos.first())
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileStyleVideoTile(
    video: UploadedVideoEntry,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onUsernameClick: () -> Unit
) {
    val thumbModel = remember(video.thumbnailUrl) { normalizeExploreImageModel(video.thumbnailUrl) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(GlowCardBg)
            .border(1.dp, GlowViolet.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        if (thumbModel != null) {
            SubcomposeAsyncImage(
                model = thumbModel,
                contentDescription = video.titleOrCaption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, VoidBlack.copy(alpha = 0.65f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(VoidBlack.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .clip(RoundedCornerShape(8.dp))
                .background(VoidBlack.copy(alpha = 0.45f))
                .clickable { onUsernameClick() }
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CreatorDpAvatar(
                avatarUrl = video.avatarUrl,
                fallbackInitial = video.username.removePrefix("@").take(1).uppercase(Locale.ROOT).ifBlank { "V" },
                sizeDp = 18
            )
            Text(
                text = "@${video.username.removePrefix("@")}",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun CreatorDpAvatar(
    avatarUrl: String,
    fallbackInitial: String,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageModel = remember(avatarUrl) { normalizeExploreImageModel(avatarUrl) }
    var imageFailed by remember(avatarUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(GlowMagenta, GlowViolet)))
            .padding(if (sizeDp <= 22) 1.dp else 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(GlowPlumBg),
            contentAlignment = Alignment.Center
        ) {
            if (imageModel != null && !imageFailed) {
                val request = remember(imageModel) {
                    ImageRequest.Builder(context)
                        .data(imageModel)
                        .crossfade(true)
                        .build()
                }
                SubcomposeAsyncImage(
                    model = request,
                    contentDescription = "Profile DP",
                    contentScale = ContentScale.Crop,
                    onError = { imageFailed = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = fallbackInitial,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = (sizeDp * 0.38f).sp
                )
            }
        }
    }
}
