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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ExploreSearchViewModel(private val repository: PivoRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<PivoUser?>(null)
    val currentUser: StateFlow<PivoUser?> = _currentUser.asStateFlow()

    private val _allUsers = MutableStateFlow<List<PivoUser>>(emptyList())
    val allUsers: StateFlow<List<PivoUser>> = _allUsers.asStateFlow()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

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
            repository.getAllUsersFlow().collectLatest { _allUsers.value = it }
        }
        viewModelScope.launch {
            repository.getPostsFlow().collectLatest { _posts.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFollow(targetUid: String) {
        if (targetUid.isBlank()) return
        viewModelScope.launch {
            repository.toggleFollow(targetUid).onFailure {
                _errorMessage.value = it.message ?: "Failed to update follow status"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    class Factory(private val repository: PivoRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExploreSearchViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ExploreSearchViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Composable
fun ExploreSearchScreen(
    repository: PivoRepository,
    onOpenUserProfile: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: ExploreSearchViewModel = viewModel(
        factory = ExploreSearchViewModel.Factory(repository)
    )

    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(errorMessage) {
        val msg = errorMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    val normalizedQuery = searchQuery.trim().lowercase()

    val matchingUsers = remember(allUsers, normalizedQuery, currentUser?.uid) {
        allUsers.filter { user ->
            user.uid.isNotBlank() &&
                user.uid != currentUser?.uid &&
                (normalizedQuery.isEmpty() ||
                    user.username.lowercase().contains(normalizedQuery) ||
                    user.fullName.lowercase().contains(normalizedQuery))
        }
    }

    val filteredPosts = remember(posts, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            posts
        } else {
            posts.filter { post ->
                post.caption.lowercase().contains(normalizedQuery) ||
                    post.authorUsername.lowercase().contains(normalizedQuery) ||
                    post.location.lowercase().contains(normalizedQuery)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding()
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search users, captions, or places...", color = TextSecondary) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CosmicSurface,
                unfocusedContainerColor = CosmicSurface,
                focusedBorderColor = PivoViolet,
                unfocusedBorderColor = DividerSoft,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 84.dp)
        ) {
            if (matchingUsers.isNotEmpty()) {
                item(key = "users_section") {
                    Text(
                        text = if (normalizedQuery.isEmpty()) "Creators on PIVO" else "Matching Accounts",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(
                            items = matchingUsers,
                            key = { index, user -> user.uid.ifBlank { "user_$index" } }
                        ) { _, targetUser ->
                            val isFollowing = currentUser?.followingList?.contains(targetUser.uid) == true
                            ExploreUserChipCard(
                                targetUser = targetUser,
                                isFollowing = isFollowing,
                                onFollowClick = { viewModel.toggleFollow(targetUser.uid) },
                                onCardClick = { onOpenUserProfile(targetUser.uid) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            item(key = "explore_posts_header") {
                Text(
                    text = if (normalizedQuery.isEmpty()) "Explore Feed" else "Matching Posts",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (filteredPosts.isEmpty()) {
                item(key = "explore_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (normalizedQuery.isEmpty()) "Nothing to explore yet." else "No results found.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                val rows = filteredPosts.chunked(3)
                itemsIndexed(
                    items = rows,
                    key = { rowIndex, rowItems ->
                        rowItems.firstOrNull()?.id?.ifBlank { "row_$rowIndex" } ?: "row_$rowIndex"
                    }
                ) { _, rowPosts ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowPosts.forEach { post ->
                            ExploreGridTile(
                                post = post,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowPosts.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreUserChipCard(
    targetUser: PivoUser,
    isFollowing: Boolean,
    onFollowClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CosmicSurface)
            .border(1.dp, DividerSoft, RoundedCornerShape(14.dp))
            .clickable { onCardClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = targetUser.avatarUrl,
            contentDescription = "User Avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(CosmicCard)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = targetUser.username,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (targetUser.isVerified) {
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verified",
                    tint = ElectricBlue,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = targetUser.fullName.ifBlank { targetUser.username },
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (isFollowing) {
            OutlinedButton(
                onClick = onFollowClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Following", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Button(
                onClick = onFollowClick,
                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Follow", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExploreGridTile(
    post: Post,
    modifier: Modifier = Modifier
) {
    val previewUrl = if (post.isVideo && post.thumbnailUrl.isNotBlank()) post.thumbnailUrl else post.mediaUrl
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(CosmicCard)
    ) {
        AsyncImage(
            model = previewUrl,
            contentDescription = "Explore Post",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (post.isVideo || post.isReel) {
            Icon(
                imageVector = Icons.Default.PlayCircleFilled,
                contentDescription = "Reel",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(20.dp)
            )
        }
    }
}
