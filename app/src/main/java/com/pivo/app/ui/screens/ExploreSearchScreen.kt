package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.model.Post
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoGradient
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun ExploreSearchScreen(
    repository: PivoRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(0) } // 0=For You, 1=Trending, 2=Reels, 3=People
    val chips = remember { listOf("For You", "Trending", "Reels", "People") }

    val myUid = remember { runCatching { repository.getCurrentUserId() }.getOrNull().orEmpty() }

    val usersFlow = remember { repository.getAllUsersFlow().catch { emit(emptyList()) } }
    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val postsFlow = remember { repository.getPostsFlow().catch { emit(emptyList()) } }

    val allUsers by usersFlow.collectAsState(initial = emptyList())
    val currentUser by currentUserFlow.collectAsState(initial = null)
    val allPosts by postsFlow.collectAsState(initial = emptyList())

    val followingSet = remember(currentUser) {
        currentUser?.followingList?.toSet().orEmpty()
    }

    val filteredUsers = remember(allUsers, query, myUid) {
        val q = query.trim().lowercase()
        allUsers
            .filter { it.uid.isNotBlank() && it.uid != myUid }
            .filter { user ->
                q.isEmpty() ||
                    user.username.lowercase().contains(q) ||
                    user.fullName.lowercase().contains(q)
            }
    }

    val filteredPosts = remember(allPosts, query, selectedFilter) {
        val q = query.trim().lowercase()
        allPosts.filter { post ->
            val matchesQuery = q.isEmpty() ||
                post.caption.lowercase().contains(q) ||
                post.authorUsername.lowercase().contains(q)
            val matchesChip = when (selectedFilter) {
                1 -> post.likeCount >= 0L
                2 -> post.isReel || post.isVideo
                else -> true
            }
            matchesQuery && matchesChip
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF170D2E), VoidBlack, VoidBlack))
            )
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search Pivo creators, tags, reels...", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = ElectricBlue
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PivoViolet,
                focusedContainerColor = CosmicSurface,
                unfocusedContainerColor = CosmicSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chips.size) { index ->
                FilterChip(
                    selected = selectedFilter == index,
                    onClick = { selectedFilter = index },
                    label = { Text(chips[index], fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PivoViolet,
                        selectedLabelColor = Color.White,
                        containerColor = CosmicSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedFilter != 3 && filteredPosts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        filteredPosts.chunked(3).forEach { rowPosts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                rowPosts.forEach { post ->
                                    val img = post.thumbnailUrl.ifBlank { post.mediaUrl }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(CosmicCard),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (img.isNotBlank()) {
                                            AsyncImage(
                                                model = img,
                                                contentDescription = post.caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Text(
                                                text = post.authorUsername.take(1).uppercase().ifBlank { "P" },
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowPosts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Creators & Community",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (filteredUsers.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No creators found", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                items(filteredUsers, key = { it.uid }) { user ->
                    val isFollowing = followingSet.contains(user.uid)
                    HeavyExploreUserRow(
                        user = user,
                        isFollowing = isFollowing,
                        onFollowToggle = {
                            scope.launch {
                                repository.toggleFollow(user.uid).onFailure {
                                    Toast.makeText(context, it.message ?: "Action failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeavyExploreUserRow(
    user: PivoUser,
    isFollowing: Boolean,
    onFollowToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicSurface.copy(alpha = 0.92f))
            .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(1.5.dp, PivoGradient, CircleShape)
                .padding(2.dp)
                .clip(CircleShape)
                .background(CosmicCard),
            contentAlignment = Alignment.Center
        ) {
            if (user.avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = (user.username.take(1).ifBlank { "P" }).uppercase(),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.username.ifBlank { "pivo_user" },
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = ElectricBlue,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            if (user.fullName.isNotBlank()) {
                Text(
                    text = user.fullName,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isFollowing) {
            OutlinedButton(
                onClick = onFollowToggle,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Following", color = TextPrimary, fontSize = 12.sp)
            }
        } else {
            Button(
                onClick = onFollowToggle,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
            ) {
                Text("Follow", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
