package com.pivo.app.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.LruCache
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MapsUgc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object PivoAppLanguage {
    private const val PREFS_NAME = "pivo_app_prefs"
    private const val KEY_LANG = "selected_lang_code"

    private val _currentLangCode = MutableStateFlow("en")
    val currentLangCode: StateFlow<String> = _currentLangCode

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG, "en") ?: "en"
        _currentLangCode.value = saved
    }

    fun setLanguage(context: Context, code: String) {
        _currentLangCode.value = code
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, code)
            .apply()
    }
}

private object SuggestionCooldownManager {
    private const val PREF_NAME = "pivo_feed_suggestion_prefs"
    private const val KEY_LAST_SHOWN = "last_suggestion_timestamp"
    private const val KEY_NEXT_INTERVAL_DAYS = "next_suggestion_interval_days"

    fun shouldShowSuggestions(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getLong(KEY_LAST_SHOWN, 0L)
        val intervalDays = prefs.getInt(KEY_NEXT_INTERVAL_DAYS, 3)

        val now = System.currentTimeMillis()
        val requiredMillis = intervalDays * 24L * 60L * 60L * 1000L

        if (lastShown == 0L || (now - lastShown) >= requiredMillis) {
            val nextRandomDays = if (Random.nextBoolean()) 3 else 4
            prefs.edit()
                .putLong(KEY_LAST_SHOWN, now)
                .putInt(KEY_NEXT_INTERVAL_DAYS, nextRandomDays)
                .apply()
            return true
        }
        return false
    }
}

// ---- Phone ke system Dark / Light mode ke colors ----
@Immutable
private data class FeedColors(
    val isDark: Boolean,
    val background: List<Color>,
    val solidBg: Color,
    val card: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val sheet: Color,
    val chip: Color,
    val rowBg: Color,
    val mediaBg: Color,
    val accent: Color,
    val captionText: Color,
    val tagText: Color
)

private val DarkFeedColors = FeedColors(
    isDark = true,
    background = listOf(Color(0xFF1D0E30), VoidBlack, Color(0xFF140B26), VoidBlack),
    solidBg = VoidBlack,
    card = Color(0xFF161124).copy(alpha = 0.92f),
    border = Color.White.copy(alpha = 0.12f),
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    sheet = CosmicSurface,
    chip = Color(0xFF272235),
    rowBg = VoidBlack.copy(alpha = 0.6f),
    mediaBg = Color.Black.copy(alpha = 0.35f),
    accent = Color(0xFFD8B4FE),
    captionText = Color(0xFFE5E7EB),
    tagText = Color(0xFFE879F9)
)

private val LightFeedColors = FeedColors(
    isDark = false,
    background = listOf(Color.White, Color(0xFFFAF8FF), Color.White),
    solidBg = Color.White,
    card = Color.White,
    border = Color(0xFF1F1633).copy(alpha = 0.10f),
    textPrimary = Color(0xFF17121F),
    textSecondary = Color(0xFF6B6478),
    sheet = Color.White,
    chip = Color(0xFFF1EDF8),
    rowBg = Color(0xFFF5F2FA),
    mediaBg = Color(0xFFF1EDF8),
    accent = Color(0xFF7C3AED),
    captionText = Color(0xFF2B2436),
    tagText = Color(0xFFC026D3)
)

private val LocalFeedColors = staticCompositionLocalOf { DarkFeedColors }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Immutable
private data class FeedCommentItem(
    val id: String,
    val authorUsername: String,
    val text: String,
    val timestampLabel: String
)

@Immutable
private data class UnifiedFeedEntry(
    val docId: String,
    val collectionName: String,
    val isReelVideo: Boolean,
    val authorUid: String,
    val authorUsername: String,
    val authorAvatar: String,
    val isVerified: Boolean,
    val subMetaLabel: String,
    val createdAt: Long,
    val mediaUrl: String,
    val thumbnailUrl: String,
    val caption: String,
    val overlayText: String,
    val overlayOffsetX: Float,
    val overlayOffsetY: Float,
    val overlayColor: Color,
    val overlaySizeSp: Float,
    val likedByList: List<String>,
    val likesLabel: String,
    val rawComments: List<*>
)

@Immutable
private data class SelectedPostMenuData(
    val postId: String,
    val collectionName: String,
    val authorUid: String,
    val authorUsername: String,
    val caption: String,
    val canDeleteOrEdit: Boolean,
    val isSaved: Boolean,
    val isFollowingAuthor: Boolean
)

private fun pushPivoNotification(
    firestore: FirebaseFirestore,
    recipientId: String,
    actorId: String,
    actorUsername: String,
    actorAvatarUrl: String,
    type: PivoNotificationType,
    message: String,
    targetId: String = "",
    targetMediaUrl: String = ""
) {
    if (recipientId.isBlank() || actorId.isBlank() || recipientId == actorId) return
    val notifId = UUID.randomUUID().toString()
    val doc = hashMapOf(
        "id" to notifId,
        "recipientId" to recipientId,
        "actorId" to actorId,
        "actorUsername" to actorUsername.ifBlank { "pivo_user" },
        "actorAvatarUrl" to actorAvatarUrl,
        "type" to type.wireValue,
        "title" to "",
        "message" to message,
        "targetId" to targetId,
        "targetMediaUrl" to targetMediaUrl,
        "isRead" to false,
        "createdAt" to System.currentTimeMillis()
    )
    firestore.collection("pivo_notifications").document(notifId).set(doc)
}

// Sirf string check karta hai. Pehle yahan har recomposition par poori image decode hoti thi.
private fun isInlineImage(url: String): Boolean {
    val clean = url.trim()
    if (clean.startsWith("http")) return false
    return clean.startsWith("data:image") ||
        clean.contains("base64,") ||
        (clean.length > 100 && listOf("/9j/", "iVBOR", "R0lGOD", "UklGR").any { clean.startsWith(it) })
}

private fun isSupportedMediaUrl(url: String): Boolean =
    url.trim().startsWith("http") || isInlineImage(url)

private object FeedBitmapCache : LruCache<String, Bitmap>(
    (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt()
) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
}

private fun decodeBase64Sampled(raw: String, maxPx: Int): Bitmap? {
    return try {
        val clean = raw.trim()
        val pureBase64 = if (clean.contains("base64,")) clean.substringAfter("base64,") else clean
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        var sample = 1
        while (maxOf(options.outWidth, options.outHeight) / sample > maxPx) sample *= 2
        options.inJustDecodeBounds = false
        options.inSampleSize = sample
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    } catch (_: Exception) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }
}

// Base64 image background thread par decode hoti hai aur cache mein rehti hai.
@Composable
private fun rememberBase64Bitmap(raw: String, maxPx: Int): Bitmap? {
    val key = remember(raw, maxPx) { "$maxPx:$raw" }
    var bitmap by remember(key) { mutableStateOf<Bitmap?>(FeedBitmapCache.get(key)) }
    LaunchedEffect(key) {
        if (bitmap == null && isInlineImage(raw)) {
            bitmap = withContext(Dispatchers.Default) {
                decodeBase64Sampled(raw, maxPx)?.also { FeedBitmapCache.put(key, it) }
            }
        }
    }
    return bitmap
}

private fun isVideoUrl(url: String): Boolean {
    val lower = url.lowercase(Locale.ROOT)
    return lower.contains("/video/upload/") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mov") ||
        lower.endsWith(".webm")
}

private fun buildPreStyledCaption(username: String, caption: String, feed: FeedColors): AnnotatedString {
    if (caption.isBlank()) return AnnotatedString("")
    return buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = feed.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        ) {
            append("$username • ")
        }
        caption.split(" ").forEach { word ->
            val isTag = word.startsWith("#") || word.startsWith("@")
            withStyle(
                SpanStyle(
                    color = if (isTag) feed.tagText else feed.captionText,
                    fontSize = 12.5.sp
                )
            ) {
                append("$word ")
            }
        }
    }
}

// Firestore colors may be Compose packed values or old toArgb() values.
private fun decodeStoredColor(raw: Long): Color {
    if (raw in Int.MIN_VALUE.toLong()..0xFFFFFFFFL) return Color(raw.toInt())
    val packed = raw.toULong()
    return if ((packed and 0x3FUL) < 18UL) Color(packed) else Color.White
}

private fun mapToPivoStoryItem(
    storyMap: Map<String, Any>,
    overrideUsername: String? = null,
    overrideAvatar: String? = null
): PivoStoryItem {
    val storyId = storyMap["storyId"]?.toString().orEmpty().ifBlank {
        storyMap.hashCode().toString()
    }
    val userId = storyMap["userId"]?.toString()
        ?: storyMap["uid"]?.toString()
        .orEmpty()
    val uname = overrideUsername?.ifBlank { null }
        ?: storyMap["username"]?.toString()
        ?: "pivo_user"
    val avatar = overrideAvatar?.ifBlank { null }
        ?: storyMap["avatarUrl"]?.toString()
        ?: storyMap["photoUrl"]?.toString()
        .orEmpty()
    val mediaUrl = (storyMap["mediaUrl"]?.toString()
        ?: storyMap["imageUrl"]?.toString()
        .orEmpty()).trim()
    val mediaType = storyMap["mediaType"]?.toString().orEmpty().ifBlank {
        if (mediaUrl.lowercase(Locale.ROOT).contains("/video/upload/")) "video" else "image"
    }
    val videoUri = (storyMap["videoUri"]?.toString()
        ?: if (mediaType == "video") mediaUrl else "").trim()
    val durationSec = ((storyMap["durationSec"] as? Number)?.toInt() ?: 15).coerceIn(15, 60)

    val caption = storyMap["caption"]?.toString()
        ?: storyMap["text"]?.toString()
        .orEmpty()
    val location = storyMap["location"]?.toString().orEmpty()
    val filterName = storyMap["filterName"]?.toString().orEmpty().ifBlank { "Original" }
    val songTitle = storyMap["songTitle"]?.toString().orEmpty()
    val songArtist = storyMap["songArtist"]?.toString().orEmpty()
    val songPreviewUrl = storyMap["songPreviewUrl"]?.toString().orEmpty()

    val rawThemeColors = (storyMap["themeColors"] as? List<*>)?.mapNotNull { entry ->
        when (entry) {
            is Number -> decodeStoredColor(entry.toLong())
            is String -> entry.toLongOrNull()?.let { decodeStoredColor(it) }
            else -> null
        }
    }.orEmpty()

    val themeColors = if (rawThemeColors.size >= 2) {
        rawThemeColors
    } else {
        listOf(Color(0xFF1A0B2E), Color(0xFF6D28D9), Color(0xFFEC4899))
    }

    val accentColor = when (val acc = storyMap["accentColor"]) {
        is Number -> decodeStoredColor(acc.toLong())
        is String -> acc.toLongOrNull()?.let { decodeStoredColor(it) } ?: Color(0xFFF472B6)
        else -> Color(0xFFF472B6)
    }

    val textColor = when (val tc = storyMap["textColor"]) {
        is Number -> decodeStoredColor(tc.toLong())
        is String -> tc.toLongOrNull()?.let { decodeStoredColor(it) } ?: Color.White
        else -> Color.White
    }

    val fontSizeSp = ((storyMap["fontSizeSp"] as? Number)?.toFloat() ?: 22f).coerceIn(14f, 36f)
    val isSerif = storyMap["isSerif"] as? Boolean ?: false
    val createdAt = (storyMap["createdAt"] as? Number)?.toLong()
        ?: (storyMap["timestamp"] as? Number)?.toLong()
        ?: System.currentTimeMillis()

    return PivoStoryItem(
        storyId = storyId,
        userId = userId,
        username = uname,
        avatarUrl = avatar,
        mediaUrl = mediaUrl,
        mediaType = mediaType,
        videoUri = videoUri,
        durationSec = durationSec,
        caption = caption,
        location = location,
        filterName = filterName,
        songTitle = songTitle,
        songArtist = songArtist,
        songPreviewUrl = songPreviewUrl,
        themeColors = themeColors,
        accentColor = accentColor,
        textColor = textColor,
        fontSizeSp = fontSizeSp,
        isSerif = isSerif,
        createdAt = createdAt
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenReels: (String?) -> Unit = {},
    onOpenMessages: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenCreateStory: () -> Unit = {},
    onOpenUserProfile: (String) -> Unit = {},
    onSelectBottomRoute: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val authUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }
    val feedListState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    val isDark = isSystemInDarkTheme()
    val feed = if (isDark) DarkFeedColors else LightFeedColors
    val seenPostKeys = remember { HashSet<String>() }
    val doubleTapLikedIds = remember { HashSet<String>() }

    var isRefreshingFeed by remember { mutableStateOf(false) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var unreadNotificationsCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        PivoAppLanguage.init(context)
    }

    val langCode by PivoAppLanguage.currentLangCode.collectAsState()

    val postsFlow = remember { repository.getAllPostsFlow().catch { emit(ArrayList()) } }
    val rawRepoPosts: ArrayList<HashMap<String, Any>> by postsFlow.collectAsState(initial = ArrayList())

    var extraPostsDocs by remember { mutableStateOf(ArrayList<HashMap<String, Any>>()) }
    var rawReelsDocs by remember { mutableStateOf(ArrayList<HashMap<String, Any>>()) }
    var liveDirectAvatarUrl by remember { mutableStateOf("") }

    val storiesFlow = remember { repository.getAllStoriesFlow().catch { emit(ArrayList()) } }
    val rawStories: ArrayList<HashMap<String, Any>> by storiesFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    val currentUid = remember(authUid, currentUser) {
        authUid.ifBlank { currentUser?.uid.orEmpty() }
    }

    var savedPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var hiddenPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isFeedMuted by remember { mutableStateOf(false) }

    fun triggerRealTimeRefresh() {
        if (isRefreshingFeed) return
        scope.launch {
            isRefreshingFeed = true
            try {
                val postsSnap = firestore.collection("posts").limit(40).get().await()
                val fetchedPosts = ArrayList<HashMap<String, Any>>()
                postsSnap.documents.forEach { d ->
                    val data = d.data
                    if (data != null) {
                        val copy = HashMap<String, Any>(data)
                        copy["docId"] = d.id
                        copy["__col"] = "posts"
                        fetchedPosts.add(copy)
                    }
                }
                extraPostsDocs = fetchedPosts

                val mergedReels = ArrayList<HashMap<String, Any>>()
                for (reelCol in listOf("pivo_reels", "reels")) {
                    val reelSnap = firestore.collection(reelCol).limit(40).get().await()
                    reelSnap.documents.forEach { d ->
                        val data = d.data
                        if (data != null) {
                            val copy = HashMap<String, Any>(data)
                            copy["docId"] = d.id
                            copy["__col"] = reelCol
                            mergedReels.add(copy)
                        }
                    }
                }
                rawReelsDocs = mergedReels

                if (currentUid.isNotBlank()) {
                    val userDoc = firestore.collection("users").document(currentUid).get().await()
                    if (userDoc.exists()) {
                        val av = (userDoc.get("avatarUrl")?.toString()
                            ?: userDoc.get("photoUrl")?.toString()
                            ?: userDoc.get("avatar")?.toString()
                            .orEmpty()).trim()
                        if (av.isNotBlank()) {
                            liveDirectAvatarUrl = av
                        }
                    }

                    val pivoUserDoc = firestore.collection("pivo_users").document(currentUid).get().await()
                    val rawSaved = pivoUserDoc.get("savedPosts") as? List<*> ?: emptyList<Any>()
                    savedPostIds = rawSaved.mapNotNull { it?.toString() }.toSet()
                }

                refreshNonce += 1
                feedListState.scrollToItem(0)
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Refresh failed", Toast.LENGTH_SHORT).show()
            } finally {
                isRefreshingFeed = false
            }
        }
    }

    DisposableEffect(currentUid, refreshNonce) {
        val listeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()

        listeners += firestore.collection("posts")
            .limit(40)
            .addSnapshotListener { snap, _ ->
                val list = ArrayList<HashMap<String, Any>>()
                snap?.documents?.forEach { d ->
                    val data = d.data
                    if (data != null) {
                        val copy = HashMap<String, Any>(data)
                        copy["docId"] = d.id
                        copy["__col"] = "posts"
                        list.add(copy)
                    }
                }
                extraPostsDocs = list
            }

        for (reelCol in listOf("pivo_reels", "reels")) {
            listeners += firestore.collection(reelCol)
                .limit(40)
                .addSnapshotListener { snap, _ ->
                    val list = ArrayList<HashMap<String, Any>>()
                    snap?.documents?.forEach { d ->
                        val data = d.data
                        if (data != null) {
                            val copy = HashMap<String, Any>(data)
                            copy["docId"] = d.id
                            copy["__col"] = reelCol
                            list.add(copy)
                        }
                    }
                    val merged = ArrayList<HashMap<String, Any>>()
                    merged.addAll(rawReelsDocs.filter { it["__col"] != reelCol })
                    merged.addAll(list)
                    rawReelsDocs = merged
                }
        }

        if (currentUid.isNotBlank()) {
            listeners += firestore.collection("users").document(currentUid)
                .addSnapshotListener { doc, _ ->
                    if (doc != null && doc.exists()) {
                        val av = (doc.get("avatarUrl")?.toString()
                            ?: doc.get("photoUrl")?.toString()
                            ?: doc.get("avatar")?.toString()
                            .orEmpty()).trim()
                        if (av.isNotBlank()) {
                            liveDirectAvatarUrl = av
                        }
                    }
                }

            listeners += firestore.collection("pivo_notifications")
                .whereEqualTo("recipientId", currentUid)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snap, _ ->
                    unreadNotificationsCount = snap?.size() ?: 0
                }
        }

        onDispose {
            listeners.forEach { it.remove() }
        }
    }

    val effectiveCurrentAvatar = remember(liveDirectAvatarUrl, currentUser) {
        liveDirectAvatarUrl.ifBlank { currentUser?.avatarUrl.orEmpty() }.trim()
    }

    val myUsername = remember(currentUser) {
        currentUser?.username?.ifBlank { "pivo_user" } ?: "pivo_user"
    }

    var showSuggestedUsersCard by remember {
        mutableStateOf(SuggestionCooldownManager.shouldShowSuggestions(context))
    }

    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_users").document(currentUid)
            .addSnapshotListener { doc, _ ->
                val rawSaved = doc?.get("savedPosts") as? List<*> ?: emptyList<Any>()
                savedPostIds = rawSaved.mapNotNull { it?.toString() }.toSet()
            }
        onDispose { sub.remove() }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activePostMenu by remember { mutableStateOf<SelectedPostMenuData?>(null) }
    var deleteConfirmPost by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editCaptionPost by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editCaptionDraft by remember { mutableStateOf("") }

    var activeCommentEntry by remember { mutableStateOf<UnifiedFeedEntry?>(null) }
    val comments = remember { mutableStateListOf<FeedCommentItem>() }
    var commentDraft by remember { mutableStateOf("") }

    var activeShareEntry by remember { mutableStateOf<UnifiedFeedEntry?>(null) }
    var sentToUids by remember { mutableStateOf<Set<String>>(emptySet()) }

    var viewerStories by remember { mutableStateOf<List<PivoStoryItem>>(emptyList()) }
    var viewerStartIndex by remember { mutableIntStateOf(0) }
    var showStoryViewer by remember { mutableStateOf(false) }

    var showStudioEditor by remember { mutableStateOf(false) }
    var editorInitialMode by remember { mutableStateOf("post") }

    var totalDragX by remember { mutableFloatStateOf(0f) }

    // Light mode mein status bar ke icons dark. Story viewer / editor khule hon to light.
    val view = LocalView.current
    val darkBarIcons = !isDark && !showStoryViewer && !showStudioEditor
    DisposableEffect(darkBarIcons) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val oldStatus = controller?.isAppearanceLightStatusBars ?: false
        val oldNavigation = controller?.isAppearanceLightNavigationBars ?: false
        controller?.isAppearanceLightStatusBars = darkBarIcons
        controller?.isAppearanceLightNavigationBars = darkBarIcons
        onDispose {
            controller?.isAppearanceLightStatusBars = oldStatus
            controller?.isAppearanceLightNavigationBars = oldNavigation
        }
    }

    val forYouLabel = when (langCode) {
        "hi" -> "आपके लिए"
        "bn" -> "আপনার জন্য"
        "mr" -> "तुमच्यासाठी"
        "gu" -> "તમારા માટે"
        "pa" -> "ਤੁਹਾਡੇ ਲਈ"
        else -> "For You"
    }
    val followingLabel = when (langCode) {
        "hi" -> "फ़ॉलोइंग"
        "bn" -> "অনুসরণ করছেন"
        "mr" -> "फॉलोइंग"
        "gu" -> "ફોલોઇંગ"
        "pa" -> "ਫਾਲੋਇੰਗ"
        else -> "Following"
    }
    val yourStoryLabel = when (langCode) {
        "hi" -> "आपकी स्टोरी"
        "bn" -> "আপনার স্টোরি"
        "mr" -> "तुमची स्टोरी"
        else -> "Your story"
    }

    val usersByIdMap = remember(allUsers) {
        allUsers.associateBy { it.uid }
    }

    val myFollowingSet = remember(currentUser) {
        currentUser?.followingList?.toSet() ?: emptySet()
    }

    val followingUsersList = remember(allUsers, myFollowingSet) {
        allUsers.filter { myFollowingSet.contains(it.uid) }
    }

    val suggestedUsersList = remember(allUsers, myFollowingSet, currentUid) {
        allUsers
            .filter { it.uid.isNotBlank() && it.uid != currentUid && !myFollowingSet.contains(it.uid) }
            .take(10)
    }

    val activeStories = remember(rawStories) {
        val nowMs = System.currentTimeMillis()
        val cutoff24h = nowMs - 24L * 60L * 60L * 1000L
        rawStories.filter { storyMap ->
            val created = (storyMap["createdAt"] as? Number)?.toLong()
                ?: (storyMap["timestamp"] as? Number)?.toLong()
                ?: 0L
            val expires = (storyMap["expiresAt"] as? Number)?.toLong()
                ?: (created + 24L * 60L * 60L * 1000L)
            created > cutoff24h && expires > nowMs
        }
    }

    val myActiveStories = remember(activeStories, currentUid, currentUser, effectiveCurrentAvatar) {
        activeStories
            .filter { storyMap ->
                val uid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                uid == currentUid
            }
            .sortedBy {
                (it["createdAt"] as? Number)?.toLong()
                    ?: (it["timestamp"] as? Number)?.toLong()
                    ?: 0L
            }
            .map {
                mapToPivoStoryItem(
                    storyMap = it,
                    overrideUsername = currentUser?.username,
                    overrideAvatar = effectiveCurrentAvatar
                )
            }
    }

    val allFollowingStories = remember(activeStories, myFollowingSet, currentUid, usersByIdMap) {
        activeStories
            .filter { storyMap ->
                val storyUid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                storyUid.isNotBlank() &&
                    storyUid != currentUid &&
                    myFollowingSet.contains(storyUid)
            }
            .sortedBy {
                (it["createdAt"] as? Number)?.toLong()
                    ?: (it["timestamp"] as? Number)?.toLong()
                    ?: 0L
            }
            .map { storyMap ->
                val storyUid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                val author = usersByIdMap[storyUid]
                mapToPivoStoryItem(
                    storyMap = storyMap,
                    overrideUsername = author?.username,
                    overrideAvatar = author?.avatarUrl
                )
            }
    }

    val followingStoryRingItems = remember(allFollowingStories) {
        allFollowingStories.distinctBy { it.userId }
    }

    val combinedPostMaps = remember(rawRepoPosts, extraPostsDocs) {
        val list = ArrayList<HashMap<String, Any>>(rawRepoPosts.size + extraPostsDocs.size)
        for (p in rawRepoPosts) {
            val copy = HashMap<String, Any>(p)
            if (!copy.containsKey("__col")) copy["__col"] = "pivo_posts"
            list.add(copy)
        }
        list.addAll(extraPostsDocs)
        list
    }

    val unifiedFeedEntries = remember(
        combinedPostMaps,
        rawReelsDocs,
        selectedTab,
        myFollowingSet,
        usersByIdMap,
        currentUid,
        effectiveCurrentAvatar,
        hiddenPostIds,
        refreshNonce
    ) {
        val combined = ArrayList<UnifiedFeedEntry>(combinedPostMaps.size + rawReelsDocs.size)
        val seenKeys = HashSet<String>()

        for (postMap in combinedPostMaps) {
            val colName = postMap["__col"]?.toString() ?: "pivo_posts"
            val pid = (postMap["postId"]?.toString() ?: postMap["docId"]?.toString()).orEmpty()
            if (pid.isBlank() || hiddenPostIds.contains(pid)) continue

            val authorUid = (postMap["userId"]?.toString()
                ?: postMap["uid"]?.toString()
                ?: postMap["authorId"]?.toString()).orEmpty()
            val authorObj = usersByIdMap[authorUid]
            val isPrivate = authorObj?.isPrivate ?: (postMap["isPrivate"] as? Boolean ?: false)
            val isMine = currentUid.isNotBlank() && authorUid == currentUid
            val isFollowed = myFollowingSet.contains(authorUid)

            val allowed = if (selectedTab == 1) (isMine || isFollowed) else (isMine || isFollowed || !isPrivate)
            if (!allowed) continue

            val mediaUrl = (postMap["mediaUrl"]?.toString()
                ?: postMap["imageUrl"]?.toString()
                ?: postMap["photoUrl"]?.toString()
                .orEmpty()).trim()

            val dedupeKey = "${authorUid}_${mediaUrl.take(64)}_${postMap["caption"]?.toString().orEmpty().take(24)}"
            if (!seenKeys.add(dedupeKey)) continue

            val likedBy = (postMap["likes"] as? List<*>)?.mapNotNull { it as? String }
                ?: (postMap["likedBy"] as? List<*>)?.mapNotNull { it as? String }
                ?: emptyList()
            val createdTimestamp = (postMap["createdAt"] as? Number)?.toLong()
                ?: (postMap["timestamp"] as? Number)?.toLong() ?: 0L
            val uname = authorObj?.username?.ifBlank { null }
                ?: postMap["username"]?.toString()
                ?: postMap["authorUsername"]?.toString()
                ?: "pivo_user"
            val loc = postMap["location"]?.toString().orEmpty()
            val rawCap = postMap["caption"]?.toString()
                ?: postMap["content"]?.toString()
                ?: postMap["text"]?.toString()
                ?: postMap["description"]?.toString().orEmpty()
            val lCount = (postMap["likesCount"] as? Number)?.toInt() ?: likedBy.size

            val resolvedAvatar = if (isMine && effectiveCurrentAvatar.isNotBlank()) {
                effectiveCurrentAvatar
            } else {
                authorObj?.avatarUrl?.ifBlank { null }
                    ?: postMap["authorAvatar"]?.toString()
                    ?: postMap["avatarUrl"]?.toString()
                    .orEmpty()
            }

            combined.add(
                UnifiedFeedEntry(
                    docId = pid,
                    collectionName = colName,
                    isReelVideo = isVideoUrl(mediaUrl),
                    authorUid = authorUid,
                    authorUsername = uname,
                    authorAvatar = resolvedAvatar,
                    isVerified = authorObj?.isVerified ?: (postMap["isVerified"] as? Boolean ?: false),
                    subMetaLabel = if (loc.isNotBlank()) "$loc • ${formatPostTimeAgo(createdTimestamp)}" else formatPostTimeAgo(createdTimestamp),
                    createdAt = createdTimestamp,
                    mediaUrl = mediaUrl,
                    thumbnailUrl = mediaUrl,
                    caption = rawCap,
                    overlayText = postMap["overlayText"]?.toString().orEmpty(),
                    overlayOffsetX = (postMap["overlayOffsetX"] as? Number)?.toFloat() ?: 0f,
                    overlayOffsetY = (postMap["overlayOffsetY"] as? Number)?.toFloat() ?: 0f,
                    overlayColor = when (val oc = postMap["overlayColor"]) {
                        is Number -> decodeStoredColor(oc.toLong())
                        else -> Color.White
                    },
                    overlaySizeSp = ((postMap["overlaySizeSp"] as? Number)?.toFloat() ?: 20f).coerceIn(14f, 34f),
                    likedByList = likedBy,
                    likesLabel = "${formatLikesShort(lCount)} likes",
                    rawComments = postMap["comments"] as? List<*> ?: emptyList<Any>()
                )
            )
        }

        for (reelMap in rawReelsDocs) {
            val colName = reelMap["__col"]?.toString() ?: "pivo_reels"
            val rid = (reelMap["docId"]?.toString()
                ?: reelMap["reelId"]?.toString()).orEmpty()
            if (rid.isBlank() || hiddenPostIds.contains(rid)) continue

            val authorUid = (reelMap["userId"]?.toString()
                ?: reelMap["uid"]?.toString()
                ?: reelMap["authorId"]?.toString()).orEmpty()
            val authorObj = usersByIdMap[authorUid]
            val isMine = currentUid.isNotBlank() && authorUid == currentUid
            val isFollowed = myFollowingSet.contains(authorUid)

            if (selectedTab == 1 && !isMine && !isFollowed) continue

            val videoUrl = (reelMap["videoUrl"]?.toString()
                ?: reelMap["mediaUrl"]?.toString().orEmpty()).trim()
            val thumbUrl = (reelMap["thumbnailUrl"]?.toString().orEmpty()).ifBlank { videoUrl }
            if (!isSupportedMediaUrl(videoUrl) && !isSupportedMediaUrl(thumbUrl)) continue

            val dedupeKey = "reel_${authorUid}_${videoUrl.take(64)}"
            if (!seenKeys.add(dedupeKey)) continue

            val likedBy = (reelMap["likes"] as? List<*>)?.mapNotNull { it as? String }
                ?: (reelMap["likedBy"] as? List<*>)?.mapNotNull { it as? String }
                ?: emptyList()
            val createdTimestamp = (reelMap["createdAt"] as? Number)?.toLong()
                ?: (reelMap["timestamp"] as? Number)?.toLong() ?: 0L
            val uname = authorObj?.username?.ifBlank { null }
                ?: reelMap["username"]?.toString()
                ?: reelMap["authorUsername"]?.toString()
                ?: "pivo_creator"
            val loc = reelMap["category"]?.toString().orEmpty()
            val rawCap = reelMap["caption"]?.toString()
                ?: reelMap["description"]?.toString().orEmpty()
            val lCount = (reelMap["likesCount"] as? Number)?.toInt() ?: likedBy.size

            val resolvedAvatar = if (isMine && effectiveCurrentAvatar.isNotBlank()) {
                effectiveCurrentAvatar
            } else {
                authorObj?.avatarUrl?.ifBlank { null }
                    ?: reelMap["authorAvatar"]?.toString()
                    ?: reelMap["avatarUrl"]?.toString()
                    .orEmpty()
            }

            combined.add(
                UnifiedFeedEntry(
                    docId = rid,
                    collectionName = colName,
                    isReelVideo = true,
                    authorUid = authorUid,
                    authorUsername = uname,
                    authorAvatar = resolvedAvatar,
                    isVerified = authorObj?.isVerified ?: (reelMap["isVerified"] as? Boolean ?: false),
                    subMetaLabel = if (loc.isNotBlank()) "$loc • ${formatPostTimeAgo(createdTimestamp)}" else formatPostTimeAgo(createdTimestamp),
                    createdAt = createdTimestamp,
                    mediaUrl = videoUrl.ifBlank { thumbUrl },
                    thumbnailUrl = thumbUrl,
                    caption = rawCap,
                    overlayText = "",
                    overlayOffsetX = 0f,
                    overlayOffsetY = 0f,
                    overlayColor = Color.White,
                    overlaySizeSp = 20f,
                    likedByList = likedBy,
                    likesLabel = "${formatLikesShort(lCount)} likes",
                    rawComments = reelMap["comments"] as? List<*> ?: emptyList<Any>()
                )
            )
        }

        combined.sortByDescending { it.createdAt }
        // Same key do baar aaye to LazyColumn crash karta hai.
        combined.distinctBy { "${it.collectionName}_${it.docId}" }
    }

    var activeAutoPlayIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(feedListState) {
        snapshotFlow {
            val layoutInfo = feedListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                -1
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                val feedVisible = visibleItems.filter { it.index >= 2 }
                val closest = feedVisible.minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }
                if (closest != null) closest.index - 2 else -1
            }
        }
            .distinctUntilChanged()
            .collectLatest { candidateIndex ->
                if (candidateIndex == -1) {
                    activeAutoPlayIndex = -1
                } else {
                    delay(180L)
                    activeAutoPlayIndex = candidateIndex
                }
            }
    }

    val pinkMagenta = Color(0xFFEC4899)
    val neonPurple = Color(0xFF8B5CF6)
    val cardSurface = feed.card
    val borderSubtle = feed.border

    val ambientBgBrush = remember(isDark) { Brush.verticalGradient(colors = feed.background) }

    fun toggleLike(item: UnifiedFeedEntry, isLiked: Boolean) {
        if (item.docId.isBlank() || currentUid.isBlank()) return
        if (isLiked) doubleTapLikedIds.remove(item.docId)
        scope.launch {
            try {
                val docRef = firestore.collection(item.collectionName).document(item.docId)
                if (isLiked) {
                    docRef.update(
                        "likes", FieldValue.arrayRemove(currentUid),
                        "likesCount", FieldValue.increment(-1L)
                    ).await()
                } else {
                    docRef.update(
                        "likes", FieldValue.arrayUnion(currentUid),
                        "likesCount", FieldValue.increment(1L)
                    ).await()
                    pushPivoNotification(
                        firestore = firestore,
                        recipientId = item.authorUid,
                        actorId = currentUid,
                        actorUsername = myUsername,
                        actorAvatarUrl = effectiveCurrentAvatar,
                        type = PivoNotificationType.LIKE,
                        message = if (item.isReelVideo) "liked your reel." else "liked your post.",
                        targetId = item.docId,
                        targetMediaUrl = item.thumbnailUrl
                    )
                }
            } catch (e: Exception) {
                doubleTapLikedIds.remove(item.docId)
                Toast.makeText(context, e.message ?: "Like failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    CompositionLocalProvider(LocalFeedColors provides feed) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ambientBgBrush)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { totalDragX = 0f },
                        onHorizontalDrag = { _, dragAmount -> totalDragX += dragAmount },
                        onDragEnd = {
                            if (totalDragX > 150f) {
                                onOpenCreateStory()
                            } else if (totalDragX < -150f) {
                                onOpenMessages()
                            }
                            totalDragX = 0f
                        }
                    )
                }
        ) {
            PullToRefreshBox(
                isRefreshing = isRefreshingFeed,
                onRefresh = { triggerRealTimeRefresh() },
                state = pullToRefreshState,
                modifier = Modifier.fillMaxSize(),
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = isRefreshingFeed,
                        containerColor = feed.sheet,
                        color = Color(0xFFB026FF),
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            ) {
                LazyColumn(
                    state = feedListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "top_header", contentType = "top_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .shadow(8.dp, RoundedCornerShape(10.dp), ambientColor = pinkMagenta)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFF472B6),
                                                    Color(0xFFA855F7),
                                                    Color(0xFF6366F1)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "P",
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Text(
                                    text = "PIVO",
                                    color = feed.textPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(feed.chip)
                                        .border(1.dp, borderSubtle, CircleShape)
                                        .padding(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(forYouLabel, followingLabel).forEachIndexed { idx, label ->
                                        val isSelected = selectedTab == idx
                                        val selection by animateFloatAsState(
                                            targetValue = if (isSelected) 1f else 0f,
                                            animationSpec = tween(220),
                                            label = "feed_tab"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            Color(0xFFEC4899).copy(alpha = selection),
                                                            Color(0xFF9333EA).copy(alpha = selection)
                                                        )
                                                    )
                                                )
                                                .pivoPressBounce(pressedScale = 0.95f) { selectedTab = idx }
                                                .padding(horizontal = 9.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = lerp(feed.textSecondary, Color.White, selection),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        editorInitialMode = "post"
                                        showStudioEditor = true
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Create Post or Reel",
                                        tint = feed.textPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Box(contentAlignment = Alignment.TopEnd) {
                                    IconButton(
                                        onClick = onOpenNotifications,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (unreadNotificationsCount > 0) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Notifications",
                                            tint = if (unreadNotificationsCount > 0) pinkMagenta else feed.textPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    if (unreadNotificationsCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = (-2).dp, y = 4.dp)
                                                .clip(CircleShape)
                                                .background(pinkMagenta)
                                                .border(1.dp, feed.solidBg, CircleShape)
                                                .padding(horizontal = 4.dp, vertical = 1.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (unreadNotificationsCount > 99) "99+" else "$unreadNotificationsCount",
                                                color = Color.White,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = onOpenMessages,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MapsUgc,
                                        contentDescription = "Chats",
                                        tint = feed.textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "stories_bar", contentType = "stories_bar") {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "your_story_slot") {
                                val hasActiveStory = myActiveStories.isNotEmpty()
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.pivoPressBounce(pressedScale = 0.94f) {
                                        if (hasActiveStory) {
                                            viewerStories = myActiveStories
                                            viewerStartIndex = 0
                                            showStoryViewer = true
                                        } else {
                                            onOpenCreateStory()
                                        }
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Box(
                                            modifier = Modifier
                                                .size(66.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (hasActiveStory) {
                                                        Modifier.border(
                                                            width = 2.dp,
                                                            brush = Brush.linearGradient(
                                                                colors = listOf(Color(0xFFF472B6), Color(0xFFA855F7))
                                                            ),
                                                            shape = CircleShape
                                                        )
                                                    } else {
                                                        Modifier.border(
                                                            width = 1.dp,
                                                            color = feed.border,
                                                            shape = CircleShape
                                                        )
                                                    }
                                                )
                                                .padding(3.5.dp)
                                                .clip(CircleShape)
                                                .background(feed.chip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            UniversalAvatarImage(
                                                imageUrl = effectiveCurrentAvatar,
                                                contentDescription = yourStoryLabel,
                                                fallbackInitial = currentUser?.username?.take(1)?.uppercase(Locale.ROOT)
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(Color(0xFFF472B6), Color(0xFF9333EA))
                                                    )
                                                )
                                                .border(1.5.dp, feed.solidBg, CircleShape)
                                                .clickable { onOpenCreateStory() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add Story",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = yourStoryLabel,
                                        color = feed.textPrimary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            itemsIndexed(
                                followingStoryRingItems,
                                key = { _, story -> story.userId }
                            ) { _, friendStory ->
                                val uname = friendStory.username.ifBlank { "friend" }
                                val avatar = friendStory.avatarUrl.ifBlank { friendStory.mediaUrl }
                                val letter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(68.dp)
                                        .pivoPressBounce(pressedScale = 0.94f) {
                                            val startIdx = allFollowingStories.indexOfFirst { it.userId == friendStory.userId }
                                                .coerceAtLeast(0)
                                            viewerStories = allFollowingStories
                                            viewerStartIndex = startIdx
                                            showStoryViewer = true
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = 2.dp,
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFFF472B6),
                                                        Color(0xFFC084FC),
                                                        Color(0xFF8B5CF6)
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                            .padding(3.5.dp)
                                            .clip(CircleShape)
                                            .background(feed.chip),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        UniversalAvatarImage(
                                            imageUrl = avatar,
                                            contentDescription = uname,
                                            fallbackInitial = letter
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = uname,
                                        color = feed.textPrimary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (unifiedFeedEntries.isEmpty() && !isRefreshingFeed) {
                        item(key = "empty_feed_card", contentType = "empty_feed") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(cardSurface)
                                    .border(1.dp, borderSubtle, RoundedCornerShape(18.dp))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (selectedTab == 1) {
                                        "No posts or reels from people you follow yet."
                                    } else {
                                        "Share your first moment on PIVO"
                                    },
                                    color = feed.textSecondary,
                                    fontSize = 13.5.sp
                                )
                                Button(
                                    onClick = {
                                        editorInitialMode = "post"
                                        showStudioEditor = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = neonPurple),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Post / Reel", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            unifiedFeedEntries,
                            key = { _, item -> "${item.collectionName}_${item.docId}" },
                            contentType = { _, item -> if (item.isReelVideo) "video_post" else "photo_post" }
                        ) { index, item ->

                            if (index == 1 && showSuggestedUsersCard && suggestedUsersList.isNotEmpty()) {
                                SuggestedForYouCarousel(
                                    users = suggestedUsersList,
                                    onDismiss = { showSuggestedUsersCard = false },
                                    onOpenProfile = { targetUid -> onOpenUserProfile(targetUid) },
                                    onFollowUser = { targetUser ->
                                        if (currentUid.isNotBlank()) {
                                            firestore.collection("pivo_users").document(currentUid)
                                                .update("followingList", FieldValue.arrayUnion(targetUser.uid))
                                            firestore.collection("pivo_users").document(targetUser.uid)
                                                .update("followersList", FieldValue.arrayUnion(currentUid))
                                            pushPivoNotification(
                                                firestore = firestore,
                                                recipientId = targetUser.uid,
                                                actorId = currentUid,
                                                actorUsername = myUsername,
                                                actorAvatarUrl = effectiveCurrentAvatar,
                                                type = PivoNotificationType.FOLLOW,
                                                message = "started following you."
                                            )
                                            Toast.makeText(context, "Following @${targetUser.username}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }

                            val isLiked = currentUid.isNotBlank() && item.likedByList.contains(currentUid)
                            val isSaved = savedPostIds.contains(item.docId)
                            val isMine = item.authorUid == currentUid && currentUid.isNotBlank()
                            val isFollowingAuthor = myFollowingSet.contains(item.authorUid)
                            val isCenteredVideo by remember(item.docId, index) {
                                derivedStateOf { item.isReelVideo && activeAutoPlayIndex == index }
                            }
                            val postKey = "${item.collectionName}_${item.docId}"
                            val appear = remember(postKey) {
                                Animatable(if (seenPostKeys.contains(postKey)) 1f else 0f)
                            }
                            LaunchedEffect(postKey) {
                                seenPostKeys.add(postKey)
                                appear.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
                            }
                            var heartBurst by remember(postKey) { mutableIntStateOf(0) }
                            val onDoubleTapLike by rememberUpdatedState {
                                heartBurst += 1
                                if (!isLiked && doubleTapLikedIds.add(item.docId)) toggleLike(item, false)
                            }
                            var cardSwipeX by remember(item.docId) { mutableFloatStateOf(0f) }

                            Column(
                                modifier = Modifier
                                    .animateItem()
                                    .graphicsLayer {
                                        alpha = appear.value
                                        translationY = (1f - appear.value) * 36.dp.toPx()
                                    }
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .shadow(if (isDark) 0.dp else 3.dp, RoundedCornerShape(20.dp))
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardSurface)
                                    .border(1.dp, borderSubtle, RoundedCornerShape(20.dp))
                                    .pointerInput(item.authorUid) {
                                        detectHorizontalDragGestures(
                                            onDragStart = { cardSwipeX = 0f },
                                            onHorizontalDrag = { _, dragAmount -> cardSwipeX += dragAmount },
                                            onDragEnd = {
                                                if (cardSwipeX < -110f && item.authorUid.isNotBlank()) {
                                                    onOpenUserProfile(item.authorUid)
                                                }
                                                cardSwipeX = 0f
                                            }
                                        )
                                    }
                                    .padding(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 8.dp, top = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (item.authorUid.isNotBlank()) onOpenUserProfile(item.authorUid)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .border(1.5.dp, pinkMagenta, CircleShape)
                                                .background(PivoViolet.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            UniversalAvatarImage(
                                                imageUrl = item.authorAvatar,
                                                contentDescription = item.authorUsername,
                                                fallbackInitial = item.authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = item.authorUsername,
                                                    color = feed.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (item.isVerified) {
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
                                                text = item.subMetaLabel,
                                                color = feed.textSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!isMine && !isFollowingAuthor && item.authorUid.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (currentUid.isNotBlank()) {
                                                        firestore.collection("pivo_users").document(currentUid)
                                                            .update("followingList", FieldValue.arrayUnion(item.authorUid))
                                                        firestore.collection("pivo_users").document(item.authorUid)
                                                            .update("followersList", FieldValue.arrayUnion(currentUid))
                                                        pushPivoNotification(
                                                            firestore = firestore,
                                                            recipientId = item.authorUid,
                                                            actorId = currentUid,
                                                            actorUsername = myUsername,
                                                            actorAvatarUrl = effectiveCurrentAvatar,
                                                            type = PivoNotificationType.FOLLOW,
                                                            message = "started following you."
                                                        )
                                                        Toast.makeText(context, "Following @${item.authorUsername}", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, feed.border),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("Follow", color = feed.textPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }

                                        IconButton(
                                            onClick = {
                                                activePostMenu = SelectedPostMenuData(
                                                    postId = item.docId,
                                                    collectionName = item.collectionName,
                                                    authorUid = item.authorUid,
                                                    authorUsername = item.authorUsername,
                                                    caption = item.caption,
                                                    canDeleteOrEdit = isMine,
                                                    isSaved = isSaved,
                                                    isFollowingAuthor = isFollowingAuthor
                                                )
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreHoriz,
                                                contentDescription = "Post Options",
                                                tint = feed.textPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                if (item.isReelVideo && isSupportedMediaUrl(item.mediaUrl)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black)
                                            .clickable {
                                                onOpenReels(item.docId)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FeedInlineVideoPlayer(
                                            videoUrl = item.mediaUrl,
                                            thumbnailUrl = item.thumbnailUrl,
                                            shouldPlay = isCenteredVideo,
                                            isMuted = isFeedMuted
                                        )

                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(10.dp)
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.6f))
                                                .clickable { isFeedMuted = !isFeedMuted },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isFeedMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                                contentDescription = "Mute toggle",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else if (isSupportedMediaUrl(item.mediaUrl)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 180.dp, max = 440.dp)
                                            .background(feed.mediaBg)
                                            .pointerInput(postKey) {
                                                detectTapGestures(onDoubleTap = { onDoubleTapLike() })
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isInlineImage(item.mediaUrl)) {
                                            val base64Bmp = rememberBase64Bitmap(item.mediaUrl, 1440)
                                            if (base64Bmp != null) {
                                                Image(
                                                    bitmap = base64Bmp.asImageBitmap(),
                                                    contentDescription = item.caption,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        } else {
                                            val request = remember(item.mediaUrl) {
                                                ImageRequest.Builder(context)
                                                    .data(item.mediaUrl.trim())
                                                    .crossfade(220)
                                                    .build()
                                            }
                                            AsyncImage(
                                                model = request,
                                                contentDescription = item.caption,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        if (item.overlayText.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .offset {
                                                        IntOffset(
                                                            (item.overlayOffsetX * 0.7f).roundToInt(),
                                                            (item.overlayOffsetY * 0.7f).roundToInt()
                                                        )
                                                    }
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.Black.copy(alpha = 0.42f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = item.overlayText,
                                                    color = item.overlayColor,
                                                    fontSize = item.overlaySizeSp.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }

                                        HeartBurst(trigger = heartBurst)
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        PopIcon(
                                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Like",
                                            tint = if (isLiked) pinkMagenta else feed.textPrimary,
                                            active = isLiked,
                                            modifier = Modifier
                                                .size(25.dp)
                                                .clickable { toggleLike(item, isLiked) }
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.pivoPressBounce(pressedScale = 0.92f) {
                                                activeCommentEntry = item
                                                comments.clear()
                                                item.rawComments.forEachIndexed { idx, cItem ->
                                                    val mapItem = cItem as? Map<*, *>
                                                    if (mapItem != null) {
                                                        comments.add(
                                                            FeedCommentItem(
                                                                id = "c_$idx",
                                                                authorUsername = mapItem["username"]?.toString() ?: "user",
                                                                text = mapItem["text"]?.toString() ?: "",
                                                                timestampLabel = formatPostTimeAgo(
                                                                    (mapItem["timestamp"] as? Number)?.toLong() ?: 0L
                                                                )
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                                contentDescription = "Comments",
                                                tint = feed.textPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            if (item.rawComments.isNotEmpty()) {
                                                Text(
                                                    text = "${item.rawComments.size}",
                                                    color = feed.textPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Send,
                                            contentDescription = "Share to Following",
                                            tint = feed.textPrimary,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .pivoPressBounce(pressedScale = 0.88f) {
                                                    sentToUids = emptySet()
                                                    activeShareEntry = item
                                                }
                                        )
                                    }

                                    PopIcon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save",
                                        tint = if (isSaved) feed.accent else feed.textPrimary,
                                        active = isSaved,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .pivoPressBounce(pressedScale = 0.88f) {
                                                if (item.docId.isBlank() || currentUid.isBlank()) return@pivoPressBounce
                                                val userRef = firestore.collection("pivo_users").document(currentUid)
                                                if (isSaved) {
                                                    userRef.update("savedPosts", FieldValue.arrayRemove(item.docId))
                                                    Toast.makeText(context, "Removed from Saved", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    userRef.update("savedPosts", FieldValue.arrayUnion(item.docId))
                                                    Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    )
                                }

                                Text(
                                    text = item.likesLabel,
                                    color = feed.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )

                                if (item.caption.isNotBlank()) {
                                    val styledCaption = remember(item.authorUsername, item.caption, isDark) {
                                        buildPreStyledCaption(item.authorUsername, item.caption, feed)
                                    }
                                    Text(
                                        text = styledCaption,
                                        lineHeight = 17.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val commentTarget = activeCommentEntry
            if (commentTarget != null) {
                ModalBottomSheet(
                    onDismissRequest = { activeCommentEntry = null },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = feed.sheet,
                    contentColor = feed.textPrimary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Comments (${comments.size})",
                            color = feed.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        HorizontalDivider(color = feed.border)

                        if (comments.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No comments yet. Be the first to comment!",
                                    color = feed.textSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 300.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(comments, key = { it.id }) { comment ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(feed.rowBg)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "@${comment.authorUsername}",
                                                color = feed.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            )
                                            Text(
                                                text = comment.timestampLabel,
                                                color = feed.textSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = comment.text,
                                            color = feed.textPrimary,
                                            fontSize = 13.5.sp
            
