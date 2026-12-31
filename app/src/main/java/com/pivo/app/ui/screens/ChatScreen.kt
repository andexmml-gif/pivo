package com.pivo.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import android.view.inputmethod.InputContentInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatEditText
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.text.ClickableText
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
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
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.Locale
import kotlin.math.roundToInt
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

private data class ReplyDraft(
    val messageId: String,
    val senderId: String,
    val previewText: String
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

private fun formatSeenStatus(seenAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (seenAtMs <= 0L) return ""
    val diffMs = (nowMs - seenAtMs).coerceAtLeast(0L)
    val minuteMs = 60_000L
    val hourMs = 60 * minuteMs
    val dayMs = 24 * hourMs
    val weekMs = 7 * dayMs
    val monthMs = 30 * dayMs

    return when {
        diffMs < minuteMs -> "Seen"
        diffMs < hourMs -> "Seen ${diffMs / minuteMs}m ago"
        diffMs < dayMs -> "Seen ${diffMs / hourMs}h ago"
        diffMs < weekMs -> "Seen ${diffMs / dayMs}d ago"
        diffMs < monthMs -> "Seen ${diffMs / weekMs}w ago"
        else -> "Seen"
    }
}

private fun formatLastActive(lastSeenMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (lastSeenMs <= 0L) return "Offline"
    val diffMs = (nowMs - lastSeenMs).coerceAtLeast(0L)
    val minuteMs = 60_000L
    val hourMs = 60 * minuteMs
    val dayMs = 24 * hourMs

    return when {
        diffMs < 2 * minuteMs -> "Active now"
        diffMs < hourMs -> "Active ${diffMs / minuteMs}m ago"
        diffMs < dayMs -> "Active ${diffMs / hourMs}h ago"
        else -> "Active ${diffMs / dayMs}d ago"
    }
}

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
        v.length > 20
}

private fun isVideoLikeUrl(url: String, type: String): Boolean {
    if (type.equals("video", ignoreCase = true)) return true
    val lower = url.lowercase(Locale.ROOT)
    return lower.endsWith(".mp4") ||
        lower.endsWith(".webm") ||
        lower.endsWith(".mov") ||
        lower.contains("/video/upload/") ||
        lower.contains("video/mp4")
}

private fun buildReelThumbFallback(rawThumb: String, videoUrl: String): String {
    val cleanThumb = rawThumb.trim()
    if (cleanThumb.startsWith("http") || cleanThumb.startsWith("data:image")) {
        return PivoMediaEngine.optimizeUrl(cleanThumb, isVideo = false)
    }
    val cleanVideo = videoUrl.trim()
    if (cleanVideo.contains("/video/upload/")) {
        return cleanVideo
            .replace("/video/upload/", "/video/upload/so_1,w_480,c_scale/")
            .substringBeforeLast(".") + ".jpg"
    }
    return ""
}

private class PivoInputEditText(context: Context) : AppCompatEditText(context) {
    var onCommitMedia: ((Uri, String) -> Unit)? = null

    private val mimeTypes = arrayOf(
        "image/gif",
        "image/webp",
        "image/png",
        "image/jpeg",
        "image/*"
    )

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        val ic = super.onCreateInputConnection(outAttrs) ?: return null
        EditorInfoCompat.setContentMimeTypes(outAttrs, mimeTypes)

        return object : InputConnectionWrapper(ic, false) {
            override fun commitContent(
                inputContentInfo: InputContentInfo,
                flags: Int,
                opts: Bundle?
            ): Boolean {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 &&
                    (flags and InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0
                ) {
                    runCatching { inputContentInfo.requestPermission() }
                }
                val mime = inputContentInfo.description.getMimeType(0) ?: "image/*"
                onCommitMedia?.invoke(inputContentInfo.contentUri, mime)
                return true
            }
        }
    }
}

@Composable
private fun ChatVideoBubble(
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            }
        },
        modifier = modifier
    )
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
    val keyboardController = LocalSoftwareKeyboardController.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }
    val imm = remember(context) {
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    }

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
        }.take(18)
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

    var pendingReelLaunch by remember { mutableStateOf<Pair<String, String>?>(null) }
    var replyDraft by remember { mutableStateOf<ReplyDraft?>(null) }
    var pendingReportTarget by remember { mutableStateOf<ReplyDraft?>(null) }

    var peerIsTyping by remember { mutableStateOf(false) }
    var peerSeenAtMs by remember { mutableLongStateOf(0L) }
    var peerLastSeenMsgId by remember { mutableStateOf("") }
    var peerIsOnlineFlag by remember { mutableStateOf(false) }
    var peerLastSeenMs by remember { mutableLongStateOf(0L) }
    var nowTickerMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowTickerMs = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    DisposableEffect(resolvedPeerUid) {
        if (resolvedPeerUid.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_users")
            .document(resolvedPeerUid)
            .addSnapshotListener { doc, _ ->
                if (doc == null || !doc.exists()) {
                    peerIsOnlineFlag = false
                    peerLastSeenMs = 0L
                    return@addSnapshotListener
                }
                peerIsOnlineFlag = doc.getBoolean("isOnline") ?: false
                peerLastSeenMs = (doc.get("lastSeen") as? Number)?.toLong() ?: 0L
            }
        onDispose { sub.remove() }
    }

    LaunchedEffect(pendingReelLaunch) {
        val target = pendingReelLaunch ?: return@LaunchedEffect
        delay(260L)
        pendingReelLaunch = null
        onOpenReel(target.first, target.second)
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

    DisposableEffect(chatId, resolvedPeerUid) {
        if (chatId.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_chats")
            .document(chatId)
            .addSnapshotListener { doc, _ ->
                if (doc == null || !doc.exists()) return@addSnapshotListener
                val themeMap = doc.get("chatTheme") as? Map<*, *>
                if (themeMap != null) {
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
                if (resolvedPeerUid.isNotBlank()) {
                    val typingBy = doc.get("typingBy") as? Map<*, *>
                    val typingFlagMap = typingBy?.get(resolvedPeerUid) as? Boolean ?: false
                    val typingFlagFlat = doc.getBoolean("typing_$resolvedPeerUid") ?: false
                    val typingAt = (doc.get("typingAt_$resolvedPeerUid") as? Number)?.toLong() ?: 0L
                    val freshByTime = if (typingAt > 0L) (System.currentTimeMillis() - typingAt) < 6000L else true
                    peerIsTyping = (typingFlagMap || typingFlagFlat) && freshByTime

                    peerSeenAtMs = (doc.get("seenAt_$resolvedPeerUid") as? Number)?.toLong() ?: 0L
                    peerLastSeenMsgId = doc.getString("lastSeenMessageId_$resolvedPeerUid").orEmpty()
                }
            }
        onDispose { sub.remove() }
    }

    var showBgCustomizerDialog by remember { mutableStateOf(false) }
    var showCreateStickerDialog by remember { mutableStateOf(false) }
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
        if (chatId.isBlank() || currentUid.isBlank()) return@LaunchedEffect
        val lastMsg = visibleMessages.lastOrNull()
        val lastMsgId = (lastMsg?.get("messageId") ?: lastMsg?.get("id") ?: "").toString()
        val lastSenderId = (lastMsg?.get("senderId") ?: lastMsg?.get("senderUid") ?: "").toString()
        val updates = HashMap<String, Any>().apply {
            put("unreadCount_$currentUid", 0)
            if (lastMsg != null && lastSenderId != currentUid) {
                put("seenAt_$currentUid", System.currentTimeMillis())
                put("lastSeenMessageId_$currentUid", lastMsgId)
            }
        }
        runCatching {
            firestore.collection("pivo_chats").document(chatId).set(updates, SetOptions.merge())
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
                        "typing_$currentUid" to true,
                        "typingAt_$currentUid" to System.currentTimeMillis(),
                        "typingUserId" to currentUid,
                        "isTyping" to true
                    ),
                    SetOptions.merge()
                )
            }
            delay(3000L)
            runCatching {
                chatRef.set(
                    mapOf(
                        "typingBy" to mapOf(currentUid to false),
                        "typing_$currentUid" to false,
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
                        "typing_$currentUid" to false,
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
            if (chatId.isNotBlank() && currentUid.isBlank().not()) {
                firestore.collection("pivo_chats").document(chatId)
                    .set(
                        mapOf(
                            "typingBy" to mapOf(currentUid to false),
                            "typing_$currentUid" to false,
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
        meta["typing_$currentUid"] = false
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
        val activeReply = replyDraft

        val payload = HashMap<String, Any>()
        payload["messageId"] = msgRef.id
        payload["senderId"] = currentUid
        payload["text"] = text
        payload["type"] = type
        payload["mediaUrl"] = mediaUrl
        payload["fileName"] = fileName
        payload["durationSec"] = durationSec
        payload["timestamp"] = now
        if (activeReply != null) {
            payload["replyToMessageId"] = activeReply.messageId
            payload["replyToText"] = activeReply.previewText
        }
        msgRef.set(payload).await()
        replyDraft = null

        val summaryText = when (type) {
            "image" -> "📷 Photo"
            "gif" -> "✨ GIF"
            "video" -> "🎬 Video"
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
                // Reply sirf pushStructuredMessage se jata hai, warna double message banta hai
                var sent = false
                if (replyDraft == null) {
                    val now = System.currentTimeMillis()
                    sent = repository.sendChatMessage(
                        chatId = chatId,
                        peerUid = resolvedPeerUid,
                        text = trimmed
                    ).isSuccess
                    if (sent) {
                        runCatching {
                            syncThreadMetadataOnSend(summaryText = trimmed, msgType = "text", now = now)
                        }
                    }
                }
                if (!sent) {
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

    fun sendCompressedPhoto(sourceUri: Uri?, sourceBitmap: Bitmap?, displayFileName: String, isGif: Boolean = false) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        isUploadingMedia = true
        scope.launch {
            try {
                val mime = sourceUri?.let { context.contentResolver.getType(it) }.orEmpty()
                val isSourceGif = isGif ||
                    mime.contains("gif", ignoreCase = true) ||
                    displayFileName.endsWith(".gif", ignoreCase = true)
                val isWebpSticker = mime.contains("webp", ignoreCase = true) ||
                    displayFileName.endsWith(".webp", ignoreCase = true)

                if (sourceUri != null) {
                    val rawBytes = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                        }.getOrNull()
                    }
                    if (rawBytes != null && rawBytes.isNotEmpty() && rawBytes.size <= 900_000) {
                        val b64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
                        val dataUri = when {
                            isSourceGif -> "data:image/gif;base64,$b64"
                            isWebpSticker -> "data:image/webp;base64,$b64"
                            else -> null
                        }
                        if (dataUri != null) {
                            pushStructuredMessage(
                                text = "",
                                type = if (isSourceGif) "gif" else "image",
                                mediaUrl = dataUri,
                                fileName = displayFileName,
                                durationSec = 0
                            )
                            return@launch
                        }
                    }
                }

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
                    type = if (isSourceGif) "gif" else "image",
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

    val stickerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "STICKER_${System.currentTimeMillis()}"
            sendCompressedPhoto(uri, null, name, isGif = false)
        }
    }

    suspend fun sendVideoAttachment(uri: Uri, displayFileName: String) {
        if (currentUid.isBlank() || chatId.isBlank()) return
        val now = System.currentTimeMillis()
        val chatRef = firestore.collection("pivo_chats").document(chatId)
        val msgRef = chatRef.collection("messages").document()

        val uploadedUrl = runCatching {
            val optimized = PivoMediaEngine.optimizeUrl(uri.toString(), isVideo = true)
            if (optimized.startsWith("http")) optimized else uri.toString()
        }.getOrDefault(uri.toString())

        val payload = HashMap<String, Any>()
        payload["messageId"] = msgRef.id
        payload["senderId"] = currentUid
        payload["text"] = ""
        payload["type"] = "video"
        payload["mediaUrl"] = uploadedUrl
        payload["fileName"] = displayFileName
        payload["durationSec"] = 0
        payload["timestamp"] = now
        msgRef.set(payload).await()

        syncThreadMetadataOnSend(summaryText = "🎬 Video", msgType = "video", now = now)
    }

    fun sendMultipleMedia(uris: List<Uri>) {
        if (uris.isEmpty() || currentUid.isBlank() || chatId.isBlank()) return
        isUploadingMedia = true
        scope.launch {
            try {
                for (uri in uris.take(10)) {
                    val mime = context.contentResolver.getType(uri).orEmpty()
                    val name = uri.lastPathSegment?.substringAfterLast('/')
                        ?: "MEDIA_${System.currentTimeMillis()}"
                    if (mime.startsWith("video/")) {
                        sendVideoAttachment(uri, name)
                    } else {
                        sendCompressedPhoto(
                            sourceUri = uri,
                            sourceBitmap = null,
                            displayFileName = name,
                            isGif = mime.contains("gif", ignoreCase = true) || name.endsWith(".gif", ignoreCase = true)
                        )
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Media send failed", Toast.LENGTH_SHORT).show()
            } finally {
                isUploadingMedia = false
            }
        }
    }

    val multiMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) sendMultipleMedia(uris)
    }

    val legacyMultiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) sendMultipleMedia(uris)
    }

    fun openGalleryMultiPicker() {
        if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
            multiMediaPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
            )
        } else {
            legacyMultiPicker.launch("*/*")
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
        if (granted) startVoiceRecording() else Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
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
        if (playingMsgId == messageDocId) stopCurrentVoicePlayback()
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
            runCatching { cameraLauncher.launch(null) }
                .onFailure { Toast.makeText(context, "Camera unavailable", Toast.LENGTH_SHORT).show() }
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
            runCatching { cameraLauncher.launch(null) }
                .onFailure { Toast.makeText(context, "Camera unavailable on this device", Toast.LENGTH_SHORT).show() }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val handleMentionClick: (String) -> Unit = { handle ->
        val matched = findBestMatchingUser(allUsers, handle)
        if (matched != null && onOpenPeerProfile != null) {
            onOpenPeerProfile(matched.uid)
        } else {
            Toast.makeText(context, "User @$handle not found", Toast.LENGTH_SHORT).show()
        }
    }

    val isPeerActuallyOnline = peerIsOnlineFlag && peerLastSeenMs > 0L && (nowTickerMs - peerLastSeenMs) < 120_000L
    val headerSubtitle = when {
        peerIsTyping -> "Typing..."
        isPeerActuallyOnline -> "Active now"
        else -> formatLastActive(peerLastSeenMs, nowTickerMs)
    }
    val headerSubtitleColor = when {
        peerIsTyping -> activeBgConfig.accentColor
        isPeerActuallyOnline -> Color(0xFF86EFAC)
        else -> TextSecondary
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
                subtitle = headerSubtitle,
                subtitleColor = headerSubtitleColor,
                isActiveNow = isPeerActuallyOnline,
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
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(activeBgConfig.peerBubbleStart.copy(alpha = 0.88f))
                                    .border(1.dp, activeBgConfig.accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "♫", color = Color.White, fontSize = 12.sp)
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
                            Text(text = "No messages yet. Say hi!", color = TextSecondary, fontSize = 13.5.sp)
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
                        val isLastMineMessage = isMine && index == visibleMessages.lastIndex
                        val text = msgMap["text"]?.toString()
                            ?: msgMap["message"]?.toString()
                            ?: msgMap["content"]?.toString()
                            .orEmpty()
                        val replyToText = msgMap["replyToText"]?.toString().orEmpty()
                        val msgType = msgMap["type"]?.toString().orEmpty().ifBlank { "text" }
                        val mediaUrl = (msgMap["mediaUrl"]?.toString()
                            ?: msgMap["videoUrl"]?.toString()
                            .orEmpty()).trim()
                        val thumbnailUrl = msgMap["thumbnailUrl"]?.toString().orEmpty()
                        val reelId = msgMap["reelId"]?.toString().orEmpty()
                        val reelAuthor = msgMap["reelAuthor"]?.toString().orEmpty()
                        val reelCaption = (msgMap["reelCaption"]?.toString() ?: text).orEmpty()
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

                        val isLastMineActuallySeen = isLastMineMessage && (
                            (peerLastSeenMsgId.isNotBlank() && peerLastSeenMsgId == msgId) ||
                            (peerSeenAtMs > 0L && timestamp > 0L && peerSeenAtMs >= timestamp)
                        )

                        if (text.isNotBlank() || mediaUrl.isNotBlank() || reelId.isNotBlank()) {
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (showDateHeader) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(activeBgConfig.peerBubbleEnd.copy(alpha = 0.85f))
                                                .border(1.dp, activeBgConfig.accentColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                                .padding(horizontal = 14.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = formatSmartDayHeader(timestamp), color = TextSecondary, fontSize = 11.5.sp)
                                        }
                                    }
                                }

                                ChatBubbleRow(
                                    messageId = msgId,
                                    senderId = senderId,
                                    text = text,
                                    replyToText = replyToText,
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
                                    onReplyMessage = { id, sId, preview ->
                                        replyDraft = ReplyDraft(id, sId, preview)
                                        actionMenuMessageId = null
                                    },
                                    onReportMessage = { id, sId, preview ->
                                        pendingReportTarget = ReplyDraft(id, sId, preview)
                                        actionMenuMessageId = null
                                    },
                                    onDeleteForEveryone = {
                                        deleteChatMessage(msgId, timestamp, forEveryone = true)
                                    },
                                    onDeleteForMe = {
                                        deleteChatMessage(msgId, timestamp, forEveryone = false)
                                    },
                                    onOpenImageFullScreen = { url -> fullScreenPhotoUrl = url },
                                    onOpenReel = { targetReelId, targetVideoUrl ->
                                        stopCurrentVoicePlayback()
                                        pendingReelLaunch = targetReelId to targetVideoUrl
                                    },
                                    onOpenMentionProfile = handleMentionClick,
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
                                                    FileInputStream(audioFile).use { fis -> mp.setDataSource(fis.fd) }
                                                } else {
                                                    mp.setDataSource(mediaUrl)
                                                }
                                                mp.setOnCompletionListener { stopCurrentVoicePlayback() }
                                                mp.setOnErrorListener { _, _, _ -> stopCurrentVoicePlayback(); true }
                                                mp.prepare()
                                                mp.start()
                                                voicePlayer = mp
                                                playingMsgId = msgId
                                            } catch (_: Exception) {
                                                stopCurrentVoicePlayback()
                                                Toast.makeText(context, "Could not play audio", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )

                                if (isLastMineMessage) {
                                    Text(
                                        text = if (isLastMineActuallySeen) formatSeenStatus(peerSeenAtMs, nowTickerMs) else "Sent",
                                        color = TextSecondary.copy(alpha = 0.85f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .padding(top = 1.dp, end = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            replyDraft?.let { draft ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF231934))
                        .border(1.dp, activeBgConfig.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Replying to", color = activeBgConfig.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(draft.previewText, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel reply",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp).clickable { replyDraft = null }
                    )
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
                    if (hasPerm) startVoiceRecording() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onCancelRecording = { cancelVoiceRecording() },
                onSendRecording = { finishAndSendVoiceRecording() },
                onPlusClick = { openGalleryMultiPicker() },
                onCreateStickerClick = { showCreateStickerDialog = true },
                onGifKeyboardClick = {
                    keyboardController?.show()
                    val currentIme = Settings.Secure.getString(
                        context.contentResolver,
                        Settings.Secure.DEFAULT_INPUT_METHOD
                    ).orEmpty()
                    val hasGboard = runCatching {
                        context.packageManager.getPackageInfo("com.google.android.inputmethod.latin", 0)
                        true
                    }.getOrDefault(false)

                    if (!currentIme.contains("latin", ignoreCase = true) && hasGboard) {
                        Toast.makeText(context, "Keyboard mein GIF na ho toh Gboard chunein", Toast.LENGTH_SHORT).show()
                        imm.showInputMethodPicker()
                    } else {
                        Toast.makeText(context, "Keyboard ke GIF tab se GIF insert karein", Toast.LENGTH_SHORT).show()
                    }
                },
                onGalleryClick = { openGalleryMultiPicker() },
                onCameraClick = { launchCameraSafely() },
                onSendClick = { sendTextNow(messageInput) },
                onKeyboardMediaUri = { uri, mime ->
                    val name = uri.lastPathSegment?.substringAfterLast('/') ?: "GBOARD_${System.currentTimeMillis()}"
                    if (mime.startsWith("video/")) {
                        scope.launch { sendVideoAttachment(uri, name) }
                    } else {
                        sendCompressedPhoto(uri, null, name, isGif = mime.contains("gif", ignoreCase = true))
                    }
                }
            )
        }

        pendingReportTarget?.let { target ->
            val reasons = listOf("Spam", "Harassment", "Copyright", "NSFW / Abuse")
            AlertDialog(
                onDismissRequest = { pendingReportTarget = null },
                containerColor = CosmicSurface,
                title = { Text("Report Message", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(target.previewText, color = TextSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        reasons.forEach { reason ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable {
                                        pendingReportTarget = null
                                        scope.launch {
                                            val docRef = firestore.collection("pivo_reports").document()
                                            docRef.set(
                                                mapOf(
                                                    "reportId" to docRef.id,
                                                    "source" to "chat_message",
                                                    "chatId" to chatId,
                                                    "messageId" to target.messageId,
                                                    "messagePreview" to target.previewText.take(240),
                                                    "reporterUid" to currentUid,
                                                    "reportedUserId" to target.senderId,
                                                    "reason" to reason,
                                                    "status" to "pending",
                                                    "createdAt" to System.currentTimeMillis()
                                                )
                                            ).await()
                                            Toast.makeText(context, "Report sent to Admin Panel", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(reason, color = TextPrimary, fontSize = 13.5.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { pendingReportTarget = null }) {
                        Text("Cancel", color = activeBgConfig.accentColor)
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = pendingReelLaunch != null,
            enter = fadeIn(tween(150)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 1.08f)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(VoidBlack.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(activeBgConfig.accentColor, Color(0xFFEC4899)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Opening Reel", tint = Color.White, modifier = Modifier.size(38.dp))
                    }
                    Text(text = "Opening PIVO Reel...", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        if (showPeerProfileCard) {
            val profileBmp = remember(peerAvatarUrl) { decodeBase64ToBitmap(peerAvatarUrl) }
            val initial = displayPeerName.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
            Dialog(onDismissRequest = { showPeerProfileCard = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF281F3B), Color(0xFF161122))))
                        .border(1.dp, activeBgConfig.accentColor.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.10f)).clickable { showPeerProfileCard = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                    Box(
                        modifier = Modifier.size(88.dp).clip(CircleShape).border(2.dp, activeBgConfig.accentColor, CircleShape).background(Color(0xFF33284A)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBmp != null) {
                            Image(bitmap = profileBmp.asImageBitmap(), contentDescription = displayPeerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else if (peerAvatarUrl.startsWith("http")) {
                            SubcomposeAsyncImage(model = ImageRequest.Builder(context).data(peerAvatarUrl).crossfade(false).build(), contentDescription = displayPeerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(text = initial, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 32.sp)
                        }
                    }
                    Text(text = displayPeerName, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (displayPeerHandle.isNotBlank()) {
                        Text(text = "@${displayPeerHandle.removePrefix("@")}", color = activeBgConfig.accentColor, fontSize = 13.5.sp)
                    }
                    if (peerBio.isNotBlank()) {
                        Text(text = peerBio, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        val previewPhoto = fullScreenPhotoUrl
        if (previewPhoto != null) {
            val isGifPreview = previewPhoto.startsWith("data:image/gif", ignoreCase = true) ||
                previewPhoto.contains(".gif", ignoreCase = true)
            val decodedPreviewBmp = remember(previewPhoto, isGifPreview) {
                if (isGifPreview) null else decodeBase64ToBitmap(previewPhoto)
            }
            Dialog(onDismissRequest = { fullScreenPhotoUrl = null }) {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF14101D)).padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideoLikeUrl(previewPhoto, "video")) {
                        ChatVideoBubble(
                            url = previewPhoto,
                            modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(16.dp))
                        )
                    } else if (decodedPreviewBmp != null) {
                        Image(bitmap = decodedPreviewBmp.asImageBitmap(), contentDescription = "Full photo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(16.dp)))
                    } else {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(decodeDataUriToByteArray(previewPhoto) ?: previewPhoto)
                                .crossfade(false)
                                .build(),
                            contentDescription = "Full photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(16.dp))
                        )
                    }
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(34.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)).clickable { fullScreenPhotoUrl = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        if (showCreateStickerDialog) {
            AlertDialog(
                onDismissRequest = { showCreateStickerDialog = false },
                containerColor = CosmicSurface,
                title = { Text("Create Sticker", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text("Gallery se photo chuno aur chat mein sticker ki tarah bhejo.", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        showCreateStickerDialog = false
                        stickerPhotoPicker.launch("image/*")
                    }) {
                        Text("Pick Photo", color = activeBgConfig.accentColor, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateStickerDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        if (showBgCustomizerDialog) {
            var tempDim by remember(activeBgConfig.dimOverlayAlpha) { mutableFloatStateOf(activeBgConfig.dimOverlayAlpha) }
            AlertDialog(
                onDismissRequest = { showBgCustomizerDialog = false },
                containerColor = CosmicSurface,
                title = { Text("Khatarnak Studio & Cloud Sync", color = TextPrimary, fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(activeBgConfig.accentColor.copy(alpha = 0.20f))
                                .border(1.dp, activeBgConfig.accentColor, RoundedCornerShape(14.dp))
                                .clickable { showBgCustomizerDialog = false; wallpaperPickerLauncher.launch("image/*") }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Wallpaper, contentDescription = "Pick Photo", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Custom Photo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        if (activeBgConfig.wallpaperImageUrl.isNotBlank()) {
                            Slider(
                                value = tempDim,
                                onValueChange = { tempDim = it },
                                onValueChangeFinished = { applyThemeEverywhere(activeBgConfig.copy(dimOverlayAlpha = tempDim)) },
                                valueRange = 0.05f..0.85f,
                                colors = SliderDefaults.colors(thumbColor = activeBgConfig.accentColor, activeTrackColor = activeBgConfig.accentColor)
                            )
                        }
                        LazyColumn(modifier = Modifier.height(240.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(KhatarnakChatThemes) { _, (label, preset) ->
                                val isSelected = activeBgConfig.themeId == preset.themeId
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) preset.accentColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
                                        .clickable {
                                            applyThemeEverywhere(preset.copy(wallpaperImageUrl = activeBgConfig.wallpaperImageUrl, dimOverlayAlpha = activeBgConfig.dimOverlayAlpha))
                                            showBgCustomizerDialog = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = label, color = TextPrimary, modifier = Modifier.weight(1f))
                                    if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = "Active", tint = preset.accentColor)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showBgCustomizerDialog = false }) {
                        Text("Close", color = activeBgConfig.accentColor, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun PivoDpAccountsRow(usersWithDp: List<PivoUser>, accentColor: Color, onUserClick: (PivoUser) -> Unit) {
    if (usersWithDp.isEmpty()) return
    val context = LocalContext.current
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = usersWithDp, key = { it.uid }) { user ->
            val dpUrl = user.avatarUrl.trim()
            val bmp = remember(dpUrl) { decodeBase64ToBitmap(dpUrl) }
            val name = user.fullName.ifBlank { user.username }.substringBefore(" ")
            val initial = name.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
            Column(
                modifier = Modifier.width(62.dp).clickable { onUserClick(user) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(accentColor, Color(0xFF7E1FFF))))
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1229)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                    } else if (dpUrl.startsWith("http")) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context).data(dpUrl).crossfade(false).build(),
                            contentDescription = name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Text(text = initial, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Text(text = name, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CustomizableChatBackgroundLayer(config: ChatBackgroundConfig) {
    val context = LocalContext.current
    val customBitmap = remember(config.wallpaperImageUrl) {
        if (config.wallpaperImageUrl.isNotBlank()) decodeBase64ToBitmap(config.wallpaperImageUrl) else null
    }
    Box(modifier = Modifier.fillMaxSize()) {
        if (customBitmap != null) {
            Image(bitmap = customBitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = config.dimOverlayAlpha)))
        } else if (config.wallpaperImageUrl.startsWith("http")) {
            SubcomposeAsyncImage(model = ImageRequest.Builder(context).data(config.wallpaperImageUrl).crossfade(false).build(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = config.dimOverlayAlpha)))
        } else {
            Box(modifier = Modifier.fillMaxSize().background(if (config.gradientColors.size >= 2) Brush.verticalGradient(config.gradientColors) else SolidColor(config.solidColor)))
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(config.accentColor.copy(alpha = 0.24f), Color.Transparent), center = Offset(size.width * 0.85f, size.height * 0.16f), radius = size.width * 0.72f),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.85f, size.height * 0.16f)
                )
            }
        }
    }
}

@Composable
private fun ChatTopCapsuleHeader(
    peerName: String,
    avatarUrl: String,
    accentColor: Color,
    subtitle: String,
    subtitleColor: Color,
    isActiveNow: Boolean,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    val context = LocalContext.current
    val initial = peerName.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
    val avatarBmp = remember(avatarUrl) { decodeBase64ToBitmap(avatarUrl) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)
            .shadow(10.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF2B233B).copy(alpha = 0.94f), Color(0xFF1D1729).copy(alpha = 0.94f))))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(32.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onBackClick), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(modifier = Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable(onClick = onProfileClick).padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).border(1.5.dp, accentColor.copy(alpha = 0.75f), CircleShape).background(Color(0xFF33284A)), contentAlignment = Alignment.Center) {
                    if (avatarBmp != null) {
                        Image(bitmap = avatarBmp.asImageBitmap(), contentDescription = peerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else if (avatarUrl.startsWith("http")) {
                        SubcomposeAsyncImage(model = ImageRequest.Builder(context).data(avatarUrl).crossfade(false).build(), contentDescription = peerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Text(text = initial, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                if (isActiveNow) {
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color(0xFF1D1729), CircleShape))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = peerName, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = subtitle, color = subtitleColor, fontSize = 12.sp)
            }
        }
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.14f)).clickable(onClick = onInfoClick), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Info, contentDescription = "Chat themes", tint = TextPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubbleRow(
    messageId: String,
    senderId: String,
    text: String,
    replyToText: String = "",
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
    onReplyMessage: (messageId: String, senderId: String, previewText: String) -> Unit,
    onReportMessage: (messageId: String, reportedUserId: String, previewText: String) -> Unit,
    onDeleteForEveryone: () -> Unit,
    onDeleteForMe: () -> Unit,
    onOpenImageFullScreen: (String) -> Unit,
    onOpenReel: (reelId: String, videoUrl: String) -> Unit = { _, _ -> },
    onOpenMentionProfile: (String) -> Unit = {},
    isPlayingVoice: Boolean,
    onToggleVoice: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val timeText = formatMessageClockTime(timestamp)
    val reactionChoices = remember { listOf("❤️", "😂", "😮", "😢", "🔥", "👍") }
    var swipeOffsetX by remember(messageId) { mutableStateOf(0f) }
    val previewText = text.ifBlank {
        when (type) {
            "image" -> "📷 Photo"
            "gif" -> "✨ GIF"
            "video" -> "🎬 ${fileName.ifBlank { "Video" }}"
            "voice" -> "🎤 Voice message"
            "reel_share" -> "🎬 Reel"
            else -> "Message"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(swipeOffsetX.roundToInt(), 0) }
            .pointerInput(messageId) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (swipeOffsetX > 90f || swipeOffsetX < -90f) {
                            onReplyMessage(messageId, senderId, previewText)
                        }
                        swipeOffsetX = 0f
                    },
                    onDragCancel = { swipeOffsetX = 0f }
                ) { change, dragAmount ->
                    change.consume()
                    swipeOffsetX = (swipeOffsetX + dragAmount).coerceIn(-140f, 140f)
                }
            },
        horizontalAlignment = alignment
    ) {
        if (showActionMenu) {
            Column(
                modifier = Modifier.padding(bottom = 6.dp).shadow(10.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF2A213B)).border(1.dp, themeConfig.accentColor.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = alignment,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reactionChoices.forEach { emoji ->
                        Text(text = emoji, fontSize = 20.sp, modifier = Modifier.clip(CircleShape).clickable { onSelectReaction(emoji) }.padding(2.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(themeConfig.accentColor.copy(alpha = 0.22f))
                            .clickable { onReplyMessage(messageId, senderId, previewText) }.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) { Text("Reply", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) }

                    if (text.isNotBlank()) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.12f))
                                .clickable {
                                    clipboard.setText(AnnotatedString(text))
                                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                    onOpenActionMenu()
                                }.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) { Text("Copy", color = TextPrimary, fontSize = 11.5.sp) }
                    }

                    if (!isMine) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFF59E0B).copy(alpha = 0.22f))
                                .clickable { onReportMessage(messageId, senderId, previewText) }.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) { Text("Report", color = Color(0xFFFDE68A), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isMine) {
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFEF4444).copy(alpha = 0.20f)).clickable(onClick = onDeleteForEveryone).padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete", color = Color(0xFFFCA5A5), fontSize = 11.5.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onDeleteForMe).padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete for Me", color = TextPrimary, fontSize = 11.5.sp)
                    }
                }
            }
        }

        when (type) {
            "reel_share", "video" -> {
                if (type == "video" && mediaUrl.isNotBlank() && isVideoLikeUrl(mediaUrl, type)) {
                    Box(
                        modifier = Modifier
                            .width(224.dp)
                            .height(230.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .combinedClickable(
                                onClick = { onOpenImageFullScreen(mediaUrl) },
                                onLongClick = onOpenActionMenu
                            )
                    ) {
                        ChatVideoBubble(url = mediaUrl, modifier = Modifier.fillMaxSize())
                    }
                } else {
                    val thumbUrl = remember(thumbnailUrl, mediaUrl) { buildReelThumbFallback(thumbnailUrl, mediaUrl) }
                    val decodedThumbBmp = remember(thumbUrl) { decodeBase64ToBitmap(thumbUrl) }
                    val handle = reelAuthor.removePrefix("@").ifBlank { "pivo_creator" }
                    Column(
                        modifier = Modifier.width(224.dp).shadow(8.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF140B24)).border(1.dp, themeConfig.accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .combinedClickable(onClick = { onOpenReel(reelId, mediaUrl) }, onLongClick = onOpenActionMenu)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(Color(0xFF28104B)), contentAlignment = Alignment.Center) {
                            if (decodedThumbBmp != null) {
                                Image(bitmap = decodedThumbBmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else if (thumbUrl.startsWith("http")) {
                                SubcomposeAsyncImage(model = PivoMediaEngine.optimizeUrl(thumbUrl, isVideo = false), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            }
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)), contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = "Reel • @$handle", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (reelCaption.isNotBlank()) Text(text = reelCaption, color = TextSecondary, fontSize = 11.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            "voice" -> {
                val waveformHeights = remember { listOf(6, 12, 18, 10, 22, 16, 8, 20, 24, 14, 9, 19, 25, 15, 11, 22, 18, 10, 16, 12, 8, 14, 10, 6) }
                val sec = durationSec.coerceAtLeast(1)
                Row(
                    modifier = Modifier.widthIn(min = 215.dp, max = 275.dp).clip(RoundedCornerShape(24.dp))
                        .background(if (isMine) Brush.horizontalGradient(listOf(themeConfig.mineBubbleStart, themeConfig.mineBubbleEnd)) else Brush.horizontalGradient(listOf(themeConfig.peerBubbleStart, themeConfig.peerBubbleEnd)))
                        .combinedClickable(onClick = onToggleVoice, onLongClick = onOpenActionMenu)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                        Icon(imageVector = if (isPlayingVoice) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    }
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.5.dp), verticalAlignment = Alignment.CenterVertically) {
                        waveformHeights.forEach { h ->
                            Box(modifier = Modifier.width(2.5.dp).height(h.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.88f)))
                        }
                    }
                    Text(text = String.format(Locale.US, "%d:%02d", sec / 60, sec % 60), color = Color.White, fontSize = 11.5.sp)
                }
            }

            "image", "gif" -> {
                val isVideoGif = isVideoLikeUrl(mediaUrl, type)
                val isGifMedia = type == "gif" ||
                    mediaUrl.startsWith("data:image/gif", ignoreCase = true) ||
                    mediaUrl.contains(".gif", ignoreCase = true)
                val isWebpSticker = mediaUrl.startsWith("data:image/webp", ignoreCase = true) ||
                    mediaUrl.contains(".webp", ignoreCase = true)
                val decodedImageBitmap = remember(mediaUrl, isGifMedia, isWebpSticker, isVideoGif) {
                    if (isGifMedia || isWebpSticker || isVideoGif) null else decodeBase64ToBitmap(mediaUrl)
                }
                val animatedBytes = remember(mediaUrl, isGifMedia, isWebpSticker, isVideoGif) {
                    if (!isVideoGif && (isGifMedia || isWebpSticker) && mediaUrl.contains("base64,")) decodeDataUriToByteArray(mediaUrl) else null
                }

                Box(
                    modifier = Modifier
                        .widthIn(min = 140.dp, max = 235.dp)
                        .height(if (isWebpSticker) 170.dp else 205.dp)
                        .clip(RoundedCornerShape(if (isWebpSticker) 12.dp else 18.dp))
                        .combinedClickable(
                            onClick = { if (mediaUrl.isNotBlank()) onOpenImageFullScreen(mediaUrl) },
                            onLongClick = onOpenActionMenu
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isVideoGif && mediaUrl.isNotBlank() -> {
                            ChatVideoBubble(url = mediaUrl, modifier = Modifier.fillMaxSize())
                        }
                        decodedImageBitmap != null -> {
                            Image(
                                bitmap = decodedImageBitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        animatedBytes != null -> {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context).data(animatedBytes).crossfade(false).build(),
                                contentDescription = null,
                                contentScale = if (isWebpSticker) ContentScale.Fit else ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        mediaUrl.startsWith("http") -> {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context).data(mediaUrl).crossfade(false).build(),
                                contentDescription = null,
                                contentScale = if (isWebpSticker) ContentScale.Fit else ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            else -> {
                val bubbleShape = if (isMine) {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
                } else {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
                }
                val (annotatedText, textSpans) = remember(text) {
                    buildLinkAndMentionAnnotatedText(
                        rawText = text,
                        linkColor = Color(0xFF7DD3FC),
                        mentionColor = Color(0xFFFDE047)
                    )
                }

                Column(
                    modifier = Modifier.widthIn(max = 275.dp).clip(bubbleShape)
                        .background(if (isMine) Brush.horizontalGradient(listOf(themeConfig.mineBubbleStart, themeConfig.mineBubbleEnd)) else Brush.horizontalGradient(listOf(themeConfig.peerBubbleStart, themeConfig.peerBubbleEnd)))
                        .combinedClickable(onClick = {}, onLongClick = onOpenActionMenu)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalAlignment = alignment
                ) {
                    if (replyToText.isNotBlank()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.25f)).padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = replyToText, color = Color.White.copy(alpha = 0.8f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    @Suppress("DEPRECATION")
                    ClickableText(
                        text = annotatedText,
                        style = TextStyle(color = Color.White, fontSize = 14.5.sp, lineHeight = 20.sp),
                        onClick = { offset ->
                            val hit = textSpans.firstOrNull { offset in it.start until it.end }
                            when (hit?.tag) {
                                "URL" -> openUrlInBrowser(context, hit.value)
                                "MENTION" -> onOpenMentionProfile(hit.value)
                                else -> onOpenActionMenu()
                            }
                        }
                    )
                    if (timeText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = timeText, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                            if (isMine) Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, tint = Color.White.copy(alpha = 0.80f), modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
        }

        if (reactions.isNotEmpty()) {
            val grouped = reactions.values.groupingBy { it }.eachCount()
            Row(modifier = Modifier.padding(top = 3.dp, start = 6.dp, end = 6.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF261E36)).padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                grouped.forEach { (emoji, count) ->
                    Text(text = if (count > 1) "$emoji $count" else emoji, color = TextPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ChatBottomCapsuleInput(
    value: String,
    onValueChange: (String) -> Unit,
    accentColor: Color,
    bubbleColor: Color,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit,
    onPlusClick: () -> Unit,
    onCreateStickerClick: () -> Unit,
    onGifKeyboardClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSendClick: () -> Unit,
    onKeyboardMediaUri: (Uri, String) -> Unit
) {
    if (isRecordingVoice) {
        val formattedRec = String.format(Locale.US, "%d:%02d", recordingSeconds / 60, recordingSeconds % 60)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp).clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF2E1A36)).border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(32.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.20f)).clickable(onClick = onCancelRecording), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(19.dp))
            }
            Text(text = "Recording $formattedRec", color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(Brush.linearGradient(listOf(accentColor, Color(0xFFEC4899)))).clickable(onClick = onSendRecording), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        return
    }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val hasTypedText = value.trim().isNotEmpty()
    val supportedMimeTypes = remember {
        arrayOf("image/*", "image/gif", "image/webp", "image/png", "image/jpeg")
    }
    val textColorInt = TextPrimary.toArgb()
    val hintColorInt = Color(0xFF9CA3AF).toArgb()
    var isSyncingFromCompose by remember { mutableStateOf(false) }
    var editTextRef by remember { mutableStateOf<PivoInputEditText?>(null) }

    fun focusInputAndShowKeyboard() {
        val target = editTextRef ?: return
        target.isFocusable = true
        target.isFocusableInTouchMode = true
        target.requestFocus()
        keyboardController?.show()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        target.post {
            target.requestFocus()
            imm?.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp).clip(RoundedCornerShape(32.dp))
            .background(bubbleColor.copy(alpha = 0.95f)).border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(32.dp)).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onPlusClick), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Attach", tint = TextPrimary, modifier = Modifier.size(20.dp))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 2.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { focusInputAndShowKeyboard() },
            contentAlignment = Alignment.CenterStart
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    PivoInputEditText(ctx).apply {
                        editTextRef = this
                        background = null
                        setTextColor(textColorInt)
                        setHintTextColor(hintColorInt)
                        hint = "Message..."
                        textSize = 14.5f
                        maxLines = 4
                        isFocusable = true
                        isFocusableInTouchMode = true
                        imeOptions = EditorInfo.IME_FLAG_NO_FULLSCREEN
                        setPadding(4, 6, 4, 6)
                        onCommitMedia = onKeyboardMediaUri

                        setOnClickListener { focusInputAndShowKeyboard() }
                        setOnFocusChangeListener { v, hasFocus ->
                            if (hasFocus) {
                                val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                v.post { imm?.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT) }
                            }
                        }

                        addTextChangedListener(object : TextWatcher {
                            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                            override fun afterTextChanged(s: Editable?) {
                                if (!isSyncingFromCompose) {
                                    onValueChange(s?.toString().orEmpty())
                                }
                            }
                        })

                        ViewCompat.setOnReceiveContentListener(this, supportedMimeTypes) { _, payload ->
                            val split = payload.partition { item -> item.uri != null }
                            val accepted = split.first
                            if (accepted != null) {
                                val clip = accepted.clip
                                val desc = clip.description
                                for (i in 0 until clip.itemCount) {
                                    val uri = clip.getItemAt(i).uri ?: continue
                                    val mime = desc?.getMimeType(i.coerceAtMost((desc.mimeTypeCount - 1).coerceAtLeast(0)))
                                        ?: "image/*"
                                    onKeyboardMediaUri(uri, mime)
                                }
                            }
                            split.second
                        }
                    }
                },
                update = { editText ->
                    editTextRef = editText
                    editText.onCommitMedia = onKeyboardMediaUri
                    val current = editText.text?.toString().orEmpty()
                    if (current != value) {
                        isSyncingFromCompose = true
                        editText.setText(value)
                        editText.setSelection(editText.text?.length ?: 0)
                        isSyncingFromCompose = false
                    }
                }
            )
        }

        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "Create Sticker",
            tint = accentColor,
            modifier = Modifier.size(21.dp).clickable(onClick = onCreateStickerClick)
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.18f))
                .clickable(onClick = onGifKeyboardClick)
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(text = "GIF", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        }

        Icon(imageVector = Icons.Default.Image, contentDescription = "Gallery", tint = TextPrimary.copy(alpha = 0.85f), modifier = Modifier.size(21.dp).clickable(onClick = onGalleryClick))
        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Camera", tint = TextPrimary.copy(alpha = 0.85f), modifier = Modifier.size(21.dp).clickable(onClick = onCameraClick))

        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(Brush.linearGradient(listOf(accentColor, Color(0xFFC084FC)))).clickable(onClick = if (hasTypedText) onSendClick else onStartRecording),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = if (hasTypedText) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

private data class TextSpanTag(val start: Int, val end: Int, val tag: String, val value: String)

private fun buildLinkAndMentionAnnotatedText(
    rawText: String,
    linkColor: Color,
    mentionColor: Color
): Pair<AnnotatedString, List<TextSpanTag>> {
    val spans = ArrayList<TextSpanTag>()
    val urlRegex = Regex("""(https?://[^\s]+|www\.[^\s]+)""", RegexOption.IGNORE_CASE)
    val mentionRegex = Regex("""@([A-Za-z0-9._]{2,30})""")
    val matches = ArrayList<TextSpanTag>()

    urlRegex.findAll(rawText).forEach { m ->
        val clean = m.value.trimEnd('.', ',', ')', ']', '!', '?')
        val normalized = if (clean.startsWith("http", ignoreCase = true)) clean else "https://$clean"
        matches.add(TextSpanTag(m.range.first, m.range.first + clean.length, "URL", normalized))
    }
    mentionRegex.findAll(rawText).forEach { m ->
        matches.add(TextSpanTag(m.range.first, m.range.last + 1, "MENTION", m.groupValues[1]))
    }

    val sorted = matches.sortedWith(compareBy<TextSpanTag> { it.start }.thenByDescending { it.end - it.start })
    var cursor = 0
    val annotated = buildAnnotatedString {
        append(rawText)
        for (item in sorted) {
            if (item.start < cursor) continue
            addStyle(
                style = if (item.tag == "URL") {
                    SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Medium)
                } else {
                    SpanStyle(color = mentionColor, fontWeight = FontWeight.SemiBold)
                },
                start = item.start,
                end = item.end
            )
            spans.add(item)
            cursor = item.end
        }
    }
    return annotated to spans
}

private fun openUrlInBrowser(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    }
}

private fun findBestMatchingUser(users: List<PivoUser>, queryHandle: String): PivoUser? {
    val q = queryHandle.removePrefix("@").trim().lowercase(Locale.ROOT)
    if (q.isBlank()) return null
    return users.firstOrNull { it.username.equals(q, ignoreCase = true) }
        ?: users.firstOrNull { it.username.lowercase(Locale.ROOT).startsWith(q) }
        ?: users.firstOrNull {
            it.username.lowercase(Locale.ROOT).contains(q) || it.fullName.lowercase(Locale.ROOT).contains(q)
        }
}

internal fun decodeDataUriToByteArray(dataUriOrBase64: String): ByteArray? {
    if (dataUriOrBase64.isBlank()) return null
    return runCatching {
        val pureBase64 = when {
            dataUriOrBase64.contains("base64,") -> dataUriOrBase64.substringAfter("base64,")
            !dataUriOrBase64.startsWith("http") -> dataUriOrBase64
            else -> return null
        }
        Base64.decode(pureBase64, Base64.DEFAULT)
    }.getOrNull()
}

internal fun decodeBase64ToBitmap(dataUriOrBase64: String): Bitmap? {
    val bytes = decodeDataUriToByteArray(dataUriOrBase64) ?: return null
    return runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
}

private fun compressImageToJpegBytes(context: Context, uri: Uri?, bitmap: Bitmap?, maxDim: Int = 820, quality: Int = 70): ByteArray? {
    return runCatching {
        val rawBmp = when {
            bitmap != null -> bitmap
            uri != null -> context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            else -> null
        } ?: return null
        val ratio = minOf(maxDim.toFloat() / rawBmp.width.coerceAtLeast(1), maxDim.toFloat() / rawBmp.height.coerceAtLeast(1), 1f)
        val scaled = if (ratio < 1f) Bitmap.createScaledBitmap(rawBmp, (rawBmp.width * ratio).toInt().coerceAtLeast(1), (rawBmp.height * ratio).toInt().coerceAtLeast(1), true) else rawBmp
        ByteArrayOutputStream().also { scaled.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(25, 95), it) }.toByteArray()
    }.getOrNull()
}

private fun decodeAudioDataUriToFile(context: Context, mediaUrl: String, msgId: String): File? {
    if (!mediaUrl.startsWith("data:audio")) return null
    return runCatching {
        val base64Part = mediaUrl.substringAfter("base64,", "")
        if (base64Part.isBlank()) return null
        val decodedBytes = Base64.decode(base64Part, Base64.DEFAULT)
        val playDir = File(context.cacheDir, "pivo_voice_play").apply { if (!exists()) mkdirs() }
        File(playDir, "play_${msgId.replace(Regex("[^a-zA-Z0-9_]"), "_")}.m4a").apply { writeBytes(decodedBytes) }
    }.getOrNull()
}

private fun extractReactionsMap(msgMap: HashMap<String, Any>): Map<String, String> {
    val raw = msgMap["reactions"] as? Map<*, *> ?: return emptyMap()
    return raw.entries.mapNotNull { (k, v) ->
        val key = k?.toString().orEmpty()
        val value = v?.toString().orEmpty()
        if (key.isNotBlank() && value.isNotBlank()) key to value else null
    }.toMap()
}

private fun extractMessageTimestamp(msgMap: HashMap<String, Any>): Long {
    val raw = msgMap["timestamp"] ?: msgMap["createdAt"] ?: msgMap["time"] ?: msgMap["sentAt"]
    return when (raw) {
        is Number -> raw.toLong()
        is com.google.firebase.Timestamp -> raw.toDate().time
        is String -> raw.toLongOrNull() ?: 0L
        else -> 0L
    }
}

private fun getDayIdentifier(timestamp: Long): String =
    if (timestamp <= 0L) "" else SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

private fun formatSmartDayHeader(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val nowCal = Calendar.getInstance()
    val msgCal = Calendar.getInstance().apply { timeInMillis = timestamp }
    if (nowCal.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR) && nowCal.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)) return "Today"
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (yesterdayCal.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR) && yesterdayCal.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)) return "Yesterday"
    return SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(timestamp))
}

private fun formatMessageClockTime(timestamp: Long): String =
    if (timestamp <= 0L) "" else SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(timestamp))
