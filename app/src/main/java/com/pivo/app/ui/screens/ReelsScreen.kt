package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pivo.app.core.Constants
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReelsViewModel(private val repository: PivoRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<PivoUser?>(null)
    val currentUser: StateFlow<PivoUser?> = _currentUser.asStateFlow()

    private val _reels = MutableStateFlow<List<Post>>(emptyList())
    val reels: StateFlow<List<Post>> = _reels.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.getCurrentUserFlow().collectLatest { _currentUser.value = it }
        }
        viewModelScope.launch {
            repository.getPostsFlow().collectLatest { posts ->
                _reels.value = posts.filter { it.isReel || it.isVideo || it.mediaType == "video" }
            }
        }
    }

    fun toggleLike(postId: String) {
        if (postId.isBlank()) return
        viewModelScope.launch {
            repository.toggleLike(postId).onFailure {
                _errorMessage.value = it.message ?: "Failed to like"
            }
        }
    }

    fun toggleSave(postId: String) {
        if (postId.isBlank()) return
        viewModelScope.launch {
            repository.toggleSave(postId).onFailure {
                _errorMessage.value = it.message ?: "Failed to save"
            }
        }
    }

    fun toggleFollow(authorId: String) {
        if (authorId.isBlank()) return
        viewModelScope.launch {
            repository.toggleFollow(authorId).onFailure {
                _errorMessage.value = it.message ?: "Failed to follow"
            }
        }
    }

    fun repost(post: Post) {
        viewModelScope.launch {
            val res = repository.createPostOrStory(
                mediaUrl = post.mediaUrl,
                thumbnailUrl = post.thumbnailUrl,
                caption = "Reposted reel from @${post.authorUsername}",
                location = post.location,
                isReel = true,
                isStory = false
            )
            if (res.isSuccess) {
                _errorMessage.value = "Reel reposted!"
            } else {
                _errorMessage.value = res.exceptionOrNull()?.message ?: "Repost failed"
            }
        }
    }

    fun addComment(postId: String, text: String, onSuccess: () -> Unit) {
        if (postId.isBlank() || text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, text).onSuccess {
                onSuccess()
                _errorMessage.value = "Comment added!"
            }.onFailure {
                _errorMessage.value = it.message ?: "Failed to add comment"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    class Factory(private val repository: PivoRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReelsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ReelsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Composable
fun ReelsScreen(repository: PivoRepository) {
    val context = LocalContext.current
    val viewModel: ReelsViewModel = viewModel(
        factory = ReelsViewModel.Factory(repository)
    )

    val currentUser by viewModel.currentUser.collectAsState()
    val reels by viewModel.reels.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(errorMessage) {
        val msg = errorMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = "No Reels",
                    tint = TextSecondary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("No Reels yet.", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Be the first to create one!", color = TextSecondary, fontSize = 14.sp)
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })

    VerticalPager(
        state = pagerState,
        key = { index -> reels[index].id.ifBlank { "reel_$index" } },
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) { page ->
        val reel = reels[page]
        val isCurrentPage = pagerState.currentPage == page
        ReelItem(
            reel = reel,
            isActive = isCurrentPage,
            currentUser = currentUser,
            onLikeClick = { viewModel.toggleLike(reel.id) },
            onSaveClick = { viewModel.toggleSave(reel.id) },
            onFollowClick = { viewModel.toggleFollow(reel.authorId) },
            onCommentClick = { selectedPostForComments = reel },
            onRepostClick = { viewModel.repost(reel) }
        )
    }

    selectedPostForComments?.let { post ->
        ReelCommentBottomSheet(
            post = post,
            onDismiss = { selectedPostForComments = null },
            onCommentSubmit = { text ->
                viewModel.addComment(post.id, text) { }
            }
        )
    }
}

@Composable
fun ReelItem(
    reel: Post,
    isActive: Boolean,
    currentUser: PivoUser?,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onFollowClick: () -> Unit,
    onCommentClick: () -> Unit,
    onRepostClick: () -> Unit
) {
    val context = LocalContext.current
    val isLiked = currentUser != null && reel.likedBy.contains(currentUser.uid)
    val isSaved = currentUser != null && reel.savedBy.contains(currentUser.uid)
    val isFollowing = currentUser != null && currentUser.followingList.contains(reel.authorId)

    var userPaused by remember(reel.id) { mutableStateOf(false) }

    val exoPlayer = remember(reel.mediaUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(reel.mediaUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(isActive, userPaused) {
        if (isActive && !userPaused) {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        } else {
            exoPlayer.playWhenReady = false
            exoPlayer.pause()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = reel.thumbnailUrl.ifBlank { reel.mediaUrl },
            contentDescription = "Thumbnail",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    userPaused = !userPaused
                }
        )

        if (userPaused) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 84.dp, end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ReelActionButton(
                icon = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                label = "${reel.likeCount}",
                tint = if (isLiked) PivoMagenta else Color.White,
                onClick = onLikeClick
            )
            ReelActionButton(
                icon = Icons.Default.ChatBubbleOutline,
                label = "${reel.commentCount}",
                tint = Color.White,
                onClick = onCommentClick
            )
            ReelActionButton(
                icon = Icons.Default.Autorenew,
                label = "Repost",
                tint = Color.White,
                onClick = onRepostClick
            )
            ReelActionButton(
                icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                label = "Save",
                tint = if (isSaved) GoldCoin else Color.White,
                onClick = onSaveClick
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .statusBarsPadding()
                .padding(bottom = 84.dp, start = 16.dp, end = 80.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = reel.authorAvatar,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CosmicCard)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "@${reel.authorUsername}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (reel.authorVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (currentUser != null && currentUser.uid != reel.authorId) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onFollowClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) CosmicSurface else Color.Transparent
                        ),
                        border = BorderStroke(1.dp, Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = if (isFollowing) "Following" else "Follow",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (reel.caption.isNotBlank()) {
                Text(
                    text = reel.caption,
                    color = Color.White,
                    fontSize = 14.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (reel.location.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = Color.LightGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(reel.location, color = Color.LightGray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ReelActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                .size(48.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelCommentBottomSheet(
    post: Post,
    onDismiss: () -> Unit,
    onCommentSubmit: (String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf<List<PostCommentItem>>(emptyList()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    DisposableEffect(post.id) {
        if (post.id.isBlank()) return@DisposableEffect onDispose { }
        val registration = FirebaseFirestore.getInstance()
            .collection(Constants.COL_POSTS)
            .document(post.id)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                comments = snapshot?.documents?.map { doc ->
                    PostCommentItem(
                        id = doc.id,
                        authorUsername = doc.getString("authorUsername").orEmpty(),
                        authorAvatar = doc.getString("authorAvatar").orEmpty(),
                        text = doc.getString("text").orEmpty()
                    )
                }.orEmpty()
            }
        onDispose { registration.remove() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Comments (${comments.size})",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (comments.isEmpty()) {
                Text(
                    text = "No comments yet. Start the conversation!",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = comment.authorAvatar,
                                contentDescription = "Comment Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(CosmicCard)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = comment.authorUsername,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = comment.text,
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add a comment...", color = TextSecondary) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CosmicCard,
                        unfocusedContainerColor = CosmicCard,
                        focusedBorderColor = PivoViolet,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onCommentSubmit(commentText)
                            commentText = ""
                        }
                    },
                    modifier = Modifier.background(PivoViolet, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
