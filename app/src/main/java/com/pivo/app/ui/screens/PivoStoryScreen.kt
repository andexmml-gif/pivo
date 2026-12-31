package com.pivo.app.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.remote.CloudinaryUploader
import com.pivo.app.data.remote.PivoMediaEngine
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PivoStoryTheme(
    val name: String,
    val colors: List<Color>,
    val accent: Color
)

data class StoryAudioItem(
    val id: String,
    val title: String,
    val artist: String,
    val previewUrl: String,
    val hookStartSec: Int = 0
)

data class PivoStoryItem(
    val storyId: String,
    val userId: String,
    val username: String,
    val avatarUrl: String,
    val mediaUrl: String,
    val mediaType: String = "image",
    val videoUri: String = "",
    val durationSec: Int = 15,
    val caption: String,
    val location: String,
    val filterName: String,
    val songTitle: String,
    val songArtist: String,
    val songPreviewUrl: String,
    val themeColors: List<Color>,
    val accentColor: Color,
    val textColor: Color,
    val fontSizeSp: Float,
    val isSerif: Boolean,
    val createdAt: Long
)

val PivoStoryThemes = listOf(
    PivoStoryTheme("Neon Pivo", listOf(Color(0xFF1A0B2E), Color(0xFF6D28D9), Color(0xFFEC4899)), Color(0xFFF472B6)),
    PivoStoryTheme("Midnight Void", listOf(Color(0xFF09090B), Color(0xFF1E1B4B), Color(0xFF312E81)), Color(0xFFA78BFA)),
    PivoStoryTheme("Sunset Vibe", listOf(Color(0xFF4C0519), Color(0xFFBE123C), Color(0xFFF59E0B)), Color(0xFFFDE047)),
    PivoStoryTheme("Cyber Aqua", listOf(Color(0xFF042F2E), Color(0xFF0F766E), Color(0xFF2563EB)), Color(0xFF5EEAD4)),
    PivoStoryTheme("Royal Gold", listOf(Color(0xFF18181B), Color(0xFF451A03), Color(0xFFB45309)), Color(0xFFFBBF24))
)

private val StoryAudioPresets = listOf(
    StoryAudioItem("track_1", "Neon Midnight", "Pivo Studio", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", 10),
    StoryAudioItem("track_2", "Bass Drop Pulse", "Pivo Beats", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3", 15),
    StoryAudioItem("track_3", "Cosmic Vibe", "Pivo Originals", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3", 5)
)

private val PhotoDurationOptions = listOf(15, 20, 25, 30)

private val StoryTextColors = listOf(
    Color.White,
    Color(0xFFFDE047),
    Color(0xFFF472B6),
    Color(0xFF67E8F9),
    Color(0xFFD8B4FE),
    Color(0xFF111827)
)

private val StoryBrushPalette = listOf(
    Color(0xFFEC4899),
    Color(0xFFA855F7),
    Color(0xFF38BDF8),
    Color(0xFFFACC15),
    Color.White
)

private val QuickVibeChips = listOf(
    "Main Character",
    "Midnight Glow",
    "Soft Aesthetic",
    "No Cap"
)

private fun safeViewerColor(color: Color, fallback: Color = Color.White): Color {
    if (!color.isSpecified) return fallback
    return runCatching {
        val csIndex = (color.value and 0x3FUL).toInt()
        if (csIndex >= 18) fallback else color
    }.getOrDefault(fallback)
}

@Composable
private fun Modifier.glassPill(
    shape: Shape = RoundedCornerShape(14.dp),
    borderAlpha: Float = 0.22f,
    bgAlpha: Float = 0.14f
): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = bgAlpha))
    .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)

private fun storyFilterMatrix(filterName: String): ColorFilter? {
    val spec = PivoFilterLibrary.byName(filterName)
    if (spec.presetName == "Original" && filterName == "Original") return null
    return when (filterName) {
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
        else -> PivoFilterLibrary.toColorFilter(spec)
    }
}

private fun isVideoMediaUri(context: Context, uri: Uri): Boolean {
    val mime = context.contentResolver.getType(uri).orEmpty()
    if (mime.startsWith("video/")) return true
    val lower = uri.toString().lowercase(Locale.ROOT)
    return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp")
}

private fun isVideoUrl(url: String): Boolean {
    val lower = url.lowercase(Locale.ROOT)
    return lower.contains("/video/upload/") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mov") ||
        lower.endsWith(".webm") ||
        lower.endsWith(".mkv")
}

private fun sendStoryReplyToDm(
    firestore: FirebaseFirestore,
    currentUid: String,
    story: PivoStoryItem,
    replyText: String,
    onSent: (chatId: String) -> Unit,
    onError: (String) -> Unit
) {
    val cleanReply = replyText.trim()
    if (cleanReply.isBlank()) {
        onError("Pehle reply likho")
        return
    }
    if (currentUid.isBlank() || story.userId.isBlank() || currentUid == story.userId) {
        onError("Is story par DM reply nahi bhej sakte")
        return
    }

    val chatId = listOf(currentUid, story.userId).sorted().joinToString("_")
    val now = System.currentTimeMillis()
    val chatRef = firestore.collection("pivo_chats").document(chatId)
    val msgRef = chatRef.collection("messages").document()

    val chatMeta = hashMapOf(
        "chatId" to chatId,
        "participants" to listOf(currentUid, story.userId),
        "lastMessage" to "Replied to story: $cleanReply",
        "lastSenderId" to currentUid,
        "updatedAt" to now
    )

    val messageDoc = hashMapOf(
        "messageId" to msgRef.id,
        "senderId" to currentUid,
        "receiverId" to story.userId,
        "text" to cleanReply,
        "type" to "story_reply",
        "storyId" to story.storyId,
        "storyPreviewUrl" to story.mediaUrl.ifBlank { story.videoUri },
        "storyCaption" to story.caption,
        "createdAt" to now
    )

    firestore.runBatch { batch ->
        batch.set(chatRef, chatMeta, SetOptions.merge())
        batch.set(msgRef, messageDoc)
    }.addOnSuccessListener {
        onSent(chatId)
    }.addOnFailureListener { e ->
        onError(e.message ?: "DM mein reply nahi ja paya")
    }
}

@Composable
fun PivoStoryStudioScreen(
    username: String = "pivo_user",
    avatarUrl: String = "",
    onClose: () -> Unit,
    onStoryPublished: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val uploader = remember { CloudinaryUploader() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var selectedThemeIndex by remember { mutableIntStateOf(0) }
    var filterSpec by remember { mutableStateOf(PivoFilterLibrary.byName("Cyber Rose")) }
    var studioTab by remember { mutableStateOf("looks") }

    val transformState = remember { PivoCanvasTransformState() }
    var lockFrameCrop by remember { mutableStateOf(true) }
    var showCreatorStamp by remember { mutableStateOf(true) }

    var brushEnabled by remember { mutableStateOf(false) }
    var brushColor by remember { mutableStateOf(StoryBrushPalette.first()) }
    val strokes = remember { mutableStateListOf<PivoStoryStroke>() }
    var activeStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    var selectedTextColorIndex by remember { mutableIntStateOf(0) }
    var textSizeSp by remember { mutableFloatStateOf(22f) }
    var isSerifFont by remember { mutableStateOf(false) }
    var showTextEditor by remember { mutableStateOf(false) }
    var selectedPhotoDurationSec by remember { mutableIntStateOf(15) }

    var storyText by remember { mutableStateOf("") }
    var captionText by remember { mutableStateOf("") }
    var locationText by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMediaType by remember { mutableStateOf("image") }
    var isPublishing by remember { mutableStateOf(false) }

    var trackIndex by remember { mutableIntStateOf(0) }
    val activeTrack: StoryAudioItem = StoryAudioPresets[trackIndex % StoryAudioPresets.size]
    var isMusicPlaying by remember { mutableStateOf(false) }

    val activeTheme = PivoStoryThemes[selectedThemeIndex]
    val activeTextColor = StoryTextColors[selectedTextColorIndex]
    val activeColorFilter = remember(filterSpec) { PivoFilterLibrary.toColorFilter(filterSpec) }

    val mediaPlayer = remember { MediaPlayer() }

    LaunchedEffect(isMusicPlaying, activeTrack.id) {
        try {
            if (isMusicPlaying && activeTrack.previewUrl.isNotBlank()) {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.reset()
                mediaPlayer.setDataSource(activeTrack.previewUrl)
                mediaPlayer.setOnPreparedListener { mp ->
                    if (activeTrack.hookStartSec > 0) {
                        mp.seekTo(activeTrack.hookStartSec * 1000)
                    }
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
            runCatching {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            }
        }
    }

    val cameraUri = remember {
        val file = File(context.cacheDir, "pivo_story_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            selectedMediaType = if (isVideoMediaUri(context, uri)) "video" else "image"
            transformState.reset()
        }
    }

    val cameraCapture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedMediaUri = cameraUri
            selectedMediaType = "image"
            transformState.reset()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (!isPublishing) onClose() },
                    modifier = Modifier.size(38.dp).glassPill(CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }

                Text("PIVO Story Studio", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)

                Button(
                    enabled = !isPublishing,
                    onClick = {
                        val finalCaption = storyText.trim().ifBlank { captionText.trim() }
                        if (selectedMediaUri == null && finalCaption.isBlank()) {
                            Toast.makeText(context, "Photo/video chuno ya story text likho!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (currentUid.isBlank()) {
                            Toast.makeText(context, "User session nahi mila", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isPublishing = true
                        isMusicPlaying = false
                        scope.launch {
                            try {
                                val storyId = UUID.randomUUID().toString()
                                val now = System.currentTimeMillis()
                                val activeUri = selectedMediaUri
                                val isVid = activeUri != null && selectedMediaType == "video"

                                val uploadedUrl = if (activeUri != null) {
                                    uploader.uploadMedia(context = context, uri = activeUri, isVideo = isVid)
                                } else ""

                                val finalDurationSec = if (isVid) 60 else selectedPhotoDurationSec.coerceIn(15, 30)

                                val storyDoc = hashMapOf(
                                    "storyId" to storyId,
                                    "userId" to currentUid,
                                    "uid" to currentUid,
                                    "username" to username.ifBlank { "user" },
                                    "avatarUrl" to avatarUrl,
                                    "mediaUrl" to uploadedUrl,
                                    "imageUrl" to if (!isVid) uploadedUrl else "",
                                    "mediaType" to if (isVid) "video" else "image",
                                    "videoUri" to if (isVid) uploadedUrl else "",
                                    "durationSec" to finalDurationSec,
                                    "caption" to finalCaption,
                                    "text" to finalCaption,
                                    "location" to locationText.trim(),
                                    "filterName" to filterSpec.presetName,
                                    "scale" to transformState.scale,
                                    "rotation" to transformState.rotation,
                                    "frameLocked" to lockFrameCrop,
                                    "creatorStamp" to showCreatorStamp,
                                    "songTitle" to activeTrack.title,
                                    "songArtist" to activeTrack.artist,
                                    "songPreviewUrl" to activeTrack.previewUrl,
                                    "themeName" to activeTheme.name,
                                    "themeColors" to activeTheme.colors.map { it.value.toLong() },
                                    "accentColor" to activeTheme.accent.value.toLong(),
                                    "textColor" to activeTextColor.value.toLong(),
                                    "fontSizeSp" to textSizeSp,
                                    "isSerif" to isSerifFont,
                                    "createdAt" to now,
                                    "timestamp" to now,
                                    "expiresAt" to (now + 24L * 60L * 60L * 1000L)
                                )

                                firestore.collection("pivo_stories")
                                    .document(storyId)
                                    .set(storyDoc)
                                    .addOnSuccessListener {
                                        isPublishing = false
                                        Toast.makeText(context, "Story posted!", Toast.LENGTH_SHORT).show()
                                        onStoryPublished()
                                    }
                                    .addOnFailureListener { e ->
                                        isPublishing = false
                                        Toast.makeText(context, e.message ?: "Story post nahi ho payi", Toast.LENGTH_SHORT).show()
                                    }
                            } catch (e: Exception) {
                                isPublishing = false
                                Toast.makeText(context, e.message ?: "Cloudinary upload fail ho gaya", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = activeTheme.accent.copy(alpha = 0.88f)),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Share Story", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Studio Tabs: Looks | Tune | Brush
            Row(
                modifier = Modifier.fillMaxWidth().glassPill(CircleShape).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("looks" to "Looks (1000+)", "tune" to "Tune", "draw" to "Brush").forEach { (key, label) ->
                    val active = studioTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) activeTheme.accent.copy(alpha = 0.65f) else Color.Transparent)
                            .clickable {
                                studioTab = key
                                brushEnabled = key == "draw"
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (studioTab) {
                "looks" -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        item {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(activeTheme.accent.copy(alpha = 0.50f))
                                    .clickable { filterSpec = PivoFilterLibrary.randomCombo() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Casino, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("Mix", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        itemsIndexed(PivoFilterLibrary.presets) { _, (name, spec) ->
                            val isPicked = filterSpec.presetName == name
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isPicked) activeTheme.accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, if (isPicked) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f), CircleShape)
                                    .clickable { filterSpec = spec }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(name, color = TextPrimary, fontSize = 12.sp, fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
                "tune" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().glassPill(RoundedCornerShape(14.dp)).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StoryTuneSlider("Brightness", filterSpec.brightness, -60f..60f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", brightness = it)
                        }
                        StoryTuneSlider("Contrast", filterSpec.contrast, 0.6f..1.6f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", contrast = it)
                        }
                        StoryTuneSlider("Saturation", filterSpec.saturation, 0f..2f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", saturation = it)
                        }
                        StoryTuneSlider("Hue Shift", filterSpec.hueShiftDeg, -180f..180f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", hueShiftDeg = it)
                        }
                    }
                }
                "draw" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().glassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StoryBrushPalette.forEach { col ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(if (brushColor == col) 2.dp else 1.dp, Color.White, CircleShape)
                                        .clickable { brushColor = col }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Undo, contentDescription = "Undo", tint = TextPrimary)
                            }
                            Text(
                                "Clear",
                                color = Color(0xFFFCA5A5),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { strokes.clear() }.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }

            // Quick Vibe Chips (1-tap creative presets)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(QuickVibeChips) { _, vibe ->
                    Box(
                        modifier = Modifier
                            .glassPill(CircleShape, borderAlpha = 0.2f, bgAlpha = 0.1f)
                            .clickable {
                                storyText = vibe
                                showTextEditor = true
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(12.dp))
                            Text(vibe, color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Duration & Frame Lock Row
            Row(
                modifier = Modifier.fillMaxWidth().glassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(17.dp))
                    if (selectedMediaUri != null && selectedMediaType == "video") {
                        Text("Auto (Max 60s)", color = TextSecondary, fontSize = 12.sp)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PhotoDurationOptions.forEach { sec ->
                                val isSelected = selectedPhotoDurationSec == sec
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isSelected) activeTheme.accent.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.10f))
                                        .clickable { selectedPhotoDurationSec = sec }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("${sec}s", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (lockFrameCrop) activeTheme.accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f))
                            .clickable { lockFrameCrop = !lockFrameCrop }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Text(if (lockFrameCrop) "Frame Lock" else "Free", color = Color.White, fontSize = 10.5.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (showCreatorStamp) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f))
                            .clickable { showCreatorStamp = !showCreatorStamp }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Stamp", color = Color.White, fontSize = 10.5.sp)
                    }
                }
            }

            // Live Transformable + Brush Story Canvas (Anti-Crop Border + Stamp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(activeTheme.colors))
                    .border(
                        width = if (lockFrameCrop) 2.dp else 1.dp,
                        color = if (lockFrameCrop) activeTheme.accent.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .pointerInput(brushEnabled) {
                        if (brushEnabled) {
                            detectDragGestures(
                                onDragStart = { pt -> activeStrokePoints = listOf(pt) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activeStrokePoints = activeStrokePoints + change.position
                                },
                                onDragEnd = {
                                    if (activeStrokePoints.size > 1) {
                                        strokes.add(PivoStoryStroke(brushColor, 10f, activeStrokePoints))
                                    }
                                    activeStrokePoints = emptyList()
                                }
                            )
                        } else {
                            detectTransformGestures { _, pan, zoom, rotation ->
                                transformState.applyTransform(pan, zoom, rotation)
                            }
                        }
                    }
            ) {
                val mediaUri = selectedMediaUri
                if (mediaUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = transformState.scale
                                scaleY = transformState.scale
                                rotationZ = transformState.rotation
                                translationX = transformState.offset.x
                                translationY = transformState.offset.y
                            }
                    ) {
                        if (selectedMediaType == "video") {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        setVideoURI(mediaUri)
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            SubcomposeAsyncImage(
                                model = mediaUri,
                                contentDescription = "Story Preview",
                                contentScale = ContentScale.Crop,
                                colorFilter = activeColorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    if (filterSpec.tintColor != Color.Transparent) {
                        Box(modifier = Modifier.fillMaxSize().background(filterSpec.tintColor))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = filterSpec.vignetteAlpha))))
                    )
                }

                // Brush Strokes Layer
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val allStrokes = if (activeStrokePoints.size > 1) {
                        strokes + PivoStoryStroke(brushColor, 10f, activeStrokePoints)
                    } else strokes
                    allStrokes.forEach { stroke ->
                        if (stroke.points.size > 1) {
                            val path = Path().apply {
                                moveTo(stroke.points.first().x, stroke.points.first().y)
                                stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = stroke.color,
                                style = Stroke(width = stroke.strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                // Top Author Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .glassPill(CircleShape, borderAlpha = 0.20f, bgAlpha = 0.18f)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(22.dp).clip(CircleShape).background(activeTheme.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(username.take(1).uppercase(Locale.ROOT).ifBlank { "P" }, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("@${username.ifBlank { "user" }}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                // Centered Text
                if (storyText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp)
                            .glassPill(RoundedCornerShape(14.dp), borderAlpha = 0.22f, bgAlpha = 0.22f)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = storyText,
                            color = activeTextColor,
                            fontSize = textSizeSp.sp,
                            fontFamily = if (isSerifFont) FontFamily.Serif else FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Subtle Creator Stamp (Anti-crop attribution)
                if (showCreatorStamp) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PIVO • @${username.ifBlank { "user" }}",
                            color = Color.White.copy(alpha = 0.86f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Side Tools
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StoryGlassActionButton(Icons.Default.TextFields, "Text") { showTextEditor = !showTextEditor }
                    StoryGlassActionButton(Icons.Default.Brush, "Draw") {
                        brushEnabled = !brushEnabled
                        studioTab = if (brushEnabled) "draw" else "looks"
                    }
                    StoryGlassActionButton(Icons.Default.RestartAlt, "Reset") { transformState.reset() }
                    StoryGlassActionButton(Icons.Default.MusicNote, "Song") { trackIndex = (trackIndex + 1) % StoryAudioPresets.size }
                    StoryGlassActionButton(Icons.Default.Palette, "Theme") { selectedThemeIndex = (selectedThemeIndex + 1) % PivoStoryThemes.size }
                    StoryGlassActionButton(Icons.Default.PhotoLibrary, "Media") {
                        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }
                    StoryGlassActionButton(Icons.Default.CameraAlt, "Camera") { cameraCapture.launch(cameraUri) }
                }
            }

            if (showTextEditor) {
                OutlinedTextField(
                    value = storyText,
                    onValueChange = { storyText = it },
                    placeholder = { Text("Screen par dikhne wala text likho...", color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeTheme.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth().glassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        StoryTextColors.forEachIndexed { idx, col ->
                            val picked = idx == selectedTextColorIndex
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(if (picked) 2.dp else 1.dp, Color.White, CircleShape)
                                    .clickable { selectedTextColorIndex = idx }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.glassPill(RoundedCornerShape(8.dp)).clickable { isSerifFont = !isSerifFont }.padding(horizontal = 10.dp, vertical = 5.dp)) {
                            Text(if (isSerifFont) "Serif" else "Sans", color = TextPrimary, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier.glassPill(RoundedCornerShape(8.dp)).clickable {
                                textSizeSp = if (textSizeSp >= 30f) 18f else textSizeSp + 4f
                            }.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FormatSize, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${textSizeSp.toInt()}", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = captionText,
                onValueChange = { captionText = it },
                placeholder = { Text("Add a caption...", color = TextSecondary, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeTheme.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth().glassPill(RoundedCornerShape(14.dp)).clickable {
                    trackIndex = (trackIndex + 1) % StoryAudioPresets.size
                }.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(18.dp))
                    Text("${activeTrack.title} - ${activeTrack.artist}", color = TextPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { isMusicPlaying = !isMusicPlaying }, modifier = Modifier.size(30.dp)) {
                    Icon(if (isMusicPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause Song", tint = TextPrimary, modifier = Modifier.size(19.dp))
                }
            }

            OutlinedTextField(
                value = locationText,
                onValueChange = { locationText = it },
                placeholder = { Text("Add location (optional)", color = TextSecondary, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeTheme.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            if (selectedMediaUri != null) {
                Box(
                    modifier = Modifier.glassPill(RoundedCornerShape(10.dp)).clickable {
                        selectedMediaUri = null
                        selectedMediaType = "image"
                        transformState.reset()
                    }.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (selectedMediaType == "video") "Clear Video" else "Clear Photo",
                        color = Color(0xFFFCA5A5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryTuneSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextPrimary, fontSize = 11.5.sp)
            Text(String.format(Locale.US, "%.1f", value), color = accent, fontSize = 11.5.sp)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
        )
    }
}

@Composable
private fun StoryGlassActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.glassPill(RoundedCornerShape(12.dp), borderAlpha = 0.24f, bgAlpha = 0.18f).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(18.dp))
        Text(label, color = TextPrimary, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(UnstableApi::class)
@Composable
fun PivoStoryViewerScreen(
    stories: List<PivoStoryItem>,
    initialIndex: Int = 0,
    onClose: () -> Unit,
    onOpenChat: (chatId: String, peerUsername: String) -> Unit = { _, _ -> }
) {
    if (stories.isEmpty()) return

    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var currentIdx by remember { mutableIntStateOf(initialIndex.coerceIn(0, stories.size - 1)) }
    val item = stories[currentIdx]
    val isOwnStory = item.userId == currentUid && currentUid.isNotBlank()

    val resolvedVideoUrl = remember(item.storyId, item.videoUri, item.mediaUrl, item.mediaType) {
        when {
            item.videoUri.isNotBlank() -> item.videoUri
            item.mediaType == "video" && item.mediaUrl.isNotBlank() -> item.mediaUrl
            isVideoUrl(item.mediaUrl) -> item.mediaUrl
            else -> ""
        }
    }
    val isVideoStory = resolvedVideoUrl.isNotBlank()

    var isLiked by remember(item.storyId) { mutableStateOf(false) }
    var replyText by remember(item.storyId) { mutableStateOf("") }
    var progress by remember(item.storyId) { mutableFloatStateOf(0f) }
    var showMoreMenu by remember(item.storyId) { mutableStateOf(false) }
    var videoDurationMs by remember(item.storyId) { mutableIntStateOf(0) }
    var isVideoBuffering by remember(item.storyId) { mutableStateOf(true) }

    val storyPlayer = remember {
        PivoMediaEngine.createFastExoPlayer(context).apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true
        }
    }

    DisposableEffect(storyPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isVideoBuffering = (state == Player.STATE_BUFFERING || state == Player.STATE_IDLE)
                if (state == Player.STATE_READY) {
                    val dur = storyPlayer.duration
                    if (dur > 0L) videoDurationMs = dur.toInt()
                }
            }
        }
        storyPlayer.addListener(listener)
        onDispose {
            storyPlayer.removeListener(listener)
            storyPlayer.release()
        }
    }

    LaunchedEffect(currentIdx, stories.size) {
        if (isVideoStory) {
            isVideoBuffering = true
            storyPlayer.setMediaItem(PivoMediaEngine.buildMediaItem(resolvedVideoUrl))
            storyPlayer.prepare()
            storyPlayer.playWhenReady = true
        } else {
            storyPlayer.stop()
        }

        for (ahead in 1..2) {
            val nextIdx = currentIdx + ahead
            if (nextIdx in stories.indices) {
                val nextStory = stories[nextIdx]
                val nextVid = when {
                    nextStory.videoUri.isNotBlank() -> nextStory.videoUri
                    nextStory.mediaType == "video" && nextStory.mediaUrl.isNotBlank() -> nextStory.mediaUrl
                    isVideoUrl(nextStory.mediaUrl) -> nextStory.mediaUrl
                    else -> ""
                }
                if (nextVid.startsWith("http")) {
                    PivoMediaEngine.prefetchVideo(context, nextVid)
                } else if (nextStory.mediaUrl.startsWith("http")) {
                    PivoMediaEngine.prefetchImage(context, nextStory.mediaUrl)
                }
            }
        }
    }

    LaunchedEffect(showMoreMenu) {
        if (isVideoStory) storyPlayer.playWhenReady = !showMoreMenu
    }

    LaunchedEffect(currentIdx, stories.size, isVideoStory, showMoreMenu, videoDurationMs) {
        if (showMoreMenu) return@LaunchedEffect
        if (isVideoStory && videoDurationMs <= 0) return@LaunchedEffect

        val totalMs = if (isVideoStory) {
            videoDurationMs.toLong().coerceIn(1_000L, 60_000L)
        } else {
            (item.durationSec.coerceIn(15, 30) * 1000L)
        }

        val steps = 100
        val stepDelay = (totalMs / steps).coerceAtLeast(20L)
        val startStep = (progress * steps).toInt().coerceIn(0, steps)
        for (step in (startStep + 1)..steps) {
            delay(stepDelay)
            progress = step / steps.toFloat()
        }
        if (currentIdx < stories.size - 1) {
            progress = 0f
            currentIdx++
        } else {
            onClose()
        }
    }

    val bgBrush = remember(item.storyId, item.themeColors) {
        if (item.themeColors.size >= 2) Brush.verticalGradient(item.themeColors)
        else Brush.verticalGradient(listOf(Color(0xFF1A0B2E), Color(0xFF4C1D95), VoidBlack))
    }

    val timeLabel = remember(item.createdAt) {
        val diffHours = ((System.currentTimeMillis() - item.createdAt).coerceAtLeast(0L)) / 3_600_000L
        if (diffHours < 1L) "Just now" else "${diffHours}h ago"
    }

    Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
        Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
            if (isVideoStory) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                            player = storyPlayer
                        }
                    },
                    update = { pv -> if (pv.player !== storyPlayer) pv.player = storyPlayer },
                    modifier = Modifier.fillMaxSize()
                )
                if (isVideoBuffering) {
                    CircularProgressIndicator(
                        color = item.accentColor,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.align(Alignment.Center).size(34.dp)
                    )
                }
            } else if (item.mediaUrl.startsWith("http") || item.mediaUrl.startsWith("data:image")) {
                SubcomposeAsyncImage(
                    model = PivoMediaEngine.optimizeUrl(item.mediaUrl, isVideo = false),
                    imageLoader = PivoMediaEngine.getFastImageLoader(context),
                    contentDescription = item.caption,
                    contentScale = ContentScale.Crop,
                    colorFilter = storyFilterMatrix(item.filterName),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.65f)))
                )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier.weight(0.35f).fillMaxSize().clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        progress = 0f
                        if (currentIdx > 0) currentIdx--
                    }
                )
                Box(
                    modifier = Modifier.weight(0.65f).fillMaxSize().clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        progress = 0f
                        if (currentIdx < stories.size - 1) currentIdx++ else onClose()
                    }
                )
            }

            if (item.caption.isNotBlank()) {
                Box(
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp).glassPill(RoundedCornerShape(14.dp), borderAlpha = 0.22f, bgAlpha = 0.22f).padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = item.caption,
                        color = safeViewerColor(item.textColor),
                        fontSize = item.fontSizeSp.sp,
                        fontFamily = if (item.isSerif) FontFamily.Serif else FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Creator watermark in viewer
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 84.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PIVO • @${item.username}",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Top Progress + Author Header
            Column(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    stories.forEachIndexed { idx, _ ->
                        val barFill = when {
                            idx < currentIdx -> 1f
                            idx == currentIdx -> progress
                            else -> 0f
                        }
                        Box(modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.30f))) {
                            Box(modifier = Modifier.fillMaxWidth(barFill).height(3.dp).clip(CircleShape).background(Color.White))
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).border(2.dp, item.accentColor, CircleShape).background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.avatarUrl.startsWith("http") || item.avatarUrl.startsWith("data:image")) {
                                SubcomposeAsyncImage(
                                    model = PivoMediaEngine.optimizeUrl(item.avatarUrl, isVideo = false),
                                    imageLoader = PivoMediaEngine.getFastImageLoader(context),
                                    contentDescription = item.username,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(item.username.take(1).uppercase(Locale.ROOT).ifBlank { "P" }, color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column {
                            Text(if (isOwnStory) "Your story" else item.username, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(if (item.location.isNotBlank()) "$timeLabel • ${item.location}" else timeLabel, color = TextSecondary, fontSize = 11.5.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box {
                            IconButton(onClick = { showMoreMenu = true }, modifier = Modifier.size(34.dp).glassPill(CircleShape)) {
                                Icon(Icons.Default.MoreHoriz, contentDescription = "More", tint = TextPrimary, modifier = Modifier.size(18.dp))
                            }
                            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }, containerColor = Color(0xFF18181B)) {
                                if (isOwnStory && item.storyId.isNotBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Delete Story", color = Color(0xFFFCA5A5), fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            firestore.collection("pivo_stories").document(item.storyId).delete().addOnSuccessListener {
                                                Toast.makeText(context, "Story deleted!", Toast.LENGTH_SHORT).show()
                                                onClose()
                                            }
                                        }
                                    )
                                } else {
                                    DropdownMenuItem(text = { Text("Posted by @${item.username}", color = TextPrimary) }, onClick = { showMoreMenu = false })
                                }
                            }
                        }
                        IconButton(onClick = onClose, modifier = Modifier.size(34.dp).glassPill(CircleShape)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Bottom Glass Bar
            if (isOwnStory) {
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp).glassPill(CircleShape, borderAlpha = 0.22f, bgAlpha = 0.16f).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Story ${currentIdx + 1} of ${stories.size}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Delete Story",
                        color = Color(0xFFFCA5A5),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            if (item.storyId.isNotBlank()) {
                                firestore.collection("pivo_stories").document(item.storyId).delete().addOnSuccessListener {
                                    Toast.makeText(context, "Story deleted!", Toast.LENGTH_SHORT).show()
                                    onClose()
                                }
                            }
                        }
                    )
                }
            } else {
                Box(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp).glassPill(CircleShape, borderAlpha = 0.22f, bgAlpha = 0.16f).padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Reply to ${item.username}...", color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Story",
                            tint = if (isLiked) Color(0xFFEC4899) else TextPrimary,
                            modifier = Modifier.size(22.dp).clickable { isLiked = !isLiked }
                        )

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Reply",
                            tint = TextPrimary,
                            modifier = Modifier.size(21.dp).clickable {
                                val msg = replyText.trim()
                                if (msg.isNotEmpty()) {
                                    sendStoryReplyToDm(
                                        firestore = firestore,
                                        currentUid = currentUid,
                                        story = item,
                                        replyText = msg,
                                        onSent = { chatId ->
                                            replyText = ""
                                            Toast.makeText(context, "Reply sent to @${item.username}'s DM", Toast.LENGTH_SHORT).show()
                                            onClose()
                                            onOpenChat(chatId, item.username)
                                        },
                                        onError = { err ->
                                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                } else {
                                    Toast.makeText(context, "Pehle reply likho", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
