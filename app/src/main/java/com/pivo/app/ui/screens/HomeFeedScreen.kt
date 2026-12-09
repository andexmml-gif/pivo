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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private data class FeedCommentItem(
    val id: String,
    val authorUsername: String,
    val text: String,
    val timestampLabel: String
)

@Composable
fun HomeFeedScreen(
    repository: PivoRepository,
    onOpenReels: () -> Unit = {},
    onOpenMessages: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val postsFlow = remember { repository.getAllPostsFlow().catch { emit(ArrayList()) } }
    val rawPosts: ArrayList<HashMap<String, Any>> by postsFlow.collectAsState(initial = ArrayList())

    val storiesFlow = remember { repository.getAllStoriesFlow().catch { emit(ArrayList()) } }
    val rawStories: ArrayList<HashMap<String, Any>> by storiesFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeCommentPostAuthor by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<FeedCommentItem>() }
    var commentDraft by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PIVO Feed",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenReels,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reels", color = TextPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onOpenMessages,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Chats", color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // स्टोरीज़ बार ("pivo_stories" से)
            if (rawStories.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(rawStories, key = { it["storyId"]?.toString() ?: it.hashCode().toString() }) { storyMap ->
                            val storyUid = storyMap["userId"]?.toString()
                                ?: storyMap["uid"]?.toString()
                                .orEmpty()
                            val author = allUsers.find { it.uid == storyUid }
                            val uname = author?.username
                                ?: storyMap["username"]?.toString()
                                ?: "story"
                            val letter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "S" }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable {
                                        val caption = storyMap["caption"]?.toString()
                                            ?: storyMap["text"]?.toString()
                                            ?: "Story by @$uname"
                                        Toast.makeText(context, caption, Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(PivoViolet.copy(alpha = 0.25f))
                                        .border(2.dp, PivoViolet, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letter,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uname,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (rawPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No posts uploaded yet.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(rawPosts, key = { it["postId"]?.toString() ?: it.hashCode().toString() }) { postMap ->
                    val postId = postMap["postId"]?.toString().orEmpty()
                    val authorUid = postMap["userId"]?.toString()
                        ?: postMap["uid"]?.toString()
                        ?: postMap["authorId"]?.toString()
                        .orEmpty()
                    val authorObj = allUsers.find { it.uid == authorUid }

                    val authorUsername = authorObj?.username?.ifBlank { null }
                        ?: postMap["username"]?.toString()
                        ?: postMap["authorUsername"]?.toString()
                        ?: "pivo_user"
                    val isVerified = authorObj?.isVerified ?: (postMap["isVerified"] as? Boolean ?: false)

                    val caption = postMap["caption"]?.toString()
                        ?: postMap["content"]?.toString()
                        ?: postMap["text"]?.toString()
                        ?: postMap["description"]?.toString()
                        .orEmpty()

                    val likedByList = (postMap["likes"] as? List<*>)?.mapNotNull { it as? String }
                        ?: (postMap["likedBy"] as? List<*>)?.mapNotNull { it as? String }
                        ?: emptyList()
                    val baseLikesCount = (postMap["likesCount"] as? Number)?.toInt() ?: likedByList.size
                    val isLiked = currentUid.isNotBlank() && likedByList.contains(currentUid)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicSurface)
                            .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = authorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = authorObj?.fullName?.ifBlank { authorUsername } ?: authorUsername,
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
                                            modifier = Modifier.size(16.dp)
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
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = caption,
                                color = TextPrimary,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                            Toast.makeText(context, e.message ?: "Like failed", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color(0xFFEF4444) else TextPrimary
                                )
                            }
                            Text(
                                text = "$baseLikesCount",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )

                            IconButton(
                                onClick = {
                                    activeCommentPostId = postId
                                    activeCommentPostAuthor = authorUsername
                                    comments.clear()
                                    val rawComments = postMap["comments"] as? List<*>
                                    rawComments?.forEachIndexed { idx, item ->
                                        val mapItem = item as? Map<*, *>
                                        if (mapItem != null) {
                                            comments.add(
                                                FeedCommentItem(
                                                    id = "c_$idx",
                                                    authorUsername = mapItem["username"]?.toString() ?: "user",
                                                    text = mapItem["text"]?.toString() ?: "",
                                                    timestampLabel = "Saved"
                                                )
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Comments",
                                    tint = TextPrimary
                                )
                            }

                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Post link ready to share", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (activeCommentPostId != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicSurface)
                            .border(1.dp, PivoViolet.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Comments on @$activeCommentPostAuthor",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            OutlinedButton(
                                onClick = { activeCommentPostId = null },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Close", color = TextSecondary, fontSize = 12.sp)
                            }
                        }

                        comments.forEach { comment: FeedCommentItem ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VoidBlack.copy(alpha = 0.65f))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "@${comment.authorUsername}",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = comment.timestampLabel,
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = comment.text,
                                    color = TextPrimary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            label = { Text("Add a comment", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                val cleanText = commentDraft.trim()
                                val targetPostId = activeCommentPostId ?: return@Button
                                if (cleanText.isEmpty()) return@Button
                                val myUname = currentUser?.username?.ifBlank { "राहुल" } ?: "राहुल"
                                comments.add(
                                    FeedCommentItem(
                                        id = "c_${comments.size + 1}",
                                        authorUsername = myUname,
                                        text = cleanText,
                                        timestampLabel = "Now"
                                    )
                                )
                                commentDraft = ""
                                scope.launch {
                                    try {
                                        FirebaseFirestore.getInstance()
                                            .collection("pivo_posts")
                                            .document(targetPostId)
                                            .update(
                                                "comments",
                                                FieldValue.arrayUnion(
                                                    mapOf(
                                                        "uid" to currentUid,
                                                        "username" to myUname,
                                                        "text" to cleanText,
                                                        "timestamp" to System.currentTimeMillis()
                                                    )
                                                )
                                            ).await()
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                        ) {
                            Text(
                                text = "Post Comment",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
