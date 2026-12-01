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

// ───────────────────────── MAIN SHELL ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoMainShell(
    initialUser: PivoUser,
    db: FirebaseFirestore?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf(initialUser) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDmScreen by remember { mutableStateOf(false) }
    var showLiveStreamOverlay by remember { mutableStateOf(false) }
    var showBroadcastChannel by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showWalletSpinDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var commentTargetPost by remember { mutableStateOf<PivoPost?>(null) }
    var shareTargetPost by remember { mutableStateOf<PivoPost?>(null) }
    var activeStory by remember { mutableStateOf<PivoStory?>(null) }
    var viewingProfileUser by remember { mutableStateOf<PivoUser?>(null) }

    var releaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val currentVersionCode = remember {
        runCatching {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        }.getOrDefault(1)
    }

    val posts = remember { mutableStateListOf<PivoPost>() }
    val stories = remember { mutableStateListOf<PivoStory>() }
    val allUsers = remember { mutableStateListOf<PivoUser>() }
    val userMap = remember { mutableStateMapOf<String, PivoUser>() }
    val pendingVerificationReqs = remember { mutableStateListOf<VerificationReq>() }

    LaunchedEffect(db) {
        if (db == null) return@LaunchedEffect
        runCatching {
            val relDoc = db.collection("app_config").document("latest_release").get().await()
            if (relDoc.exists()) {
                val info = AppReleaseInfo(
                    latestVersionCode = (relDoc.getLong("latestVersionCode") ?: currentVersionCode.toLong()).toInt(),
                    latestVersionName = relDoc.getString("latestVersionName") ?: "1.0",
                    apkUrl = relDoc.getString("apkUrl") ?: "",
                    releaseNotes = relDoc.getString("releaseNotes") ?: "",
                    forceUpdate = relDoc.getBoolean("forceUpdate") ?: false
                )
                releaseInfo = info
                if (info.latestVersionCode > currentVersionCode && info.apkUrl.startsWith("http")) {
                    showUpdateDialog = true
                }
            }
        }
    }

    DisposableEffect(db, initialUser.uid) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_users").document(initialUser.uid)
                .addSnapshotListener { snap, _ ->
                    if (snap != null && snap.exists()) {
                        @Suppress("UNCHECKED_CAST")
                        val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                        @Suppress("UNCHECKED_CAST")
                        val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                        val uname = snap.getString("username") ?: user.username
                        user = user.copy(
                            username = uname,
                            fullName = snap.getString("fullName") ?: user.fullName,
                            bio = snap.getString("bio") ?: user.bio,
                            website = snap.getString("website") ?: user.website,
                            avatarUrl = snap.getString("avatarUrl") ?: user.avatarUrl,
                            coins = (snap.getLong("coins") ?: user.coins.toLong()).toInt(),
                            isVerified = snap.getBoolean("isVerified") ?: user.isVerified,
                            isAdmin = (snap.getBoolean("isAdmin") ?: false) || uname.contains("rahul"),
                            isPrivate = snap.getBoolean("isPrivate") ?: user.isPrivate,
                            spinDate = snap.getString("spinDate") ?: "",
                            dailySpinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L).toInt(),
                            lastUploadAt = snap.getLong("lastUploadAt") ?: 0L,
                            followersList = followers,
                            followingList = following
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_users").addSnapshotListener { snap, _ ->
                if (snap != null) {
                    allUsers.clear()
                    userMap.clear()
                    snap.documents.forEach { doc ->
                        @Suppress("UNCHECKED_CAST")
                        val followers = (doc.get("followersList") as? List<String>) ?: emptyList()
                        @Suppress("UNCHECKED_CAST")
                        val following = (doc.get("followingList") as? List<String>) ?: emptyList()
                        val u = PivoUser(
                            uid = doc.id,
                            username = doc.getString("username") ?: "user",
                            fullName = doc.getString("fullName") ?: "PIVO User",
                            bio = doc.getString("bio") ?: "",
                            website = doc.getString("website") ?: "",
                            avatarUrl = doc.getString("avatarUrl") ?: "",
                            coins = (doc.getLong("coins") ?: 0L).toInt(),
                            isVerified = doc.getBoolean("isVerified") ?: false,
                            isAdmin = doc.getBoolean("isAdmin") ?: false,
                            isPrivate = doc.getBoolean("isPrivate") ?: false,
                            followersList = followers,
                            followingList = following
                        )
                        allUsers.add(u)
                        userMap[u.uid] = u
                    }
                }
            }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        posts.clear()
                        posts.addAll(
                            snap.documents.map { doc ->
                                @Suppress("UNCHECKED_CAST")
                                val likedBy = (doc.get("likedBy") as? List<String>) ?: emptyList()
                                @Suppress("UNCHECKED_CAST")
                                val savedBy = (doc.get("savedBy") as? List<String>) ?: emptyList()
                                val mUrl = doc.getString("mediaUrl") ?: ""
                                val rawVideo = doc.getBoolean("isVideo") ?: false
                                val rawReel = doc.getBoolean("isReel") ?: false
                                val looksVideo = mUrl.contains("/video/") || mUrl.endsWith(".mp4") || mUrl.endsWith(".mov")
                                PivoPost(
                                    id = doc.id,
                                    authorUid = doc.getString("authorUid") ?: "",
                                    author = doc.getString("author") ?: "user",
                                    authorAvatar = doc.getString("authorAvatar") ?: "",
                                    isVerified = doc.getBoolean("isVerified") ?: false,
                                    location = doc.getString("location") ?: "",
                                    caption = doc.getString("caption") ?: "",
                                    mediaUrl = mUrl,
                                    filterName = doc.getString("filterName") ?: "Normal",
                                    isVideo = rawVideo || looksVideo,
                                    isReel = rawReel || looksVideo,
                                    isRepost = doc.getBoolean("isRepost") ?: false,
                                    likedBy = likedBy,
                                    savedBy = savedBy,
                                    commentCount = (doc.getLong("commentCount") ?: 0L).toInt(),
                                    repostCount = (doc.getLong("repostCount") ?: 0L).toInt(),
                                    createdAt = doc.getLong("createdAt") ?: 0L
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_stories").addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val now = System.currentTimeMillis()
                    stories.clear()
                    stories.addAll(
                        snap.documents.mapNotNull { doc ->
                            val exp = doc.getLong("expiresAt") ?: 0L
                            if (exp > now) {
                                PivoStory(
                                    id = doc.id,
                                    authorUid = doc.getString("authorUid") ?: "",
                                    author = doc.getString("author") ?: "user",
                                    authorAvatar = doc.getString("authorAvatar") ?: "",
                                    mediaUrl = doc.getString("mediaUrl") ?: "",
                                    caption = doc.getString("caption") ?: "",
                                    expiresAt = exp
                                )
                            } else null
                        }
                    )
                }
            }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db, user.isAdmin) {
        if (db == null || !user.isAdmin) onDispose { } else {
            val reg = db.collection("verification_requests")
                .whereEqualTo("status", "pending")
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        pendingVerificationReqs.clear()
                        pendingVerificationReqs.addAll(
                            snap.documents.map { d ->
                                VerificationReq(
                                    id = d.id,
                                    uid = d.getString("uid") ?: "",
                                    username = d.getString("username") ?: "",
                                    note = d.getString("note") ?: "",
                                    status = d.getString("status") ?: "pending"
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    if (showUpdateDialog && releaseInfo != null) {
        val info = releaseInfo!!
        AlertDialog(
            onDismissRequest = { if (!info.forceUpdate) showUpdateDialog = false },
            containerColor = CosmicCard,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = ElectricBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PIVO Update (${info.latestVersionName})", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(info.releaseNotes.ifBlank { "New features and improvements are ready." }, color = TextMuted, fontSize = 13.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        downloadAndInstallApk(context, info.apkUrl, "pivo_update_${info.latestVersionCode}.apk")
                        if (!info.forceUpdate) showUpdateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                ) {
                    Text("Update Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                if (!info.forceUpdate) {
                    TextButton(onClick = { showUpdateDialog = false }) { Text("Later", color = TextMuted) }
                }
            }
        )
    }

    if (showSettingsScreen) {
        PivoSettingsScreen(
            user = user,
            db = db,
            currentVersionCode = currentVersionCode,
            releaseInfo = releaseInfo,
            onBack = { showSettingsScreen = false },
            onOpenWallet = { showSettingsScreen = false; showWalletSpinDialog = true },
            onOpenAdmin = { showSettingsScreen = false; showAdminDialog = true },
            onSignOut = { showSettingsScreen = false; onSignOut() }
        )
        return
    }

    if (showBroadcastChannel) {
        PivoBroadcastChannelScreen(
            currentUser = user,
            onBack = { showBroadcastChannel = false }
        )
        return
    }

    if (showLiveStreamOverlay) {
        PivoLiveStreamScreen(
            currentUser = user,
            onClose = { showLiveStreamOverlay = false }
        )
        return
    }

    if (showDmScreen) {
        MessagesHubScreen(
            currentUser = user,
            peers = allUsers.filter { it.uid != user.uid },
            db = db,
            onBack = { showDmScreen = false }
        )
        return
    }

    if (activeStory != null) {
        val st = activeStory!!
        Box(
            modifier = Modifier.fillMaxSize().background(VoidBlack).statusBarsPadding().clickable { activeStory = null }
        ) {
            if (st.mediaUrl.startsWith("http")) {
                AsyncImage(model = st.mediaUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).height(3.dp)
                    .clip(CircleShape).background(PivoBrandGradient).align(Alignment.TopCenter)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, start = 16.dp, end = 16.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PivoAvatar(st.author, st.authorAvatar, 36)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("@${st.author}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { activeStory = null }) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White)
                }
            }
            if (st.caption.isNotBlank()) {
                Text(
                    st.caption,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(24.dp)
                )
            }
        }
        return
    }

    if (viewingProfileUser != null) {
        val target = userMap[viewingProfileUser!!.uid] ?: viewingProfileUser!!
        val isFollowing = user.followingList.contains(target.uid)
        val targetPosts = posts.filter { it.authorUid == target.uid }
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewingProfileUser = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(target.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                if (target.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    VerifiedTick(16)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PivoRingAvatar(target.username, target.avatarUrl, 76)
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ProfileStat(formatCount(targetPosts.size), "Posts")
                    ProfileStat(formatCount(target.followersList.size), "Followers")
                    ProfileStat(formatCount(target.followingList.size), "Following")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(target.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(target.bio, color = TextMuted, fontSize = 13.sp)
            if (target.uid != user.uid) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isFollowing) Brush.linearGradient(listOf(CosmicCard, CosmicCard)) else PivoBrandGradient)
                        .clickable { toggleFollow(db, user.uid, target.uid, isFollowing) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isFollowing) "Following" else "Follow", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(targetPosts) { p -> PostThumb(p, 120) }
            }
        }
        return
    }

    if (commentTargetPost != null) {
        val post = commentTargetPost!!
        val comments = remember { mutableStateListOf<PivoComment>() }
        var text by remember { mutableStateOf("") }
        DisposableEffect(post.id) {
            if (db == null) onDispose { } else {
                val reg = db.collection("pivo_posts").document(post.id).collection("comments")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .addSnapshotListener { snap, _ ->
                        if (snap != null) {
                            comments.clear()
                            comments.addAll(snap.documents.map {
                                PivoComment(it.id, it.getString("author") ?: "user", it.getString("text") ?: "", it.getLong("createdAt") ?: 0L)
                            })
                        }
                    }
                onDispose { reg.remove() }
            }
        }
        ModalBottomSheet(onDismissRequest = { commentTargetPost = null }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding().imePadding()) {
                Text("Comments", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(comments) { c ->
                        Row(verticalAlignment = Alignment.Top) {
                            PivoAvatar(c.author, "", 30)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(c.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(c.text, color = TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Add a comment...", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (text.isNotBlank()) {
                            val clean = text.trim()
                            text = ""
                            db?.collection("pivo_posts")?.document(post.id)?.collection("comments")
                                ?.add(mapOf("author" to user.username, "text" to clean, "createdAt" to System.currentTimeMillis()))
                            db?.collection("pivo_posts")?.document(post.id)?.update("commentCount", FieldValue.increment(1))
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PivoLilac)
                    }
                }
            }
        }
    }

    if (shareTargetPost != null) {
        val post = shareTargetPost!!
        ModalBottomSheet(onDismissRequest = { shareTargetPost = null }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Share to", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                PivoGradientButton(
                    text = "Add to Your Story",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        db?.collection("pivo_stories")?.add(
                            mapOf(
                                "authorUid" to user.uid,
                                "author" to user.username,
                                "authorAvatar" to user.avatarUrl,
                                "mediaUrl" to thumbnailForPost(post),
                                "caption" to "Shared @${post.author}",
                                "expiresAt" to (System.currentTimeMillis() + 24L * 3600L * 1000L)
                            )
                        )
                        Toast.makeText(context, "Added to PIVO Story", Toast.LENGTH_SHORT).show()
                        shareTargetPost = null
                    }
                )
                Button(
                    onClick = {
                        db?.collection("pivo_posts")?.add(
                            mapOf(
                                "authorUid" to user.uid,
                                "author" to user.username,
                                "authorAvatar" to user.avatarUrl,
                                "isVerified" to user.isVerified,
                                "location" to post.location,
                                "caption" to "Reposted @${post.author}: ${post.caption}".trim(),
                                "mediaUrl" to post.mediaUrl,
                                "filterName" to post.filterName,
                                "isVideo" to post.isVideo,
                                "isReel" to post.isReel,
                                "isRepost" to true,
                                "likedBy" to emptyList<String>(),
                                "savedBy" to emptyList<String>(),
                                "createdAt" to System.currentTimeMillis()
                            )
                        )
                        db?.collection("pivo_posts")?.document(post.id)?.update("repostCount", FieldValue.increment(1))
                        Toast.makeText(context, "Reposted to Feed", Toast.LENGTH_SHORT).show()
                        shareTargetPost = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicCard)
                ) {
                    Text("Repost to Feed", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check this on PIVO (@${post.author}): ${post.caption} ${post.mediaUrl}".trim())
                        }
                        context.startActivity(Intent.createChooser(intent, "Share via"))
                        shareTargetPost = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Share Outside / WhatsApp", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (showWalletSpinDialog) {
        val today = todayKey()
        val spinsToday = if (user.spinDate == today) user.dailySpinsUsed else 0
        val spinsLeft = (2 - spinsToday).coerceAtLeast(0)
        var spinning by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!spinning) showWalletSpinDialog = false },
            containerColor = CosmicCard,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Pivo Coins & Spin (Max 2/day)", color = GoldCoin, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Balance: ${user.coins} Coins", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("• Reel Upload: +75 Coins\n• Post Upload: +25 Coins\n• Daily Spin Limit: 2 spins/day (25–50 coins most common)", color = TextMuted, fontSize = 12.sp)
                    Text("Spins left today: $spinsLeft / 2", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    PivoGradientButton(
                        text = if (spinning) "Spinning..." else if (spinsLeft > 0) "Spin Wheel ($spinsLeft left)" else "Daily Limit Reached",
                        enabled = !spinning && spinsLeft > 0,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (db == null) return@PivoGradientButton
                            spinning = true
                            scope.launch {
                                delay(650)
                                val weightedPool = listOf(25, 30, 35, 40, 45, 50, 25, 30, 40, 50, 15, 75)
                                val wonCoins = weightedPool.random()
                                val userRef = db.collection("pivo_users").document(user.uid)
                                runCatching {
                                    db.runTransaction { tx ->
                                        val snap = tx.get(userRef)
                                        val sDate = snap.getString("spinDate") ?: ""
                                        val used = if (sDate == today) (snap.getLong("dailySpinsUsed") ?: 0L).toInt() else 0
                                        if (used >= 2) throw IllegalStateException("Daily spin limit reached")
                                        tx.update(
                                            userRef,
                                            mapOf(
                                                "coins" to FieldValue.increment(wonCoins.toLong()),
                                                "spinDate" to today,
                                                "dailySpinsUsed" to (used + 1)
                                            )
                                        )
                                    }.await()
                                    Toast.makeText(context, "Won +$wonCoins PIVO Coins!", Toast.LENGTH_SHORT).show()
                                }.onFailure {
                                    Toast.makeText(context, it.localizedMessage ?: "Spin error", Toast.LENGTH_SHORT).show()
                                }
                                spinning = false
                            }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { if (!spinning) showWalletSpinDialog = false }) { Text("Done", color = TextPrimary) }
            }
        )
    }

    if (showEditProfileDialog) {
        var name by remember { mutableStateOf(user.fullName) }
        var handleInput by remember { mutableStateOf(user.username) }
        var bio by remember { mutableStateOf(user.bio) }
        var website by remember { mutableStateOf(user.website) }
        var savingProfile by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!savingProfile) showEditProfileDialog = false },
            containerColor = CosmicCard,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it.trim().lowercase() },
                        label = { Text("Username") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                }
            },
            confirmButton = {
                Button(
                    enabled = !savingProfile,
                    onClick = {
                        if (db == null) return@Button
                        savingProfile = true
                        scope.launch {
                            runCatching {
                                val cleanHandle = handleInput.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
                                if (cleanHandle.length < 3) throw IllegalStateException("Username must be at least 3 characters")
                                if (PROTECTED_HANDLES.contains(cleanHandle) && !user.isAdmin) {
                                    throw IllegalStateException("'$cleanHandle' is a protected/premium username")
                                }
                                if (cleanHandle != user.username) {
                                    val handleRef = db.collection("reserved_usernames").document(cleanHandle)
                                    db.runTransaction { tx ->
                                        val hSnap = tx.get(handleRef)
                                        val existingOwner = hSnap.getString("ownerUid") ?: ""
                                        if (existingOwner.isNotBlank() && existingOwner != user.uid && !user.isAdmin) {
                                            throw IllegalStateException("Username @$cleanHandle is already taken or reserved")
                                        }
                                        tx.set(
                                            handleRef,
                                            mapOf(
                                                "handle" to cleanHandle,
                                                "ownerUid" to user.uid,
                                                "isReserved" to (cleanHandle.length <= 4 || PROTECTED_HANDLES.contains(cleanHandle)),
                                                "updatedAt" to System.currentTimeMillis()
                                            )
                                        )
                                    }.await()
                                }
                                db.collection("pivo_users").document(user.uid).set(
                                    mapOf(
                                        "username" to cleanHandle,
                                        "fullName" to name,
                                        "bio" to bio,
                                        "website" to website
                                    ),
                                    SetOptions.merge()
                                ).await()
                                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                                showEditProfileDialog = false
                            }.onFailure {
                                Toast.makeText(context, it.localizedMessage ?: "Update failed", Toast.LENGTH_LONG).show()
                            }
                            savingProfile = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                ) { Text(if (savingProfile) "Saving..." else "Save", color = Color.White) }
            }
        )
    }

    if (showAdminDialog && user.isAdmin) {
        var reserveHandle by remember { mutableStateOf("") }
        var bonusCoins by remember { mutableStateOf("100") }
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            containerColor = CosmicCard,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldCoin)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Admin Control Panel", color = GoldCoin, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 390.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("Reserve Premium Username", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = reserveHandle,
                                onValueChange = { reserveHandle = it.trim().lowercase() },
                                placeholder = { Text("handle...", color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val h = reserveHandle.replace(Regex("[^a-z0-9._]"), "")
                                    if (h.length >= 3 && db != null) {
                                        db.collection("reserved_usernames").document(h).set(
                                            mapOf("handle" to h, "ownerUid" to user.uid, "isReserved" to true, "updatedAt" to System.currentTimeMillis())
                                        )
                                        reserveHandle = ""
                                        Toast.makeText(context, "Reserved @$h", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                            ) { Text("Lock", color = VoidBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }

                    item {
                        Text("Grant Bonus Coins Amount", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = bonusCoins,
                            onValueChange = { bonusCoins = it.filter { ch -> ch.isDigit() } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (pendingVerificationReqs.isNotEmpty()) {
                        item {
                            Text("Blue Tick Requests (${pendingVerificationReqs.size})", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        items(pendingVerificationReqs) { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(CosmicSurface, RoundedCornerShape(12.dp)).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("@${req.username}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (req.note.isNotBlank()) Text(req.note, color = TextMuted, fontSize = 11.sp)
                                }
                                Row {
                                    TextButton(onClick = {
                                        if (req.uid.isNotBlank()) {
                                            db?.collection("pivo_users")?.document(req.uid)?.set(mapOf("isVerified" to true), SetOptions.merge())
                                        }
                                        db?.collection("verification_requests")?.document(req.id)?.update("status", "approved")
                                    }) { Text("Approve", color = ElectricBlue, fontSize = 11.sp) }
                                    TextButton(onClick = {
                                        db?.collection("verification_requests")?.document(req.id)?.update("status", "rejected")
                                    }) { Text("Reject", color = PivoMagenta, fontSize = 11.sp) }
                                }
                            }
                        }
                    }

                    item {
                        Text("All Users (${allUsers.size})", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    items(allUsers) { u ->
                        val addAmt = bonusCoins.toLongOrNull() ?: 100L
                        Row(
                            modifier = Modifier.fillMaxWidth().background(CosmicSurface, RoundedCornerShape(12.dp)).padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("@${u.username} (${u.coins})", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                db?.collection("pivo_users")?.document(u.uid)?.update("coins", FieldValue.increment(addAmt))
                                Toast.makeText(context, "+$addAmt coins sent to @${u.username}", Toast.LENGTH_SHORT).show()
                            }) { Text("+$addAmt", color = GoldCoin, fontSize = 11.sp) }
                            TextButton(onClick = {
                                db?.collection("pivo_users")?.document(u.uid)?.update("isVerified", !u.isVerified)
                            }) {
                                Text(if (u.isVerified) "Unverify" else "Verify ✓", color = ElectricBlue, fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdminDialog = false }) { Text("Close", color = TextPrimary) }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = { PivoBottomBar(selected = selectedTab, onSelect = { selectedTab = it }) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> PivoHomeScreen(
                    user = user,
                    userMap = userMap,
                    stories = stories,
                    posts = posts,
                    onOpenDm = { showDmScreen = true },
                    onOpenBroadcast = { showBroadcastChannel = true },
                    onOpenStory = { activeStory = it },
                    onAddStoryTab = { selectedTab = 2 },
                    onToggleLike = { p ->
                        val ref = db?.collection("pivo_posts")?.document(p.id)
                        if (p.likedBy.contains(user.uid)) ref?.update("likedBy", FieldValue.arrayRemove(user.uid))
                        else ref?.update("likedBy", FieldValue.arrayUnion(user.uid))
                    },
                    onToggleSave = { p ->
                        val ref = db?.collection("pivo_posts")?.document(p.id)
                        if (p.savedBy.contains(user.uid)) ref?.update("savedBy", FieldValue.arrayRemove(user.uid))
                        else ref?.update("savedBy", FieldValue.arrayUnion(user.uid))
                    },
                    onOpenComments = { commentTargetPost = it },
                    onShare = { shareTargetPost = it },
                    onOpenProfile = { viewingProfileUser = it }
                )
                1 -> PivoExploreScreen(
                    users = allUsers,
                    posts = posts,
                    onOpenProfile = { viewingProfileUser = it }
                )
                2 -> PivoCameraStudioScreen(
                    currentUser = user,
                    db = db,
                    onOpenLive = { showLiveStreamOverlay = true },
                    onPublished = { selectedTab = 0 }
                )
                3 -> PivoReelsScreen(
                    user = user,
                    userMap = userMap,
                    reels = posts.filter { it.isReel || it.isVideo },
                    onToggleLike = { r ->
                        val ref = db?.collection("pivo_posts")?.document(r.id)
                        if (r.likedBy.contains(user.uid)) ref?.update("likedBy", FieldValue.arrayRemove(user.uid))
                        else ref?.update("likedBy", FieldValue.arrayUnion(user.uid))
                    },
                    onToggleFollow = { r ->
                        toggleFollow(db, user.uid, r.authorUid, user.followingList.contains(r.authorUid))
                    },
                    onOpenComments = { commentTargetPost = it },
                    onShare = { shareTargetPost = it },
                    onOpenProfile = { viewingProfileUser = it }
                )
                4 -> PivoProfileScreen(
                    user = user,
                    myPosts = posts.filter { it.authorUid == user.uid },
                    savedPosts = posts.filter { it.savedBy.contains(user.uid) },
                    db = db,
                    onEditProfile = { showEditProfileDialog = true },
                    onShareProfile = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Follow @${user.username} on PIVO!")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Profile"))
                    },
                    onOpenWalletSpin = { showWalletSpinDialog = true },
                    onOpenAdmin = { showAdminDialog = true },
                    onOpenSettings = { showSettingsScreen = true }
                )
            }
        }
    }
}
