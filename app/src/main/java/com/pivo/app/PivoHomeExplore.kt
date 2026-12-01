package com.pivo.app

import android.Manifest
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import coil.compose.AsyncImage
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

// ───────────────────────── HOME ─────────────────────────

@Composable
fun PivoHomeScreen(
    user: PivoUser,
    userMap: Map<String, PivoUser>,
    stories: List<PivoStory>,
    posts: List<PivoPost>,
    onOpenDm: () -> Unit,
    onOpenBroadcast: () -> Unit,
    onOpenStory: (PivoStory) -> Unit,
    onAddStoryTab: () -> Unit,
    onToggleLike: (PivoPost) -> Unit,
    onToggleSave: (PivoPost) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onShare: (PivoPost) -> Unit,
    onOpenProfile: (PivoUser) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PivoLogoMark(sizeDp = 30)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pivo", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenBroadcast) {
                    Icon(Icons.Outlined.Campaign, contentDescription = "Broadcast", tint = TextPrimary)
                }
                IconButton(onClick = onOpenDm) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Messages", tint = TextPrimary)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onAddStoryTab() }) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier.size(68.dp).border(1.5.dp, PivoLine, CircleShape).padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) { PivoAvatar(user.username, user.avatarUrl, 58) }
                                Box(
                                    modifier = Modifier.size(22.dp).clip(CircleShape).background(PivoViolet).border(2.dp, VoidBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Your story", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                    items(stories) { st ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onOpenStory(st) }) {
                            PivoRingAvatar(st.author, st.authorAvatar, 58)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(st.author, color = TextPrimary, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (posts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 80.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No posts yet. Tap + below to create your first post or reel!",
                            color = TextMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(posts) { post ->
                val authorObj = userMap[post.authorUid]
                val avatar = authorObj?.avatarUrl ?: post.authorAvatar
                val verified = authorObj?.isVerified ?: post.isVerified
                val isLiked = post.likedBy.contains(user.uid)
                val isSaved = post.savedBy.contains(user.uid)

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                onOpenProfile(
                                    authorObj ?: PivoUser(uid = post.authorUid, username = post.author, fullName = post.author, avatarUrl = avatar, isVerified = verified)
                                )
                            }
                        ) {
                            PivoAvatar(post.author, avatar, 38)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (verified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedTick(14)
                                    }
                                    if (post.isRepost) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("• Repost", color = ElectricBlue, fontSize = 11.sp)
                                    }
                                }
                                if (post.location.isNotBlank()) {
                                    Text(post.location, color = TextMuted, fontSize = 11.sp)
                                }
                            }
                        }
                        Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val thumb = thumbnailForPost(post)
                    if (thumb.startsWith("http")) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(320.dp).clip(RoundedCornerShape(16.dp))) {
                            AsyncImage(
                                model = thumb,
                                contentDescription = null,
                                colorFilter = filterMatrixFor(post.filterName),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = VoidBlack.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                            ) {
                                Text(
                                    if (post.isReel) "REEL" else "1/1",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleLike(post) }) {
                                Icon(
                                    if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) PivoMagenta else TextPrimary
                                )
                            }
                            Text(formatCount(post.likedBy.size), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { onOpenComments(post) }) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
                            }
                            Text(formatCount(post.commentCount), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { onShare(post) }) {
                                Icon(Icons.Filled.Repeat, contentDescription = "Repost", tint = TextPrimary)
                            }
                            Text(formatCount(post.repostCount), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        IconButton(onClick = { onToggleSave(post) }) {
                            Icon(
                                if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isSaved) GoldCoin else TextPrimary
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                        if (post.caption.isNotBlank()) {
                            Text(
                                styledCaption(post.author, post.caption),
                                color = TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (post.commentCount > 0) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "View all ${post.commentCount} comments",
                                color = TextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { onOpenComments(post) }
                            )
                        }
                        val ago = timeAgo(post.createdAt)
                        if (ago.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(ago, color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── EXPLORE ─────────────────────────

@Composable
fun PivoExploreScreen(
    users: List<PivoUser>,
    posts: List<PivoPost>,
    onOpenProfile: (PivoUser) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("For You") }
    val tabs = listOf("For You", "Trending", "Audio", "People")

    val filteredPosts = remember(posts, selectedFilter, search) {
        val base = when (selectedFilter) {
            "Trending" -> posts.sortedByDescending { it.likedBy.size }
            "Audio" -> posts.filter { it.isReel || it.isVideo }
            else -> posts
        }
        if (search.isBlank()) base else base.filter {
            it.caption.contains(search, ignoreCase = true) || it.author.contains(search, ignoreCase = true) || it.location.contains(search, ignoreCase = true)
        }
    }

    val filteredUsers = remember(users, search) {
        if (search.isBlank()) users else users.filter {
            it.username.contains(search, ignoreCase = true) || it.fullName.contains(search, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(14.dp)) {
        PivoSearchField(value = search, onChange = { search = it }, hint = "Search Pivo")
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs) { tab ->
                PivoChip(text = tab, selected = selectedFilter == tab, onClick = { selectedFilter = tab })
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (selectedFilter == "People" || search.isNotBlank()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(filteredUsers) { u ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CosmicCard).clickable { onOpenProfile(u) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PivoAvatar(u.username, u.avatarUrl, 44)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (u.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedTick(14)
                                }
                            }
                            Text(u.fullName, color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredPosts) { p -> PostThumb(p, 135) }
            }
        }
    }
}
