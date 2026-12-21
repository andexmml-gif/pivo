package com.pivo.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.remote.PivoMediaEngine
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private val NeonPurpleAccent = Color(0xFFB026FF)

@Immutable
data class ChatBackgroundConfig(
    val themeId: String = "cyber_void",
    val solidColor: Color = VoidBlack,
    val gradientColors: List<Color> = emptyList(),
    val accentColor: Color = NeonPurpleAccent,
    val mineBubbleStart: Color = Color(0xFF7E1FFF),
    val mineBubbleEnd: Color = NeonPurpleAccent,
    val peerBubbleStart: Color = Color(0xFF1A1229),
    val peerBubbleEnd: Color = Color(0xFF110B1C),
    val wallpaperImageUrl: String = "",
    val dimOverlayAlpha: Float = 0.35f
)

private val KhatarnakChatThemes: List<Pair<String, ChatBackgroundConfig>> = listOf(
    "Cyber Void" to ChatBackgroundConfig(
        themeId = "cyber_void",
        solidColor = VoidBlack,
        gradientColors = listOf(Color(0xFF140724), VoidBlack, Color(0xFF040307)),
        accentColor = NeonPurpleAccent,
        mineBubbleStart = Color(0xFF7E1FFF),
        mineBubbleEnd = NeonPurpleAccent,
        peerBubbleStart = Color(0xFF1A1229),
        peerBubbleEnd = Color(0xFF110B1C)
    ),
    "Hyper Plasma" to ChatBackgroundConfig(
        themeId = "hyper_plasma",
        solidColor = Color(0xFF05040C),
        gradientColors = listOf(Color(0xFF240642), Color(0xFF100421), Color(0xFF05030A)),
        accentColor = Color(0xFFE040FB),
        mineBubbleStart = Color(0xFF9C27B0),
        mineBubbleEnd = Color(0xFFFF2A85),
        peerBubbleStart = Color(0xFF210B36),
        peerBubbleEnd = Color(0xFF12051E)
    ),
    "Inferno Core" to ChatBackgroundConfig(
        themeId = "inferno_core",
        solidColor = Color(0xFF090204),
        gradientColors = listOf(Color(0xFF3B0511), Color(0xFF160307), Color(0xFF060102)),
        accentColor = Color(0xFFFF1744),
        mineBubbleStart = Color(0xFFD50000),
        mineBubbleEnd = Color(0xFFFF5252),
        peerBubbleStart = Color(0xFF2E0911),
        peerBubbleEnd = Color(0xFF180408)
    ),
    "Acid Volt" to ChatBackgroundConfig(
        themeId = "acid_volt",
        solidColor = Color(0xFF040A05),
        gradientColors = listOf(Color(0xFF0D3316), Color(0xFF061509), Color(0xFF030704)),
        accentColor = Color(0xFF00E676),
        mineBubbleStart = Color(0xFF00A152),
        mineBubbleEnd = Color(0xFF00E676),
        peerBubbleStart = Color(0xFF0E2914),
        peerBubbleEnd = Color(0xFF07160B)
    ),
    "Cyber Cyan" to ChatBackgroundConfig(
        themeId = "cyber_cyan",
        solidColor = Color(0xFF030912),
        gradientColors = listOf(Color(0xFF062742), Color(0xFF041221), Color(0xFF02070D)),
        accentColor = Color(0xFF00E5FF),
        mineBubbleStart = Color(0xFF0091EA),
        mineBubbleEnd = Color(0xFF00E5FF),
        peerBubbleStart = Color(0xFF0A2238),
        peerBubbleEnd = Color(0xFF05121F)
    ),
    "Supernova Gold" to ChatBackgroundConfig(
        themeId = "supernova_gold",
        solidColor = Color(0xFF0B0601),
        gradientColors = listOf(Color(0xFF3D2103), Color(0xFF1A0D02), Color(0xFF080401)),
        accentColor = Color(0xFFFFAB00),
        mineBubbleStart = Color(0xFFFF6D00),
        mineBubbleEnd = Color(0xFFFFC400),
        peerBubbleStart = Color(0xFF2E1B07),
        peerBubbleEnd = Color(0xFF180D03)
    ),
    "Phantom Rose" to ChatBackgroundConfig(
        themeId = "phantom_rose",
        solidColor = Color(0xFF0C030A),
        gradientColors = listOf(Color(0xFF38072A), Color(0xFF170312), Color(0xFF080206)),
        accentColor = Color(0xFFFF4081),
        mineBubbleStart = Color(0xFFC51162),
        mineBubbleEnd = Color(0xFFFF4081),
        peerBubbleStart = Color(0xFF2B0A21),
        peerBubbleEnd = Color(0xFF170412)
    ),
    "Midnight Slate" to ChatBackgroundConfig(
        themeId = "midnight_slate",
        solidColor = Color(0xFF0F172A),
        gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
        accentColor = Color(0xFF38BDF8),
        mineBubbleStart = Color(0xFF0284C7),
        mineBubbleEnd = Color(0xFF2563EB),
        peerBubbleStart = Color(0xFF1E293B),
        peerBubbleEnd = Color(0xFF131C2B)
    ),
    "Emerald Night" to ChatBackgroundConfig(
        themeId = "emerald_night",
        solidColor = Color(0xFF06201B),
        gradientColors = listOf(Color(0xFF06201B), Color(0xFF0B2E26)),
        accentColor = Color(0xFF10B981),
        mineBubbleStart = Color(0xFF059669),
        mineBubbleEnd = Color(0xFF0D9488),
        peerBubbleStart = Color(0xFF0E2B24),
        peerBubbleEnd = Color(0xFF081A16)
    ),
    "Velvet Dusk" to ChatBackgroundConfig(
        themeId = "velvet_dusk",
        solidColor = Color(0xFF1E132B),
        gradientColors = listOf(Color(0xFF1E132B), Color(0xFF2D1B42)),
        accentColor = Color(0xFFE879F9),
        mineBubbleStart = Color(0xFFC026D3),
        mineBubbleEnd = Color(0xFF9333EA),
        peerBubbleStart = Color(0xFF2D1B42),
        peerBubbleEnd = Color(0xFF1A1026)
    )
)

private fun buildConfigFromThemeAndWallpaper(
    themeId: String?,
    wallpaperUrl: String?,
    dimOverlayAlpha: Float?,
    fallback: ChatBackgroundConfig
): ChatBackgroundConfig {
    val base = KhatarnakChatThemes.firstOrNull { it.second.themeId == themeId }?.second ?: fallback
    val safeDim = (dimOverlayAlpha ?: base.dimOverlayAlpha).coerceIn(0.05f, 0.85f)
    return base.copy(
        wallpaperImageUrl = wallpaperUrl.orEmpty(),
        dimOverlayAlpha = safeDim
    )
}

private fun resolveSavedChatTheme(
    context: Context,
    chatId: String,
    fallback: ChatBackgroundConfig
): ChatBackgroundConfig {
    val prefs = context.getSharedPreferences("pivo_chat_themes", Context.MODE_PRIVATE)
    val savedId = prefs.getString("theme_$chatId", null)
        ?: prefs.getString("default_theme", null)
    val savedWallpaper = prefs.getString("wallpaper_$chatId", null)
        ?: prefs.getString("default_wallpaper", "")
        ?: ""
    val savedDim = prefs.getFloat("dim_$chatId", prefs.getFloat("default_dim", 0.35f))
    return buildConfigFromThemeAndWallpaper(
        themeId = savedId,
        wallpaperUrl = savedWallpaper,
        dimOverlayAlpha = savedDim,
        fallback = fallback
    )
}

private fun persistChatTheme(
    context: Context,
    chatId: String,
    config: ChatBackgroundConfig
) {
    val prefs = context.getSharedPreferences("pivo_chat_themes", Context.MODE_PRIVATE)
    prefs.edit()
        .putString("theme_$chatId", config.themeId)
        .putString("default_theme", config.themeId)
        .putString("wallpaper_$chatId", config.wallpaperImageUrl)
        .putString("default_wallpaper", config.wallpaperImageUrl)
        .putFloat("dim_$chatId", config.dimOverlayAlpha)
        .putFloat("default_dim", config.dimOverlayAlpha)
        .apply()
}

private fun syncChatThemeToFirestore(
    firestore: FirebaseFirestore,
    chatId: String,
    config: ChatBackgroundConfig,
    onError: ((String) -> Unit)? = null
) {
    if (chatId.isBlank()) return
    val payload = mapOf(
        "chatTheme" to mapOf(
            "themeId" to config.themeId,
            "wallpaperImageUrl" to config.wallpaperImageUrl,
            "dimOverlayAlpha" to config.dimOverlayAlpha,
            "updatedAt" to System.currentTimeMillis()
        )
    )
    firestore.collection("pivo_chats")
        .document(chatId)
        .set(payload, SetOptions.merge())
        .addOnFailureListener { e ->
            onError?.invoke(e.message ?: "Cloud sync failed")
        }
}

private fun hasAccountDp(avatarUrl: String?): Boolean {
    val v = avatarUrl?.trim().orEmpty()
    if (v.isBlank() || v.equals("null", ignoreCase = true) || v.equals("none", ignoreCase = true)) {
        return false
    }
    return v.startsWith("http://") ||
        v.startsWith("https://") ||
        v.startsWith("data:image") ||
        v.length > 40
}

private fun buildReelThumbFallback(rawThumb: String, videoUrl: String): String {
    val cleanThumb = rawThumb.trim()
    if (cleanThumb.startsWith("http") || cleanThumb.startsWith("data:image")) {
        return PivoMediaEngine.optimizeUrl(cleanThumb, isVideo = false)
    }
    val cleanVideo = videoUrl.trim()
    if (cleanVideo.contains("/video/upload/")) {
        val poster = cleanVideo
            .replace("/video/upload/", "/video/upload/so_1,w_480,c_scale/")
            .substringBeforeLast(".") + ".jpg"
        return poster
    }
    return ""
}

@Composable
fun ChatScreen(
    repository: PivoRepository,
    chatId: String = "chat_1",
    peerUsername: String = "pivo_user",
    backgroundConfig: ChatBackgroundConfig = ChatBackgroundConfig(),
    onBackClick: () -> Unit = {},
    onOpenPeerProfile: ((peerUid: String) -> Unit)? = null,
    onOpenReel: (reelId: String, videoUrl: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val messagesFlow = remember(chatId) {
        repository.getChatMessagesFlow(chatId).catch { emit(ArrayList()) }
    }
    val rawMessages: ArrayList<HashMap<String, Any>> by messagesFlow.collectAsState(initial = ArrayList())

    val visibleMessages = remember(rawMessages, currentUid) {
        rawMessages.filter { msgMap ->
            val deletedForList = msgMap["deletedFor"] as? List<*>
            deletedForList == null || !deletedForList.contains(currentUid)
        }
    }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val accountsWithDp = remember(allUsers, currentUid) {
        allUsers.filter { user ->
            user.uid.isNotBlank() && user.uid != currentUid && hasAccountDp(user.avatarUrl)
        }
    }

    val peerUid = remember(chatId, currentUid) {
        chatId.removePrefix("preview_").split("_").firstOrNull { it.isNotBlank() && it != currentUid }.orEmpty()
    }
    val peerUser = remember(allUsers, peerUid, peerUsername) {
        allUsers.find { it.uid == peerUid }
            ?: allUsers.find {
                it.username.equals(peerUsername, ignoreCase = true) ||
                    it.fullName.equals(peerUsername, ignoreCase = true)
            }
    }
    val resolvedPeerUid = peerUser?.uid ?: peerUid
    val displayPeerName = peerUser?.fullName?.ifBlank { peerUser.username }
        ?: peerUser?.username?.ifBlank { peerUsername }
        ?: peerUsername.ifBlank { "pivo_user" }
    val displayPeerHandle = peerUser?.username?.ifBlank { peerUsername } ?: peerUsername
    val peerAvatarUrl = peerUser?.avatarUrl.orEmpty()
    val peerBio = peerUser?.bio.orEmpty()

    var activeBgConfig by remember(chatId, backgroundConfig) {
        mutableStateOf(resolveSavedChatTheme(context, chatId, backgroundConfig))
    }

    fun applyThemeEverywhere(updated: ChatBackgroundConfig, showCloudToast: Boolean = false) {
        activeBgConfig = updated
        persistChatTheme(context, chatId, updated)
        syncChatThemeToFirestore(
            firestore = firestore,
            chatId = chatId,
            config = updated,
            onError = { errMsg ->
                Toast.makeText(context, "Saved locally ($errMsg)", Toast.LENGTH_SHORT).show()
            }
        )
        if (showCloudToast) {
            Toast.makeText(context, "Synced across devices!", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(chatId) {
        if (chatId.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_chats")
            .document(chatId)
            .addSnapshotListener { doc, _ ->
                val themeMap = doc?.get("chatTheme") as? Map<*, *> ?: return@addSnapshotListener
                val remoteThemeId = themeMap["themeId"]?.toString()
                val remoteWallpaper = themeMap["wallpaperImageUrl"]?.toString().orEmpty()
                val remoteDim = (themeMap["dimOverlayAlpha"] as? Number)?.toFloat()
                if (!remoteThemeId.isNullOrBlank() || remoteWallpaper.isNotBlank() || remoteDim != null) {
                    val synced = buildConfigFromThemeAndWallpaper(
                        themeId = remoteThemeId,
                        wallpaperUrl = remoteWallpaper,
                        dimOverlayAlpha = remoteDim,
                        fallback = backgroundConfig
                    )
                    activeBgConfig = synced
                    persistChatTheme(context, chatId, synced)
                }
            }
        onDispose { sub.remove() }
    }

    var showBgCustomizerDialog by remember { mutableStateOf(false) }
    var showStickersDialog by remember { mutableStateOf(false) }
    var showPeerProfileCard by remember { mutableStateOf(false) }
    var actionMenuMessageId by remember { mutableStateOf<String?>(null) }
    var fullScreenPhotoUrl by remember { mutableStateOf<String?>(null) }
    var isUploadingMedia by remember { mutableStateOf(false) }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isUploadingMedia = true
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    compressImageToJpegBytes(context, uri, null, maxDim = 640, quality = 62)
                }
                if (bytes != null && bytes.isNotEmpty()) {
                    val dataUri = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                    val updated = activeBgConfig.copy(wallpaperImageUrl = dataUri)
                    applyThemeEverywhere(updated, showCloudToast = true)
                } else {
                    Toast.makeText(context, "Could not load photo", Toast.LENGTH_SHORT).show()
                }
                isUploadingMedia = false
            }
        }
    }

    LaunchedEffect(chatId, currentUid, visibleMessages.size) {
        if (chatId.isNotBlank() && currentUid.isNotBlank()) {
            runCatching {
                firestore.collection("pivo_chats").document(chatId)
                    .set(mapOf("unreadCount_$currentUid" to 0), SetOptions.merge())
            }
        }
    }

    var peerNoteBanner by remember { mutableStateOf("") }
    DisposableEffect(resolvedPeerUid) {
        if (resolvedPeerUid.isBlank()) return@DisposableEffect onDispose {}
        val cutoff24h = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        val sub = firestore.collection("pivo_notes").document(resolvedPeerUid)
            .addSnapshotListener { doc, _ ->
                val createdAt = (doc?.get("createdAt") as? Number)?.toLong() ?: 0L
                if (doc != null && doc.exists() && createdAt >= cutoff24h) {
                    val noteTxt = doc.get("text")?.toString()?.trim().orEmpty()
                    val songTxt = doc.get("songTitle")?.toString()?.trim().orEmpty()
                    peerNoteBanner = when {
                        noteTxt.isNotBlank() && songTxt.isNotBlank() -> "$noteTxt • ♫ $songTxt"
                        songTxt.isNotBlank() -> "♫ $songTxt"
                        else -> noteTxt
                    }
                } else {
                    peerNoteBanner = ""
                }
            }
        onDispose { sub.remove() }
    }

    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var voicePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopCurrentVoicePlayback() {
        try {
            voicePlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {
        }
        voicePlayer = null
        playingMsgId = null
    }

    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeRecordingFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingSeconds = 0
            while (isRecordingVoice) {
                delay(1000L)
                recordingSeconds += 1
            }
        }
    }

    var messageInput by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    LaunchedEffect(messageInput, chatId, currentUid) {
        if (chatId.isBlank() || currentUid.isBlank()) return@LaunchedEffect
        val chatRef = firestore.collection("pivo_chats").document(chatId)
        val hasText = messageInput.isNotBlank()
        if (hasText) {
            val participants = listOf(currentUid, resolvedPeerUid).filter { it.isNotBlank() }.distinct()
            runCatching {
                chatRef.set(
                    mapOf(
                        "chatId" to chatId,
                        "participants" to participants,
                        "typingBy" to mapOf(currentUid to true),
                        "typingUserId" to currentUid,
                        "isTyping" to true
                    ),
                    SetOptions.merge()
                )
            }
            delay(2500L)
            runCatching {
                chatRef.set(
                    mapOf(
                        "typingBy" to mapOf(currentUid to false),
                        "isTyping" to false
                    ),
                    SetOptions.merge()
                )
            }
        } else {
            runCatching {
                chatRef.set(
                    mapOf(
                        "typingBy" to mapOf(currentUid to false),
                        "isTyping" to false
                    ),
                    SetOptions.merge()
                )
            }
        }
    }

    DisposableEffect(chatId, currentUid) {
        onDispose {
            stopCurrentVoicePlayback()
            try {
                activeRecorder?.stop()
                activeRecorder?.release()
            } catch (_: Exception) {
            }
            if (chatId.isNotBlank() && currentUid.isNotBlank()) {
                firestore.collection("pivo_chats").document(chatId)
                    .set(
                        mapOf(
                            "typingBy" to mapOf(currentUid to false),
                            "isTyping" to false
                        ),
                        SetOptions.merge()
                    )
            }
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.size - 1)
        }
    }

    suspend fun syncThreadMetadataOnSend(summaryText: String, msgType: String, now: Long) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        val chatRef = firestore.collection("pivo_chats").document(chatId)
        val participants = listOf(currentUid, resolvedPeerUid).filter { it.isNotBlank() }.distinct()

        val meta = HashMap<String, Any>()
        meta["chatId"] = chatId
        meta["participants"] = participants
        meta["lastMessage"] = summaryText
        meta["lastMessageType"] = msgType
        meta["lastSenderId"] = currentUid
        meta["updatedAt"] = now
        meta["lastMessageTime"] = now
        meta["unreadCount_$currentUid"] = 0
        meta["typingBy"] = mapOf(currentUid to false)
        meta["isTyping"] = false
        if (resolvedPeerUid.isNotBlank() && resolvedPeerUid != currentUid) {
            meta["unreadCount_$resolvedPeerUid"] = FieldValue.increment(1L)
        }
        chatRef.set(meta, SetOptions.merge()).await()
    }

    suspend fun pushStructuredMessage(
        text: String,
        type: String,
        mediaUrl: String,
        fileName: String,
        durationSec: Int
    ) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        val now = System.currentTimeMillis()
        val chatRef = firestore.collection("pivo_chats").document(chatId)
        val msgRef = chatRef.collection("messages").document()

        val payload = HashMap<String, Any>()
        payload["messageId"] = msgRef.id
        payload["senderId"] = currentUid
        payload["text"] = text
        payload["type"] = type
        payload["mediaUrl"] = mediaUrl
        payload["fileName"] = fileName
        payload["durationSec"] = durationSec
        payload["timestamp"] = now
        msgRef.set(payload).await()

        val summaryText = when (type) {
            "image" -> "📷 Photo"
            "voice" -> "🎤 Voice message (${durationSec}s)"
            else -> text
        }
        syncThreadMetadataOnSend(summaryText = summaryText, msgType = type, now = now)
    }

    fun sendTextNow(rawText: String) {
        val trimmed: String = rawText.trim()
        if (trimmed.isNotEmpty() && !isSending) {
            isSending = true
            messageInput = ""
            scope.launch {
                val now = System.currentTimeMillis()
                val res = repository.sendChatMessage(
                    chatId = chatId,
                    peerUid = resolvedPeerUid,
                    text = trimmed
                )
                if (res.isSuccess) {
                    runCatching {
                        syncThreadMetadataOnSend(summaryText = trimmed, msgType = "text", now = now)
                    }
                } else {
                    runCatching {
                        pushStructuredMessage(
                            text = trimmed,
                            type = "text",
                            mediaUrl = "",
                            fileName = "",
                            durationSec = 0
                        )
                    }.onFailure { err ->
                        Toast.makeText(
                            context,
                            err.message ?: "Failed to send message",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                isSending = false
            }
        }
    }

    fun sendCompressedPhoto(sourceUri: Uri?, sourceBitmap: Bitmap?, displayFileName: String) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        isUploadingMedia = true
        scope.launch {
            try {
                val compressedBytes = withContext(Dispatchers.IO) {
                    compressImageToJpegBytes(context, sourceUri, sourceBitmap)
                }
                if (compressedBytes == null || compressedBytes.isEmpty()) {
                    throw IllegalStateException("Could not process photo")
                }

                val b64 = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
                val dataUri = "data:image/jpeg;base64,$b64"

                pushStructuredMessage(
                    text = "",
                    type = "image",
                    mediaUrl = dataUri,
                    fileName = displayFileName,
                    durationSec = 0
                )
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Photo send failed", Toast.LENGTH_SHORT).show()
            } finally {
                isUploadingMedia = false
            }
        }
    }

    fun startVoiceRecording() {
        stopCurrentVoicePlayback()
        try {
            val outDir = File(context.cacheDir, "pivo_voice")
            if (!outDir.exists()) outDir.mkdirs()
            val outFile = File(outDir, "VOICE_${System.currentTimeMillis()}.m4a")

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(32000)
            recorder.setAudioSamplingRate(16000)
            recorder.setOutputFile(outFile.absolutePath)
            recorder.prepare()
            recorder.start()

            activeRecorder = recorder
            activeRecordingFile = outFile
            isRecordingVoice = true
        } catch (e: Exception) {
            isRecordingVoice = false
            Toast.makeText(context, "Mic unavailable: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelVoiceRecording() {
        try {
            activeRecorder?.stop()
            activeRecorder?.release()
        } catch (_: Exception) {
        }
        activeRecorder = null
        activeRecordingFile?.delete()
        activeRecordingFile = null
        isRecordingVoice = false
    }

    fun finishAndSendVoiceRecording() {
        val recordedFile = activeRecordingFile
        val duration = recordingSeconds.coerceAtLeast(1)
        try {
            activeRecorder?.stop()
            activeRecorder?.release()
        } catch (_: Exception) {
        }
        activeRecorder = null
        activeRecordingFile = null
        isRecordingVoice = false

        if (recordedFile == null || !recordedFile.exists() || recordedFile.length() == 0L) {
            Toast.makeText(context, "Voice message too short", Toast.LENGTH_SHORT).show()
            return
        }

        isUploadingMedia = true
        scope.launch {
            try {
                val audioBytes = withContext(Dispatchers.IO) { recordedFile.readBytes() }
                if (audioBytes.size > 650_000) {
                    throw IllegalStateException("Keep voice note under 45 seconds")
                }
                val b64 = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
                val audioDataUri = "data:audio/mp4;base64,$b64"

                pushStructuredMessage(
                    text = "",
                    type = "voice",
                    mediaUrl = audioDataUri,
                    fileName = recordedFile.name,
                    durationSec = duration
                )
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Voice send failed", Toast.LENGTH_SHORT).show()
            } finally {
                isUploadingMedia = false
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            startVoiceRecording()
        } else {
            Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleMessageReaction(messageDocId: String, currentReactions: Map<String, String>, emoji: String) {
        if (currentUid.isBlank() || chatId.isBlank() || messageDocId.isBlank()) return
        actionMenuMessageId = null
        scope.launch {
            try {
                val msgRef = firestore.collection("pivo_chats")
                    .document(chatId)
                    .collection("messages")
                    .document(messageDocId)

                val existingEmoji = currentReactions[currentUid]
                if (existingEmoji == emoji) {
                    msgRef.update("reactions.$currentUid", FieldValue.delete()).await()
                } else {
                    msgRef.update("reactions.$currentUid", emoji).await()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun deleteChatMessage(messageDocId: String, msgTimestamp: Long, forEveryone: Boolean) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        actionMenuMessageId = null
        if (playingMsgId == messageDocId) {
            stopCurrentVoicePlayback()
        }
        scope.launch {
            try {
                val messagesCol = firestore.collection("pivo_chats")
                    .document(chatId)
                    .collection("messages")

                var targetDocId = messageDocId
                val directSnap = messagesCol.document(messageDocId).get().await()
                if (!directSnap.exists() && msgTimestamp > 0L) {
                    val querySnap = messagesCol.whereEqualTo("timestamp", msgTimestamp).get().await()
                    targetDocId = querySnap.documents.firstOrNull()?.id.orEmpty()
                }

                if (targetDocId.isNotBlank()) {
                    if (forEveryone) {
                        messagesCol.document(targetDocId).delete().await()
                        Toast.makeText(context, "Message deleted", Toast.LENGTH_SHORT).show()
                    } else {
                        messagesCol.document(targetDocId)
                            .update("deletedFor", FieldValue.arrayUnion(currentUid))
                            .await()
                        Toast.makeText(context, "Deleted for you", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Could not delete message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val pickedName = uri.lastPathSegment?.substringAfterLast('/') ?: "IMG_${System.currentTimeMillis()}.JPG"
            sendCompressedPhoto(sourceUri = uri, sourceBitmap = null, displayFileName = pickedName)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val photoName = "CAM_${System.currentTimeMillis()}.JPG"
            sendCompressedPhoto(sourceUri = null, sourceBitmap = bitmap, displayFileName = photoName)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            try {
                cameraLauncher.launch(null)
            } catch (_: Exception) {
                Toast.makeText(context, "Camera unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCameraSafely() {
        val hasCameraPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCameraPerm) {
            try {
                cameraLauncher.launch(null)
            } catch (_: Exception) {
                Toast.makeText(context, "Camera unavailable on this device", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        CustomizableChatBackgroundLayer(config = activeBgConfig)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            ChatTopCapsuleHeader(
                peerName = displayPeerName,
                avatarUrl = peerAvatarUrl,
                accentColor = activeBgConfig.accentColor,
                isActiveNow = true,
                onBackClick = onBackClick,
                onProfileClick = {
                    if (onOpenPeerProfile != null && resolvedPeerUid.isNotBlank()) {
                        onOpenPeerProfile(resolvedPeerUid)
                    } else {
                        showPeerProfileCard = true
                    }
                },
                onInfoClick = { showBgCustomizerDialog = true }
            )

            PivoDpAccountsRow(
                usersWithDp = accountsWithDp,
                accentColor = activeBgConfig.accentColor,
                onUserClick = { clickedUser ->
                    if (onOpenPeerProfile != null && clickedUser.uid.isNotBlank()) {
                        onOpenPeerProfile(clickedUser.uid)
                    }
                }
            )

            AnimatedVisibility(visible = isUploadingMedia) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = activeBgConfig.accentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Syncing chat canvas...",
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (actionMenuMessageId != null) actionMenuMessageId = null
                    },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (peerNoteBanner.isNotBlank()) {
                    item(key = "peer_note_banner") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(activeBgConfig.peerBubbleStart.copy(alpha = 0.88f))
                                    .border(
                                        width = 1.dp,
                                        color = activeBgConfig.accentColor.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(activeBgConfig.accentColor.copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "♫",
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${displayPeerName.substringBefore(" ")}'s note:",
                                        color = TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = peerNoteBanner,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (visibleMessages.isEmpty()) {
                    item(key = "empty_msg_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No messages yet. Say hi!",
                                color = TextSecondary,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = visibleMessages,
                        key = { index, msgMap ->
                            msgMap["messageId"]?.toString()
                                ?: msgMap["id"]?.toString()
                                ?: "${index}_${msgMap.hashCode()}"
                        }
                    ) { index, msgMap ->
                        val senderId = msgMap["senderId"]?.toString()
                            ?: msgMap["senderUid"]?.toString()
                            ?: msgMap["from"]?.toString()
                            .orEmpty()
                        val isMine = senderId == currentUid

                        val text = msgMap["text"]?.toString()
                            ?: msgMap["message"]?.toString()
                            ?: msgMap["content"]?.toString()
                            .orEmpty()
                        val msgType = msgMap["type"]?.toString().orEmpty().ifBlank { "text" }
                        val mediaUrl = (msgMap["mediaUrl"]?.toString()
                            ?: msgMap["videoUrl"]?.toString()
                            .orEmpty()).trim()
                        val thumbnailUrl = msgMap["thumbnailUrl"]?.toString().orEmpty()
                        val reelId = msgMap["reelId"]?.toString().orEmpty()
                        val reelAuthor = msgMap["reelAuthor"]?.toString().orEmpty()
                        val reelCaption = (msgMap["reelCaption"]?.toString()
                            ?: text).orEmpty()
                        val fileName = msgMap["fileName"]?.toString().orEmpty()
                        val durationSec = (msgMap["durationSec"] as? Number)?.toInt() ?: 0
                        val timestamp = extractMessageTimestamp(msgMap)
                        val msgId = msgMap["messageId"]?.toString()
                            ?: msgMap["id"]?.toString()
                            ?: index.toString()

                        val reactionsMap = extractReactionsMap(msgMap)

                        val currentDayKey = getDayIdentifier(timestamp)
                        val prevTimestamp = if (index > 0) extractMessageTimestamp(visibleMessages[index - 1]) else 0L
                        val prevDayKey = getDayIdentifier(prevTimestamp)
                        val showDateHeader = timestamp > 0L && currentDayKey != prevDayKey

                        if (text.isNotBlank() || mediaUrl.isNotBlank() || reelId.isNotBlank()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (showDateHeader) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(activeBgConfig.peerBubbleEnd.copy(alpha = 0.85f))
                                                .border(
                                                    width = 1.dp,
                                                    color = activeBgConfig.accentColor.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = formatSmartDayHeader(timestamp),
                                                color = TextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }

                                ChatBubbleRow(
                                    text = text,
                                    type = msgType,
                                    mediaUrl = mediaUrl,
                                    thumbnailUrl = thumbnailUrl,
                                    reelId = reelId,
                                    reelAuthor = reelAuthor,
                                    reelCaption = reelCaption,
                                    fileName = fileName,
                                    durationSec = durationSec,
                                    timestamp = timestamp,
                                    isMine = isMine,
                                    themeConfig = activeBgConfig,
                                    reactions = reactionsMap,
                                    showActionMenu = actionMenuMessageId == msgId,
                                    onOpenActionMenu = {
                                        actionMenuMessageId = if (actionMenuMessageId == msgId) null else msgId
                                    },
                                    onSelectReaction = { selectedEmoji ->
                                        toggleMessageReaction(msgId, reactionsMap, selectedEmoji)
                                    },
                                    onDeleteForEveryone = {
                                        deleteChatMessage(msgId, timestamp, forEveryone = true)
                                    },
                                    onDeleteForMe = {
                                        deleteChatMessage(msgId, timestamp, forEveryone = false)
                                    },
                                    onOpenImageFullScreen = { url ->
                                        fullScreenPhotoUrl = url
                                    },
                                    onOpenReel = { targetReelId, targetVideoUrl ->
                                        onOpenReel(targetReelId, targetVideoUrl)
                                    },
                                    isPlayingVoice = playingMsgId == msgId,
                                    onToggleVoice = {
                                        if (mediaUrl.isBlank()) {
                                            Toast.makeText(context, "Audio not available", Toast.LENGTH_SHORT).show()
                                            return@ChatBubbleRow
                                        }
                                        if (playingMsgId == msgId) {
                                            stopCurrentVoicePlayback()
                                            return@ChatBubbleRow
                                        }
                                        stopCurrentVoicePlayback()
                                        scope.launch {
                                            try {
                                                val audioFile = withContext(Dispatchers.IO) {
                                                    decodeAudioDataUriToFile(context, mediaUrl, msgId)
                                                }
                                                val mp = MediaPlayer()
                                                mp.setAudioAttributes(
                                                    AudioAttributes.Builder()
                                                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                                        .build()
                                                )
                                                if (audioFile != null && audioFile.exists()) {
                                                    FileInputStream(audioFile).use { fis ->
                                                        mp.setDataSource(fis.fd)
                                                    }
                                                } else {
                                                    mp.setDataSource(mediaUrl)
                                                }
                                                mp.setOnCompletionListener {
                                                    stopCurrentVoicePlayback()
                                                }
                                                mp.setOnErrorListener { _, _, _ ->
                                                    stopCurrentVoicePlayback()
                                                    true
                                                }
                                                mp.prepare()
                                                mp.start()
                                                voicePlayer = mp
                                                playingMsgId = msgId
                                            } catch (_: Exception) {
                                                stopCurrentVoicePlayback()
                                                Toast.makeText(
                                                    context,
                                                    "Could not play audio",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            ChatBottomCapsuleInput(
                value = messageInput,
                onValueChange = { messageInput = it },
                accentColor = activeBgConfig.accentColor,
                bubbleColor = activeBgConfig.peerBubbleStart,
                isRecordingVoice = isRecordingVoice,
                recordingSeconds = recordingSeconds,
                onStartRecording = {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        startVoiceRecording()
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onCancelRecording = { cancelVoiceRecording() },
                onSendRecording = { finishAndSendVoiceRecording() },
                onPlusClick = { galleryPicker.launch("image/*") },
                onStickersClick = { showStickersDialog = true },
                onGalleryClick = { galleryPicker.launch("image/*") },
                onCameraClick = { launchCameraSafely() },
                onSendClick = { sendTextNow(messageInput) }
            )
        }

        // ... baaki dialogs (showPeerProfileCard, fullScreenPhotoUrl, showStickersDialog, showBgCustomizerDialog) same rahenge ...
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubbleRow(
    text: String,
    type: String,
    mediaUrl: String,
    thumbnailUrl: String = "",
    reelId: String = "",
    reelAuthor: String = "",
    reelCaption: String = "",
    fileName: String,
    durationSec: Int,
    timestamp: Long,
    isMine: Boolean,
    themeConfig: ChatBackgroundConfig,
    reactions: Map<String, String>,
    showActionMenu: Boolean,
    onOpenActionMenu: () -> Unit,
    onSelectReaction: (String) -> Unit,
    onDeleteForEveryone: () -> Unit,
    onDeleteForMe: () -> Unit,
    onOpenImageFullScreen: (String) -> Unit,
    onOpenReel: (reelId: String, videoUrl: String) -> Unit = { _, _ -> },
    isPlayingVoice: Boolean,
    onToggleVoice: () -> Unit
) {
    val context = LocalContext.current
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val timeText = formatMessageClockTime(timestamp)
    val reactionChoices = remember { listOf("❤️", "😂", "😮", "😢", "🔥", "👍") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        if (showActionMenu) {
            // ... action menu same ...
        }

        when (type) {
            "reel_share" -> {
                val thumbUrl = remember(thumbnailUrl, mediaUrl) {
                    buildReelThumbFallback(thumbnailUrl, mediaUrl)
                }
                val decodedThumbBmp = remember(thumbUrl) { decodeBase64ToBitmap(thumbUrl) }
                val handle = reelAuthor.removePrefix("@").ifBlank { "pivo_creator" }
                val cleanCaption = reelCaption.removePrefix("🎬 Shared a reel by @$handle").trim()

                Column(
                    modifier = Modifier
                        .width(224.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF140B24))
                        .border(
                            width = 1.dp,
                            color = themeConfig.accentColor.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .combinedClickable(
                            onClick = { onOpenReel(reelId, mediaUrl) },
                            onDoubleClick = { onSelectReaction("❤️") },
                            onLongClick = onOpenActionMenu
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF28104B), VoidBlack)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (decodedThumbBmp != null) {
                            Image(
                                bitmap = decodedThumbBmp.asImageBitmap(),
                                contentDescription = "Shared reel",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (thumbUrl.startsWith("http")) {
                            SubcomposeAsyncImage(
                                model = PivoMediaEngine.optimizeUrl(thumbUrl, isVideo = false),
                                imageLoader = PivoMediaEngine.getFastImageLoader(context),
                                contentDescription = "Shared reel",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Watch reel",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Reel • @$handle",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cleanCaption.isNotBlank()) {
                            Text(
                                text = cleanCaption,
                                color = TextSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (timeText.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = timeText,
                                    color = TextSecondary.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                                if (isMine) {
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "Sent",
                                        tint = themeConfig.accentColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ... voice, image, else bubbles same ...
            else -> Unit
        }
    }
}
