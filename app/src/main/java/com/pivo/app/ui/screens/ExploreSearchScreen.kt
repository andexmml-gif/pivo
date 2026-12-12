package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val GlowVoidBg = Color(0xFF0B0314)
private val GlowPlumBg = Color(0xFF17052C)
private val GlowCardBg = Color(0xFF1B092E)
private val GlowViolet = Color(0xFFA855F7)
private val GlowMagenta = Color(0xFFD946EF)

private data class RotatingHeadlineStyle(
    val text: String,
    val badge: String,
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val fontWeight: FontWeight,
    val letterSpacingSp: Float,
    val color: Color
)

private val RotatingExploreHeadlines = listOf(
    RotatingHeadlineStyle("Explore World", "COSMIC", FontFamily.SansSerif, FontStyle.Normal, FontWeight.ExtraBold, 0.5f, Color.White),
    RotatingHeadlineStyle("Explore New Gen World", "NEW GEN", FontFamily.SansSerif, FontStyle.Italic, FontWeight.Black, 1.1f, GlowMagenta),
    RotatingHeadlineStyle("Enter Cosmic Vibes", "VIBE", FontFamily.Serif, FontStyle.Normal, FontWeight.Bold, 0.4f, Color(0xFFE9D5FF)),
    RotatingHeadlineStyle("Discover Trend Makers", "TREND", FontFamily.Monospace, FontStyle.Normal, FontWeight.Bold, 0.2f, Color(0xFFF5D0FE)),
    RotatingHeadlineStyle("Next-Gen Reels Hub", "REELS", FontFamily.SansSerif, FontStyle.Normal, FontWeight.Black, 1.4f, Color(0xFFC084FC)),
    RotatingHeadlineStyle("Pulse Of PIVO", "PULSE", FontFamily.Serif, FontStyle.Italic, FontWeight.ExtraBold, 0.8f, Color(0xFFF472B6)),
    RotatingHeadlineStyle("Unleash Viral Drops", "DROPS", FontFamily.Monospace, FontStyle.Italic, FontWeight.Bold, 0.3f, Color(0xFFDDD6FE)),
    RotatingHeadlineStyle("Creator Cosmos Live", "LIVE", FontFamily.SansSerif, FontStyle.Normal, FontWeight.Bold, 0.9f, Color(0xFFE879F9))
)

private data class UploadedVideoEntry(
    val id: String = "",
    val ownerUid: String = "",
    val username: String = "",
    val avatarUrl: String = "",
    val titleOrCaption: String = "",
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val hashtags: List<String> = emptyList(),
    val likesCount: Int = 0,
    val createdAt: Long = 0L
)

private data class BokaChatMsg(
    val id: Long,
    val fromUser: Boolean,
    val text: String
)

private fun generateBokaAppGuideReply(question: String): String {
    val q = question.lowercase(Locale.ROOT)
    return when {
        q.contains("reel") || q.contains("video") || q.contains("upload") || q.contains("create") ->
            "PIVO mein video/reel upload karne ke liye bottom bar mein '+' (Create) par tap karo, apna video/reel chuno, caption aur #hashtags likho, aur post kar do. Post hote hi woh video Explore tab ki grid aur tumhari Profile mein dikhne lagega."
        q.contains("follow back") || q.contains("follow") ->
            "Jab koi creator tumhe follow karta hai, toh Explore mein uske card par 'Follow Back' button dikhta hai. Ek tap mein follow back ho jata hai, aur jo pehle se followed hain un par 'Following' dikhta hai."
        q.contains("search") || q.contains("hashtag") || q.contains("#") ->
            "Explore ke search bar mein tum kisi creator ka naam/@username, video ka caption/title, ya #hashtag likh sakte ho. Neeche wale #hashtag chips ya filter tabs (All, Creators, Videos, Hashtags) se bhi turant filter ho jata hai."
        q.contains("profile") || q.contains("dp") || q.contains("coin") || q.contains("refresh") ->
            "Kisi creator ke naam ya DP par tap karne par uski profile refresh hokar khulti hai. Apni Profile tab mein DP badalne, followers/following dekhne aur saved/uploaded reels check karne ka option milta hai."
        else ->
            "PIVO ek short-video aur creator discovery app hai: Explore se naye creators dhoondo, #hashtags aur video names search karo, kisi ki profile khol kar uske videos dekho, aur '+' se apni reels/videos share karo."
    }
}

private fun extractDpFromDoc(doc: DocumentSnapshot, fallback: String = ""): String {
    val keys = listOf("avatarUrl", "photoUrl", "profileUrl", "profileImage", "dpUrl", "imageUrl", "avatar")
    for (k in keys) {
        val v = doc.getString(k).orEmpty().trim()
        if (v.isNotBlank()) return v
    }
    return fallback.trim()
}

private fun parseHashtags(text: String): List<String> {
    if (text.isBlank()) return emptyList()
    return Regex("#([A-Za-z0-9_]+)")
        .findAll(text)
        .map { "#" + it.groupValues[1].lowercase(Locale.ROOT) }
        .distinct()
        .toList()
}

private fun makeThumbUrl(videoUrl: String, explicitThumb: String): String {
    if (explicitThumb.isNotBlank()) return explicitThumb
    if (videoUrl.contains("/video/upload/")) {
        return videoUrl
            .replace("/video/upload/", "/video/upload/so_1/")
            .substringBeforeLast(".") + ".jpg"
    }
    return videoUrl
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreSearchScreen(
    repository: PivoRepository,
    onOpenUserProfile: (PivoUser) -> Unit = {},
    onOpenUserProfileById: (String) -> Unit = {},
    onOpenVideo: (videoId: String, mediaUrl: String, caption: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)
    val followingList: List<String> = currentUser?.followingList ?: emptyList()

    var headlineIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2400L)
            headlineIndex = (headlineIndex + 1) % RotatingExploreHeadlines.size
        }
    }
    val activeHeadline = RotatingExploreHeadlines[headlineIndex]

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterTab by remember { mutableStateOf("All") }
    var activeVideoPreview by remember { mutableStateOf(null as UploadedVideoEntry?) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var showBokaSheet by remember { mutableStateOf(false) }
    var bokaInput by remember { mutableStateOf("") }
    val bokaMessages = remember {
        mutableStateListOf(
            BokaChatMsg(
                id = 1L,
                fromUser = false,
                text = "Namaste! Main Boka AI hoon. Mujhse poocho ki PIVO app kaise kaam karta hai — reels upload, follow back, hashtag search, ya profile ke baare mein."
            )
        )
    }

    var firestoreUsers by remember { mutableStateOf(emptyList<PivoUser>()) }
    var dpByUid by remember { mutableStateOf(emptyMap<String, String>()) }
    var dpByUsername by remember { mutableStateOf(emptyMap<String, String>()) }
    var uploadedVideos by remember { mutableStateOf(emptyList<UploadedVideoEntry>()) }

    LaunchedEffect(refreshTrigger) {
        try {
            val usersSnap = firestore.collection("pivo_users").get().await()
            val uidMap = mutableMapOf<String, String>()
            val unameMap = mutableMapOf<String, String>()
            val parsedUsers = mutableListOf<PivoUser>()

            for (doc in usersSnap.documents) {
                val obj = doc.toObject(PivoUser::class.java) ?: PivoUser()
                val docUid = obj.uid.ifBlank { doc.id }
                val dp = extractDpFromDoc(doc, obj.avatarUrl)
                val finalUser = obj.copy(
                    uid = docUid,
                    avatarUrl = dp
                )
                parsedUsers.add(finalUser)
                if (docUid.isNotBlank() && dp.isNotBlank()) {
                    uidMap[docUid] = dp
                }
                val uKey = finalUser.username.trim().lowercase(Locale.ROOT)
                if (uKey.isNotBlank() && dp.isNotBlank()) {
                    unameMap[uKey] = dp
                }
            }

            firestoreUsers = parsedUsers
            dpByUid = uidMap
            dpByUsername = unameMap
        } catch (_: Exception) {
        }

        try {
            val snap = firestore.collection("pivo_reels").get().await()
            uploadedVideos = snap.documents.mapNotNull { doc ->
                val mediaUrl = doc.getString("videoUrl")
                    ?: doc.getString("mediaUrl")
                    ?: return@mapNotNull null
                val caption = doc.getString("caption")
                    ?: doc.getString("title")
                    ?: ""
                val extraTags = (doc.get("hashtags") as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.lowercase(Locale.ROOT) }
                    ?.map { if (it.startsWith("#")) it else "#$it" }
                    .orEmpty()

                val likesList = doc.get("likes") as? List<*>
                val likesNum = (doc.getLong("likesCount")?.toInt()) ?: likesList?.size ?: 0
                val owner = doc.getString("userId") ?: doc.getString("uid").orEmpty()
                val uname = doc.getString("username") ?: "pivo_user"
                val vidDp = extractDpFromDoc(doc).ifBlank {
                    dpByUid[owner].orEmpty().ifBlank {
                        dpByUsername[uname.lowercase(Locale.ROOT)].orEmpty()
                    }
                }

                UploadedVideoEntry(
                    id = doc.getString("reelId") ?: doc.getString("id") ?: doc.id,
                    ownerUid = owner,
                    username = uname,
                    avatarUrl = vidDp,
                    titleOrCaption = caption.ifBlank { "Uploaded Video" },
                    mediaUrl = mediaUrl,
                    thumbnailUrl = makeThumbUrl(mediaUrl, doc.getString("thumbnailUrl").orEmpty()),
                    hashtags = (parseHashtags(caption) + extraTags).distinct(),
                    likesCount = likesNum,
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
        }
    }

    val mergedAllUsers: List<PivoUser> = remember(allUsers, firestoreUsers, dpByUid, dpByUsername) {
        val byId = LinkedHashMap<String, PivoUser>()
        (allUsers + firestoreUsers).forEach { u ->
            if (u.uid.isNotBlank()) {
                val existing = byId[u.uid]
                val resolvedDp = u.avatarUrl.ifBlank {
                    existing?.avatarUrl.orEmpty()
                }.ifBlank {
                    dpByUid[u.uid].orEmpty()
                }.ifBlank {
                    dpByUsername[u.username.lowercase(Locale.ROOT)].orEmpty()
                }
                byId[u.uid] = (existing ?: u).copy(
                    uid = u.uid,
                    username = u.username.ifBlank { existing?.username.orEmpty() },
                    fullName = u.fullName.ifBlank { existing?.fullName.orEmpty() },
                    bio = u.bio.ifBlank { existing?.bio.orEmpty() },
                    avatarUrl = resolvedDp,
                    isVerified = u.isVerified || (existing?.isVerified == true),
                    followingList = if (u.followingList.isNotEmpty()) u.followingList else existing?.followingList.orEmpty()
                )
            }
        }
        byId.values.toList()
    }

    val creators: List<PivoUser> = remember(mergedAllUsers, currentUid) {
        mergedAllUsers.filter { it.uid != currentUid && it.uid.isNotBlank() }
    }

    val hydratedVideos: List<UploadedVideoEntry> = remember(uploadedVideos, dpByUid, dpByUsername, mergedAllUsers) {
        val userMap = mergedAllUsers.associateBy { it.uid }
        uploadedVideos.map { video ->
            val liveDp = video.avatarUrl.ifBlank {
                userMap[video.ownerUid]?.avatarUrl.orEmpty()
            }.ifBlank {
                dpByUid[video.ownerUid].orEmpty()
            }.ifBlank {
                dpByUsername[video.username.lowercase(Locale.ROOT)].orEmpty()
            }
            video.copy(avatarUrl = liveDp)
        }
    }

    val rawLower = searchQuery.trim().lowercase(Locale.ROOT)
    val cleanQuery = rawLower.removePrefix("#")

    val filteredCreators: List<PivoUser> = remember(cleanQuery, creators) {
        if (cleanQuery.isEmpty()) {
            creators
        } else {
            creators.filter { user: PivoUser ->
                user.username.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    user.fullName.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    user.bio.lowercase(Locale.ROOT).contains(cleanQuery)
            }
        }
    }

    val filteredVideos: List<UploadedVideoEntry> = remember(cleanQuery, rawLower, hydratedVideos, selectedFilterTab) {
        if (cleanQuery.isEmpty()) {
            hydratedVideos
        } else {
            hydratedVideos.filter { video ->
                val matchesNameOrUser = video.titleOrCaption.lowercase(Locale.ROOT).contains(cleanQuery) ||
                    video.username.lowercase(Locale.ROOT).contains(cleanQuery)
                val matchesHashtag = video.hashtags.any { tag ->
                    tag.removePrefix("#").contains(cleanQuery) || tag.contains(rawLower)
                }
                if (selectedFilterTab == "Hashtags") matchesHashtag else (matchesNameOrUser || matchesHashtag)
            }
        }
    }

    val videoRows: List<List<UploadedVideoEntry>> = remember(filteredVideos) {
        filteredVideos.chunked(3)
    }

    val trendingHashtags: List<String> = remember(hydratedVideos) {
        val counts = mutableMapOf<String, Int>()
        hydratedVideos.forEach { vid ->
            vid.hashtags.forEach { tag ->
                counts[tag] = (counts[tag] ?: 0) + 1
            }
        }
        if (counts.isEmpty()) {
            listOf("#reels", "#trending", "#pivo", "#creator", "#music", "#gaming")
        } else {
            counts.entries.sortedByDescending { it.value }.map { it.key }.take(8)
        }
    }

    fun sendQuestionToBoka(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty()) return
        val baseId = System.currentTimeMillis()
        bokaMessages.add(BokaChatMsg(id = baseId, fromUser = true, text = trimmed))
        bokaMessages.add(
            BokaChatMsg(
                id = baseId + 1L,
                fromUser = false,
                text = generateBokaAppGuideReply(trimmed)
            )
        )
        bokaInput = ""
    }

    fun openFullProfileWithRefresh(targetUser: PivoUser) {
        if (targetUser.uid.isBlank() || targetUser.uid == currentUid) return
        refreshTrigger += 1
        onOpenUserProfileById(targetUser.uid)
        scope.launch {
            try {
                val freshSnap = firestore.collection("pivo_users").document(targetUser.uid).get().await()
                val freshObj = freshSnap.toObject(PivoUser::class.java)
                val freshDp = extractDpFromDoc(freshSnap, freshObj?.avatarUrl ?: targetUser.avatarUrl)
                val freshUser = (freshObj ?: targetUser).copy(
                    uid = targetUser.uid,
                    username = freshObj?.username?.ifBlank { targetUser.username } ?: targetUser.username,
                    fullName = freshObj?.fullName?.ifBlank { targetUser.fullName } ?: targetUser.fullName,
                    bio = freshObj?.bio?.ifBlank { targetUser.bio } ?: targetUser.bio,
                    avatarUrl = freshDp
                )
                onOpenUserProfile(freshUser)
            } catch (_: Exception) {
                onOpenUserProfile(targetUser)
            }
        }
    }

    fun toggleFollow(targetUser: PivoUser, isFollowed: Boolean) {
        if (currentUid.isBlank()) return
        val displayUsername = targetUser.username.ifBlank { targetUser.uid.take(8) }
        scope.launch {
            try {
                val myRef = firestore.collection("pivo_users").document(currentUid)
                val targetRef = firestore.collection("pivo_users").document(targetUser.uid)
                if (isFollowed) {
                    myRef.update("followingList", FieldValue.arrayRemove(targetUser.uid)).await()
                    targetRef.update("followersList", FieldValue.arrayRemove(currentUid)).await()
                    Toast.makeText(context, "Unfollowed @$displayUsername", Toast.LENGTH_SHORT).show()
                } else {
                    myRef.update("followingList", FieldValue.arrayUnion(targetUser.uid)).await()
                    targetRef.update("followersList", FieldValue.arrayUnion(currentUid)).await()
                    Toast.makeText(context, "Following @$displayUsername", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Action failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GlowPlumBg, GlowVoidBg, VoidBlack)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GlowMagenta.copy(alpha = 0.28f),
                            GlowViolet.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(x = 880f, y = 20f),
                        radius = 700f
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top-aligned Animated Multi-Style Headline Strip (fills top area cleanly)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(GlowCardBg.copy(alpha = 0.95f), GlowPlumBg.copy(alpha = 0.55f))
                            )
                        )
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(GlowViolet.copy(alpha = 0.35f), GlowMagenta.copy(alpha = 0.25f))),
                            RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(GlowMagenta.copy(alpha = 0.2f))
                                        .border(1.dp, GlowMagenta.copy(alpha = 0.45f), CircleShape)
                                        .padding(horizontal = 7.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${activeHeadline.badge} • ${headlineIndex + 1}/8",
                                        color = GlowMagenta,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${filteredCreators.size} creators • ${hydratedVideos.size} videos",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(3.dp))

                            AnimatedContent(
                                targetState = activeHeadline,
                                transitionSpec = {
                                    (fadeIn(tween(300)) + slideInVertically(tween(300)) { -it / 2 }) togetherWith
                                        (fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 2 })
                                },
                                label = "explore_headline_anim"
                            ) { itemStyle ->
                                Text(
                                    text = itemStyle.text,
                                    color = itemStyle.color,
                                    fontFamily = itemStyle.fontFamily,
                                    fontStyle = itemStyle.fontStyle,
                                    fontWeight = itemStyle.fontWeight,
                                    letterSpacing = itemStyle.letterSpacingSp.sp,
                                    fontSize = 21.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            IconButton(
                                onClick = { showBokaSheet = true },
                                modifier = Modifier
                                    .size(35.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(GlowMagenta, GlowViolet)))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Boka AI Guide",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            IconButton(
                                onClick = { refreshTrigger += 1 },
                                modifier = Modifier
                                    .size(35.dp)
                                    .clip(CircleShape)
                                    .background(GlowCardBg)
                                    .border(1.dp, GlowViolet.copy(alpha = 0.35f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = GlowMagenta,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Boka AI App Guide Banner + Quick Topics
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GlowCardBg, GlowPlumBg.copy(alpha = 0.9f))
                            )
                        )
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(GlowMagenta.copy(alpha = 0.5f), GlowViolet.copy(alpha = 0.4f))),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showBokaSheet = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(GlowMagenta, GlowViolet))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Boka AI • App Guide",
                                    color = TextPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Janiye PIVO app kaise kaam karta hai",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = "Ask AI",
                            color = GlowMagenta,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickPrompts = listOf(
                            "App kaise kaam karta hai?",
                            "Reels kaise upload karein?",
                            "Follow back kab aata hai?",
                            "Hashtag search kaise karein?"
                        )
                        items(quickPrompts) { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GlowVoidBg.copy(alpha = 0.7f))
                                    .border(1.dp, GlowViolet.copy(alpha = 0.35f), CircleShape)
                                    .clickable {
                                        sendQuestionToBoka(prompt)
                                        showBokaSheet = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    color = Color(0xFFF5D0FE),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = GlowMagenta)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Search account, video title, or #hashtag...",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GlowCardBg.copy(alpha = 0.92f),
                        unfocusedContainerColor = GlowCardBg.copy(alpha = 0.72f),
                        focusedBorderColor = GlowMagenta,
                        unfocusedBorderColor = GlowViolet.copy(alpha = 0.35f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filterTabs = listOf("All", "Creators", "Videos", "Hashtags")
                    items(filterTabs) { tab ->
                        val active = selectedFilterTab == tab
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(GlowMagenta, GlowViolet))
                                    else Brush.horizontalGradient(listOf(GlowCardBg, GlowCardBg))
                                )
                                .border(
                                    1.dp,
                                    if (active) Color.White.copy(alpha = 0.6f) else GlowViolet.copy(alpha = 0.3f),
                                    CircleShape
                                )
                                .clickable { selectedFilterTab = tab }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tab,
                                color = if (active) Color.White else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(trendingHashtags) { tag ->
                        val selectedTag = rawLower == tag || cleanQuery == tag.removePrefix("#")
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selectedTag) GlowViolet.copy(alpha = 0.32f) else GlowCardBg)
                                .border(
                                    1.dp,
                                    if (selectedTag) GlowMagenta else GlowViolet.copy(alpha = 0.25f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    searchQuery = if (selectedTag) "" else tag
                                    selectedFilterTab = "Videos"
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tag,
                                contentDescription = null,
                                tint = GlowMagenta,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = tag.removePrefix("#"),
                                color = TextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (selectedFilterTab == "All" || selectedFilterTab == "Creators") {
                if (filteredCreators.isNotEmpty()) {
                    item {
                        Text(
                            text = if (cleanQuery.isEmpty()) "Creators" else "Accounts",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(filteredCreators, key = { item: PivoUser -> "u_${item.uid}" }) { creator: PivoUser ->
                        val creatorId: String = creator.uid
                        val isFollowed: Boolean = followingList.contains(creatorId)
                        val followsMe: Boolean = currentUid.isNotBlank() &&
                            creator.followingList.contains(currentUid)
                        val displayUsername = creator.username.ifBlank { creatorId.take(8) }
                        val initialLetter: String = displayUsername
                            .take(1)
                            .uppercase(Locale.ROOT)
                            .ifBlank { "P" }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(GlowCardBg)
                                .border(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(GlowViolet.copy(alpha = 0.42f), GlowMagenta.copy(alpha = 0.24f))
                                    ),
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable { openFullProfileWithRefresh(creator) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CreatorDpAvatar(
                                avatarUrl = creator.avatarUrl,
                                fallbackInitial = initialLetter,
                                sizeDp = 46,
                                modifier = Modifier.clickable { openFullProfileWithRefresh(creator) }
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { openFullProfileWithRefresh(creator) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = creator.fullName.ifBlank { displayUsername },
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (creator.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verified",
                                            tint = GlowMagenta,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "@$displayUsername",
                                    color = GlowMagenta.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (creator.bio.isNotBlank()) {
                                    Text(
                                        text = creator.bio,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                val actionLabel = when {
                                    isFollowed -> "Following"
                                    followsMe -> "Follow Back"
                                    else -> "Follow"
                                }
                                val actionContainerColor = when {
                                    isFollowed -> CosmicSurface
                                    followsMe -> GlowMagenta
                                    else -> PivoViolet
                                }

                                Button(
                                    onClick = { toggleFollow(creator, isFollowed) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = actionContainerColor)
                                ) {
                                    Text(
                                        text = actionLabel,
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { openFullProfileWithRefresh(creator) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("View", color = TextPrimary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else if (selectedFilterTab == "Creators") {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No matching creators found.", color = TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            }

            if (selectedFilterTab == "All" || selectedFilterTab == "Videos" || selectedFilterTab == "Hashtags") {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = GlowMagenta,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (cleanQuery.isEmpty()) {
                                    "All Uploaded Videos (${filteredVideos.size})"
                                } else {
                                    "Videos & Hashtags (${filteredVideos.size})"
                                },
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                val preview = activeVideoPreview
                if (preview != null) {
                    item(key = "selected_video_bar") {
                        val owner = creators.firstOrNull { it.uid == preview.ownerUid }
                            ?: PivoUser(
                                uid = preview.ownerUid,
                                username = preview.username,
                                fullName = preview.username,
                                avatarUrl = preview.avatarUrl
                            )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlowCardBg)
                                .border(1.dp, GlowMagenta.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { openFullProfileWithRefresh(owner) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CreatorDpAvatar(
                                    avatarUrl = preview.avatarUrl,
                                    fallbackInitial = preview.username.take(1).uppercase(Locale.ROOT).ifBlank { "V" },
                                    sizeDp = 30
                                )
                                Column {
                                    Text(
                                        text = "@${preview.username.removePrefix("@")}",
                                        color = GlowMagenta,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = preview.titleOrCaption,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { activeVideoPreview = null },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close info", tint = TextSecondary)
                            }
                        }
                    }
                }

                if (filteredVideos.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlowCardBg)
                                .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Is naam ya hashtag se koi video nahi mila.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    items(videoRows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (colIndex in 0 until 3) {
                                val vid = rowItems.getOrNull(colIndex)
                                if (vid != null) {
                                    ProfileStyleVideoTile(
                                        video = vid,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            activeVideoPreview = vid
                                            onOpenVideo(vid.id, vid.mediaUrl, vid.titleOrCaption)
                                        }
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showBokaSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showBokaSheet = false },
                sheetState = sheetState,
                containerColor = GlowPlumBg,
                contentColor = TextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Boka AI • Kaise Kaam Karta Hai App",
                        color = GlowMagenta,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bokaMessages, key = { it.id }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.86f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (msg.fromUser) GlowViolet.copy(alpha = 0.35f)
                                            else GlowCardBg
                                        )
                                        .border(
                                            1.dp,
                                            if (msg.fromUser) GlowMagenta.copy(alpha = 0.45f)
                                            else GlowViolet.copy(alpha = 0.25f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = TextPrimary,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bokaInput,
                            onValueChange = { bokaInput = it },
                            placeholder = {
                                Text("Poocho app ke baare mein...", color = TextSecondary, fontSize = 12.5.sp)
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GlowCardBg,
                                unfocusedContainerColor = GlowCardBg,
                                focusedBorderColor = GlowMagenta,
                                unfocusedBorderColor = GlowViolet.copy(alpha = 0.35f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        IconButton(
                            onClick = { sendQuestionToBoka(bokaInput) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(GlowMagenta, GlowViolet)))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileStyleVideoTile(
    video: UploadedVideoEntry,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(GlowCardBg)
            .border(1.dp, GlowViolet.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        if (video.thumbnailUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.titleOrCaption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, VoidBlack.copy(alpha = 0.65f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(VoidBlack.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CreatorDpAvatar(
                avatarUrl = video.avatarUrl,
                fallbackInitial = video.username.take(1).uppercase(Locale.ROOT).ifBlank { "V" },
                sizeDp = 18
            )
            Text(
                text = video.username.removePrefix("@"),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CreatorDpAvatar(
    avatarUrl: String,
    fallbackInitial: String,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(GlowMagenta, GlowViolet)))
            .padding(if (sizeDp <= 22) 1.dp else 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(GlowPlumBg),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                SubcomposeAsyncImage(
                    model = avatarUrl,
                    contentDescription = "Profile DP",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = fallbackInitial,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = (sizeDp * 0.38f).sp
                )
            }
        }
    }
}
