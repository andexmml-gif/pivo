package com.pivo.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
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
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

// --- Official Verified Users ---
val OFFICIAL_VERIFIED_USERS = setOf("pivo.official", "pivo.app", "pivo.designer", "shashikantmorya")
fun isOfficialUser(username: String): Boolean = username.trim().lowercase() in OFFICIAL_VERIFIED_USERS

// --- VoidBlack + NeonPurple Cosmic Theme ---
val VoidBlack = Color(0xFF06060C)
val SurfaceDark = Color(0xFF10101C)
val CardDark = Color(0xFF171728)
val CardBorder = Color(0xFF282842)
val NeonPurple = Color(0xFF9D4EDD)
val CyberPink = Color(0xFFFF2A85)
val CyberCyan = Color(0xFF00F5D4)
val GoldCoin = Color(0xFFFFD166)
val TextPrimary = Color(0xFFF8F9FA)
val TextSecondary = Color(0xFF9CA3AF)

// --- Anti-Spam & Coin Security Limits ---
const val SPIN_COOLDOWN_MS = 24L * 60L * 60L * 1000L
const val POST_COOLDOWN_MS = 45L * 1000L
const val STORY_COOLDOWN_MS = 30L * 1000L
const val DAILY_COIN_CAP = 500

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val photoData: String = "",
    val bio: String = "",
    val isOfficialBadge: Boolean = false,
    val coins: Int = 50,
    val lastSpinTime: Long = 0L,
    val lastPostTime: Long = 0L,
    val lastStoryTime: Long = 0L,
    val dailyCoinsEarned: Int = 0,
    val dailyCoinResetTime: Long = 0L,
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
    val isLive: Boolean = true,
    val timestamp: Long = 0L
)

data class LiveMessageItem(
    val id: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class ChatMessageItem(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class StarParticle(val x: Float, val y: Float, val radius: Float, val speed: Float, val alpha: Float)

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

fun getFilterColorMatrix(filterName: String): android.graphics.ColorMatrix? {
    return when (filterName) {
        "Cyber Neon" -> android.graphics.ColorMatrix(floatArrayOf(1.3f, 0f, 0.2f, 0f, 15f, 0f, 1.1f, 0.3f, 0f, 10f, 0.2f, 0.1f, 1.5f, 0f, 35f, 0f, 0f, 0f, 1f, 0f))
        "Golden Hour" -> android.graphics.ColorMatrix(floatArrayOf(1.35f, 0.1f, 0f, 0f, 25f, 0.05f, 1.15f, 0f, 0f, 12f, 0f, 0f, 0.85f, 0f, -10f, 0f, 0f, 0f, 1f, 0f))
        "Noir B&W" -> android.graphics.ColorMatrix().apply { setSaturation(0f) }
        "Cosmic Pink" -> android.graphics.ColorMatrix(floatArrayOf(1.4f, 0.1f, 0.2f, 0f, 20f, 0f, 0.9f, 0.1f, 0f, 0f, 0.2f, 0.1f, 1.3f, 0f, 25f, 0f, 0f, 0f, 1f, 0f))
        else -> null
    }
}

suspend fun uploadImageToCloudinary(context: Context, uri: Uri, filterName: String = "Original"): String = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext ""
        val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext ""
        inputStream.close()

        val ratio = minOf(800f / originalBitmap.width, 800f / originalBitmap.height, 1f)
        val newW = (originalBitmap.width * ratio).toInt().coerceAtLeast(1)
        val newH = (originalBitmap.height * ratio).toInt().coerceAtLeast(1)
        val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newW, newH, true)

        val finalBitmap = Bitmap.createBitmap(newW, newH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(finalBitmap)
        val paint = Paint()
        getFilterColorMatrix(filterName)?.let { paint.colorFilter = ColorMatrixColorFilter(it) }
        canvas.drawBitmap(scaledBitmap, 0f, 0f, paint)

        val out = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        val jpegBytes = out.toByteArray()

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
            val json = JSONObject(conn.inputStream.bufferedReader().readText())
            val secureUrl = json.optString("secure_url", "")
            if (secureUrl.isNotEmpty()) return@withContext secureUrl
        }
        ""
    } catch (_: Exception) {
        ""
    }
}

fun saveUserProfile(db: FirebaseFirestore, profile: UserProfile, onComplete: () -> Unit = {}) {
    val data = hashMapOf(
        "uid" to profile.uid,
        "name" to profile.name,
        "username" to profile.username,
        "email" to profile.email,
        "photoData" to profile.photoData,
        "bio" to profile.bio,
        "isOfficialBadge" to isOfficialUser(profile.username),
        "coins" to profile.coins,
        "lastSpinTime" to profile.lastSpinTime,
        "lastPostTime" to profile.lastPostTime,
        "lastStoryTime" to profile.lastStoryTime,
        "dailyCoinsEarned" to profile.dailyCoinsEarned,
        "dailyCoinResetTime" to profile.dailyCoinResetTime,
        "followers" to profile.followers,
        "following" to profile.following
    )
    db.collection("users").document(profile.uid).set(data, SetOptions.merge()).addOnCompleteListener { onComplete() }
}

fun grantAntiSpamCoins(
    db: FirebaseFirestore,
    profile: UserProfile,
    rewardAmount: Int,
    isSpin: Boolean = false,
    onResult: (Boolean, String, Int) -> Unit
) {
    if (profile.uid.isBlank()) return
    val now = System.currentTimeMillis()
    val userRef = db.collection("users").document(profile.uid)

    db.runTransaction { tx ->
        val snap = tx.get(userRef)
        val currentCoins = (snap.getLong("coins") ?: profile.coins.toLong()).toInt()
        val lastSpin = snap.getLong("lastSpinTime") ?: 0L
        var dailyEarned = (snap.getLong("dailyCoinsEarned") ?: 0L).toInt()
        var resetTime = snap.getLong("dailyCoinResetTime") ?: 0L

        if (now - resetTime >= SPIN_COOLDOWN_MS) {
            dailyEarned = 0
            resetTime = now
        }
        if (isSpin && (now - lastSpin < SPIN_COOLDOWN_MS)) throw Exception("SPIN_LOCKED")
        if (dailyEarned + rewardAmount > DAILY_COIN_CAP) throw Exception("CAP_LOCKED")

        val updated = currentCoins + rewardAmount
        val map = mutableMapOf<String, Any>(
            "coins" to updated,
            "dailyCoinsEarned" to (dailyEarned + rewardAmount),
            "dailyCoinResetTime" to resetTime
        )
        if (isSpin) map["lastSpinTime"] = now
        tx.set(userRef, map, SetOptions.merge())
        updated
    }.addOnSuccessListener { updated ->
        onResult(true, "+$rewardAmount PIVO Coins mil gaye!", updated)
    }.addOnFailureListener { e ->
        val msg = when (e.message) {
            "SPIN_LOCKED" -> "Aaj ka Free Spin ho chuka hai! Kal wapas aao."
            "CAP_LOCKED" -> "Daily coin limit ($DAILY_COIN_CAP) poori ho gayi hai!"
            else -> "Error: ${e.message}"
        }
        onResult(false, msg, profile.coins)
    }
}

@Composable
fun PivoAvatar(imageData: String, fallbackText: String, size: Int = 44, borderBrush: Brush? = null) {
    val modifier = Modifier.size(size.dp).clip(CircleShape)
        .then(if (borderBrush != null) Modifier.border(2.dp, borderBrush, CircleShape) else Modifier)
    if (imageData.startsWith("http")) {
        AsyncImage(model = imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Box(modifier = modifier.background(CardDark), contentAlignment = Alignment.Center) {
            Text(fallbackText.take(1).uppercase(), color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OfficialVerifiedBadge(size: Int = 16) {
    Canvas(modifier = Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(color = Color(0xFF0095F6), radius = w * 0.46f)
        val path = Path().apply {
            moveTo(w * 0.28f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.68f)
            lineTo(w * 0.74f, h * 0.34f)
        }
        drawPath(path = path, color = Color.White, style = Stroke(width = w * 0.13f))
    }
}

@Composable
fun PivoBrandLogo(size: Int = 64, showOrbit: Boolean = true) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5500, easing = LinearEasing), RepeatMode.Restart), label = "orbit"
    )
    val lensGlow by infiniteTransition.animateFloat(
        initialValue = 0.55f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
    )
    Canvas(modifier = Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        if (showOrbit) {
            drawCircle(
                brush = Brush.sweepGradient(listOf(NeonPurple, CyberPink, CyberCyan, NeonPurple)),
                radius = w * 0.45f, center = Offset(cx, cy), style = Stroke(width = w * 0.045f)
            )
            val rad = Math.toRadians(orbitAngle.toDouble())
            drawCircle(
                color = CyberCyan, radius = w * 0.055f,
                center = Offset(cx + (w * 0.45f * cos(rad)).toFloat(), cy + (w * 0.45f * sin(rad)).toFloat())
            )
        }
        val sf = if (showOrbit) 0.72f else 0.92f
        val left = cx - (w * 0.24f * sf)
        val top = cy - (h * 0.34f * sf)
        val stemW = w * 0.16f * sf
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(CyberCyan, NeonPurple, CyberPink)),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(stemW, h * 0.68f * sf),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(stemW / 2f, stemW / 2f)
        )
        val bowlCx = left + stemW + (w * 0.13f * sf)
        val bowlCy = top + (h * 0.21f * sf)
        val bowlR = w * 0.21f * sf
        drawCircle(brush = Brush.linearGradient(listOf(CyberPink, NeonPurple)), radius = bowlR, center = Offset(bowlCx, bowlCy), style = Stroke(width = stemW * 0.88f))
        drawCircle(color = CyberCyan.copy(alpha = lensGlow), radius = bowlR * 0.42f, center = Offset(bowlCx, bowlCy))
    }
}

@Composable
fun CosmicStarfieldBackground(starCount: Int = 55) {
    val stars = remember { List(starCount) { StarParticle(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2f + 0.8f, Random.nextFloat() * 0.4f + 0.15f, Random.nextFloat() * 0.6f + 0.25f) } }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val drift by infiniteTransition.animateFloat(0f, 1f, infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart), label = "drift")
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF04040A), Color(0xFF0B0719), Color(0xFF06060C))))
        stars.forEach { s ->
            drawCircle(Color.White.copy(alpha = s.alpha), s.radius, Offset(s.x * size.width, ((s.y + drift * s.speed) % 1f) * size.height))
        }
    }
}

@Composable
fun FloatingRewardCoin(size: Int = 34, label: String = "P") {
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape)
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
        if (uid == null) onDispose { } else {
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
                        isOfficialBadge = isOfficialUser(uname),
                        coins = (doc.getLong("coins") ?: 50L).toInt(),
                        lastSpinTime = doc.getLong("lastSpinTime") ?: 0L,
                        lastPostTime = doc.getLong("lastPostTime") ?: 0L,
                        lastStoryTime = doc.getLong("lastStoryTime") ?: 0L,
                        dailyCoinsEarned = (doc.getLong("dailyCoinsEarned") ?: 0L).toInt(),
                        dailyCoinResetTime = doc.getLong("dailyCoinResetTime") ?: 0L,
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
            "login" -> InstagramAuthScreen(isLoginDefault = true, onBack = { currentScreen = "welcome" }) {
                currentUserProfile = it
                currentScreen = "main"
            }
            "signup" -> InstagramAuthScreen(isLoginDefault = false, onBack = { currentScreen = "welcome" }) {
                currentUserProfile = it
                currentScreen = "main"
            }
            "main" -> MainAppScaffold(
                currentUser = currentUserProfile,
                onUpdateProfile = { updated ->
                    currentUserProfile = updated
                    saveUserProfile(db, updated)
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
fun InstagramAuthScreen(isLoginDefault: Boolean, onBack: () -> Unit, onSuccess: (UserProfile) -> Unit) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var isLoginMode by remember { mutableStateOf(isLoginDefault) }
    var fullName by remember { mutableStateOf("") }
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
                    Text("Apna registered Email daalo — password reset link turant bhej diya jayega.", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = resetEmail, onValueChange = { resetEmail = it }, placeholder = { Text("Email address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
                ) { Text("Send Link", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showForgotDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CosmicStarfieldBackground(starCount = 45)
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextPrimary) }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PivoBrandLogo(size = 76, showOrbit = true)
                Spacer(modifier = Modifier.height(10.dp))
                Text("PIVO", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(22.dp))

                if (!isLoginMode) {
                    OutlinedTextField(
                        value = fullName, onValueChange = { fullName = it },
                        placeholder = { Text("Full Name", color = TextSecondary) }, singleLine = true,
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = username, onValueChange = { username = it.lowercase().replace(" ", "") },
                        placeholder = { Text("Username", color = TextSecondary) }, singleLine = true,
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    placeholder = { Text("Email address", color = TextSecondary) }, singleLine = true,
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    placeholder = { Text("Password (min 6 chars)", color = TextSecondary) }, singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = null, tint = TextSecondary)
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
                    Spacer(modifier = Modifier.height(16.dp))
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
                                .addOnSuccessListener { res ->
                                    val uid = res.user?.uid ?: ""
                                    db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                                        isLoading = false
                                        val uname = doc.getString("username") ?: cleanEmail.substringBefore("@")
                                        onSuccess(
                                            UserProfile(
                                                uid = uid,
                                                name = doc.getString("name") ?: uname,
                                                username = uname,
                                                email = cleanEmail,
                                                photoData = doc.getString("photoData") ?: "",
                                                bio = doc.getString("bio") ?: "",
                                                isOfficialBadge = isOfficialUser(uname),
                                                coins = (doc.getLong("coins") ?: 50L).toInt(),
                                                lastSpinTime = doc.getLong("lastSpinTime") ?: 0L,
                                                lastPostTime = doc.getLong("lastPostTime") ?: 0L,
                                                lastStoryTime = doc.getLong("lastStoryTime") ?: 0L
                                            )
                                        )
                                    }.addOnFailureListener {
                                        isLoading = false
                                        onSuccess(UserProfile(uid = uid, name = cleanEmail.substringBefore("@"), username = cleanEmail.substringBefore("@"), email = cleanEmail))
                                    }
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    Toast.makeText(context, "Login failed: ${it.message}", Toast.LENGTH_LONG).show()
                                }
                        } else {
                            val cleanName = fullName.trim().ifEmpty { cleanEmail.substringBefore("@") }
                            val cleanUname = username.trim().ifEmpty { cleanEmail.substringBefore("@") }
                            auth.createUserWithEmailAndPassword(cleanEmail, password)
                                .addOnSuccessListener { res ->
                                    val uid = res.user?.uid ?: ""
                                    val newProfile = UserProfile(uid = uid, name = cleanName, username = cleanUname, email = cleanEmail, isOfficialBadge = isOfficialUser(cleanUname), coins = 50)
                                    saveUserProfile(db, newProfile) {
                                        isLoading = false
                                        onSuccess(newProfile)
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
                Row(
                    modifier = Modifier.clickable { isLoginMode = !isLoginMode }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isLoginMode) "Don't have an account? " else "Already have an account? ", color = TextSecondary, fontSize = 13.sp)
                    Text(if (isLoginMode) "Sign up." else "Log in.", color = Color(0xFF0095F6), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MainAppScaffold(
    currentUser: UserProfile,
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
    var showCreateSheet by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val reg = db.collection("posts").orderBy("timestamp", Query.Direction.DESCENDING).limit(50)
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
                            isOfficial = isOfficialUser(uname),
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
        val reg = db.collection("stories").whereGreaterThan("timestamp", cutoff).orderBy("timestamp", Query.Direction.DESCENDING)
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
                            isOfficial = isOfficialUser(uname),
                            timestamp = d.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = db.collection("live_streams").whereEqualTo("isLive", true).addSnapshotListener { snap, _ ->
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
                        isLive = true,
                        timestamp = d.getLong("timestamp") ?: 0L
                    )
                }
            }
        }
        onDispose { reg.remove() }
    }

    DisposableEffect(Unit) {
        val reg = db.collection("users").limit(60).addSnapshotListener { snap, _ ->
            if (snap != null) {
                allUsers = snap.documents.map { d ->
                    val uname = d.getString("username") ?: ""
                    UserProfile(
                        uid = d.id,
                        name = d.getString("name") ?: "",
                        username = uname,
                        photoData = d.getString("photoData") ?: "",
                        isOfficialBadge = isOfficialUser(uname)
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
                NavigationBar(containerColor = SurfaceDark) {
                    listOf(
                        Triple(0, "Home", Icons.Filled.Home),
                        Triple(1, "Explore", Icons.Filled.Search),
                        Triple(2, "Create", Icons.Filled.AddCircle),
                        Triple(3, "Reels", Icons.Filled.PlayCircleFilled),
                        Triple(4, "Profile", Icons.Filled.Person)
                    ).forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { if (idx == 2) showCreateSheet = true else selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label, tint = if (idx == 2) CyberPink else if (selectedTab == idx) NeonPurple else TextSecondary) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = CardDark)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(VoidBlack)) {
            when {
                activeStory != null -> {
                    LaunchedEffect(activeStory!!.id) { delay(5000); activeStory = null }
                    Box(modifier = Modifier.fillMaxSize().clickable { activeStory = null }) {
                        AsyncImage(model = activeStory!!.imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Text(activeStory!!.username, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
                    }
                }
                activeLiveStream != null -> {
                    var liveMsgs by remember { mutableStateOf<List<LiveMessageItem>>(emptyList()) }
                    var liveInput by remember { mutableStateOf("") }
                    DisposableEffect(activeLiveStream!!.id) {
                        val r = db.collection("live_streams").document(activeLiveStream!!.id).collection("chat").orderBy("timestamp", Query.Direction.ASCENDING)
                            .addSnapshotListener { s, _ ->
                                if (s != null) liveMsgs = s.documents.map { LiveMessageItem(it.id, it.getString("senderName") ?: "", it.getString("text") ?: "") }
                            }
                        onDispose { r.remove() }
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        CosmicStarfieldBackground(starCount = 50)
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("LIVE • ${activeLiveStream!!.hostName}", color = CyberPink, fontWeight = FontWeight.Bold)
                                Button(onClick = {
                                    if (activeLiveStream!!.hostId == currentUser.uid) db.collection("live_streams").document(activeLiveStream!!.id).update("isLive", false)
                                    activeLiveStream = null
                                }, colors = ButtonDefaults.buttonColors(containerColor = CyberPink)) { Text("End / Leave") }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            LazyColumn(modifier = Modifier.height(200.dp)) {
                                items(liveMsgs) { Text("${it.senderName}: ${it.text}", color = Color.White) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = liveInput, onValueChange = { liveInput = it }, placeholder = { Text("Chat live...") }, modifier = Modifier.weight(1f), singleLine = true)
                                IconButton(onClick = {
                                    if (liveInput.isNotBlank()) {
                                        db.collection("live_streams").document(activeLiveStream!!.id).collection("chat").add(hashMapOf("senderName" to currentUser.username, "text" to liveInput.trim(), "timestamp" to System.currentTimeMillis()))
                                        liveInput = ""
                                    }
                                }) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = CyberCyan) }
                            }
                        }
                    }
                }
                activeChatUser != null -> {
                    val chatId = listOf(currentUser.uid, activeChatUser!!.uid).sorted().joinToString("_")
                    var chatMsgs by remember { mutableStateOf<List<ChatMessageItem>>(emptyList()) }
                    var chatText by remember { mutableStateOf("") }
                    DisposableEffect(chatId) {
                        val r = db.collection("chats").document(chatId).collection("messages").orderBy("timestamp", Query.Direction.ASCENDING)
                            .addSnapshotListener { s, _ ->
                                if (s != null) chatMsgs = s.documents.map { ChatMessageItem(it.id, it.getString("senderId") ?: "", it.getString("text") ?: "") }
                            }
                        onDispose { r.remove() }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth().background(SurfaceDark).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { activeChatUser = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextPrimary) }
                            Text(activeChatUser!!.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        LazyColumn(modifier = Modifier.weight(1f).padding(12.dp)) {
                            items(chatMsgs) { m ->
                                val mine = m.senderId == currentUser.uid
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(if (mine) NeonPurple else CardDark).padding(10.dp)) {
                                        Text(m.text, color = Color.White)
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().background(SurfaceDark).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = chatText, onValueChange = { chatText = it }, placeholder = { Text("Message...") }, modifier = Modifier.weight(1f), singleLine = true)
                            IconButton(onClick = {
                                if (chatText.isNotBlank()) {
                                    db.collection("chats").document(chatId).collection("messages").add(hashMapOf("senderId" to currentUser.uid, "text" to chatText.trim(), "timestamp" to System.currentTimeMillis()))
                                    chatText = ""
                                }
                            }) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = CyberCyan) }
                        }
                    }
                }
                else -> when (selectedTab) {
                    0 -> Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(SurfaceDark).padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PivoBrandLogo(size = 30, showOrbit = false)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("PIVO", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp, color = TextPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(CardDark).border(1.dp, GoldCoin, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FloatingRewardCoin(size = 16)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${currentUser.coins}", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                IconButton(onClick = {
                                    val now = System.currentTimeMillis()
                                    db.collection("live_streams").add(hashMapOf("hostId" to currentUser.uid, "hostName" to currentUser.name, "hostUsername" to currentUser.username, "hostPhoto" to currentUser.photoData, "isLive" to true, "timestamp" to now))
                                        .addOnSuccessListener { activeLiveStream = LiveStreamItem(it.id, currentUser.uid, currentUser.name, currentUser.username, currentUser.photoData) }
                                }) { Icon(Icons.Filled.Videocam, contentDescription = null, tint = CyberPink) }
                                IconButton(onClick = { selectedTab = 1 }) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = CyberCyan) }
                            }
                        }

                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                LazyRow(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    item {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { showCreateSheet = true }) {
                                            PivoAvatar(currentUser.photoData, currentUser.name.ifEmpty { "P" }, 62, Brush.linearGradient(listOf(NeonPurple, CyberCyan)))
                                            Text("Your Story", color = TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                    items(liveStreams) { s ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { activeLiveStream = s }) {
                                            PivoAvatar(s.hostPhoto, s.hostName, 62, Brush.linearGradient(listOf(CyberPink, Color.Red)))
                                            Text("LIVE", color = CyberPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    items(stories) { st ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { activeStory = st }) {
                                            PivoAvatar(st.imageData, st.authorName, 62, Brush.linearGradient(listOf(CyberPink, NeonPurple, GoldCoin)))
                                            Text(st.username.take(10), color = TextPrimary, fontSize = 11.sp)
                                        }
                                    }
                                }
                                HorizontalDivider(color = CardBorder)
                            }
                            items(posts, key = { it.id }) { post ->
                                val liked = currentUser.uid in post.likes
                                var heart by remember { mutableStateOf(false) }
                                LaunchedEffect(heart) { if (heart) { delay(600); heart = false } }
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(SurfaceDark)) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        PivoAvatar(post.authorPhoto, post.authorName.ifEmpty { "U" }, 38)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(post.username.ifEmpty { post.authorName }, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        if (post.isOfficial) { Spacer(modifier = Modifier.width(4.dp)); OfficialVerifiedBadge(15) }
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 420.dp).background(VoidBlack)
                                            .pointerInput(post.id) {
                                                detectTapGestures(onDoubleTap = {
                                                    heart = true
                                                    if (!liked) db.collection("posts").document(post.id).update("likes", FieldValue.arrayUnion(currentUser.uid))
                                                })
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (post.imageData.startsWith("http")) {
                                            AsyncImage(model = post.imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 420.dp))
                                        }
                                        if (heart) Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberPink, modifier = Modifier.size(84.dp))
                                    }
                                    Row(modifier = Modifier.padding(horizontal = 8.dp)) {
                                        IconButton(onClick = {
                                            val ref = db.collection("posts").document(post.id)
                                            if (liked) ref.update("likes", FieldValue.arrayRemove(currentUser.uid)) else ref.update("likes", FieldValue.arrayUnion(currentUser.uid))
                                        }) { Icon(if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = null, tint = if (liked) CyberPink else TextPrimary) }
                                        IconButton(onClick = { activeCommentPost = post }) { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = TextPrimary) }
                                    }
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                        Text("${post.likes.size} likes", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (post.caption.isNotBlank()) Text("${post.username}: ${post.caption}", color = TextPrimary, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                    1 -> Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text("Creators & Direct Chat", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(allUsers.filter { it.uid != currentUser.uid }) { u ->
                                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceDark).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PivoAvatar(u.photoData, u.name.ifEmpty { "U" }, 44)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("@${u.username}", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    Button(onClick = { activeChatUser = u }, colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)) { Text("Chat") }
                                }
                            }
                        }
                    }
                    3 -> {
                        if (posts.isEmpty()) Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No Reels yet", color = TextSecondary) }
                        else {
                            val pager = rememberPagerState(pageCount = { posts.size })
                            VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { p ->
                                val post = posts[p]
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (post.imageData.startsWith("http")) AsyncImage(model = post.imageData, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                                        Text("@${post.username}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(post.caption, color = Color.White, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        var isSpinning by remember { mutableStateOf(false) }
                        var spinAngle by remember { mutableFloatStateOf(0f) }
                        val rot by animateFloatAsState(spinAngle, tween(2400, easing = FastOutSlowInEasing), label = "spin")
                        val canSpin = (System.currentTimeMillis() - currentUser.lastSpinTime) >= SPIN_COOLDOWN_MS

                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("@${currentUser.username}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                IconButton(onClick = onLogout) { Icon(Icons.Filled.Logout, contentDescription = null, tint = CyberPink) }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            PivoAvatar(currentUser.photoData, currentUser.name.ifEmpty { "P" }, 88, Brush.linearGradient(listOf(NeonPurple, CyberPink, CyberCyan)))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(currentUser.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceDark).padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("${posts.count { it.authorId == currentUser.uid }}", color = TextPrimary, fontWeight = FontWeight.Bold); Text("Posts", color = TextSecondary, fontSize = 12.sp) }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("${currentUser.coins}", color = GoldCoin, fontWeight = FontWeight.ExtraBold); Text("PIVO Coins", color = GoldCoin, fontSize = 12.sp) }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), border = BorderStroke(1.dp, NeonPurple), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Daily Cosmic Spin Wheel", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(if (canSpin) "1 Free Spin available today!" else "Aaj ka spin ho chuka hai • Kal phir aayein", color = if (canSpin) CyberCyan else TextSecondary, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Box(
                                        modifier = Modifier.size(120.dp).rotate(rot).clip(CircleShape)
                                            .background(Brush.sweepGradient(listOf(NeonPurple, CyberPink, GoldCoin, CyberCyan, NeonPurple)))
                                            .border(3.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) { FloatingRewardCoin(44) }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = {
                                            if (!canSpin || isSpinning) return@Button
                                            isSpinning = true
                                            val reward = listOf(10, 20, 25, 50, 15).random()
                                            spinAngle += 1080f + Random.nextInt(0, 360)
                                            grantAntiSpamCoins(db, currentUser, reward, isSpin = true) { ok, msg, newCoins ->
                                                isSpinning = false
                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                if (ok) onUpdateProfile(currentUser.copy(coins = newCoins, lastSpinTime = System.currentTimeMillis()))
                                            }
                                        },
                                        enabled = canSpin && !isSpinning,
                                        colors = ButtonDefaults.buttonColors(containerColor = if (canSpin) GoldCoin else CardDark),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text(if (canSpin) "SPIN & WIN COINS" else "LOCKED (24H COOLDOWN)", color = if (canSpin) VoidBlack else TextSecondary, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeCommentPost != null) {
                var cmts by remember { mutableStateOf<List<CommentItem>>(emptyList()) }
                var cText by remember { mutableStateOf("") }
                DisposableEffect(activeCommentPost!!.id) {
                    val r = db.collection("posts").document(activeCommentPost!!.id).collection("comments").orderBy("timestamp", Query.Direction.ASCENDING)
                        .addSnapshotListener { s, _ -> if (s != null) cmts = s.documents.map { CommentItem(it.id, it.getString("userId") ?: "", it.getString("username") ?: "", it.getString("text") ?: "") } }
                    onDispose { r.remove() }
                }
                ModalBottomSheet(onDismissRequest = { activeCommentPost = null }, containerColor = SurfaceDark) {
                    Column(modifier = Modifier.fillMaxWidth().height(380.dp).padding(16.dp)) {
                        Text("Comments", color = TextPrimary, fontWeight = FontWeight.Bold)
                        LazyColumn(modifier = Modifier.weight(1f)) { items(cmts) { Text("${it.username}: ${it.text}", color = TextPrimary, modifier = Modifier.padding(vertical = 4.dp)) } }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = cText, onValueChange = { cText = it }, placeholder = { Text("Comment...") }, modifier = Modifier.weight(1f), singleLine = true)
                            IconButton(onClick = {
                                if (cText.isNotBlank()) {
                                    db.collection("posts").document(activeCommentPost!!.id).collection("comments").add(hashMapOf("userId" to currentUser.uid, "username" to currentUser.username, "text" to cText.trim(), "timestamp" to System.currentTimeMillis()))
                                    cText = ""
                                }
                            }) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = NeonPurple) }
                        }
                    }
                }
            }

            if (showCreateSheet) {
                var pickedUri by remember { mutableStateOf<Uri?>(null) }
                var cap by remember { mutableStateOf("") }
                var isStory by remember { mutableStateOf(false) }
                var uploading by remember { mutableStateOf(false) }
                val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { if (it != null) pickedUri = it }

                ModalBottomSheet(onDismissRequest = { if (!uploading) showCreateSheet = false }, containerColor = SurfaceDark) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isStory) "New 24h Story" else "New Post / Reel", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { isStory = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (!isStory) NeonPurple else CardDark)) { Text("Post / Reel") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = { isStory = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (isStory) CyberPink else CardDark)) { Text("Story") }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp)).background(CardDark).clickable { picker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (pickedUri != null) AsyncImage(model = pickedUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else Text("Tap to select Photo", color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(value = cap, onValueChange = { cap = it }, placeholder = { Text("Caption...") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val u = pickedUri ?: return@Button
                                val now = System.currentTimeMillis()
                                if (isStory && now - currentUser.lastStoryTime < STORY_COOLDOWN_MS) {
                                    Toast.makeText(context, "Anti-Spam: 30s wait karein!", Toast.LENGTH_SHORT).show(); return@Button
                                }
                                if (!isStory && now - currentUser.lastPostTime < POST_COOLDOWN_MS) {
                                    Toast.makeText(context, "Anti-Spam: 45s wait karein!", Toast.LENGTH_SHORT).show(); return@Button
                                }
                                uploading = true
                                scope.launch {
                                    val url = uploadImageToCloudinary(context, u)
                                    if (url.isBlank()) {
                                        uploading = false
                                        Toast.makeText(context, "Upload failed!", Toast.LENGTH_SHORT).show()
                                        return@launch
                                    }
                                    if (isStory) {
                                        db.collection("stories").add(hashMapOf("authorId" to currentUser.uid, "authorName" to currentUser.name, "username" to currentUser.username, "imageData" to url, "caption" to cap.trim(), "timestamp" to now))
                                            .addOnSuccessListener {
                                                onUpdateProfile(currentUser.copy(lastStoryTime = now))
                                                uploading = false; showCreateSheet = false
                                            }
                                    } else {
                                        db.collection("posts").add(hashMapOf("authorId" to currentUser.uid, "authorName" to currentUser.name, "username" to currentUser.username, "authorPhoto" to currentUser.photoData, "isOfficial" to currentUser.isOfficialBadge, "imageData" to url, "caption" to cap.trim(), "likes" to emptyList<String>(), "commentsCount" to 0, "timestamp" to now))
                                            .addOnSuccessListener {
                                                onUpdateProfile(currentUser.copy(lastPostTime = now))
                                                uploading = false; showCreateSheet = false
                                            }
                                    }
                                }
                            },
                            enabled = !uploading,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                        ) {
                            Text(if (uploading) "Uploading..." else "Publish Now", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}
