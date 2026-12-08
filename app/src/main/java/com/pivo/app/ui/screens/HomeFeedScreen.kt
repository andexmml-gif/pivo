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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.model.Post
import com.pivo.app.data.model.Story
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
import com.pivo.app.ui.theme.PivoUiStyle
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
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

    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var activeStory by remember { mutableStateOf<Story?>(null) }

    PivoScreenShell {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
                    Text(
                        text = "PIVO",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (PivoUiStyle.layout.showHomeAlertsIcon) {
                            IconButton(onClick = {
                                Toast.makeText(context, "No new alerts", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    imageVector = Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary
                                )
                            }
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

            if (PivoUiStyle.layout.showHomeStoryBar) {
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
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(CosmicCard)
                                        .border(2.dp, PivoGradient, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Story",
                                        tint = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "Your Story",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        items(stories, key = { it.id.ifBlank { "${it.authorId}_${it.expiresAt}" } }) { story ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { activeStory = story }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, PivoGradient, CircleShape)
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
                    }
                    HorizontalDivider(color = DividerSoft.copy(alpha = 0.6f))
                }
            }

            if (posts.isEmpty()) {
                item {
                    PivoEmptyBox(
                        icon = Icons.Default.PhotoLibrary,
                        title = "Feed abhi khaali hai",
                        subtitle = "Apni pehli photo ya reel post karke feed shuru karo.",
                        actionText = "Create Story / Post",
                        onActionClick = onAddStory
                    )
                }
            } else {
                items(posts, key = { it.id.ifBlank { "${it.authorId}_${it.caption.hashCode()}" } }) { post ->
                    val isLiked = myUid.isNotBlank() && post.likedBy.contains(myUid)
                    val isSaved = myUid.isNotBlank() && post.savedBy.contains(myUid)

                    FeedPostItem(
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
                        onCommentClick = {
                            activeCommentPost = post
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

    val targetPost = activeCommentPost
    if (targetPost != null) {
        PostCommentsDialog(
            post = targetPost,
            repository = repository,
            onDismiss = { activeCommentPost = null }
        )
    }

    val targetStory = activeStory
    if (targetStory != null) {
        StoryViewerDialog(
            story = targetStory,
            onDismiss = { activeStory = null }
        )
    }
}

@Composable
private fun StoryViewerDialog(
    story: Story,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(2.dp, PivoGradient, CircleShape)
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
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = story.authorUsername.ifBlank { "pivo_user" },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicCard),
                contentAlignment = Alignment.Center
            ) {
                if (story.mediaUrl.isNotBlank()) {
                    AsyncImage(
                        model = story.mediaUrl,
                        contentDescription = story.authorUsername,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "No story media available",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            PivoPrimaryButton(
                text = "Close",
                onClick = onDismiss
            )
        }
    )
}

@Composable
private fun PostCommentsDialog(
    post: Post,
    repository: PivoRepository,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val commentsFlow = remember(post.id) {
        repository.getCommentsFlow(post.id).catch { emit(emptyList()) }
    }
    val comments by commentsFlow.collectAsState(initial = emptyList())

    var draftComment by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        title = {
            Text(
                text = "Comments • ${post.authorUsername.ifBlank { "Post" }}",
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
                                repository.addComment(post.id, textToSend).onSuccess {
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

@Composable
private fun FeedPostItem(
    post: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onToggleLike: () -> Unit,
    onCommentClick: () -> Unit,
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
                IconButton(onClick = onCommentClick) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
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
