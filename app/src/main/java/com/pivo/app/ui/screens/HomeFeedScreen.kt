package com.pivo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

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
    val styledCaption: AnnotatedString,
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

private fun isSupportedMediaUrl(url: String): Boolean {
    val clean = url.trim()
    return clean.startsWith("http") ||
        clean.startsWith("data:image") ||
        decodeBase64BitmapSafe(clean) != null
}

private fun decodeBase64BitmapSafe(raw: String): Bitmap? {
    val clean = raw.trim()
    if (clean.isBlank() || clean.startsWith("http")) return null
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

private fun isVideoUrl(url: String): Boolean {
    val lower = url.lowercase(Locale.ROOT)
    return lower.contains("/video/upload/") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mov") ||
        lower.endsWith(".webm")
}

private fun buildPreStyledCaption(username: String, caption: String): AnnotatedString {
    if (caption.isBlank()) return AnnotatedString("")
    return buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = TextPrimary,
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
                    color = if (isTag) Color(0xFFE879F9) else Color(0xFFE5E7EB),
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
                    styledCaption = buildPreStyledCaption(uname, rawCap),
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
                    styledCaption = buildPreStyledCaption(uname, rawCap),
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
        combined
    }

    var activeAutoPlayIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(feedListState) {
        snapshotFlow {
            val isScrolling = feedListState.isScrollInProgress
            val layoutInfo = feedListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (isScrolling || visibleItems.isEmpty()) {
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
    val cardSurface = Color(0xFF161124).copy(alpha = 0.88f)
    val borderSubtle = Color.White.copy(alpha = 0.12f)

    val ambientBgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1D0E30),
                VoidBlack,
                Color(0xFF140B26),
                VoidBlack
            )
        )
    }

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
                    containerColor = CosmicSurface,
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
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D172B))
                                    .border(1.dp, borderSubtle, CircleShape)
                                    .padding(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(forYouLabel, followingLabel).forEachIndexed { idx, label ->
                                    val isSelected = selectedTab == idx
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) {
                                                    Brush.horizontalGradient(
                                                        colors = listOf(Color(0xFFEC4899), Color(0xFF9333EA))
                                                    )
                                                } else {
                                                    Brush.horizontalGradient(
                                                        colors = listOf(Color.Transparent, Color.Transparent)
                                                    )
                                                }
                                            )
                                            .pivoPressBounce(pressedScale = 0.95f) { selectedTab = idx }
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSelected) Color.White else TextSecondary,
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
                                    tint = TextPrimary,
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
                                        tint = if (unreadNotificationsCount > 0) pinkMagenta else TextPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                if (unreadNotificationsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (-2).dp, y = 4.dp)
                                            .clip(CircleShape)
                                            .background(pinkMagenta)
                                            .border(1.dp, VoidBlack, CircleShape)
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
                                    tint = TextPrimary,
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
                                                        color = Color.White.copy(alpha = 0.16f),
                                                        shape = CircleShape
                                                    )
                                                }
                                            )
                                            .padding(3.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF272235)),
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
                                            .border(1.5.dp, VoidBlack, CircleShape)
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
                                    color = TextPrimary,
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
                                        .background(Color(0xFF272235)),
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
                                    color = TextPrimary,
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
                                color = TextSecondary,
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
                        val isCenteredVideo = item.isReelVideo && (activeAutoPlayIndex == index)
                        var cardSwipeX by remember(item.docId) { mutableFloatStateOf(0f) }

                        val likeScale by animateFloatAsState(
                            targetValue = if (isLiked) 1.22f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessHigh
                            ),
                            label = "feed_like_scale_${item.docId}"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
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
                                                color = TextPrimary,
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
                                            color = TextSecondary,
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
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("Follow", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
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
                                            tint = TextPrimary,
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
                                        .background(Color.Black.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val base64Bmp = remember(item.mediaUrl) { decodeBase64BitmapSafe(item.mediaUrl) }
                                    if (base64Bmp != null) {
                                        Image(
                                            bitmap = base64Bmp.asImageBitmap(),
                                            contentDescription = item.caption,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(item.mediaUrl)
                                                .crossfade(false)
                                                .build(),
                                            contentDescription = item.caption,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxWidth(),
                                            success = {
                                                SubcomposeAsyncImageContent(
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            },
                                            error = {}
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
                                    Icon(
                                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (isLiked) pinkMagenta else TextPrimary,
                                        modifier = Modifier
                                            .size(25.dp)
                                            .graphicsLayer {
                                                scaleX = likeScale
                                                scaleY = likeScale
                                            }
                                            .clickable {
                                                if (item.docId.isBlank() || currentUid.isBlank()) return@clickable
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
                                                        Toast.makeText(context, e.message ?: "Like failed", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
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
                                            tint = TextPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        if (item.rawComments.isNotEmpty()) {
                                            Text(
                                                text = "${item.rawComments.size}",
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Send,
                                        contentDescription = "Share to Following",
                                        tint = TextPrimary,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .pivoPressBounce(pressedScale = 0.88f) {
                                                sentToUids = emptySet()
                                                activeShareEntry = item
                                            }
                                    )
                                }

                                Icon(
                                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = if (isSaved) Color(0xFFD8B4FE) else TextPrimary,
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
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            if (item.caption.isNotBlank()) {
                                Text(
                                    text = item.styledCaption,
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
                containerColor = CosmicSurface,
                contentColor = TextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Comments (${comments.size})",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                    if (comments.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No comments yet. Be the first to comment!",
                                color = TextSecondary,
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
                                        .background(VoidBlack.copy(alpha = 0.6f))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "@${comment.authorUsername}",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            text = comment.timestampLabel,
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comment.text,
                                        color = TextPrimary,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Add a comment as ${currentUser?.username ?: "you"}...", color = TextSecondary, fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                val cleanText = commentDraft.trim()
                                if (cleanText.isEmpty() || currentUid.isBlank()) return@Button
                                val myUname = currentUser?.username?.ifBlank { "user" } ?: "user"
                                comments.add(
                                    FeedCommentItem(
                                        id = "c_${System.currentTimeMillis()}",
                                        authorUsername = myUname,
                                        text = cleanText,
                                        timestampLabel = "now"
                                    )
                                )
                                commentDraft = ""
                                scope.launch {
                                    try {
                                        firestore
                                            .collection(commentTarget.collectionName)
                                            .document(commentTarget.docId)
                                            .update(
                                                "comments",
                                                FieldValue.arrayUnion(
                                                    mapOf(
                                                        "uid" to currentUid,
                                                        "username" to myUname,
                                                        "text" to cleanText,
                                                        "timestamp" to System.currentTimeMillis()
                                                    )
                                                )
                                            ).await()
                                        pushPivoNotification(
                                            firestore = firestore,
                                            recipientId = commentTarget.authorUid,
                                            actorId = currentUid,
                                            actorUsername = myUname,
                                            actorAvatarUrl = effectiveCurrentAvatar,
                                            type = PivoNotificationType.COMMENT,
                                            message = "commented: \"$cleanText\"",
                                            targetId = commentTarget.docId,
                                            targetMediaUrl = commentTarget.thumbnailUrl
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(context, e.message ?: "Comment failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text("Post", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        val shareTarget = activeShareEntry
        if (shareTarget != null) {
            ModalBottomSheet(
                onDismissRequest = { activeShareEntry = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = CosmicSurface,
                contentColor = TextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Share to Following",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        TextButton(
                            onClick = {
                                copyPostLinkToClipboard(context, shareTarget.docId, shareTarget.authorUsername)
                                activeShareEntry = null
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color(0xFFD8B4FE), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Link", color = Color(0xFFD8B4FE), fontSize = 13.sp)
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                    if (followingUsersList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "You haven't followed anyone yet.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(followingUsersList, key = { it.uid }) { friend ->
                                val isAlreadySent = sentToUids.contains(friend.uid)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(VoidBlack.copy(alpha = 0.55f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(PivoViolet.copy(alpha = 0.3f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            UniversalAvatarImage(
                                                imageUrl = friend.avatarUrl,
                                                contentDescription = friend.username,
                                                fallbackInitial = friend.username.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = friend.username.ifBlank { "pivo_user" },
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (friend.fullName.isNotBlank()) {
                                                Text(
                                                    text = friend.fullName,
                                                    color = TextSecondary,
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (isAlreadySent || currentUid.isBlank()) return@Button
                                            sentToUids = sentToUids + friend.uid
                                            scope.launch {
                                                try {
                                                    val chatId = if (currentUid < friend.uid) {
                                                        "${currentUid}_${friend.uid}"
                                                    } else {
                                                        "${friend.uid}_${currentUid}"
                                                    }
                                                    val now = System.currentTimeMillis()
                                                    val shareLabel = if (shareTarget.isReelVideo) {
                                                        "Shared a Reel by @${shareTarget.authorUsername}"
                                                    } else {
                                                        "Shared a Post by @${shareTarget.authorUsername}"
                                                    }

                                                    firestore.collection("pivo_chats").document(chatId)
                                                        .set(
                                                            mapOf(
                                                                "chatId" to chatId,
                                                                "participants" to listOf(currentUid, friend.uid),
                                                                "lastMessage" to shareLabel,
                                                                "lastMessageTime" to now,
                                                                "updatedAt" to now
                                                            ),
                                                            SetOptions.merge()
                                                        ).await()

                                                    firestore.collection("pivo_chats").document(chatId)
                                                        .collection("messages")
                                                        .add(
                                                            mapOf(
                                                                "senderId" to currentUid,
                                                                "receiverId" to friend.uid,
                                                                "text" to "$shareLabel\n${shareTarget.mediaUrl}",
                                                                "sharedPostId" to shareTarget.docId,
                                                                "sharedCollection" to shareTarget.collectionName,
                                                                "mediaUrl" to shareTarget.mediaUrl,
                                                                "timestamp" to now,
                                                                "isRead" to false
                                                            )
                                                        ).await()

                                                    pushPivoNotification(
                                                        firestore = firestore,
                                                        recipientId = shareTarget.authorUid,
                                                        actorId = currentUid,
                                                        actorUsername = myUsername,
                                                        actorAvatarUrl = effectiveCurrentAvatar,
                                                        type = PivoNotificationType.STORY_SHARE,
                                                        message = if (shareTarget.isReelVideo) {
                                                            "shared your reel to story/chat."
                                                        } else {
                                                            "shared your post to story/chat."
                                                        },
                                                        targetId = shareTarget.docId,
                                                        targetMediaUrl = shareTarget.thumbnailUrl
                                                    )

                                                    Toast.makeText(context, "Sent to @${friend.username}", Toast.LENGTH_SHORT).show()
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, e.message ?: "Send failed", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isAlreadySent) Color(0xFF272235) else PivoViolet
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isAlreadySent) "Sent" else "Send",
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showStoryViewer && viewerStories.isNotEmpty()) {
            PivoStoryViewerScreen(
                stories = viewerStories,
                initialIndex = viewerStartIndex,
                onClose = { showStoryViewer = false }
            )
        }

        if (showStudioEditor) {
            PivoStudioEditorScreen(
                initialMode = editorInitialMode,
                username = currentUser?.username.orEmpty().ifBlank { "pivo_user" },
                avatarUrl = effectiveCurrentAvatar,
                onClose = { showStudioEditor = false },
                onPublished = { showStudioEditor = false }
            )
        }

        val menuData = activePostMenu
        if (menuData != null) {
            AlertDialog(
                onDismissRequest = { activePostMenu = null },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Options (@${menuData.authorUsername})",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PostOptionMenuRow(
                            icon = if (menuData.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            title = if (menuData.isSaved) "Unsave" else "Save",
                            tint = Color(0xFFD8B4FE),
                            onClick = {
                                if (currentUid.isNotBlank() && menuData.postId.isNotBlank()) {
                                    val userRef = firestore.collection("pivo_users").document(currentUid)
                                    if (menuData.isSaved) {
                                        userRef.update("savedPosts", FieldValue.arrayRemove(menuData.postId))
                                        Toast.makeText(context, "Removed from Saved", Toast.LENGTH_SHORT).show()
                                    } else {
                                        userRef.update("savedPosts", FieldValue.arrayUnion(menuData.postId))
                                        Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                activePostMenu = null
                            }
                        )

                        PostOptionMenuRow(
                            icon = Icons.Default.ContentCopy,
                            title = "Copy Link",
                            tint = TextPrimary,
                            onClick = {
                                copyPostLinkToClipboard(context, menuData.postId, menuData.authorUsername)
                                activePostMenu = null
                            }
                        )

                        if (menuData.canDeleteOrEdit) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                            PostOptionMenuRow(
                                icon = Icons.Default.Edit,
                                title = "Edit Caption",
                                tint = TextPrimary,
                                onClick = {
                                    editCaptionPost = menuData.postId to menuData.collectionName
                                    editCaptionDraft = menuData.caption
                                    activePostMenu = null
                                }
                            )

                            PostOptionMenuRow(
                                icon = Icons.Default.DeleteOutline,
                                title = "Delete",
                                tint = Color(0xFFEF4444),
                                onClick = {
                                    deleteConfirmPost = menuData.postId to menuData.collectionName
                                    activePostMenu = null
                                }
                            )
                        } else {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                            PostOptionMenuRow(
                                icon = if (menuData.isFollowingAuthor) Icons.Default.PersonRemove else Icons.Default.PersonAdd,
                                title = if (menuData.isFollowingAuthor) "Unfollow @${menuData.authorUsername}" else "Follow @${menuData.authorUsername}",
                                tint = TextPrimary,
                                onClick = {
                                    if (currentUid.isNotBlank() && menuData.authorUid.isNotBlank()) {
                                        val myRef = firestore.collection("pivo_users").document(currentUid)
                                        val targetRef = firestore.collection("pivo_users").document(menuData.authorUid)
                                        if (menuData.isFollowingAuthor) {
                                            myRef.update("followingList", FieldValue.arrayRemove(menuData.authorUid))
                                            targetRef.update("followersList", FieldValue.arrayRemove(currentUid))
                                            Toast.makeText(context, "Unfollowed @${menuData.authorUsername}", Toast.LENGTH_SHORT).show()
                                        } else {
                                            myRef.update("followingList", FieldValue.arrayUnion(menuData.authorUid))
                                            targetRef.update("followersList", FieldValue.arrayUnion(currentUid))
                                            pushPivoNotification(
                                                firestore = firestore,
                                                recipientId = menuData.authorUid,
                                                actorId = currentUid,
                                                actorUsername = myUsername,
                                                actorAvatarUrl = effectiveCurrentAvatar,
                                                type = PivoNotificationType.FOLLOW,
                                                message = "started following you."
                                            )
                                            Toast.makeText(context, "Following @${menuData.authorUsername}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    activePostMenu = null
                                }
                            )

                            PostOptionMenuRow(
                                icon = Icons.Default.VisibilityOff,
                                title = "Not Interested (Hide)",
                                tint = TextSecondary,
                                onClick = {
                                    if (menuData.postId.isNotBlank()) {
                                        hiddenPostIds = hiddenPostIds + menuData.postId
                                        Toast.makeText(context, "Hidden from feed", Toast.LENGTH_SHORT).show()
                                    }
                                    activePostMenu = null
                                }
                            )

                            PostOptionMenuRow(
                                icon = Icons.Default.Flag,
                                title = "Report",
                                tint = Color(0xFFEF4444),
                                onClick = {
                                    if (menuData.postId.isNotBlank()) {
                                        firestore.collection("pivo_reports").add(
                                            hashMapOf(
                                                "postId" to menuData.postId,
                                                "reportedUserId" to menuData.authorUid,
                                                "reportedBy" to currentUid,
                                                "createdAt" to System.currentTimeMillis()
                                            )
                                        )
                                        hiddenPostIds = hiddenPostIds + menuData.postId
                                        Toast.makeText(context, "Reported!", Toast.LENGTH_SHORT).show()
                                    }
                                    activePostMenu = null
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePostMenu = null }) {
                        Text("Close", color = PivoViolet, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        val targetDeletePair = deleteConfirmPost
        if (targetDeletePair != null) {
            AlertDialog(
                onDismissRequest = { deleteConfirmPost = null },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Delete this item?",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Ye hamesha ke liye delete ho jayega.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val (docId, colName) = targetDeletePair
                            if (docId.isNotBlank()) {
                                firestore.collection(colName).document(docId)
                                    .delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show()
                                    }
                                    .addOnFailureListener { err ->
                                        Toast.makeText(context, err.message ?: "Delete failed", Toast.LENGTH_SHORT).show()
                                    }
                            }
                            deleteConfirmPost = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmPost = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        val targetEditPair = editCaptionPost
        if (targetEditPair != null) {
            AlertDialog(
                onDismissRequest = { editCaptionPost = null },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Edit Caption",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    OutlinedTextField(
                        value = editCaptionDraft,
                        onValueChange = { editCaptionDraft = it },
                        placeholder = { Text("Write a caption...", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val (docId, colName) = targetEditPair
                            if (docId.isNotBlank()) {
                                firestore.collection(colName).document(docId)
                                    .update("caption", editCaptionDraft.trim())
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Caption updated!", Toast.LENGTH_SHORT).show()
                                    }
                            }
                            editCaptionPost = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editCaptionPost = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun UniversalAvatarImage(
    imageUrl: String,
    contentDescription: String,
    fallbackInitial: String? = null
) {
    val context = LocalContext.current
    val decodedBmp = remember(imageUrl) { decodeBase64BitmapSafe(imageUrl) }

    if (decodedBmp != null) {
        Image(
            bitmap = decodedBmp.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else if (imageUrl.trim().startsWith("http")) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl.trim())
                .crossfade(false)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = {
                if (!fallbackInitial.isNullOrBlank()) {
                    Text(
                        text = fallbackInitial,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = contentDescription,
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        )
    } else if (!fallbackInitial.isNullOrBlank()) {
        Text(
            text = fallbackInitial,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    } else {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = contentDescription,
            tint = Color(0xFF9CA3AF),
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun FeedInlineVideoPlayer(
    videoUrl: String,
    thumbnailUrl: String,
    shouldPlay: Boolean,
    isMuted: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isFirstFrameReady by remember(videoUrl) { mutableStateOf(false) }
    var videoRatio by remember(videoUrl) { mutableFloatStateOf(16f / 9f) }
    var isAppInForeground by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppInForeground = false
                }
                Lifecycle.Event.ON_RESUME -> {
                    isAppInForeground = true
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val actuallyPlay = shouldPlay && isAppInForeground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(videoRatio.coerceIn(0.55f, 2.0f)),
        contentAlignment = Alignment.Center
    ) {
        if (actuallyPlay) {
            val exoPlayer = remember(videoUrl) {
                try {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(videoUrl))
                        repeatMode = Player.REPEAT_MODE_ONE
                        addListener(object : Player.Listener {
                            override fun onVideoSizeChanged(size: VideoSize) {
                                if (size.width > 0 && size.height > 0) {
                                    val rawRatio = (size.width.toFloat() * size.pixelWidthHeightRatio) / size.height.toFloat()
                                    if (rawRatio > 0f) {
                                        videoRatio = rawRatio
                                    }
                                }
                            }

                            override fun onRenderedFirstFrame() {
                                isFirstFrameReady = true
                            }
                        })
                        prepare()
                    }
                } catch (_: Exception) {
                    null
                }
            }

            if (exoPlayer != null) {
                LaunchedEffect(actuallyPlay, isMuted) {
                    try {
                        exoPlayer.volume = if (isMuted) 0f else 1f
                        exoPlayer.playWhenReady = actuallyPlay
                        if (actuallyPlay) exoPlayer.play() else exoPlayer.pause()
                    } catch (_: Exception) {
                    }
                }

                DisposableEffect(exoPlayer) {
                    onDispose {
                        isFirstFrameReady = false
                        try {
                            exoPlayer.stop()
                            exoPlayer.release()
                        } catch (_: Exception) {
                        }
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (!actuallyPlay || !isFirstFrameReady) {
            if (isSupportedMediaUrl(thumbnailUrl)) {
                val thumbBmp = remember(thumbnailUrl) { decodeBase64BitmapSafe(thumbnailUrl) }
                if (thumbBmp != null) {
                    Image(
                        bitmap = thumbBmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(thumbnailUrl)
                            .crossfade(false)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            if (!actuallyPlay) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestedForYouCarousel(
    users: List<PivoUser>,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onFollowUser: (PivoUser) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Suggested for you",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss suggestions",
                tint = TextSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onDismiss() }
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(users, key = { _, u -> u.uid }) { _, user ->
                Column(
                    modifier = Modifier
                        .width(146.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF161124))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .clickable { onOpenProfile(user.uid) }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(PivoViolet.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        UniversalAvatarImage(
                            imageUrl = user.avatarUrl,
                            contentDescription = user.username,
                            fallbackInitial = user.username.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
                        )
                    }

                    Text(
                        text = user.username.ifBlank { "pivo_user" },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Suggested for you",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1
                    )

                    Button(
                        onClick = { onFollowUser(user) },
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                    ) {
                        Text(
                            text = "Follow",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostOptionMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = title,
            color = tint,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun copyPostLinkToClipboard(context: Context, postId: String, username: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val link = "https://pivo.app/post/$postId"
    clipboard?.setPrimaryClip(ClipData.newPlainText("Pivo Post", link))
    Toast.makeText(context, "Link copied (@$username)", Toast.LENGTH_SHORT).show()
}

private fun formatPostTimeAgo(timestamp: Long): String {
    if (timestamp <= 0L) return "now"
    val diff = System.currentTimeMillis() - timestamp
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "now"
        mins < 60 -> "${mins}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> "${days / 7}w"
    }
}

private fun formatLikesShort(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}
