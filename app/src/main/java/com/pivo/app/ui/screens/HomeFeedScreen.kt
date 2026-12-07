package com.pivo.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.model.Post
import com.pivo.app.data.model.Story
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoGradient
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenMessages: () -> Unit,
    onAddStory: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val myUid = remember { runCatching { repository.getCurrentUserId() }.getOrNull().orEmpty() }

    val postsFlow = remember { repository.getPostsFlow().catch { emit(emptyList()) } }
    val storiesFlow = remember { repository.getActiveStoriesFlow().catch { emit(emptyList()) } }

    val posts by postsFlow.collectAsState(initial = emptyList())
    val stories by storiesFlow.collectAsState(initial = emptyList())

    var isLiveActive by remember { mutableStateOf(false) }
    var liveTitle by remember { mutableStateOf("") }
    var showLiveDialog by remember { mutableStateOf(false) }

    val ambientBg = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1A0F33), Color(0xFF0B0917), VoidBlack, VoidBlack)
        )
    }
    val cornerGlow = remember {
        Brush.radialGradient(
            colors = listOf(PivoViolet.copy(alpha = 0.25f), PivoMagenta.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(180f, 90f),
            radius = 650f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBg)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(cornerGlow))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(PivoGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("P", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pivo",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = TextStyle(brush = PivoGradient)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isLiveActive) Color(0xFFDC2626) else CosmicCard)
                                .border(
                                    1.dp,
                                    if (isLiveActive) Color(0xFFFCA5A5) else PivoMagenta.copy(alpha = 0.65f),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { showLiveDialog = true }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isLiveActive) Color.White else PivoMagenta)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isLiveActive) "LIVE" else "GO LIVE",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            Toast.makeText(context, "Activity & Likes up to date", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = "Notifications",
                                tint = TextPrimary
                            )
                        }
                        IconButton(onClick = onOpenMessages) {
                            Icon(
                                imageVector = Icons.Outlined.Send,
                                contentDescription = "Messages",
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            if (isLiveActive) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF500724), Color(0xFF2E1065)))
                            )
                            .border(1.dp, PivoMagenta.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "● LIVE STREAMING • 1.2K VIEWING",
                                color = Color(0xFFF9A8D4),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = liveTitle.ifBlank { "PIVO Live Hangout" },
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { isLiveActive = false }) {
                            Text("End", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable(onClick = onAddStory)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(CosmicCard)
                                    .border(2.dp, PivoGradient, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Your Story",
                                    tint = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "Your story",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    items(stories, key = { it.id.ifBlank { "${it.authorId}_${it.expiresAt}" } }) { story ->
                        StoryRingBubble(story = story)
                    }
                }
                HorizontalDivider(color = DividerSoft.copy(alpha = 0.6f))
            }

            if (posts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 28.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CosmicSurface.copy(alpha = 0.92f))
                            .border(1.dp, PivoViolet.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(PivoGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = "Pivo",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Welcome to Pivo",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Apni pehli photo ya reel share karo, ya abhi LIVE jaake dosto se connect karo.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onAddStory,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                            ) {
                                Text("Create Story", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showLiveDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PivoMagenta)
                            ) {
                                Text("Go Live", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(posts, key = { it.id.ifBlank { "${it.authorId}_${it.caption.hashCode()}" } }) { post ->
                    val isLiked = myUid.isNotBlank() && post.likedBy.contains(myUid)
                    val isSaved = myUid.isNotBlank() && post.savedBy.contains(myUid)

                    FullBleedFeedCard(
                        post = post,
                        isLiked = isLiked,
                        isSaved = isSaved,
                        onToggleLike = {
                            scope.launch {
                                repository.toggleLike(post.id).onFailure {
                                    Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onToggleSave = {
                            scope.launch {
                                repository.toggleSave(post.id).onFailure {
                                    Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onShareClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Check out @${post.authorUsername} on PIVO: ${post.caption}")
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Share Post"))
                            }
                        }
                    )
                }
            }
        }
    }

    if (showLiveDialog) {
        AlertDialog(
            onDismissRequest = { showLiveDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Start PIVO Live", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = liveTitle,
                    onValueChange = { liveTitle = it },
                    placeholder = { Text("Live stream title...", color = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoMagenta,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isLiveActive = true
                        showLiveDialog = false
                        Toast.makeText(context, "You are LIVE now!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PivoMagenta)
                ) {
                    Text("Go Live", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLiveDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StoryRingBubble(story: Story) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .border(2.5.dp, PivoGradient, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(CosmicCard),
            contentAlignment = Alignment.Center
        ) {
            if (story.authorAvatar.isNotBlank()) {
                AsyncImage(
                    model = story.authorAvatar,
                    contentDescription = story.authorUsername,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = story.authorUsername.take(1).uppercase().ifBlank { "P" },
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = story.authorUsername.ifBlank { "user" },
            color = TextPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FullBleedFeedCard(
    post: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onShareClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, PivoGradient, CircleShape)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(CosmicCard),
                contentAlignment = Alignment.Center
            ) {
                if (post.authorAvatar.isNotBlank()) {
                    AsyncImage(
                        model = post.authorAvatar,
                        contentDescription = post.authorUsername,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = post.authorUsername.take(1).uppercase().ifBlank { "P" },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.authorUsername.ifBlank { "pivo_user" },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (post.authorVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = ElectricBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (post.location.isNotBlank()) {
                    Text(
                        text = post.location,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        val displayMedia = post.thumbnailUrl.ifBlank { post.mediaUrl }
        if (displayMedia.isNotBlank()) {
            AsyncImage(
                model = displayMedia,
                contentDescription = post.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(CosmicCard)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleLike) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) PivoMagenta else TextPrimary
                    )
                }
                Text(
                    text = "${post.likeCount}",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${post.commentCount}",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Outlined.Send,
                        contentDescription = "Share",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (isSaved) ElectricBlue else TextPrimary
                )
            }
        }

        if (post.caption.isNotBlank()) {
            Text(
                text = "${post.authorUsername}  ${post.caption}",
                color = TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = DividerSoft.copy(alpha = 0.5f))
    }
}
