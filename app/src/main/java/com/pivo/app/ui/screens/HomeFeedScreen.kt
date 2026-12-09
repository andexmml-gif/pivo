package com.pivo.app.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MapsUgc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Global App Language State — AuthScreen ya Profile se select ki gayi language
 * poore app (HomeFeed, Reels, Search, Profile) mein ek saath sync rehti hai.
 */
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

@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenReels: () -> Unit = {},
    onOpenMessages: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    LaunchedEffect(Unit) {
        PivoAppLanguage.init(context)
    }

    val langCode by PivoAppLanguage.currentLangCode.collectAsState()

    // Repository Flows (100% Real Firestore Data — No Dummy)
    val postsFlow = remember { repository.getAllPostsFlow().catch { emit(ArrayList()) } }
    val rawPosts: ArrayList<HashMap<String, Any>> by postsFlow.collectAsState(initial = ArrayList())

    val storiesFlow = remember { repository.getAllStoriesFlow().catch { emit(ArrayList()) } }
    val rawStories: ArrayList<HashMap<String, Any>> by storiesFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    // Agar Firestore profile mein language saved hai toh usse bhi sync kar lo
    LaunchedEffect(currentUser?.uid) {
        val dbLang = allUsers.find { it.uid == currentUid }
        if (dbLang != null) {
            PivoAppLanguage.init(context)
        }
    }

    // Real Reels Strip (sirf tab dikhega jab pivo_reels mein real videos honge)
    var realReelsList by remember { mutableStateOf<List<RealReelPreviewItem>>(emptyList()) }
    DisposableEffect(Unit) {
        val sub = firestore.collection("pivo_reels")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(8)
            .addSnapshotListener { snap, _ ->
                realReelsList = snap?.documents?.mapNotNull { d ->
                    val thumb = d.getString("thumbnailUrl")
                        ?: d.getString("videoUrl").orEmpty()
                    if (thumb.isBlank()) return@mapNotNull null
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

    // Saved posts tracking
    var savedPostIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_users").document(currentUid)
            .addSnapshotListener { doc, _ ->
                val rawSaved = doc?.get("savedPosts") as? List<*> ?: emptyList<Any>()
                savedPostIds = rawSaved.mapNotNull { it?.toString() }.toSet()
            }
        onDispose { sub.remove() }
    }

    // Feed Tabs: 0 = For You, 1 = Following
    var selectedTab by remember { mutableStateOf(0) }

    // Inline Comments State
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeCommentPostAuthor by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<FeedCommentItem>() }
    var commentDraft by remember { mutableStateOf("") }

    // Language-aware UI Strings (Default: English)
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

    // Mutual Follow Sets (Instagram Rule: Follow kiya ho + Follow back mila ho)
    val myFollowingSet = remember(currentUser) {
        currentUser?.followingList?.toSet() ?: emptySet()
    }
    val myFollowersSet = remember(currentUser) {
        currentUser?.followersList?.toSet() ?: emptySet()
    }

    // Active Stories Filter (Last 24 Hours Only)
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

    val myActiveStory = remember(activeStories, currentUid) {
        activeStories.firstOrNull { storyMap ->
            val uid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
            uid == currentUid
        }
    }

    // Sirf unhi doston ki story dikhe jinhone story lagayi hai AND mutual follow hai
    val mutualFriendsStories = remember(activeStories, myFollowingSet, myFollowersSet, currentUid) {
        activeStories
            .filter { storyMap ->
                val storyUid = storyMap["userId"]?.toString() ?: storyMap["uid"]?.toString().orEmpty()
                storyUid.isNotBlank() &&
                    storyUid != currentUid &&
                    myFollowingSet.contains(storyUid) &&
                    myFollowersSet.contains(storyUid)
            }
            .distinctBy { it["userId"]?.toString() ?: it["uid"]?.toString().orEmpty() }
    }

    // Posts Filter ("For You" vs "Following" + Private account protection)
    val filteredPosts = remember(rawPosts, selectedTab, myFollowingSet, allUsers, currentUid) {
        rawPosts.filter { postMap ->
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
    ) {
        // Cosmic Pink & Purple Nebula Glow Background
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. TOP HEADER ("P" Logo + "Pivo App" + Heart + DM Messages)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(10.dp, RoundedCornerShape(11.dp), ambientColor = pinkMagenta)
                                .clip(RoundedCornerShape(11.dp))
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
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pivo App",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Notifications", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = "Notifications",
                                tint = TextPrimary,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        IconButton(onClick = onOpenMessages) {
                            Icon(
                                imageVector = Icons.Outlined.MapsUgc,
                                contentDescription = "Chats",
                                tint = TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // 2. STORIES BAR ("Your story" + Mutual-Follow Friends Who Posted Active Stories)
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Always First: Your Story
                    item(key = "your_story_slot") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (myActiveStory != null) {
                                    val cap = myActiveStory["caption"]?.toString()
                                        ?: myActiveStory["text"]?.toString()
                                        ?: "Your active story"
                                    Toast.makeText(context, cap, Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Tap '+' below to add your story", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.5.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(Color(0xFFF472B6), Color(0xFFA855F7))
                                            ),
                                            shape = CircleShape
                                        )
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF272235)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val myAvatar = currentUser?.avatarUrl.orEmpty()
                                    if (myAvatar.isNotBlank()) {
                                        AsyncImage(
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
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFFF472B6), Color(0xFF9333EA))
                                            )
                                        )
                                        .border(1.5.dp, VoidBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Story",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = yourStoryLabel,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Mutual-Followed Friends Active Stories (Only when posted < 24h & mutual follow)
                    items(
                        mutualFriendsStories,
                        key = { it["storyId"]?.toString() ?: it.hashCode().toString() }
                    ) { storyMap ->
                        val storyUid = storyMap["userId"]?.toString()
                            ?: storyMap["uid"]?.toString().orEmpty()
                        val author = allUsers.find { it.uid == storyUid }
                        val uname = author?.username?.ifBlank { null }
                            ?: storyMap["username"]?.toString()
                            ?: "friend"
                        val avatar = author?.avatarUrl?.ifBlank { null }
                            ?: storyMap["avatarUrl"]?.toString()
                            ?: storyMap["mediaUrl"]?.toString().orEmpty()
                        val letter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(74.dp)
                                .clickable {
                                    val caption = storyMap["caption"]?.toString()
                                        ?: storyMap["text"]?.toString()
                                        ?: "Story by @$uname"
                                    Toast.makeText(context, caption, Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.5.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFFF472B6),
                                                Color(0xFFC084FC),
                                                Color(0xFF8B5CF6)
                                            )
                                        ),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF272235)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatar.isNotBlank()) {
                                    AsyncImage(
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
                                        fontSize = 24.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uname,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. SEGMENTED "For You" | "Following" TAB BAR
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1D172B))
                        .border(1.dp, borderSubtle, RoundedCornerShape(12.dp))
                ) {
                    listOf(forYouLabel, followingLabel).forEachIndexed { idx, label ->
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(
                                    if (isSelected) Color(0xFF120E1C) else Color(0xFF2B2538).copy(alpha = 0.7f)
                                )
                                .clickable { selectedTab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFFF472B6), Color(0xFFA855F7))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // 4. REAL REELS PREVIEW STRIP (Sirf tab dikhega jab real reels uploaded hon)
            if (realReelsList.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onOpenReels() }
                            ) {
                                Text(
                                    text = seeAllLabel,
                                    color = Color(0xFFD8B4FE),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = seeAllLabel,
                                    tint = Color(0xFFD8B4FE),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(realReelsList, key = { it.id }) { reel ->
                                Box(
                                    modifier = Modifier
                                        .width(122.dp)
                                        .height(166.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF1F1830))
                                        .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
                                        .clickable { onOpenReels() }
                                ) {
                                    AsyncImage(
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
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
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

            // 5. FEED POSTS (100% Real Data from pivo_posts)
            if (filteredPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardSurface)
                            .border(1.dp, borderSubtle, RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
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

                    val mediaUrl = postMap["mediaUrl"]?.toString()
                        ?: postMap["imageUrl"]?.toString().orEmpty()

                    val caption = postMap["caption"]?.toString()
                        ?: postMap["content"]?.toString()
                        ?: postMap["text"]?.toString()
                        ?: postMap["description"]?.toString()
                        .orEmpty()

                    val likedByList = (postMap["likes"] as? List<*>)?.mapNotNull { it as? String }
                        ?: (postMap["likedBy"] as? List<*>)?.mapNotNull { it as? String }
                        ?: emptyList()
                    val baseLikesCount = (postMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                    val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)
                    val isSaved = savedPostIds.contains(postId)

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
                        // Post Header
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
                                    if (authorAvatar.isNotBlank()) {
                                        AsyncImage(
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
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "More",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            if (authorUid == currentUid && postId.isNotBlank()) {
                                                firestore.collection("pivo_posts").document(postId).delete()
                                                Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                )
                            }
                        }

                        // Post Image (if uploaded)
                        if (mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = mediaUrl,
                                contentDescription = caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.45f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VoidBlack)
                            )
                        }

                        // Action Bar: Like, Comment, Share + Bookmark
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
                                            Toast.makeText(context, "Post link ready to share", Toast.LENGTH_SHORT).show()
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
                                        } else {
                                            userRef.update("savedPosts", FieldValue.arrayUnion(postId))
                                        }
                                    }
                            )
                        }

                        // Likes Count
                        Text(
                            text = "${formatLikesShort(baseLikesCount)} likes",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        // Caption with Highlighted #Hashtags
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

            // 6. INLINE COMMENTS SECTION (When user taps comment icon)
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
    }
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
