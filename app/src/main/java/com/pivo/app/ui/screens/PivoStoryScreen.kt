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
        val raw = color.value
        val csIndex = (raw and 0x3FL).toInt()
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
                                    // FIXED: Use Compose ULong packing instead of signed toArgb().toLong()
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

            // ... (baaki PivoStoryStudioScreen ka UI bilkul same) ...
        }
    }
}
