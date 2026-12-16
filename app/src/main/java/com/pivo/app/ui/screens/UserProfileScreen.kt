package com.pivo.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val ProfileLilac = Color(0xFFB57BFF)
private val ProfileHashtag = Color(0xFFA66BFF)
private val ProfileFollowGradient = Brush.horizontalGradient(listOf(Color(0xFF9B4DFF), Color(0xFFC13CF0)))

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
data class ProfileStoryItem(
    val id: String,
    val mediaUrl: String,
    val isVideo: Boolean,
    val caption: String,
    val createdAt: Long
)

private fun anyToMillis(v: Any?): Long = when (v) {
    is Number -> v.toLong()
    is Timestamp -> v.toDate().time
    else -> 0L
}

private fun formatStoryAge(ts: Long): String {
    if (ts <= 0L) return ""
    val mins = (System.currentTimeMillis() - ts) / 60000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        else -> "${mins / 60}h ago"
    }
}

private fun decodeProfileBase64Safe(raw: String): Bitmap? {
    val clean = raw.trim()
    if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
    return try {
        val pureBase64 = if (clean.contains("base64,")) {
            clean.substringAfter("base64,")
        } else {
            clean
        }
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun isProfileMediaSupported(url: String): Boolean {
    val clean = url.trim()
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
    val clean = videoUrl.trim()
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

private val ProfileAvatarExactKeys = listOf(
    "avatarUrl", "photoUrl", "photoURL", "profileUrl", "profileImage", "profileImageUrl",
    "profilePic", "profilePicture", "profilePhoto", "profile_pic", "profile_image",
    "avatar_url", "photo_url", "dpUrl", "dp", "pfp", "photo", "pic", "picture",
    "userImage", "userAvatar", "userPhoto", "displayPhoto", "imageUrl", "image", "avatar",
    "avatarBase64", "profileBase64"
)

private val ProfileAvatarStrictKeys = listOf(
    "authorAvatar", "userAvatar", "ownerAvatar", "creatorAvatar", "avatarUrl", "avatar", "profilePic"
)

private val ProfileAvatarSkipWords = listOf("cover", "banner", "thumb", "video", "follow", "caption", "reel", "post", "story")

private fun looksLikeImageValue(v: String): Boolean =
    v.startsWith("http", ignoreCase = true) ||
        v.startsWith("data:image", ignoreCase = true) ||
        (v.length > 200 && !v.contains(" "))

private fun cleanAvatarValue(raw: Any?): String {
    val v = raw?.toString()?.trim().orEmpty()
    if (v.isBlank() || v.equals("null", ignoreCase = true) || v.equals("none", ignoreCase = true)) return ""
    return if (looksLikeImageValue(v)) v else ""
}

private fun scanAvatar(map: Map<*, *>?, strict: Boolean, depth: Int = 0): String {
    if (map == null || depth > 2) return ""
    val exact = if (strict) ProfileAvatarStrictKeys else ProfileAvatarExactKeys
    for (k in exact) {
        val v = cleanAvatarValue(map[k])
        if (v.isNotBlank()) return v
    }
    for ((key, value) in map) {
        val name = key?.toString()?.lowercase(Locale.ROOT).orEmpty()
        val hit = if (strict) {
            name.contains("avatar") || name.contains("pfp") || name.contains("profilepic") ||
                name.contains("profilephoto") || name.contains("profileimage")
        } else {
            name.contains("avatar") || name.contains("photo") || name.contains("pic") ||
                name.contains("image") || name.contains("img") || name == "dp" ||
                name.contains("dpurl") || name.contains("pfp") || name.contains("profile")
        }
        val skip = ProfileAvatarSkipWords.any { name.contains(it) }
        if (hit && !skip) {
            val v = cleanAvatarValue(value)
            if (v.isNotBlank()) return v
        }
        if (value is Map<*, *>) {
            val nested = scanAvatar(value, strict, depth + 1)
            if (nested.isNotBlank()) return nested
        }
    }
    return ""
}

private fun resolveAvatar(
    docs: List<DocumentSnapshot?>,
    fallbackUser: PivoUser?,
    postAvatar: String
): String {
    for (d in docs) {
        val v = scanAvatar(d?.data, strict = false)
        if (v.isNotBlank()) return v
    }
    val fb = cleanAvatarValue(fallbackUser?.avatarUrl)
    if (fb.isNotBlank()) return fb
    return cleanAvatarValue(postAvatar)
}

private suspend fun resolveDirectChatId(
    firestore: FirebaseFirestore,
    myUid: String,
    peerUid: String
): String {
    val cleanMy = myUid.trim()
    val cleanPeer = peerUid.trim()
    val sorted = listOf(cleanMy, cleanPeer).sorted().joinToString("_")
    val candidates = listOf(sorted, "${cleanMy}_$cleanPeer", "${cleanPeer}_$cleanMy").distinct()

    for (id in candidates) {
        if (id.isBlank()) continue
        val snap = runCatching {
            firestore.collection("pivo_chats").document(id).get().await()
        }.getOrNull()
        if (snap != null && snap.exists()) return id
    }

    val byParticipants = runCatching {
        firestore.collection("pivo_chats")
            .whereArrayContains("participants", cleanMy)
            .get()
            .await()
    }.getOrNull()

    val match = byParticipants?.documents?.firstOrNull { doc ->
        val participants = doc.get("participants") as? List<*>
        participants?.any { it?.toString()?.trim() == cleanPeer } == true
    }
    if (match != null) return match.id

    // Agar chat document abhi exist nahi karta, toh deterministic ID par create/merge karke return karo
    runCatching {
        firestore.collection("pivo_chats").document(sorted).set(
            mapOf(
                "participants" to listOf(cleanMy, cleanPeer),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
    }

    return sorted
}

private fun parseStoryFromDoc(doc: DocumentSnapshot, now: Long): ProfileStoryItem? {
    val data = doc.data ?: return null
    val media = (data["mediaUrl"]?.toString()
        ?: data["imageUrl"]?.toString()
        ?: data["videoUrl"]?.toString()
        ?: data["url"]?.toString()
        .orEmpty()).trim()
    if (media.isBlank() || media.equals("null", ignoreCase = true)) return null

    val created = anyToMillis(data["createdAt"]).takeIf { it > 0L } ?: anyToMillis(data["timestamp"])
    val explicitExpiry = anyToMillis(data["expiresAt"])
    val expires = if (explicitExpiry > 0L) explicitExpiry else if (created > 0L) created + 24L * 3600L * 1000L else 0L
    if (expires > 0L && expires <= now) return null

    val isVideo = (data["isVideo"] as? Boolean == true) ||
        (data["mediaType"]?.toString()?.equals("video", ignoreCase = true) == true) ||
        isProfileVideoUrl(media)

    return ProfileStoryItem(
        id = doc.id,
        mediaUrl = media,
        isVideo = isVideo,
        caption = (data["caption"]?.toString().orEmpty()).trim(),
        createdAt = created
    )
}

private fun parseReelFromDoc(doc: DocumentSnapshot): ProfileReelItem? {
    val data = doc.data ?: return null
    val videoUrl = (data["videoUrl"]?.toString()
        ?: data["mediaUrl"]?.toString()
        ?: data["url"]?.toString()
        .orEmpty()).trim()
    val explicitThumb = (data["thumbnailUrl"]?.toString()
        ?: data["thumbUrl"]?.toString()
        ?: data["imageUrl"]?.toString()
        .orEmpty()).trim()

    val isVideo = (data["isReelVideo"] as? Boolean == true) ||
        (data["isReel"] as? Boolean == true) ||
        (data["isVideo"] as? Boolean == true) ||
        (data["mediaType"]?.toString()?.equals("video", ignoreCase = true) == true) ||
        isProfileVideoUrl(videoUrl)

    if (!isVideo) return null

    val thumbUrl = explicitThumb.ifBlank { profileThumbFromVideo(videoUrl) }
    if (!isProfileMediaSupported(videoUrl) && !isProfileMediaSupported(thumbUrl)) return null

    val createdAt = anyToMillis(data["createdAt"]).takeIf { it > 0L } ?: anyToMillis(data["timestamp"])

    val views = ((data["views"] as? Number)
        ?: (data["viewCount"] as? Number)
        ?: (data["viewsCount"] as? Number)
        ?: (data["playCount"] as? Number))?.toInt() ?: 0
    val likes = (data["likesCount"] as? Number)?.toInt()
        ?: (data["likedBy"] as? List<*>)?.size
        ?: (data["likes"] as? List<*>)?.size
        ?: 0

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
    val cleanTargetUserId = remember(targetUserId) { targetUserId.trim() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid?.trim().orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var pivoDocSnap by remember(cleanTargetUserId) { mutableStateOf<DocumentSnapshot?>(null) }
    var usersDocSnap by remember(cleanTargetUserId) { mutableStateOf<DocumentSnapshot?>(null) }
    var postAvatar by remember(cleanTargetUserId) { mutableStateOf("") }
    val targetDocSnapshot: DocumentSnapshot? = pivoDocSnap ?: usersDocSnap
    var isLoadingUser by remember(cleanTargetUserId) { mutableStateOf(initialUser == null && cleanTargetUserId.isNotBlank()) }
    var userReels by remember(cleanTargetUserId, preloadedReels) {
        mutableStateOf<List<ProfileReelItem>>(preloadedReels)
    }
    var likedReels by remember(cleanTargetUserId) { mutableStateOf<List<ProfileReelItem>>(emptyList()) }
    var selectedTab by remember(cleanTargetUserId) { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var userStories by remember(cleanTargetUserId) { mutableStateOf<List<ProfileStoryItem>>(emptyList()) }
    var showStory by remember(cleanTargetUserId) { mutableStateOf(false) }
    var showDp by remember(cleanTargetUserId) { mutableStateOf(false) }
    var openChatId by remember(cleanTargetUserId) { mutableStateOf<String?>(null) }
    var resolvingChat by remember(cleanTargetUserId) { mutableStateOf(false) }

    val fallbackUser = remember(allUsers, cleanTargetUserId, initialUser) {
        allUsers.find { it.uid.trim() == cleanTargetUserId } ?: initialUser
    }

    DisposableEffect(cleanTargetUserId) {
        val regs = mutableListOf<ListenerRegistration>()
        val reelBuckets = HashMap<String, List<ProfileReelItem>>()
        reelBuckets["preloaded"] = preloadedReels

        fun syncReels() {
            val unique = LinkedHashMap<String, ProfileReelItem>()
            reelBuckets.values.flatten()
                .sortedByDescending { item -> item.createdAt }
                .forEach { item ->
                    val key = if (item.videoUrl.isNotBlank()) {
                        "${item.id}_${item.videoUrl}"
                    } else {
                        item.id
                    }
                    if (!unique.containsKey(key)) {
                        unique[key] = item
                    }
                }
            userReels = unique.values.toList()
        }

        if (cleanTargetUserId.isNotBlank()) {
            regs += firestore.collection("pivo_users").document(cleanTargetUserId)
                .addSnapshotListener { snap, _ ->
                    pivoDocSnap = if (snap != null && snap.exists()) snap else null
                    isLoadingUser = false
                }
            regs += firestore.collection("users").document(cleanTargetUserId)
                .addSnapshotListener { snap, _ ->
                    usersDocSnap = if (snap != null && snap.exists()) snap else null
                    isLoadingUser = false
                }

            val reelCollections = listOf("pivo_reels", "reels", "pivo_posts", "posts")
            val ownerFields = listOf("userId", "authorUid", "uid", "ownerId", "authorId", "creatorId")
            for (col in reelCollections) {
                for (field in ownerFields) {
                    val bucketKey = "${col}_$field"
                    regs += firestore.collection(col)
                        .whereEqualTo(field, cleanTargetUserId)
                        .limit(40)
                        .addSnapshotListener { snap, _ ->
                            val foundAvatar = snap?.documents
                                ?.firstNotNullOfOrNull { d -> scanAvatar(d.data, strict = true).ifBlank { null } }
                            if (!foundAvatar.isNullOrBlank() && postAvatar.isBlank()) postAvatar = foundAvatar
                            val parsed = snap?.documents?.mapNotNull { doc -> parseReelFromDoc(doc) }.orEmpty()
                            reelBuckets[bucketKey] = parsed
                            syncReels()
                        }
                }
            }

            regs += firestore.collection("pivo_posts")
                .whereArrayContains("likedBy", cleanTargetUserId)
                .limit(40)
                .addSnapshotListener { snap, _ ->
                    likedReels = snap?.documents
                        ?.mapNotNull { doc -> parseReelFromDoc(doc) }
                        ?.sortedByDescending { it.createdAt }
                        .orEmpty()
                }

            val storyBuckets = HashMap<String, List<ProfileStoryItem>>()
            val storyCollections = listOf("pivo_stories", "stories")
            val storyOwnerFields = listOf("authorUid", "userId", "uid", "ownerId")
            for (col in storyCollections) {
                for (field in storyOwnerFields) {
                    regs += firestore.collection(col)
                        .whereEqualTo(field, cleanTargetUserId)
                        .limit(30)
                        .addSnapshotListener { snap, _ ->
                            val storyAvatar = snap?.documents
                                ?.firstNotNullOfOrNull { d -> scanAvatar(d.data, strict = true).ifBlank { null } }
                            if (!storyAvatar.isNullOrBlank() && postAvatar.isBlank()) postAvatar = storyAvatar
                            val now = System.currentTimeMillis()
                            storyBuckets["${col}_$field"] =
                                snap?.documents?.mapNotNull { doc -> parseStoryFromDoc(doc, now) }.orEmpty()
                            userStories = storyBuckets.values.flatten()
                                .distinctBy { it.mediaUrl }
                                .sortedBy { it.createdAt }
                        }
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

    val avatarUrl = remember(pivoDocSnap, usersDocSnap, fallbackUser, postAvatar) {
        resolveAvatar(listOf(pivoDocSnap, usersDocSnap), fallbackUser, postAvatar)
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
        currentUser?.followingList?.map { it.trim() }?.toSet() ?: emptySet()
    }

    val isFollowing = currentUid.isNotBlank() && myFollowingSet.contains(cleanTargetUserId)
    val isSelf = currentUid.isNotBlank() && currentUid == cleanTargetUserId
    val targetFollowsMe = currentUid.isNotBlank() && followingList.any { it.trim() == currentUid }
    val hasStory = userStories.isNotEmpty()
    val hasAvatar = avatarUrl.isNotBlank()

    BackHandler {
        when {
            openChatId != null -> openChatId = null
            showStory -> showStory = false
            showDp -> showDp = false
            else -> onBack()
        }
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
                            if (!isSelf && cleanTargetUserId.isNotBlank()) {
                                DropdownMenuItem(
                                    text = { Text("Report Account", color = Color(0xFFF87171)) },
                                    onClick = {
                                        menuExpanded = false
                                        firestore.collection("pivo_reports").add(
                                            hashMapOf(
                                                "reportedUserId" to cleanTargetUserId,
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
                                        width = if (hasStory) 4.dp else 3.dp,
                                        brush = if (hasStory) {
                                            Brush.sweepGradient(
                                                listOf(
                                                    Color(0xFF29D3FF), Color(0xFF8B3DFF), Color(0xFFE02478),
                                                    Color(0xFFFFD166), Color(0xFF29D3FF)
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(colors = listOf(Color(0xFFB57BFF), Color(0xFF7B2FF7)))
                                        },
                                        shape = CircleShape
                                    )
                                    .padding(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF281F3D))
                                    .pointerInput(hasStory, hasAvatar) {
                                        detectTapGestures(
                                            onTap = {
                                                if (hasStory) {
                                                    showStory = true
                                                } else if (hasAvatar) {
                                                    showDp = true
                                                } else {
                                                    Toast.makeText(context, "No profile photo", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onLongPress = {
                                                if (hasAvatar) showDp = true
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                ProfileAvatarView(
                                    avatarUrl = avatarUrl,
                                    username = username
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

            if (!isSelf && cleanTargetUserId.isNotBlank()) {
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
                                    for (colName in listOf("pivo_users", "users")) {
                                        val myRef = firestore.collection(colName).document(currentUid)
                                        val theirRef = firestore.collection(colName).document(cleanTargetUserId)
                                        if (isFollowing) {
                                            myRef.set(mapOf("followingList" to FieldValue.arrayRemove(cleanTargetUserId)), SetOptions.merge())
                                            theirRef.set(mapOf("followersList" to FieldValue.arrayRemove(currentUid)), SetOptions.merge())
                                        } else {
                                            myRef.set(mapOf("followingList" to FieldValue.arrayUnion(cleanTargetUserId)), SetOptions.merge())
                                            theirRef.set(mapOf("followersList" to FieldValue.arrayUnion(currentUid)), SetOptions.merge())
                                        }
                                    }
                                    Toast.makeText(
                                        context,
                                        if (isFollowing) "Unfollowed @$username" else "Following @$username",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFollowing) "Following" else if (targetFollowsMe) "Follow Back" else "Follow",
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
                                .clickable {
                                    if (currentUid.isBlank() || cleanTargetUserId.isBlank()) {
                                        Toast.makeText(context, "Chat unavailable", Toast.LENGTH_SHORT).show()
                                        return@clickable
                                    }
                                    if (currentUid == cleanTargetUserId) {
                                        Toast.makeText(context, "Khud ko message nahi bhej sakte", Toast.LENGTH_SHORT).show()
                                        return@clickable
                                    }
                                    if (resolvingChat) return@clickable
                                    resolvingChat = true
                                    onOpenChatWithUser(cleanTargetUserId)
                                    scope.launch {
                                        val resolvedId = resolveDirectChatId(firestore, currentUid, cleanTargetUserId)
                                        resolvingChat = false
                                        openChatId = resolvedId
                                    }
                                },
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

        if (showStory && userStories.isNotEmpty()) {
            ProfileStoryViewer(
                stories = userStories,
                username = username,
                avatarUrl = avatarUrl,
                onClose = { showStory = false }
            )
        }

        if (showDp) {
            ProfileDpViewer(
                avatarUrl = avatarUrl,
                username = username,
                onClose = { showDp = false }
            )
        }

        val activeChatId = openChatId
        if (activeChatId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidBlack)
            ) {
                ChatScreen(
                    repository = repository,
                    chatId = activeChatId,
                    peerUsername = username,
                    onBackClick = { openChatId = null },
                    onOpenPeerProfile = { openChatId = null }
                )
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
    val decodedBmp = remember(avatarUrl) { decodeProfileBase64Safe(avatarUrl) }

    if (decodedBmp != null) {
        Image(
            bitmap = decodedBmp.asImageBitmap(),
            contentDescription = "$username avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else if (avatarUrl.startsWith("http", ignoreCase = true)) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(avatarUrl)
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
private fun ProfileStoryViewer(
    stories: List<ProfileStoryItem>,
    username: String,
    avatarUrl: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var index by remember(stories.size) { mutableIntStateOf(0) }
    val safeIndex = index.coerceIn(0, stories.lastIndex)
    val current = stories[safeIndex]
    val progress = remember(safeIndex) { Animatable(0f) }

    LaunchedEffect(safeIndex) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(if (current.isVideo) 12000 else 5000, easing = LinearEasing))
        if (safeIndex < stories.lastIndex) {
            index = safeIndex + 1
        } else {
            onClose()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (current.isVideo) {
            ReelVideoPreviewPlayer(
                videoUrl = current.mediaUrl,
                playWhenReady = true,
                muted = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context).data(current.mediaUrl).crossfade(true).build(),
                contentDescription = "Story",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(stories.size) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.33f) {
                            if (index > 0) index -= 1
                        } else {
                            if (index < stories.lastIndex) index += 1 else onClose()
                        }
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stories.forEachIndexed { i, _ ->
                    val frac = when {
                        i < safeIndex -> 1f
                        i == safeIndex -> progress.value
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(3.dp)
                                .background(Color.White)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "@$username",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    val age = formatStoryAge(current.createdAt)
                    if (age.isNotBlank()) {
                        Text(text = age, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        if (current.caption.isNotBlank()) {
            Text(
                text = current.caption,
                color = Color.White,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            )
        }
    }
}

@Composable
private fun ProfileDpViewer(
    avatarUrl: String,
    username: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val decodedBmp = remember(avatarUrl) { decodeProfileBase64Safe(avatarUrl) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { if (scale <= 1.05f) onClose() },
                    onDoubleTap = {
                        scale = if (scale > 1f) 1f else 2.5f
                        offset = Offset.Zero
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        offset = if (scale > 1f) offset + pan else Offset.Zero
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (decodedBmp != null) {
                Image(
                    bitmap = decodedBmp.asImageBitmap(),
                    contentDescription = "$username photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (avatarUrl.startsWith("http", ignoreCase = true)) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context).data(avatarUrl).crossfade(true).build(),
                    contentDescription = "$username photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Text(
                text = "@$username",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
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
