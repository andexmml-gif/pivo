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

// ───────────────────────── REELS ─────────────────────────

@Composable
fun PivoReelsScreen(
    user: PivoUser,
    userMap: Map<String, PivoUser>,
    reels: List<PivoPost>,
    onToggleLike: (PivoPost) -> Unit,
    onToggleFollow: (PivoPost) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onShare: (PivoPost) -> Unit,
    onOpenProfile: (PivoUser) -> Unit
) {
    var reelsMode by remember { mutableStateOf("Reels") }
    val listToShow = remember(reels, reelsMode, user.followingList) {
        if (reelsMode == "Friends") {
            reels.filter { user.followingList.contains(it.authorUid) }
        } else reels
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack).statusBarsPadding()) {
        if (listToShow.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (reelsMode == "Friends") "No Reels from friends yet." else "No Reels uploaded yet. Upload a Reel to earn +75 Coins!",
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(listToShow) { reel ->
                    val authorObj = userMap[reel.authorUid]
                    val avatar = authorObj?.avatarUrl ?: reel.authorAvatar
                    val verified = authorObj?.isVerified ?: reel.isVerified
                    val liked = reel.likedBy.contains(user.uid)
                    val following = user.followingList.contains(reel.authorUid)

                    Box(modifier = Modifier.fillParentMaxSize().background(VoidBlack)) {
                        if (reel.mediaUrl.startsWith("http") && reel.isVideo) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                                        setVideoURI(Uri.parse(reel.mediaUrl))
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (reel.mediaUrl.startsWith("http")) {
                            AsyncImage(
                                model = reel.mediaUrl,
                                contentDescription = null,
                                colorFilter = filterMatrixFor(reel.filterName),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().height(260.dp).align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.85f))))
                        )

                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp).fillMaxWidth(0.78f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable {
                                        onOpenProfile(
                                            authorObj ?: PivoUser(uid = reel.authorUid, username = reel.author, fullName = reel.author, avatarUrl = avatar, isVerified = verified)
                                        )
                                    }
                                ) {
                                    PivoAvatar(reel.author, avatar, 36)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(reel.author, color = Color.White, fontWeight = FontWeight.Bold)
                                    if (verified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedTick(14)
                                    }
                                }
                                if (reel.authorUid != user.uid) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Surface(
                                        color = Color.Transparent,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
                                        modifier = Modifier.clickable { onToggleFollow(reel) }
                                    ) {
                                        Text(
                                            if (following) "Following" else "Follow",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (reel.caption.isNotBlank()) {
                                Text(styledCaption("", reel.caption), color = Color.White, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            Surface(color = VoidBlack.copy(alpha = 0.55f), shape = CircleShape) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Original Audio • ${reel.author}", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { onToggleLike(reel) }) {
                                Icon(
                                    if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (liked) PivoMagenta else Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(formatCount(reel.likedBy.size), color = Color.White, fontSize = 12.sp)
                            IconButton(onClick = { onOpenComments(reel) }) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Text(formatCount(reel.commentCount), color = Color.White, fontSize = 12.sp)
                            IconButton(onClick = { onShare(reel) }) {
                                Icon(Icons.Filled.Repeat, contentDescription = "Repost", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Text(formatCount(reel.repostCount), color = Color.White, fontSize = 12.sp)
                            IconButton(onClick = { onShare(reel) }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(27.dp))
                            }
                            Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Reels", "Friends").forEach { modeLabel ->
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { reelsMode = modeLabel }) {
                    Text(
                        modeLabel,
                        color = if (reelsMode == modeLabel) Color.White else PivoLilac,
                        fontWeight = if (reelsMode == modeLabel) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 17.sp
                    )
                    if (modeLabel == "Friends") {
                        Spacer(modifier = Modifier.width(3.dp))
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PivoMagenta))
                    }
                }
            }
        }
    }
}

// ───────────────────────── PROFILE ─────────────────────────

@Composable
fun PivoProfileScreen(
    user: PivoUser,
    myPosts: List<PivoPost>,
    savedPosts: List<PivoPost>,
    db: FirebaseFirestore?,
    onEditProfile: () -> Unit,
    onShareProfile: () -> Unit,
    onOpenWalletSpin: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var gridTab by remember { mutableIntStateOf(0) }
    var showAvatarSheet by remember { mutableStateOf(false) }

    if (showAvatarSheet) {
        PivoGalleryPickerSheet(
            onDismiss = { showAvatarSheet = false },
            onPick = { uri, _ ->
                scope.launch {
                    val url = uploadToCloudinary(context, uri, "pivo_avatars")
                    if (url.startsWith("http")) {
                        db?.collection("pivo_users")?.document(user.uid)?.update("avatarUrl", url)
                    }
                }
            }
        )
    }

    val shownList = when (gridTab) {
        0 -> myPosts
        1 -> myPosts.filter { it.isReel || it.isVideo }
        else -> savedPosts
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(user.username, color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    VerifiedTick(17)
                }
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = TextPrimary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (user.isAdmin) {
                    Surface(
                        color = PivoViolet.copy(alpha = 0.25f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, PivoViolet),
                        modifier = Modifier.clickable { onOpenAdmin() }
                    ) {
                        Text(
                            "Admin",
                            color = ElectricBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Surface(
                    color = CosmicCard,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { onOpenWalletSpin() }
                ) {
                    Text(
                        "${user.coins} Coins",
                        color = GoldCoin,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Menu, contentDescription = "Settings", tint = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.clickable { showAvatarSheet = true }) {
                PivoRingAvatar(user.username, user.avatarUrl, 74)
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(PivoViolet).border(2.dp, VoidBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProfileStat(formatCount(myPosts.size), "Posts")
                ProfileStat(formatCount(user.followersList.size), "Followers")
                ProfileStat(formatCount(user.followingList.size), "Following")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(user.fullName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(styledCaption("", user.bio), color = TextPrimary, fontSize = 13.sp)
        if (user.website.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Link, contentDescription = null, tint = PivoLilac, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(user.website, color = PivoLilac, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(10.dp)).background(CosmicCard).clickable { onEditProfile() },
                contentAlignment = Alignment.Center
            ) { Text("Edit Profile", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            Box(
                modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(10.dp)).background(CosmicCard).clickable { onShareProfile() },
                contentAlignment = Alignment.Center
            ) { Text("Share Profile", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(listOf("Travel", "Work", "Life", "BTS")) { h ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(58.dp).clip(CircleShape).background(CosmicCard).border(1.5.dp, PivoStoryRingGradient, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(h, color = TextMuted, fontSize = 11.sp)
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onOpenWalletSpin() }) {
                    Box(
                        modifier = Modifier.size(58.dp).clip(CircleShape).background(CosmicCard).border(1.dp, PivoLine, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Spin", color = GoldCoin, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            listOf(
                Pair(Icons.Filled.GridOn, "Posts"),
                Pair(Icons.Filled.Movie, "Reels"),
                Pair(Icons.Filled.PersonPin, "Saved")
            ).forEachIndexed { i, (icon, desc) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { gridTab = i }) {
                        Icon(icon, contentDescription = desc, tint = if (gridTab == i) PivoLilac else TextMuted)
                    }
                    Box(modifier = Modifier.width(60.dp).height(2.dp).background(if (gridTab == i) PivoLilac else Color.Transparent))
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(shownList) { p -> PostThumb(p, 120) }
        }
    }
}
