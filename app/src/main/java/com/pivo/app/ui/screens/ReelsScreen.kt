package com.pivo.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.model.Post
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun ReelsScreen(
    repository: PivoRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val myUid = remember { runCatching { repository.getCurrentUserId() }.getOrNull().orEmpty() }

    val postsFlow = remember {
        repository.getPostsFlow().catch { emit(emptyList()) }
    }
    val allPosts by postsFlow.collectAsState(initial = emptyList())
    val reels = remember(allPosts) {
        allPosts.filter { it.isReel || it.isVideo || it.mediaType.equals("video", ignoreCase = true) }
    }

    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reels",
                    tint = PivoViolet,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No Reels available yet",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Upload a video reel from Create tab to see it here.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(reels, key = { it.id.ifBlank { "${it.authorId}_${it.mediaUrl.hashCode()}" } }) { reel ->
            val isLiked = myUid.isNotBlank() && reel.likedBy.contains(myUid)
            val isSaved = myUid.isNotBlank() && reel.savedBy.contains(myUid)

            ReelCard(
                reel = reel,
                isLiked = isLiked,
                isSaved = isSaved,
                onLike = {
                    scope.launch {
                        repository.toggleLike(reel.id).onFailure {
                            Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSave = {
                    scope.launch {
                        repository.toggleSave(reel.id).onFailure {
                            Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ReelCard(
    reel: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onLike: () -> Unit,
    onSave: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CosmicSurface)
            .border(1.dp, DividerSoft, RoundedCornerShape(18.dp))
    ) {
        val previewImg = reel.thumbnailUrl.ifBlank { reel.mediaUrl }
        if (previewImg.isNotBlank()) {
            AsyncImage(
                model = previewImg,
                contentDescription = reel.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CosmicCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reel",
                    tint = TextSecondary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(VoidBlack.copy(alpha = 0.65f))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(PivoViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (reel.authorUsername.take(1).ifBlank { "P" }).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reel.authorUsername.ifBlank { "creator" },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (reel.authorVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = ElectricBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    if (reel.caption.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = reel.caption,
                            color = TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onLike) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) PivoMagenta else TextPrimary
                        )
                    }
                    Text(
                        text = reel.likeCount.toString(),
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) ElectricBlue else TextPrimary
                        )
                    }
                }
            }
        }
    }
}
