package com.pivo.app

import androidx.compose.foundation.text.BasicTextField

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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Search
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

private val PROTECTED_HANDLES = setOf(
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
        Triple(Icons.Filled.Home, Icons.Outlined.Home, "Home"),
        Triple(Icons.Filled.Search, Icons.Filled.Search, "Explore"),
        Triple(Icons.Outlined.Payments, Icons.Outlined.Payments, "Coins"),
        Triple(Icons.Outlined.AddBox, Icons.Outlined.AddBox, "Create"),
        Triple(Icons.Filled.Person, Icons.Outlined.PersonOutline, "Profile")
    )
    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF09070E))) {
        Box(Modifier.fillMaxWidth().height(0.7.dp).background(PivoLine))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val active = selected == index
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(index) }.padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(37.dp).clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active && index == 2)
                                    Brush.linearGradient(listOf(Color(0xFFFFE18A), Color(0xFFE9A32C)))
                                else if (active)
                                    Brush.linearGradient(listOf(PivoViolet, PivoMagenta))
                                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (active) item.first else item.second,
                            contentDescription = item.third,
                            tint = when {
                                active && index == 2 -> Color(0xFF321B05)
                                active -> Color.White
                                else -> TextMuted
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        item.third,
                        color = if (active && index == 2) GoldCoin else if (active) PivoLilac else TextMuted,
                        fontSize = 8.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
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
    val transition = rememberInfiniteTransition(label = "pivo_ambient")
    val pulse by transition.animateFloat(
        initialValue = 0.13f,
        targetValue = 0.23f,
        animationSpec = infiniteRepeatable(
            animation = tween(4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientPulse"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(VoidBlack)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(PivoViolet.copy(alpha = pulse), Color.Transparent),
                center = Offset(w * 0.02f, h * 0.02f),
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.02f, h * 0.02f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(PivoMagenta.copy(alpha = pulse * 0.45f), Color.Transparent),
                center = Offset(w * 0.98f, h * 0.76f),
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = Offset(w * 0.98f, h * 0.76f)
        )
    }
}

// ───────────────────────── ROOT / AUTH ─────────────────────────

@Composable
fun PivoAppRoot() {
    val context = LocalContext.current
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<PivoUser?>(null) }
    var checkingAuth by remember { mutableStateOf(true) }

    LaunchedEffect(auth) {
        val fbUser = auth?.currentUser
        if (fbUser != null && db != null) {
            runCatching {
                val snap = db.collection("pivo_users").document(fbUser.uid).get().await()
                if (snap.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                    @Suppress("UNCHECKED_CAST")
                    val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                    val uname = snap.getString("username") ?: (fbUser.email?.substringBefore("@") ?: "pivo_user")
                    currentUser = PivoUser(
                        uid = fbUser.uid,
                        username = uname,
                        fullName = snap.getString("fullName") ?: "PIVO Creator",
                        bio = snap.getString("bio") ?: "Creator • Storyteller • Made in India",
                        website = snap.getString("website") ?: "pivo.in",
                        avatarUrl = snap.getString("avatarUrl") ?: "",
                        coins = (snap.getLong("coins") ?: 25L).toInt(),
                        isVerified = snap.getBoolean("isVerified") ?: false,
                        isAdmin = (snap.getBoolean("isAdmin") ?: false) || uname.contains("rahul"),
                        isPrivate = snap.getBoolean("isPrivate") ?: false,
                        spinDate = snap.getString("spinDate") ?: "",
                        dailySpinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L).toInt(),
                        lastUploadAt = snap.getLong("lastUploadAt") ?: 0L,
                        followersList = followers,
                        followingList = following
                    )
                }
            }
        }
        checkingAuth = false
    }

    if (showSplash) {
        PivoSplashIntro(onFinished = { showSplash = false })
    } else if (checkingAuth) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PivoViolet)
        }
    } else if (currentUser == null) {
        PivoAuthScreen(
            auth = auth,
            db = db,
            onAuthenticated = {
                currentUser = it
                Toast.makeText(context, "Welcome to PIVO!", Toast.LENGTH_SHORT).show()
            }
        )
    } else {
        PivoMainShell(
            initialUser = currentUser!!,
            db = db,
            onSignOut = {
                auth?.signOut()
                currentUser = null
            }
        )
    }
}

@Composable
fun PivoAuthScreen(
    auth: FirebaseAuth?,
    db: FirebaseFirestore?,
    onAuthenticated: (PivoUser) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PivoLogoMark(sizeDp = 78)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Pivo", fontSize = 44.sp, fontWeight = FontWeight.Black, color = TextPrimary)
        Text("A Next-Gen Social Platform", color = TextMuted, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(30.dp))

        if (isSignUp) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.trim().lowercase() },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(22.dp))

        PivoGradientButton(
            text = if (loading) "Please wait..." else if (isSignUp) "Sign Up" else "Log In",
            enabled = !loading && email.isNotBlank() && password.length >= 6,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (auth == null || db == null) {
                    Toast.makeText(context, "Firebase not ready", Toast.LENGTH_SHORT).show()
                    return@PivoGradientButton
                }
                loading = true
                scope.launch {
                    runCatching {
                        if (isSignUp) {
                            val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
                            if (cleanUser.length < 3) throw IllegalStateException("Username must be at least 3 chars")
                            val isOwnerAdmin = cleanUser.contains("rahul") || email.lowercase().contains("rahul")
                            if (PROTECTED_HANDLES.contains(cleanUser) && !isOwnerAdmin) {
                                throw IllegalStateException("'$cleanUser' is a protected/premium username")
                            }
                            val res = auth.createUserWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val handleRef = db.collection("reserved_usernames").document(cleanUser)
                            db.runTransaction { tx ->
                                val hSnap = tx.get(handleRef)
                                val existingOwner = hSnap.getString("ownerUid") ?: ""
                                if (existingOwner.isNotBlank() && existingOwner != uid && !isOwnerAdmin) {
                                    throw IllegalStateException("Username @$cleanUser is already taken or reserved")
                                }
                                tx.set(
                                    handleRef,
                                    mapOf(
                                        "handle" to cleanUser,
                                        "ownerUid" to uid,
                                        "isReserved" to (cleanUser.length <= 4 || PROTECTED_HANDLES.contains(cleanUser)),
                                        "updatedAt" to System.currentTimeMillis()
                                    )
                                )
                            }.await()

                            val u = PivoUser(
                                uid = uid,
                                username = cleanUser,
                                fullName = cleanUser,
                                coins = 25,
                                isVerified = isOwnerAdmin,
                                isAdmin = isOwnerAdmin,
                                spinDate = todayKey(),
                                dailySpinsUsed = 0
                            )
                            db.collection("pivo_users").document(uid).set(
                                mapOf(
                                    "uid" to uid,
                                    "username" to cleanUser,
                                    "fullName" to cleanUser,
                                    "bio" to u.bio,
                                    "website" to u.website,
                                    "avatarUrl" to "",
                                    "coins" to 25,
                                    "isVerified" to isOwnerAdmin,
                                    "isAdmin" to isOwnerAdmin,
                                    "isPrivate" to false,
                                    "spinDate" to todayKey(),
                                    "dailySpinsUsed" to 0,
                                    "lastUploadAt" to 0L,
                                    "followersList" to emptyList<String>(),
                                    "followingList" to emptyList<String>()
                                )
                            ).await()
                            onAuthenticated(u)
                        } else {
                            val res = auth.signInWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val snap = db.collection("pivo_users").document(uid).get().await()
                            @Suppress("UNCHECKED_CAST")
                            val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                            @Suppress("UNCHECKED_CAST")
                            val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                            val uname = snap.getString("username") ?: email.substringBefore("@")
                            onAuthenticated(
                                PivoUser(
                                    uid = uid,
                                    username = uname,
                                    fullName = snap.getString("fullName") ?: "PIVO User",
                                    bio = snap.getString("bio") ?: "Creator • Storyteller • Made in India",
                                    website = snap.getString("website") ?: "pivo.in",
                                    avatarUrl = snap.getString("avatarUrl") ?: "",
                                    coins = (snap.getLong("coins") ?: 25L).toInt(),
                                    isVerified = snap.getBoolean("isVerified") ?: false,
                                    isAdmin = (snap.getBoolean("isAdmin") ?: false) || uname.contains("rahul"),
                                    isPrivate = snap.getBoolean("isPrivate") ?: false,
                                    spinDate = snap.getString("spinDate") ?: "",
                                    dailySpinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L).toInt(),
                                    lastUploadAt = snap.getLong("lastUploadAt") ?: 0L,
                                    followersList = followers,
                                    followingList = following
                                )
                            )
                        }
                    }.onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Auth error", Toast.LENGTH_LONG).show()
                    }
                    loading = false
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = { isSignUp = !isSignUp }) {
            Text(
                if (isSignUp) "Have an account? Log In" else "Create new PIVO account",
                color = ElectricBlue
            )
        }
    }
}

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
            onOpenWallet = { showSettingsScreen = false; selectedTab = 2 },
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
        bottomBar = { if (selectedTab != 5) PivoBottomBar(selected = selectedTab, onSelect = { selectedTab = it }) }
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
                    onOpenReels = { selectedTab = 5 },
                    onOpenStory = { activeStory = it },
                    onAddStoryTab = { selectedTab = 3 },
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
                2 -> PivoCoinsScreen(
                    user = user,
                    db = db,
                    onOpenProfile = { selectedTab = 0 }
                )
                3 -> PivoCameraStudioScreen(
                    currentUser = user,
                    db = db,
                    onOpenLive = { showLiveStreamOverlay = true },
                    onPublished = { selectedTab = 0 }
                )
                5 -> PivoReelsScreen(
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
                    onOpenProfile = { viewingProfileUser = it },
                    onBack = { selectedTab = 0 }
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
                    onOpenAdmin = { showAdminDialog = true },
                    onOpenSettings = { showSettingsScreen = true }
                )
            }
        }
    }
}

// ───────────────────────── HOME ─────────────────────────

@Composable
fun PivoHomeScreen(
    user: PivoUser,
    userMap: Map<String, PivoUser>,
    stories: List<PivoStory>,
    posts: List<PivoPost>,
    onOpenDm: () -> Unit,
    onOpenBroadcast: () -> Unit,
    onOpenReels: () -> Unit,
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PivoLogoMark(sizeDp = 34)
                Spacer(Modifier.width(9.dp))
                Column {
                    Text("Pivo", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("YOUR SOCIAL UNIVERSE", color = PivoLilac, fontSize = 8.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = GoldCoin.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.38f)),
                    modifier = Modifier.clickable { onOpenProfile(user) }
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("✦", color = GoldCoin, fontSize = 12.sp)
                        Spacer(Modifier.width(5.dp))
                        Text(formatCount(user.coins), color = GoldCoin, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                IconButton(onClick = onOpenReels) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = "Reels", tint = PivoLilac)
                }
                IconButton(onClick = onOpenBroadcast) {
                    Icon(Icons.Outlined.Campaign, contentDescription = "Broadcast", tint = TextPrimary)
                }
                IconButton(onClick = onOpenDm) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Messages", tint = TextPrimary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("STORIES", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.7.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Share a moment  ↗", color = PivoLilac, fontSize = 10.sp,
                        modifier = Modifier.clickable { onAddStoryTab() })
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onAddStoryTab() }) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier.size(69.dp).border(1.5.dp, PivoLine, CircleShape).padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) { PivoAvatar(user.username, user.avatarUrl, 58) }
                                Box(
                                    modifier = Modifier.size(23.dp).clip(CircleShape).background(PivoBrandGradient)
                                        .border(2.dp, VoidBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White,
                                        modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text("Your story", color = TextMuted, fontSize = 10.sp)
                        }
                    }
                    items(stories) { st ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenStory(st) }) {
                            PivoRingAvatar(st.author, st.authorAvatar, 59)
                            Spacer(Modifier.height(5.dp))
                            Text(st.author, color = TextPrimary, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }

            if (posts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 22.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF28134A), Color(0xFF171126), Color(0xFF10101A))
                                )
                            )
                            .border(1.dp, PivoLilac.copy(alpha = 0.30f), RoundedCornerShape(28.dp))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = PivoViolet.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, PivoLilac.copy(alpha = 0.35f))
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = PivoLilac,
                                    modifier = Modifier.padding(10.dp).size(22.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("WELCOME TO PIVO", color = PivoLilac, fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                                Text("Your space. Your story.", color = TextPrimary, fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Make your first moment count.", color = Color.White, fontSize = 24.sp,
                            fontWeight = FontWeight.Black, lineHeight = 29.sp)
                        Spacer(Modifier.height(7.dp))
                        Text(
                            "Share a photo, publish a Reel or add a Story. Your people are waiting to see what you create.",
                            color = Color(0xFFC7BED8), fontSize = 12.sp, lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(
                                modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp))
                                    .background(PivoBrandGradient).clickable { onAddStoryTab() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White,
                                        modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Create a story", color = Color.White, fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(
                                modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(14.dp))
                                    .clickable { onOpenProfile(user) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("View profile", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("A LITTLE INSPIRATION", color = PivoLilac, fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                            Text("What will you share today?", color = TextPrimary, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold)
                        }
                        Text("PIVO ✦", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        listOf(
                            Triple("01", "Your day", "Add a Story"),
                            Triple("02", "Your vibe", "Post a photo"),
                            Triple("03", "Your move", "Create a Reel")
                        ).forEach { item ->
                            Column(
                                modifier = Modifier.weight(1f).height(112.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.linearGradient(listOf(CosmicCard, Color(0xFF211536))))
                                    .border(1.dp, PivoLine, RoundedCornerShape(18.dp))
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.first, color = PivoLilac, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                Column {
                                    Text(item.second, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(item.third, color = TextMuted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }

            items(posts) { post ->
                val authorObj = userMap[post.authorUid]
                val avatar = authorObj?.avatarUrl ?: post.authorAvatar
                val verified = authorObj?.isVerified ?: post.isVerified
                val isLiked = post.likedBy.contains(user.uid)
                val isSaved = post.savedBy.contains(user.uid)

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CosmicSurface)
                        .border(1.dp, PivoLine.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                onOpenProfile(authorObj ?: PivoUser(
                                    uid = post.authorUid, username = post.author, fullName = post.author,
                                    avatarUrl = avatar, isVerified = verified
                                ))
                            }
                        ) {
                            PivoAvatar(post.author, avatar, 40)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    if (verified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedTick(14)
                                    }
                                    if (post.isRepost) Text("  •  Repost", color = ElectricBlue, fontSize = 10.sp)
                                }
                                if (post.location.isNotBlank()) Text(post.location, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                        Icon(Icons.Outlined.MoreVert, contentDescription = "More options", tint = TextMuted)
                    }

                    val thumb = thumbnailForPost(post)
                    if (thumb.startsWith("http")) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp)
                                .height(360.dp).clip(RoundedCornerShape(17.dp))
                        ) {
                            AsyncImage(
                                model = thumb,
                                contentDescription = null,
                                colorFilter = filterMatrixFor(post.filterName),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = VoidBlack.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                            ) {
                                Text(if (post.isReel) "REEL" else "POST", color = Color.White,
                                    fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleLike(post) }) {
                                Icon(if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like", tint = if (isLiked) PivoMagenta else TextPrimary)
                            }
                            Text(formatCount(post.likedBy.size), color = TextPrimary, fontSize = 12.sp)
                            IconButton(onClick = { onOpenComments(post) }) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
                            }
                            Text(formatCount(post.commentCount), color = TextPrimary, fontSize = 12.sp)
                            IconButton(onClick = { onShare(post) }) {
                                Icon(Icons.Filled.Repeat, contentDescription = "Repost", tint = TextPrimary)
                            }
                        }
                        IconButton(onClick = { onToggleSave(post) }) {
                            Icon(if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save", tint = if (isSaved) GoldCoin else TextPrimary)
                        }
                    }
                    Column(Modifier.padding(horizontal = 14.dp)) {
                        if (post.caption.isNotBlank()) {
                            Text(styledCaption(post.author, post.caption), color = TextPrimary,
                                fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        if (post.commentCount > 0) {
                            Text("View all ${post.commentCount} comments", color = TextMuted, fontSize = 11.sp,
                                modifier = Modifier.clickable { onOpenComments(post) }.padding(top = 4.dp))
                        }
                        val ago = timeAgo(post.createdAt)
                        if (ago.isNotBlank()) Text(ago.uppercase(), color = TextMuted, fontSize = 9.sp,
                            modifier = Modifier.padding(top = 5.dp), letterSpacing = 0.7.sp)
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
            it.caption.contains(search, ignoreCase = true) ||
                it.author.contains(search, ignoreCase = true) ||
                it.location.contains(search, ignoreCase = true)
        }
    }
    val filteredUsers = remember(users, search) {
        if (search.isBlank()) users else users.filter {
            it.username.contains(search, ignoreCase = true) || it.fullName.contains(search, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Text("Discover", color = TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text("Find your next favourite creator.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(15.dp))
        PivoSearchField(value = search, onChange = { search = it }, hint = "Search people, posts, places…")
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs) { tab ->
                PivoChip(text = tab, selected = selectedFilter == tab, onClick = { selectedFilter = tab })
            }
        }
        Spacer(Modifier.height(14.dp))

        if (selectedFilter == "People" || search.isNotBlank()) {
            if (filteredUsers.isEmpty()) {
                PremiumEmptyPanel(
                    eyebrow = "PEOPLE SEARCH",
                    title = "No creators found",
                    detail = "Try another username or search term."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                    items(filteredUsers) { u ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(CosmicSurface).border(1.dp, PivoLine, RoundedCornerShape(18.dp))
                                .clickable { onOpenProfile(u) }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PivoRingAvatar(u.username, u.avatarUrl, 48)
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    if (u.isVerified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedTick(14)
                                    }
                                }
                                Text(u.fullName, color = TextMuted, fontSize = 11.sp)
                            }
                            Text("VIEW  ›", color = PivoLilac, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        } else if (filteredPosts.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF35145B), Color(0xFF171126), Color(0xFF11101A))))
                        .border(1.dp, PivoLilac.copy(alpha = 0.28f), RoundedCornerShape(25.dp))
                        .padding(18.dp)
                ) {
                    Column {
                        PremiumMiniTag("PIVO DISCOVER", PivoLilac)
                        Spacer(Modifier.height(13.dp))
                        Text("Explore beyond\nyour circle.", color = Color.White, fontSize = 25.sp,
                            fontWeight = FontWeight.Black, lineHeight = 29.sp)
                        Spacer(Modifier.height(7.dp))
                        Text("New posts and creators will appear here as the community grows.",
                            color = Color(0xFFC9C0D8), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                Text("EXPLORE CATEGORIES", color = TextMuted, fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                val categories = listOf(
                    "Photography" to "01",
                    "Music & Audio" to "02",
                    "Travel" to "03",
                    "Technology" to "04",
                    "Style" to "05",
                    "Creators" to "06"
                )
                categories.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (name, number) ->
                            Row(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                    .background(CosmicCard).border(1.dp, PivoLine, RoundedCornerShape(16.dp))
                                    .padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(number, color = PivoLilac, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.width(9.dp))
                                Text(name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredPosts) { p -> PostThumb(p, 145) }
            }
        }
    }
}

@Composable
private fun PremiumEmptyPanel(eyebrow: String, title: String, detail: String) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(CosmicSurface).border(1.dp, PivoLine, RoundedCornerShape(22.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = PivoLilac,
            modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(12.dp))
        Text(eyebrow, color = PivoLilac, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp)
        Spacer(Modifier.height(6.dp))
        Text(title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(detail, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

// ───────────────────────── CAMERA / CREATE ─────────────────────────

@Composable
fun PivoCameraStudioScreen(
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onOpenLive: () -> Unit,
    onPublished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf("STORY") }
    var useFrontCamera by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("Normal") }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedIsVideo by remember { mutableStateOf(false) }
    var showGalleryPicker by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var cameraDeviceRef by remember { mutableStateOf<CameraDevice?>(null) }
    var captureSessionRef by remember { mutableStateOf<CameraCaptureSession?>(null) }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPerm = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) camPermLauncher.launch(Manifest.permission.CAMERA)
    }

    fun closeCameraSession() {
        runCatching { captureSessionRef?.close() }
        captureSessionRef = null
        runCatching { cameraDeviceRef?.close() }
        cameraDeviceRef = null
    }

    fun startCamera2Preview(tv: TextureView) {
        if (!hasCameraPerm || !tv.isAvailable) return
        closeCameraSession()
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val targetFacing = if (useFrontCamera) {
                CameraCharacteristics.LENS_FACING_FRONT
            } else {
                CameraCharacteristics.LENS_FACING_BACK
            }
            val chosenId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == targetFacing
            } ?: manager.cameraIdList.firstOrNull() ?: return

            manager.openCamera(chosenId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDeviceRef = camera
                    val surfaceTexture = tv.surfaceTexture ?: return
                    surfaceTexture.setDefaultBufferSize(1280, 720)
                    val previewSurface = Surface(surfaceTexture)
                    val reqBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                        addTarget(previewSurface)
                        if (!useFrontCamera) {
                            set(
                                CaptureRequest.CONTROL_AE_MODE,
                                if (flashEnabled) {
                                    CaptureRequest.CONTROL_AE_MODE_ON_ALWAYS_FLASH
                                } else {
                                    CaptureRequest.CONTROL_AE_MODE_ON
                                }
                            )
                        }
                    }
                    @Suppress("DEPRECATION")
                    camera.createCaptureSession(
                        listOf(previewSurface),
                        object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(session: CameraCaptureSession) {
                                captureSessionRef = session
                                runCatching {
                                    session.setRepeatingRequest(reqBuilder.build(), null, null)
                                }
                            }
                            override fun onConfigureFailed(session: CameraCaptureSession) {}
                        },
                        null
                    )
                }
                override fun onDisconnected(camera: CameraDevice) {
                    runCatching { camera.close() }
                }
                override fun onError(camera: CameraDevice, error: Int) {
                    runCatching { camera.close() }
                }
            }, null)
        }
    }

    DisposableEffect(useFrontCamera, flashEnabled, hasCameraPerm, pickedUri) {
        val tv = textureViewRef
        if (pickedUri == null && hasCameraPerm && tv != null && tv.isAvailable) {
            startCamera2Preview(tv)
        }
        onDispose {
            if (pickedUri != null) closeCameraSession()
        }
    }

    DisposableEffect(Unit) {
        onDispose { closeCameraSession() }
    }

    fun capturePhotoFromTexture() {
        val bmp = textureViewRef?.bitmap
        if (bmp == null) {
            Toast.makeText(context, "Camera preview not ready yet", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val file = File(context.cacheDir, "pivo_cam_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            closeCameraSession()
            pickedUri = Uri.fromFile(file)
            pickedIsVideo = false
            Toast.makeText(context, "Photo captured", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, it.localizedMessage ?: "Capture failed", Toast.LENGTH_SHORT).show()
        }
    }

    if (showGalleryPicker) {
        PivoGalleryPickerSheet(
            onDismiss = { showGalleryPicker = false },
            onPick = { uri, isVid ->
                closeCameraSession()
                pickedUri = uri
                pickedIsVideo = isVid
                if (isVid) mode = "REEL"
            }
        )
    }

    fun publishContent() {
        if (db == null || isUploading) return
        if (pickedUri == null && caption.isBlank()) {
            Toast.makeText(context, "Select media or write caption", Toast.LENGTH_SHORT).show()
            return
        }
        val now = System.currentTimeMillis()
        if (now - currentUser.lastUploadAt < 10_000L) {
            Toast.makeText(context, "Wait a few seconds before posting again", Toast.LENGTH_SHORT).show()
            return
        }

        isUploading = true
        scope.launch {
            runCatching {
                val url = pickedUri?.let {
                    uploadToCloudinary(context, it, if (mode == "REEL") "pivo_reels" else "pivo_posts")
                } ?: ""

                if (mode == "STORY") {
                    val storyMedia = if (pickedIsVideo && url.contains("/video/upload/")) {
                        url.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else url
                    db.collection("pivo_stories").add(
                        mapOf(
                            "authorUid" to currentUser.uid,
                            "author" to currentUser.username,
                            "authorAvatar" to currentUser.avatarUrl,
                            "mediaUrl" to storyMedia,
                            "caption" to caption.trim(),
                            "expiresAt" to (now + 24L * 3600L * 1000L)
                        )
                    ).await()
                    Toast.makeText(context, "Story published!", Toast.LENGTH_SHORT).show()
                } else {
                    val isReelPost = (mode == "REEL") || pickedIsVideo
                    val rewardCoins = if (isReelPost) 75 else 25
                    db.collection("pivo_posts").add(
                        mapOf(
                            "authorUid" to currentUser.uid,
                            "author" to currentUser.username,
                            "authorAvatar" to currentUser.avatarUrl,
                            "isVerified" to currentUser.isVerified,
                            "location" to location.trim(),
                            "caption" to caption.trim(),
                            "mediaUrl" to url,
                            "filterName" to selectedFilter,
                            "isVideo" to pickedIsVideo,
                            "isReel" to isReelPost,
                            "isRepost" to false,
                            "likedBy" to emptyList<String>(),
                            "savedBy" to emptyList<String>(),
                            "createdAt" to now
                        )
                    ).await()

                    db.collection("pivo_users").document(currentUser.uid).update(
                        mapOf(
                            "coins" to FieldValue.increment(rewardCoins.toLong()),
                            "lastUploadAt" to now
                        )
                    ).await()
                    Toast.makeText(context, "Published! +$rewardCoins PIVO Coins", Toast.LENGTH_SHORT).show()
                }
                pickedUri = null
                caption = ""
                onPublished()
            }.onFailure {
                Toast.makeText(context, it.localizedMessage ?: "Upload failed", Toast.LENGTH_LONG).show()
            }
            isUploading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack).statusBarsPadding()) {
        if (pickedUri != null) {
            // ── New Post / Reel / Story editor ──
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { pickedUri = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (mode == "REEL") "New Reel" else if (mode == "STORY") "New Story" else "New Post",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        if (mode == "REEL") Text("+75 Coins", color = GoldCoin, fontSize = 11.sp)
                        else if (mode == "POST") Text("+25 Coins", color = GoldCoin, fontSize = 11.sp)
                    }
                    TextButton(enabled = !isUploading, onClick = { publishContent() }) {
                        Text(if (isUploading) "Posting..." else "Share", color = PivoLilac, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = pickedUri,
                    contentDescription = "Preview",
                    colorFilter = filterMatrixFor(selectedFilter),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(18.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Filter", "Adjust", "Enhance").forEach { t ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (t != "Filter") Toast.makeText(context, "$t ready in Pivo Studio", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(
                                t,
                                color = if (t == "Filter") PivoLilac else TextMuted,
                                fontWeight = if (t == "Filter") FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier.width(70.dp).height(2.dp)
                                    .background(if (t == "Filter") PivoLilac else Color.Transparent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(listOf("Normal", "Vivid", "Warm", "Cool")) { flt ->
                        val sel = selectedFilter == flt
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { selectedFilter = flt }) {
                            AsyncImage(
                                model = pickedUri,
                                contentDescription = null,
                                colorFilter = filterMatrixFor(flt),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(if (sel) 2.dp else 0.dp, if (sel) PivoLilac else Color.Transparent, RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(flt, color = if (sel) TextPrimary else TextMuted, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Write a caption, #hashtags, @mentions...", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text("Add location", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // ── Live camera ──
            if (hasCameraPerm) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            textureViewRef = this
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                    startCamera2Preview(this@apply)
                                }
                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    closeCameraSession()
                                    return true
                                }
                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    PivoGradientButton(
                        text = "Allow Camera Permission",
                        modifier = Modifier.padding(32.dp),
                        onClick = { camPermLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onPublished() }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
                IconButton(onClick = { flashEnabled = !flashEnabled }) {
                    Icon(
                        if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = "Flash",
                        tint = if (flashEnabled) GoldCoin else Color.White
                    )
                }
                IconButton(onClick = { showGalleryPicker = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Studio", tint = Color.White)
                }
            }

            Column(
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                val tools = listOf(
                    Pair("Text", null as ImageVector?),
                    Pair("Boomerang", Icons.Outlined.AllInclusive),
                    Pair("Layout", Icons.Outlined.GridView),
                    Pair("Music", Icons.Filled.MusicNote),
                    Pair("Sticker", Icons.Outlined.EmojiEmotions)
                )
                tools.forEach { (label, icon) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            if (label == "Text") {
                                caption = if (caption.isBlank()) "Pivo Moment" else caption
                            } else {
                                Toast.makeText(context, "$label ready in Pivo Studio", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        if (icon == null) {
                            Text("Aa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        } else {
                            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text(label, color = Color.White, fontSize = 10.sp)
                    }
                }
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White)
            }

            Column(
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 14.dp, top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(CosmicCard)
                            .border(1.5.dp, Color.White, RoundedCornerShape(10.dp)).clickable { showGalleryPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = "Gallery", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(7.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                if (mode == "LIVE") onOpenLive()
                                else if (hasCameraPerm) capturePhotoFromTexture()
                                else showGalleryPicker = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (mode == "LIVE") {
                            Icon(Icons.Filled.Videocam, contentDescription = "Go Live", tint = PivoMagenta, modifier = Modifier.size(30.dp))
                        }
                    }
                    IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                        Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip Camera", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("POST", "STORY", "REEL", "LIVE").forEach { m ->
                        val active = mode == m
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) PivoViolet else Color.Transparent)
                                .clickable {
                                    mode = m
                                    if (m == "LIVE") onOpenLive()
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                m,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.7f),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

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
    onOpenProfile: (PivoUser) -> Unit,
    onBack: () -> Unit
) {
    var reelsMode by remember { mutableStateOf("Reels") }
    val listToShow = remember(reels, reelsMode, user.followingList) {
        if (reelsMode == "Friends") {
            reels.filter { user.followingList.contains(it.authorUid) }
        } else reels
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack).statusBarsPadding()) {
        if (listToShow.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF321454), Color(0xFF171126), Color(0xFF0D0C14))))
                        .border(1.dp, PivoLilac.copy(alpha = 0.28f), RoundedCornerShape(28.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(92.dp).clip(RoundedCornerShape(27.dp))
                            .background(PivoBrandGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White,
                            modifier = Modifier.size(52.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(if (reelsMode == "Friends") "YOUR FRIENDS' MOMENTS" else "PIVO REELS",
                        color = PivoLilac, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.8.sp)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        if (reelsMode == "Friends") "Their next Reel is on its way." else "The next big thing starts with you.",
                        color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (reelsMode == "Friends") "Follow creators and friends to see the moments they share here."
                        else "Your vertical video stage is ready. Create a Reel and let the community discover it.",
                        color = Color(0xFFC9C0D8), fontSize = 12.sp, lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = GoldCoin.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.35f))
                    ) {
                        Text("✦  Creator reward: +75 Coins per eligible Reel",
                            color = GoldCoin, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp))
                    }
                }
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
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(start = 8.dp, end = 8.dp, top = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                    tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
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
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
    }
}

// ───────────────────────── PIVO COINS WALLET ─────────────────────────

@Composable
fun PivoCoinsScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = todayKey()
    val spinsToday = if (user.spinDate == today) user.dailySpinsUsed else 0
    val spinsLeft = (2 - spinsToday).coerceAtLeast(0)
    var spinning by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf<String?>(null) }

    if (infoDialog != null) {
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            containerColor = CosmicCard,
            title = { Text(infoDialog!!, color = GoldCoin, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    when (infoDialog) {
                        "Send Coins" -> "Coin transfers between users will be enabled after secure transfer and anti-fraud checks are connected."
                        "Receive Coins" -> "Your Pivo Coins balance is linked to your account. A shareable receive code will be added here."
                        "Transaction History" -> "Your coin activity history will appear here once transaction records are enabled."
                        "Coin Shop" -> "The Pivo Coin Shop will offer creator gifts, profile themes and eligible digital items."
                        "Redeem Rewards" -> "Redeem options will appear here when reward partners and redemption rules are configured."
                        else -> "This wallet feature is being prepared."
                    },
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) { Text("Got it", color = PivoLilac) }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                    tint = TextPrimary, modifier = Modifier.clickable { onOpenProfile() }.size(22.dp))
                Spacer(Modifier.width(13.dp))
                Text("Pivo Coins", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            Surface(
                color = GoldCoin.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.35f))
            ) {
                Text("PIVO WALLET", color = GoldCoin, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
            }
        }

        Spacer(Modifier.height(18.dp))

        // Main balance card
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF481A78), Color(0xFF201037), Color(0xFF100D19))))
                .border(1.dp, GoldCoin.copy(alpha = 0.55f), RoundedCornerShape(27.dp))
                .padding(19.dp)
        ) {
            Box(
                modifier = Modifier.size(190.dp).align(Alignment.CenterEnd)
                    .background(Brush.radialGradient(listOf(PivoMagenta.copy(alpha = 0.23f), Color.Transparent)), CircleShape)
            )
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(74.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFFE58A), Color(0xFFE99B19))))
                            .border(2.dp, Color(0xFFFFF0B5), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("P", color = Color(0xFF5B2D05), fontSize = 42.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(15.dp))
                    Column {
                        Text("YOUR BALANCE", color = Color(0xFFE8D5A5), fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(formatCount(user.coins), color = Color.White, fontSize = 31.sp,
                                fontWeight = FontWeight.Black)
                            Spacer(Modifier.width(6.dp))
                            Text("P", color = GoldCoin, fontSize = 19.sp, fontWeight = FontWeight.Black)
                        }
                        Text("Pivo Coins", color = Color(0xFFD6C4E7), fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(19.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    WalletAction("Add Coins", Icons.Filled.Add, Modifier.weight(1f)) { infoDialog = "Add Coins" }
                    WalletAction("Send", Icons.AutoMirrored.Filled.Send, Modifier.weight(1f)) { infoDialog = "Send Coins" }
                    WalletAction("Receive", Icons.Outlined.Visibility, Modifier.weight(1f)) { infoDialog = "Receive Coins" }
                    WalletAction("History", Icons.Outlined.History, Modifier.weight(1f)) { infoDialog = "Transaction History" }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("EARN COINS", color = PivoLilac, fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("More ways to earn", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Text("VIEW ALL", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))

        WalletEarnRow("Daily Spin", "Spin the wheel for a random reward", "+15–75", Icons.Outlined.History)
        WalletEarnRow("Publish a post", "Share a moment with your community", "+25", Icons.Outlined.PhotoCamera)
        WalletEarnRow("Upload an eligible Reel", "Share original short videos", "+75", Icons.Filled.Movie)
        WalletEarnRow("Refer & invite", "Invite friends to join Pivo", "Coming soon", Icons.Outlined.AccountCircle)

        Spacer(Modifier.height(15.dp))

        // Daily spin feature, using the existing account-level daily limit and transaction.
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF4B167B), Color(0xFF211039), Color(0xFF15101F))))
                .border(1.dp, PivoLilac.copy(alpha = 0.38f), RoundedCornerShape(25.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("DAILY SPIN", color = GoldCoin, fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Spin & earn coins!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("$spinsLeft of 2 spins left today", color = Color(0xFFD0C1E0), fontSize = 10.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (db == null || spinning || spinsLeft <= 0) return@Button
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
                                        tx.update(userRef, mapOf(
                                            "coins" to FieldValue.increment(wonCoins.toLong()),
                                            "spinDate" to today,
                                            "dailySpinsUsed" to (used + 1)
                                        ))
                                    }.await()
                                    Toast.makeText(context, "Won +$wonCoins PIVO Coins!", Toast.LENGTH_LONG).show()
                                }.onFailure {
                                    Toast.makeText(context, it.localizedMessage ?: "Spin error", Toast.LENGTH_SHORT).show()
                                }
                                spinning = false
                            }
                        },
                        enabled = !spinning && spinsLeft > 0 && db != null,
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(if (spinning) "Spinning…" else if (spinsLeft > 0) "Spin Now  →" else "Come back tomorrow",
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier.size(112.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFFD76B), Color(0xFFB94AFF), Color(0xFF43126B))))
                        .border(3.dp, GoldCoin.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(Modifier.height(17.dp))
        Text("MORE OPTIONS", color = PivoLilac, fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WalletFeatureCard("Coin Shop", "Gifts, boosts & more", Icons.Outlined.Payments,
                Modifier.weight(1f)) { infoDialog = "Coin Shop" }
            WalletFeatureCard("Redeem", "Use coins for rewards", Icons.Outlined.AutoAwesome,
                Modifier.weight(1f)) { infoDialog = "Redeem Rewards" }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun WalletAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = 0.055f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(15.dp))
            .clickable { onClick() }.padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = PivoLilac, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = TextPrimary, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun WalletEarnRow(
    title: String,
    subtitle: String,
    reward: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .clip(RoundedCornerShape(16.dp)).background(CosmicSurface)
            .border(1.dp, PivoLine, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(39.dp).clip(RoundedCornerShape(12.dp))
                .background(PivoViolet.copy(alpha = 0.17f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PivoLilac, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextMuted, fontSize = 9.sp)
        }
        Text(reward, color = GoldCoin, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun WalletFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF341453), Color(0xFF171126))))
            .border(1.dp, PivoLilac.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .clickable { onClick() }.padding(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PivoLilac, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextMuted, fontSize = 9.sp)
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
                showAvatarSheet = false
            }
        )
    }

    val shownList = when (gridTab) {
        0 -> myPosts
        1 -> myPosts.filter { it.isReel || it.isVideo }
        else -> savedPosts
    }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Profile toolbar
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(user.username, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    if (user.isVerified) {
                        Spacer(Modifier.width(5.dp))
                        VerifiedTick(17)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Account options", tint = TextMuted)
                }
                Text("YOUR CREATOR SPACE", color = PivoLilac, fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (user.isAdmin) {
                    Surface(
                        color = PivoViolet.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PivoLilac.copy(alpha = 0.55f)),
                        modifier = Modifier.clickable { onOpenAdmin() }
                    ) {
                        Text("ADMIN", color = PivoLilac, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.Menu, contentDescription = "Settings", tint = TextPrimary)
                }
            }
        }

        // Cover, avatar and identity scroll independently from the post grid.
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(126.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF55228A), Color(0xFF25133D), Color(0xFF11101B))
                        )
                    )
                    .border(1.dp, PivoLilac.copy(alpha = 0.28f), RoundedCornerShape(25.dp))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(PivoMagenta.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(0.85f, 0.15f),
                                radius = 430f
                            )
                        )
                )
                Text(
                    "PIVO",
                    color = Color.White.copy(alpha = 0.10f),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 7.sp,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)
                )
                Text(
                    "CREATE YOUR SPACE",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.align(Alignment.BottomStart).padding(15.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).offset(y = (-35).dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.clickable { showAvatarSheet = true }
                ) {
                    Box(
                        modifier = Modifier.size(98.dp)
                            .border(2.dp, PivoStoryRingGradient, CircleShape)
                            .padding(4.dp).clip(CircleShape).background(CosmicCard),
                        contentAlignment = Alignment.Center
                    ) {
                        PivoRingAvatar(user.username, user.avatarUrl, 86)
                    }
                    Box(
                        modifier = Modifier.size(27.dp).clip(CircleShape)
                            .background(PivoBrandGradient)
                            .border(2.dp, VoidBlack, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Change profile photo",
                            tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier.weight(1f).padding(bottom = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileStat(formatCount(myPosts.size), "Posts")
                    ProfileStat(formatCount(user.followersList.size), "Followers")
                    ProfileStat(formatCount(user.followingList.size), "Following")
                }
            }

            Column(modifier = Modifier.offset(y = (-24).dp)) {
                Text(user.fullName.ifBlank { user.username }, color = Color.White,
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("@${user.username}", color = PivoLilac, fontSize = 11.sp)
                if (user.bio.isNotBlank()) {
                    Spacer(Modifier.height(7.dp))
                    Text(user.bio, color = Color(0xFFE2D9EC), fontSize = 12.sp, lineHeight = 18.sp)
                }
                if (user.website.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Link, contentDescription = null, tint = ElectricBlue,
                            modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(user.website, color = ElectricBlue, fontSize = 11.sp)
                    }
                }

                Spacer(Modifier.height(13.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(13.dp))
                            .background(PivoBrandGradient).clickable { onEditProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Edit Profile", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(13.dp))
                            .background(CosmicCard).border(1.dp, PivoLine, RoundedCornerShape(13.dp))
                            .clickable { onShareProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Share Profile", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // No fake Travel / Work / Life / BTS highlights.
                // Highlight circles should only be rendered from real user-created highlight data.
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR POSTS", color = TextMuted, fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${myPosts.size} shared", color = PivoLilac, fontSize = 10.sp)
                }
                Spacer(Modifier.height(9.dp))
            }
        }

        // Actual profile content tabs; Coins are deliberately not shown on this screen.
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf(
                Icons.Filled.GridOn to "Posts",
                Icons.Filled.Movie to "Reels",
                Icons.Outlined.BookmarkBorder to "Saved"
            ).forEachIndexed { index, pair ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { gridTab = index }) {
                        Icon(pair.first, contentDescription = pair.second,
                            tint = if (gridTab == index) PivoLilac else TextMuted,
                            modifier = Modifier.size(23.dp))
                    }
                    Box(
                        modifier = Modifier.width(66.dp).height(2.dp)
                            .background(if (gridTab == index) PivoLilac else Color.Transparent)
                    )
                }
            }
        }

        if (shownList.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CosmicSurface)
                    .border(1.dp, PivoLine, RoundedCornerShape(22.dp))
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    when (gridTab) {
                        0 -> Icons.Outlined.GridView
                        1 -> Icons.Filled.Movie
                        else -> Icons.Outlined.BookmarkBorder
                    },
                    contentDescription = null,
                    tint = PivoLilac,
                    modifier = Modifier.size(31.dp)
                )
                Spacer(Modifier.height(11.dp))
                Text(
                    when (gridTab) {
                        0 -> "Your first post belongs here"
                        1 -> "Your Reels will appear here"
                        else -> "Nothing saved yet"
                    },
                    color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    when (gridTab) {
                        0 -> "Share a photo or video to start building your profile."
                        1 -> "Create a short video and let people discover your creativity."
                        else -> "Save posts and Reels you want to revisit."
                    },
                    color = TextMuted, fontSize = 11.sp, lineHeight = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(shownList) { post -> PostThumb(post, 125) }
            }
        }
    }
}

@Composable
private fun PremiumMiniTag(label: String, tint: Color) {
    Surface(
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.42f))
    ) {
        Text(label, color = tint, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
    }
}

// ───────────────────────── MESSAGES ─────────────────────────

@Composable
fun MessagesHubScreen(
    currentUser: PivoUser,
    peers: List<PivoUser>,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    var folder by remember { mutableStateOf("Primary") }
    var search by remember { mutableStateOf("") }
    var myNote by remember { mutableStateOf("") }
    var activeThread by remember { mutableStateOf<ChatThread?>(null) }

    if (activeThread != null) {
        PivoChatRoomScreen(
            thread = activeThread!!,
            currentUser = currentUser,
            db = db,
            onBack = { activeThread = null }
        )
        return
    }

    val filteredPeers = peers.filter {
        search.isBlank() || it.username.contains(search, ignoreCase = true) || it.fullName.contains(search, ignoreCase = true)
    }

    fun openChat(peer: PivoUser) {
        val roomId = listOf(currentUser.uid, peer.uid).sorted().joinToString("_")
        activeThread = ChatThread(
            id = roomId,
            title = peer.username,
            subtitle = peer.fullName,
            category = folder,
            avatarUrl = peer.avatarUrl,
            isVerified = peer.isVerified
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Messages", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        PivoSearchField(value = search, onChange = { search = it }, hint = "Search chats")

        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                    PivoRingAvatar(currentUser.username, currentUser.avatarUrl, 50)
                    Text(myNote.ifBlank { "Your note" }, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                }
            }
            items(peers.take(12)) { peer ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp).clickable { openChat(peer) }
                ) {
                    PivoRingAvatar(peer.username, peer.avatarUrl, 50)
                    Text(peer.username, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Compact note composer: intentionally not styled like a second search bar.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CosmicCard.copy(alpha = 0.82f),
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(1.dp, PivoLine)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PivoViolet.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        "NOTE",
                        color = PivoLilac,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = myNote,
                    onValueChange = { myNote = it.take(45) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = TextPrimary,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box {
                            if (myNote.isEmpty()) {
                                Text("What's on your mind?", color = TextMuted, fontSize = 12.sp)
                            }
                            innerTextField()
                        }
                    }
                )
                Text(
                    "${myNote.length}/45",
                    color = TextMuted,
                    fontSize = 9.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Primary", "General", "Requests").forEach { tab ->
                PivoChip(text = tab, selected = folder == tab, onClick = { folder = tab })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        if (filteredPeers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No other users online yet.", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
                items(filteredPeers) { peer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { openChat(peer) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PivoAvatar(peer.username, peer.avatarUrl, 48)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(peer.username, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (peer.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedTick(14)
                                }
                            }
                            Text("Tap to send photo, video or voice note", color = TextMuted, fontSize = 12.sp, maxLines = 1)
                        }
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun PivoChatRoomScreen(
    thread: ChatThread,
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var showGallery by remember { mutableStateOf(false) }
    var sendingMedia by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "Mic permission required for voice message", Toast.LENGTH_SHORT).show()
    }

    DisposableEffect(thread.id) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_chats").document(thread.id).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        messages.clear()
                        messages.addAll(snap.documents.map {
                            ChatMessage(
                                id = it.id,
                                sender = it.getString("sender") ?: "",
                                text = it.getString("text") ?: "",
                                mediaUrl = it.getString("mediaUrl") ?: "",
                                mediaType = it.getString("mediaType") ?: "text",
                                liked = it.getBoolean("liked") ?: false
                            )
                        })
                    }
                }
            onDispose { reg.remove() }
        }
    }

    if (showGallery) {
        PivoGalleryPickerSheet(
            onDismiss = { showGallery = false },
            onPick = { uri, isVid ->
                sendingMedia = true
                scope.launch {
                    val url = uploadToCloudinary(context, uri, "pivo_chat")
                    if (url.startsWith("http")) {
                        db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to "",
                                "mediaUrl" to url,
                                "mediaType" to if (isVid) "video" else "image",
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                        Toast.makeText(context, "Media sent", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Media upload failed", Toast.LENGTH_SHORT).show()
                    }
                    sendingMedia = false
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            PivoAvatar(thread.title, thread.avatarUrl, 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (thread.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedTick(14)
                    }
                }
                if (thread.subtitle.isNotBlank()) Text(thread.subtitle, color = TextMuted, fontSize = 11.sp)
            }
            if (sendingMedia) {
                Spacer(modifier = Modifier.width(10.dp))
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ElectricBlue, strokeWidth = 2.dp)
            }
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                val mine = msg.sender == currentUser.username
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (mine) PivoBubbleGradient else Brush.linearGradient(listOf(CosmicCard, CosmicCard)))
                            .clickable {
                                db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.document(msg.id)
                                    ?.update("liked", !msg.liked)
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        if (msg.mediaUrl.startsWith("http")) {
                            if (msg.mediaType == "audio") {
                                var playing by remember { mutableStateOf(false) }
                                val mp = remember { MediaPlayer() }
                                DisposableEffect(msg.mediaUrl) { onDispose { runCatching { mp.release() } } }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        if (playing) { runCatching { mp.pause() }; playing = false }
                                        else runCatching {
                                            mp.reset(); mp.setDataSource(msg.mediaUrl); mp.prepareAsync()
                                            mp.setOnPreparedListener { it.start(); playing = true }
                                            mp.setOnCompletionListener { playing = false }
                                        }
                                    }) {
                                        Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                    }
                                    Text(if (playing) "Playing Voice..." else "Voice Message", color = Color.White, fontSize = 13.sp)
                                }
                            } else {
                                AsyncImage(
                                    model = msg.mediaUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(190.dp).clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                        if (msg.text.isNotBlank()) {
                            Text(msg.text, color = Color.White, fontSize = 14.sp)
                        }
                        if (msg.liked) Text("♥", color = PivoMagenta, fontSize = 12.sp)
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CosmicCard.copy(alpha = 0.94f))
                .border(1.dp, PivoLine, RoundedCornerShape(20.dp))
                .padding(horizontal = 5.dp, vertical = 4.dp)
        ) {
            // Photo / video picker stays visible whether or not text has been typed.
            IconButton(onClick = { showGallery = true }) {
                Icon(
                    Icons.Filled.PhotoLibrary,
                    contentDescription = "Attach photo or video",
                    tint = PivoLilac
                )
            }

            StickerCapableMessageInput(
                text = draft,
                onTextChange = { draft = it },
                onKeyboardStickerCommitted = {},
                modifier = Modifier.weight(1f)
            )

            // Voice control also stays visible while the user is typing.
            IconButton(
                onClick = {
                    if (!isRecording) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            return@IconButton
                        }
                        val f = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
                        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            MediaRecorder(context)
                        } else {
                            @Suppress("DEPRECATION")
                            MediaRecorder()
                        }
                        runCatching {
                            r.setAudioSource(MediaRecorder.AudioSource.MIC)
                            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                            r.setOutputFile(f.absolutePath)
                            r.prepare()
                            r.start()
                            recorder = r
                            audioFile = f
                            isRecording = true
                            Toast.makeText(
                                context,
                                "Recording voice... tap Stop to send",
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure {
                            Toast.makeText(
                                context,
                                it.localizedMessage ?: "Mic error",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        runCatching { recorder?.stop(); recorder?.release() }
                        recorder = null
                        isRecording = false
                        audioFile?.let { f ->
                            sendingMedia = true
                            scope.launch {
                                val url = uploadToCloudinary(context, Uri.fromFile(f), "pivo_voice")
                                if (url.startsWith("http")) {
                                    db?.collection("pivo_chats")
                                        ?.document(thread.id)
                                        ?.collection("messages")
                                        ?.add(
                                            mapOf(
                                                "sender" to currentUser.username,
                                                "text" to "",
                                                "mediaUrl" to url,
                                                "mediaType" to "audio",
                                                "liked" to false,
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                        )
                                    Toast.makeText(
                                        context,
                                        "Voice message sent",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Voice upload failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                sendingMedia = false
                            }
                        }
                    }
                }
            ) {
                Icon(
                    if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (isRecording) "Stop recording and send" else "Record voice message",
                    tint = if (isRecording) PivoMagenta else PivoLilac
                )
            }

            // Send is enabled only when there is text; it never replaces Photo or Voice.
            IconButton(
                enabled = draft.isNotBlank(),
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotEmpty()) {
                        draft = ""
                        db?.collection("pivo_chats")
                            ?.document(thread.id)
                            ?.collection("messages")
                            ?.add(
                                mapOf(
                                    "sender" to currentUser.username,
                                    "text" to clean,
                                    "mediaUrl" to "",
                                    "mediaType" to "text",
                                    "liked" to false,
                                    "timestamp" to System.currentTimeMillis()
                                )
                            )
                    }
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = if (draft.isNotBlank()) PivoLilac else TextMuted.copy(alpha = 0.45f)
                )
            }
        }
    }
}

// ───────────────────────── LIVE ─────────────────────────

@Composable
fun PivoLiveStreamScreen(currentUser: PivoUser, onClose: () -> Unit) {
    var liveComment by remember { mutableStateOf("") }
    val liveChat = remember {
        mutableStateListOf(
            "system" to "Live session started on PIVO",
            currentUser.username to "Welcome to my live stream!"
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2A0D4D), VoidBlack)))
            .statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PivoMagenta).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text("LIVE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                    Surface(color = VoidBlack.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("1", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("@${currentUser.username}", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "End Live", tint = Color.White)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liveChat) { (u, msg) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PivoAvatar(u, "", 30)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(u, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(msg, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = liveComment,
                        onValueChange = { liveComment = it },
                        placeholder = { Text("Add a comment...", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (liveComment.isNotBlank()) {
                            liveChat.add(currentUser.username to liveComment.trim())
                            liveComment = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PivoLilac)
                    }
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color.White, modifier = Modifier.padding(end = 6.dp))
                }
            }
        }
    }
}

// ───────────────────────── BROADCAST ─────────────────────────

@Composable
fun PivoBroadcastChannelScreen(currentUser: PivoUser, onBack: () -> Unit) {
    var selectedPoll by remember { mutableStateOf<String?>(null) }
    var noticeText by remember { mutableStateOf("") }
    val notices = remember { mutableStateListOf("Welcome to Pivo Creators Broadcast Channel!") }
    val options = listOf("Reels & Coins", "Private Chats", "Explore & Search")
    val votes = remember { mutableStateMapOf("Reels & Coins" to 0, "Private Chats" to 0, "Explore & Search" to 0) }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            PivoLogoMark(sizeDp = 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("Pivo Creators", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Broadcast Channel", color = TextMuted, fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notices) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PivoBubbleGradient)
                        .padding(14.dp)
                ) {
                    Text(item, color = Color.White, fontSize = 13.sp)
                }
            }
            item {
                val total = votes.values.sum()
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicCard).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Poll", color = TextPrimary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text("Which feature do you use most?", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    options.forEach { opt ->
                        val count = votes[opt] ?: 0
                        val frac = if (total == 0) 0f else count.toFloat() / total.toFloat()
                        val picked = selectedPoll == opt
                        Column(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val prev = selectedPoll
                                if (prev != null) votes[prev] = ((votes[prev] ?: 1) - 1).coerceAtLeast(0)
                                if (prev == opt) {
                                    selectedPoll = null
                                } else {
                                    votes[opt] = (votes[opt] ?: 0) + 1
                                    selectedPoll = opt
                                }
                            }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(opt, color = if (picked) PivoLilac else TextPrimary, fontSize = 13.sp, fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal)
                                Text("${(frac * 100).toInt()}%", color = TextMuted, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(CosmicSurface)) {
                                if (frac > 0f) {
                                    Box(modifier = Modifier.fillMaxWidth(frac).height(5.dp).clip(CircleShape).background(PivoBrandGradient))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = noticeText,
                onValueChange = { noticeText = it },
                placeholder = { Text("Post channel announcement...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (noticeText.isNotBlank()) {
                    notices.add("${currentUser.username}: ${noticeText.trim()}")
                    noticeText = ""
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PivoLilac)
            }
        }
    }
}

// ───────────────────────── SETTINGS ─────────────────────────

@Composable
fun PivoSettingsScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    currentVersionCode: Int,
    releaseInfo: AppReleaseInfo?,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var privateAccount by remember { mutableStateOf(user.isPrivate) }
    var dataSaver by remember { mutableStateOf(false) }
    var verifyNote by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }

    fun soon(label: String) {
        Toast.makeText(context, "$label settings coming soon", Toast.LENGTH_SHORT).show()
    }

    val settingItems = listOf(
        SettingItem("Account", Icons.Outlined.AccountCircle, onClick = { soon("Account") }),
        SettingItem(
            "Privacy", Icons.Outlined.Lock,
            trailing = if (privateAccount) "Private" else "Public",
            switchValue = privateAccount,
            onSwitch = {
                privateAccount = it
                db?.collection("pivo_users")?.document(user.uid)?.update("isPrivate", it)
            }
        ),
        SettingItem("Notifications", Icons.Outlined.Notifications, onClick = { soon("Notification") }),
        SettingItem("Messages & calls", Icons.Outlined.ChatBubbleOutline, onClick = { soon("Messages") }),
        SettingItem("Creator tools", Icons.Outlined.AutoAwesome, onClick = onOpenWallet),
        SettingItem("Business", Icons.Outlined.Business, onClick = { soon("Business") }),
        SettingItem("Payments & monetization", Icons.Outlined.Payments, onClick = onOpenWallet),
        SettingItem("Your activity", Icons.Outlined.History, onClick = { soon("Activity") }),
        SettingItem(
            "Content preferences", Icons.Outlined.Tune,
            trailing = "Data Saver",
            switchValue = dataSaver,
            onSwitch = { dataSaver = it }
        ),
        SettingItem("Security", Icons.Outlined.Security, onClick = { soon("Security") }),
        SettingItem("Accessibility", Icons.Outlined.Accessibility, onClick = { soon("Accessibility") }),
        SettingItem("Language", Icons.Outlined.Language, onClick = { soon("Language") }),
        SettingItem("Theme", Icons.Outlined.DarkMode, trailing = "Dark")
    )
    val shownItems = settingItems.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("Settings", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(48.dp))
        }

        PivoSearchField(value = query, onChange = { query = it }, hint = "Search settings")

        if (user.isAdmin) {
            PivoGradientButton(text = "Open Admin Control Panel", modifier = Modifier.fillMaxWidth(), onClick = onOpenAdmin)
        }

        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicSurface.copy(alpha = 0.7f))) {
            shownItems.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { item.onClick() }.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(item.icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(item.title, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    if (item.switchValue != null) {
                        Switch(checked = item.switchValue, onCheckedChange = item.onSwitch)
                    } else {
                        if (item.trailing.isNotBlank()) {
                            Text(item.trailing, color = PivoLilac, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                    }
                }
            }
        }

        if (!user.isVerified) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicCard).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Request Blue Tick Verification", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = verifyNote,
                    onValueChange = { verifyNote = it },
                    placeholder = { Text("Why should your account get verified?", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                PivoGradientButton(
                    text = "Apply for Blue Tick",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (db != null) {
                            scope.launch {
                                db.collection("verification_requests").add(
                                    mapOf(
                                        "uid" to user.uid,
                                        "username" to user.username,
                                        "note" to verifyNote.trim(),
                                        "status" to "pending",
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                ).await()
                                verifyNote = ""
                                Toast.makeText(context, "Verification request submitted", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        TextButton(onClick = {
            val url = releaseInfo?.apkUrl ?: ""
            if (url.startsWith("http")) {
                downloadAndInstallApk(context, url, "pivo_update_${releaseInfo?.latestVersionCode ?: currentVersionCode}.apk")
            } else {
                Toast.makeText(context, "Version $currentVersionCode • No new APK URL configured", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("In-App Update (v$currentVersionCode)", color = ElectricBlue, fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = onOpenWallet) {
            Text("Pivo Coins & Spin (${user.coins} Coins)", color = GoldCoin, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onSignOut) {
            Text("Log Out", color = PivoMagenta, fontWeight = FontWeight.Bold)
        }
    }
}

// ───────────────────────── GALLERY / INPUT ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoGalleryPickerSheet(
    onDismiss: () -> Unit,
    onPick: (Uri, Boolean) -> Unit
) {
    val context = LocalContext.current
    var itemsList by remember { mutableStateOf<List<LocalGalleryMedia>>(emptyList()) }
    var selected by remember { mutableStateOf<LocalGalleryMedia?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val loaded = loadGalleryItems(context)
        itemsList = loaded
        if (loaded.isNotEmpty()) selected = loaded.first()
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        launcher.launch(perms)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = VoidBlack) {
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
                Text("Gallery", color = TextPrimary, fontWeight = FontWeight.Bold)
                TextButton(
                    enabled = selected != null,
                    onClick = {
                        selected?.let { onPick(it.uri, it.isVideo) }
                        onDismiss()
                    }
                ) { Text("Select", color = PivoLilac, fontWeight = FontWeight.Bold) }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(itemsList) { item ->
                    val isSel = selected?.uri == item.uri
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selected = item }
                            .border(if (isSel) 2.5.dp else 0.dp, if (isSel) PivoLilac else Color.Transparent, RoundedCornerShape(6.dp))
                    ) {
                        AsyncImage(model = item.uri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        if (item.isVideo) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickerCapableMessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER") onKeyboardStickerCommitted: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            EditText(ctx).apply {
                hint = "Message..."
                setHintTextColor(android.graphics.Color.GRAY)
                setTextColor(android.graphics.Color.WHITE)
                textSize = 14f
                setPadding(40, 24, 40, 24)
                setBackgroundColor(android.graphics.Color.parseColor("#1A162C"))
                doAfterTextChanged { ed ->
                    val cur = ed?.toString() ?: ""
                    if (cur != text) onTextChange(cur)
                }
            }
        },
        update = { edit ->
            if (edit.text.toString() != text) {
                edit.setText(text)
                edit.setSelection(text.length)
            }
        },
        modifier = modifier.clip(RoundedCornerShape(26.dp))
    )
}

// ───────────────────────── UPDATE / MEDIA / UPLOAD ─────────────────────────

private fun downloadAndInstallApk(context: Context, apkUrl: String, fileName: String) {
    runCatching {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("PIVO Update")
            .setDescription("Downloading PIVO APK...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

        val downloadId = dm.enqueue(request)
        Toast.makeText(context, "Downloading update...", Toast.LENGTH_SHORT).show()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                if (id == downloadId) {
                    runCatching { context.unregisterReceiver(this) }
                    val apkFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
                    if (apkFile.exists()) {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(installIntent)
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
    }.onFailure {
        Toast.makeText(context, it.localizedMessage ?: "Update failed", Toast.LENGTH_LONG).show()
    }
}

fun loadGalleryItems(context: Context): List<LocalGalleryMedia> {
    val list = mutableListOf<LocalGalleryMedia>()
    val collection = MediaStore.Files.getContentUri("external")
    val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Video.Media.DURATION
    )
    val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
    val args = arrayOf(
        MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
        MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
    )
    runCatching {
        context.contentResolver.query(collection, projection, selection, args, "${MediaStore.Files.FileColumns.DATE_ADDED} DESC")?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val typeCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val durCol = c.getColumnIndex(MediaStore.Video.Media.DURATION)
            var count = 0
            while (c.moveToNext() && count < 150) {
                val id = c.getLong(idCol)
                val isVid = c.getInt(typeCol) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val uri = if (isVid) {
                    ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                } else {
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                }
                val dur = if (isVid && durCol >= 0) c.getLong(durCol) else 0L
                list.add(LocalGalleryMedia(uri, isVid, dur))
                count++
            }
        }
    }
    return list
}

suspend fun uploadToCloudinary(context: Context, uri: Uri, folder: String): String = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext ""
        val boundary = "----PivoBoundary${UUID.randomUUID()}"
        val url = URL("https://api.cloudinary.com/v1_1/dplj9h9e6/auto/upload")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        DataOutputStream(conn.outputStream).use { out ->
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\npivo_unsigned\r\n")
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"folder\"\r\n\r\n$folder\r\n")
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"pivo_${System.currentTimeMillis()}\"\r\nContent-Type: application/octet-stream\r\n\r\n")
            out.write(bytes)
            out.writeBytes("\r\n--$boundary--\r\n")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        JSONObject(body).optString("secure_url", "")
    }.getOrDefault("")
}
