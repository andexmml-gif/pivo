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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle


// ───────────────────────── UI KIT: ART / GLASS / EMPTY STATES ─────────────────────────

data class ArtPalette(
    val sky1: Color,
    val sky2: Color,
    val sky3: Color,
    val sun: Color,
    val far: Color,
    val near: Color
)

val PivoArtPalettes = listOf(
    ArtPalette(Color(0xFF2B1055), Color(0xFFD4457A), Color(0xFFFF9A5A), Color(0xFFFFE29A), Color(0xFF6B2D7A), Color(0xFF1B0B2E)),
    ArtPalette(Color(0xFF031A2E), Color(0xFF0E7C86), Color(0xFF7CF2C0), Color(0xFFE6FFF5), Color(0xFF0B4F5C), Color(0xFF04202B)),
    ArtPalette(Color(0xFF14002E), Color(0xFF7B2FF7), Color(0xFFFF2E93), Color(0xFFFFD1F0), Color(0xFF4A1A8C), Color(0xFF0A0220)),
    ArtPalette(Color(0xFF021B3A), Color(0xFF1565C0), Color(0xFF4FC3F7), Color(0xFFE1F5FE), Color(0xFF0D3C73), Color(0xFF021226)),
    ArtPalette(Color(0xFF0B2B1A), Color(0xFF2E7D4F), Color(0xFFC6F68D), Color(0xFFF7FFD1), Color(0xFF1B5E3A), Color(0xFF07170F)),
    ArtPalette(Color(0xFF1A1040), Color(0xFF5B4BDB), Color(0xFFB69CFF), Color(0xFFFFFFFF), Color(0xFF332A8F), Color(0xFF0C0828))
)

val PivoMoodNames = listOf("Sunset", "Aurora", "Neon", "Ocean", "Forest", "Dusk")

@Composable
fun PivoArt(seed: Int, modifier: Modifier = Modifier) {
    val p = PivoArtPalettes[Math.floorMod(seed, PivoArtPalettes.size)]
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(brush = Brush.verticalGradient(listOf(p.sky1, p.sky2, p.sky3)))
        val rng = Random(seed * 31 + 7)
        repeat(26) {
            drawCircle(
                color = Color.White.copy(alpha = 0.2f + rng.nextFloat() * 0.5f),
                radius = 1f + rng.nextFloat() * 2.2f,
                center = Offset(w * rng.nextFloat(), h * 0.5f * rng.nextFloat())
            )
        }
        val sunCenter = Offset(w * (0.30f + 0.4f * rng.nextFloat()), h * 0.46f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.sun.copy(alpha = 0.85f), Color.Transparent),
                center = sunCenter,
                radius = w * 0.5f
            ),
            radius = w * 0.5f,
            center = sunCenter
        )
        drawCircle(color = p.sun, radius = w * 0.09f, center = sunCenter)

        fun ridge(baseY: Float, amp: Float, color: Color, steps: Int) {
            val path = Path()
            path.moveTo(0f, h)
            path.lineTo(0f, baseY)
            for (i in 1..steps) {
                val x = w * i / steps
                val y = baseY - amp * rng.nextFloat()
                path.lineTo(x, y)
            }
            path.lineTo(w, h)
            path.close()
            drawPath(path = path, color = color)
        }
        ridge(h * 0.70f, h * 0.18f, p.far, 7)
        ridge(h * 0.82f, h * 0.14f, p.near, 9)
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, corner: Int = 22, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(corner.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.03f))))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), PivoViolet.copy(alpha = 0.25f), Color.White.copy(alpha = 0.06f))),
                shape
            )
    ) { content() }
}

@Composable
fun PivoSectionTitle(title: String, subtitle: String = "") {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        if (subtitle.isNotBlank()) Text(subtitle, color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun PivoWelcomeSection(
    user: PivoUser,
    creators: List<PivoUser>,
    onCreate: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenProfile: (PivoUser) -> Unit,
    onToggleFollow: (PivoUser) -> Unit
) {
    val quests = listOf(
        Triple("📸", "First Post", "+25 Coins"),
        Triple("🎬", "Upload a Reel", "+75 Coins"),
        Triple("🎡", "Daily Spin", "2 spins / day")
    )
    Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(230.dp).clip(RoundedCornerShape(28.dp))
        ) {
            PivoArt(seed = 0, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.88f))))
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("Welcome, @${user.username}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text("Share your first moment and earn PIVO Coins.", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                PivoGradientButton(text = "Create your first post", modifier = Modifier.fillMaxWidth(0.78f), onClick = onCreate)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PivoSectionTitle("Get started", "Earn PIVO Coins with every move")
            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quests.size) { i ->
                    val q = quests[i]
                    GlassCard(modifier = Modifier.width(150.dp).clickable { if (i == 2) onOpenWallet() else onCreate() }) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(q.first, fontSize = 28.sp)
                            Text(q.second, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(q.third, color = GoldCoin, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PivoSectionTitle("Pivo Moods", "Get inspired. Tap to start creating")
            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PivoMoodNames.size) { i ->
                    Box(
                        modifier = Modifier.width(140.dp).height(190.dp).clip(RoundedCornerShape(22.dp)).clickable { onCreate() }
                    ) {
                        PivoArt(seed = i, modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.6f))))
                        )
                        Text(
                            PivoMoodNames[i],
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                        )
                    }
                }
            }
        }

        if (creators.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PivoSectionTitle("Discover creators", "Follow people you like")
                LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(creators) { u ->
                        val following = user.followingList.contains(u.uid)
                        GlassCard(modifier = Modifier.width(140.dp).clickable { onOpenProfile(u) }) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PivoRingAvatar(u.username, u.avatarUrl, 52)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    if (u.isVerified) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        VerifiedTick(13)
                                    }
                                }
                                Text(u.fullName, color = TextMuted, fontSize = 11.sp, maxLines = 1)
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (following) Brush.linearGradient(listOf(CosmicCard, CosmicCard)) else PivoBrandGradient)
                                        .clickable { onToggleFollow(u) }
                                        .padding(horizontal = 18.dp, vertical = 7.dp)
                                ) {
                                    Text(if (following) "Following" else "Follow", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun PivoMoodTile(index: Int, heightDp: Int, onPick: (String) -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(heightDp.dp).clip(RoundedCornerShape(20.dp))
            .clickable { onPick(PivoMoodNames[index].lowercase()) }
    ) {
        PivoArt(seed = index, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.65f))))
        )
        Text(
            "#${PivoMoodNames[index].lowercase()}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
        )
    }
}

@Composable
fun PivoDiscoverMoods(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val tags = listOf("sunset", "mountains", "pivo", "reels", "travel", "music", "neon", "ocean")
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Trending hashtags", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tags) { t ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CosmicCard)
                        .border(1.dp, PivoLine, CircleShape)
                        .clickable { onPick(t) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("#$t", color = PivoLilac, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
        Text("Discover by mood", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PivoMoodTile(0, 210, onPick)
                PivoMoodTile(2, 150, onPick)
                PivoMoodTile(4, 180, onPick)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PivoMoodTile(1, 150, onPick)
                PivoMoodTile(3, 210, onPick)
                PivoMoodTile(5, 160, onPick)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun PivoMasonry(posts: List<PivoPost>, modifier: Modifier = Modifier) {
    val left = posts.filterIndexed { i, _ -> i % 2 == 0 }
    val right = posts.filterIndexed { i, _ -> i % 2 == 1 }
    val hl = listOf(210, 140, 170)
    val hr = listOf(140, 210, 150)
    Row(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            left.forEachIndexed { i, p -> PostThumb(p, hl[i % 3]) }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            right.forEachIndexed { i, p -> PostThumb(p, hr[i % 3]) }
        }
    }
}

@Composable
fun PivoEmptyState(
    seed: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        PivoArt(seed = seed, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(VoidBlack.copy(alpha = 0.55f)))
        GlassCard(modifier = Modifier.align(Alignment.Center).padding(28.dp), corner = 28) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(PivoBrandGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, textAlign = TextAlign.Center)
                Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(4.dp))
                PivoGradientButton(text = buttonText, modifier = Modifier.fillMaxWidth(), onClick = onClick)
            }
        }
    }
}

@Composable
fun PivoMiniEmpty(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp), corner = 26) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(PivoBrandGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Text(title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, textAlign = TextAlign.Center)
            Text(subtitle, color = TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            PivoGradientButton(text = buttonText, modifier = Modifier.fillMaxWidth(), onClick = onClick)
        }
    }
}

@Composable
fun PivoInviteCard() {
    val context = LocalContext.current
    PivoMiniEmpty(
        icon = Icons.AutoMirrored.Filled.Send,
        title = "No chats yet",
        subtitle = "Invite friends to Pivo and start your first conversation.",
        buttonText = "Invite friends",
        onClick = {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Join me on PIVO, the next-gen social platform! 🚀")
            }
            context.startActivity(Intent.createChooser(intent, "Invite via"))
        }
    )
}
