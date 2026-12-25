package com.pivo.app.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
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
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Undo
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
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
import kotlinx.coroutines.launch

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

private val BrushPalette = listOf(
    Color(0xFFEC4899),
    Color(0xFFA855F7),
    Color(0xFF38BDF8),
    Color(0xFFFACC15),
    Color.White
)

@Composable
private fun Modifier.storyGlassPill(
    shape: Shape = RoundedCornerShape(14.dp),
    borderAlpha: Float = 0.22f,
    bgAlpha: Float = 0.14f
): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = bgAlpha))
    .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)

private fun isStoryVideoUri(context: Context, uri: Uri): Boolean {
    val mime = context.contentResolver.getType(uri).orEmpty()
    if (mime.startsWith("video/")) return true
    val lower = uri.toString().lowercase(Locale.ROOT)
    return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp")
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
    var filterSpec by remember { mutableStateOf(PivoFilterLibrary.byName("Original")) }
    var studioTab by remember { mutableStateOf("looks") } // looks | tune | draw

    val transformState = remember { PivoCanvasTransformState() }
    var brushEnabled by remember { mutableStateOf(false) }
    var brushColor by remember { mutableStateOf(BrushPalette.first()) }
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
    val activeTrack = StoryAudioPresets[trackIndex % StoryAudioPresets.size]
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
                    if (activeTrack.hookStartSec > 0) mp.seekTo(activeTrack.hookStartSec * 1000)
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

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            selectedMediaType = if (isStoryVideoUri(context, uri)) "video" else "image"
            transformState.reset()
        }
    }

    val cameraCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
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
                    modifier = Modifier.size(38.dp).storyGlassPill(CircleShape)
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

                                val doc = hashMapOf(
                                    "storyId" to storyId,
                                    "userId" to currentUid,
                                    "uid" to currentUid,
                                    "username" to username.ifBlank { "user" },
                                    "avatarUrl" to avatarUrl,
                                    "mediaUrl" to uploadedUrl,
                                    "imageUrl" to if (!isVid) uploadedUrl else "",
                                    "mediaType" to if (isVid) "video" else "image",
                                    "videoUri" to if (isVid) uploadedUrl else "",
                                    "durationSec" to if (isVid) 60 else selectedPhotoDurationSec.coerceIn(15, 30),
                                    "caption" to finalCaption,
                                    "text" to finalCaption,
                                    "location" to locationText.trim(),
                                    "filterName" to filterSpec.presetName,
                                    "scale" to transformState.scale,
                                    "rotation" to transformState.rotation,
                                    "songTitle" to activeTrack.title,
                                    "songArtist" to activeTrack.artist,
                                    "songPreviewUrl" to activeTrack.previewUrl,
                                    "themeName" to activeTheme.name,
                                    "themeColors" to activeTheme.colors.map { it.value.toLong() },
                                    "accentColor" to activeTheme.accent.value.toLong(),
                                    "textColor" to activeTextColor.toArgb().toLong(),
                                    "fontSizeSp" to textSizeSp,
                                    "isSerif" to isSerifFont,
                                    "createdAt" to now,
                                    "timestamp" to now,
                                    "expiresAt" to (now + 24L * 60L * 60L * 1000L)
                                )
                                firestore.collection("pivo_stories").document(storyId).set(doc)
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
                                Toast.makeText(context, e.message ?: "Upload fail hua", Toast.LENGTH_SHORT).show()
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

            // Studio Mode Tabs: Looks | Tune | Draw
            Row(
                modifier = Modifier.fillMaxWidth().storyGlassPill(CircleShape).padding(3.dp),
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
                                    .background(activeTheme.accent.copy(alpha = 0.45f))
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
                            val picked = filterSpec.presetName == name
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (picked) activeTheme.accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, if (picked) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f), CircleShape)
                                    .clickable { filterSpec = spec }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(name, color = TextPrimary, fontSize = 12.sp, fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
                "tune" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().storyGlassPill(RoundedCornerShape(14.dp)).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TuneSliderRow("Brightness", filterSpec.brightness, -60f..60f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", brightness = it)
                        }
                        TuneSliderRow("Contrast", filterSpec.contrast, 0.6f..1.6f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", contrast = it)
                        }
                        TuneSliderRow("Saturation", filterSpec.saturation, 0f..2f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", saturation = it)
                        }
                        TuneSliderRow("Hue Shift", filterSpec.hueShiftDeg, -180f..180f, activeTheme.accent) {
                            filterSpec = filterSpec.copy(presetName = "Custom", hueShiftDeg = it)
                        }
                    }
                }
                "draw" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().storyGlassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrushPalette.forEach { col ->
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

            // Duration Row
            Row(
                modifier = Modifier.fillMaxWidth().storyGlassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(17.dp))
                    Text("Duration", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
                if (selectedMediaUri != null && selectedMediaType == "video") {
                    Text("Auto (Max 60s)", color = TextSecondary, fontSize = 12.sp)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PhotoDurationOptions.forEach { sec ->
                            val isSelected = selectedPhotoDurationSec == sec
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) activeTheme.accent.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.10f))
                                    .clickable { selectedPhotoDurationSec = sec }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("${sec}s", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Transformable + Brush Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(activeTheme.colors))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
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

                // Author Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .storyGlassPill(CircleShape, bgAlpha = 0.18f)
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
                            .storyGlassPill(RoundedCornerShape(14.dp), bgAlpha = 0.22f)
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

                // Side Tools
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StorySideBtn(Icons.Default.TextFields, "Text") { showTextEditor = !showTextEditor }
                    StorySideBtn(Icons.Default.Brush, "Draw") {
                        brushEnabled = !brushEnabled
                        studioTab = if (brushEnabled) "draw" else "looks"
                    }
                    StorySideBtn(Icons.Default.RestartAlt, "Reset") { transformState.reset() }
                    StorySideBtn(Icons.Default.MusicNote, "Song") { trackIndex = (trackIndex + 1) % StoryAudioPresets.size }
                    StorySideBtn(Icons.Default.Palette, "Theme") { selectedThemeIndex = (selectedThemeIndex + 1) % PivoStoryThemes.size }
                    StorySideBtn(Icons.Default.PhotoLibrary, "Media") {
                        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }
                    StorySideBtn(Icons.Default.CameraAlt, "Camera") { cameraCapture.launch(cameraUri) }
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
                    modifier = Modifier.fillMaxWidth().storyGlassPill(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        StoryTextColors.forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(if (idx == selectedTextColorIndex) 2.dp else 1.dp, Color.White, CircleShape)
                                    .clickable { selectedTextColorIndex = idx }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.storyGlassPill(RoundedCornerShape(8.dp)).clickable { isSerifFont = !isSerifFont }.padding(horizontal = 10.dp, vertical = 5.dp)) {
                            Text(if (isSerifFont) "Serif" else "Sans", color = TextPrimary, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier.storyGlassPill(RoundedCornerShape(8.dp)).clickable {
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
                modifier = Modifier.fillMaxWidth().storyGlassPill(RoundedCornerShape(14.dp)).clickable {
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
                    Text(
                        "${activeTrack.title} - ${activeTrack.artist}",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { isMusicPlaying = !isMusicPlaying }, modifier = Modifier.size(30.dp)) {
                    Icon(if (isMusicPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause", tint = TextPrimary, modifier = Modifier.size(19.dp))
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
        }
    }
}

@Composable
private fun TuneSliderRow(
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
private fun StorySideBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.storyGlassPill(RoundedCornerShape(12.dp), bgAlpha = 0.18f).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(18.dp))
        Text(label, color = TextPrimary, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
    }
}
