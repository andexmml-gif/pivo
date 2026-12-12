package com.pivo.app.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val GlowVoidBg = Color(0xFF0B0314)
private val GlowPlumBg = Color(0xFF17052C)
private val GlowCardBg = Color(0xFF1B092E)
private val GlowViolet = Color(0xFFA855F7)
private val GlowMagenta = Color(0xFFD946EF)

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

@Composable
fun ExploreSearchScreen(
    repository: PivoRepository,
    onOpenUserProfile: (PivoUser) -> Unit = {},
    onOpenVideo: (videoId: String, mediaUrl: String, caption: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)
    val followingList: List<String> = currentUser?.followingList ?: emptyList()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterTab by remember { mutableStateOf("All") } // "All", "Creators", "Videos", "Hashtags"
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var uploadedVideos by remember { mutableStateOf(emptyList<UploadedVideoEntry>()) }

    LaunchedEffect(refreshTrigger) {
        try {
            val snap = FirebaseFirestore.getInstance()
                .collection("pivo_reels")
                .get()
                .await()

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

                UploadedVideoEntry(
                    id = doc.getString("reelId") ?: doc.getString("id") ?: doc.id,
                    ownerUid = doc.getString("userId") ?: doc.getString("uid").orEmpty(),
                    username = doc.getString("username") ?: "pivo_user",
                    avatarUrl = doc.getString("avatarUrl") ?: doc.getString("authorAvatar").orEmpty(),
                    titleOrCaption = caption.ifBlank { "Uploaded Video" },
                    mediaUrl = mediaUrl,
                    thumbnailUrl = makeThumbUrl(mediaUrl, doc.getString("thumbnailUrl").orEmpty()),
                    hashtags = (parseHashtags(caption) + extraTags).distinct(),
                    likesCount = likesNum,
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            // Keep existing list on transient error
        }
    }

    val creators: List<PivoUser> = remember(allUsers, currentUid) {
        allUsers.filter { it.uid != currentUid && it.uid.isNotBlank() }
    }

    // Har creator ka latest DP map (taaki search & videos mein DP har jagah dikhe)
    val dpByUid: Map<String, String> = remember(allUsers) {
        allUsers.associate { it.uid to it.avatarUrl }
    }
    val dpByUsername: Map<String, String> = remember(allUsers) {
        allUsers.associate { it.username.lowercase(Locale.ROOT) to it.avatarUrl }
    }

    val hydratedVideos: List<UploadedVideoEntry> = remember(uploadedVideos, dpByUid, dpByUsername) {
        uploadedVideos.map { video ->
            val liveDp = video.avatarUrl.ifBlank {
                dpByUid[video.ownerUid].orEmpty().ifBlank {
                    dpByUsername[video.username.lowercase(Locale.ROOT)].orEmpty()
                }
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

    fun openFullProfileWithRefresh(targetUser: PivoUser) {
        if (targetUser.uid.isBlank()) return
        refreshTrigger += 1
        scope.launch {
            try {
                val freshSnap = FirebaseFirestore.getInstance()
                    .collection("pivo_users")
                    .document(targetUser.uid)
                    .get()
                    .await()
                val freshUser = freshSnap.toObject(PivoUser::class.java)
                    ?.copy(uid = freshSnap.id)
                    ?: targetUser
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
                val db = FirebaseFirestore.getInstance()
                val myRef = db.collection("pivo_users").document(currentUid)
                val targetRef = db.collection("pivo_users").document(targetUser.uid)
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
        // Cosmic Violet & Magenta ambient backdrop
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
                .height(210.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GlowMagenta.copy(alpha = 0.24f),
                            GlowViolet.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(x = 880f, y = 40f),
                        radius = 650f
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Explore Creators",
                            color = TextPrimary,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${filteredCreators.size} creators • ${hydratedVideos.size} uploaded videos",
                            color = TextSecondary,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = { refreshTrigger += 1 },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GlowCardBg)
                            .border(1.dp, GlowViolet.copy(alpha = 0.35f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = GlowMagenta,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = GlowMagenta
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = TextSecondary
                                )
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

            // Filter Pills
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

            // Trending Hashtags Strip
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

            // Creators / Accounts Section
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
                        // Creator ne agar humein follow kiya hua hai tabhi "Follow Back" dikhega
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
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = actionContainerColor
                                    )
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

            // All Uploaded Videos + Video Name & Hashtag Search Results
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
                    items(filteredVideos, key = { vid -> "v_${vid.id}" }) { video ->
                        val ownerUser = remember(video.ownerUid, creators) {
                            creators.firstOrNull { it.uid == video.ownerUid }
                                ?: PivoUser(
                                    uid = video.ownerUid,
                                    username = video.username,
                                    fullName = video.username,
                                    avatarUrl = video.avatarUrl
                                )
                        }
                        val ownerInitial = video.username
                            .take(1)
                            .uppercase(Locale.ROOT)
                            .ifBlank { "V" }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(GlowCardBg)
                                .border(1.dp, GlowViolet.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openFullProfileWithRefresh(ownerUser) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CreatorDpAvatar(
                                        avatarUrl = video.avatarUrl,
                                        fallbackInitial = ownerInitial,
                                        sizeDp = 34
                                    )
                                    Text(
                                        text = "@${video.username.removePrefix("@")}",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = "${video.likesCount} likes",
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(VoidBlack)
                                    .clickable {
                                        onOpenVideo(video.id, video.mediaUrl, video.titleOrCaption)
                                    }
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
                                                colors = listOf(Color.Transparent, VoidBlack.copy(alpha = 0.72f))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(GlowMagenta.copy(alpha = 0.9f)),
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

                            Text(
                                text = video.titleOrCaption,
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
                                    onOpenVideo(video.id, video.mediaUrl, video.titleOrCaption)
                                }
                            )

                            if (video.hashtags.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(video.hashtags) { tag ->
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(GlowViolet.copy(alpha = 0.2f))
                                                .border(1.dp, GlowMagenta.copy(alpha = 0.35f), CircleShape)
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = tag,
                                                color = GlowMagenta,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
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
            .padding(2.dp),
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
