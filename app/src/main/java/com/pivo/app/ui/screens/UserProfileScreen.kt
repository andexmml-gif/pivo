package com.pivo.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.catch

private val ProfileLilac = Color(0xFFB57BFF)
private val ProfileHashtag = Color(0xFFA66BFF)
private val ProfileFollowGradient = Brush.horizontalGradient(listOf(Color(0xFF9B4DFF), Color(0xFFC13CF0)))
private val ProfileStoryRingBrush = Brush.linearGradient(listOf(Color(0xFFE879F9), Color(0xFF9B4DFF), Color(0xFF38BDF8)))

private val AvatarCandidateKeys = listOf(
    "avatarUrl",
    "photoUrl",
    "photoURL",
    "avatar",
    "dp",
    "dpUrl",
    "profilePic",
    "profileImage",
    "profilePhoto",
    "imageUrl",
    "image",
    "avatarBase64",
    "photoBase64"
)

@Immutable
data class ProfileReelItem(
    val id: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val caption: String,
    val createdAt: Long,
    val viewsCount: Int = 0,
    val likesCount: Int = 0
)

@Immutable
private data class UserStoryEntry(
    val id: String,
    val mediaUrl: String,
    val caption: String,
    val isVideo: Boolean,
    val createdAt: Long
)

private fun safeLongFromAny(value: Any?): Long = when (value) {
    is Number -> value.toLong()
    is String -> value.trim().toLongOrNull() ?: 0L
    else -> 0L
}

private fun safeIntFromAny(value: Any?): Int = when (value) {
    is Number -> value.toInt()
    is String -> value.trim().toIntOrNull() ?: 0
    else -> 0
}

private fun cleanImageSource(raw: String?): String {
    val s = raw.orEmpty().trim().trim('"').trim('\'')
    if (s.isBlank() || s.equals("null", ignoreCase = true) || s.equals("none", ignoreCase = true)) {
        return ""
    }
    return s
}

private fun decodeProfileBase64Safe(raw: String): Bitmap? {
    val clean = cleanImageSource(raw)
    if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
    return try {
        val pureBase64 = if (clean.contains("base64,")) {
            clean.substringAfter("base64,")
        } else {
            clean
        }.replace("\\s+".toRegex(), "")
        if (pureBase64.length < 24) return null
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun isProfileMediaSupported(url: String): Boolean {
    val clean = cleanImageSource(url)
    if (clean.isBlank()) return false
    return clean.startsWith("http", ignoreCase = true) ||
        clean.startsWith("data:image", ignoreCase = true) ||
        decodeProfileBase64Safe(clean) != null
}

private fun isProfileVideoUrl(url: String): Boolean {
    val lower = url.lowercase(Locale.ROOT)
    return lower.contains("/video/upload/") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mov") ||
        lower.endsWith(".webm")
}

private fun profileThumbFromVideo(videoUrl: String): String {
    val clean = cleanImageSource(videoUrl)
    return if (clean.contains("/video/upload/")) {
        clean.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
    } else {
        clean
    }
}

private fun formatProfileCount(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000f)
    n >= 1_000 -> String.format(Locale.US, "%.1fK", n / 1_000f)
    else -> n.toString()
}

private fun styledProfileText(text: String): AnnotatedString = buildAnnotatedString {
    text.split(" ").forEachIndexed { i, word ->
        if (i > 0) append(" ")
        if (word.startsWith("#") || word.startsWith("@")) {
            withStyle(SpanStyle(color = ProfileHashtag, fontWeight = FontWeight.Medium)) { append(word) }
        } else {
            append(word)
        }
    }
}

private fun extractBestAvatar(
    doc: DocumentSnapshot?,
    fallbackUser: PivoUser?,
    fallbackReelThumb: String = ""
): String {
    val data = doc?.data
    if (data != null) {
        for (key in AvatarCandidateKeys) {
            val candidate = cleanImageSource(data[key]?.toString())
            if (isProfileMediaSupported(candidate)) {
                return candidate
            }
        }
    }
    val fromFallbackUser = cleanImageSource(fallbackUser?.avatarUrl)
    if (isProfileMediaSupported(fromFallbackUser)) {
        return fromFallbackUser
    }
    val fromThumb = cleanImageSource(fallbackReelThumb)
    if (isProfileMediaSupported(fromThumb)) {
        return fromThumb
    }
    return ""
}

private fun parseReelFromDoc(doc: DocumentSnapshot): ProfileReelItem? {
    val data = doc.data ?: return null
    val videoUrl = cleanImageSource(
        data["videoUrl"]?.toString()
            ?: data["mediaUrl"]?.toString()
            ?: data["url"]?.toString()
    )
    val explicitThumb = cleanImageSource(
        data["thumbnailUrl"]?.toString()
            ?: data["thumbUrl"]?.toString()
            ?: data["imageUrl"]?.toString()
    )

    val isVideo = (data["isReelVideo"] as? Boolean == true) ||
        (data["isReel"] as? Boolean == true) ||
        (data["isVideo"] as? Boolean == true) ||
        (data["mediaType"]?.toString()?.equals("video", ignoreCase = true) == true) ||
        isProfileVideoUrl(videoUrl)

    if (!isVideo) return null

    val thumbUrl = explicitThumb.ifBlank { profileThumbFromVideo(videoUrl) }
    if (!isProfileMediaSupported(videoUrl) && !isProfileMediaSupported(thumbUrl)) return null

    val createdAt = safeLongFromAny(data["createdAt"]).let {
        if (it != 0L) it else safeLongFromAny(data["timestamp"])
    }

    val views = safeIntFromAny(
        data["views"] ?: data["viewCount"] ?: data["viewsCount"] ?: data["playCount"]
    )
    val likes = if (data["likesCount"] != null) {
        safeIntFromAny(data["likesCount"])
    } else {
        (data["likedBy"] as? List<*>)?.size ?: (data["likes"] as? List<*>)?.size ?: 0
    }

    return ProfileReelItem(
        id = (data["reelId"]?.toString() ?: data["postId"]?.toString() ?: doc.id).ifBlank { doc.id },
        videoUrl = videoUrl.ifBlank { thumbUrl },
        thumbnailUrl = thumbUrl,
        caption = (data["caption"]?.toString() ?: data["description"]?.toString().orEmpty()).trim(),
        createdAt = createdAt,
        viewsCount = views,
        likesCount = likes
    )
}

private fun parseStoryFromDoc(doc: DocumentSnapshot, nowMs: Long): UserStoryEntry? {
    val data = doc.data ?: return null
    val mediaUrl = cleanImageSource(
        data["mediaUrl"]?.toString()
            ?: data["imageUrl"]?.toString()
            ?: data["videoUrl"]?.toString()
            ?: data["url"]?.toString()
    )
    if (!isProfileMediaSupported(mediaUrl)) return null

    val expiresAt = safeLongFromAny(data["expiresAt"])
    if (expiresAt > 0L && expiresAt < nowMs) return null

    val createdAt = safeLongFromAny(data["createdAt"]).let {
        if (it != 0L) it else safeLongFromAny(data["timestamp"])
    }
    if (expiresAt == 0L && createdAt > 0L && (nowMs - createdAt) > 24L * 60L * 60L * 1000L) {
        return null
    }

    val mediaType = data["mediaType"]?.toString().orEmpty()
    val isVid = mediaType.equals("video", ignoreCase = true) || isProfileVideoUrl(mediaUrl)

    return UserStoryEntry(
        id = doc.id,
        mediaUrl = mediaUrl,
        caption = (data["caption"]?.toString() ?: data["text"]?.toString().orEmpty()).trim(),
        isVideo = isVid,
        createdAt = createdAt
    )
}

@Composable
fun UserProfileScreen(
    targetUserId: String,
    repository: PivoRepository,
    onBack: () -> Unit,
    onOpenReels: (String?) -> Unit = {},
    onOpenChatWithUser: (String) -> Unit = {},
    initialUser: PivoUser? = null,
    preloadedReels: List<ProfileReelItem> = emptyList()
) {
    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var targetDocSnapshot by remember(targetUserId) { mutableStateOf<DocumentSnapshot?>(null) }
    var isLoadingUser by remember(targetUserId) { mutableStateOf(initialUser == null) }
    var userReels by remember(targetUserId, preloadedReels) {
        mutableStateOf<List<ProfileReelItem>>(preloadedReels)
    }
    var likedReels by remember(targetUserId) { mutableStateOf<List<ProfileReelItem>>(emptyList()) }
    var activeStories by remember(targetUserId) { mutableStateOf<List<UserStoryEntry>>(emptyList()) }
    var selectedTab by remember(targetUserId) { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showFullScreenDp by remember { mutableStateOf(false) }
    var activeStoryIndex by remember { mutableStateOf<Int?>(null) }

    val fallbackUser = remember(allUsers, targetUserId, initialUser) {
        allUsers.find { it.uid == targetUserId } ?: initialUser
    }

    DisposableEffect(targetUserId) {
        val regs = mutableListOf<ListenerRegistration>()
        val collected = mutableListOf<ProfileReelItem>()
        collected.addAll(preloadedReels)

        val storiesByCol = HashMap<String, List<UserStoryEntry>>()

        fun syncReels() {
            val unique = LinkedHashMap<String, ProfileReelItem>()
            collected.sortedByDescending { item -> item.createdAt }.forEach { item ->
                val key = "${item.videoUrl.take(60)}_${item.createdAt}"
                if (!unique.containsKey(key)) {
                    unique[key] = item
                }
            }
            userReels = unique.values.toList()
        }

        fun syncStories() {
            val nowMs = System.currentTimeMillis()
            val merged = LinkedHashMap<String, UserStoryEntry>()
            for ((_, list) in storiesByCol) {
                for (s in list) {
                    if (!merged.containsKey(s.id)) {
                        merged[s.id] = s
                    }
                }
            }
            activeStories = merged.values
                .filter { it.createdAt == 0L || (nowMs - it.createdAt) <= 24L * 60L * 60L * 1000L }
                .sortedBy { it.createdAt }
        }

        if (targetUserId.isNotBlank()) {
            regs += firestore.collection("pivo_users").document(targetUserId)
                .addSnapshotListener { snap, _ ->
                    if (snap != null && snap.exists()) {
                        targetDocSnapshot = snap
                        isLoadingUser = false
                    } else {
                        regs += firestore.collection("users").document(targetUserId)
                            .addSnapshotListener { fallbackSnap, _ ->
                                if (fallbackSnap != null && fallbackSnap.exists()) {
                                    targetDocSnapshot = fallbackSnap
                                }
                                isLoadingUser = false
                            }
                    }
                }

            val reelCollections = listOf("pivo_reels", "reels", "pivo_posts", "posts")
            val ownerFields = listOf("userId", "authorUid")
            for (col in reelCollections) {
                for (field in ownerFields) {
                    regs += firestore.collection(col)
                        .whereEqualTo(field, targetUserId)
                        .limit(40)
                        .addSnapshotListener { snap, _ ->
                            val parsed = snap?.documents?.mapNotNull { doc -> parseReelFromDoc(doc) }.orEmpty()
                            collected.removeAll { existing ->
                                parsed.any { p -> p.id == existing.id && p.videoUrl == existing.videoUrl }
                            }
                            collected.addAll(parsed)
                            syncReels()
                        }
                }
            }

            regs += firestore.collection("pivo_posts")
                .whereArrayContains("likedBy", targetUserId)
                .limit(40)
                .addSnapshotListener { snap, _ ->
                    likedReels = snap?.documents
                        ?.mapNotNull { doc -> parseReelFromDoc(doc) }
                        ?.sortedByDescending { it.createdAt }
                        .orEmpty()
                }

            for (storyCol in listOf("pivo_stories", "stories")) {
                regs += firestore.collection(storyCol)
                    .whereEqualTo("userId", targetUserId)
                    .limit(20)
                    .addSnapshotListener { snap, _ ->
                        val nowMs = System.currentTimeMillis()
                        storiesByCol[storyCol] = snap?.documents
                            ?.mapNotNull { doc -> parseStoryFromDoc(doc, nowMs) }
                            .orEmpty()
                        syncStories()
                    }
            }
        } else {
            isLoadingUser = false
        }

        onDispose {
            regs.forEach { it.remove() }
        }
    }

    val username = remember(targetDocSnapshot, fallbackUser) {
        (targetDocSnapshot?.getString("username")
            ?: fallbackUser?.username
            ?: "pivo_user").trim().removePrefix("@").ifBlank { "pivo_user" }
    }

    val fullName = remember(targetDocSnapshot, fallbackUser) {
        (targetDocSnapshot?.getString("fullName")
            ?: targetDocSnapshot?.getString("name")
            ?: fallbackUser?.fullName
            ?: username).trim()
    }

    val bio = remember(targetDocSnapshot, fallbackUser) {
        (targetDocSnapshot?.getString("bio")
            ?: fallbackUser?.bio
            ?: "").trim()
    }

    val location = remember(targetDocSnapshot) {
        (targetDocSnapshot?.getString("location")
            ?: targetDocSnapshot?.getString("city")
            ?: "").trim()
    }

    val isVerified = remember(targetDocSnapshot, fallbackUser) {
        targetDocSnapshot?.getBoolean("isVerified")
            ?: fallbackUser?.isVerified
            ?: false
    }

    val fallbackReelThumb = remember(userReels, likedReels) {
        userReels.firstOrNull()?.thumbnailUrl?.takeIf { isProfileMediaSupported(it) }
            ?: likedReels.firstOrNull()?.thumbnailUrl?.takeIf { isProfileMediaSupported(it) }
            ?: ""
    }

    val avatarUrl = remember(targetDocSnapshot, fallbackUser, fallbackReelThumb) {
        extractBestAvatar(targetDocSnapshot, fallbackUser, fallbackReelThumb)
    }

    val followersList = remember(targetDocSnapshot, fallbackUser) {
        (targetDocSnapshot?.get("followersList") as? List<*>)?.mapNotNull { it?.toString() }
            ?: fallbackUser?.followersList.orEmpty()
    }

    val followingList = remember(targetDocSnapshot, fallbackUser) {
        (targetDocSnapshot?.get("followingList") as? List<*>)?.mapNotNull { it?.toString() }
            ?: fallbackUser?.followingList.orEmpty()
    }

    val myFollowingSet = remember(currentUser) {
        currentUser?.followingList?.toSet() ?: emptySet()
    }

    val isFollowing = currentUid.isNotBlank() && myFollowingSet.contains(targetUserId)
    val followsMe = currentUid.isNotBlank() &&
        (followersList.contains(currentUid) || followingList.contains(currentUid))
    val isSelf = currentUid.isNotBlank() && currentUid == targetUserId
    val hasActiveStory = activeStories.isNotEmpty()
    val hasAvatarPhoto = isProfileMediaSupported(avatarUrl)

    val followButtonText = when {
        isFollowing -> "Following"
        followsMe -> "Follow Back"
        else -> "Follow"
    }

    val bgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E0B3A),
                Color(0xFF0E0719),
                VoidBlack
            )
        )
    }

    val stars = remember {
        val rng = Random(77)
        List(46) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 1.8f + 0.6f) }
    }

    val shownReels = if (selectedTab == 0) userReels else likedReels
    val rows = remember(shownReels) { shownReels.chunked(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8B3DFF).copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.18f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.15f, size.height * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFC13CF0).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.55f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.95f, size.height * 0.55f)
            )
            stars.forEach { (nx, ny, r) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = r,
                    center = Offset(size.width * nx, size.height * ny * 0.6f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_top_bar") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "@$username",
                            color = TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified",
                                tint = ProfileLilac,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = TextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = Color(0xFF1A1328)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open in Reels Feed", color = TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenReels(userReels.firstOrNull()?.id)
                                }
                            )
                            if (hasActiveStory) {
                                DropdownMenuItem(
                                    text = { Text("View Story", color = ProfileLilac) },
                                    onClick = {
                                        menuExpanded = false
                                        activeStoryIndex = 0
                                    }
                                )
                            }
                            if (hasAvatarPhoto) {
                                DropdownMenuItem(
                                    text = { Text("View Profile Photo", color = TextPrimary) },
                                    onClick = {
                                        menuExpanded = false
                                        showFullScreenDp = true
                                    }
                                )
                            }
                            if (!isSelf && targetUserId.isNotBlank()) {
                                DropdownMenuItem(
                                    text = { Text("Report Account", color = Color(0xFFF87171)) },
                                    onClick = {
                                        menuExpanded = false
                                        firestore.collection("pivo_reports").add(
                                            hashMapOf(
                                                "reportedUserId" to targetUserId,
                                                "reportedBy" to currentUid,
                                                "createdAt" to System.currentTimeMillis()
                                            )
                                        )
                                        Toast.makeText(context, "Report submitted", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "profile_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(112.dp)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0xFF8B3DFF).copy(alpha = 0.45f), Color.Transparent)
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(98.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (hasActiveStory) 3.5.dp else 3.dp,
                                            brush = if (hasActiveStory) {
                                                ProfileStoryRingBrush
                                            } else {
                                                Brush.linearGradient(
                                                    colors = listOf(Color(0xFFB57BFF), Color(0xFF7B2FF7))
                                                )
                                            },
                                            shape = CircleShape
                                        )
                                        .padding(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF281F3D))
                                        .clickable {
                                            if (hasActiveStory) {
                                                activeStoryIndex = 0
                                            } else if (hasAvatarPhoto) {
                                                showFullScreenDp = true
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    ProfileAvatarView(
                                        avatarUrl = avatarUrl,
                                        username = username
                                    )
                                }
                            }

                            if (hasActiveStory) {
                                Text(
                                    text = "Story",
                                    color = Color(0xFFE879F9),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { activeStoryIndex = 0 }
                                        .padding(top = 2.dp)
                                )
                            } else if (hasAvatarPhoto) {
                                Text(
                                    text = "Tap DP",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .clickable { showFullScreenDp = true }
                                        .padding(top = 2.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatItem(count = formatProfileCount(userReels.size), label = "Reels")
                            ProfileStatItem(count = formatProfileCount(followersList.size), label = "Followers")
                            ProfileStatItem(count = formatProfileCount(followingList.size), label = "Following")
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = fullName,
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isVerified) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified",
                                tint = ProfileLilac,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (bio.isNotBlank()) {
                        Text(
                            text = styledProfileText(bio),
                            color = Color(0xFFD9D4E6),
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp
                        )
                    }

                    if (location.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = location, color = TextSecondary, fontSize = 13.sp)
                        }
                    }

                    if (isLoadingUser && targetDocSnapshot == null && fallbackUser == null) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PivoViolet,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }

            if (!isSelf && targetUserId.isNotBlank()) {
                item(key = "profile_action_buttons") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .then(
                                    if (isFollowing) {
                                        Modifier
                                            .background(Color.White.copy(alpha = 0.07f))
                                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(15.dp))
                                    } else {
                                        Modifier.background(ProfileFollowGradient)
                                    }
                                )
                                .clickable {
                                    if (currentUid.isBlank()) return@clickable
                                    if (isFollowing) {
                                        firestore.collection("pivo_users").document(currentUid)
                                            .update("followingList", FieldValue.arrayRemove(targetUserId))
                                        firestore.collection("pivo_users").document(targetUserId)
                                            .update("followersList", FieldValue.arrayRemove(currentUid))
                                        Toast.makeText(context, "Unfollowed @$username", Toast.LENGTH_SHORT).show()
                                    } else {
                                        firestore.collection("pivo_users").document(currentUid)
                                            .update("followingList", FieldValue.arrayUnion(targetUserId))
                                        firestore.collection("pivo_users").document(targetUserId)
                                            .update("followersList", FieldValue.arrayUnion(currentUid))
                                        Toast.makeText(context, "Following @$username", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = followButtonText,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color.White.copy(alpha = 0.07f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(15.dp))
                                .clickable { onOpenChatWithUser(targetUserId) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Chat,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Message",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.07f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .clickable {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Follow @$username on PIVO!")
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Profile"))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            item(key = "profile_tabs") {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Reels", "Liked").forEachIndexed { index, label ->
                        val active = selectedTab == index
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = index },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                color = if (active) TextPrimary else TextSecondary,
                                fontSize = 18.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(Color(0xFF8B3DFF), Color(0xFFB57BFF)))
                                        else Brush.horizontalGradient(
                                            listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.10f))
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            if (shownReels.isEmpty()) {
                item(key = "profile_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (selectedTab == 0) "No reels uploaded yet." else "No liked videos yet.",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        rowItems.forEach { reel ->
                            ProfileReelGridTile(
                                reel = reel,
                                onClick = { onOpenReels(reel.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (showFullScreenDp && hasAvatarPhoto) {
            FullScreenAvatarDialog(
                avatarUrl = avatarUrl,
                username = username,
                fullName = fullName,
                onDismiss = { showFullScreenDp = false }
            )
        }

        val currentStoryIdx: Int? = activeStoryIndex
        if (currentStoryIdx != null && activeStories.isNotEmpty()) {
            val safeIdx: Int = currentStoryIdx.coerceIn(0, activeStories.size - 1)
            val story = activeStories[safeIdx]
            FullScreenStoryDialog(
                story = story,
                username = username,
                avatarUrl = avatarUrl,
                storyIndex = safeIdx,
                totalStories = activeStories.size,
                onNext = {
                    if (safeIdx + 1 < activeStories.size) {
                        activeStoryIndex = safeIdx + 1
                    } else {
                        activeStoryIndex = null
                    }
                },
                onPrev = {
                    if (safeIdx - 1 >= 0) {
                        activeStoryIndex = safeIdx - 1
                    }
                },
                onDismiss = { activeStoryIndex = null }
            )
        }
    }
}

@Composable
private fun FullScreenAvatarDialog(
    avatarUrl: String,
    username: String,
    fullName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cleanUrl = remember(avatarUrl) { cleanImageSource(avatarUrl) }
    val decodedBmp = remember(cleanUrl) { decodeProfileBase64Safe(cleanUrl) }
    val modelData: Any = remember(cleanUrl, decodedBmp) {
        when {
            decodedBmp != null -> decodedBmp
            cleanUrl.startsWith("data:image", ignoreCase = true) && cleanUrl.contains("base64,") -> {
                val b64 = cleanUrl.substringAfter("base64,").replace("\\s+".toRegex(), "")
                try {
                    Base64.decode(b64, Base64.DEFAULT)
                } catch (_: Exception) {
                    cleanUrl
                }
            }
            else -> cleanUrl
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .clickable(onClick = onDismiss)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = fullName,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@$username",
                        color = ProfileLilac,
                        fontSize = 13.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close DP",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp)
                    .clip(CircleShape)
                    .border(2.dp, ProfileLilac.copy(alpha = 0.6f), CircleShape)
                    .background(Color(0xFF1A1328))
                    .clickable(enabled = false, onClick = {}),
                contentAlignment = Alignment.Center
            ) {
                if (decodedBmp != null) {
                    Image(
                        bitmap = decodedBmp.asImageBitmap(),
                        contentDescription = "$username full profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(modelData)
                            .crossfade(true)
                            .build(),
                        contentDescription = "$username full profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenStoryDialog(
    story: UserStoryEntry,
    username: String,
    avatarUrl: String,
    storyIndex: Int,
    totalStories: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val storyBmp = remember(story.mediaUrl) { decodeProfileBase64Safe(story.mediaUrl) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (story.isVideo) {
                ReelVideoPreviewPlayer(
                    videoUrl = story.mediaUrl,
                    playWhenReady = true,
                    muted = false,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (storyBmp != null) {
                Image(
                    bitmap = storyBmp.asImageBitmap(),
                    contentDescription = story.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(story.mediaUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = story.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxSize()
                        .clickable(onClick = onPrev)
                )
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxSize()
                        .clickable(onClick = onNext)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(totalStories) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= storyIndex) Color.White else Color.White.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF281F3D)),
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileAvatarView(avatarUrl = avatarUrl, username = username)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "@$username",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close story",
                            tint = Color.White
                        )
                    }
                }
            }

            if (story.caption.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = story.caption,
                        color = Color.White,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    count: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ProfileAvatarView(
    avatarUrl: String,
    username: String
) {
    val context = LocalContext.current
    val initial = username.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
    val cleanUrl = remember(avatarUrl) { cleanImageSource(avatarUrl) }
    val decodedBmp = remember(cleanUrl) { decodeProfileBase64Safe(cleanUrl) }
    val modelData: Any = remember(cleanUrl, decodedBmp) {
        when {
            decodedBmp != null -> decodedBmp
            cleanUrl.startsWith("data:image", ignoreCase = true) && cleanUrl.contains("base64,") -> {
                val b64 = cleanUrl.substringAfter("base64,").replace("\\s+".toRegex(), "")
                try {
                    Base64.decode(b64, Base64.DEFAULT)
                } catch (_: Exception) {
                    cleanUrl
                }
            }
            else -> cleanUrl
        }
    }

    if (decodedBmp != null) {
        Image(
            bitmap = decodedBmp.asImageBitmap(),
            contentDescription = "$username avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else if (cleanUrl.isNotBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(modelData)
                .crossfade(true)
                .build(),
            contentDescription = "$username avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            success = {
                SubcomposeAsyncImageContent(
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        color = TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    } else {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initial,
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.size(52.dp)
            )
        }
    }
}

@Composable
private fun ProfileReelGridTile(
    reel: ProfileReelItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val thumbBmp = remember(reel.thumbnailUrl) { decodeProfileBase64Safe(reel.thumbnailUrl) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Color(0xFF1A1429))
            .clickable(onClick = onClick)
    ) {
        if (thumbBmp != null) {
            Image(
                bitmap = thumbBmp.asImageBitmap(),
                contentDescription = reel.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (reel.thumbnailUrl.startsWith("http", ignoreCase = true)) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(reel.thumbnailUrl)
                    .crossfade(false)
                    .build(),
                contentDescription = reel.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                    )
                )
        )

        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Play Reel",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(26.dp)
        )

        if (reel.viewsCount > 0 || reel.likesCount > 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (reel.viewsCount > 0) Icons.Default.PlayArrow else Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = formatProfileCount(if (reel.viewsCount > 0) reel.viewsCount else reel.likesCount),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ReelVideoPreviewPlayer(
    videoUrl: String,
    playWhenReady: Boolean = true,
    muted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(playWhenReady, muted) {
        exoPlayer.volume = if (muted) 0f else 1f
        exoPlayer.playWhenReady = playWhenReady
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = modifier
    )
}
