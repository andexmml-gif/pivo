package com.pivo.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.common.util.concurrent.ListenableFuture
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// --- Cloudinary Credentials ---
const val CLOUDINARY_CLOUD_NAME = "ucynvovvt"
const val CLOUDINARY_UPLOAD_PRESET = "pivo_preset"

// --- Official Owner Badge Helper ---
val OFFICIAL_VERIFIED_USERS = setOf("pivo.official", "pivo.app", "pivo.designer", "shashikantmorya")
fun isOfficialUser(username: String): Boolean = username.trim().lowercase() in OFFICIAL_VERIFIED_USERS

// --- VoidBlack + NeonPurple Cosmic Theme Colors ---
val VoidBlack = Color(0xFF06060C)
val SurfaceDark = Color(0xFF10101C)
val CardDark = Color(0xFF171728)
val CardBorder = Color(0xFF282842)
val NeonPurple = Color(0xFF9D4EDD)
val ElectricViolet = Color(0xFF7B2CBF)
val CyberPink = Color(0xFFFF2A85)
val CyberCyan = Color(0xFF00F5D4)
val GoldCoin = Color(0xFFFFD166)
val TextPrimary = Color(0xFFF8F9FA)
val TextSecondary = Color(0xFF9CA3AF)

// --- Anti-Spam Cooldowns ---
const val SPIN_COOLDOWN_MS = 24L * 60L * 60L * 1000L
const val POST_COOLDOWN_MS = 45L * 1000L
const val STORY_COOLDOWN_MS = 30L * 1000L

// --- Data Models ---
data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val photoData: String = "",
    val bio: String = "",
    val website: String = "",
    val gender: String = "Prefer not to say",
    val category: String = "Creator",
    val isPrivate: Boolean = false,
    val isOfficialBadge: Boolean = false,
    val coins: Int = 50,
    val lastSpinTime: Long = 0L,
    val lastPostTime: Long = 0L,
    val lastStoryTime: Long = 0L,
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList()
)

data class StoryItem(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val username: String = "",
    val imageData: String = "",
    val caption: String = "",
    val viewsCount: Int = 0,
    val isOfficial: Boolean = false,
    val timestamp: Long = 0L
)

data class PostItem(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val username: String = "",
    val authorPhoto: String = "",
    val isOfficial: Boolean = false,
    val imageData: String = "",
    val caption: String = "",
    val location: String = "",
    val likes: List<String> = emptyList(),
    val commentsCount: Int = 0,
    val timestamp: Long = 0L
)

data class CommentItem(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class LiveStreamItem(
    val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostUsername: String = "",
    val hostPhoto: String = "",
    val isOfficial: Boolean = false,
    val title: String = "",
    val viewersCount: Int = 1,
    val isLive: Boolean = true,
    val timestamp: Long = 0L
)

data class LiveMessageItem(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val isOfficial: Boolean = false,
    val text: String = "",
    val timestamp: Long = 0L
)

data class ChatMessageItem(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class StarParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = NeonPurple,
                    secondary = CyberPink,
                    background = VoidBlack,
                    surface = SurfaceDark,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                PivoAppMain(onOpenSettings = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", packageName, null)
                    }
                    startActivity(intent)
                })
            }
        }
    }
}

fun getFilterColorMatrix(filterName: String): ColorMatrix? {
    return when (filterName) {
        "Cyber Neon" -> ColorMatrix(floatArrayOf(1.3f, 0f, 0.2f, 0f, 15f, 0f, 1.1f, 0.3f, 0f, 10f, 0.2f, 0.1f, 1.5f, 0f, 35f, 0f, 0f, 0f, 1f, 0f))
        "Golden Hour" -> ColorMatrix(floatArrayOf(1.35f, 0.1f, 0f, 0f, 25f, 0.05f, 1.15f, 0f, 0f, 12f, 0f, 0f, 0.85f, 0f, -10f, 0f, 0f, 0f, 1f, 0f))
        "Noir B&W" -> ColorMatrix().apply { setSaturation(0f) }
        "Cosmic Pink" -> ColorMatrix(floatArrayOf(1.4f, 0.1f, 0.2f, 0f, 20f, 0f, 0.9f, 0.1f, 0f, 0f, 0.2f, 0.1f, 1.3f, 0f, 25f, 0f, 0f, 0f, 1f, 0f))
        "Teal & Orange" -> ColorMatrix(floatArrayOf(1.25f, 0.1f, -0.1f, 0f, 15f, 0f, 1.1f, 0.1f, 0f, 5f, -0.1f, 0.2f, 1.35f, 0f, 20f, 0f, 0f, 0f, 1f, 0f))
        else -> null
    }
}

suspend fun processAndUploadImageToCloudinary(
    context: Context,
    uri: Uri,
    filterName: String = "Original",
    maxDimension: Int = 720,
    quality: Int = 78
): String = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext ""
        val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext ""
        inputStream.close()

        val ratio = minOf(maxDimension.toFloat() / originalBitmap.width, maxDimension.toFloat() / originalBitmap.height, 1f)
        val newW = (originalBitmap.width * ratio).toInt().coerceAtLeast(1)
        val newH = (originalBitmap.height * ratio).toInt().coerceAtLeast(1)
        val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newW, newH, true)

        val finalBitmap = Bitmap.createBitmap(newW, newH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(finalBitmap)
        val paint = Paint()
        getFilterColorMatrix(filterName)?.let { paint.colorFilter = ColorMatrixColorFilter(it) }
        canvas.drawBitmap(scaledBitmap, 0f, 0f, paint)

        val out = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        val jpegBytes = out.toByteArray()

        try {
            val boundary = "----PivoBoundary${System.currentTimeMillis()}"
            val url = URL("https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

            conn.outputStream.use { os ->
                os.write("--$boundary\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\n$CLOUDINARY_UPLOAD_PRESET\r\n".toByteArray())
                os.write("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"pivo_${System.currentTimeMillis()}.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n".toByteArray())
                os.write(jpegBytes)
                os.write("\r\n--$boundary--\r\n".toByteArray())
            }

            if (conn.responseCode in 200..299) {
                val responseText = conn.inputStream.bufferedReader().readText()
                val secureUrl = JSONObject(responseText).optString("secure_url", "")
                if (secureUrl.isNotEmpty()) return@withContext secureUrl
            }
        } catch (_: Exception) { }

        val thumbBitmap = Bitmap.createScaledBitmap(finalBitmap, (newW * 0.55f).toInt().coerceAtLeast(1), (newH * 0.55f).toInt().coerceAtLeast(1), true)
        val fallbackOut = ByteArrayOutputStream()
        thumbBitmap.compress(Bitmap.CompressFormat.JPEG, 55, fallbackOut)
        Base64.encodeToString(fallbackOut.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        ""
    }
}

fun saveUserProfileToFirestore(db: FirebaseFirestore, profile: UserProfile, onComplete: () -> Unit = {}) {
    val data = hashMapOf(
        "uid" to profile.uid,
        "name" to profile.name,
        "username" to profile.username,
        "email" to profile.email,
        "photoData" to profile.photoData,
        "bio" to profile.bio,
        "website" to profile.website,
        "gender" to profile.gender,
        "category" to profile.category,
        "isPrivate" to profile.isPrivate,
        "isOfficialBadge" to isOfficialUser(profile.username),
        "coins" to profile.coins,
        "lastSpinTime" to profile.lastSpinTime,
        "lastPostTime" to profile.lastPostTime,
        "lastStoryTime" to profile.lastStoryTime,
        "followers" to profile.followers,
        "following" to profile.following
    )
    db.collection("users").document(profile.uid).set(data, SetOptions.merge()).addOnCompleteListener { onComplete() }
}

@Composable
fun PivoAvatar(imageData: String, fallbackText: String, size: Int = 44, borderBrush: Brush? = null) {
    val modifier = Modifier.size(size.dp).clip(CircleShape)
        .then(if (borderBrush != null) Modifier.border(2.dp, borderBrush, CircleShape) else Modifier)

    if (imageData.startsWith("http")) {
        AsyncImage(model = imageData, contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = modifier)
    } else if (imageData.isNotBlank()) {
        val bitmap = remember(imageData) {
            try {
                val bytes = Base64.decode(imageData, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) { null }
        }
        if (bitmap != null) {
            androidx.compose.foundation.Image(bitmap = bitmap, contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = modifier)
        } else {
            Box(modifier = modifier.background(CardDark), contentAlignment = Alignment.Center) {
                Text(fallbackText.take(1).uppercase(), color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Box(modifier = modifier.background(CardDark), contentAlignment = Alignment.Center) {
            Text(fallbackText.take(1).uppercase(), color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OfficialVerifiedBadge(modifier: Modifier = Modifier, size: Int = 16) {
    val infiniteTransition = rememberInfiniteTransition(label = "badge_shimmer")
    val shimmer by infiniteTransition.animateFloat(0.85f, 1.0f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "shimmer")
    Canvas(modifier = modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.48f
        val innerR = w * 0.36f
        val sealPath = Path()
        for (i in 0 until 24) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 360.0 / 24) - 90.0)
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) sealPath.moveTo(px, py) else sealPath.lineTo(px, py)
        }
        sealPath.close()
        drawPath(sealPath, Brush.linearGradient(listOf(Color(0xFF0095F6).copy(alpha = shimmer), Color(0xFF00D4FF))))
        val tickPath = Path().apply {
            moveTo(w * 0.30f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.66f)
            lineTo(w * 0.72f, h * 0.36f)
        }
        drawPath(tickPath, Color.White, style = Stroke(width = w * 0.12f))
    }
}

@Composable
fun PivoBrandLogo(modifier: Modifier = Modifier, size: Int = 64, showOrbit: Boolean = true) {
    val infiniteTransition = rememberInfiniteTransition(label = "pivo_logo_anim")
    val orbitAngle by infiniteTransition.animateFloat(0f, 360f, infiniteRepeatable(tween(5500, easing = LinearEasing), RepeatMode.Restart), label = "orbit")
    val pulseScale by infiniteTransition.animateFloat(0.96f, 1.04f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val lensGlow by infiniteTransition.animateFloat(0.55f, 1.0f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")

    Canvas(modifier = modifier.size(size.dp).scale(if (showOrbit) pulseScale else 1f)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        if (showOrbit) {
            drawCircle(
                brush = Brush.radialGradient(listOf(NeonPurple.copy(alpha = 0.35f * lensGlow), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
                radius = w * 0.52f, center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.sweepGradient(listOf(NeonPurple, CyberPink, CyberCyan, NeonPurple)),
                radius = w * 0.45f, center = Offset(cx, cy), style = Stroke(width = w * 0.045f)
            )
            val rad = Math.toRadians(orbitAngle.toDouble())
            drawCircle(CyberCyan, radius = w * 0.055f, center = Offset(cx + (w * 0.45f * cos(rad)).toFloat(), cy + (w * 0.45f * sin(rad)).toFloat()))
        }

        val scaleFactor = if (showOrbit) 0.72f else 0.92f
        val left = cx - (w * 0.24f * scaleFactor)
        val top = cy - (h * 0.34f * scaleFactor)
        val stemW = w * 0.16f * scaleFactor
        val totalH = h * 0.68f * scaleFactor

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(CyberCyan, NeonPurple, CyberPink)),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(stemW, totalH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(stemW / 2f, stemW / 2f)
        )

        val bowlCx = left + stemW + (w * 0.13f * scaleFactor)
        val bowlCy = top + (h * 0.21f * scaleFactor)
        val bowlR = w * 0.21f * scaleFactor

        drawCircle(Brush.linearGradient(listOf(CyberPink, NeonPurple)), radius = bowlR, center = Offset(bowlCx, bowlCy), style = Stroke(width = stemW * 0.88f))
        drawCircle(CyberCyan.copy(alpha = lensGlow), radius = bowlR * 0.42f, center = Offset(bowlCx, bowlCy))
    }
}

@Composable
fun CosmicStarfieldBackground(modifier: Modifier = Modifier, starCount: Int = 55) {
    val stars = remember {
        List(starCount) {
            StarParticle(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.2f + 0.8f, Random.nextFloat() * 0.4f + 0.15f, Random.nextFloat() * 0.6f + 0.25f)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "cosmic_bg")
    val drift by infiniteTransition.animateFloat(0f, 1f, infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart), label = "drift")

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF04040A), Color(0xFF0B0719), Color(0xFF06060C))))
        drawCircle(Brush.radialGradient(listOf(NeonPurple.copy(alpha = 0.16f), Color.Transparent), Offset(w * 0.2f, h * 0.25f), w * 0.65f), w * 0.65f, Offset(w * 0.2f, h * 0.25f))
        drawCircle(Brush.radialGradient(listOf(CyberPink.copy(alpha = 0.12f), Color.Transparent), Offset(w * 0.85f, h * 0.72f), w * 0.55f), w * 0.55f, Offset(w * 0.85f, h * 0.72f))
        stars.forEach { star ->
            drawCircle(Color.White.copy(alpha = star.alpha), star.radius, Offset(star.x * w, ((star.y + drift * star.speed) % 1f) * h))
        }
    }
}

@Composable
fun FloatingRewardCoin(size: Int = 34, label: String = "P") {
    val infiniteTransition = rememberInfiniteTransition(label = "coin_spin")
    val scaleX by infiniteTransition.animateFloat(0.75f, 1.0f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "coin_scale")
    Box(
        modifier = Modifier.size(size.dp).scale(scaleX = scaleX, scaleY = 1f).clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFFFFE082), GoldCoin, Color(0xFFFF8F00))))
            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = VoidBlack, fontWeight = FontWeight.ExtraBold, fontSize = (size * 0.45).sp)
    }
}

@Composable
fun PivoAppMain(onOpenSettings: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var currentScreen by remember { mutableStateOf(if (auth.currentUser != null) "main" else "welcome") }
    var currentUserProfile by remember { mutableStateOf(UserProfile()) }

    DisposableEffect(auth.currentUser?.uid) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onDispose { }
        } else {
            val reg = db.collection("users").document(uid).addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    val uname = doc.getString("username") ?: ""
                    currentUserProfile = UserProfile(
                        uid = uid,
                        name = doc.getString("name") ?: "",
                        username = uname,
                        email = doc.getString("email") ?: "",
                        photoData = doc.getString("photoData") ?: "",
                        bio = doc.getString("bio") ?: "",
                        website = doc.getString("website") ?: "",
                        gender = doc.getString("gender") ?: "Prefer not to say",
                        category = doc.getString("category") ?: "Creator",
                        isPrivate = doc.getBoolean("isPrivate") ?: false,
                        isOfficialBadge = isOfficialUser(uname),
                        coins = (doc.getLong("coins") ?: 50L).toInt(),
                        lastSpinTime = doc.getLong("lastSpinTime") ?: 0L,
                        lastPostTime = doc.getLong("lastPostTime") ?: 0L,
                        lastStoryTime = doc.getLong("lastStoryTime") ?: 0L,
                        followers = (doc.get("followers") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                        following = (doc.get("following") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                    )
                }
            }
            onDispose { reg.remove() }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        when (currentScreen) {
            "welcome" -> WelcomeScreen(
                onLoginClick = { currentScreen = "login" },
                onSignupClick = { currentScreen = "signup" }
            )
            "login" -> AuthScreen(
                isLoginMode = true,
                onBack = { currentScreen = "welcome" },
                onSwitchMode = { currentScreen = "signup" },
                onAuthSuccess = { profile ->
                    currentUserProfile = profile
                    currentScreen = "main"
                }
            )
            "signup" -> AuthScreen(
                isLoginMode = false,
                onBack = { currentScreen = "welcome" },
                onSwitchMode = { currentScreen = "login" },
                onAuthSuccess = { profile ->
                    currentUserProfile = profile
                    currentScreen = "main"
                }
            )
            "main" -> MainAppScaffold(
                currentUserProfile = currentUserProfile,
                onUpdateProfile = { updated ->
                    currentUserProfile = updated
                    saveUserProfileToFirestore(db, updated)
                },
                onOpenSettings = onOpenSettings,
                onLogout = {
                    auth.signOut()
                    currentScreen = "welcome"
                }
            )
        }
    }
}

@Composable
fun WelcomeScreen(onLoginClick: () -> Unit, onSignupClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CosmicStarfieldBackground(starCount = 65)
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PivoBrandLogo(size = 128, showOrbit = true)
                Spacer(modifier = Modifier.height(22.dp))
                Text("PIVO", fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Next-Gen Cosmic Social Universe", fontSize = 15.sp, color = CyberCyan, fontWeight = FontWeight.Medium)
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onLoginClick,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0095F6))
                ) {
                    Text("Log In", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSignupClick,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, NeonPurple),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Text("Create New Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    isLoginMode: Boolean,
    onBack: () -> Unit,
    onSwitchMode: () -> Unit,
    onAuthSuccess: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = CardDark,
            title = { Text("Reset Password", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Apna registered Email daalo, password reset link turant bhej diya jayega.", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = resetEmail, onValueChange = { resetEmail = it }, placeholder = { Text("Email address", color = TextSecondary) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = resetEmail.trim()
                        if (target.contains("@")) {
                            auth.sendPasswordResetEmail(target)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Reset link sent! Email/Spam folder check karein.", Toast.LENGTH_LONG).show()
                                    showForgotDialog = false
                                }
                                .addOnFailureListener { Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_LONG).show() }
                        } else {
                            Toast.makeText(context, "Sahi Email daalein", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0095F6))
                ) { Text("Send Link", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showForgotDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CosmicStarfieldBackground(starCount = 50)
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 14.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary) }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PivoBrandLogo(size = 80, showOrbit = true)
                Spacer(modifier = Modifier.height(10.dp))
                Text("PIVO", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(24.dp))

                if (!isLoginMode) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Full Name", color = TextSecondary) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp)))
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = username, onValueChange = { username = it.lowercase().replace(" ", "") }, placeholder = { Text("Username", color = TextSecondary) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp)))
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(value = email, onValueChange = { email = it }, placeholder = { Text("Email address", color = TextSecondary) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp)))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    placeholder = { Text("Password (min 6 chars)", color = TextSecondary) }, singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = "Toggle", tint = TextSecondary)
                        }
                    },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                )

                if (isLoginMode) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { resetEmail = email; showForgotDialog = true }) {
                            Text("Forgot password?", color = Color(0xFF0095F6), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Button(
                    onClick = {
                        val cleanEmail = email.trim()
                        if (!cleanEmail.contains("@") || password.length < 6) {
                            Toast.makeText(context, "Valid email aur min 6 digit password daalein", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoading = true
                        if (isLoginMode) {
                            auth.signInWithEmailAndPassword(cleanEmail, password)
                                .addOnSuccessListener { result ->
                                    val uid = result.user?.uid ?: ""
                                    db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                                        isLoading = false
                                        val uname = doc.getString("username") ?: cleanEmail.substringBefore("@")
                                        onAuthSuccess(
                                            UserProfile(
                                                uid = uid,
                                                name = doc.getString("name") ?: uname,
                                                username = uname,
                                                email = cleanEmail,
                                                photoData = doc.getString("photoData") ?: "",
                                                bio = doc.getString("bio") ?: "",
                                                website = doc.getString("website") ?: "",
                                                gender = doc.getString("gender") ?: "Prefer not to say",
                                                category = doc.getString("category") ?: "Creator",
                                                isPrivate = doc.getBoolean("isPrivate") ?: false,
                                                isOfficialBadge = isOfficialUser(uname),
                                                coins = (doc.getLong("coins") ?: 50L).toInt(),
                                                lastSpinTime = doc.getLong("lastSpinTime") ?: 0L,
                                                lastPostTime = doc.getLong("lastPostTime") ?: 0L,
                                                lastStoryTime = doc.getLong("lastStoryTime") ?: 0L,
                                                followers = (doc.get("followers") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                                                following = (doc.get("following") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                                            )
                                        )
                                    }.addOnFailureListener {
                                        isLoading = false
                                        onAuthSuccess(UserProfile(uid = uid, name = cleanEmail.substringBefore("@"), username = cleanEmail.substringBefore("@"), email = cleanEmail))
                                    }
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    Toast.makeText(context, "Login failed: ${it.message}", Toast.LENGTH_LONG).show()
                                }
                        } else {
                            val cleanName = name.trim().ifEmpty { cleanEmail.substringBefore("@") }
                            val cleanUname = username.trim().ifEmpty { cleanEmail.substringBefore("@") }
                            auth.createUserWithEmailAndPassword(cleanEmail, password)
                                .addOnSuccessListener { result ->
                                    val uid = result.user?.uid ?: ""
                                    val newProfile = UserProfile(uid = uid, name = cleanName, username = cleanUname, email = cleanEmail, isOfficialBadge = isOfficialUser(cleanUname), coins = 50)
                                    saveUserProfileToFirestore(db, newProfile) {
                                        isLoading = false
                                        onAuthSuccess(newProfile)
                                    }
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    Toast.makeText(context, "Signup failed: ${it.message}", Toast.LENGTH_LONG).show()
                                }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0095F6))
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(if (isLoginMode) "Log In" else "Sign Up", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalDivider(color = CardBorder)
                Row(modifier = Modifier.clickable { onSwitchMode() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isLoginMode) "Don't have an account? " else "Already have an account? ", color = TextSecondary, fontSize = 13.sp)
                    Text(if (isLoginMode) "Sign up." else "Log in.", color = Color(0xFF0095F6), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

fun toggleFollowUser(db: FirebaseFirestore, currentUser: UserProfile, targetUserId: String, onUpdated: (UserProfile) -> Unit) {
    if (currentUser.uid.isBlank() || targetUserId.isBlank() || currentUser.uid == targetUserId) return
    val isFollowing = targetUserId in currentUser.following
    val myRef = db.collection("users").document(currentUser.uid)
    val targetRef = db.collection("users").document(targetUserId)

    if (isFollowing) {
        myRef.update("following", FieldValue.arrayRemove(targetUserId))
        targetRef.update("followers", FieldValue.arrayRemove(currentUser.uid))
        onUpdated(currentUser.copy(following = currentUser.following - targetUserId))
    } else {
        myRef.update("following", FieldValue.arrayUnion(targetUserId))
        targetRef.update("followers", FieldValue.arrayUnion(currentUser.uid))
        onUpdated(currentUser.copy(following = currentUser.following + targetUserId))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainAppScaffold(
    currentUserProfile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var posts by remember { mutableStateOf<List<PostItem>>(emptyList()) }
    var stories by remember { mutableStateOf<List<StoryItem>>(emptyList()) }
    var liveStreams by remember { mutableStateOf<List<LiveStreamItem>>(emptyList()) }
    var allUsers by remember { mutableStateOf<List<UserProfile>>(emptyList()) }

    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var activeCommentPost by remember { mutableStateOf<PostItem?>(null) }
    var activeLiveStream by remember { mutableStateOf<LiveStreamItem?>(null) }
    var activeChatUser by remember { mutableStateOf<UserProfile?>(null) }
    var showCreateModal by remember { mutableStateOf(false) }
    var showSpinModal by remember { mutableStateOf(false) }
    var showEditProfileModal by remember { mutableStateOf(false) }
    var showAppSettingsModal by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val reg = db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    posts = snap.documents.map { d ->
                        val uname = d.getString("username") ?: ""
                        PostItem(
                            id = d.id,
                            authorId = d.getString("authorId") ?: "",
                            authorName = d.getString("authorName") ?: "",
                            username = uname,
                            authorPhoto = d.getString("authorPhoto") ?: "",
                            isOfficial = isOfficialUser(uname) || (d.getBoolean("isOfficial") ?: false),
                            imageData = d.getString("imageData") ?: "",
                            caption = d.getString("caption") ?: "",
                            location = d.getString("location") ?: "",
                            likes = (d.get("likes") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                            commentsCount = (d.getLong("commentsCount") ?: 0L).toInt(),
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val cutoff = System.currentTimeMillis() - SPIN_COOLDOWN_MS
        val reg = db.collection("stories")
            .whereGreaterThan("timestamp", cutoff)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    stories = snap.documents.map { d ->
                        val uname = d.getString("username") ?: ""
                        StoryItem(
                            id = d.id,
                            authorId = d.getString("authorId") ?: "",
                            authorName = d.getString("authorName") ?: "",
                            username = uname,
                            imageData = d.getString("imageData") ?: "",
                            caption = d.getString("caption") ?: "",
                            viewsCount = (d.getLong("viewsCount") ?: 0L).toInt(),
                            isOfficial = isOfficialUser(uname),
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = db.collection("live_streams")
            .whereEqualTo("isLive", true)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    liveStreams = snap.documents.map { d ->
                        val uname = d.getString("hostUsername") ?: ""
                        LiveStreamItem(
                            id = d.id,
                            hostId = d.getString("hostId") ?: "",
                            hostName = d.getString("hostName") ?: "",
                            hostUsername = uname,
                            hostPhoto = d.getString("hostPhoto") ?: "",
                            isOfficial = isOfficialUser(uname),
                            title = d.getString("title") ?: "Live on PIVO",
                            viewersCount = (d.getLong("viewersCount") ?: 1L).toInt(),
                            isLive = true,
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = db.collection("users").limit(80).addSnapshotListener { snap, _ ->
            if (snap != null) {
                allUsers = snap.documents.map { d ->
                    val uname = d.getString("username") ?: ""
                    UserProfile(
                        uid = d.id,
                        name = d.getString("name") ?: "",
                        username = uname,
                        photoData = d.getString("photoData") ?: "",
                        bio = d.getString("bio") ?: "",
                        website = d.getString("website") ?: "",
                        category = d.getString("category") ?: "Creator",
                        isPrivate = d.getBoolean("isPrivate") ?: false,
                        isOfficialBadge = isOfficialUser(uname),
                        coins = (d.getLong("coins") ?: 50L).toInt(),
                        followers = (d.get("followers") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                        following = (d.get("following") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                    )
                }
            }
        }
        onDispose { reg.remove() }
    }

    Scaffold(
        containerColor = VoidBlack,
        bottomBar = {
            if (activeStory == null && activeLiveStream == null && activeChatUser == null) {
                NavigationBar(
                    containerColor = SurfaceDark,
                    contentColor = TextPrimary,
                    tonalElevation = 8.dp
                ) {
                    val items = listOf(
                        Triple(0, "Home", Icons.Filled.Home),
                        Triple(1, "Explore", Icons.Filled.Search),
                        Triple(2, "Create", Icons.Filled.AddBox),
                        Triple(3, "Reels", Icons.Filled.Movie),
                        Triple(4, "Profile", Icons.Filled.AccountCircle)
                    )
                    items.forEach { (index, label, icon) ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = {
                                if (index == 2) showCreateModal = true else selectedTab = index
                            },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (index == 2) CyberPink else if (selectedTab == index) NeonPurple else TextSecondary,
                                    modifier = Modifier.size(if (index == 2) 30.dp else 25.dp)
                                )
                            },
                            label = {
                                Text(label, fontSize = 10.sp, color = if (selectedTab == index) TextPrimary else TextSecondary)
                            },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = CardDark)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).background(VoidBlack)) {
            when {
                activeStory != null -> {
                    StoryViewerScreen(
                        story = activeStory!!,
                        onClose = { activeStory = null }
                    )
                }
                activeLiveStream != null -> {
                    CameraLiveStreamRoom(
                        stream = activeLiveStream!!,
                        currentUser = currentUserProfile,
                        db = db,
                        onLeave = { activeLiveStream = null }
                    )
                }
                activeChatUser != null -> {
                    DirectMessageRoom(
                        targetUser = activeChatUser!!,
                        currentUser = currentUserProfile,
                        db = db,
                        onBack = { activeChatUser = null }
                    )
                }
                else -> {
                    when (selectedTab) {
                        0 -> InstagramHomeDashboard(
                            currentUser = currentUserProfile,
                            posts = posts,
                            stories = stories,
                            liveStreams = liveStreams,
                            onAddStoryClick = { showCreateModal = true },
                            onStoryClick = { s ->
                                activeStory = s
                                if (s.id.isNotBlank()) {
                                    db.collection("stories").document(s.id).update("viewsCount", FieldValue.increment(1))
                                }
                            },
                            onLiveClick = { activeLiveStream = it },
                            onGoLiveClick = {
                                val now = System.currentTimeMillis()
                                val streamData = hashMapOf(
                                    "hostId" to currentUserProfile.uid,
                                    "hostName" to currentUserProfile.name,
                                    "hostUsername" to currentUserProfile.username,
                                    "hostPhoto" to currentUserProfile.photoData,
                                    "title" to "${currentUserProfile.name} is LIVE!",
                                    "viewersCount" to 1,
                                    "isLive" to true,
                                    "timestamp" to now
                                )
                                db.collection("live_streams").add(streamData).addOnSuccessListener { ref ->
                                    activeLiveStream = LiveStreamItem(
                                        id = ref.id,
                                        hostId = currentUserProfile.uid,
                                        hostName = currentUserProfile.name,
                                        hostUsername = currentUserProfile.username,
                                        hostPhoto = currentUserProfile.photoData,
                                        isOfficial = currentUserProfile.isOfficialBadge,
                                        title = "${currentUserProfile.name} is LIVE!",
                                        viewersCount = 1,
                                        isLive = true,
                                        timestamp = now
                                    )
                                }
                            },
                            onOpenSpin = { showSpinModal = true },
                            onOpenMessages = { selectedTab = 1 },
                            onLikePost = { post ->
                                val ref = db.collection("posts").document(post.id)
                                if (currentUserProfile.uid in post.likes) {
                                    ref.update("likes", FieldValue.arrayRemove(currentUserProfile.uid))
                                } else {
                                    ref.update("likes", FieldValue.arrayUnion(currentUserProfile.uid))
                                }
                            },
                            onCommentPost = { activeCommentPost = it }
                        )
                        1 -> ExploreAndFollowScreen(
                            currentUser = currentUserProfile,
                            allUsers = allUsers,
                            posts = posts,
                            onToggleFollow = { targetId ->
                                toggleFollowUser(db, currentUserProfile, targetId, onUpdateProfile)
                            },
                            onMessageUser = { activeChatUser = it }
                        )
                        3 -> FullScreenReelsPager(
                            posts = posts,
                            currentUser = currentUserProfile,
                            onLikePost = { post ->
                                val ref = db.collection("posts").document(post.id)
                                if (currentUserProfile.uid in post.likes) {
                                    ref.update("likes", FieldValue.arrayRemove(currentUserProfile.uid))
                                } else {
                                    ref.update("likes", FieldValue.arrayUnion(currentUserProfile.uid))
                                }
                            },
                            onCommentPost = { activeCommentPost = it }
                        )
                        4 -> InstagramProfileScreen(
                            currentUser = currentUserProfile,
                            userPosts = posts.filter { it.authorId == currentUserProfile.uid },
                            onEditProfile = { showEditProfileModal = true },
                            onOpenSpin = { showSpinModal = true },
                            onOpenAppSettings = { showAppSettingsModal = true },
                            onOpenDevicePermissions = onOpenSettings,
                            onLogout = onLogout
                        )
                    }
                }
            }

            if (activeCommentPost != null) {
                PostCommentsSheet(
                    post = activeCommentPost!!,
                    currentUser = currentUserProfile,
                    db = db,
                    onDismiss = { activeCommentPost = null }
                )
            }

            if (showCreateModal) {
                CreateCameraAndGalleryModal(
                    currentUser = currentUserProfile,
                    onPostStory = { uri, filter, caption ->
                        val now = System.currentTimeMillis()
                        if (now - currentUserProfile.lastStoryTime < STORY_COOLDOWN_MS) {
                            Toast.makeText(context, "Anti-Spam: 30 second baad doosri story daalein!", Toast.LENGTH_SHORT).show()
                            return@CreateCameraAndGalleryModal
                        }
                        scope.launch {
                            val url = processAndUploadImageToCloudinary(context, uri, filter)
                            if (url.isNotBlank()) {
                                db.collection("stories").add(
                                    hashMapOf(
                                        "authorId" to currentUserProfile.uid,
                                        "authorName" to currentUserProfile.name,
                                        "username" to currentUserProfile.username,
                                        "imageData" to url,
                                        "caption" to caption,
                                        "viewsCount" to 0,
                                        "timestamp" to now
                                    )
                                ).addOnSuccessListener {
                                    onUpdateProfile(currentUserProfile.copy(lastStoryTime = now))
                                    Toast.makeText(context, "Story live ho gayi!", Toast.LENGTH_SHORT).show()
                                    showCreateModal = false
                                }
                            } else {
                                Toast.makeText(context, "Cloudinary upload failed!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onPostFeed = { uri, filter, caption, location ->
                        val now = System.currentTimeMillis()
                        if (now - currentUserProfile.lastPostTime < POST_COOLDOWN_MS) {
                            Toast.makeText(context, "Anti-Spam: 45 second baad doosri post daalein!", Toast.LENGTH_SHORT).show()
                            return@CreateCameraAndGalleryModal
                        }
                        scope.launch {
                            val url = processAndUploadImageToCloudinary(context, uri, filter)
                            if (url.isNotBlank()) {
                                db.collection("posts").add(
                                    hashMapOf(
                                        "authorId" to currentUserProfile.uid,
                                        "authorName" to currentUserProfile.name,
                                        "username" to currentUserProfile.username,
                                        "authorPhoto" to currentUserProfile.photoData,
                                        "isOfficial" to currentUserProfile.isOfficialBadge,
                                        "imageData" to url,
                                        "caption" to caption,
                                        "location" to location,
                                        "likes" to emptyList<String>(),
                                        "commentsCount" to 0,
                                        "timestamp" to now
                                    )
                                ).addOnSuccessListener {
                                    onUpdateProfile(currentUserProfile.copy(lastPostTime = now))
                                    Toast.makeText(context, "Post Cloudinary par upload ho gayi!", Toast.LENGTH_SHORT).show()
                                    showCreateModal = false
                                }
                            } else {
                                Toast.makeText(context, "Cloudinary upload failed!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onDismiss = { showCreateModal = false }
                )
            }

            if (showSpinModal) {
                DailySpinModal(
                    currentUser = currentUserProfile,
                    onWinCoins = { won ->
                        onUpdateProfile(
                            currentUserProfile.copy(
                                coins = currentUserProfile.coins + won,
                                lastSpinTime = System.currentTimeMillis()
                            )
                        )
                    },
                    onDismiss = { showSpinModal = false }
                )
            }

            if (showEditProfileModal) {
                EditProfileDialog(
                    currentUser = currentUserProfile,
                    onSave = { updated ->
                        onUpdateProfile(updated)
                        showEditProfileModal = false
                    },
                    onDismiss = { showEditProfileModal = false }
                )
            }

            if (showAppSettingsModal) {
                AppSettingsDialog(
                    currentUser = currentUserProfile,
                    onTogglePrivate = { priv ->
                        onUpdateProfile(currentUserProfile.copy(isPrivate = priv))
                    },
                    onOpenDeviceSettings = onOpenSettings,
                    onLogout = {
                        showAppSettingsModal = false
                        onLogout()
                    },
                    onDismiss = { showAppSettingsModal = false }
                )
            }
        }
    }
}

@Composable
fun InstagramHomeDashboard(
    currentUser: UserProfile,
    posts: List<PostItem>,
    stories: List<StoryItem>,
    liveStreams: List<LiveStreamItem>,
    onAddStoryClick: () -> Unit,
    onStoryClick: (StoryItem) -> Unit,
    onLiveClick: (LiveStreamItem) -> Unit,
    onGoLiveClick: () -> Unit,
    onOpenSpin: () -> Unit,
    onOpenMessages: () -> Unit,
    onLikePost: (PostItem) -> Unit,
    onCommentPost: (PostItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PivoBrandLogo(size = 32, showOrbit = false)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PIVO",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = TextPrimary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardDark)
                        .border(1.dp, GoldCoin.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .clickable { onOpenSpin() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloatingRewardCoin(size = 18)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("${currentUser.coins}", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = onGoLiveClick) {
                    Icon(Icons.Filled.Videocam, contentDescription = "Go Live", tint = CyberPink)
                }
                IconButton(onClick = onOpenMessages) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Direct Messages", tint = TextPrimary)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onAddStoryClick() }
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                PivoAvatar(
                                    imageData = currentUser.photoData,
                                    fallbackText = currentUser.name.ifEmpty { "P" },
                                    size = 66,
                                    borderBrush = Brush.linearGradient(listOf(NeonPurple, CyberCyan))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0095F6))
                                        .border(2.dp, VoidBlack, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Your Story", color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    items(liveStreams) { stream ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onLiveClick(stream) }
                        ) {
                            Box(contentAlignment = Alignment.BottomCenter) {
                                PivoAvatar(
                                    imageData = stream.hostPhoto,
                                    fallbackText = stream.hostName,
                                    size = 66,
                                    borderBrush = Brush.linearGradient(listOf(CyberPink, Color.Red))
                                )
                                Text(
                                    text = "LIVE",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CyberPink)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stream.hostUsername.take(10), color = CyberPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(stories) { story ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onStoryClick(story) }
                        ) {
                            PivoAvatar(
                                imageData = story.imageData,
                                fallbackText = story.authorName,
                                size = 66,
                                borderBrush = Brush.linearGradient(listOf(CyberPink, NeonPurple, GoldCoin))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(story.username.take(10), color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
                HorizontalDivider(color = CardBorder, thickness = 0.6.dp)
            }

            if (posts.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PivoBrandLogo(size = 64, showOrbit = true)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Abhi koi post nahi hai — pehli post daalo!", color = TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    InstagramPostCard(
                        post = post,
                        isLiked = currentUser.uid in post.likes,
                        onLikeClick = { onLikePost(post) },
                        onCommentClick = { onCommentPost(post) }
                    )
                }
            }
        }
    }
}

@Composable
fun InstagramPostCard(
    post: PostItem,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit
) {
    var showHeartAnim by remember { mutableStateOf(false) }
    LaunchedEffect(showHeartAnim) {
        if (showHeartAnim) {
            delay(650)
            showHeartAnim = false
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).background(SurfaceDark)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PivoAvatar(
                imageData = post.authorPhoto,
                fallbackText = post.authorName.ifEmpty { "U" },
                size = 38,
                borderBrush = Brush.linearGradient(listOf(NeonPurple, CyberPink))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(post.username.ifEmpty { post.authorName }, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (post.isOfficial) {
                        Spacer(modifier = Modifier.width(4.dp))
                        OfficialVerifiedBadge(size = 15)
                    }
                }
                if (post.location.isNotBlank()) {
                    Text(post.location, color = TextSecondary, fontSize = 11.sp)
                }
            }
            Icon(Icons.Filled.MoreVert, contentDescription = null, tint = TextSecondary)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 440.dp)
                .background(VoidBlack)
                .pointerInput(post.id) {
                    detectTapGestures(onDoubleTap = {
                        showHeartAnim = true
                        if (!isLiked) onLikeClick()
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            if (post.imageData.startsWith("http")) {
                AsyncImage(
                    model = post.imageData,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 440.dp)
                )
            } else if (post.imageData.isNotBlank()) {
                val bmp = remember(post.imageData) {
                    try {
                        val bytes = Base64.decode(post.imageData, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    } catch (_: Exception) { null }
                }
                if (bmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 440.dp)
                    )
                }
            }
            if (showHeartAnim) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberPink, modifier = Modifier.size(88.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLikeClick) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) CyberPink else TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = onCommentClick) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary, modifier = Modifier.size(25.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Save", tint = TextPrimary)
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text("${post.likes.size} likes", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            if (post.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text("${post.username}: ${post.caption}", color = TextPrimary, fontSize = 13.sp)
            }
            if (post.commentsCount > 0) {
                Text(
                    text = "View all ${post.commentsCount} comments",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp).clickable { onCommentClick() }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullScreenReelsPager(
    posts: List<PostItem>,
    currentUser: UserProfile,
    onLikePost: (PostItem) -> Unit,
    onCommentPost: (PostItem) -> Unit
) {
    if (posts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(VoidBlack), contentAlignment = Alignment.Center) {
            Text("No Reels yet — Create one now!", color = TextSecondary, fontSize = 15.sp)
        }
        return
    }
    val pagerState = rememberPagerState(pageCount = { posts.size })
    VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize().background(VoidBlack)) { page ->
        val post = posts[page]
        val isLiked = currentUser.uid in post.likes
        Box(modifier = Modifier.fillMaxSize()) {
            if (post.imageData.startsWith("http")) {
                AsyncImage(
                    model = post.imageData,
                    contentDescription = "Reel",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (post.imageData.isNotBlank()) {
                val bmp = remember(post.imageData) {
                    try {
                        val bytes = Base64.decode(post.imageData, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    } catch (_: Exception) { null }
                }
                if (bmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, VoidBlack.copy(alpha = 0.88f))))
            )
            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = { onLikePost(post) }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) CyberPink else Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text("${post.likes.size}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                IconButton(onClick = { onCommentPost(post) }) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text("${post.commentsCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 32.dp, end = 76.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PivoAvatar(imageData = post.authorPhoto, fallbackText = post.authorName.ifEmpty { "U" }, size = 36)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("@${post.username}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (post.isOfficial) {
                        Spacer(modifier = Modifier.width(4.dp))
                        OfficialVerifiedBadge(size = 15)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(post.caption, color = Color.White, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun ExploreAndFollowScreen(
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    posts: List<PostItem>,
    onToggleFollow: (String) -> Unit,
    onMessageUser: (UserProfile) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = allUsers.filter {
        it.uid != currentUser.uid &&
            (searchQuery.isBlank() || it.username.contains(searchQuery, true) || it.name.contains(searchQuery, true))
    }

    Column(modifier = Modifier.fillMaxSize().background(VoidBlack).padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search creators, friends...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonPurple) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text("Suggested Creators", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredUsers, key = { it.uid }) { user ->
                val isFollowing = user.uid in currentUser.following
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDark)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PivoAvatar(
                        imageData = user.photoData,
                        fallbackText = user.name.ifEmpty { "U" },
                        size = 48,
                        borderBrush = Brush.linearGradient(listOf(NeonPurple, CyberCyan))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user.name.ifEmpty { user.username }, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (user.isOfficialBadge) {
                                Spacer(modifier = Modifier.width(4.dp))
                                OfficialVerifiedBadge(size = 15)
                            }
                        }
                        Text("@${user.username} • ${user.followers.size} followers", color = TextSecondary, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onToggleFollow(user.uid) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) CardDark else Color(0xFF0095F6)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(if (isFollowing) "Following" else "Follow", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = { onMessageUser(user) }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Message", tint = CyberCyan)
                    }
                }
            }
        }
    }
}

@Composable
fun DirectMessageRoom(
    targetUser: UserProfile,
    currentUser: UserProfile,
    db: FirebaseFirestore,
    onBack: () -> Unit
) {
    val chatId = remember(currentUser.uid, targetUser.uid) {
        listOf(currentUser.uid, targetUser.uid).sorted().joinToString("_")
    }
    var messages by remember { mutableStateOf<List<ChatMessageItem>>(emptyList()) }
    var text by remember { mutableStateOf("") }

    DisposableEffect(chatId) {
        val reg = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    messages = snap.documents.map { d ->
                        ChatMessageItem(
                            id = d.id,
                            senderId = d.getString("senderId") ?: "",
                            text = d.getString("text") ?: "",
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    Column(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(SurfaceDark).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            PivoAvatar(imageData = targetUser.photoData, fallbackText = targetUser.name, size = 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(targetUser.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("@${targetUser.username}", color = TextSecondary, fontSize = 11.sp)
            }
        }
        LazyColumn(modifier = Modifier.weight(1f).padding(12.dp)) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentUser.uid
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isMine) NeonPurple else CardDark)
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(msg.text, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().background(SurfaceDark).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Message...", color = TextSecondary) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(onClick = {
                val clean = text.trim()
                if (clean.isNotEmpty()) {
                    db.collection("chats").document(chatId).collection("messages").add(
                        hashMapOf("senderId" to currentUser.uid, "text" to clean, "timestamp" to System.currentTimeMillis())
                    )
                    text = ""
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyberCyan)
            }
        }
    }
}

@Composable
fun StoryViewerScreen(story: StoryItem, onClose: () -> Unit) {
    LaunchedEffect(story.id) {
        delay(5000)
        onClose()
    }
    Box(modifier = Modifier.fillMaxSize().background(VoidBlack).clickable { onClose() }) {
        if (story.imageData.startsWith("http")) {
            AsyncImage(model = story.imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(story.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (story.isOfficial) {
                    Spacer(modifier = Modifier.width(4.dp))
                    OfficialVerifiedBadge(size = 15)
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
            }
        }
        if (story.caption.isNotBlank()) {
            Text(
                text = story.caption,
                color = Color.White,
                fontSize = 15.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .background(VoidBlack.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsSheet(
    post: PostItem,
    currentUser: UserProfile,
    db: FirebaseFirestore,
    onDismiss: () -> Unit
) {
    var comments by remember { mutableStateOf<List<CommentItem>>(emptyList()) }
    var commentText by remember { mutableStateOf("") }

    DisposableEffect(post.id) {
        val reg = db.collection("posts").document(post.id)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    comments = snap.documents.map { d ->
                        CommentItem(
                            id = d.id,
                            userId = d.getString("userId") ?: "",
                            username = d.getString("username") ?: "",
                            text = d.getString("text") ?: "",
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceDark) {
        Column(modifier = Modifier.fillMaxWidth().height(420.dp).padding(16.dp)) {
            Text("Comments (${comments.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(comments, key = { it.id }) { c ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(c.username, color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(c.text, color = TextPrimary, fontSize = 14.sp)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add a comment...", color = TextSecondary) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    val clean = commentText.trim()
                    if (clean.isNotEmpty()) {
                        db.collection("posts").document(post.id).collection("comments").add(
                            hashMapOf("userId" to currentUser.uid, "username" to currentUser.username, "text" to clean, "timestamp" to System.currentTimeMillis())
                        )
                        db.collection("posts").document(post.id).update("commentsCount", FieldValue.increment(1))
                        commentText = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = NeonPurple)
                }
            }
        }
    }
}

@Composable
fun CameraXLivePreviewBox(
    modifier: Modifier = Modifier,
    useFrontCamera: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        Box(modifier = modifier.background(CardDark), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.VideocamOff, contentDescription = null, tint = CyberPink, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Live Camera ke liye permission dein", color = TextPrimary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Allow Camera")
                }
            }
        }
    } else {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            update = { previewView ->
                                val cameraProviderFuture: ListenableFuture<ProcessCameraProvider> = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                    } catch (_: Exception) { }
                }, ContextCompat.getMainExecutor(context))
            },
            modifier = modifier
        )
    }
}

@Composable
fun CameraLiveStreamRoom(
    stream: LiveStreamItem,
    currentUser: UserProfile,
    db: FirebaseFirestore,
    onLeave: () -> Unit
) {
    var messages by remember { mutableStateOf<List<LiveMessageItem>>(emptyList()) }
    var chatInput by remember { mutableStateOf("") }
    var useFrontCamera by remember { mutableStateOf(true) }

    DisposableEffect(stream.id) {
        val reg = db.collection("live_streams").document(stream.id)
            .collection("chat")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    messages = snap.documents.map { d ->
                        LiveMessageItem(
                            id = d.id,
                            senderId = d.getString("senderId") ?: "",
                            senderName = d.getString("senderName") ?: "",
                            text = d.getString("text") ?: "",
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CameraXLivePreviewBox(
            modifier = Modifier.fillMaxSize(),
            useFrontCamera = useFrontCamera
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(VoidBlack.copy(alpha = 0.55f), Color.Transparent, VoidBlack.copy(alpha = 0.85f))))
        )

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(CyberPink).padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stream.hostName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                        Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
                    }
                    Button(
                        onClick = {
                            if (stream.hostId == currentUser.uid) {
                                db.collection("live_streams").document(stream.id).update("isLive", false)
                            }
                            onLeave()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink)
                    ) {
                        Text(if (stream.hostId == currentUser.uid) "End Live" else "Leave", color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            LazyColumn(modifier = Modifier.height(210.dp)) {
                items(messages, key = { it.id }) { m ->
                    Text(
                        text = "${m.senderName}: ${m.text}",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(VoidBlack.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Comment live...", color = TextSecondary) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(onClick = {
                    val clean = chatInput.trim()
                    if (clean.isNotEmpty()) {
                        db.collection("live_streams").document(stream.id).collection("chat").add(
                            hashMapOf("senderId" to currentUser.uid, "senderName" to currentUser.username, "text" to clean, "timestamp" to System.currentTimeMillis())
                        )
                        chatInput = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyberCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCameraAndGalleryModal(
    currentUser: UserProfile,
    onPostStory: (Uri, String, String) -> Unit,
    onPostFeed: (Uri, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Original") }
    var isStoryMode by remember { mutableStateOf(false) }
    var useCameraPreview by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    val filters = listOf("Original", "Cyber Neon", "Golden Hour", "Noir B&W", "Cosmic Pink", "Teal & Orange")
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedUri = uri
            useCameraPreview = false
        }
    }

    ModalBottomSheet(onDismissRequest = { if (!isUploading) onDismiss() }, containerColor = SurfaceDark) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(if (isStoryMode) "New 24h Story" else "Create Post / Reel", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardDark).padding(4.dp)) {
                Button(
                    onClick = { isStoryMode = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = if (!isStoryMode) NeonPurple else Color.Transparent)
                ) { Text("Feed / Reel", color = TextPrimary) }
                Button(
                    onClick = { isStoryMode = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isStoryMode) CyberPink else Color.Transparent)
                ) { Text("24h Story", color = TextPrimary) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .clickable { galleryLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    useCameraPreview -> CameraXLivePreviewBox(modifier = Modifier.fillMaxSize())
                    selectedUri != null -> AsyncImage(model = selectedUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Gallery se Photo chunein", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gallery", color = CyberCyan)
                }
                TextButton(onClick = { useCameraPreview = !useCameraPreview }) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = CyberPink)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (useCameraPreview) "Hide Camera" else "Live Camera", color = CyberPink)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(selected = selectedFilter == f, onClick = { selectedFilter = f }, label = { Text(f, fontSize = 12.sp) })
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = caption, onValueChange = { caption = it }, placeholder = { Text("Caption...") }, modifier = Modifier.fillMaxWidth())

            if (!isStoryMode) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = location, onValueChange = { location = it }, placeholder = { Text("Location (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    val uri = selectedUri
                    if (uri == null) {
                        Toast.makeText(context, "Pehle Gallery se photo select karein!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isUploading = true
                    if (isStoryMode) onPostStory(uri, selectedFilter, caption.trim())
                    else onPostFeed(uri, selectedFilter, caption.trim(), location.trim())
                },
                enabled = !isUploading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text(if (isUploading) "Uploading to Cloudinary..." else "Share Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun InstagramProfileScreen(
    currentUser: UserProfile,
    userPosts: List<PostItem>,
    onEditProfile: () -> Unit,
    onOpenSpin: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenDevicePermissions: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentUser.isPrivate) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(currentUser.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                if (currentUser.isOfficialBadge) {
                    Spacer(modifier = Modifier.width(6.dp))
                    OfficialVerifiedBadge(size = 18)
                }
            }
            Row {
                IconButton(onClick = onOpenSpin) {
                    FloatingRewardCoin(size = 24)
                }
                IconButton(onClick = onOpenAppSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary)
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = CyberPink)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PivoAvatar(
                imageData = currentUser.photoData,
                fallbackText = currentUser.name.ifEmpty { "P" },
                size = 86,
                borderBrush = Brush.linearGradient(listOf(NeonPurple, CyberPink, CyberCyan))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${userPosts.size}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Posts", color = TextSecondary, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${currentUser.followers.size}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Followers", color = TextSecondary, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${currentUser.following.size}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Following", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Text(currentUser.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(currentUser.category, color = CyberCyan, fontSize = 12.sp)
            if (currentUser.bio.isNotBlank()) {
                Text(currentUser.bio, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            }
            if (currentUser.website.isNotBlank()) {
                Text(currentUser.website, color = Color(0xFF0095F6), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onEditProfile,
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardDark)
            ) {
                Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Button(
                onClick = onOpenSpin,
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text("Spin (${currentUser.coins} Coins)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = CardBorder)
        Spacer(modifier = Modifier.height(12.dp))

        if (userPosts.isEmpty()) {
            Text("No posts yet", color = TextSecondary, fontSize = 14.sp, modifier = Modifier.padding(32.dp))
        } else {
            userPosts.chunked(3).forEach { rowPosts ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowPosts.forEach { p ->
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(vertical = 2.dp).background(CardDark)) {
                            if (p.imageData.startsWith("http")) {
                                AsyncImage(model = p.imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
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

@Composable
fun EditProfileDialog(
    currentUser: UserProfile,
    onSave: (UserProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(currentUser.name) }
    var username by remember { mutableStateOf(currentUser.username) }
    var bio by remember { mutableStateOf(currentUser.bio) }
    var website by remember { mutableStateOf(currentUser.website) }
    var category by remember { mutableStateOf(currentUser.category) }
    var photoData by remember { mutableStateOf(currentUser.photoData) }
    var uploadingAvatar by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            uploadingAvatar = true
            scope.launch {
                val url = processAndUploadImageToCloudinary(context, uri, "Original", 400, 80)
                if (url.isNotBlank()) photoData = url
                uploadingAvatar = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                PivoAvatar(imageData = photoData, fallbackText = name.ifEmpty { "P" }, size = 76)
                TextButton(onClick = { avatarPicker.launch("image/*") }) {
                    Text(if (uploadingAvatar) "Uploading photo..." else "Change Profile Photo", color = Color(0xFF0095F6))
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = username, onValueChange = { username = it.lowercase().replace(" ", "") }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        currentUser.copy(
                            name = name.trim(),
                            username = username.trim(),
                            bio = bio.trim(),
                            website = website.trim(),
                            category = category.trim(),
                            photoData = photoData,
                            isOfficialBadge = isOfficialUser(username)
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0095F6))
            ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun AppSettingsDialog(
    currentUser: UserProfile,
    onTogglePrivate: (Boolean) -> Unit,
    onOpenDeviceSettings: () -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Settings & Privacy", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Private Account", color = TextPrimary)
                    Switch(checked = currentUser.isPrivate, onCheckedChange = onTogglePrivate)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenDeviceSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("App Permissions (Camera / Storage)", color = CyberCyan)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = TextPrimary) }
        }
    )
}

@Composable
fun DailySpinModal(
    currentUser: UserProfile,
    onWinCoins: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val rewards = listOf(10, 25, 50, 100, 15, 30)
    var isSpinning by remember { mutableStateOf(false) }
    var targetRotation by remember { mutableFloatStateOf(0f) }
    var wonAmount by remember { mutableStateOf<Int?>(null) }

    val now = System.currentTimeMillis()
    val canSpin = (now - currentUser.lastSpinTime) >= SPIN_COOLDOWN_MS

    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
        label = "spin_anim"
    )

    AlertDialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        containerColor = SurfaceDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FloatingRewardCoin(size = 28)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cosmic Lucky Spin", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (canSpin) "Roz sirf 1 Free Spin! Apna luck try karein." else "Aaj ka Free Spin ho chuka hai • Kal wapas aayein!",
                    color = if (canSpin) CyberCyan else TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .rotate(rotation)
                        .clip(CircleShape)
                        .background(Brush.sweepGradient(listOf(NeonPurple, CyberPink, GoldCoin, CyberCyan, ElectricViolet, NeonPurple)))
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingRewardCoin(size = 54, label = "P")
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (wonAmount != null) {
                    Text("Badhai ho! +$wonAmount PIVO Coins jeete!", color = GoldCoin, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!canSpin || isSpinning || currentUser.uid.isBlank()) return@Button
                    isSpinning = true
                    val prize = rewards.random()
                    targetRotation += 1440f + Random.nextInt(0, 360)

                    val clickTime = System.currentTimeMillis()
                    val userRef = db.collection("users").document(currentUser.uid)
                    db.runTransaction { tx ->
                        val snap = tx.get(userRef)
                        val lastSpin = snap.getLong("lastSpinTime") ?: 0L
                        val curCoins = (snap.getLong("coins") ?: currentUser.coins.toLong()).toInt()
                        if (clickTime - lastSpin < SPIN_COOLDOWN_MS) throw Exception("ALREADY_SPUN")
                        val updated = curCoins + prize
                        tx.set(userRef, mapOf("coins" to updated, "lastSpinTime" to clickTime), SetOptions.merge())
                        updated
                    }.addOnSuccessListener {
                        isSpinning = false
                        wonAmount = prize
                        onWinCoins(prize)
                        Toast.makeText(context, "+$prize PIVO Coins wallet mein add ho gaye!", Toast.LENGTH_LONG).show()
                    }.addOnFailureListener {
                        isSpinning = false
                        Toast.makeText(context, "Anti-Spam: 24 ghante mein sirf 1 spin allowed hai!", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = canSpin && !isSpinning,
                colors = ButtonDefaults.buttonColors(containerColor = if (canSpin) GoldCoin else CardDark)
            ) {
                Text(if (canSpin) "SPIN NOW" else "LOCKED (24H)", color = if (canSpin) VoidBlack else TextSecondary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!isSpinning) onDismiss() }) { Text("Close", color = TextSecondary) }
        }
    )
}
