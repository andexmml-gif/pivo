package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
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
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val postsFlow = remember { repository.getAllPostsFlow().catch { emit(ArrayList()) } }
    val allPosts: ArrayList<HashMap<String, Any>> by postsFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    // वीडियो/रील या सभी अपलोड की गई पोस्ट्स को रील्स फीड में दिखाना
    val reelsList = remember(allPosts) {
        val videoOnly = allPosts.filter { post ->
            val type = post["type"]?.toString().orEmpty()
            val mediaUrl = post["videoUrl"]?.toString()
                ?: post["mediaUrl"]?.toString()
                .orEmpty()
            type.equals("reel", ignoreCase = true) ||
                type.equals("video", ignoreCase = true) ||
                mediaUrl.contains(".mp4", ignoreCase = true)
        }
        videoOnly.ifEmpty { allPosts }
    }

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
                val postId = reelMap["postId"]?.toString().orEmpty()
                val authorUid = reelMap["userId"]?.toString()
                    ?: reelMap["uid"]?.toString()
                    ?: reelMap["authorId"]?.toString()
                    .orEmpty()
                val authorObj = allUsers.find { it.uid == authorUid }

                val authorUsername = authorObj?.username?.ifBlank { null }
                    ?: reelMap["username"]?.toString()
                    ?: "pivo_creator"
                val authorFullName = authorObj?.fullName?.ifBlank { authorUsername } ?: authorUsername
                val isVerified = authorObj?.isVerified ?: (reelMap["isVerified"] as? Boolean ?: false)

                val caption = reelMap["caption"]?.toString()
                    ?: reelMap["content"]?.toString()
                    ?: reelMap["text"]?.toString()
                    .orEmpty()
                val mediaUrl = reelMap["videoUrl"]?.toString()
                    ?: reelMap["mediaUrl"]?.toString()
                    ?: reelMap["imageUrl"]?.toString()
                    .orEmpty()

                val likedByList = (reelMap["likes"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val likesCount = (reelMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                val commentsList = reelMap["comments"] as? List<*> ?: emptyList<Any>()
                val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF160B28),
                                    VoidBlack,
                                    Color(0xFF0E071A)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    // सेंटर में रील कार्ड / प्रीव्यू
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.85f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CosmicSurface.copy(alpha = 0.75f))
                            .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(PivoViolet.copy(alpha = 0.25f))
                                .border(1.5.dp, PivoViolet, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Reel",
                                tint = TextPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (caption.isNotBlank()) {
                            Text(
                                text = caption,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (mediaUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = mediaUrl,
                                color = PivoViolet,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Swipe up for next reel (${pageIndex + 1}/${reelsList.size})",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    // दाईं तरफ़ लाइक, कमेंट, शेयर और कॉइन्स बटन
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    if (postId.isBlank() || currentUid.isBlank()) return@IconButton
                                    scope.launch {
                                        try {
                                            val postRef = FirebaseFirestore.getInstance()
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
                                            Toast.makeText(context, e.message ?: "Error", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color(0xFFEF4444) else TextPrimary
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
                                    Toast.makeText(
                                        context,
                                        "${commentsList.size} comments on this reel",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CosmicSurface)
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
                                .background(CosmicSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = TextPrimary
                            )
                        }

                        IconButton(
                            onClick = onOpenSpinAndSettings,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CosmicSurface)
                                .border(1.dp, GoldCoin, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Spin & Coins",
                                tint = GoldCoin
                            )
                        }
                    }

                    // नीचे बाईं तरफ़ क्रिएटर की जानकारी
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.75f)
                            .padding(bottom = 24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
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
                    }
                }
            }
        }

        // ऊपर हेडर बार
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
