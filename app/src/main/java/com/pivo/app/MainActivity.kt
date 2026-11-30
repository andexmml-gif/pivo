package com.pivo.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.EditText
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.Query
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
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// --- APP VERSION, ADMIN & CLOUDINARY CONFIG ---
const val CURRENT_APP_VERSION_CODE = 2
const val ADMIN_USERNAME = "rahul"
const val CLOUDINARY_CLOUD_NAME = "ucynovvt"
const val CLOUDINARY_UPLOAD_PRESET = "pivo_preset"

// --- COSMIC GALAXY PALETTE ---
val VoidBlack = Color(0xFF04040A)
val CosmicSurface = Color(0xFF0E0E1A)
val CosmicCard = Color(0xFF151526)
val NeonPurple = Color(0xFF9D4EDD)
val CyberPink = Color(0xFFFF2A85)
val ElectricBlue = Color(0xFF00E5FF)
val GoldCoin = Color(0xFFFFD166)
val EmeraldGreen = Color(0xFF10B981)
val TextPrimary = Color(0xFFF8F9FA)
val TextMuted = Color(0xFF94A3B8)

val CosmicGradient = Brush.linearGradient(listOf(NeonPurple, CyberPink, ElectricBlue))
val NeonButtonGradient = Brush.horizontalGradient(listOf(NeonPurple, CyberPink))
val GoldGradient = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), GoldCoin))

// --- DATA MODELS ---
data class PivoUser(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val bio: String = "",
    val website: String = "",
    val avatarUrl: String = "",
    val isVerified: Boolean = false,
    val verificationRequested: Boolean = false,
    val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList(),
    val coins: Int = 0,
    val isPrivate: Boolean = false,
    val deviceId: String = "",
    val boundUpi: String = "",
    val lastSpinTimestamp: Long = 0L,
    val dailyRewardedPosts: Int = 0
)

data class AppUpdateInfo(
    val versionCode: Int = CURRENT_APP_VERSION_CODE,
    val versionName: String = "2.0",
    val apkUrl: String = "",
    val releaseNotes: String = ""
)

data class PivoStory(
    val id: String = "",
    val authorUid: String = "",
    val author: String = "",
    val authorAvatar: String = "",
    val mediaUrl: String = "",
    val caption: String = "",
    val viewedBy: List<String> = emptyList(),
    val expiresAt: Long = 0L
)

data class PostComment(
    val id: String = UUID.randomUUID().toString(),
    val username: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class PivoPost(
    val id: String = UUID.randomUUID().toString(),
    val authorUid: String = "",
    val author: String = "",
    val authorAvatar: String = "",
    val location: String = "India",
    val caption: String = "",
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val isReel: Boolean = false,
    val filterIndex: Int = 0,
    val likedBy: List<String> = emptyList(),
    val commentsCount: Int = 0,
    val gradientIndex: Int = 0
)

data class PivoNotification(
    val id: String = "",
    val text: String = "",
    val type: String = "like",
    val timestamp: Long = 0L
)

data class WithdrawalItem(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val upiId: String = "",
    val coinsUsed: Int = 0,
    val amountInr: Int = 0,
    val status: String = "Admin Review"
)

data class ChatThread(
    val id: String = "",
    val title: String = "",
    val lastMessage: String = "",
    val isGroup: Boolean = false,
    val avatarUrl: String = "",
    val isVerified: Boolean = false
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val isSticker: Boolean = false,
    val liked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@SuppressLint("HardwareIds")
fun getDeviceFingerprint(context: Context): String {
    return runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown_device"
    }.getOrDefault("unknown_device")
}

// --- 100% FREE PERMANENT CLOUDINARY UPLOADER (NEVER EXPIRES OR DISAPPEARS) ---
suspend fun uploadPermanentMedia(
    context: Context,
    uri: Uri,
    folder: String
): String = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@withContext uri.toString()

        val boundary = "Boundary-${System.currentTimeMillis()}"
        val url = URL("https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/auto/upload")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 30000
            readTimeout = 30000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }

        DataOutputStream(conn.outputStream).use { out ->
            out.writeBytes("--$boundary\r\n")
            out.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n")
            out.writeBytes("$CLOUDINARY_UPLOAD_PRESET\r\n")

            out.writeBytes("--$boundary\r\n")
            out.writeBytes("Content-Disposition: form-data; name=\"folder\"\r\n\r\n")
            out.writeBytes("pivo/$folder\r\n")

            out.writeBytes("--$boundary\r\n")
            out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"pivo_${System.currentTimeMillis()}\"\r\n")
            out.writeBytes("Content-Type: application/octet-stream\r\n\r\n")
            out.write(bytes)
            out.writeBytes("\r\n--$boundary--\r\n")
        }

        val response = conn.inputStream.bufferedReader().use { it.readText() }
        JSONObject(response).getString("secure_url")
    }.getOrElse {
        runCatching {
            val dest = File(context.filesDir, "perm_${System.currentTimeMillis()}")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(dest).toString()
        }.getOrDefault(uri.toString())
    }
}

// --- CHECK & CLAIM PRIMARY EARNING LOCK FOR THIS DEVICE ---
suspend fun canDeviceEarnCoins(db: FirebaseFirestore?, deviceId: String, uid: String): Boolean {
    if (db == null) return true
    return runCatching {
        val lockRef = db.collection("device_earning_locks").document(deviceId)
        val snap = lockRef.get().await()
        if (!snap.exists()) {
            lockRef.set(mapOf("primaryUid" to uid, "lockedAt" to System.currentTimeMillis())).await()
            true
        } else {
            val primaryUid = snap.getString("primaryUid") ?: ""
            primaryUid == uid
        }
    }.getOrDefault(true)
}

// --- DIRECT IN-APP APK DOWNLOADER & INSTALLER ---
fun downloadAndInstallApk(context: Context, apkUrl: String, versionName: String) {
    if (!apkUrl.startsWith("http")) {
        Toast.makeText(context, "Invalid APK download link!", Toast.LENGTH_SHORT).show()
        return
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(context, "Allow 'Install unknown apps' for PIVO first!", Toast.LENGTH_LONG).show()
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return
    }

    Toast.makeText(context, "Downloading PIVO v$versionName in background...", Toast.LENGTH_LONG).show()
    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val request = DownloadManager.Request(Uri.parse(apkUrl))
        .setTitle("PIVO v$versionName Update")
        .setDescription("Downloading latest PIVO app update...")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "PIVO_v$versionName.apk")

    val downloadId = dm.enqueue(request)
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            if (id == downloadId) {
                runCatching { ctx.unregisterReceiver(this) }
                val apkUri = dm.getUriForDownloadedFile(downloadId)
                if (apkUri != null) {
                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(apkUri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    ctx.startActivity(installIntent)
                }
            }
        }
    }
    ContextCompat.registerReceiver(
        context,
        receiver,
        IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
        ContextCompat.RECEIVER_EXPORTED
    )
}

fun getFilterColorMatrix(index: Int): ColorFilter? {
    return when (index) {
        1 -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.65f) })
        2 -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
            1.15f, 0.1f, 0f, 0f, 12f,
            0f, 1.05f, 0f, 0f, 6f,
            0f, 0f, 0.85f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )))
        3 -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        else -> null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            val db = FirebaseFirestore.getInstance()
            db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
        }
        enableEdgeToEdge()
        setContent {
            PivoCosmicApp()
        }
    }
}

// --- HEAVY ORBITAL PIVO LAUNCH SPLASH ANIMATION ---
@Composable
fun PivoOrbitalSplashAnimation(onFinished: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "splash")
    val ring1Angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "r1"
    )
    val ring2Angle by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "r2"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val warpProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "warp"
    )

    var showText by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(350)
        showText = true
        delay(1900)
        onFinished()
    }

    val warpAngles = remember { List(36) { it * 10f } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.35f), CyberPink.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(cx, cy)
            )

            warpAngles.forEachIndexed { idx, deg ->
                val rad = Math.toRadians(deg.toDouble())
                val offsetFactor = ((warpProgress + (idx % 5) * 0.2f) % 1f)
                val innerR = 90f + offsetFactor * (size.width * 0.45f)
                val outerR = innerR + 38f * offsetFactor
                drawLine(
                    color = if (idx % 2 == 0) ElectricBlue.copy(alpha = 0.7f * offsetFactor) else CyberPink.copy(alpha = 0.7f * offsetFactor),
                    start = Offset(cx + (cos(rad) * innerR).toFloat(), cy + (sin(rad) * innerR).toFloat()),
                    end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }

            drawArc(
                brush = Brush.sweepGradient(listOf(Color.Transparent, ElectricBlue, NeonPurple, Color.Transparent)),
                startAngle = ring1Angle,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(cx - 175f, cy - 175f),
                size = androidx.compose.ui.geometry.Size(350f, 350f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(listOf(Color.Transparent, CyberPink, GoldCoin, Color.Transparent)),
                startAngle = ring2Angle,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(cx - 140f, cy - 140f),
                size = androidx.compose.ui.geometry.Size(280f, 280f),
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            val satRad = Math.toRadians(ring1Angle.toDouble())
            drawCircle(
                color = ElectricBlue,
                radius = 9f,
                center = Offset(cx + (cos(satRad) * 175f).toFloat(), cy + (sin(satRad) * 175f).toFloat())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(pulse)
                    .shadow(24.dp, CircleShape, ambientColor = CyberPink, spotColor = ElectricBlue)
                    .clip(CircleShape)
                    .background(CosmicGradient)
                    .padding(3.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().clip(CircleShape).background(VoidBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Text("P", fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, color = CyberPink)
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            AnimatedVisibility(
                visible = showText,
                enter = fadeIn(tween(600)) + scaleIn(initialScale = 0.8f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "✦ P I V O ✦",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        letterSpacing = 6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "COSMIC SOCIAL • MADE IN INDIA 🇮🇳",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PivoCosmicApp() {
    val context = LocalContext.current
    val deviceId = remember { getDeviceFingerprint(context) }
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    var showSplash by remember { mutableStateOf(true) }
    var bgThemeIndex by remember { mutableIntStateOf(0) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var dismissUpdateDialog by remember { mutableStateOf(false) }

    var currentUser by remember {
        mutableStateOf<PivoUser?>(
            auth?.currentUser?.let {
                val uname = it.email?.substringBefore("@")?.lowercase() ?: "user"
                PivoUser(
                    uid = it.uid,
                    username = uname,
                    fullName = uname,
                    isVerified = (uname == ADMIN_USERNAME),
                    deviceId = deviceId
                )
            }
        )
    }

    // Listen for In-App OTA Updates
    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("app_config").document("latest_update").addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    val code = (doc.getLong("versionCode") ?: 0L).toInt()
                    val vName = doc.getString("versionName") ?: "2.0"
                    val url = doc.getString("apkUrl") ?: ""
                    val notes = doc.getString("releaseNotes") ?: "New features and bug fixes!"
                    if (code > CURRENT_APP_VERSION_CODE && url.isNotBlank()) {
                        availableUpdate = AppUpdateInfo(code, vName, url, notes)
                    }
                }
            }
            onDispose { reg.remove() }
        }
    }

    // Listen to current user profile live
    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid.isNullOrBlank() || db == null) {
            onDispose { }
        } else {
            val reg = db.collection("pivo_users").document(uid).addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val followers = (doc.get("followersList") as? List<String>) ?: emptyList()
                    @Suppress("UNCHECKED_CAST")
                    val following = (doc.get("followingList") as? List<String>) ?: emptyList()
                    val uname = doc.getString("username") ?: currentUser!!.username

                    currentUser = currentUser?.copy(
                        username = uname,
                        fullName = doc.getString("fullName") ?: currentUser!!.fullName,
                        bio = doc.getString("bio") ?: "",
                        website = doc.getString("website") ?: "",
                        avatarUrl = doc.getString("avatarUrl") ?: "",
                        isVerified = (doc.getBoolean("isVerified") ?: false) || (uname == ADMIN_USERNAME),
                        verificationRequested = doc.getBoolean("verificationRequested") ?: false,
                        followersList = followers,
                        followingList = following,
                        coins = (doc.getLong("coins") ?: 0L).toInt(),
                        isPrivate = doc.getBoolean("isPrivate") ?: false,
                        boundUpi = doc.getString("boundUpi") ?: "",
                        lastSpinTimestamp = doc.getLong("lastSpinTimestamp") ?: 0L,
                        dailyRewardedPosts = (doc.getLong("dailyRewardedPosts") ?: 0L).toInt()
                    )
                }
            }
            onDispose { reg.remove() }
        }
    }

    if (showSplash) {
        PivoOrbitalSplashAnimation(onFinished = { showSplash = false })
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        HeavyLiveInteractiveBackground(themeIndex = bgThemeIndex)

        if (availableUpdate != null && !dismissUpdateDialog) {
            val upd = availableUpdate!!
            AlertDialog(
                onDismissRequest = { dismissUpdateDialog = true },
                containerColor = CosmicCard,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = ElectricBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PIVO v${upd.versionName} Available 🚀", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text("What's New:", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(upd.releaseNotes, color = TextPrimary, fontSize = 13.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            downloadAndInstallApk(context, upd.apkUrl, upd.versionName)
                            dismissUpdateDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("Update Inside App ⚡", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { dismissUpdateDialog = true }) {
                        Text("Later", color = TextMuted)
                    }
                }
            )
        }

        if (currentUser == null) {
            CosmicAuthScreen(
                auth = auth,
                db = db,
                deviceId = deviceId,
                onAuthenticated = { user -> currentUser = user }
            )
        } else {
            PivoMainExperience(
                user = currentUser!!,
                db = db,
                bgThemeIndex = bgThemeIndex,
                onChangeBgTheme = { bgThemeIndex = it },
                onUpdateUser = { updated ->
                    currentUser = updated
                    db?.collection("pivo_users")?.document(updated.uid)?.set(
                        mapOf(
                            "uid" to updated.uid,
                            "username" to updated.username,
                            "fullName" to updated.fullName,
                            "bio" to updated.bio,
                            "website" to updated.website,
                            "avatarUrl" to updated.avatarUrl,
                            "isVerified" to (updated.isVerified || updated.username == ADMIN_USERNAME),
                            "verificationRequested" to updated.verificationRequested,
                            "followersList" to updated.followersList,
                            "followingList" to updated.followingList,
                            "coins" to updated.coins,
                            "isPrivate" to updated.isPrivate,
                            "deviceId" to updated.deviceId,
                            "boundUpi" to updated.boundUpi,
                            "lastSpinTimestamp" to updated.lastSpinTimestamp,
                            "dailyRewardedPosts" to updated.dailyRewardedPosts
                        )
                    )
                },
                onLogout = {
                    auth?.signOut()
                    currentUser = null
                }
            )
        }
    }
}

// --- HEAVY 60FPS LIVE GRAPHICS BACKGROUND ---
@Composable
fun HeavyLiveInteractiveBackground(themeIndex: Int) {
    if (themeIndex == 2) return

    var parallaxOffset by remember { mutableStateOf(Offset.Zero) }
    var tapSparkle by remember { mutableStateOf<Offset?>(null) }

    val stars = remember {
        List(120) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.8f + 0.8f)
        }
    }
    val orbs = remember {
        List(8) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 34f + 16f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "heavy_bg")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle"
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(tween(5500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val meteorProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "meteor"
    )
    val orbPulse by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb"
    )

    val glow1 = if (themeIndex == 1) ElectricBlue else NeonPurple
    val glow2 = if (themeIndex == 1) EmeraldGreen else CyberPink
    val glow3 = if (themeIndex == 1) NeonPurple else ElectricBlue

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { _, drag ->
                    parallaxOffset = Offset(
                        (parallaxOffset.x + drag.x * 0.3f).coerceIn(-80f, 80f),
                        (parallaxOffset.y + drag.y * 0.3f).coerceIn(-80f, 80f)
                    )
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset -> tapSparkle = offset }
            }
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow1.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(size.width * 0.85f + drift + parallaxOffset.x, size.height * 0.14f + parallaxOffset.y),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow2.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(size.width * 0.15f - drift + parallaxOffset.x, size.height * 0.76f + parallaxOffset.y),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow3.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.5f + parallaxOffset.x * 0.5f, size.height * 0.45f - drift),
                radius = size.width * 0.7f
            )
        )

        orbs.forEachIndexed { idx, (ox, oy, baseR) ->
            val r = baseR * orbPulse
            val cx = (ox * size.width + drift * (if (idx % 2 == 0) 0.8f else -0.8f) + parallaxOffset.x)
            val cy = (oy * size.height + parallaxOffset.y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (idx % 2 == 0) glow1 else glow2).copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )
        }

        stars.forEachIndexed { idx, (x, y, radius) ->
            val alpha = if (idx % 2 == 0) twinkle else (1.18f - twinkle).coerceIn(0.2f, 0.95f)
            val depth = (idx % 3 + 1) * 0.4f
            val px = ((x * size.width) + parallaxOffset.x * depth + size.width) % size.width
            val py = ((y * size.height) + parallaxOffset.y * depth + size.height) % size.height
            drawCircle(
                color = if (idx % 7 == 0) ElectricBlue.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(px, py)
            )
        }

        val m1Start = Offset(size.width * (1.1f - meteorProgress * 1.3f), size.height * (0.05f + meteorProgress * 0.45f))
        val m1End = Offset(m1Start.x + 85f, m1Start.y - 45f)
        drawLine(
            brush = Brush.linearGradient(listOf(ElectricBlue, Color.Transparent), start = m1Start, end = m1End),
            start = m1Start,
            end = m1End,
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )

        val m2Prog = (meteorProgress + 0.5f) % 1f
        val m2Start = Offset(size.width * (1.05f - m2Prog * 1.2f), size.height * (0.45f + m2Prog * 0.45f))
        val m2End = Offset(m2Start.x + 70f, m2Start.y - 38f)
        drawLine(
            brush = Brush.linearGradient(listOf(CyberPink, Color.Transparent), start = m2Start, end = m2End),
            start = m2Start,
            end = m2End,
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )

        tapSparkle?.let { spark ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = 0.5f), CyberPink.copy(alpha = 0.2f), Color.Transparent),
                    center = spark,
                    radius = 120f
                ),
                radius = 120f,
                center = spark
            )
        }
    }
}

// --- VERIFIED BADGE + AVATAR ---
@Composable
fun VerifiedBadge(sizeDp: Int = 15) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified",
        tint = ElectricBlue,
        modifier = Modifier.size(sizeDp.dp)
    )
}

@Composable
fun CosmicAvatar(
    name: String,
    avatarUrl: String = "",
    sizeDp: Int = 40,
    onClick: (() -> Unit)? = null
) {
    val initial = name.firstOrNull()?.uppercase() ?: "P"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(CosmicGradient)
            .padding(2.5.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clip(CircleShape).background(VoidBlack),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
                Text(
                    initial,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = (sizeDp * 0.42).sp
                )
            }
        }
    }
}

// --- LOGIN / SIGNUP SCREEN (MULTIPLE ACCOUNTS ALLOWED ON 1 PHONE) ---
@Composable
fun CosmicAuthScreen(
    auth: FirebaseAuth?,
    db: FirebaseFirestore?,
    deviceId: String,
    onAuthenticated: (PivoUser) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .shadow(16.dp, CircleShape, ambientColor = CyberPink, spotColor = NeonPurple)
                .clip(CircleShape)
                .background(CosmicGradient)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.fillMaxSize().clip(CircleShape).background(VoidBlack),
                contentAlignment = Alignment.Center
            ) {
                Text("P", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = CyberPink)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("✦ PIVO", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, letterSpacing = 4.sp)
        Text("Made in India 🇮🇳", fontSize = 12.sp, color = TextMuted)

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (isSignUp) "Create Account" else "Welcome Back",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Multi-Account Supported • 1 Primary Earning ID per Phone 🛡️", color = ElectricBlue, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = CyberPink,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (6+ chars)", color = TextMuted) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (!email.contains("@") || password.length < 6) {
                            Toast.makeText(context, "Valid email aur 6+ char password daalo", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (auth == null) {
                            Toast.makeText(context, "Firebase Auth not configured", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        loading = true
                        if (isSignUp) {
                            auth.createUserWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { res ->
                                    loading = false
                                    if (res.isSuccessful) {
                                        val u = res.result?.user
                                        val uname = email.substringBefore("@").lowercase()
                                        val isAdmin = (uname == ADMIN_USERNAME)
                                        val newUser = PivoUser(
                                            uid = u?.uid ?: UUID.randomUUID().toString(),
                                            username = uname,
                                            fullName = uname,
                                            isVerified = isAdmin,
                                            coins = 0,
                                            deviceId = deviceId
                                        )
                                        db?.collection("pivo_users")?.document(newUser.uid)?.set(
                                            mapOf(
                                                "uid" to newUser.uid,
                                                "username" to newUser.username,
                                                "fullName" to newUser.fullName,
                                                "bio" to "",
                                                "website" to "",
                                                "avatarUrl" to "",
                                                "isVerified" to isAdmin,
                                                "verificationRequested" to false,
                                                "followersList" to emptyList<String>(),
                                                "followingList" to emptyList<String>(),
                                                "coins" to 0,
                                                "deviceId" to deviceId,
                                                "createdAt" to System.currentTimeMillis()
                                            )
                                        )
                                        onAuthenticated(newUser)
                                    } else {
                                        Toast.makeText(context, res.exception?.localizedMessage ?: "Signup failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        } else {
                            auth.signInWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { res ->
                                    loading = false
                                    if (res.isSuccessful) {
                                        val u = res.result?.user
                                        val uname = email.substringBefore("@").lowercase()
                                        onAuthenticated(
                                            PivoUser(
                                                uid = u?.uid ?: UUID.randomUUID().toString(),
                                                username = uname,
                                                fullName = uname,
                                                isVerified = (uname == ADMIN_USERNAME),
                                                deviceId = deviceId
                                            )
                                        )
                                    } else {
                                        Toast.makeText(context, res.exception?.localizedMessage ?: "Login failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(NeonButtonGradient, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (loading) "Entering Cosmos..." else if (isSignUp) "Create Account" else "Login",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { isSignUp = !isSignUp },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        if (isSignUp) "Already have an account? Login" else "Create New / Extra Account",
                        color = ElectricBlue
                    )
                }
            }
        }
    }
}

// --- MAIN EXPERIENCE ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoMainExperience(
    user: PivoUser,
    db: FirebaseFirestore?,
    bgThemeIndex: Int,
    onChangeBgTheme: (Int) -> Unit,
    onUpdateUser: (PivoUser) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showAdminControl by remember { mutableStateOf(false) }
    var showDMs by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var directChatPeer by remember { mutableStateOf<PivoUser?>(null) }
    var activeStory by remember { mutableStateOf<PivoStory?>(null) }
    var activeCommentPost by remember { mutableStateOf<PivoPost?>(null) }
    var shareToDmPost by remember { mutableStateOf<PivoPost?>(null) }
    var followModalTitle by remember { mutableStateOf<String?>(null) }

    val savedPostIds = remember { mutableStateListOf<String>() }
    val allRealUsers = remember { mutableStateListOf<PivoUser>() }
    val posts = remember { mutableStateListOf<PivoPost>() }
    val stories = remember { mutableStateListOf<PivoStory>() }
    val notifications = remember { mutableStateListOf<PivoNotification>() }
    val withdrawals = remember { mutableStateListOf<WithdrawalItem>() }

    val userMap = remember(allRealUsers.size, user.avatarUrl, user.isVerified) {
        val m = allRealUsers.associateBy { it.uid }.toMutableMap()
        m[user.uid] = user
        m
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_users").limit(150).addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val users = snap.documents.mapNotNull { doc ->
                        val uid = doc.getString("uid") ?: doc.id
                        val uname = doc.getString("username") ?: return@mapNotNull null
                        @Suppress("UNCHECKED_CAST")
                        val followers = (doc.get("followersList") as? List<String>) ?: emptyList()
                        @Suppress("UNCHECKED_CAST")
                        val following = (doc.get("followingList") as? List<String>) ?: emptyList()
                        PivoUser(
                            uid = uid,
                            username = uname,
                            fullName = doc.getString("fullName") ?: uname,
                            bio = doc.getString("bio") ?: "",
                            website = doc.getString("website") ?: "",
                            avatarUrl = doc.getString("avatarUrl") ?: "",
                            isVerified = (doc.getBoolean("isVerified") ?: false) || (uname == ADMIN_USERNAME),
                            verificationRequested = doc.getBoolean("verificationRequested") ?: false,
                            followersList = followers,
                            followingList = following
                        )
                    }
                    allRealUsers.clear()
                    allRealUsers.addAll(users)
                }
            }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(60)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        val remote = snap.documents.map { doc ->
                            @Suppress("UNCHECKED_CAST")
                            val likedBy = (doc.get("likedBy") as? List<String>) ?: emptyList()
                            PivoPost(
                                id = doc.id,
                                authorUid = doc.getString("authorUid") ?: "",
                                author = doc.getString("author") ?: "user",
                                authorAvatar = doc.getString("authorAvatar") ?: "",
                                location = doc.getString("location") ?: "India",
                                caption = doc.getString("caption") ?: "",
                                mediaUrl = doc.getString("mediaUrl") ?: "",
                                isVideo = doc.getBoolean("isVideo") ?: false,
                                isReel = doc.getBoolean("isReel") ?: false,
                                filterIndex = (doc.getLong("filterIndex") ?: 0L).toInt(),
                                likedBy = likedBy,
                                commentsCount = (doc.getLong("commentsCount") ?: 0L).toInt(),
                                gradientIndex = (doc.getLong("gradientIndex") ?: 0L).toInt()
                            )
                        }
                        posts.clear()
                        posts.addAll(remote)
                    }
                }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val now = System.currentTimeMillis()
            val reg = db.collection("pivo_stories")
                .whereGreaterThan("expiresAt", now)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        val active = snap.documents.map { doc ->
                            @Suppress("UNCHECKED_CAST")
                            val viewedBy = (doc.get("viewedBy") as? List<String>) ?: emptyList()
                            PivoStory(
                                id = doc.id,
                                authorUid = doc.getString("authorUid") ?: "",
                                author = doc.getString("author") ?: "user",
                                authorAvatar = doc.getString("authorAvatar") ?: "",
                                mediaUrl = doc.getString("mediaUrl") ?: "",
                                caption = doc.getString("caption") ?: "",
                                viewedBy = viewedBy,
                                expiresAt = doc.getLong("expiresAt") ?: 0L
                            )
                        }
                        stories.clear()
                        stories.addAll(active)
                    }
                }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(user.uid, db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_users").document(user.uid)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(30)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        notifications.clear()
                        notifications.addAll(
                            snap.documents.map {
                                PivoNotification(
                                    id = it.id,
                                    text = it.getString("text") ?: "",
                                    type = it.getString("type") ?: "info",
                                    timestamp = it.getLong("timestamp") ?: 0L
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    DisposableEffect(user.uid, user.username, db) {
        if (db == null) onDispose { } else {
            val query = if (user.username == ADMIN_USERNAME) {
                db.collection("withdrawal_requests").orderBy("timestamp", Query.Direction.DESCENDING).limit(50)
            } else {
                db.collection("withdrawal_requests").whereEqualTo("uid", user.uid)
            }
            val reg = query.addSnapshotListener { snap, _ ->
                if (snap != null) {
                    withdrawals.clear()
                    withdrawals.addAll(
                        snap.documents.map { doc ->
                            WithdrawalItem(
                                id = doc.id,
                                uid = doc.getString("uid") ?: "",
                                username = doc.getString("username") ?: "",
                                upiId = doc.getString("upiId") ?: "",
                                coinsUsed = (doc.getLong("coinsUsed") ?: 0L).toInt(),
                                amountInr = (doc.getLong("amountInr") ?: 0L).toInt(),
                                status = doc.getString("status") ?: "Admin Review"
                            )
                        }
                    )
                }
            }
            onDispose { reg.remove() }
        }
    }

    fun sendNotification(targetUid: String, text: String, type: String) {
        if (targetUid.isBlank() || targetUid == user.uid || db == null) return
        db.collection("pivo_users").document(targetUid)
            .collection("notifications")
            .add(mapOf("text" to text, "type" to type, "timestamp" to System.currentTimeMillis()))
    }

    fun toggleLikePost(post: PivoPost) {
        if (db == null) return
        val postRef = db.collection("pivo_posts").document(post.id)
        if (post.likedBy.contains(user.uid)) {
            postRef.update("likedBy", FieldValue.arrayRemove(user.uid))
        } else {
            postRef.update("likedBy", FieldValue.arrayUnion(user.uid))
            sendNotification(post.authorUid, "@${user.username} liked your post ❤️", "like")
        }
    }

    fun toggleFollowRealUser(targetUid: String) {
        if (targetUid.isBlank() || targetUid == user.uid || db == null) return
        val currentlyFollowing = user.followingList.contains(targetUid)
        val myRef = db.collection("pivo_users").document(user.uid)
        val targetRef = db.collection("pivo_users").document(targetUid)

        if (currentlyFollowing) {
            myRef.update("followingList", FieldValue.arrayRemove(targetUid))
            targetRef.update("followersList", FieldValue.arrayRemove(user.uid))
        } else {
            myRef.update("followingList", FieldValue.arrayUnion(targetUid))
            targetRef.update("followersList", FieldValue.arrayUnion(user.uid))
            sendNotification(targetUid, "@${user.username} started following you 👤", "follow")
        }
    }

    fun toggleSavePost(postId: String) {
        if (savedPostIds.contains(postId)) savedPostIds.remove(postId) else savedPostIds.add(postId)
    }

    if (activeStory != null) {
        val st = activeStory!!
        LaunchedEffect(st.id) {
            if (!st.viewedBy.contains(user.uid)) {
                db?.collection("pivo_stories")?.document(st.id)
                    ?.update("viewedBy", FieldValue.arrayUnion(user.uid))
            }
        }
        StoryViewerOverlay(
            story = st,
            currentUser = user,
            onSendStoryReply = { replyText ->
                if (st.authorUid.isNotBlank() && st.authorUid != user.uid) {
                    val roomId = listOf(user.uid, st.authorUid).sorted().joinToString("_")
                    db?.collection("pivo_chats")?.document(roomId)
                        ?.collection("messages")
                        ?.add(
                            mapOf(
                                "sender" to user.username,
                                "text" to "Replied to your story: $replyText",
                                "mediaUrl" to st.mediaUrl,
                                "isSticker" to false,
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                    sendNotification(st.authorUid, "@${user.username} replied to your story: $replyText", "story")
                }
            },
            onClose = { activeStory = null }
        )
        return
    }

    if (shareToDmPost != null) {
        val postToShare = shareToDmPost!!
        val friends = allRealUsers.filter { it.uid != user.uid }
        ModalBottomSheet(onDismissRequest = { shareToDmPost = null }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
                Text("Send Post to Friend in DM", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))
                if (friends.isEmpty()) {
                    Text("No other users on PIVO yet to share with.", color = TextMuted, fontSize = 13.sp)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(friends) { peer ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CosmicAvatar(name = peer.username, avatarUrl = peer.avatarUrl, sizeDp = 36)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(peer.username, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    if (peer.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedBadge(14)
                                    }
                                }
                                Button(
                                    onClick = {
                                        val roomId = listOf(user.uid, peer.uid).sorted().joinToString("_")
                                        db?.collection("pivo_chats")?.document(roomId)
                                            ?.collection("messages")
                                            ?.add(
                                                mapOf(
                                                    "sender" to user.username,
                                                    "text" to "Shared @${postToShare.author}'s post: ${postToShare.caption}",
                                                    "mediaUrl" to postToShare.mediaUrl,
                                                    "isSticker" to false,
                                                    "liked" to false,
                                                    "timestamp" to System.currentTimeMillis()
                                                )
                                            )
                                        Toast.makeText(context, "Sent to @${peer.username}!", Toast.LENGTH_SHORT).show()
                                        shareToDmPost = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                                ) {
                                    Text("Send", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeCommentPost != null) {
        val post = activeCommentPost!!
        val liveComments = remember { mutableStateListOf<PostComment>() }
        var commentText by remember { mutableStateOf("") }

        DisposableEffect(post.id) {
            if (db == null) onDispose { } else {
                val reg = db.collection("pivo_posts").document(post.id)
                    .collection("comments")
                    .orderBy("timestamp", Query.Direction.ASCENDING)
                    .addSnapshotListener { snap, _ ->
                        if (snap != null) {
                            liveComments.clear()
                            liveComments.addAll(
                                snap.documents.map {
                                    PostComment(
                                        id = it.id,
                                        username = it.getString("username") ?: "",
                                        text = it.getString("text") ?: ""
                                    )
                                }
                            )
                        }
                    }
                onDispose { reg.remove() }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { activeCommentPost = null },
            containerColor = CosmicSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text("Comments (${liveComments.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (liveComments.isEmpty()) {
                        item { Text("No comments yet. Be the first!", color = TextMuted, fontSize = 13.sp) }
                    }
                    items(liveComments) { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CosmicAvatar(name = c.username, sizeDp = 32)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(c.username, color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(c.text, color = TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a comment as ${user.username}...", color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        if (commentText.isNotBlank()) {
                            val txt = commentText.trim()
                            commentText = ""
                            db?.collection("pivo_posts")?.document(post.id)
                                ?.collection("comments")
                                ?.add(mapOf("username" to user.username, "text" to txt, "timestamp" to System.currentTimeMillis()))
                            db?.collection("pivo_posts")?.document(post.id)
                                ?.update("commentsCount", FieldValue.increment(1))
                            sendNotification(post.authorUid, "@${user.username} commented: $txt", "comment")
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post Comment", tint = CyberPink)
                    }
                }
            }
        }
    }

    if (followModalTitle != null) {
        val targetUids = if (followModalTitle == "Following") user.followingList else user.followersList
        val usersToShow = allRealUsers.filter { targetUids.contains(it.uid) }
        AlertDialog(
            onDismissRequest = { followModalTitle = null },
            containerColor = CosmicCard,
            title = { Text(followModalTitle!!, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                if (usersToShow.isEmpty()) {
                    Text(
                        if (followModalTitle == "Following") "You are not following anyone yet." else "No followers yet.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 300.dp)) {
                        items(usersToShow) { u ->
                            val isFollowing = user.followingList.contains(u.uid)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CosmicAvatar(name = u.username, avatarUrl = u.avatarUrl, sizeDp = 36)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(u.username, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    if (u.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedBadge(14)
                                    }
                                }
                                TextButton(onClick = { toggleFollowRealUser(u.uid) }) {
                                    Text(
                                        if (isFollowing) "Following" else "Follow",
                                        color = if (isFollowing) TextMuted else ElectricBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { followModalTitle = null }) {
                    Text("Close", color = CyberPink)
                }
            }
        )
    }

    if (showAdminControl && user.username == ADMIN_USERNAME) {
        AdminControlPanelScreen(
            allUsers = allRealUsers,
            withdrawals = withdrawals,
            db = db,
            onBack = { showAdminControl = false }
        )
        return
    }

    if (showWallet) {
        PivoWalletAndWithdrawalScreen(
            user = user,
            userPostsCount = posts.count { it.authorUid == user.uid },
            withdrawals = withdrawals,
            db = db,
            onUpdateUser = onUpdateUser,
            onOpenAdminPanel = {
                showWallet = false
                showAdminControl = true
            },
            onBack = { showWallet = false }
        )
        return
    }

    if (showSettings) {
        SettingsScreen(
            user = user,
            bgThemeIndex = bgThemeIndex,
            onChangeBgTheme = onChangeBgTheme,
            onUpdateUser = onUpdateUser,
            onOpenAdminPanel = {
                showSettings = false
                showAdminControl = true
            },
            onBack = { showSettings = false },
            onLogout = onLogout
        )
        return
    }

    if (showNotifications) {
        NotificationsScreen(
            notifications = notifications,
            onBack = { showNotifications = false }
        )
        return
    }

    if (showDMs || directChatPeer != null) {
        DirectMessagesAndGroupsScreen(
            currentUser = user,
            realUsers = allRealUsers.filter { it.uid != user.uid },
            initialPeer = directChatPeer,
            db = db,
            onBack = {
                showDMs = false
                directChatPeer = null
            }
        )
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            CosmicBottomBar(
                selectedTab = selectedTab,
                userAvatarUrl = user.avatarUrl,
                username = user.username,
                onSelectTab = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> HomeFeedScreen(
                    user = user,
                    userMap = userMap,
                    posts = posts,
                    stories = stories,
                    savedPostIds = savedPostIds,
                    notificationsCount = notifications.size,
                    onToggleLike = { toggleLikePost(it) },
                    onToggleFollow = { toggleFollowRealUser(it) },
                    onToggleSave = { toggleSavePost(it) },
                    onOpenComments = { activeCommentPost = it },
                    onSharePost = { shareToDmPost = it },
                    onOpenStory = { activeStory = it },
                    onOpenCamera = { selectedTab = 2 },
                    onOpenNotifications = { showNotifications = true },
                    onOpenDMs = { showDMs = true },
                    onOpenWallet = { showWallet = true }
                )
                1 -> ExploreAndSearchScreen(
                    currentUser = user,
                    posts = posts,
                    realUsers = allRealUsers.filter { it.uid != user.uid },
                    onToggleFollow = { toggleFollowRealUser(it) },
                    onMessageUser = { peer -> directChatPeer = peer },
                    onOpenPost = { selectedTab = 0 }
                )
                2 -> InstaStyleCameraScreen(
                    user = user,
                    db = db,
                    onPostCreated = { earnedCoins ->
                        if (earnedCoins > 0) {
                            onUpdateUser(
                                user.copy(
                                    coins = user.coins + earnedCoins,
                                    dailyRewardedPosts = user.dailyRewardedPosts + 1
                                )
                            )
                        }
                        selectedTab = 0
                    },
                    onClose = { selectedTab = 0 }
                )
                3 -> ReelsScreen(
                    currentUser = user,
                    userMap = userMap,
                    reels = posts.filter { it.isReel },
                    onToggleLike = { toggleLikePost(it) },
                    onToggleFollow = { toggleFollowRealUser(it) },
                    onOpenComments = { activeCommentPost = it },
                    onShareReel = { shareToDmPost = it },
                    onCreateReel = { selectedTab = 2 }
                )
                4 -> ProfileScreen(
                    user = user,
                    userPosts = posts.filter { it.authorUid == user.uid },
                    savedPosts = posts.filter { savedPostIds.contains(it.id) },
                    onUpdateUser = onUpdateUser,
                    onOpenSettings = { showSettings = true },
                    onOpenWallet = { showWallet = true },
                    onOpenAdminPanel = { showAdminControl = true },
                    onOpenFollowers = { followModalTitle = "Followers" },
                    onOpenFollowing = { followModalTitle = "Following" }
                )
            }
        }
    }
}

// --- ADMIN CONTROL PANEL (`rahul` ONLY) ---
@Composable
fun AdminControlPanelScreen(
    allUsers: List<PivoUser>,
    withdrawals: List<WithdrawalItem>,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var newVersionCode by remember { mutableStateOf("${CURRENT_APP_VERSION_CODE + 1}") }
    var newVersionName by remember { mutableStateOf("2.1") }
    var newApkUrl by remember { mutableStateOf("") }
    var releaseNotes by remember { mutableStateOf("New features & performance improvements!") }
    var userSearch by remember { mutableStateOf("") }

    val matchingUsers = allUsers.filter {
        it.username.contains(userSearch, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text("👑 Rahul Admin Control", color = GoldCoin, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🚀 Push Direct In-App Update", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Current App VersionCode: $CURRENT_APP_VERSION_CODE", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newVersionCode,
                            onValueChange = { newVersionCode = it.filter { c -> c.isDigit() } },
                            label = { Text("Version Code (e.g. 3)", color = TextMuted) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )
                        OutlinedTextField(
                            value = newVersionName,
                            onValueChange = { newVersionName = it },
                            label = { Text("Version Name", color = TextMuted) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newApkUrl,
                        onValueChange = { newApkUrl = it },
                        label = { Text("Direct APK Download URL (GitHub Release)", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = releaseNotes,
                        onValueChange = { releaseNotes = it },
                        label = { Text("What's New Notes", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val code = newVersionCode.toIntOrNull() ?: 0
                            if (code <= CURRENT_APP_VERSION_CODE || !newApkUrl.startsWith("http")) {
                                Toast.makeText(context, "Higher version code aur valid https APK link daalo!", Toast.LENGTH_LONG).show()
                                return@Button
                            }
                            db?.collection("app_config")?.document("latest_update")?.set(
                                mapOf(
                                    "versionCode" to code,
                                    "versionName" to newVersionName.trim(),
                                    "apkUrl" to newApkUrl.trim(),
                                    "releaseNotes" to releaseNotes.trim(),
                                    "updatedAt" to System.currentTimeMillis()
                                )
                            )
                            Toast.makeText(context, "Update v$newVersionName pushed to all PIVO apps!", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Text("Publish Live App Update ⚡", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("✅ Manual Blue Tick Verification", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Sirf selected creators ko Blue Tick dein", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        placeholder = { Text("Search username...", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    matchingUsers.forEach { u ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CosmicAvatar(name = u.username, avatarUrl = u.avatarUrl, sizeDp = 34)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (u.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            VerifiedBadge(14)
                                        }
                                    }
                                    if (u.verificationRequested && !u.isVerified) {
                                        Text("Requested Blue Tick 🔔", color = GoldCoin, fontSize = 10.sp)
                                    }
                                }
                            }
                            Switch(
                                checked = u.isVerified,
                                onCheckedChange = { checked ->
                                    db?.collection("pivo_users")?.document(u.uid)?.update(
                                        mapOf(
                                            "isVerified" to checked,
                                            "verificationRequested" to false
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("💸 User Withdrawal Requests (${withdrawals.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        items(withdrawals) { w ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("₹${w.amountInr} → ${w.upiId}", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("@${w.username} • ${w.coinsUsed} Coins", color = TextMuted, fontSize = 12.sp)
                    }
                    if (w.status == "Admin Review") {
                        Button(
                            onClick = {
                                db?.collection("withdrawal_requests")?.document(w.id)?.update("status", "Paid ✅")
                                Toast.makeText(context, "Marked Paid!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                        ) {
                            Text("Mark Paid", color = VoidBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    } else {
                        Text(w.status, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// --- BOTTOM NAVIGATION ---
@Composable
fun CosmicBottomBar(
    selectedTab: Int,
    userAvatarUrl: String,
    username: String,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        color = CosmicSurface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(66.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconItem(Icons.Filled.Home, selectedTab == 0) { onSelectTab(0) }
            NavIconItem(Icons.Filled.Search, selectedTab == 1) { onSelectTab(1) }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(14.dp, CircleShape, ambientColor = CyberPink, spotColor = NeonPurple)
                    .clip(CircleShape)
                    .background(CosmicGradient)
                    .clickable { onSelectTab(2) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AddBox, contentDescription = "Create", tint = Color.White, modifier = Modifier.size(26.dp))
            }

            NavIconItem(Icons.Filled.MovieCreation, selectedTab == 3) { onSelectTab(3) }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .border(
                        width = if (selectedTab == 4) 2.dp else 0.dp,
                        color = if (selectedTab == 4) CyberPink else Color.Transparent,
                        shape = CircleShape
                    )
                    .padding(2.dp)
            ) {
                CosmicAvatar(
                    name = username,
                    avatarUrl = userAvatarUrl,
                    sizeDp = 30,
                    onClick = { onSelectTab(4) }
                )
            }
        }
    }
}

@Composable
fun NavIconItem(icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) CyberPink else TextMuted,
            modifier = Modifier.size(26.dp)
        )
    }
}

// --- STORY VIEWER ---
@Composable
fun StoryViewerOverlay(
    story: PivoStory,
    currentUser: PivoUser,
    onSendStoryReply: (String) -> Unit,
    onClose: () -> Unit
) {
    var replyDraft by remember { mutableStateOf("") }
    val context = LocalContext.current
    val quickEmojis = listOf("🔥", "❤️", "😂", "😮", "👏")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF240046), Color(0xFF7B2CBF), VoidBlack)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        if (story.mediaUrl.isNotBlank()) {
            AsyncImage(
                model = story.mediaUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            LinearProgressIndicator(
                progress = { 0.85f },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = CyberPink,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                CosmicAvatar(name = story.author, avatarUrl = story.authorAvatar, sizeDp = 38)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(story.author, color = Color.White, fontWeight = FontWeight.Bold)
                    if (story.authorUid == currentUser.uid) {
                        Text("👁️ ${story.viewedBy.size} views", color = ElectricBlue, fontSize = 11.sp)
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (story.caption.isNotBlank()) {
                Text(
                    story.caption,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidBlack.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (story.authorUid != currentUser.uid) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    quickEmojis.forEach { emoji ->
                        Text(
                            emoji,
                            fontSize = 26.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VoidBlack.copy(alpha = 0.5f))
                                .clickable {
                                    onSendStoryReply(emoji)
                                    Toast.makeText(context, "Sent $emoji to ${story.author}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("Reply to ${story.author}'s story...", color = Color.White.copy(alpha = 0.7f)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        if (replyDraft.isNotBlank()) {
                            onSendStoryReply(replyDraft.trim())
                            replyDraft = ""
                            Toast.makeText(context, "Story reply sent to DM!", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Reply", tint = CyberPink)
                    }
                }
            }
        }
    }
}

// --- NOTIFICATIONS ---
@Composable
fun NotificationsScreen(notifications: List<PivoNotification>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Activity & Notifications", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notifications yet", color = TextMuted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications) { n ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = CyberPink, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(n.text, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- HOME FEED ---
@Composable
fun HomeFeedScreen(
    user: PivoUser,
    userMap: Map<String, PivoUser>,
    posts: List<PivoPost>,
    stories: List<PivoStory>,
    savedPostIds: List<String>,
    notificationsCount: Int,
    onToggleLike: (PivoPost) -> Unit,
    onToggleFollow: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onSharePost: (PivoPost) -> Unit,
    onOpenStory: (PivoStory) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDMs: () -> Unit,
    onOpenWallet: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("✦ PIVO", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(GoldCoin.copy(alpha = 0.16f))
                            .border(1.dp, GoldCoin, RoundedCornerShape(20.dp))
                            .clickable { onOpenWallet() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("🪙 ${user.coins} (₹${user.coins / 100})", color = GoldCoin, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onOpenNotifications) {
                        Icon(
                            if (notificationsCount > 0) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Notifications",
                            tint = if (notificationsCount > 0) CyberPink else TextPrimary
                        )
                    }
                    IconButton(onClick = onOpenDMs) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "DMs", tint = TextPrimary)
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            CosmicAvatar(
                                name = user.username,
                                avatarUrl = user.avatarUrl,
                                sizeDp = 66,
                                onClick = onOpenCamera
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue)
                                    .border(2.dp, VoidBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", color = VoidBlack, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your story", color = TextMuted, fontSize = 11.sp)
                    }
                }

                items(stories) { st ->
                    val liveAuthor = userMap[st.authorUid]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CosmicAvatar(
                            name = st.author,
                            avatarUrl = liveAuthor?.avatarUrl?.ifBlank { st.authorAvatar } ?: st.authorAvatar,
                            sizeDp = 66,
                            onClick = { onOpenStory(st) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(st.author, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (posts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No posts on PIVO yet", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Share your first photo, story, or reel and earn +25 PIVO Coins!",
                        color = TextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onOpenCamera,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                    ) {
                        Text("Create First Post ✨", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            val liked = post.likedBy.contains(user.uid)
            val isSaved = savedPostIds.contains(post.id)
            val isFollowing = user.followingList.contains(post.authorUid)
            val liveAuthor = userMap[post.authorUid]
            val resolvedAvatar = liveAuthor?.avatarUrl?.ifBlank { post.authorAvatar } ?: post.authorAvatar
            val resolvedVerified = liveAuthor?.isVerified ?: (post.author == ADMIN_USERNAME)

            val cardGrad = when (post.gradientIndex % 3) {
                0 -> Brush.linearGradient(listOf(Color(0xFF5A189A), Color(0xFFFF2A85)))
                1 -> Brush.linearGradient(listOf(Color(0xFF3C096C), Color(0xFF9D4EDD)))
                else -> Brush.linearGradient(listOf(Color(0xFF0077B6), Color(0xFF9D4EDD)))
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CosmicAvatar(
                            name = post.author,
                            avatarUrl = resolvedAvatar,
                            sizeDp = 38
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (resolvedVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBadge(14)
                                }
                            }
                            Text(post.location, color = TextMuted, fontSize = 11.sp)
                        }
                        if (post.authorUid.isNotBlank() && post.authorUid != user.uid) {
                            OutlinedButton(
                                onClick = { onToggleFollow(post.authorUid) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp),
                                border = BorderStroke(1.dp, if (isFollowing) TextMuted else ElectricBlue)
                            ) {
                                Text(
                                    if (isFollowing) "Following" else "Follow",
                                    color = if (isFollowing) TextMuted else ElectricBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardGrad),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (post.mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = post.mediaUrl,
                                contentDescription = post.caption,
                                contentScale = ContentScale.Crop,
                                colorFilter = getFilterColorMatrix(post.filterIndex),
                                modifier = Modifier.fillMaxSize()
                            )
                            if (post.isVideo || post.isReel) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                        .background(VoidBlack.copy(alpha = 0.65f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("REEL ▶", color = ElectricBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.85f))))
                                    .padding(14.dp)
                            ) {
                                Text(post.caption, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Text(
                                post.caption,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleLike(post) }) {
                            Icon(
                                if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (liked) CyberPink else TextPrimary
                            )
                        }
                        Text("${post.likedBy.size}", color = TextPrimary, fontSize = 13.sp)

                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onOpenComments(post) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = TextPrimary)
                        }
                        Text("${post.commentsCount}", color = TextPrimary, fontSize = 13.sp)

                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onSharePost(post) }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share to DM", tint = TextPrimary)
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { onToggleSave(post.id) }) {
                            Icon(
                                if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) GoldCoin else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- EXPLORE & SEARCH ---
@Composable
fun ExploreAndSearchScreen(
    currentUser: PivoUser,
    posts: List<PivoPost>,
    realUsers: List<PivoUser>,
    onToggleFollow: (String) -> Unit,
    onMessageUser: (PivoUser) -> Unit,
    onOpenPost: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredUsers = realUsers.filter {
        it.username.contains(query, ignoreCase = true) || it.fullName.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(14.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
            placeholder = { Text("Search real PIVO users...", color = TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = Color.White.copy(alpha = 0.16f)
            )
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text("Real People on PIVO (${filteredUsers.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        if (filteredUsers.isEmpty()) {
            Text(
                "Abhi koi aur user register nahi hua hai. Apne doston ko app share karo!",
                color = TextMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredUsers) { u ->
                    val isFollowing = currentUser.followingList.contains(u.uid)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicCard),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.width(160.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CosmicAvatar(name = u.username, avatarUrl = u.avatarUrl, sizeDp = 54)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    u.username,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (u.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBadge(13)
                                }
                            }
                            Text("${u.followersList.size} followers", color = TextMuted, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onToggleFollow(u.uid) },
                                    modifier = Modifier.weight(1f).height(30.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) CosmicSurface else NeonPurple
                                    )
                                ) {
                                    Text(
                                        if (isFollowing) "Following" else "Follow",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = { onMessageUser(u) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "DM", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("All Posts", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        if (posts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No posts available yet", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(posts) { post ->
                    val grad = when (post.gradientIndex % 3) {
                        0 -> Brush.linearGradient(listOf(Color(0xFF5A189A), Color(0xFFFF2A85)))
                        1 -> Brush.linearGradient(listOf(Color(0xFF3C096C), Color(0xFF9D4EDD)))
                        else -> Brush.linearGradient(listOf(Color(0xFF0077B6), Color(0xFF9D4EDD)))
                    }
                    Box(
                        modifier = Modifier
                            .height(115.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(grad)
                            .clickable { onOpenPost() }
                            .padding(8.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (post.mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = post.mediaUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(post.caption, color = Color.White, fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

// --- PIVO WALLET WITH 1-PRIMARY-EARNING-ACCOUNT-PER-DEVICE LOCK ---
@Composable
fun PivoWalletAndWithdrawalScreen(
    user: PivoUser,
    userPostsCount: Int,
    withdrawals: List<WithdrawalItem>,
    db: FirebaseFirestore?,
    onUpdateUser: (PivoUser) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var upiInput by remember { mutableStateOf(user.boundUpi) }
    var coinsToRedeem by remember { mutableStateOf("1000") }
    val isAdmin = user.username == ADMIN_USERNAME

    val now = System.currentTimeMillis()
    val cooldownMs = 24L * 60L * 60L * 1000L
    val canSpin = (now - user.lastSpinTimestamp) >= cooldownMs
    val inrValue = user.coins / 100
    val parsedCoins = coinsToRedeem.toIntOrNull() ?: 0
    val payoutInr = parsedCoins / 100

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("PIVO Creator Wallet", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (isAdmin) {
                    FilledTonalButton(onClick = onOpenAdminPanel) {
                        Text("👑 Admin", color = GoldCoin, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCard),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Verified Creator Balance", color = TextMuted, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("🪙 ${user.coins}", color = GoldCoin, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("≈ ₹$inrValue INR", color = EmeraldGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("100 Coins = ₹1 • Min Withdraw: 1,000 Coins (₹10) • 1 Earning ID/Phone", color = TextMuted, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (!canSpin) {
                                Toast.makeText(context, "Daily Spin 24 ghante mein sirf 1 baar milta hai!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            scope.launch {
                                val allowed = canDeviceEarnCoins(db, user.deviceId, user.uid)
                                if (!allowed) {
                                    Toast.makeText(
                                        context,
                                        "⚠️ Is phone par earning pehle se aapke main account par locked hai!",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    val bonus = listOf(50, 100, 150).random()
                                    onUpdateUser(user.copy(coins = user.coins + bonus, lastSpinTimestamp = System.currentTimeMillis()))
                                    Toast.makeText(context, "Daily Spin: +$bonus PIVO Coins Credited!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (canSpin) GoldGradient else Brush.horizontalGradient(listOf(Color.DarkGray, Color.Gray)),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (canSpin) "🎡 Daily Spin (Win up to 150 Coins)" else "⏳ Next Spin in 24 Hours",
                                color = if (canSpin) VoidBlack else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Anti-Fraud UPI Withdrawal", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("100 Coins = ₹1 • Minimum ₹10 (1,000 Coins)", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = upiInput,
                        onValueChange = { if (user.boundUpi.isEmpty()) upiInput = it },
                        enabled = user.boundUpi.isEmpty(),
                        label = { Text(if (user.boundUpi.isEmpty()) "Bind Permanent UPI ID" else "Locked UPI ID", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            disabledTextColor = ElectricBlue,
                            focusedBorderColor = ElectricBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = coinsToRedeem,
                        onValueChange = { coinsToRedeem = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Coins to Withdraw (Min 1000)", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyberPink
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "You will get: ₹$payoutInr • Your Posts: $userPostsCount / 3 required",
                        color = if (userPostsCount >= 3) EmeraldGreen else GoldCoin,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val cleanUpi = upiInput.trim().lowercase()
                            if (!cleanUpi.contains("@")) {
                                Toast.makeText(context, "Valid UPI ID daalo (e.g. rahul@ybl)", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (userPostsCount < 3) {
                                Toast.makeText(context, "Withdrawal ke liye kam se kam 3 real Posts/Reels daalna zaroori hai!", Toast.LENGTH_LONG).show()
                                return@Button
                            }
                            if (parsedCoins < 1000) {
                                Toast.makeText(context, "Minimum 1,000 Coins (₹10) withdraw kar sakte ho", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (parsedCoins > user.coins) {
                                Toast.makeText(context, "Insufficient PIVO Coins balance!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            db?.collection("pivo_users")
                                ?.whereEqualTo("boundUpi", cleanUpi)
                                ?.get()
                                ?.addOnSuccessListener { upiDocs ->
                                    val stolenUpi = upiDocs?.documents?.any { it.id != user.uid } == true
                                    if (stolenUpi) {
                                        Toast.makeText(context, "Ye UPI ID kisi doosre account par pehle se registered hai!", Toast.LENGTH_LONG).show()
                                    } else {
                                        onUpdateUser(user.copy(coins = user.coins - parsedCoins, boundUpi = cleanUpi))
                                        db.collection("withdrawal_requests").add(
                                            mapOf(
                                                "uid" to user.uid,
                                                "username" to user.username,
                                                "deviceId" to user.deviceId,
                                                "upiId" to cleanUpi,
                                                "coinsUsed" to parsedCoins,
                                                "amountInr" to payoutInr,
                                                "status" to "Admin Review",
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                        )
                                        Toast.makeText(context, "₹$payoutInr Request Admin Verification ke liye bhej di gayi!", Toast.LENGTH_LONG).show()
                                    }
                                }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(NeonButtonGradient, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Withdraw ₹$payoutInr (Min ₹10) 🛡️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        if (withdrawals.isNotEmpty()) {
            item {
                Text("Payout History", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            items(withdrawals) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("₹${item.amountInr} → ${item.upiId}", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("@${item.username} • ${item.coinsUsed} Coins", color = TextMuted, fontSize = 12.sp)
                        }
                        Text(
                            item.status,
                            color = if (item.status.contains("Paid")) EmeraldGreen else GoldCoin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .border(1.dp, if (item.status.contains("Paid")) EmeraldGreen else GoldCoin, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- REELS PLAYER ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsScreen(
    currentUser: PivoUser,
    userMap: Map<String, PivoUser>,
    reels: List<PivoPost>,
    onToggleLike: (PivoPost) -> Unit,
    onToggleFollow: (String) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onShareReel: (PivoPost) -> Unit,
    onCreateReel: () -> Unit
) {
    if (reels.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.MovieCreation, contentDescription = null, tint = CyberPink, modifier = Modifier.size(56.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Reels yet", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("Create the first PIVO Reel and earn +25 Coins!", color = TextMuted, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onCreateReel, colors = ButtonDefaults.buttonColors(containerColor = CyberPink)) {
                Text("Create Reel 🚀", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val reel = reels[page]
            val liked = reel.likedBy.contains(currentUser.uid)
            val isFollowing = currentUser.followingList.contains(reel.authorUid)
            val liveAuthor = userMap[reel.authorUid]
            val resolvedAvatar = liveAuthor?.avatarUrl?.ifBlank { reel.authorAvatar } ?: reel.authorAvatar
            val resolvedVerified = liveAuthor?.isVerified ?: (reel.author == ADMIN_USERNAME)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A0933), Color(0xFF3C096C), VoidBlack)))
            ) {
                if (reel.mediaUrl.isNotBlank()) {
                    if (reel.isVideo) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(reel.mediaUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = reel.mediaUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = getFilterColorMatrix(reel.filterIndex),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PIVO Reels", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onCreateReel) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "New Reel", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = { onToggleLike(reel) }) {
                        Icon(
                            if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (liked) CyberPink else Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text("${reel.likedBy.size}", color = Color.White, fontSize = 12.sp)

                    IconButton(onClick = { onOpenComments(reel) }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text("${reel.commentsCount}", color = Color.White, fontSize = 12.sp)

                    IconButton(onClick = { onShareReel(reel) }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, end = 72.dp, bottom = 28.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CosmicAvatar(name = reel.author, avatarUrl = resolvedAvatar, sizeDp = 34)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("@${reel.author}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (resolvedVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBadge(14)
                        }
                        if (reel.authorUid.isNotBlank() && reel.authorUid != currentUser.uid) {
                            Spacer(modifier = Modifier.width(10.dp))
                            OutlinedButton(
                                onClick = { onToggleFollow(reel.authorUid) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(26.dp),
                                border = BorderStroke(1.dp, Color.White)
                            ) {
                                Text(if (isFollowing) "Following" else "Follow", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(reel.caption, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

// --- INSTA-STYLE CAMERA + POST / STORY / REEL PUBLISHER ---
@Composable
fun InstaStyleCameraScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    onPostCreated: (Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var publishMode by remember { mutableIntStateOf(0) }
    var filterIndex by remember { mutableIntStateOf(0) }
    val filterNames = listOf("Normal", "Neon", "Warm", "B&W")

    var caption by remember { mutableStateOf("") }
    var locationTag by remember { mutableStateOf("India") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoSelected by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    LaunchedEffect(useFrontCamera, hasCameraPermission) {
        if (hasCameraPermission) {
            cameraController.cameraSelector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            runCatching { cameraController.bindToLifecycle(lifecycleOwner) }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            val mime = context.contentResolver.getType(uri) ?: ""
            isVideoSelected = mime.startsWith("video")
            if (isVideoSelected) publishMode = 2
            Toast.makeText(context, if (isVideoSelected) "Video Reel selected!" else "Photo selected!", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextPrimary)
            }
            Text(
                when (publishMode) {
                    1 -> "Create 24h Story ✨"
                    2 -> "Create Reel (+25 Coins) 🎬"
                    else -> "Create Post (+25 Coins) 📸"
                },
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip", tint = ElectricBlue)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(CosmicCard)
                .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (selectedMediaUri != null) {
                if (isVideoSelected) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(selectedMediaUri)
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = selectedMediaUri,
                        contentDescription = "Preview",
                        contentScale = ContentScale.Crop,
                        colorFilter = getFilterColorMatrix(filterIndex),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                FilledTonalButton(
                    onClick = {
                        selectedMediaUri = null
                        isVideoSelected = false
                    },
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) {
                    Text("Change Media")
                }
            } else if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            controller = cameraController
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(onClick = {
                        galleryPicker.launch(if (publishMode == 2) "*/*" else "image/*")
                    }) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(CosmicGradient)
                            .padding(4.dp)
                            .clickable {
                                val file = File(context.cacheDir, "pivo_${System.currentTimeMillis()}.jpg")
                                val output = ImageCapture.OutputFileOptions.Builder(file).build()
                                cameraController.takePicture(
                                    output,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(res: ImageCapture.OutputFileResults) {
                                            selectedMediaUri = Uri.fromFile(file)
                                            isVideoSelected = false
                                        }
                                        override fun onError(exc: ImageCaptureException) {
                                            Toast.makeText(context, "Captured!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.White))
                    }

                    FilledTonalButton(onClick = { filterIndex = (filterIndex + 1) % filterNames.size }) {
                        Text("🎨 ${filterNames[filterIndex]}")
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.VideocamOff, contentDescription = null, tint = CyberPink, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Camera permission chahiye", color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Allow Camera")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("POST", "STORY", "REEL").forEachIndexed { idx, label ->
                FilterChip(
                    selected = publishMode == idx,
                    onClick = { publishMode = idx },
                    label = {
                        Text(
                            label,
                            fontWeight = FontWeight.Bold,
                            color = if (publishMode == idx) VoidBlack else TextPrimary
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        containerColor = CosmicCard
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Write a caption...", color = TextMuted) },
                modifier = Modifier.weight(1.6f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
            OutlinedTextField(
                value = locationTag,
                onValueChange = { locationTag = it },
                placeholder = { Text("Location", color = TextMuted) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (uploading) return@Button
                val cleanCaption = caption.trim()
                if (cleanCaption.length < 3 && selectedMediaUri == null) {
                    Toast.makeText(context, "Photo/Video select karo ya caption likho!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                uploading = true
                scope.launch {
                    val folder = when (publishMode) {
                        1 -> "stories"
                        2 -> "reels"
                        else -> "posts"
                    }
                    val permanentUrl = if (selectedMediaUri != null) {
                        uploadPermanentMedia(context, selectedMediaUri!!, folder)
                    } else {
                        ""
                    }
                    val finalCaption = cleanCaption.ifBlank {
                        when (publishMode) {
                            1 -> "24h Story ✨"
                            2 -> "New Reel on PIVO 🚀"
                            else -> "Shared on PIVO ✨"
                        }
                    }
                    if (publishMode == 1) {
                        db?.collection("pivo_stories")?.add(
                            mapOf(
                                "authorUid" to user.uid,
                                "author" to user.username,
                                "authorAvatar" to user.avatarUrl,
                                "mediaUrl" to permanentUrl,
                                "caption" to finalCaption,
                                "viewedBy" to emptyList<String>(),
                                "expiresAt" to (System.currentTimeMillis() + 24L * 60L * 60L * 1000L)
                            )
                        )
                        uploading = false
                        onPostCreated(0)
                        Toast.makeText(context, "24h Story Published Permanently! ✨", Toast.LENGTH_SHORT).show()
                    } else {
                        val canEarn = canDeviceEarnCoins(db, user.deviceId, user.uid)
                        val earned = if (canEarn && user.dailyRewardedPosts < 4 && finalCaption.length >= 5) 25 else 0
                        db?.collection("pivo_posts")?.add(
                            mapOf(
                                "authorUid" to user.uid,
                                "author" to user.username,
                                "authorAvatar" to user.avatarUrl,
                                "location" to locationTag.trim().ifBlank { "India" },
                                "caption" to finalCaption,
                                "mediaUrl" to permanentUrl,
                                "isVideo" to isVideoSelected,
                                "isReel" to (publishMode == 2),
                                "filterIndex" to filterIndex,
                                "likedBy" to emptyList<String>(),
                                "commentsCount" to 0,
                                "gradientIndex" to Random.nextInt(3),
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                        uploading = false
                        onPostCreated(earned)
                        val msg = when {
                            earned > 0 -> "Published! +25 PIVO Coins earned 🪙"
                            !canEarn -> "Published! (Coins locked to primary account on this phone)"
                            else -> "Published!"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(NeonButtonGradient, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (uploading) "Saving Permanently..." else when (publishMode) {
                        1 -> "Share to Story ✨"
                        2 -> "Publish Reel 🚀"
                        else -> "Share Post ✨"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// --- KEYBOARD STICKER / GIF CAPABLE INPUT FIELD ---
@Composable
fun StickerCapableMessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    onKeyboardStickerCommitted: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            object : EditText(ctx) {
                override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
                    val ic = super.onCreateInputConnection(outAttrs) ?: return null
                    EditorInfoCompat.setContentMimeTypes(outAttrs, arrayOf("image/png", "image/gif", "image/webp", "image/*"))
                    val callback = InputConnectionCompat.OnCommitContentListener { inputContentInfo, flags, _ ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 &&
                            (flags and InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0
                        ) {
                            runCatching { inputContentInfo.requestPermission() }
                        }
                        onKeyboardStickerCommitted(inputContentInfo.contentUri)
                        true
                    }
                    return InputConnectionCompat.createWrapper(ic, outAttrs, callback)
                }
            }.apply {
                hint = "Message or pick sticker from keyboard..."
                setHintTextColor(android.graphics.Color.GRAY)
                setTextColor(android.graphics.Color.WHITE)
                textSize = 14f
                background = null
                setPadding(24, 20, 24, 20)
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        val str = s?.toString() ?: ""
                        if (str != text) onTextChange(str)
                    }
                    override fun afterTextChanged(s: android.text.Editable?) {}
                })
            }
        },
        update = { editText ->
            if (editText.text.toString() != text) {
                editText.setText(text)
                editText.setSelection(text.length)
            }
        },
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(CosmicCard)
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
    )
}

// --- DIRECT MESSAGES + KEYBOARD STICKERS + NEON STICKERS + GROUPS ---
@Composable
fun DirectMessagesAndGroupsScreen(
    currentUser: PivoUser,
    realUsers: List<PivoUser>,
    initialPeer: PivoUser?,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val groups = remember { mutableStateListOf<ChatThread>() }
    var showGroupDialog by remember { mutableStateOf(false) }
    var groupNameInput by remember { mutableStateOf("") }

    var activeChat by remember {
        mutableStateOf<ChatThread?>(
            initialPeer?.let { peer ->
                val roomId = listOf(currentUser.uid, peer.uid).sorted().joinToString("_")
                ChatThread(id = roomId, title = peer.username, avatarUrl = peer.avatarUrl, isVerified = peer.isVerified)
            }
        )
    }

    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_groups").limit(30).addSnapshotListener { snap, _ ->
                if (snap != null) {
                    groups.clear()
                    groups.addAll(
                        snap.documents.map {
                            ChatThread(
                                id = it.id,
                                title = it.getString("title") ?: "Group",
                                lastMessage = it.getString("lastMessage") ?: "Group Chat",
                                isGroup = true
                            )
                        }
                    )
                }
            }
            onDispose { reg.remove() }
        }
    }

    if (activeChat != null) {
        ChatConversationScreen(
            thread = activeChat!!,
            currentUser = currentUser,
            db = db,
            onBack = { activeChat = null }
        )
        return
    }

    if (showGroupDialog) {
        AlertDialog(
            onDismissRequest = { showGroupDialog = false },
            containerColor = CosmicCard,
            title = { Text("Create Group Chat", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = groupNameInput,
                    onValueChange = { groupNameInput = it },
                    placeholder = { Text("Group Name...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (groupNameInput.isNotBlank()) {
                        db?.collection("pivo_groups")?.add(
                            mapOf(
                                "title" to groupNameInput.trim(),
                                "lastMessage" to "Created by @${currentUser.username}",
                                "createdAt" to System.currentTimeMillis()
                            )
                        )
                        groupNameInput = ""
                        showGroupDialog = false
                    }
                }) {
                    Text("Create")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(currentUser.username, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            FilledTonalButton(onClick = { showGroupDialog = true }) {
                Icon(Icons.Filled.GroupAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Group")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (realUsers.isEmpty() && groups.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Forum, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No messages yet", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Jab aapke dost PIVO par account banayenge, wo yahan dikhenge.", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(groups) { grp ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { activeChat = grp },
                        colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(CircleShape).background(CosmicGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${grp.title} (GROUP)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(grp.lastMessage, color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }

                items(realUsers) { peer ->
                    val roomId = listOf(currentUser.uid, peer.uid).sorted().joinToString("_")
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeChat = ChatThread(
                                    id = roomId,
                                    title = peer.username,
                                    avatarUrl = peer.avatarUrl,
                                    isVerified = peer.isVerified
                                )
                            },
                        colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            CosmicAvatar(name = peer.username, avatarUrl = peer.avatarUrl, sizeDp = 46)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(peer.username, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (peer.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedBadge(14)
                                    }
                                }
                                Text("Tap to message or send stickers", color = TextMuted, fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatConversationScreen(
    thread: ChatThread,
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var showQuickStickers by remember { mutableStateOf(false) }

    val cosmicStickers = listOf("🚀🔥", "🇮🇳👑", "💜✨", "😎💯", "🎉🥳", "❤️‍🔥🫶")

    DisposableEffect(thread.id) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_chats").document(thread.id)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        messages.clear()
                        messages.addAll(
                            snap.documents.map {
                                ChatMessage(
                                    id = it.id,
                                    sender = it.getString("sender") ?: "",
                                    text = it.getString("text") ?: "",
                                    mediaUrl = it.getString("mediaUrl") ?: "",
                                    isSticker = it.getBoolean("isSticker") ?: false,
                                    liked = it.getBoolean("liked") ?: false
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            CosmicAvatar(name = thread.title, avatarUrl = thread.avatarUrl, sizeDp = 36)
            Spacer(modifier = Modifier.width(10.dp))
            Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            if (thread.isVerified) {
                Spacer(modifier = Modifier.width(4.dp))
                VerifiedBadge(15)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        "Say hi or send a sticker directly from your keyboard to ${thread.title}!",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(messages) { msg ->
                val isMe = msg.sender == currentUser.username
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (msg.isSticker) Color.Transparent else if (isMe) NeonPurple else CosmicCard)
                            .clickable {
                                db?.collection("pivo_chats")?.document(thread.id)
                                    ?.collection("messages")?.document(msg.id)
                                    ?.update("liked", !msg.liked)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        if (!isMe && thread.isGroup) {
                            Text(msg.sender, color = ElectricBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        if (msg.mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = msg.mediaUrl,
                                contentDescription = "Sticker/Media",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(135.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
                        if (msg.text.isNotBlank()) {
                            Text(
                                msg.text,
                                color = Color.White,
                                fontSize = if (msg.isSticker) 36.sp else 14.sp
                            )
                        }
                        if (msg.liked) {
                            Text("❤️", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (showQuickStickers) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                items(cosmicStickers) { st ->
                    Text(
                        st,
                        fontSize = 28.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CosmicCard)
                            .clickable {
                                db?.collection("pivo_chats")?.document(thread.id)
                                    ?.collection("messages")
                                    ?.add(
                                        mapOf(
                                            "sender" to currentUser.username,
                                            "text" to st,
                                            "mediaUrl" to "",
                                            "isSticker" to true,
                                            "liked" to false,
                                            "timestamp" to System.currentTimeMillis()
                                        )
                                    )
                            }
                            .padding(8.dp)
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { showQuickStickers = !showQuickStickers }) {
                Icon(Icons.Filled.EmojiEmotions, contentDescription = "Stickers", tint = GoldCoin)
            }

            StickerCapableMessageInput(
                text = draft,
                onTextChange = { draft = it },
                onKeyboardStickerCommitted = { stickerUri ->
                    Toast.makeText(context, "Sending keyboard sticker...", Toast.LENGTH_SHORT).show()
                    scope.launch {
                        val permanentStickerUrl = uploadPermanentMedia(context, stickerUri, "chat_stickers")
                        db?.collection("pivo_chats")?.document(thread.id)
                            ?.collection("messages")
                            ?.add(
                                mapOf(
                                    "sender" to currentUser.username,
                                    "text" to "",
                                    "mediaUrl" to permanentStickerUrl,
                                    "isSticker" to true,
                                    "liked" to false,
                                    "timestamp" to System.currentTimeMillis()
                                )
                            )
                    }
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))
            IconButton(onClick = {
                if (draft.isNotBlank()) {
                    val text = draft.trim()
                    draft = ""
                    db?.collection("pivo_chats")?.document(thread.id)
                        ?.collection("messages")
                        ?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to text,
                                "mediaUrl" to "",
                                "isSticker" to false,
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyberPink)
            }
        }
    }
}

// --- PROFILE SCREEN ---
@Composable
fun ProfileScreen(
    user: PivoUser,
    userPosts: List<PivoPost>,
    savedPosts: List<PivoPost>,
    onUpdateUser: (PivoUser) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var profileSubTab by remember { mutableIntStateOf(0) }
    var uploadingDp by remember { mutableStateOf(false) }

    val dpPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            uploadingDp = true
            scope.launch {
                val permanentDpUrl = uploadPermanentMedia(context, uri, "avatars/${user.uid}")
                onUpdateUser(user.copy(avatarUrl = permanentDpUrl))
                uploadingDp = false
                Toast.makeText(context, "Permanent DP Saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (user.isPrivate) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(user.username, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    VerifiedBadge(17)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GoldCoin.copy(alpha = 0.2f))
                        .border(1.dp, GoldCoin, RoundedCornerShape(20.dp))
                        .clickable { onOpenWallet() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("🪙 ${user.coins} (₹${user.coins / 100})", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Menu, contentDescription = "Settings", tint = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.BottomEnd) {
                CosmicAvatar(
                    name = user.username,
                    avatarUrl = user.avatarUrl,
                    sizeDp = 84,
                    onClick = { dpPicker.launch("image/*") }
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue)
                        .border(2.dp, VoidBlack, CircleShape)
                        .clickable { dpPicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Change DP", tint = VoidBlack, modifier = Modifier.size(13.dp))
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn("${userPosts.size}", "posts") {}
                StatColumn("${user.followersList.size}", "followers", onOpenFollowers)
                StatColumn("${user.followingList.size}", "following", onOpenFollowing)
            }
        }

        if (uploadingDp) {
            Text("Saving DP permanently...", color = ElectricBlue, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(user.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
        if (user.bio.isNotBlank()) {
            Text(user.bio, color = TextPrimary, fontSize = 13.sp)
        }
        if (user.website.isNotBlank()) {
            Text("🔗 ${user.website}", color = ElectricBlue, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Text("Edit profile", color = TextPrimary, fontSize = 12.sp)
            }
            if (user.username == ADMIN_USERNAME) {
                Button(
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                ) {
                    Text("👑 Admin", color = VoidBlack, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            } else {
                OutlinedButton(
                    onClick = {
                        Toast.makeText(context, "Username @${user.username} copied!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text("Share profile", color = TextPrimary, fontSize = 12.sp)
                }
            }
            Button(
                onClick = onOpenWallet,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Wallet ₹", color = VoidBlack, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = { profileSubTab = 0 },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.GridOn,
                    contentDescription = "Posts",
                    tint = if (profileSubTab == 0) ElectricBlue else TextMuted
                )
            }
            IconButton(
                onClick = { profileSubTab = 1 },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.BookmarkBorder,
                    contentDescription = "Saved",
                    tint = if (profileSubTab == 1) GoldCoin else TextMuted
                )
            }
        }

        val gridItems = if (profileSubTab == 0) userPosts else savedPosts

        if (gridItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (profileSubTab == 0) "No posts yet. Share your first post!" else "No saved posts yet.",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(gridItems) { p ->
                    val grad = if (p.gradientIndex % 2 == 0) {
                        Brush.linearGradient(listOf(Color(0xFF5A189A), Color(0xFFFF2A85)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFF3C096C), Color(0xFF9D4EDD)))
                    }
                    Box(
                        modifier = Modifier
                            .height(115.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(grad)
                            .padding(8.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (p.mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = p.mediaUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(p.caption, color = Color.White, fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatColumn(count: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(count, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

// --- SETTINGS SCREEN ---
@Composable
fun SettingsScreen(
    user: PivoUser,
    bgThemeIndex: Int,
    onChangeBgTheme: (Int) -> Unit,
    onUpdateUser: (PivoUser) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var fullNameInput by remember { mutableStateOf(user.fullName) }
    var usernameInput by remember { mutableStateOf(user.username) }
    var bioInput by remember { mutableStateOf(user.bio) }
    var websiteInput by remember { mutableStateOf(user.website) }
    var privateAccount by remember { mutableStateOf(user.isPrivate) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dpPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val permanentUrl = uploadPermanentMedia(context, uri, "avatars/${user.uid}")
                onUpdateUser(user.copy(avatarUrl = permanentUrl))
                Toast.makeText(context, "Permanent DP Saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text("Edit Profile & Settings", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                CosmicAvatar(
                    name = user.username,
                    avatarUrl = user.avatarUrl,
                    sizeDp = 88,
                    onClick = { dpPicker.launch("image/*") }
                )
                TextButton(onClick = { dpPicker.launch("image/*") }) {
                    Text("Change Profile Photo (DP)", color = ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text("Heavy Live Background Theme", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                listOf("Cosmic Nebula", "Cyber Aurora", "AMOLED Dark").forEachIndexed { idx, name ->
                    FilterChip(
                        selected = bgThemeIndex == idx,
                        onClick = { onChangeBgTheme(idx) },
                        label = { Text(name, fontSize = 11.sp) }
                    )
                }
            }
        }

        item {
            if (user.username == ADMIN_USERNAME) {
                Button(
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                ) {
                    Text("👑 Open Rahul Admin Panel (Updates & Blue Ticks)", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                }
            } else if (!user.isVerified) {
                OutlinedButton(
                    onClick = {
                        onUpdateUser(user.copy(verificationRequested = true))
                        Toast.makeText(context, "Blue Tick request sent to Admin!", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !user.verificationRequested,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ElectricBlue)
                ) {
                    Text(
                        if (user.verificationRequested) "Blue Tick Review Pending ⏳" else "Request Blue Tick Verification ✅",
                        color = ElectricBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = fullNameInput,
                onValueChange = { fullNameInput = it },
                label = { Text("Display Name", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        item {
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { usernameInput = it },
                label = { Text("Username", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        item {
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Bio (Optional)", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        item {
            OutlinedTextField(
                value = websiteInput,
                onValueChange = { websiteInput = it },
                label = { Text("Website / Link (Optional)", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Private Account", color = TextPrimary, fontSize = 16.sp)
                    Text("Only approved followers see your posts", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = privateAccount, onCheckedChange = { privateAccount = it })
            }
        }

        item {
            Button(
                onClick = {
                    onUpdateUser(
                        user.copy(
                            fullName = fullNameInput.trim().ifBlank { user.fullName },
                            username = usernameInput.trim().ifBlank { user.username },
                            bio = bioInput.trim(),
                            website = websiteInput.trim(),
                            isPrivate = privateAccount
                        )
                    )
                    Toast.makeText(context, "Profile & Settings Saved!", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                border = BorderStroke(1.dp, CyberPink)
            ) {
                Text("Log Out", color = CyberPink, fontWeight = FontWeight.Bold)
            }
        }
    }
}
