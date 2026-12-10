package com.pivo.app.ui.screens

import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsScreen(
    repository: PivoRepository,
    onOpenSpinAndSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val reelsFlow = remember { repository.getAllReelsFlow().catch { emit(ArrayList()) } }
    val reelsList: ArrayList<HashMap<String, Any>> by reelsFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var isMuted by remember { mutableStateOf(false) }
    var activeCommentReelId by remember { mutableStateOf(null as String?) }
    var commentDraft by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        if (reelsList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "PIVO Reels",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No reels uploaded yet. Create one from the + tab!",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onOpenSpinAndSettings,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = GoldCoin
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Spin & Coins",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reelsList.size })

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val reelMap = reelsList[pageIndex]
                val isCurrentPage = pagerState.currentPage == pageIndex

                val reelId = reelMap["reelId"]?.toString()
                    ?: reelMap["id"]?.toString()
                    .orEmpty()
                val authorUid = reelMap["userId"]?.toString()
                    ?: reelMap["uid"]?.toString()
                    ?: reelMap["authorId"]?.toString()
                    .orEmpty()
                val authorObj = allUsers.find { it.uid == authorUid }

                val authorUsername = authorObj?.username?.ifBlank { null }
                    ?: reelMap["username"]?.toString()
                    ?: "pivo_creator"
                val authorFullName = authorObj?.fullName?.ifBlank { authorUsername } ?: authorUsername
                val authorAvatar = authorObj?.avatarUrl?.ifBlank { null }
                    ?: reelMap["avatarUrl"]?.toString().orEmpty()
                val isVerified = authorObj?.isVerified ?: (reelMap["isVerified"] as? Boolean ?: false)

                val caption = reelMap["caption"]?.toString()
                    ?: reelMap["content"]?.toString()
                    ?: reelMap["text"]?.toString()
                    .orEmpty()
                val videoUrl = (reelMap["videoUrl"]?.toString()
                    ?: reelMap["mediaUrl"]?.toString()
                    .orEmpty()).trim()
                val thumbUrl = reelMap["thumbnailUrl"]?.toString().orEmpty()

                val songTitle = reelMap["songTitle"]?.toString().orEmpty().ifBlank { "Original Sound" }
                val songArtist = reelMap["songArtist"]?.toString().orEmpty().ifBlank { authorUsername }

                // Movable On-Screen Text from Studio Editor
                val overlayText = reelMap["overlayText"]?.toString().orEmpty()
                val overlayOffsetX = (reelMap["overlayOffsetX"] as? Number)?.toFloat() ?: 0f
                val overlayOffsetY = (reelMap["overlayOffsetY"] as? Number)?.toFloat() ?: 0f
                val overlayColor = when (val oc = reelMap["overlayColor"]) {
                    is Number -> Color(oc.toLong().toULong())
                    else -> Color.White
                }
                val overlaySizeSp = ((reelMap["overlaySizeSp"] as? Number)?.toFloat() ?: 22f).coerceIn(14f, 36f)

                val likedByList = (reelMap["likes"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val likesCount = (reelMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                val commentsList = reelMap["comments"] as? List<*> ?: emptyList<Any>()
                val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidBlack)
                        .clickable { isMuted = !isMuted }
                ) {
                    // 1. Full-Screen Video Player
                    if (videoUrl.startsWith("http")) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(videoUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        val vol = if (isMuted) 0f else 1f
                                        mp.setVolume(vol, vol)
                                        if (isCurrentPage) start()
                                    }
                                    setOnErrorListener { _, _, _ -> true }
                                }
                            },
                            update = { view ->
                                if (isCurrentPage) {
                                    if (!view.isPlaying) {
                                        try {
                                            view.start()
                                        } catch (_: Exception) {
                                        }
                                    }
                                } else if (view.isPlaying) {
                                    try {
                                        view.pause()
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (thumbUrl.startsWith("http")) {
                        SubcomposeAsyncImage(
                            model = thumbUrl,
                            contentDescription = caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1A0B2E), VoidBlack, Color(0xFF2E1065))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Reel",
                                tint = TextPrimary,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }

                    // Bottom Gradient for readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )

                    // 2. Movable On-Screen Text Overlay
                    if (overlayText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset {
                                    IntOffset(
                                        overlayOffsetX.roundToInt(),
                                        overlayOffsetY.roundToInt()
                                    )
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.36f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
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

                    // 3. Right Side Action Buttons (Like, Comment, Share, Mute, Coins)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    if (reelId.isBlank() || currentUid.isBlank()) return@IconButton
                                    scope.launch {
                                        try {
                                            val reelRef = firestore
                                                .collection("pivo_reels")
                                                .document(reelId)
                                            if (isLiked) {
                                                reelRef.update(
                                                    "likes", FieldValue.arrayRemove(currentUid),
                                                    "likesCount", FieldValue.increment(-1L)
                                                ).await()
                                            } else {
                                                reelRef.update(
                                                    "likes", FieldValue.arrayUnion(currentUid),
                                                    "likesCount", FieldValue.increment(1L)
                                                ).await()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, e.message ?: "Error", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface.copy(alpha = 0.78f))
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color(0xFFEC4899) else TextPrimary
                                )
                            }
                            Text(
                                text = "$likesCount",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    activeCommentReelId = if (activeCommentReelId == reelId) null else reelId
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface.copy(alpha = 0.78f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Comments",
                                    tint = TextPrimary
                                )
                            }
                            Text(
                                text = "${commentsList.size}",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Reel link copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface.copy(alpha = 0.78f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = TextPrimary
                            )
                        }

                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface.copy(alpha = 0.78f))
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Mute/Unmute",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onOpenSpinAndSettings,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface.copy(alpha = 0.78f))
                                .border(1.dp, GoldCoin, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Spin & Coins",
                                tint = GoldCoin
                            )
                        }
                    }

                    // 4. Bottom-Left Creator Info, Caption & Song
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.76f)
                            .padding(start = 16.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                if (authorAvatar.startsWith("http")) {
                                    SubcomposeAsyncImage(
                                        model = authorAvatar,
                                        contentDescription = authorUsername,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = authorFullName,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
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
                                Text(
                                    text = "@$authorUsername",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (caption.isNotBlank()) {
                            Text(
                                text = caption,
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$songTitle • $songArtist",
                                color = TextPrimary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 5. Inline Comment Drawer for Active Reel
                    if (activeCommentReelId == reelId && reelId.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .background(CosmicSurface)
                                .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Comments (${commentsList.size})",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                IconButton(
                                    onClick = { activeCommentReelId = null },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                                }
                            }

                            commentsList.takeLast(4).forEach { rawItem ->
                                val cMap = rawItem as? Map<*, *>
                                val cUser = cMap?.get("username")?.toString() ?: "user"
                                val cText = cMap?.get("text")?.toString().orEmpty()
                                if (cText.isNotBlank()) {
                                    Text(
                                        text = "@$cUser: $cText",
                                        color = TextPrimary,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = commentDraft,
                                    onValueChange = { commentDraft = it },
                                    placeholder = { Text("Add a comment...", color = TextSecondary, fontSize = 12.5.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PivoViolet,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Button(
                                    onClick = {
                                        val clean = commentDraft.trim()
                                        if (clean.isEmpty() || currentUid.isBlank()) return@Button
                                        val myUname = currentUser?.username?.ifBlank { "user" } ?: "user"
                                        commentDraft = ""
                                        scope.launch {
                                            try {
                                                firestore.collection("pivo_reels")
                                                    .document(reelId)
                                                    .update(
                                                        "comments",
                                                        FieldValue.arrayUnion(
                                                            mapOf(
                                                                "uid" to currentUid,
                                                                "username" to myUname,
                                                                "text" to clean,
                                                                "timestamp" to System.currentTimeMillis()
                                                            )
                                                        )
                                                    ).await()
                                            } catch (e: Exception) {
                                                Toast.makeText(context, e.message ?: "Failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                                ) {
                                    Text("Post", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PIVO Reels",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            IconButton(
                onClick = onOpenSpinAndSettings,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CosmicSurface.copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Rewards",
                    tint = GoldCoin
                )
            }
        }
    }
}
