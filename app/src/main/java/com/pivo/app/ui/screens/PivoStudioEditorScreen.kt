package com.pivo.app.ui.screens

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.Shader
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.remote.CloudinaryUploader
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val VoidBg = Color(0xFF0B0314)
private val DeepPlumBg = Color(0xFF160529)
private val CardSurface = Color(0xFF1B092E)
private val NeonViolet = Color(0xFFA855F7)
private val MagentaGlow = Color(0xFFD946EF)

private val EditorFilterList = listOf("Original", "Vivid", "Warm", "Cool", "B&W", "Cyber Neon", "Sunset")
private val EditorFrameRatios = listOf("4:5", "1:1", "9:16")

private val EditorTextPalette = listOf(
    Color.White,
    Color(0xFFFACC15),
    Color(0xFFD946EF),
    Color(0xFF38BDF8),
    Color(0xFFC084FC),
    Color(0xFF0B0314)
)

private val EditorBackdropGradients = listOf(
    listOf(Color(0xFF1B092E), Color(0xFF4C1D95), Color(0xFF831843)),
    listOf(Color(0xFF0B0314), Color(0xFF31105F), Color(0xFF701A75)),
    listOf(Color(0xFF160529), Color(0xFF1E1B4B), Color(0xFF9D174D))
)

private val EditorMusicTracks = listOf(
    Triple("Neon Midnight", "Pivo Studio", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
    Triple("Bass Drop Pulse", "Pivo Beats", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
    Triple("Cosmic Vibe", "Pivo Originals", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
)

@Composable
private fun Modifier.editorGlass(
    shape: Shape = RoundedCornerShape(16.dp),
    borderAlpha: Float = 0.28f,
    bgAlpha: Float = 0.16f
): Modifier {
    return this
        .clip(shape)
        .background(CardSurface.copy(alpha = bgAlpha + 0.55f))
        .border(1.dp, NeonViolet.copy(alpha = borderAlpha), shape)
}

private fun editorColorMatrix(name: String): ColorMatrix? {
    return when (name) {
        "Vivid" -> ColorMatrix().apply { setToSaturation(1.45f) }
        "Warm" -> ColorMatrix(
            floatArrayOf(
                1.15f, 0f, 0f, 0f, 12f,
                0f, 1.02f, 0f, 0f, 4f,
                0f, 0f, 0.88f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Cool" -> ColorMatrix(
            floatArrayOf(
                0.90f, 0f, 0f, 0f, 0f,
                0f, 1.02f, 0f, 0f, 6f,
                0f, 0f, 1.18f, 0f, 14f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "B&W" -> ColorMatrix().apply { setToSaturation(0f) }
        "Cyber Neon" -> ColorMatrix(
            floatArrayOf(
                1.22f, 0f, 0.25f, 0f, 10f,
                0f, 0.92f, 0.20f, 0f, 0f,
                0.20f, 0.10f, 1.32f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Sunset" -> ColorMatrix(
            floatArrayOf(
                1.25f, 0.08f, 0f, 0f, 16f,
                0f, 0.95f, 0f, 0f, 4f,
                0f, 0f, 0.82f, 0f, 6f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        else -> null
    }
}

private fun editorColorFilter(name: String): ColorFilter? {
    return editorColorMatrix(name)?.let { ColorFilter.colorMatrix(it) }
}

private fun editorVideoTint(name: String): Color? {
    return when (name) {
        "Vivid" -> MagentaGlow.copy(alpha = 0.08f)
        "Warm" -> Color(0xFFFF9E44).copy(alpha = 0.12f)
        "Cool" -> Color(0xFF38BDF8).copy(alpha = 0.12f)
        "B&W" -> Color(0xFF111827).copy(alpha = 0.42f)
        "Cyber Neon" -> NeonViolet.copy(alpha = 0.18f)
        "Sunset" -> Color(0xFFF43F5E).copy(alpha = 0.14f)
        else -> null
    }
}

private fun isUriVideo(context: Context, uri: Uri): Boolean {
    val mime = context.contentResolver.getType(uri).orEmpty()
    if (mime.startsWith("video/")) return true
    val s = uri.toString().lowercase(Locale.ROOT)
    return s.endsWith(".mp4") || s.endsWith(".mkv") || s.endsWith(".webm") || s.endsWith(".3gp")
}

@Composable
fun PivoStudioEditorScreen(
    initialMode: String = "post",
    username: String = "pivo_user",
    avatarUrl: String = "",
    onClose: () -> Unit,
    onPublished: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val uploader = remember { CloudinaryUploader() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var mode by remember { mutableStateOf(if (initialMode == "reel") "reel" else "post") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoPicked by remember { mutableStateOf(mode == "reel") }

    var frameRatio by remember { mutableStateOf("4:5") }
    var showGridOverlay by remember { mutableStateOf(false) }
    var backdropIndex by remember { mutableIntStateOf(0) }

    var overlayText by remember { mutableStateOf("") }
    var showOverlayEditor by remember { mutableStateOf(true) }
    var overlayOffsetX by remember { mutableFloatStateOf(0f) }
    var overlayOffsetY by remember { mutableFloatStateOf(0f) }
    var overlayColorIndex by remember { mutableIntStateOf(0) }
    var overlayTextSize by remember { mutableFloatStateOf(22f) }
    var isSerif by remember { mutableStateOf(false) }
    var hasTextShadow by remember { mutableStateOf(true) }

    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Original") }
    var clipDurationSec by remember { mutableFloatStateOf(30f) }
    var musicIdx by remember { mutableIntStateOf(0) }
    var isMusicPlaying by remember { mutableStateOf(false) }
    var isPublishing by remember { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val activeTrack = EditorMusicTracks[musicIdx % EditorMusicTracks.size]
    val activeOverlayColor = EditorTextPalette[overlayColorIndex]
    val activeBackdrop = EditorBackdropGradients[backdropIndex % EditorBackdropGradients.size]

    val canvasHeight = when {
        mode == "reel" || frameRatio == "9:16" -> 380.dp
        frameRatio == "1:1" -> 340.dp
        else -> 320.dp
    }

    val mediaPlayer = remember { MediaPlayer() }

    LaunchedEffect(isMusicPlaying, musicIdx) {
        try {
            if (isMusicPlaying) {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.reset()
                mediaPlayer.setDataSource(activeTrack.third)
                mediaPlayer.setOnPreparedListener { mp ->
                    mp.seekTo(10_000)
                    mp.start()
                }
                mediaPlayer.setOnErrorListener { _, _, _ ->
                    isMusicPlaying = false
                    true
                }
                mediaPlayer.prepareAsync()
            } else if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
            }
        } catch (_: Exception) {
            isMusicPlaying = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
        }
    }

    val cameraUri = remember {
        val file = File(context.cacheDir, "pivo_post_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            val vid = isUriVideo(context, uri)
            isVideoPicked = vid
            if (vid) mode = "reel"
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        if (ok) {
            selectedUri = cameraUri
            isVideoPicked = false
            mode = "post"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = VoidBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DeepPlumBg, VoidBg, VoidBg)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MagentaGlow.copy(alpha = 0.25f),
                                NeonViolet.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(x = 920f, y = 40f),
                            radius = 660f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (!isPublishing) onClose() },
                        modifier = Modifier
                            .size(40.dp)
                            .editorGlass(CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .editorGlass(CircleShape, borderAlpha = 0.24f, bgAlpha = 0.14f)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("post" to "Post", "reel" to "Reel").forEach { pair ->
                            val key = pair.first
                            val label = pair.second
                            val active = mode == key
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(MagentaGlow, NeonViolet))
                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .clickable {
                                        mode = key
                                        if (key == "post" && isVideoPicked) {
                                            selectedUri = null
                                            isVideoPicked = false
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else TextSecondary,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Button(
                        enabled = !isPublishing,
                        onClick = {
                            val picked = selectedUri
                            if (picked == null) {
                                Toast.makeText(
                                    context,
                                    if (mode == "reel") "Pehle gallery se video chuno!" else "Pehle photo chuno!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            if (currentUid.isBlank()) {
                                Toast.makeText(context, "User login session nahi mila", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isPublishing = true
                            isMusicPlaying = false
                            videoViewRef?.pause()
                            scope.launch {
                                try {
                                    val now = System.currentTimeMillis()
                                    val isReelUpload = mode == "reel" || isVideoPicked
                                    val cloudUrl = uploader.uploadMedia(
                                        context = context,
                                        uri = picked,
                                        isVideo = isReelUpload
                                    )

                                    val cleanEmptyList = emptyList<String>()
                                    val resolvedUsername = username.ifBlank { "pivo_user" }

                                    if (isReelUpload) {
                                        val reelId = UUID.randomUUID().toString()
                                        val thumbUrl = cloudUrl
                                            .replace("/video/upload/", "/video/upload/so_1/")
                                            .substringBeforeLast(".") + ".jpg"
                                        val secInt = clipDurationSec.roundToInt().coerceIn(5, 90)
                                        val durationFormatted = String.format(Locale.US, "%d:%02d", secInt / 60, secInt % 60)

                                        val reelDoc = hashMapOf(
                                            "reelId" to reelId,
                                            "id" to reelId,
                                            "userId" to currentUid,
                                            "uid" to currentUid,
                                            "username" to resolvedUsername,
                                            "avatarUrl" to avatarUrl,
                                            "videoUrl" to cloudUrl,
                                            "mediaUrl" to cloudUrl,
                                            "thumbnailUrl" to thumbUrl,
                                            "caption" to caption.trim(),
                                            "overlayText" to overlayText.trim(),
                                            "overlayOffsetX" to overlayOffsetX,
                                            "overlayOffsetY" to overlayOffsetY,
                                            "overlayColor" to activeOverlayColor.toArgb().toLong(),
                                            "overlaySizeSp" to overlayTextSize,
                                            "filterName" to selectedFilter,
                                            "songTitle" to activeTrack.first,
                                            "songArtist" to activeTrack.second,
                                            "duration" to durationFormatted,
                                            "likes" to cleanEmptyList,
                                            "likesCount" to 0,
                                            "comments" to cleanEmptyList,
                                            "createdAt" to now
                                        )

                                        firestore.collection("pivo_reels")
                                            .document(reelId)
                                            .set(reelDoc)
                                            .addOnSuccessListener {
                                                isPublishing = false
                                                Toast.makeText(context, "Reel published permanently!", Toast.LENGTH_SHORT).show()
                                                onPublished()
                                            }
                                            .addOnFailureListener { e ->
                                                isPublishing = false
                                                Toast.makeText(context, e.message ?: "Reel save failed", Toast.LENGTH_SHORT).show()
                                            }
                                    } else {
                                        val postId = UUID.randomUUID().toString()
                                        val postDoc = hashMapOf(
                                            "postId" to postId,
                                            "userId" to currentUid,
                                            "uid" to currentUid,
                                            "username" to resolvedUsername,
                                            "authorUsername" to resolvedUsername,
                                            "avatarUrl" to avatarUrl,
                                            "authorAvatar" to avatarUrl,
                                            "mediaUrl" to cloudUrl,
                                            "imageUrl" to cloudUrl,
                                            "caption" to caption.trim(),
                                            "overlayText" to overlayText.trim(),
                                            "overlayOffsetX" to overlayOffsetX,
                                            "overlayOffsetY" to overlayOffsetY,
                                            "overlayColor" to activeOverlayColor.toArgb().toLong(),
                                            "overlaySizeSp" to overlayTextSize,
                                            "location" to location.trim(),
                                            "filterName" to selectedFilter,
                                            "likes" to cleanEmptyList,
                                            "likesCount" to 0,
                                            "comments" to cleanEmptyList,
                                            "createdAt" to now,
                                            "timestamp" to now
                                        )

                                        firestore.collection("pivo_posts")
                                            .document(postId)
                                            .set(postDoc)
                                            .addOnSuccessListener {
                                                isPublishing = false
                                                Toast.makeText(context, "Post shared!", Toast.LENGTH_SHORT).show()
                                                onPublished()
                                            }
                                            .addOnFailureListener { e ->
                                                isPublishing = false
                                                Toast.makeText(context, e.message ?: "Post save failed", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                } catch (e: Exception) {
                                    isPublishing = false
                                    Toast.makeText(context, e.message ?: "Cloudinary upload fail hua", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        if (isPublishing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (mode == "reel") "Post Reel" else "Share Post",
                                color = Color.White,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Filter Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(EditorFilterList) { _, preset ->
                        val picked = selectedFilter == preset
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (picked) Brush.horizontalGradient(listOf(NeonViolet.copy(alpha = 0.7f), MagentaGlow.copy(alpha = 0.7f)))
                                    else Brush.horizontalGradient(listOf(CardSurface, CardSurface))
                                )
                                .border(
                                    1.dp,
                                    if (picked) Color.White.copy(alpha = 0.7f) else NeonViolet.copy(alpha = 0.35f),
                                    CircleShape
                                )
                                .clickable { selectedFilter = preset }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = preset,
                                color = TextPrimary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Canvas Frame Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorGlass(RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EditorFrameRatios.forEach { ratio ->
                            val selected = frameRatio == ratio
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) NeonViolet.copy(alpha = 0.45f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (selected) MagentaGlow else NeonViolet.copy(alpha = 0.25f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { frameRatio = ratio }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = ratio,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (showGridOverlay) MagentaGlow.copy(alpha = 0.35f) else Color.Transparent)
                                .border(1.dp, NeonViolet.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { showGridOverlay = !showGridOverlay }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GridOn, contentDescription = "Grid", tint = TextPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Grid", color = TextPrimary, fontSize = 11.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CardSurface)
                                .border(1.dp, MagentaGlow.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .clickable { backdropIndex = (backdropIndex + 1) % EditorBackdropGradients.size }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Backdrop", tint = MagentaGlow, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Glow", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Live Interactive Preview Canvas + Draggable Text
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(canvasHeight)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(activeBackdrop))
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(NeonViolet.copy(alpha = 0.65f), MagentaGlow.copy(alpha = 0.55f))),
                            RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val media = selectedUri
                    if (media != null) {
                        if (isVideoPicked || mode == "reel") {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        videoViewRef = this
                                        setVideoURI(media)
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            val sec = (mp.duration / 1000f).coerceIn(5f, 90f)
                                            clipDurationSec = sec
                                            start()
                                        }
                                    }
                                },
                                update = { vv ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        val effect = when (selectedFilter) {
                                            "B&W" -> RenderEffect.createColorFilterEffect(
                                                android.graphics.ColorMatrixColorFilter(
                                                    android.graphics.ColorMatrix().apply { setSaturation(0f) }
                                                )
                                            )
                                            "Vivid" -> RenderEffect.createColorFilterEffect(
                                                android.graphics.ColorMatrixColorFilter(
                                                    android.graphics.ColorMatrix().apply { setSaturation(1.45f) }
                                                )
                                            )
                                            else -> null
                                        }
                                        vv.setRenderEffect(effect)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            editorVideoTint(selectedFilter)?.let { tint ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(tint)
                                )
                            }
                        } else {
                            SubcomposeAsyncImage(
                                model = media,
                                contentDescription = "Post Preview",
                                contentScale = ContentScale.Crop,
                                colorFilter = editorColorFilter(selectedFilter),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(NeonViolet.copy(alpha = 0.22f))
                                    .border(1.dp, MagentaGlow.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (mode == "reel") Icons.Default.Movie else Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = if (mode == "reel") "Gallery se Reel video chuno" else "Gallery ya Camera se Photo chuno",
                                color = TextPrimary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        mediaPicker.launch(
                                            PickVisualMediaRequest(
                                                if (mode == "reel") ActivityResultContracts.PickVisualMedia.VideoOnly
                                                else ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (mode == "post") {
                                    Button(
                                        onClick = { cameraLauncher.launch(cameraUri) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Camera", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    if (showGridOverlay) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val gridColor = Color.White.copy(alpha = 0.22f)
                            drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1.5f)
                            drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1.5f)
                            drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1.5f)
                            drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1.5f)
                        }
                    }

                    if (overlayText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        overlayOffsetX.roundToInt(),
                                        overlayOffsetY.roundToInt()
                                    )
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        overlayOffsetX = (overlayOffsetX + dragAmount.x).coerceIn(-360f, 360f)
                                        overlayOffsetY = (overlayOffsetY + dragAmount.y).coerceIn(-450f, 450f)
                                    }
                                }
                                .editorGlass(RoundedCornerShape(16.dp), borderAlpha = 0.35f, bgAlpha = 0.25f)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = overlayText,
                                    color = activeOverlayColor,
                                    style = TextStyle(
                                        fontSize = overlayTextSize.sp,
                                        fontFamily = if (isSerif) FontFamily.Serif else FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        shadow = if (hasTextShadow) {
                                            Shadow(color = VoidBg, offset = Offset(0f, 3f), blurRadius = 8f)
                                        } else null
                                    )
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Default.OpenWith,
                                        contentDescription = "Drag",
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Drag to move",
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }

                    if (selectedUri != null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .editorGlass(CircleShape, bgAlpha = 0.25f)
                                    .clickable {
                                        mediaPicker.launch(
                                            PickVisualMediaRequest(
                                                if (mode == "reel") ActivityResultContracts.PickVisualMedia.VideoOnly
                                                else ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Change", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .editorGlass(CircleShape, bgAlpha = 0.25f)
                                    .clickable { showOverlayEditor = !showOverlayEditor }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TextFields, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Text", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                if (showOverlayEditor) {
                    OutlinedTextField(
                        value = overlayText,
                        onValueChange = { overlayText = it },
                        placeholder = {
                            Text(
                                text = "Screen par dikhne wala text likho (drag karke move kar sakte ho)...",
                                color = TextSecondary,
                                fontSize = 12.5.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MagentaGlow,
                            unfocusedBorderColor = NeonViolet.copy(alpha = 0.35f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .editorGlass(RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            EditorTextPalette.forEachIndexed { idx, col ->
                                val selected = idx == overlayColorIndex
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable { overlayColorIndex = idx }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .editorGlass(RoundedCornerShape(8.dp))
                                    .clickable {
                                        overlayOffsetX = 0f
                                        overlayOffsetY = 0f
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text("Center", color = TextPrimary, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .editorGlass(RoundedCornerShape(8.dp))
                                    .clickable { isSerif = !isSerif }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(if (isSerif) "Serif" else "Sans", color = TextPrimary, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .editorGlass(RoundedCornerShape(8.dp))
                                    .clickable { hasTextShadow = !hasTextShadow }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(if (hasTextShadow) "Glow" else "Flat", color = TextPrimary, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .editorGlass(RoundedCornerShape(8.dp))
                                    .clickable { overlayTextSize = if (overlayTextSize >= 32f) 18f else overlayTextSize + 4f }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FormatSize, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${overlayTextSize.toInt()}", color = TextPrimary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                if (mode == "reel") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .editorGlass(RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Reel Clip Length", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            Text("${clipDurationSec.roundToInt()} sec", color = MagentaGlow, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = clipDurationSec,
                            onValueChange = { clipDurationSec = it },
                            valueRange = 5f..90f,
                            colors = SliderDefaults.colors(
                                thumbColor = MagentaGlow,
                                activeTrackColor = NeonViolet
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .editorGlass(RoundedCornerShape(16.dp))
                            .clickable { musicIdx = (musicIdx + 1) % EditorMusicTracks.size }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = MagentaGlow, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${activeTrack.first} - ${activeTrack.second}",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { isMusicPlaying = !isMusicPlaying }, modifier = Modifier.size(30.dp)) {
                            Icon(
                                imageVector = if (isMusicPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Write a caption with #hashtags...", color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonViolet,
                        unfocusedBorderColor = NeonViolet.copy(alpha = 0.35f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (mode == "post") {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        placeholder = { Text("Add location (optional)", color = TextSecondary, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MagentaGlow, modifier = Modifier.size(18.dp))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonViolet,
                            unfocusedBorderColor = NeonViolet.copy(alpha = 0.35f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
