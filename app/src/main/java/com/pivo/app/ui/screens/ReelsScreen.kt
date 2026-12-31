package com.pivo.app.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.algorithm.ReelInteractionSignal
import com.pivo.app.data.algorithm.ReelsSeenStore
import com.pivo.app.data.algorithm.SmartReelItem
import com.pivo.app.data.algorithm.SmartReelsAlgorithm
import com.pivo.app.data.algorithm.UserTasteProfile
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.remote.PivoMediaEngine
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private data class ReelSharePayload(
    val reelId: String,
    val authorUsername: String,
    val caption: String,
    val videoUrl: String,
    val thumbnailUrl: String
)

private fun extractHashtagsFromMap(reelMap: HashMap<String, Any>, caption: String): List<String> {
    val fromList = (reelMap["hashtags"] as? List<*>)
        ?.mapNotNull { it?.toString()?.trim()?.lowercase(Locale.ROOT) }
        ?.map { if (it.startsWith("#")) it else "#$it" }
        .orEmpty()
    val fromCaption = Regex("#([A-Za-z0-9_]+)")
        .findAll(caption)
        .map { "#" + it.groupValues[1].lowercase(Locale.ROOT) }
        .toList()
    return (fromList + fromCaption).distinct()
}

private fun buildDirectChatId(uidA: String, uidB: String): String {
    return listOf(uidA.trim(), uidB.trim()).sorted().joinToString("_")
}

@OptIn(ExperimentalFoundationApi::class, UnstableApi::class)
@Composable
fun ReelsScreen(
    repository: PivoRepository,
    initialReelTarget: String? = null,
    onConsumeReelTarget: () -> Unit = {},
    onOpenSpinAndSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val reelsFlow = remember { repository.getAllReelsFlow().catch { emit(ArrayList()) } }
    val reelsList: ArrayList<HashMap<String, Any>> by reelsFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)
    val followingSet = remember(currentUser?.followingList) {
        (currentUser?.followingList ?: emptyList()).map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    // Smart Feed Algorithm state (safe wrapped)
    val seenStore = remember(context) {
        try { ReelsSeenStore(context) } catch (_: Exception) { null }
    }
    val tasteProfile = remember { UserTasteProfile() }
    val sessionSeenIds = remember { mutableStateListOf<String>() }
    val sessionSeed = remember { System.currentTimeMillis() }
    val persistedSeenMap = remember(seenStore) {
        try { seenStore?.getRecentSeenMap() ?: emptyMap() } catch (_: Exception) { emptyMap() }
    }

    var isMuted by remember { mutableStateOf(false) }
    var activeCommentReelId by remember { mutableStateOf(null as String?) }
    var commentDraft by remember { mutableStateOf("") }
    var showDoubleTapHeart by remember { mutableStateOf(false) }

    // DM Share Sheet state (followed creators only)
    var shareTargetReel by remember { mutableStateOf<ReelSharePayload?>(null) }
    var shareSearchQuery by remember { mutableStateOf("") }
    val sentToUids = remember { mutableStateListOf<String>() }
    var sendingToUid by remember { mutableStateOf<String?>(null) }

    val orderedReels: List<HashMap<String, Any>> = remember(reelsList, followingSet, initialReelTarget, sessionSeed) {
        if (reelsList.isEmpty()) return@remember emptyList()

        try {
            val mapById = LinkedHashMap<String, HashMap<String, Any>>()
            val candidates = ArrayList<SmartReelItem>(reelsList.size)

            reelsList.forEachIndexed { index, reelMap ->
                val rawId = (reelMap["reelId"]?.toString()
                    ?: reelMap["id"]?.toString()
                    ?: "reel_$index").trim()
                val videoUrl = (reelMap["videoUrl"]?.toString()
                    ?: reelMap["mediaUrl"]?.toString()
                    ?: "").trim()
                val ownerUid = (reelMap["userId"]?.toString()
                    ?: reelMap["uid"]?.toString()
                    ?: reelMap["authorId"]?.toString()
                    ?: "").trim()
                val caption = (reelMap["caption"]?.toString()
                    ?: reelMap["content"]?.toString()
                    ?: reelMap["text"]?.toString()
                    ?: "").trim()
                val likesCount = (reelMap["likesCount"] as? Number)?.toInt()
                    ?: ((reelMap["likes"] as? List<*>)?.size ?: 0)
                val commentsCount = (reelMap["comments"] as? List<*>)?.size ?: 0
                val sharesCount = (reelMap["sharesCount"] as? Number)?.toInt() ?: 0
                val viewsCount = (reelMap["viewsCount"] as? Number)?.toInt() ?: 0
                val createdAt = (reelMap["createdAt"] as? Number)?.toLong()
                    ?: (reelMap["timestamp"] as? Number)?.toLong()
                    ?: 0L

                mapById[rawId] = reelMap
                candidates.add(
                    SmartReelItem(
                        id = rawId,
                        mediaUrl = videoUrl,
                        ownerUid = ownerUid,
                        hashtags = extractHashtagsFromMap(reelMap, caption),
                        likesCount = likesCount,
                        commentsCount = commentsCount,
                        sharesCount = sharesCount,
                        viewsCount = viewsCount,
                        createdAt = createdAt,
                        isFollowedCreator = ownerUid.isNotBlank() && ownerUid in followingSet
                    )
                )
            }

            val ranked = SmartReelsAlgorithm.rankFeed(
                items = candidates,
                taste = tasteProfile,
                sessionSeenIds = sessionSeenIds.toSet(),
                persistedSeenMap = persistedSeenMap,
                startVideoId = initialReelTarget,
                sessionSeed = sessionSeed
            )

            ranked.mapNotNull { item -> mapById[item.id] }.ifEmpty { reelsList }
        } catch (_: Exception) {
            reelsList
        }
    }

    // Safe Hardware-Accelerated ExoPlayer (fallback to plain ExoPlayer if PivoMediaEngine fails)
    val exoPlayer: ExoPlayer? = remember {
        try {
            PivoMediaEngine.createFastExoPlayer(context).apply {
                repeatMode = Player.REPEAT_MODE_ONE
                playWhenReady = true
            }
        } catch (_: Exception) {
            try {
                ExoPlayer.Builder(context).build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    playWhenReady = true
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    var isBuffering by remember { mutableStateOf(true) }
    var lastPageIndex by remember { mutableStateOf(-1) }
    var lastPageEnterMs by remember { mutableLongStateOf(0L) }
    var wasPlayingBeforePause by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val player = exoPlayer ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = (state == Player.STATE_BUFFERING || state == Player.STATE_IDLE)
            }
        }
        try { player.addListener(listener) } catch (_: Exception) {}

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            try {
                when (event) {
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                        wasPlayingBeforePause = player.isPlaying || player.playWhenReady
                        player.pause()
                        player.playWhenReady = false
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        if (wasPlayingBeforePause) {
                            player.playWhenReady = true
                            player.play()
                        }
                    }
                    Lifecycle.Event.ON_DESTROY -> {
                        player.stop()
                        player.release()
                    }
                    else -> Unit
                }
            } catch (_: Exception) {}
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            try {
                player.removeListener(listener)
                player.stop()
                player.release()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isMuted, exoPlayer) {
        try {
            exoPlayer?.volume = if (isMuted) 0f else 1f
        } catch (_: Exception) {}
    }

    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(650L)
            showDoubleTapHeart = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        if (orderedReels.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "PIVO Reels",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No reels uploaded yet. Create one from the + tab!",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { orderedReels.size })

            LaunchedEffect(initialReelTarget, orderedReels.size) {
                val target = initialReelTarget?.trim().orEmpty()
                if (target.isNotBlank() && orderedReels.isNotEmpty()) {
                    val matchedIndex = orderedReels.indexOfFirst { reel ->
                        val rId = (reel["reelId"]?.toString() ?: reel["id"]?.toString()).orEmpty().trim()
                        val vUrl = (reel["videoUrl"]?.toString() ?: reel["mediaUrl"]?.toString()).orEmpty().trim()
                        rId == target || vUrl == target
                    }
                    if (matchedIndex in orderedReels.indices) {
                        pagerState.scrollToPage(matchedIndex)
                        onConsumeReelTarget()
                    }
                }
            }

            LaunchedEffect(pagerState.currentPage, orderedReels.size, exoPlayer) {
                val idx = pagerState.currentPage
                val now = System.currentTimeMillis()

                if (lastPageIndex in orderedReels.indices && lastPageIndex != idx) {
                    try {
                        val prevMap = orderedReels[lastPageIndex]
                        val prevId = (prevMap["reelId"]?.toString() ?: prevMap["id"]?.toString()).orEmpty().trim()
                        val prevOwner = (prevMap["userId"]?.toString() ?: prevMap["uid"]?.toString() ?: "").trim()
                        val prevCaption = (prevMap["caption"]?.toString() ?: prevMap["content"]?.toString() ?: "").trim()
                        val dwellMs = (now - lastPageEnterMs).coerceAtLeast(0L)
                        val durationMs = exoPlayer?.duration?.takeIf { it > 0L } ?: 15_000L
                        val watchRatio = (dwellMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 2f)

                        if (prevId.isNotBlank()) {
                            tasteProfile.record(
                                ReelInteractionSignal(
                                    reelId = prevId,
                                    ownerUid = prevOwner,
                                    hashtags = extractHashtagsFromMap(prevMap, prevCaption),
                                    watchRatio = watchRatio,
                                    skippedFast = dwellMs < 1500L
                                )
                            )
                        }
                    } catch (_: Exception) {}
                }

                lastPageIndex = idx
                lastPageEnterMs = now

                if (idx in orderedReels.indices) {
                    val currentMap = orderedReels[idx]
                    val currentId = (currentMap["reelId"]?.toString() ?: currentMap["id"]?.toString()).orEmpty().trim()
                    val currentUrl = (currentMap["videoUrl"]?.toString()
                        ?: currentMap["mediaUrl"]?.toString()
                        .orEmpty()).trim()

                    if (currentId.isNotBlank()) {
                        val key = currentId.lowercase(Locale.ROOT)
                        if (key !in sessionSeenIds) {
                            sessionSeenIds.add(key)
                            try { seenStore?.markSeen(listOf(key)) } catch (_: Exception) {}
                        }
                    }

                    if (currentUrl.startsWith("http") && exoPlayer != null) {
                        isBuffering = true
                        try {
                            exoPlayer.stop()
                            exoPlayer.clearMediaItems()
                            exoPlayer.setMediaItem(PivoMediaEngine.buildMediaItem(currentUrl))
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        } catch (_: Exception) {
                            isBuffering = false
                        }
                    }

                    val nextIdx = idx + 1
                    if (nextIdx in orderedReels.indices) {
                        try {
                            val nextMap = orderedReels[nextIdx]
                            val nextUrl = (nextMap["videoUrl"]?.toString()
                                ?: nextMap["mediaUrl"]?.toString()
                                .orEmpty()).trim()
                            if (nextUrl.startsWith("http")) {
                                PivoMediaEngine.prefetchVideo(context, nextUrl)
                            }
                            val nextThumb = nextMap["thumbnailUrl"]?.toString().orEmpty()
                            if (nextThumb.startsWith("http")) {
                                PivoMediaEngine.prefetchImage(context, nextThumb)
                            }
                        } catch (_: Exception) {}
                    }
                }
            }

            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val reelMap = orderedReels[pageIndex]
                val isCurrentPage = pagerState.currentPage == pageIndex

                val reelId = reelMap["reelId"]?.toString()
                    ?: reelMap["id"]?.toString()
                    .orEmpty()
                val videoUrl = (reelMap["videoUrl"]?.toString()
                    ?: reelMap["mediaUrl"]?.toString()
                    .orEmpty()).trim()
                val authorUid = reelMap["userId"]?.toString()
                    ?: reelMap["uid"]?.toString()
                    ?: reelMap["authorId"]?.toString()
                    .orEmpty()
                val authorObj = allUsers.find { it.uid == authorUid }

                val authorUsername = authorObj?.username?.ifBlank { null }
                    ?: reelMap["username"]?.toString()
                    ?: "pivo_creator"
                val authorFullName = authorObj?.fullName?.ifBlank { authorUsername } ?: authorUsername
                val authorAvatar = authorObj?.avatarUrl?.ifBlank { null }
                    ?: reelMap["avatarUrl"]?.toString().orEmpty()
                val isVerified = authorObj?.isVerified ?: (reelMap["isVerified"] as? Boolean ?: false)

                val caption = reelMap["caption"]?.toString()
                    ?: reelMap["content"]?.toString()
                    ?: reelMap["text"]?.toString()
                    .orEmpty()
                val rawThumb = reelMap["thumbnailUrl"]?.toString().orEmpty()
                val thumbUrl = try { PivoMediaEngine.optimizeUrl(rawThumb, isVideo = false) } catch (_: Exception) { rawThumb }

                val songTitle = reelMap["songTitle"]?.toString().orEmpty().ifBlank { "Original Sound" }
                val songArtist = reelMap["songArtist"]?.toString().orEmpty().ifBlank { authorUsername }

                val overlayText = reelMap["overlayText"]?.toString().orEmpty()
                val overlayOffsetX = (reelMap["overlayOffsetX"] as? Number)?.toFloat() ?: 0f
                val overlayOffsetY = (reelMap["overlayOffsetY"] as? Number)?.toFloat() ?: 0f
                val overlayColor = when (val oc = reelMap["overlayColor"]) {
                    is Number -> Color(oc.toLong().toULong())
                    else -> Color.White
                }
                val overlaySizeSp = ((reelMap["overlaySizeSp"] as? Number)?.toFloat() ?: 22f).coerceIn(14f, 36f)

                val likedByList = (reelMap["likes"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val likesCount = (reelMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                val commentsList = reelMap["comments"] as? List<*> ?: emptyList<Any>()
                val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)
                val tags = remember(reelId, caption) { extractHashtagsFromMap(reelMap, caption) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidBlack)
                        .pointerInput(reelId, isLiked) {
                            detectTapGestures(
                                onTap = { isMuted = !isMuted },
                                onDoubleTap = {
                                    showDoubleTapHeart = true
                                    try {
                                        tasteProfile.record(
                                            ReelInteractionSignal(
                                                reelId = reelId,
                                                ownerUid = authorUid,
                                                hashtags = tags,
                                                watchRatio = 1f,
                                                liked = true
                                            )
                                        )
                                    } catch (_: Exception) {}
                                    if (reelId.isNotBlank() && currentUid.isNotBlank() && !isLiked) {
                                        scope.launch {
                                            try {
                                                firestore.collection("pivo_reels")
                                                    .document(reelId)
                                                    .update(
                                                        "likes", FieldValue.arrayUnion(currentUid),
                                                        "likesCount", FieldValue.increment(1L)
                                                    ).await()
                                            } catch (_: Exception) {
                                            }
                                        }
                                    }
                                }
                            )
                        }
                ) {
                    if (thumbUrl.startsWith("http")) {
                        SubcomposeAsyncImage(
                            model = thumbUrl,
                            contentDescription = caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (isCurrentPage && exoPlayer != null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    useController = false
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            update = { pv ->
                                if (pv.player !== exoPlayer) {
                                    pv.player = exoPlayer
                                }
                            },
                            onRelease = { pv ->
                                pv.player = null
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = Color(0xFFEC4899),
                                strokeWidth = 2.5.dp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(34.dp)
                            )
                        }
                    } else if (!thumbUrl.startsWith("http")) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1A0B2E), VoidBlack, Color(0xFF2E1065))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Reel",
                                tint = TextPrimary,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.16f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.55f)
                                    )
                                )
                            )
                    )

                    AnimatedVisibility(
                        visible = isCurrentPage && showDoubleTapHeart,
                        enter = scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Liked",
                            tint = Color(0xFFEC4899),
                            modifier = Modifier.size(92.dp)
                        )
                    }

                    if (overlayText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset {
                                    IntOffset(
                                        overlayOffsetX.roundToInt(),
                                        overlayOffsetY.roundToInt()
                                    )
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.36f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = overlayText,
                                color = overlayColor,
                                fontSize = overlaySizeSp.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    if (reelId.isBlank() || currentUid.isBlank()) return@IconButton
                                    val nextLiked = !isLiked
                                    try {
                                        tasteProfile.record(
                                            ReelInteractionSignal(
                                                reelId = reelId,
                                                ownerUid = authorUid,
                                                hashtags = tags,
                                                watchRatio = 1f,
                                                liked = nextLiked
                                            )
                                        )
                                    } catch (_: Exception) {}
                                    scope.launch {
                                        try {
                                            val reelRef = firestore
                                                .collection("pivo_reels")
                                                .document(reelId)
                                            if (isLiked) {
                                                reelRef.update(
                                                    "likes", FieldValue.arrayRemove(currentUid),
                                                    "likesCount", FieldValue.increment(-1L)
                                                ).await()
                                            } else {
                                                reelRef.update(
                                                    "likes", FieldValue.arrayUnion(currentUid),
                                                    "likesCount", FieldValue.increment(1L)
                                                ).await()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, e.message ?: "Error", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface.copy(alpha = 0.78f))
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color(0xFFEC4899) else TextPrimary
                                )
                            }
                            Text(
                                text = "$likesCount",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    activeCommentReelId = if (activeCommentReelId == reelId) null else reelId
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface.copy(alpha = 0.78f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Comments",
                                    tint = TextPrimary
                                )
                            }
                            Text(
                                text = "${commentsList.size}",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                shareSearchQuery = ""
                                sentToUids.clear()
                                shareTargetReel = ReelSharePayload(
                                    reelId = reelId,
                                    authorUsername = authorUsername,
                                    caption = caption,
                                    videoUrl = videoUrl,
                                    thumbnailUrl = rawThumb
                                )
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface.copy(alpha = 0.78f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Send in DM",
                                tint = TextPrimary
                            )
                        }

                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface.copy(alpha = 0.78f))
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Mute/Unmute",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.76f)
                            .padding(start = 16.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                if (authorAvatar.startsWith("http")) {
                                    SubcomposeAsyncImage(
                                        model = authorAvatar,
                                        contentDescription = authorUsername,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = authorFullName,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    if (isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verified",
                                            tint = PivoViolet,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "@$authorUsername",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (caption.isNotBlank()) {
                            Text(
                                text = caption,
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$songTitle • $songArtist",
                                color = TextPrimary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (activeCommentReelId == reelId && reelId.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .background(CosmicSurface)
                                .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Comments (${commentsList.size})",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                IconButton(
                                    onClick = { activeCommentReelId = null },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                                }
                            }

                            commentsList.takeLast(4).forEach { rawItem ->
                                val cMap = rawItem as? Map<*, *>
                                val cUser = cMap?.get("username")?.toString() ?: "user"
                                val cText = cMap?.get("text")?.toString().orEmpty()
                                if (cText.isNotBlank()) {
                                    Text(
                                        text = "@$cUser: $cText",
                                        color = TextPrimary,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = commentDraft,
                                    onValueChange = { commentDraft = it },
                                    placeholder = { Text("Add a comment...", color = TextSecondary, fontSize = 12.5.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PivoViolet,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Button(
                                    onClick = {
                                        val clean = commentDraft.trim()
                                        if (clean.isEmpty() || currentUid.isBlank()) return@Button
                                        val myUname = currentUser?.username?.ifBlank { "user" } ?: "user"
                                        commentDraft = ""
                                        try {
                                            tasteProfile.record(
                                                ReelInteractionSignal(
                                                    reelId = reelId,
                                                    ownerUid = authorUid,
                                                    hashtags = tags,
                                                    watchRatio = 1f,
                                                    commented = true
                                                )
                                            )
                                        } catch (_: Exception) {}
                                        scope.launch {
                                            try {
                                                firestore.collection("pivo_reels")
                                                    .document(reelId)
                                                    .update(
                                                        "comments",
                                                        FieldValue.arrayUnion(
                                                            mapOf(
                                                                "uid" to currentUid,
                                                                "username" to myUname,
                                                                "text" to clean,
                                                                "timestamp" to System.currentTimeMillis()
                                                            )
                                                        )
                                                    ).await()
                                            } catch (e: Exception) {
                                                Toast.makeText(context, e.message ?: "Failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                                ) {
                                    Text("Post", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        val activeShare = shareTargetReel
        if (activeShare != null) {
            val followedUsers = remember(allUsers, followingSet, currentUid, shareSearchQuery) {
                val q = shareSearchQuery.trim().lowercase(Locale.ROOT)
                allUsers
                    .filter { it.uid.isNotBlank() && it.uid != currentUid && it.uid in followingSet }
                    .filter { user ->
                        q.isEmpty() ||
                            user.username.lowercase(Locale.ROOT).contains(q) ||
                            user.fullName.lowercase(Locale.ROOT).contains(q)
                    }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { shareTargetReel = null }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .background(CosmicSurface)
                        .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .clickable(enabled = false) {}
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Send Reel to Following",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Reel by @${activeShare.authorUsername}",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { shareTargetReel = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = shareSearchQuery,
                        onValueChange = { shareSearchQuery = it },
                        singleLine = true,
                        placeholder = { Text("Search people you follow...", color = TextSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PivoViolet) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    if (followedUsers.isEmpty()) {
                        Text(
                            text = if (followingSet.isEmpty()) "Follow creators first to send reels in DM." else "No matching followed account.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(followedUsers, key = { it.uid }) { targetUser ->
                                val alreadySent = targetUser.uid in sentToUids
                                val isSending = sendingToUid == targetUser.uid
                                val handle = targetUser.username.ifBlank { targetUser.uid.take(8) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(VoidBlack.copy(alpha = 0.55f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(PivoViolet),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (targetUser.avatarUrl.startsWith("http")) {
                                            SubcomposeAsyncImage(
                                                model = targetUser.avatarUrl,
                                                contentDescription = handle,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Text(
                                                text = handle.take(1).uppercase(Locale.ROOT),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = targetUser.fullName.ifBlank { handle },
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "@$handle",
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Button(
                                        enabled = !alreadySent && !isSending && currentUid.isNotBlank(),
                                        onClick = {
                                            sendingToUid = targetUser.uid
                                            scope.launch {
                                                try {
                                                    val chatId = buildDirectChatId(currentUid, targetUser.uid)
                                                    val now = System.currentTimeMillis()
                                                    val previewText = "🎬 Shared a reel by @${activeShare.authorUsername}"
                                                    val chatRef = firestore.collection("pivo_chats").document(chatId)

                                                    chatRef.set(
                                                        mapOf(
                                                            "chatId" to chatId,
                                                            "participants" to listOf(currentUid, targetUser.uid),
                                                            "lastSenderId" to currentUid,
                                                            "lastMessage" to previewText,
                                                            "lastMessageType" to "reel_share",
                                                            "lastMessageTime" to now,
                                                            "updatedAt" to now,
                                                            "unreadCount_${targetUser.uid}" to FieldValue.increment(1L)
                                                        ),
                                                        SetOptions.merge()
                                                    ).await()

                                                    chatRef.collection("messages").add(
                                                        mapOf(
                                                            "senderId" to currentUid,
                                                            "receiverId" to targetUser.uid,
                                                            "type" to "reel_share",
                                                            "text" to previewText,
                                                            "reelId" to activeShare.reelId,
                                                            "reelCaption" to activeShare.caption,
                                                            "videoUrl" to activeShare.videoUrl,
                                                            "thumbnailUrl" to activeShare.thumbnailUrl,
                                                            "timestamp" to now
                                                        )
                                                    ).await()

                                                    if (activeShare.reelId.isNotBlank()) {
                                                        firestore.collection("pivo_reels")
                                                            .document(activeShare.reelId)
                                                            .update("sharesCount", FieldValue.increment(1L))
                                                    }

                                                    try {
                                                        tasteProfile.record(
                                                            ReelInteractionSignal(
                                                                reelId = activeShare.reelId,
                                                                ownerUid = targetUser.uid,
                                                                hashtags = emptyList(),
                                                                watchRatio = 1f,
                                                                shared = true
                                                            )
                                                        )
                                                    } catch (_: Exception) {}

                                                    sentToUids.add(targetUser.uid)
                                                    Toast.makeText(context, "Sent to @$handle", Toast.LENGTH_SHORT).show()
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, e.message ?: "Failed to send", Toast.LENGTH_SHORT).show()
                                                } finally {
                                                    sendingToUid = null
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (alreadySent) Color(0xFF16A34A) else PivoViolet
                                        )
                                    ) {
                                        if (isSending) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else if (alreadySent) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Sent", color = Color.White, fontSize = 12.sp)
                                        } else {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Send", color = Color.White, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PIVO Reels",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
