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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pivo.app.core.Constants
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.model.Story
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoGradient
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.StoryGradient
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class PostCommentItem(
    val id: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val text: String = ""
)

class HomeFeedViewModel(private val repository: PivoRepository) : ViewModel() {

    private val _user = MutableStateFlow<PivoUser?>(null)
    val user: StateFlow<PivoUser?> = _user.asStateFlow()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _stories = MutableStateFlow<List<Story>>(emptyList())
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.getCurrentUserFlow().collectLatest { _user.value = it }
        }
        viewModelScope.launch {
            repository.getPostsFlow().collectLatest { _posts.value = it }
        }
        viewModelScope.launch {
            repository.getActiveStoriesFlow().collectLatest { _stories.value = it }
        }
    }

    fun toggleLike(postId: String) {
        if (postId.isBlank()) return
        viewModelScope.launch {
            repository.toggleLike(postId).onFailure {
                _errorMessage.value = it.message ?: "Failed to like post"
            }
        }
    }

    fun toggleSave(postId: String) {
        if (postId.isBlank()) return
        viewModelScope.launch {
            repository.toggleSave(postId).onFailure {
                _errorMessage.value = it.message ?: "Failed to save post"
            }
        }
    }

    fun repost(post: Post) {
        viewModelScope.launch {
            val res = repository.createPostOrStory(
                mediaUrl = post.mediaUrl,
                thumbnailUrl = post.thumbnailUrl,
                caption = "Reposted from @${post.authorUsername}\n${post.caption}",
                location = post.location,
                isReel = post.isReel,
                isStory = false
            )
            if (res.isSuccess) {
                _errorMessage.value = "Reposted successfully!"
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
            if (modelClass.isAssignableFrom(HomeFeedViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HomeFeedViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenMessages: () -> Unit,
    onAddStory: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: HomeFeedViewModel = viewModel(
        factory = HomeFeedViewModel.Factory(repository)
    )

    val user by viewModel.user.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()

    var selectedStory by remember { mutableStateOf<Story?>(null) }
    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(errorMsg) {
        val msg = errorMsg
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding()
    ) {
        PivoHomeTopBar(
            coins = user?.coins ?: 0L,
            onOpenMessages = onOpenMessages
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item(key = "stories_header") {
                StoriesSection(
                    stories = stories,
                    onAddStory = onAddStory,
                    onStoryClick = { selectedStory = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = DividerSoft, thickness = 1.dp)
            }

            if (posts.isEmpty()) {
                item(key = "empty_feed") {
                    EmptyFeedState()
                }
            } else {
                itemsIndexed(
                    items = posts,
                    key = { index, post -> post.id.ifBlank { "post_$index" } }
                ) { _, post ->
                    PostCard(
                        post = post,
                        currentUser = user,
                        onLikeClick = { viewModel.toggleLike(post.id) },
                        onSaveClick = { viewModel.toggleSave(post.id) },
                        onCommentClick = { selectedPostForComments = post },
                        onRepostClick = { viewModel.repost(post) }
                    )
                }
            }
        }
    }

    selectedStory?.let { story ->
        StoryViewerOverlay(
            story = story,
            onDismiss = { selectedStory = null }
        )
    }

    selectedPostForComments?.let { post ->
        CommentBottomSheet(
            post = post,
            onDismiss = { selectedPostForComments = null },
            onCommentSubmit = { text ->
                viewModel.addComment(post.id, text) { }
            }
        )
    }
}

@Composable
fun PivoHomeTopBar(coins: Long, onOpenMessages: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Pivo",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            style = TextStyle(brush = PivoGradient)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .background(CosmicSurface, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins",
                    tint = GoldCoin,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$coins",
                    color = GoldCoin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onOpenMessages) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Messages",
                    tint = TextPrimary
                )
            }
        }
    }
}

@Composable
fun StoriesSection(
    stories: List<Story>,
    onAddStory: () -> Unit,
    onStoryClick: (Story) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "add_story_btn") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onAddStory() }
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(CosmicSurface, CircleShape)
                        .border(1.dp, TextSecondary.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Story",
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("You", color = TextPrimary, fontSize = 12.sp)
            }
        }

        itemsIndexed(
            items = stories,
            key = { index, story -> story.id.ifBlank { "story_$index" } }
        ) { _, story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onStoryClick(story) }
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(2.dp, StoryGradient, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(CosmicCard)
                ) {
                    AsyncImage(
                        model = story.mediaUrl,
                        contentDescription = "Story by ${story.authorUsername}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = story.authorUsername,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(68.dp)
                )
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    currentUser: PivoUser?,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentClick: () -> Unit,
    onRepostClick: () -> Unit
) {
    val isLiked = currentUser != null && post.likedBy.contains(currentUser.uid)
    val isSaved = currentUser != null && post.savedBy.contains(currentUser.uid)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = post.authorAvatar,
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CosmicCard)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.authorUsername,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    if (post.authorVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = ElectricBlue,
                            modifier = Modifier.size(14.dp)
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
                contentDescription = "More",
                tint = TextSecondary
            )
        }

        val displayUrl = if (post.isVideo && post.thumbnailUrl.isNotBlank()) post.thumbnailUrl else post.mediaUrl
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .background(CosmicCard)
        ) {
            AsyncImage(
                model = displayUrl,
                contentDescription = "Post Media",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (post.isVideo || post.isReel) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Video",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(54.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLikeClick) {
                Icon(
                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) PivoMagenta else TextPrimary
                )
            }
            Text("${post.likeCount}", color = TextPrimary, fontSize = 13.sp)

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onCommentClick) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
            }
            Text("${post.commentCount}", color = TextPrimary, fontSize = 13.sp)

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onRepostClick) {
                Icon(Icons.Default.Autorenew, contentDescription = "Repost", tint = TextPrimary)
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = onSaveClick) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (isSaved) GoldCoin else TextPrimary
                )
            }
        }

        if (post.caption.isNotBlank()) {
            Text(
                text = post.caption,
                color = TextPrimary,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = DividerSoft, thickness = 1.dp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun EmptyFeedState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "No posts",
                tint = TextSecondary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No posts yet.",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Be the first to share something!",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun StoryViewerOverlay(story: Story, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AsyncImage(
                model = story.mediaUrl,
                contentDescription = "Story",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = story.authorAvatar,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, PivoViolet, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = story.authorUsername,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentBottomSheet(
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
                val list = snapshot?.documents?.map { doc ->
                    PostCommentItem(
                        id = doc.id,
                        authorUsername = doc.getString("authorUsername").orEmpty(),
                        authorAvatar = doc.getString("authorAvatar").orEmpty(),
                        text = doc.getString("text").orEmpty()
                    )
                }.orEmpty()
                comments = list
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
