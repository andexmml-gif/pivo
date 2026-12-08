package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.model.Post
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.data.repository.PostComment
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoEmptyBox
import com.pivo.app.ui.theme.PivoGradient
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoPrimaryButton
import com.pivo.app.ui.theme.PivoScreenShell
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

    val postsFlow = remember { repository.getPostsFlow().catch { emit(emptyList()) } }
    val allPosts by postsFlow.collectAsState(initial = emptyList())

    var selectedTab by remember { mutableStateOf(0) } // 0 = Reels, 1 = Friends
    var activeCommentReel by remember { mutableStateOf<Post?>(null) }

    val reels = remember(allPosts, selectedTab, myUid) {
        val videoPosts = allPosts.filter {
            it.isReel || it.isVideo || it.mediaType.equals("video", ignoreCase = true)
        }
        if (selectedTab == 1 && myUid.isNotBlank()) {
            videoPosts.filter { it.authorId != myUid }
        } else {
            videoPosts
        }
    }

    PivoScreenShell {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reels",
                color = if (selectedTab == 0) TextPrimary else TextSecondary,
                fontWeight = if (selectedTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 18.sp,
                modifier = Modifier.clickable { selectedTab = 0 }
            )
            Text(
                text = "Friends",
                color = if (selectedTab == 1) TextPrimary else TextSecondary,
                fontWeight = if (selectedTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 18.sp,
                modifier = Modifier.clickable { selectedTab = 1 }
            )
        }

        if (reels.isEmpty()) {
            PivoEmptyBox(
                icon = Icons.Default.PlayArrow,
                title = "No Reels yet",
                subtitle = "Create tab se apni pehli reel upload karo ya feed check karo."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reels, key = { it.id.ifBlank { "${it.authorId}_${it.mediaUrl.hashCode()}" } }) { reel ->
                    val isLiked = myUid.isNotBlank() && reel.likedBy.contains(myUid)
                    val isSaved = myUid.isNotBlank() && reel.savedBy.contains(myUid)

                    ReelCardItem(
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
                        onDoubleTapLike = {
                            if (!isLiked) {
                                scope.launch {
                                    repository.toggleLike(reel.id).onFailure {
                                        Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        onCommentClick = {
                            activeCommentReel = reel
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
    }

    val targetReel = activeCommentReel
    if (targetReel != null) {
        ReelCommentsDialog(
            reel = targetReel,
            repository = repository,
            onDismiss = { activeCommentReel = null }
        )
    }
}

@Composable
private fun ReelCardItem(
    reel: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onSave: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(540.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicSurface)
            .border(1.dp, DividerSoft, RoundedCornerShape(20.dp))
            .pointerInput(reel.id) {
                detectTapGestures(
                    onDoubleTap = { onDoubleTapLike() }
                )
            }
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
                .background(VoidBlack.copy(alpha = 0.72f))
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
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PivoGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (reel.authorUsername.take(1).ifBlank { "P" }).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reel.authorUsername.ifBlank { "creator" },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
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
                        Spacer(modifier = Modifier.height(8.dp))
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
                            tint = if (isLiked) PivoMagenta else TextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = reel.likeCount.toString(),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    IconButton(onClick = onCommentClick) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = reel.commentCount.toString(),
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) ElectricBlue else TextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelCommentsDialog(
    reel: Post,
    repository: PivoRepository,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val commentsFlow = remember(reel.id) {
        repository.getCommentsFlow(reel.id).catch { emit(emptyList()) }
    }
    val comments by commentsFlow.collectAsState(initial = emptyList())

    var draftComment by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        title = {
            Text(
                text = "Reel Comments • ${reel.authorUsername.ifBlank { "Creator" }}",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (comments.isEmpty()) {
                    Text(
                        text = "Abhi koi comment nahi hai. Pehla comment likho!",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(comments, key = { it.id.ifBlank { "${it.authorId}_${it.timestamp}" } }) { item: PostComment ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CosmicCard)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = item.authorUsername,
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.text,
                                    color = TextPrimary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draftComment,
                        onValueChange = { draftComment = it },
                        placeholder = { Text("Comment likho...", color = TextSecondary, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PivoPrimaryButton(
                        text = if (isSending) "..." else "Post",
                        enabled = !isSending,
                        onClick = {
                            val textToSend = draftComment.trim()
                            if (textToSend.isBlank()) return@PivoPrimaryButton
                            isSending = true
                            scope.launch {
                                repository.addComment(reel.id, textToSend).onSuccess {
                                    draftComment = ""
                                }.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.message ?: "Comment bhejne mein error aaya",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                isSending = false
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}
