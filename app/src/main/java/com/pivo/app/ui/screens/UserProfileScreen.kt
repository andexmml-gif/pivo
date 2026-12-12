package com.pivo.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.ViewGroup
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.flow.catch

@Immutable
data class ProfileReelItem(
    val id: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val caption: String,
    val createdAt: Long
)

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

private fun extractBestAvatar(doc: DocumentSnapshot?, fallbackUser: PivoUser?): String {
    val fromDoc = (doc?.get("avatarUrl")?.toString()
        ?: doc?.get("photoUrl")?.toString()
        ?: doc?.get("avatar")?.toString()
        ?: doc?.get("profilePic")?.toString()
        .orEmpty()).trim()
    return if (fromDoc.isNotBlank() && !fromDoc.equals("null", ignoreCase = true)) {
        fromDoc
    } else {
        fallbackUser?.avatarUrl.orEmpty().trim()
    }
}

private fun parseReelFromDoc(doc: DocumentSnapshot): ProfileReelItem? {
    val data = doc.data ?: return null
    val videoUrl = (data["videoUrl"]?.toString()
        ?: data["mediaUrl"]?.toString()
        ?: data["url"]?.toString()
        .orEmpty()).trim()
    val thumbUrl = (data["thumbnailUrl"]?.toString()
        ?: data["thumbUrl"]?.toString()
        ?: data["imageUrl"]?.toString()
        .orEmpty()).trim().ifBlank { videoUrl }

    val isVideo = (data["isReelVideo"] as? Boolean)
        ?: (data["mediaType"]?.toString()?.equals("video", ignoreCase = true) == true)
        ?: isProfileVideoUrl(videoUrl)

    if (!isVideo && !isProfileVideoUrl(thumbUrl)) return null
    if (!isProfileMediaSupported(videoUrl) && !isProfileMediaSupported(thumbUrl)) return null

    val createdAt = (data["createdAt"] as? Number)?.toLong()
        ?: (data["timestamp"] as? Number)?.toLong()
        ?: 0L

    return ProfileReelItem(
        id = (data["reelId"]?.toString() ?: data["postId"]?.toString() ?: doc.id).ifBlank { doc.id },
        videoUrl = videoUrl.ifBlank { thumbUrl },
        thumbnailUrl = thumbUrl,
        caption = (data["caption"]?.toString() ?: data["description"]?.toString().orEmpty()).trim(),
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
    var menuExpanded by remember { mutableStateOf(false) }

    val fallbackUser = remember(allUsers, targetUserId, initialUser) {
        allUsers.find { it.uid == targetUserId } ?: initialUser
    }

    DisposableEffect(targetUserId) {
        val regs = mutableListOf<ListenerRegistration>()
        val collected = mutableListOf<ProfileReelItem>()
        collected.addAll(preloadedReels)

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
            for (col in reelCollections) {
                regs += firestore.collection(col)
                    .whereEqualTo("userId", targetUserId)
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

    val isVerified = remember(targetDocSnapshot, fallbackUser) {
        targetDocSnapshot?.getBoolean("isVerified")
            ?: fallbackUser?.isVerified
            ?: false
    }

    val avatarUrl = remember(targetDocSnapshot, fallbackUser) {
        extractBestAvatar(targetDocSnapshot, fallbackUser)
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
    val isSelf = currentUid.isNotBlank() && currentUid == targetUserId

    val bgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF23103A),
                Color(0xFF0E0916),
                VoidBlack
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "profile_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = "@$username",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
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

        item(key = "profile_header_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF171126).copy(alpha = 0.92f))
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFA855F7), Color(0xFFEC4899).copy(alpha = 0.55f))
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFF472B6), Color(0xFF9333EA))
                                ),
                                shape = CircleShape
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF281F3D)),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfileAvatarView(
                            avatarUrl = avatarUrl,
                            username = username
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = fullName,
                                color = TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = Color(0xFFA855F7),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileStatItem(count = userReels.size, label = "Reels")
                            ProfileStatItem(count = followersList.size, label = "Followers")
                            ProfileStatItem(count = followingList.size, label = "Following")
                        }
                    }
                }

                if (bio.isNotBlank()) {
                    Text(
                        text = bio,
                        color = Color(0xFFE5E7EB),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    )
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
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isFollowing) {
                        OutlinedButton(
                            onClick = {
                                if (currentUid.isBlank()) return@OutlinedButton
                                firestore.collection("pivo_users").document(currentUid)
                                    .update("followingList", FieldValue.arrayRemove(targetUserId))
                                firestore.collection("pivo_users").document(targetUserId)
                                    .update("followersList", FieldValue.arrayRemove(currentUid))
                                Toast.makeText(context, "Unfollowed @$username", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Following",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (currentUid.isBlank()) return@Button
                                firestore.collection("pivo_users").document(currentUid)
                                    .update("followingList", FieldValue.arrayUnion(targetUserId))
                                firestore.collection("pivo_users").document(targetUserId)
                                    .update("followersList", FieldValue.arrayUnion(currentUid))
                                Toast.makeText(context, "Following @$username", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                        ) {
                            Text(
                                text = "Follow",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenChatWithUser(targetUserId) },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Chat,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Message",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        item(key = "uploaded_videos_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Uploaded Videos (${userReels.size})",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (userReels.isNotEmpty()) {
                        Text(
                            text = "Watch Reels",
                            color = Color(0xFFD8B4FE),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onOpenReels(userReels.first().id) }
                        )
                    }
                }

                if (userReels.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF151022))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 20.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No videos uploaded yet.",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val rows = userReels.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    count: Int,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp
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
                        fontSize = 26.sp,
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
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.size(44.dp)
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
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1429))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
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
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play Reel",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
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
