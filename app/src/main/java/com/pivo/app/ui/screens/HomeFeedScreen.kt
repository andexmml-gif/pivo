package com.pivo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MapsUgc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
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

private data class FeedCommentItem(
    val id: String,
    val authorUsername: String,
    val text: String,
    val timestampLabel: String
)

private data class RealReelPreviewItem(
    val id: String,
    val thumbnailUrl: String,
    val title: String,
    val duration: String
)

private data class SelectedPostMenuData(
    val postId: String,
    val authorUid: String,
    val authorUsername: String,
    val caption: String,
    val canDeleteOrEdit: Boolean,
    val isSaved: Boolean,
    val isFollowingAuthor: Boolean
)

private fun isSupportedMediaUrl(url: String): Boolean {
    return url.startsWith("http") || url.startsWith("data:image")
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
            is Number -> Color(entry.toLong().toULong())
            is String -> entry.toLongOrNull()?.let { Color(it.toULong()) }
            else -> null
        }
    }.orEmpty()

    val themeColors = if (rawThemeColors.size >= 2) {
        rawThemeColors
    } else {
        listOf(Color(0xFF1A0B2E), Color(0xFF6D28D9), Color(0xFFEC4899))
    }

    val accentColor = when (val acc = storyMap["accentColor"]) {
        is Number -> Color(acc.toLong().toULong())
        is String -> acc.toLongOrNull()?.let { Color(it.toULong()) } ?: Color(0xFFF472B6)
        else -> Color(0xFFF472B6)
    }

    val textColor = when (val tc = storyMap["textColor"]) {
        is Number -> Color(tc.toLong().toULong())
        is String -> tc.toLongOrNull()?.let { Color(it.toULong()) } ?: Color.White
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

@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenReels: () -> Unit = {},
    onOpenMessages: () -> Unit = {},
    onOpenCreateStory: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    LaunchedEffect(Unit) {
        PivoAppLanguage.init(context)
    }

    val langCode by PivoAppLanguage.currentLangCode.collectAsState()

    val postsFlow = remember { repository.getAllPostsFlow().catch { emit(ArrayList()) } }
    val rawPosts: ArrayList<HashMap<String, Any>> by postsFlow.collectAsState(initial = ArrayList())

    val storiesFlow = remember { repository.getAllStoriesFlow().catch { emit(ArrayList()) } }
    val rawStories: ArrayList<HashMap<String, Any>> by storiesFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var realReelsList by remember { mutableStateOf<List<RealReelPreviewItem>>(emptyList()) }
    DisposableEffect(Unit) {
        val sub = firestore.collection("pivo_reels")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(8)
            .addSnapshotListener { snap, _ ->
                realReelsList = snap?.documents?.mapNotNull { d ->
                    val thumb = d.getString("thumbnailUrl")
                        ?: d.getString("videoUrl").orEmpty()
                    if (!isSupportedMediaUrl(thumb)) return@mapNotNull null
                    RealReelPreviewItem(
                        id = d.id,
                        thumbnailUrl = thumb,
                        title = d.getString("category")
                            ?: d.getString("caption").orEmpty().ifBlank { "Reel" },
                        duration = d.getString("duration").orEmpty().ifBlank { "0:15" }
                    )
                } ?: emptyList()
            }
        onDispose { sub.remove() }
    }

    var savedPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var hiddenPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_users").document(currentUid)
            .addSnapshotListener { doc, _ ->
                val rawSaved = doc?.get("savedPosts") as? List<*> ?: emptyList<Any>()
                savedPostIds = rawSaved.mapNotNull { it?.toString() }.toSet()
            }
        onDispose { sub.remove() }
    }

    var selectedTab by remember { mutableStateOf(0) }
    var activePostMenu by remember { mutableStateOf<SelectedPostMenuData?>(null) }
    var deleteConfirmPostId by remember { mutableStateOf<String?>(null) }
    var editCaptionPostId by remember { mutableStateOf<String?>(null) }
    var editCaptionDraft by remember { mutableStateOf("") }

    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeCommentPostAuthor by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<FeedCommentItem>() }
    var commentDraft by remember { mutableStateOf("") }

    // Story viewer state
    var viewerStories by remember { mutableStateOf<List<PivoStoryItem>>(emptyList()) }
    var viewerStartIndex by remember { mutableStateOf(0) }
    var showStoryViewer by remember { mutableStateOf(false) }

    // Post & Reel Studio Editor state
    var showStudioEditor by remember { mutableStateOf(false) }
    var editorInitialMode by remember { mutableStateOf("post") }

    // Swipe gesture state (Instagram style: Swipe Right -> Camera/Story, Swipe Left -> Messages)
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
    val seeAllLabel = when (langCode) {
        "hi" -> "सभी देखें"
        else -> "See all"
    }

    val myFollowingSet = remember(currentUser) {
        currentUser?.followingList?.toSet() ?: emptySet()
    }
    val myFollowersSet = remember(currentUser) {
        currentUser?.followersList?.toSet() ?: emptySet()
    }

    val nowMs = System.currentTimeMillis()
    val cutoff24h = nowMs - 24L * 60L * 60L * 1000L

    val activeStories = remember(rawStories, nowMs) {
        rawStories.filter { storyMap ->
            val created = (storyMap["createdAt"] as? Number)?.toLong()
                ?: (storyMap["timestamp"] as? Number)?.toLong()
                ?: 0L
            val expires = (storyMap["expiresAt"] as? Number)?.toLong()
                ?: (created + 24L * 60L * 60L * 1000L)
            created > cutoff24h && expires > nowMs
        }
    }

    val myActiveStories = remember(activeStories, currentUid, currentUser) {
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
                    overrideAvatar = currentUser?.avatarUrl
                )
            }
    }

    val allMutualFriendStories = remember(activeStories, myFollowingSet, myFollowersSet, currentUid, allUsers) {
        activeStories
            .filter { storyMap ->
                val storyUid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                storyUid.isNotBlank() &&
                    storyUid != currentUid &&
                    myFollowingSet.contains(storyUid) &&
                    myFollowersSet.contains(storyUid)
            }
            .sortedBy {
                (it["createdAt"] as? Number)?.toLong()
                    ?: (it["timestamp"] as? Number)?.toLong()
                    ?: 0L
            }
            .map { storyMap ->
                val storyUid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                val author = allUsers.find { it.uid == storyUid }
                mapToPivoStoryItem(
                    storyMap = storyMap,
                    overrideUsername = author?.username,
                    overrideAvatar = author?.avatarUrl
                )
            }
    }

    val mutualFriendRingItems = remember(allMutualFriendStories) {
        allMutualFriendStories.distinctBy { it.userId }
    }

    val filteredPosts = remember(rawPosts, selectedTab, myFollowingSet, allUsers, currentUid, hiddenPostIds) {
        rawPosts.filter { postMap ->
            val pid = postMap["postId"]?.toString().orEmpty()
            if (hiddenPostIds.contains(pid)) return@filter false

            val authorUid = postMap["userId"]?.toString()
                ?: postMap["uid"]?.toString()
                ?: postMap["authorId"]?.toString()
                .orEmpty()
            val authorObj = allUsers.find { it.uid == authorUid }
            val isPrivate = authorObj?.isPrivate ?: (postMap["isPrivate"] as? Boolean ?: false)
            val isMine = authorUid == currentUid
            val isFollowed = myFollowingSet.contains(authorUid)

            if (selectedTab == 1) {
                isMine || isFollowed
            } else {
                isMine || isFollowed || !isPrivate
            }
        }
    }

    val pinkMagenta = Color(0xFFEC4899)
    val neonPurple = Color(0xFF8B5CF6)
    val cardSurface = Color(0xFF161124).copy(alpha = 0.85f)
    val borderSubtle = Color.White.copy(alpha = 0.12f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDragX = 0f },
                    onHorizontalDrag = { _, dragAmount -> totalDragX += dragAmount },
                    onDragEnd = {
                        if (totalDragX > 140f) {
                            onOpenCreateStory()
                        } else if (totalDragX < -140f) {
                            onOpenMessages()
                        }
                        totalDragX = 0f
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        pinkMagenta.copy(alpha = 0.24f),
                        neonPurple.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.15f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonPurple.copy(alpha = 0.26f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.9f, size.height * 0.45f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.9f, size.height * 0.45f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. TOP HEADER WITH COMPACT PILL TOGGLE & CREATE POST/REEL BUTTON
            item {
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
                            text = "Pivo",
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
                                        .clickable { selectedTab = idx }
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
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Notifications", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = "Notifications",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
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

            // 2. STORIES BAR
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "your_story_slot") {
                        val hasActiveStory = myActiveStories.isNotEmpty()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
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
                                    val myAvatar = currentUser?.avatarUrl.orEmpty()
                                    if (isSupportedMediaUrl(myAvatar)) {
                                        SubcomposeAsyncImage(
                                            model = myAvatar,
                                            contentDescription = yourStoryLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = yourStoryLabel,
                                            tint = Color(0xFF9CA3AF),
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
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
                        mutualFriendRingItems,
                        key = { _, story -> story.userId }
                    ) { _, friendStory ->
                        val uname = friendStory.username.ifBlank { "friend" }
                        val avatar = friendStory.avatarUrl.ifBlank { friendStory.mediaUrl }
                        val letter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(68.dp)
                                .clickable {
                                    val startIdx = allMutualFriendStories.indexOfFirst { it.userId == friendStory.userId }
                                        .coerceAtLeast(0)
                                    viewerStories = allMutualFriendStories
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
                                if (isSupportedMediaUrl(avatar)) {
                                    SubcomposeAsyncImage(
                                        model = avatar,
                                        contentDescription = uname,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = letter,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                }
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

            // 3. REAL REELS PREVIEW STRIP
            if (realReelsList.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reels",
                                color = TextPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onOpenReels() }
                            ) {
                                Text(
                                    text = seeAllLabel,
                                    color = Color(0xFFD8B4FE),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = seeAllLabel,
                                    tint = Color(0xFFD8B4FE),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(realReelsList, key = { it.id }) { reel ->
                                Box(
                                    modifier = Modifier
                                        .width(118.dp)
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF1F1830))
                                        .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
                                        .clickable { onOpenReels() }
                                ) {
                                    SubcomposeAsyncImage(
                                        model = reel.thumbnailUrl,
                                        contentDescription = reel.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = "${reel.title} • ${reel.duration}",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. FEED POSTS (WITH DIRECT CREATE POST / REEL BUTTONS WHEN EMPTY)
            if (filteredPosts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardSurface)
                            .border(1.dp, borderSubtle, RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (selectedTab == 1) {
                                "No posts from people you follow yet."
                            } else {
                                "No posts uploaded yet."
                            },
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    editorInitialMode = "post"
                                    showStudioEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pinkMagenta),
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Create Post", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    editorInitialMode = "reel"
                                    showStudioEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = neonPurple),
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Create Reel", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it["postId"]?.toString() ?: it.hashCode().toString() }) { postMap ->
                    val postId = postMap["postId"]?.toString().orEmpty()
                    val authorUid = postMap["userId"]?.toString()
                        ?: postMap["uid"]?.toString()
                        ?: postMap["authorId"]?.toString()
                        .orEmpty()
                    val authorObj = allUsers.find { it.uid == authorUid }

                    val authorUsername = authorObj?.username?.ifBlank { null }
                        ?: postMap["username"]?.toString()
                        ?: postMap["authorUsername"]?.toString()
                        ?: "pivo_user"
                    val authorAvatar = authorObj?.avatarUrl?.ifBlank { null }
                        ?: postMap["authorAvatar"]?.toString()
                        ?: postMap["avatarUrl"]?.toString().orEmpty()
                    val isVerified = authorObj?.isVerified ?: (postMap["isVerified"] as? Boolean ?: false)

                    val location = postMap["location"]?.toString().orEmpty()
                    val createdAt = (postMap["createdAt"] as? Number)?.toLong()
                        ?: (postMap["timestamp"] as? Number)?.toLong()
                        ?: 0L

                    val mediaUrl = (postMap["mediaUrl"]?.toString()
                        ?: postMap["imageUrl"]?.toString().orEmpty()).trim()

                    val caption = postMap["caption"]?.toString()
                        ?: postMap["content"]?.toString()
                        ?: postMap["text"]?.toString()
                        ?: postMap["description"]?.toString()
                        .orEmpty()

                    val overlayText = postMap["overlayText"]?.toString().orEmpty()
                    val overlayOffsetX = (postMap["overlayOffsetX"] as? Number)?.toFloat() ?: 0f
                    val overlayOffsetY = (postMap["overlayOffsetY"] as? Number)?.toFloat() ?: 0f
                    val overlayColor = when (val oc = postMap["overlayColor"]) {
                        is Number -> Color(oc.toLong().toULong())
                        else -> Color.White
                    }
                    val overlaySizeSp = ((postMap["overlaySizeSp"] as? Number)?.toFloat() ?: 20f).coerceIn(14f, 34f)

                    val likedByList = (postMap["likes"] as? List<*>)?.mapNotNull { it as? String }
                        ?: (postMap["likedBy"] as? List<*>)?.mapNotNull { it as? String }
                        ?: emptyList()
                    val baseLikesCount = (postMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                    val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)
                    val isSaved = savedPostIds.contains(postId)

                    val isMine = authorUid == currentUid && currentUid.isNotBlank()
                    val isLegacyOrphanPost = authorObj == null && authorUsername == "pivo_user"
                    val canDeleteOrEdit = isMine || isLegacyOrphanPost
                    val isFollowingAuthor = myFollowingSet.contains(authorUid)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(cardSurface)
                            .border(1.dp, borderSubtle, RoundedCornerShape(20.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, pinkMagenta, CircleShape)
                                        .background(PivoViolet.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSupportedMediaUrl(authorAvatar)) {
                                        SubcomposeAsyncImage(
                                            model = authorAvatar,
                                            contentDescription = authorUsername,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = authorUsername,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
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
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val meta = buildString {
                                    if (location.isNotBlank()) {
                                        append(location)
                                        append(" • ")
                                    }
                                    append(formatPostTimeAgo(createdAt))
                                }
                                Text(
                                    text = meta,
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            activePostMenu = SelectedPostMenuData(
                                                postId = postId,
                                                authorUid = authorUid,
                                                authorUsername = authorUsername,
                                                caption = caption,
                                                canDeleteOrEdit = canDeleteOrEdit,
                                                isSaved = isSaved,
                                                isFollowingAuthor = isFollowingAuthor
                                            )
                                        },
                                    contentAlignment = Alignment.Center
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

                        if (isSupportedMediaUrl(mediaUrl)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.45f)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                SubcomposeAsyncImage(
                                    model = mediaUrl,
                                    contentDescription = caption,
                                    contentScale = ContentScale.Crop,
                                    success = {
                                        SubcomposeAsyncImageContent(
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    },
                                    error = {}
                                )

                                if (overlayText.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    (overlayOffsetX * 0.7f).roundToInt(),
                                                    (overlayOffsetY * 0.7f).roundToInt()
                                                )
                                            }
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black.copy(alpha = 0.42f))
                                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = overlayText,
                                            color = overlayColor,
                                            fontSize = overlaySizeSp.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        .size(24.dp)
                                        .clickable {
                                            if (postId.isBlank() || currentUid.isBlank()) return@clickable
                                            scope.launch {
                                                try {
                                                    val postRef = firestore
                                                        .collection("pivo_posts")
                                                        .document(postId)
                                                    if (isLiked) {
                                                        postRef.update(
                                                            "likes", FieldValue.arrayRemove(currentUid),
                                                            "likesCount", FieldValue.increment(-1L)
                                                        ).await()
                                                    } else {
                                                        postRef.update(
                                                            "likes", FieldValue.arrayUnion(currentUid),
                                                            "likesCount", FieldValue.increment(1L)
                                                        ).await()
                                                    }
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, e.message ?: "Like failed", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                )

                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Comments",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(23.dp)
                                        .clickable {
                                            activeCommentPostId = postId
                                            activeCommentPostAuthor = authorUsername
                                            comments.clear()
                                            val rawComments = postMap["comments"] as? List<*>
                                            rawComments?.forEachIndexed { idx, item ->
                                                val mapItem = item as? Map<*, *>
                                                if (mapItem != null) {
                                                    comments.add(
                                                        FeedCommentItem(
                                                            id = "c_$idx",
                                                            authorUsername = mapItem["username"]?.toString() ?: "user",
                                                            text = mapItem["text"]?.toString() ?: "",
                                                            timestampLabel = "Saved"
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                )

                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = "Share",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(23.dp)
                                        .clickable {
                                            copyPostLinkToClipboard(context, postId, authorUsername)
                                        }
                                )
                            }

                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) Color(0xFFD8B4FE) else TextPrimary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        if (postId.isBlank() || currentUid.isBlank()) return@clickable
                                        val userRef = firestore.collection("pivo_users").document(currentUid)
                                        if (isSaved) {
                                            userRef.update("savedPosts", FieldValue.arrayRemove(postId))
                                            Toast.makeText(context, "Removed from Saved", Toast.LENGTH_SHORT).show()
                                        } else {
                                            userRef.update("savedPosts", FieldValue.arrayUnion(postId))
                                            Toast.makeText(context, "Post Saved!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            )
                        }

                        Text(
                            text = "${formatLikesShort(baseLikesCount)} likes",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        if (caption.isNotBlank()) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                    ) {
                                        append("$authorUsername • ")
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
                                },
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // 5. INLINE COMMENTS SECTION
            if (activeCommentPostId != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicSurface)
                            .border(1.dp, PivoViolet.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Comments on @$activeCommentPostAuthor",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            OutlinedButton(
                                onClick = { activeCommentPostId = null },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Close", color = TextSecondary, fontSize = 12.sp)
                            }
                        }

                        comments.forEach { comment: FeedCommentItem ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VoidBlack.copy(alpha = 0.65f))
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
                                        fontSize = 12.sp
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
                                    fontSize = 13.sp
                                )
                            }
                        }

                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            label = { Text("Add a comment", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                val cleanText = commentDraft.trim()
                                val targetPostId = activeCommentPostId ?: return@Button
                                if (cleanText.isEmpty()) return@Button
                                val myUname = currentUser?.username?.ifBlank { "user" } ?: "user"
                                comments.add(
                                    FeedCommentItem(
                                        id = "c_${comments.size + 1}",
                                        authorUsername = myUname,
                                        text = cleanText,
                                        timestampLabel = "Now"
                                    )
                                )
                                commentDraft = ""
                                scope.launch {
                                    try {
                                        firestore
                                            .collection("pivo_posts")
                                            .document(targetPostId)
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
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                        ) {
                            Text(
                                text = "Post Comment",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // FULL-SCREEN STORY VIEWER OVERLAY
        if (showStoryViewer && viewerStories.isNotEmpty()) {
            PivoStoryViewerScreen(
                stories = viewerStories,
                initialIndex = viewerStartIndex,
                onClose = { showStoryViewer = false }
            )
        }

        // FULL-SCREEN POST & REEL STUDIO EDITOR OVERLAY
        if (showStudioEditor) {
            PivoStudioEditorScreen(
                initialMode = editorInitialMode,
                username = currentUser?.username.orEmpty().ifBlank { "pivo_user" },
                avatarUrl = currentUser?.avatarUrl.orEmpty(),
                onClose = { showStudioEditor = false },
                onPublished = { showStudioEditor = false }
            )
        }

        // 3-DOT POST OPTIONS DIALOG
        val menuData = activePostMenu
        if (menuData != null) {
            AlertDialog(
                onDismissRequest = { activePostMenu = null },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Post Options (@${menuData.authorUsername})",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PostOptionMenuRow(
                            icon = if (menuData.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            title = if (menuData.isSaved) "Unsave Post" else "Save Post",
                            tint = Color(0xFFD8B4FE),
                            onClick = {
                                if (currentUid.isNotBlank() && menuData.postId.isNotBlank()) {
                                    val userRef = firestore.collection("pivo_users").document(currentUid)
                                    if (menuData.isSaved) {
                                        userRef.update("savedPosts", FieldValue.arrayRemove(menuData.postId))
                                        Toast.makeText(context, "Removed from Saved", Toast.LENGTH_SHORT).show()
                                    } else {
                                        userRef.update("savedPosts", FieldValue.arrayUnion(menuData.postId))
                                        Toast.makeText(context, "Post Saved!", Toast.LENGTH_SHORT).show()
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
                                    editCaptionPostId = menuData.postId
                                    editCaptionDraft = menuData.caption
                                    activePostMenu = null
                                }
                            )

                            PostOptionMenuRow(
                                icon = Icons.Default.DeleteOutline,
                                title = "Delete Post",
                                tint = Color(0xFFEF4444),
                                onClick = {
                                    deleteConfirmPostId = menuData.postId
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
                                        Toast.makeText(context, "Post hidden from feed", Toast.LENGTH_SHORT).show()
                                    }
                                    activePostMenu = null
                                }
                            )

                            PostOptionMenuRow(
                                icon = Icons.Default.Flag,
                                title = "Report Post",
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
                                        Toast.makeText(context, "Post reported!", Toast.LENGTH_SHORT).show()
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

        // Delete Confirmation Dialog
        val targetDeleteId = deleteConfirmPostId
        if (targetDeleteId != null) {
            AlertDialog(
                onDismissRequest = { deleteConfirmPostId = null },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Delete this post?",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Ye post hamesha ke liye delete ho jayegi.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (targetDeleteId.isNotBlank()) {
                                firestore.collection("pivo_posts").document(targetDeleteId)
                                    .delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Post deleted!", Toast.LENGTH_SHORT).show()
                                    }
                                    .addOnFailureListener { err ->
                                        Toast.makeText(context, err.message ?: "Delete failed", Toast.LENGTH_SHORT).show()
                                    }
                            }
                            deleteConfirmPostId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmPostId = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        // Edit Caption Dialog
        val targetEditId = editCaptionPostId
        if (targetEditId != null) {
            AlertDialog(
                onDismissRequest = { editCaptionPostId = null },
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
                            if (targetEditId.isNotBlank()) {
                                firestore.collection("pivo_posts").document(targetEditId)
                                    .update("caption", editCaptionDraft.trim())
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Caption updated!", Toast.LENGTH_SHORT).show()
                                    }
                            }
                            editCaptionPostId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editCaptionPostId = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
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
