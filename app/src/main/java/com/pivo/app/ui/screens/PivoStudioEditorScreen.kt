package com.pivo.app.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.pivo.app.ui.theme.VoidBlack
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val EditorFilterList = listOf("Original", "Vivid", "Warm", "Cool", "B&W")

private val EditorTextPalette = listOf(
    Color.White,
    Color(0xFFFDE047),
    Color(0xFFF472B6),
    Color(0xFF67E8F9),
    Color(0xFFD8B4FE),
    Color(0xFF111827)
)

private val EditorMusicTracks = listOf(
    Triple("Neon Midnight", "Pivo Studio", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
    Triple("Bass Drop Pulse", "Pivo Beats", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
    Triple("Cosmic Vibe", "Pivo Originals", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
)

@Composable
private fun Modifier.editorGlass(
    shape: Shape = RoundedCornerShape(14.dp),
    borderAlpha: Float = 0.22f,
    bgAlpha: Float = 0.14f
): Modifier {
    return this
        .clip(shape)
        .background(Color.White.copy(alpha = bgAlpha))
        .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)
}

private fun editorColorFilter(name: String): ColorFilter? {
    return when (name) {
        "Vivid" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.45f) })
        "Warm" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0f, 0f, 0f, 12f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "Cool" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.90f, 0f, 0f, 0f, 0f,
                    0f, 1.02f, 0f, 0f, 6f,
                    0f, 0f, 1.18f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "B&W" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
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
    var selectedUri by remember { mutableStateOf(null as Uri?) }
    var isVideoPicked by remember { mutableStateOf(mode == "reel") }

    // Draggable on-screen text state
    var overlayText by remember { mutableStateOf("") }
    var showOverlayEditor by remember { mutableStateOf(true) }
    var overlayOffsetX by remember { mutableFloatStateOf(0f) }
    var overlayOffsetY by remember { mutableFloatStateOf(0f) }
    var overlayColorIndex by remember { mutableIntStateOf(0) }
    var overlayTextSize by remember { mutableFloatStateOf(22f) }
    var isSerif by remember { mutableStateOf(false) }

    // Caption, filter, music & trim
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Original") }
    var clipDurationSec by remember { mutableFloatStateOf(30f) }
    var musicIdx by remember { mutableIntStateOf(0) }
    var isMusicPlaying by remember { mutableStateOf(false) }
    var isPublishing by remember { mutableStateOf(false) }

    val activeTrack = EditorMusicTracks[musicIdx % EditorMusicTracks.size]
    val activeOverlayColor = EditorTextPalette[overlayColorIndex]
    val pinkAccent = Color(0xFFEC4899)
    val violetAccent = Color(0xFF8B5CF6)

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
        color = VoidBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar + Mode Switch (Post / Reel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (!isPublishing) onClose() },
                    modifier = Modifier
                        .size(38.dp)
                        .editorGlass(CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }

                // Post / Reel Switcher Pill
                Row(
                    modifier = Modifier
                        .editorGlass(CircleShape, borderAlpha = 0.20f, bgAlpha = 0.12f)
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
                                    if (active) Brush.horizontalGradient(listOf(pinkAccent, violetAccent))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    mode = key
                                    if (key == "post" && isVideoPicked) {
                                        selectedUri = null
                                        isVideoPicked = false
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextSecondary,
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
                        scope.launch {
                            try {
                                val now = System.currentTimeMillis()
                                val isReelUpload = mode == "reel" || isVideoPicked
                                val cloudUrl = uploader.uploadMedia(
                                    context = context,
                                    uri = picked,
                                    isVideo = isReelUpload
                                )

                                val cleanEmptyList = listOf("init").drop(1)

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
                                        "username" to username.ifBlank { "pivo_user" },
                                        "avatarUrl" to avatarUrl,
                                        "videoUrl" to cloudUrl,
                                        "mediaUrl" to cloudUrl,
                                        "thumbnailUrl" to thumbUrl,
                                        "caption" to caption.trim(),
                                        "overlayText" to overlayText.trim(),
                                        "overlayOffsetX" to overlayOffsetX,
                                        "overlayOffsetY" to overlayOffsetY,
                                        "overlayColor" to activeOverlayColor.value.toLong(),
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
                                            onClose()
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
                                        "username" to username.ifBlank { "pivo_user" },
                                        "authorUsername" to username.ifBlank { "pivo_user" },
                                        "avatarUrl" to avatarUrl,
                                        "authorAvatar" to avatarUrl,
                                        "mediaUrl" to cloudUrl,
                                        "imageUrl" to cloudUrl,
                                        "caption" to caption.trim(),
                                        "overlayText" to overlayText.trim(),
                                        "overlayOffsetX" to overlayOffsetX,
                                        "overlayOffsetY" to overlayOffsetY,
                                        "overlayColor" to activeOverlayColor.value.toLong(),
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
                                            onClose()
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
                    colors = ButtonDefaults.buttonColors(containerColor = pinkAccent),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (mode == "reel") "Post Reel" else "Share Post",
                            color = Color.White,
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
                            .background(if (picked) violetAccent.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.10f))
                            .border(
                                1.dp,
                                if (picked) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                                CircleShape
                            )
                            .clickable { selectedFilter = preset }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Live Interactive Preview Canvas + Draggable On-Screen Text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (mode == "reel") 390.dp else 330.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1A0B2E), Color(0xFF4C1D95), Color(0xFF831843))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                val media = selectedUri
                if (media != null) {
                    if (isVideoPicked || mode == "reel") {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(media)
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        val sec = (mp.duration / 1000f).coerceIn(5f, 90f)
                                        clipDurationSec = sec
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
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
                        Icon(
                            imageVector = if (mode == "reel") Icons.Default.Movie else Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = if (mode == "reel") "Gallery se Reel video chuno" else "Gallery ya Camera se Photo chuno",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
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
                                colors = ButtonDefaults.buttonColors(containerColor = pinkAccent),
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gallery", color = Color.White, fontSize = 12.5.sp)
                            }
                            if (mode == "post") {
                                Button(
                                    onClick = { cameraLauncher.launch(cameraUri) },
                                    colors = ButtonDefaults.buttonColors(containerColor = violetAccent),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Camera", color = Color.White, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }

                // DRAGGABLE ON-SCREEN TEXT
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
                            .editorGlass(RoundedCornerShape(14.dp), borderAlpha = 0.30f, bgAlpha = 0.28f)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = overlayText,
                                color = activeOverlayColor,
                                fontSize = overlayTextSize.sp,
                                fontFamily = if (isSerif) FontFamily.Serif else FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.OpenWith,
                                    contentDescription = "Drag",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Drag to move",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                // Quick Media Change Pill on top-right
                if (selectedUri != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .editorGlass(CircleShape, bgAlpha = 0.26f)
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
                                .editorGlass(CircleShape, bgAlpha = 0.26f)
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

            // On-Screen Movable Text Editor Controls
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
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = pinkAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorGlass(RoundedCornerShape(14.dp))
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

            // Reel Trim / Clip Length Slider
            if (mode == "reel") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorGlass(RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Reel Clip Length", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text("${clipDurationSec.roundToInt()} sec", color = pinkAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = clipDurationSec,
                        onValueChange = { clipDurationSec = it },
                        valueRange = 5f..90f,
                        colors = SliderDefaults.colors(
                            thumbColor = pinkAccent,
                            activeTrackColor = violetAccent
                        )
                    )
                }

                // Music Selector Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .editorGlass(RoundedCornerShape(14.dp))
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
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = pinkAccent, modifier = Modifier.size(18.dp))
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

            // Feed Caption Input
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Write a caption with #hashtags...", color = TextSecondary, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = violetAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Location Input
            if (mode == "post") {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text("Add location (optional)", color = TextSecondary, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = violetAccent, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = violetAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }
    }
}
