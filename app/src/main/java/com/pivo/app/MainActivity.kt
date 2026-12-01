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

// ───────────────────────── THEME ─────────────────────────

val VoidBlack = Color(0xFF07060C)
val CosmicSurface = Color(0xFF110F1D)
val CosmicCard = Color(0xFF1A162C)
val PivoViolet = Color(0xFF8B3DFF)
val PivoLilac = Color(0xFFA66BFF)
val PivoMagenta = Color(0xFFE02478)
val ElectricBlue = Color(0xFF29D3FF)
val GoldCoin = Color(0xFFFFD166)
val EmeraldGreen = Color(0xFF06D6A0)
val TextPrimary = Color(0xFFF9FAFB)
val TextMuted = Color(0xFF9E9BB0)
val PivoLine = Color(0xFF2A2440)
val FieldFill = Color(0xFF16121F)

val PivoBrandGradient = Brush.linearGradient(listOf(PivoViolet, PivoMagenta))
val PivoStoryRingGradient = Brush.linearGradient(listOf(ElectricBlue, PivoViolet, PivoMagenta))
val PivoBubbleGradient = Brush.linearGradient(listOf(Color(0xFF7B2FF7), Color(0xFF9B4DFF)))

val PROTECTED_HANDLES = setOf(
    "pivo", "pivo_official", "admin", "administrator", "support",
    "mod", "moderator", "security", "help", "official", "rahul"
)

// ───────────────────────── DATA ─────────────────────────

data class PivoUser(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val bio: String = "Creator • Storyteller • Made in India",
    val website: String = "pivo.in",
    val avatarUrl: String = "",
    val coins: Int = 25,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val isPrivate: Boolean = false,
    val spinDate: String = "",
    val dailySpinsUsed: Int = 0,
    val lastUploadAt: Long = 0L,
    val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList()
)

data class PivoPost(
    val id: String = "",
    val authorUid: String = "",
    val author: String = "",
    val authorAvatar: String = "",
    val isVerified: Boolean = false,
    val location: String = "",
    val caption: String = "",
    val mediaUrl: String = "",
    val filterName: String = "Normal",
    val isVideo: Boolean = false,
    val isReel: Boolean = false,
    val isRepost: Boolean = false,
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
    val commentCount: Int = 0,
    val repostCount: Int = 0,
    val createdAt: Long = 0L
)

data class PivoComment(
    val id: String = "",
    val author: String = "",
    val text: String = "",
    val createdAt: Long = 0L
)

data class PivoStory(
    val id: String = "",
    val authorUid: String = "",
    val author: String = "",
    val authorAvatar: String = "",
    val mediaUrl: String = "",
    val caption: String = "",
    val expiresAt: Long = 0L
)

data class ChatThread(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val lastMessage: String = "",
    val category: String = "Primary",
    val avatarUrl: String = "",
    val isVerified: Boolean = false
)

data class ChatMessage(
    val id: String = "",
    val sender: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val mediaType: String = "text",
    val liked: Boolean = false
)

data class LocalGalleryMedia(
    val uri: Uri,
    val isVideo: Boolean,
    val durationMs: Long = 0L
)

data class AppReleaseInfo(
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val apkUrl: String = "",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false
)

data class VerificationReq(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val note: String = "",
    val status: String = "pending"
)

data class SettingItem(
    val title: String,
    val icon: ImageVector,
    val trailing: String = "",
    val switchValue: Boolean? = null,
    val onSwitch: (Boolean) -> Unit = {},
    val onClick: () -> Unit = {}
)

// ───────────────────────── ACTIVITY ─────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { FirebaseApp.initializeApp(this) }
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = VoidBlack,
                    surface = CosmicSurface,
                    primary = PivoViolet,
                    secondary = ElectricBlue
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
                    PivoAmbientGlowBackground()
                    PivoAppRoot()
                }
            }
        }
    }
}

// ───────────────────────── HELPERS ─────────────────────────

fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

fun formatCount(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000f)
    n >= 1_000 -> String.format(Locale.US, "%.1fK", n / 1_000f)
    else -> n.toString()
}

fun timeAgo(ts: Long): String {
    if (ts <= 0L) return ""
    val mins = (System.currentTimeMillis() - ts) / 60000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "$mins min ago"
        mins < 1440 -> "${mins / 60} hours ago"
        else -> "${mins / 1440} days ago"
    }
}

fun styledCaption(author: String, caption: String): AnnotatedString = buildAnnotatedString {
    if (author.isNotBlank()) {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) { append(author) }
        append("  ")
    }
    caption.split(" ").forEachIndexed { i, w ->
        if (i > 0) append(" ")
        if (w.startsWith("#") || w.startsWith("@")) {
            withStyle(SpanStyle(color = PivoLilac)) { append(w) }
        } else append(w)
    }
}

fun filterMatrixFor(name: String): ColorFilter? {
    return when (name) {
        "Vivid" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.45f) })
        "Warm" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0f, 0f, 0f, 10f,
                    0f, 1.03f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "Cool" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.90f, 0f, 0f, 0f, 0f,
                    0f, 1.0f, 0f, 0f, 4f,
                    0f, 0f, 1.18f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        else -> null
    }
}

fun thumbnailForPost(post: PivoPost): String {
    return if (post.isVideo && post.mediaUrl.contains("/video/upload/")) {
        post.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
    } else post.mediaUrl
}

fun toggleFollow(db: FirebaseFirestore?, myUid: String, targetUid: String, isFollowing: Boolean) {
    if (db == null || targetUid.isBlank() || myUid == targetUid) return
    val myRef = db.collection("pivo_users").document(myUid)
    val theirRef = db.collection("pivo_users").document(targetUid)
    if (isFollowing) {
        myRef.update("followingList", FieldValue.arrayRemove(targetUid))
        theirRef.update("followersList", FieldValue.arrayRemove(myUid))
    } else {
        myRef.update("followingList", FieldValue.arrayUnion(targetUid))
        theirRef.update("followersList", FieldValue.arrayUnion(myUid))
    }
}

// ───────────────────────── SMALL UI PIECES ─────────────────────────

@Composable
fun PivoLogoMark(sizeDp: Int) {
    Box(
        modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape((sizeDp * 0.30f).dp)).background(PivoBrandGradient),
        contentAlignment = Alignment.Center
    ) {
        Text("P", color = Color.White, fontWeight = FontWeight.Black, fontSize = (sizeDp * 0.56f).sp)
    }
}

@Composable
fun PivoAvatar(name: String, avatarUrl: String, sizeDp: Int) {
    Box(
        modifier = Modifier.size(sizeDp.dp).clip(CircleShape).background(PivoBrandGradient),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl.startsWith("http")) {
            AsyncImage(model = avatarUrl, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "P",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp / 2.4f).sp
            )
        }
    }
}

@Composable
fun PivoRingAvatar(name: String, avatarUrl: String, sizeDp: Int) {
    Box(
        modifier = Modifier.size((sizeDp + 10).dp).border(2.2.dp, PivoStoryRingGradient, CircleShape).padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        PivoAvatar(name, avatarUrl, sizeDp)
    }
}

@Composable
fun VerifiedTick(sizeDp: Int) {
    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = ElectricBlue, modifier = Modifier.size(sizeDp.dp))
}

@Composable
fun ProfileStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun PivoChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) PivoViolet else CosmicCard)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) Color.White else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun PivoSearchField(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(hint, color = TextMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
        singleLine = true,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun PivoGradientButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) PivoBrandGradient else Brush.linearGradient(listOf(CosmicCard, CosmicCard)))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun PostThumb(p: PivoPost, heightDp: Int) {
    val thumb = thumbnailForPost(p)
    Box(
        modifier = Modifier.height(heightDp.dp).clip(RoundedCornerShape(8.dp)).background(CosmicCard),
        contentAlignment = Alignment.Center
    ) {
        if (thumb.startsWith("http")) {
            AsyncImage(
                model = thumb,
                contentDescription = null,
                colorFilter = filterMatrixFor(p.filterName),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(p.caption, color = TextPrimary, fontSize = 11.sp, maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(6.dp))
        }
        if (p.isVideo || p.isReel) {
            Icon(
                Icons.Filled.Movie,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(16.dp)
            )
        }
    }
}

@Composable
fun PivoBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        Pair(Icons.Filled.Home, Icons.Outlined.Home),
        Pair(Icons.Filled.Search, Icons.Filled.Search),
        Pair(Icons.Outlined.AddBox, Icons.Outlined.AddBox),
        Pair(Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
        Pair(Icons.Filled.Person, Icons.Outlined.PersonOutline)
    )
    Column(modifier = Modifier.fillMaxWidth().background(VoidBlack.copy(alpha = 0.97f))) {
        Box(modifier = Modifier.fillMaxWidth().height(0.6.dp).background(PivoLine))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { i, pair ->
                IconButton(onClick = { onSelect(i) }) {
                    Icon(
                        if (selected == i) pair.first else pair.second,
                        contentDescription = null,
                        tint = if (selected == i) PivoLilac else TextPrimary,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }
    }
}

// ───────────────────────── SPLASH / BACKGROUND ─────────────────────────

@Composable
fun PivoSplashIntro(onFinished: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "pivo_splash")
    val pulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val spinAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "spinAngle"
    )

    LaunchedEffect(Unit) {
        delay(1250)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2A0D4D), VoidBlack, Color(0xFF140A24)))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .rotate(spinAngle)
                .clip(RoundedCornerShape(42.dp))
                .border(2.5.dp, PivoStoryRingGradient, RoundedCornerShape(42.dp))
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(pulse)) {
            PivoLogoMark(sizeDp = 84)
            Spacer(modifier = Modifier.height(14.dp))
            Text("Pivo", color = TextPrimary, fontSize = 46.sp, fontWeight = FontWeight.Black)
            Text("A Next-Gen Social Platform", color = TextMuted, fontSize = 14.sp)
        }
    }
}

@Composable
fun PivoAmbientGlowBackground() {
    val stars = remember {
        val rng = Random(108)
        List(50) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 1.6f + 0.7f) }
    }
    val transition = rememberInfiniteTransition(label = "pivo_ambient")
    val alphaWave by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "alphaWave"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PivoViolet.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.12f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF5B21B6).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.90f, h * 0.60f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.90f, h * 0.60f)
        )
        stars.forEachIndexed { i, (nx, ny, r) ->
            drawCircle(
                color = Color.White.copy(alpha = (if (i % 2 == 0) alphaWave else 1.1f - alphaWave) * 0.7f),
                radius = r.dp.toPx() * 0.4f,
                center = Offset(w * nx, h * ny)
            )
        }
    }
}
