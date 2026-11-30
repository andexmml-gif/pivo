package com.syntax.pivo

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import android.widget.VideoView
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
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
import java.util.UUID
import kotlin.random.Random

// --- VoidBlack / NeonPurple Cosmic Palette ---
val VoidBlack = Color(0xFF07070D)
val CosmicSurface = Color(0xFF10101C)
val CosmicCard = Color(0xFF171728)
val NeonPurple = Color(0xFF9D4EDD)
val CyberPink = Color(0xFFFF2A85)
val ElectricBlue = Color(0xFF00E5FF)
val GoldCoin = Color(0xFFFFD166)
val EmeraldGreen = Color(0xFF06D6A0)
val TextPrimary = Color(0xFFF8F9FA)
val TextMuted = Color(0xFF9CA3AF)

val CosmicGradient = Brush.linearGradient(listOf(NeonPurple, CyberPink))

// --- Data Models ---
data class PivoUser(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val bio: String = "Your people, your moments. • Made in India 🇮🇳",
    val website: String = "andexmml-gif.github.io/Pivo-web/",
    val avatarUrl: String = "",
    val coins: Int = 25,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val deviceId: String = "",
    val dailyRewardedPosts: Int = 0,
    val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList()
)

data class PivoPost(
    val id: String = "",
    val authorUid: String = "",
    val author: String = "",
    val authorAvatar: String = "",
    val isVerified: Boolean = false,
    val caption: String = "",
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val isReel: Boolean = false,
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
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
    val viewedBy: List<String> = emptyList(),
    val expiresAt: Long = 0L
)

data class ChatThread(
    val id: String = "",
    val title: String = "",
    val lastMessage: String = "",
    val isGroup: Boolean = false,
    val avatarUrl: String = "",
    val isVerified: Boolean = false,
    val creatorUid: String = "",
    val adminUids: List<String> = emptyList(),
    val memberUids: List<String> = emptyList()
)

data class ChatMessage(
    val id: String = "",
    val sender: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val mediaType: String = "text",
    val isSticker: Boolean = false,
    val liked: Boolean = false
)

data class LocalGalleryMedia(
    val uri: Uri,
    val isVideo: Boolean,
    val durationMs: Long = 0L
)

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
                    primary = NeonPurple,
                    secondary = ElectricBlue
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
                    CosmicStarfieldBackground()
                    PivoAppRoot()
                }
            }
        }
    }
}

// --- Original Cosmic Planet & Twinkling Stars Graphics ---
@Composable
fun CosmicStarfieldBackground() {
    val stars = remember {
        val rng = Random(42)
        List(75) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat(),
                rng.nextFloat() * 2.2f + 0.8f
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Central Nebula Planet Sphere
        val planetCenter = Offset(w * 0.5f, h * 0.48f)
        val planetRadius = w * 0.44f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonPurple.copy(alpha = 0.22f),
                    ElectricBlue.copy(alpha = 0.12f),
                    VoidBlack.copy(alpha = 0.92f)
                ),
                center = Offset(planetCenter.x - planetRadius * 0.25f, planetCenter.y - planetRadius * 0.25f),
                radius = planetRadius * 1.15f
            ),
            radius = planetRadius,
            center = planetCenter
        )

        // Glowing Mini Nebula Orbs
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricBlue.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.72f),
                radius = w * 0.14f
            ),
            radius = w * 0.14f,
            center = Offset(w * 0.82f, h * 0.72f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CyberPink.copy(alpha = 0.2f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.34f),
                radius = w * 0.12f
            ),
            radius = w * 0.12f,
            center = Offset(w * 0.22f, h * 0.34f)
        )

        // Twinkling Starfield
        stars.forEachIndexed { idx, (nx, ny, r) ->
            val alpha = if (idx % 2 == 0) twinkle else (1.3f - twinkle).coerceIn(0.25f, 1f)
            val starColor = when (idx % 5) {
                0 -> ElectricBlue.copy(alpha = alpha)
                1 -> CyberPink.copy(alpha = alpha)
                2 -> GoldCoin.copy(alpha = alpha * 0.8f)
                else -> Color.White.copy(alpha = alpha)
            }
            drawCircle(
                color = starColor,
                radius = r.dp.toPx() * 0.45f,
                center = Offset(w * nx, h * ny)
            )
        }
    }
}

@Composable
fun PivoAppRoot() {
    val context = LocalContext.current
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }
    val deviceId = remember {
        runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown_device"
        }.getOrDefault("unknown_device")
    }

    var currentUser by remember { mutableStateOf<PivoUser?>(null) }
    var isLoadingAuth by remember { mutableStateOf(true) }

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
                    currentUser = PivoUser(
                        uid = fbUser.uid,
                        username = snap.getString("username") ?: (fbUser.email?.substringBefore("@") ?: "pivo_user"),
                        fullName = snap.getString("fullName") ?: "PIVO Creator",
                        bio = snap.getString("bio") ?: "Your people, your moments. • Made in India 🇮🇳",
                        website = snap.getString("website") ?: "andexmml-gif.github.io/Pivo-web/",
                        avatarUrl = snap.getString("avatarUrl") ?: "",
                        coins = (snap.getLong("coins") ?: 25L).toInt(),
                        isVerified = snap.getBoolean("isVerified") ?: false,
                        isAdmin = snap.getBoolean("isAdmin") ?: false,
                        deviceId = snap.getString("deviceId") ?: deviceId,
                        dailyRewardedPosts = (snap.getLong("dailyRewardedPosts") ?: 0L).toInt(),
                        followersList = followers,
                        followingList = following
                    )
                }
            }
        }
        isLoadingAuth = false
    }

    if (isLoadingAuth) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonPurple)
        }
    } else if (currentUser == null) {
        PivoAuthScreen(
            auth = auth,
            db = db,
            deviceId = deviceId,
            onAuthenticated = { currentUser = it }
        )
    } else {
        PivoMainExperience(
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
    deviceId: String,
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
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "PIVO",
            fontSize = 44.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NeonPurple
        )
        Text(
            "Your people, your moments. • Made in India 🇮🇳",
            color = TextMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        if (isSignUp) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.trim().lowercase() },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            enabled = !loading && email.isNotBlank() && password.length >= 6,
            onClick = {
                if (auth == null || db == null) {
                    Toast.makeText(context, "Firebase not initialized", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                loading = true
                scope.launch {
                    runCatching {
                        if (isSignUp) {
                            val res = auth.createUserWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val cleanUser = username.ifBlank { email.substringBefore("@") }
                            val isOwnerAdmin = cleanUser.contains("rahul") || email.contains("rahul")
                            val newUser = PivoUser(
                                uid = uid,
                                username = cleanUser,
                                fullName = cleanUser,
                                coins = 25,
                                isVerified = isOwnerAdmin,
                                isAdmin = isOwnerAdmin,
                                deviceId = deviceId
                            )
                            db.collection("pivo_users").document(uid).set(
                                mapOf(
                                    "uid" to uid,
                                    "username" to cleanUser,
                                    "fullName" to cleanUser,
                                    "bio" to newUser.bio,
                                    "website" to newUser.website,
                                    "avatarUrl" to "",
                                    "coins" to 25,
                                    "isVerified" to isOwnerAdmin,
                                    "isAdmin" to isOwnerAdmin,
                                    "deviceId" to deviceId,
                                    "dailyRewardedPosts" to 0,
                                    "followersList" to emptyList<String>(),
                                    "followingList" to emptyList<String>()
                                )
                            ).await()
                            onAuthenticated(newUser)
                        } else {
                            val res = auth.signInWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val snap = db.collection("pivo_users").document(uid).get().await()
                            @Suppress("UNCHECKED_CAST")
                            val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                            @Suppress("UNCHECKED_CAST")
                            val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                            onAuthenticated(
                                PivoUser(
                                    uid = uid,
                                    username = snap.getString("username") ?: email.substringBefore("@"),
                                    fullName = snap.getString("fullName") ?: "PIVO User",
                                    bio = snap.getString("bio") ?: "Your people, your moments. • Made in India 🇮🇳",
                                    website = snap.getString("website") ?: "andexmml-gif.github.io/Pivo-web/",
                                    avatarUrl = snap.getString("avatarUrl") ?: "",
                                    coins = (snap.getLong("coins") ?: 25L).toInt(),
                                    isVerified = snap.getBoolean("isVerified") ?: false,
                                    isAdmin = snap.getBoolean("isAdmin") ?: false,
                                    deviceId = deviceId,
                                    dailyRewardedPosts = (snap.getLong("dailyRewardedPosts") ?: 0L).toInt(),
                                    followersList = followers,
                                    followingList = following
                                )
                            )
                        }
                    }.onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Auth failed", Toast.LENGTH_LONG).show()
                    }
                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
        ) {
            Text(if (loading) "Please wait..." else if (isSignUp) "Create PIVO Account" else "Login to PIVO", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = { isSignUp = !isSignUp }) {
            Text(
                if (isSignUp) "Already have an account? Login" else "New to PIVO? Create Account",
                color = ElectricBlue
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoMainExperience(
    initialUser: PivoUser,
    db: FirebaseFirestore?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var user by remember { mutableStateOf(initialUser) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateScreen by remember { mutableStateOf(false) }
    var showDmScreen by remember { mutableStateOf(false) }
    var directChatPeer by remember { mutableStateOf<PivoUser?>(null) }
    var activeStory by remember { mutableStateOf<PivoStory?>(null) }
    var showAddStoryGallery by remember { mutableStateOf(false) }
    var commentSheetPost by remember { mutableStateOf<PivoPost?>(null) }
    var shareToDmPost by remember { mutableStateOf<PivoPost?>(null) }
    var viewingProfileUser by remember { mutableStateOf<PivoUser?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }

    val posts = remember { mutableStateListOf<PivoPost>() }
    val stories = remember { mutableStateListOf<PivoStory>() }
    val allRealUsers = remember { mutableStateListOf<PivoUser>() }
    val userMap = remember { mutableStateMapOf<String, PivoUser>() }

    // Live listener for current user (Coins, Bio, Verified, Followers)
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
                            dailyRewardedPosts = (snap.getLong("dailyRewardedPosts") ?: 0L).toInt(),
                            followersList = followers,
                            followingList = following
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    // Live listener for all real users
    DisposableEffect(db) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_users").addSnapshotListener { snap, _ ->
                if (snap != null) {
                    allRealUsers.clear()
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
                            followersList = followers,
                            followingList = following
                        )
                        allRealUsers.add(u)
                        userMap[u.uid] = u
                    }
                }
            }
            onDispose { reg.remove() }
        }
    }

    // Live listener for Posts & Reels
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
                                PivoPost(
                                    id = doc.id,
                                    authorUid = doc.getString("authorUid") ?: "",
                                    author = doc.getString("author") ?: "user",
                                    authorAvatar = doc.getString("authorAvatar") ?: "",
                                    isVerified = doc.getBoolean("isVerified") ?: false,
                                    caption = doc.getString("caption") ?: "",
                                    mediaUrl = doc.getString("mediaUrl") ?: "",
                                    isVideo = doc.getBoolean("isVideo") ?: false,
                                    isReel = doc.getBoolean("isReel") ?: false,
                                    likedBy = likedBy,
                                    savedBy = savedBy,
                                    createdAt = doc.getLong("createdAt") ?: 0L
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    // Live listener for 24h Stories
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

    fun toggleFollowRealUser(targetUid: String) {
        if (db == null || targetUid == user.uid) return
        val isFollowing = user.followingList.contains(targetUid)
        val myRef = db.collection("pivo_users").document(user.uid)
        val targetRef = db.collection("pivo_users").document(targetUid)
        if (isFollowing) {
            myRef.update("followingList", FieldValue.arrayRemove(targetUid))
            targetRef.update("followersList", FieldValue.arrayRemove(user.uid))
        } else {
            myRef.update("followingList", FieldValue.arrayUnion(targetUid))
            targetRef.update("followersList", FieldValue.arrayUnion(user.uid))
        }
    }

    // Admin Dashboard Modal
    if (showAdminDashboard) {
        AdminControlSheet(
            allUsers = allRealUsers,
            posts = posts,
            db = db,
            onDismiss = { showAdminDashboard = false }
        )
    }

    // Hamburger Menu Sheet (≡)
    if (showMenuSheet) {
        ModalBottomSheet(onDismissRequest = { showMenuSheet = false }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PIVO Menu • Made in India 🇮🇳", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                TextButton(onClick = { showMenuSheet = false; showWalletDialog = true }) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = GoldCoin)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Creator Wallet & Spin (${user.coins} Coins)", color = TextPrimary)
                }
                if (user.isAdmin) {
                    TextButton(onClick = { showMenuSheet = false; showAdminDashboard = true }) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ElectricBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Owner Admin Panel (Verify / Manage Users)", color = ElectricBlue)
                    }
                }
                TextButton(onClick = { showMenuSheet = false; showEditProfileDialog = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = NeonPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Edit Profile & Bio", color = TextPrimary)
                }
                TextButton(onClick = { showMenuSheet = false; onSignOut() }) {
                    Icon(Icons.Filled.Logout, contentDescription = null, tint = CyberPink)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Log Out", color = CyberPink)
                }
            }
        }
    }

    // Add Story via Custom Instagram Gallery
    if (showAddStoryGallery) {
        val scope = rememberCoroutineScope()
        InstagramGalleryBottomSheet(
            title = "Add to Story",
            onDismiss = { showAddStoryGallery = false },
            onMediaSelected = { uri, isVideo ->
                Toast.makeText(context, "Uploading Story...", Toast.LENGTH_SHORT).show()
                scope.launch {
                    val uploadedUrl = uploadPermanentMedia(context, uri, "pivo_stories")
                    val finalThumb = if (isVideo && uploadedUrl.contains("/video/upload/")) {
                        uploadedUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else uploadedUrl

                    db?.collection("pivo_stories")?.add(
                        mapOf(
                            "authorUid" to user.uid,
                            "author" to user.username,
                            "authorAvatar" to user.avatarUrl,
                            "mediaUrl" to finalThumb,
                            "caption" to "New moment on PIVO ✨",
                            "viewedBy" to emptyList<String>(),
                            "expiresAt" to (System.currentTimeMillis() + 24L * 60L * 60L * 1000L)
                        )
                    )
                    Toast.makeText(context, "Story Published!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Fullscreen Story Viewer
    if (activeStory != null) {
        val st = activeStory!!
        LaunchedEffect(st.id) {
            db?.collection("pivo_stories")?.document(st.id)
                ?.update("viewedBy", FieldValue.arrayUnion(user.uid))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .statusBarsPadding()
                .clickable { activeStory = null }
        ) {
            if (st.mediaUrl.startsWith("http")) {
                AsyncImage(
                    model = st.mediaUrl,
                    contentDescription = "Story",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CosmicAvatar(name = st.author, avatarUrl = st.authorAvatar, sizeDp = 36)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("@${st.author}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { activeStory = null }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            if (st.caption.isNotBlank()) {
                Text(
                    st.caption,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(VoidBlack.copy(alpha = 0.65f))
                        .padding(18.dp)
                )
            }
        }
        return
    }

    // Create Post / Reel Screen (with Custom Instagram Gallery + Direct +25 Coins)
    if (showCreateScreen) {
        CreatePostOrReelScreen(
            currentUser = user,
            db = db,
            onClose = { showCreateScreen = false }
        )
        return
    }

    // Direct Messages & Private Groups Screen
    if (showDmScreen || directChatPeer != null) {
        val peers = allRealUsers.filter { it.uid != user.uid }
        DirectMessagesAndGroupsScreen(
            currentUser = user,
            realUsers = peers,
            initialPeer = directChatPeer,
            db = db,
            onBack = {
                showDmScreen = false
                directChatPeer = null
            }
        )
        return
    }

    // Public User Profile Screen (Triggered from Reel or Feed @username tap)
    if (viewingProfileUser != null) {
        val target = userMap[viewingProfileUser!!.uid] ?: viewingProfileUser!!
        val isFollowingTarget = user.followingList.contains(target.uid)
        val targetPosts = posts.filter { it.authorUid == target.uid }

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewingProfileUser = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(target.username, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (target.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    VerifiedBadge(16)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                CosmicAvatar(name = target.username, avatarUrl = target.avatarUrl, sizeDp = 80)
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatColumn("${targetPosts.size}", "posts") {}
                    StatColumn("${target.followersList.size}", "followers") {}
                    StatColumn("${target.followingList.size}", "following") {}
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(target.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
            if (target.bio.isNotBlank()) Text(target.bio, color = TextPrimary, fontSize = 13.sp)
            if (target.website.isNotBlank()) Text("🔗 ${target.website}", color = ElectricBlue, fontSize = 12.sp)

            if (target.uid != user.uid) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { toggleFollowRealUser(target.uid) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowingTarget) CosmicCard else NeonPurple
                        )
                    ) {
                        Text(
                            if (isFollowingTarget) "Following" else "Follow",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            viewingProfileUser = null
                            directChatPeer = target
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, ElectricBlue)
                    ) {
                        Text("Message", color = ElectricBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Posts & Reels (${targetPosts.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(targetPosts) { p ->
                    val thumbUrl = if (p.isVideo && p.mediaUrl.contains("/video/upload/")) {
                        p.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else p.mediaUrl
                    Box(
                        modifier = Modifier
                            .height(115.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CosmicCard.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbUrl.startsWith("http")) {
                            AsyncImage(
                                model = thumbUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(p.caption, color = TextPrimary, fontSize = 11.sp, maxLines = 4, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
        return
    }

    // Comments Bottom Sheet
    if (commentSheetPost != null) {
        val targetPost = commentSheetPost!!
        val comments = remember { mutableStateListOf<PivoComment>() }
        var commentInput by remember { mutableStateOf("") }

        DisposableEffect(targetPost.id) {
            if (db == null) onDispose { } else {
                val reg = db.collection("pivo_posts").document(targetPost.id)
                    .collection("comments")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .addSnapshotListener { snap, _ ->
                        if (snap != null) {
                            comments.clear()
                            comments.addAll(
                                snap.documents.map {
                                    PivoComment(
                                        id = it.id,
                                        author = it.getString("author") ?: "user",
                                        text = it.getString("text") ?: "",
                                        createdAt = it.getLong("createdAt") ?: 0L
                                    )
                                }
                            )
                        }
                    }
                onDispose { reg.remove() }
            }
        }

        ModalBottomSheet(onDismissRequest = { commentSheetPost = null }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding().imePadding()) {
                Text("Comments", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comments.isEmpty()) {
                        item { Text("No comments yet. Be the first!", color = TextMuted, fontSize = 13.sp) }
                    }
                    items(comments) { c ->
                        Row {
                            Text("@${c.author}: ", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(c.text, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        placeholder = { Text("Add a comment...", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (commentInput.isNotBlank()) {
                            val txt = commentInput.trim()
                            commentInput = ""
                            db?.collection("pivo_posts")?.document(targetPost.id)
                                ?.collection("comments")
                                ?.add(
                                    mapOf(
                                        "author" to user.username,
                                        "text" to txt,
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                )
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post Comment", tint = CyberPink)
                    }
                }
            }
        }
    }

    // Enhanced Share Sheet (Add to Story + Share to WhatsApp/Other Apps + PIVO DM)
    if (shareToDmPost != null) {
        val postToShare = shareToDmPost!!
        val friends = allRealUsers.filter { it.uid != user.uid }
        ModalBottomSheet(onDismissRequest = { shareToDmPost = null }, containerColor = CosmicSurface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
                Text("Share Reel / Post", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val storyThumb = if (postToShare.isVideo && postToShare.mediaUrl.contains("/video/upload/")) {
                            postToShare.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                        } else postToShare.mediaUrl

                        db?.collection("pivo_stories")?.add(
                            mapOf(
                                "authorUid" to user.uid,
                                "author" to user.username,
                                "authorAvatar" to user.avatarUrl,
                                "mediaUrl" to storyThumb,
                                "caption" to "Shared @${postToShare.author}'s Reel: ${postToShare.caption}",
                                "viewedBy" to emptyList<String>(),
                                "expiresAt" to (System.currentTimeMillis() + 24L * 60L * 60L * 1000L)
                            )
                        )
                        Toast.makeText(context, "Added to your 24h PIVO Story! ✨", Toast.LENGTH_SHORT).show()
                        shareToDmPost = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add to Your PIVO Story ✨", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val shareText = buildString {
                            append("Watch @${postToShare.author} on PIVO 🚀\n")
                            if (postToShare.caption.isNotBlank()) append("${postToShare.caption}\n")
                            if (postToShare.mediaUrl.startsWith("http")) append(postToShare.mediaUrl)
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share via WhatsApp or other apps"))
                        shareToDmPost = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = VoidBlack)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share to WhatsApp & Other Apps 📲", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Send in PIVO DM:", color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                if (friends.isEmpty()) {
                    Text("No other users on PIVO yet.", color = TextMuted, fontSize = 12.sp)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                }
                                Button(
                                    onClick = {
                                        val roomId = listOf(user.uid, peer.uid).sorted().joinToString("_")
                                        db?.collection("pivo_chats")?.document(roomId)
                                            ?.collection("messages")
                                            ?.add(
                                                mapOf(
                                                    "sender" to user.username,
                                                    "text" to "Shared @${postToShare.author}'s reel: ${postToShare.caption}",
                                                    "mediaUrl" to postToShare.mediaUrl,
                                                    "mediaType" to if (postToShare.isVideo) "video" else "image",
                                                    "isSticker" to false,
                                                    "liked" to false,
                                                    "timestamp" to System.currentTimeMillis()
                                                )
                                            )
                                        Toast.makeText(context, "Sent to @${peer.username}!", Toast.LENGTH_SHORT).show()
                                        shareToDmPost = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                                ) {
                                    Text("Send", color = VoidBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        var editFullName by remember { mutableStateOf(user.fullName) }
        var editBio by remember { mutableStateOf(user.bio) }
        var editWebsite by remember { mutableStateOf(user.website) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = CosmicCard,
            title = { Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editFullName, onValueChange = { editFullName = it }, label = { Text("Name") })
                    OutlinedTextField(value = editBio, onValueChange = { editBio = it }, label = { Text("Bio") })
                    OutlinedTextField(value = editWebsite, onValueChange = { editWebsite = it }, label = { Text("Website") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        db?.collection("pivo_users")?.document(user.uid)?.set(
                            mapOf(
                                "fullName" to editFullName,
                                "bio" to editBio,
                                "website" to editWebsite
                            ),
                            SetOptions.merge()
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("Save", color = Color.White)
                }
            }
        )
    }

    // Wallet & Daily Spin Dialog
    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            containerColor = CosmicCard,
            title = { Text("🪙 PIVO Creator Wallet", color = GoldCoin, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current Balance: ${user.coins} Coins (₹${user.coins / 10})", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("• Har Post/Reel publish karne par +25 Coins milte hain.\n• 100 Coins = ₹10 UPI Withdrawal.", color = TextMuted, fontSize = 12.sp)
                    Button(
                        onClick = {
                            val bonus = listOf(10, 15, 25, 50).random()
                            db?.collection("pivo_users")?.document(user.uid)
                                ?.update("coins", FieldValue.increment(bonus.toLong()))
                            Toast.makeText(context, "🎉 Spin Won +$bonus Coins!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("🎰 Spin & Win Free Coins", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWalletDialog = false }) { Text("Close", color = TextPrimary) }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = CosmicSurface.copy(alpha = 0.94f)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Explore") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showCreateScreen = true },
                    icon = {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(CosmicGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Create", tint = Color.White)
                        }
                    }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Movie, contentDescription = "Reels") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { CosmicAvatar(name = user.username, avatarUrl = user.avatarUrl, sizeDp = 26) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> HomeFeedScreen(
                    currentUser = user,
                    userMap = userMap,
                    stories = stories,
                    posts = posts,
                    onAddStory = { showAddStoryGallery = true },
                    onOpenStory = { activeStory = it },
                    onOpenDm = { showDmScreen = true },
                    onToggleLike = { post ->
                        val ref = db?.collection("pivo_posts")?.document(post.id)
                        if (post.likedBy.contains(user.uid)) {
                            ref?.update("likedBy", FieldValue.arrayRemove(user.uid))
                        } else {
                            ref?.update("likedBy", FieldValue.arrayUnion(user.uid))
                        }
                    },
                    onOpenComments = { commentSheetPost = it },
                    onSharePost = { shareToDmPost = it },
                    onOpenUserProfile = { viewingProfileUser = it }
                )
                1 -> ExploreSearchScreen(
                    allUsers = allRealUsers,
                    posts = posts,
                    onOpenUserProfile = { viewingProfileUser = it }
                )
                3 -> ReelsScreen(
                    currentUser = user,
                    userMap = userMap,
                    reels = posts.filter { it.isReel || it.isVideo },
                    onToggleLike = { reel ->
                        val ref = db?.collection("pivo_posts")?.document(reel.id)
                        if (reel.likedBy.contains(user.uid)) {
                            ref?.update("likedBy", FieldValue.arrayRemove(user.uid))
                        } else {
                            ref?.update("likedBy", FieldValue.arrayUnion(user.uid))
                        }
                    },
                    onOpenComments = { commentSheetPost = it },
                    onShareReel = { shareToDmPost = it },
                    onOpenUserProfile = { viewingProfileUser = it }
                )
                4 -> ProfileScreen(
                    user = user,
                    myPosts = posts.filter { it.authorUid == user.uid },
                    savedPosts = posts.filter { it.savedBy.contains(user.uid) },
                    db = db,
                    onEditProfile = { showEditProfileDialog = true },
                    onOpenAdmin = { showAdminDashboard = true },
                    onOpenWallet = { showWalletDialog = true },
                    onOpenMenu = { showMenuSheet = true }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlSheet(
    allUsers: List<PivoUser>,
    posts: List<PivoPost>,
    db: FirebaseFirestore?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = CosmicSurface) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
            Text("👑 PIVO Owner Admin Panel", color = GoldCoin, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Manage Users (${allUsers.size}):", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allUsers) { u ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CosmicCard).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (u.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBadge(14)
                                }
                            }
                            Text("🪙 ${u.coins} Coins", color = GoldCoin, fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    db?.collection("pivo_users")?.document(u.uid)?.update("isVerified", !u.isVerified)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text(if (u.isVerified) "Unverify" else "Verify ✓", color = VoidBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    db?.collection("pivo_users")?.document(u.uid)?.update("coins", FieldValue.increment(100L))
                                    Toast.makeText(context, "+100 Coins sent to @${u.username}", Toast.LENGTH_SHORT).show()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                            ) {
                                Text("+100 🪙", color = VoidBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            if (posts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Cleanup Posts (${posts.size}):", color = CyberPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyColumn(modifier = Modifier.heightIn(max = 140.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(posts) { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().background(CosmicCard, RoundedCornerShape(10.dp)).padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("@${p.author}: ${p.caption.ifBlank { "[Media]" }}", color = TextPrimary, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f))
                            TextButton(onClick = { db?.collection("pivo_posts")?.document(p.id)?.delete() }) {
                                Text("Delete", color = CyberPink, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeFeedScreen(
    currentUser: PivoUser,
    userMap: Map<String, PivoUser>,
    stories: List<PivoStory>,
    posts: List<PivoPost>,
    onAddStory: () -> Unit,
    onOpenStory: (PivoStory) -> Unit,
    onOpenDm: () -> Unit,
    onToggleLike: (PivoPost) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onSharePost: (PivoPost) -> Unit,
    onOpenUserProfile: (PivoUser) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PIVO", color = NeonPurple, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CosmicCard.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.5f))
                ) {
                    Text(
                        "🪙 ${currentUser.coins}",
                        color = GoldCoin,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onOpenDm) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Messages", tint = ElectricBlue)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onAddStory() }
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                CosmicAvatar(name = currentUser.username, avatarUrl = currentUser.avatarUrl, sizeDp = 62)
                                Box(
                                    modifier = Modifier.size(20.dp).clip(CircleShape).background(ElectricBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Your Story", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                    items(stories) { st ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenStory(st) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .border(2.dp, CosmicGradient, CircleShape)
                                    .padding(3.dp)
                            ) {
                                CosmicAvatar(name = st.author, avatarUrl = st.authorAvatar, sizeDp = 58)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(st.author, color = TextPrimary, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            items(posts) { post ->
                val liveAuthor = userMap[post.authorUid]
                val resolvedAvatar = liveAuthor?.avatarUrl ?: post.authorAvatar
                val resolvedVerified = liveAuthor?.isVerified ?: post.isVerified
                val isLiked = post.likedBy.contains(currentUser.uid)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(CosmicCard.copy(alpha = 0.65f))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            onOpenUserProfile(
                                liveAuthor ?: PivoUser(
                                    uid = post.authorUid,
                                    username = post.author,
                                    fullName = post.author,
                                    avatarUrl = resolvedAvatar,
                                    isVerified = resolvedVerified
                                )
                            )
                        }
                    ) {
                        CosmicAvatar(name = post.author, avatarUrl = resolvedAvatar, sizeDp = 36)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (resolvedVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBadge(14)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val displayThumb = if (post.isVideo && post.mediaUrl.contains("/video/upload/")) {
                        post.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else post.mediaUrl

                    if (displayThumb.startsWith("http")) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(VoidBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = displayThumb,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (post.isVideo || post.isReel) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(VoidBlack.copy(alpha = 0.65f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleLike(post) }) {
                            Icon(
                                if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) CyberPink else TextPrimary
                            )
                        }
                        Text("${post.likedBy.size}", color = TextPrimary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(onClick = { onOpenComments(post) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(onClick = { onSharePost(post) }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share", tint = ElectricBlue)
                        }
                    }

                    if (post.caption.isNotBlank()) {
                        Text(post.caption, color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ReelsScreen(
    currentUser: PivoUser,
    userMap: Map<String, PivoUser>,
    reels: List<PivoPost>,
    onToggleLike: (PivoPost) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onShareReel: (PivoPost) -> Unit,
    onOpenUserProfile: (PivoUser) -> Unit
) {
    if (reels.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No Reels yet. Tap + to create your first Reel!", color = TextMuted)
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(reels) { reel ->
            val liveAuthor = userMap[reel.authorUid]
            val resolvedAvatar = liveAuthor?.avatarUrl ?: reel.authorAvatar
            val resolvedVerified = liveAuthor?.isVerified ?: reel.isVerified
            val isLiked = reel.likedBy.contains(currentUser.uid)

            Box(
                modifier = Modifier
                    .fillParentMaxSize()
                    .background(VoidBlack)
            ) {
                if (reel.mediaUrl.startsWith("http") && reel.isVideo) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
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
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Bottom-Left Author Info (Tapping opens Public Profile!)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .fillMaxWidth(0.78f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            val authorProfile = liveAuthor ?: PivoUser(
                                uid = reel.authorUid,
                                username = reel.author,
                                fullName = reel.author,
                                avatarUrl = resolvedAvatar,
                                isVerified = resolvedVerified
                            )
                            onOpenUserProfile(authorProfile)
                        }
                    ) {
                        CosmicAvatar(name = reel.author, avatarUrl = resolvedAvatar, sizeDp = 36)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("@${reel.author}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (resolvedVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBadge(14)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(reel.caption, color = Color.White, fontSize = 13.sp, maxLines = 3)
                }

                // Right-Side Action Buttons (Like, Comment, Share to Story/WhatsApp/DM)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { onToggleLike(reel) }) {
                            Icon(
                                if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) CyberPink else Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text("${reel.likedBy.size}", color = Color.White, fontSize = 12.sp)
                    }

                    IconButton(onClick = { onOpenComments(reel) }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    IconButton(onClick = { onShareReel(reel) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Reel", tint = ElectricBlue, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreSearchScreen(
    allUsers: List<PivoUser>,
    posts: List<PivoPost>,
    onOpenUserProfile: (PivoUser) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredUsers = if (query.isBlank()) allUsers else allUsers.filter {
        it.username.contains(query, ignoreCase = true) || it.fullName.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(14.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search PIVO creators...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricBlue) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (query.isNotBlank()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredUsers) { u ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CosmicCard.copy(alpha = 0.85f))
                            .clickable { onOpenUserProfile(u) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CosmicAvatar(name = u.username, avatarUrl = u.avatarUrl, sizeDp = 42)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(u.username, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (u.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBadge(14)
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
                modifier = Modifier.fillMaxSize()
            ) {
                items(posts) { p ->
                    val thumbUrl = if (p.isVideo && p.mediaUrl.contains("/video/upload/")) {
                        p.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else p.mediaUrl
                    Box(
                        modifier = Modifier.height(115.dp).clip(RoundedCornerShape(8.dp)).background(CosmicCard.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbUrl.startsWith("http")) {
                            AsyncImage(model = thumbUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(p.caption, color = TextPrimary, fontSize = 11.sp, maxLines = 4, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePostOrReelScreen(
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var caption by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedIsVideo by remember { mutableStateOf(false) }
    var isReelMode by remember { mutableStateOf(true) }
    var showCustomGallery by remember { mutableStateOf(true) }
    var isPublishing by remember { mutableStateOf(false) }

    if (showCustomGallery) {
        InstagramGalleryBottomSheet(
            title = if (isReelMode) "New Reel" else "New Post",
            onDismiss = { showCustomGallery = false },
            onMediaSelected = { uri, isVid ->
                selectedUri = uri
                selectedIsVideo = isVid
                if (isVid) isReelMode = true
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextPrimary)
            }
            Text(if (isReelMode) "Create Reel" else "Create Post", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Button(
                enabled = !isPublishing && (selectedUri != null || caption.isNotBlank()),
                onClick = {
                    isPublishing = true
                    scope.launch {
                        val uploadedUrl = selectedUri?.let {
                            uploadPermanentMedia(context, it, if (isReelMode) "pivo_reels" else "pivo_posts")
                        } ?: ""

                        db?.collection("pivo_posts")?.add(
                            mapOf(
                                "authorUid" to currentUser.uid,
                                "author" to currentUser.username,
                                "authorAvatar" to currentUser.avatarUrl,
                                "isVerified" to currentUser.isVerified,
                                "caption" to caption.trim(),
                                "mediaUrl" to uploadedUrl,
                                "isVideo" to selectedIsVideo,
                                "isReel" to isReelMode,
                                "likedBy" to emptyList<String>(),
                                "savedBy" to emptyList<String>(),
                                "createdAt" to System.currentTimeMillis()
                            )
                        )?.await()

                        // Direct +25 Coins Reward on every Post/Reel publish!
                        db?.collection("pivo_users")?.document(currentUser.uid)?.update(
                            mapOf(
                                "coins" to FieldValue.increment(25L),
                                "dailyRewardedPosts" to FieldValue.increment(1L)
                            )
                        )

                        Toast.makeText(context, "Published! +25 Coins Added 🪙", Toast.LENGTH_SHORT).show()
                        isPublishing = false
                        onClose()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text(if (isPublishing) "Posting..." else "Share", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = !isReelMode,
                onClick = { isReelMode = false },
                label = { Text("Post") }
            )
            FilterChip(
                selected = isReelMode,
                onClick = { isReelMode = true },
                label = { Text("Reel") }
            )
            FilledTonalButton(onClick = { showCustomGallery = true }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Phone Gallery")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicCard),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = selectedUri,
                    contentDescription = "Selected Media",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (selectedIsVideo) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            placeholder = { Text("Write a caption & earn +25 Coins...", color = TextMuted) },
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )
    }
}

@Composable
fun ProfileScreen(
    user: PivoUser,
    myPosts: List<PivoPost>,
    savedPosts: List<PivoPost>,
    db: FirebaseFirestore?,
    onEditProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedGridTab by remember { mutableIntStateOf(0) }
    var showAvatarGallery by remember { mutableStateOf(false) }

    if (showAvatarGallery) {
        InstagramGalleryBottomSheet(
            title = "Change Profile Photo",
            onDismiss = { showAvatarGallery = false },
            onMediaSelected = { uri, _ ->
                Toast.makeText(context, "Updating avatar...", Toast.LENGTH_SHORT).show()
                scope.launch {
                    val avatarUrl = uploadPermanentMedia(context, uri, "pivo_avatars")
                    db?.collection("pivo_users")?.document(user.uid)?.update("avatarUrl", avatarUrl)
                }
            }
        )
    }

    val gridItems = if (selectedGridTab == 0) myPosts else savedPosts

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        // Top Header with Coins Pill + Hamburger Menu (≡)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(user.username, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    VerifiedBadge(16)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CosmicCard.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GoldCoin),
                    modifier = Modifier.clickable { onOpenWallet() }
                ) {
                    Text(
                        "🪙 ${user.coins} (₹${user.coins / 10})",
                        color = GoldCoin,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onOpenMenu) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.clickable { showAvatarGallery = true }) {
                CosmicAvatar(name = user.username, avatarUrl = user.avatarUrl, sizeDp = 80)
                Box(
                    modifier = Modifier.size(22.dp).clip(CircleShape).background(ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(13.dp))
                }
            }
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatColumn("${myPosts.size}", "posts") {}
                StatColumn("${user.followersList.size}", "followers") {}
                StatColumn("${user.followingList.size}", "following") {}
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(user.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(user.bio, color = TextPrimary, fontSize = 13.sp)
        if (user.website.isNotBlank()) Text("🔗 ${user.website}", color = ElectricBlue, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(12.dp))
        // 3 Action Buttons: Edit profile | ✨ Admin | Wallet ₹
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onEditProfile,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Text("Edit profile", color = TextPrimary, fontSize = 12.sp, maxLines = 1)
            }
            if (user.isAdmin) {
                Button(
                    onClick = onOpenAdmin,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                ) {
                    Text("✨ Admin", color = VoidBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
            }
            Button(
                onClick = onOpenWallet,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Wallet ₹", color = VoidBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            IconButton(onClick = { selectedGridTab = 0 }) {
                Icon(Icons.Filled.GridOn, contentDescription = "Posts", tint = if (selectedGridTab == 0) ElectricBlue else TextMuted)
            }
            IconButton(onClick = { selectedGridTab = 1 }) {
                Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Saved", tint = if (selectedGridTab == 1) ElectricBlue else TextMuted)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(gridItems) { p ->
                val thumbUrl = if (p.isVideo && p.mediaUrl.contains("/video/upload/")) {
                    p.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                } else p.mediaUrl
                Box(
                    modifier = Modifier
                        .height(115.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicCard.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbUrl.startsWith("http")) {
                        AsyncImage(
                            model = thumbUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (p.isVideo || p.isReel) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Reel",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                                    .background(VoidBlack.copy(alpha = 0.6f), CircleShape)
                            )
                        }
                    } else {
                        Text(
                            p.caption,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DirectMessagesAndGroupsScreen(
    currentUser: PivoUser,
    realUsers: List<PivoUser>,
    initialPeer: PivoUser?,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val groups = remember { mutableStateListOf<ChatThread>() }
    var showGroupDialog by remember { mutableStateOf(false) }
    var groupNameInput by remember { mutableStateOf("") }
    val selectedInitialMembers = remember { mutableStateListOf<String>() }

    var activeChat by remember {
        mutableStateOf<ChatThread?>(
            initialPeer?.let { peer ->
                val roomId = listOf(currentUser.uid, peer.uid).sorted().joinToString("_")
                ChatThread(id = roomId, title = peer.username, avatarUrl = peer.avatarUrl, isVerified = peer.isVerified)
            }
        )
    }

    // Load ONLY private groups where currentUser.uid is in memberUids
    DisposableEffect(db, currentUser.uid) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_groups")
                .whereArrayContains("memberUids", currentUser.uid)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        groups.clear()
                        groups.addAll(
                            snap.documents.map { doc ->
                                @Suppress("UNCHECKED_CAST")
                                val admins = (doc.get("adminUids") as? List<String>) ?: emptyList()
                                @Suppress("UNCHECKED_CAST")
                                val members = (doc.get("memberUids") as? List<String>) ?: emptyList()
                                ChatThread(
                                    id = doc.id,
                                    title = doc.getString("title") ?: "Group",
                                    lastMessage = doc.getString("lastMessage") ?: "Private Group",
                                    isGroup = true,
                                    creatorUid = doc.getString("creatorUid") ?: "",
                                    adminUids = admins,
                                    memberUids = members
                                )
                            }
                        )
                    }
                }
            onDispose { reg.remove() }
        }
    }

    if (activeChat != null) {
        val liveGroup = if (activeChat!!.isGroup) {
            groups.find { it.id == activeChat!!.id } ?: activeChat!!
        } else activeChat!!

        ChatConversationScreen(
            thread = liveGroup,
            currentUser = currentUser,
            allRealUsers = realUsers,
            db = db,
            onBack = { activeChat = null }
        )
        return
    }

    if (showGroupDialog) {
        AlertDialog(
            onDismissRequest = { showGroupDialog = false },
            containerColor = CosmicCard,
            title = { Text("Create Private Group", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = groupNameInput,
                        onValueChange = { groupNameInput = it },
                        placeholder = { Text("Group Name...", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Select Members to Add (Optional):", color = ElectricBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                        items(realUsers) { u ->
                            val isSelected = selectedInitialMembers.contains(u.uid)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedInitialMembers.remove(u.uid)
                                        else selectedInitialMembers.add(u.uid)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CosmicAvatar(name = u.username, avatarUrl = u.avatarUrl, sizeDp = 30)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(u.username, color = TextPrimary, fontSize = 13.sp)
                                }
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        if (checked) selectedInitialMembers.add(u.uid)
                                        else selectedInitialMembers.remove(u.uid)
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (groupNameInput.isNotBlank()) {
                            val finalMembers = (listOf(currentUser.uid) + selectedInitialMembers).distinct()
                            db?.collection("pivo_groups")?.add(
                                mapOf(
                                    "title" to groupNameInput.trim(),
                                    "lastMessage" to "Created by @${currentUser.username}",
                                    "creatorUid" to currentUser.uid,
                                    "adminUids" to listOf(currentUser.uid),
                                    "memberUids" to finalMembers,
                                    "createdAt" to System.currentTimeMillis()
                                )
                            )
                            Toast.makeText(context, "Private Group Created!", Toast.LENGTH_SHORT).show()
                            groupNameInput = ""
                            selectedInitialMembers.clear()
                            showGroupDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("Create Group", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGroupDialog = false }) {
                    Text("Cancel", color = TextMuted)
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
                Text("No messages yet.", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(groups) { grp ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { activeChat = grp },
                        colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.85f)),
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
                                Text("${grp.title} (${grp.memberUids.size} members)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                        colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.85f)),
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
                                Text("Tap to message, send photo, video or voice", color = TextMuted, fontSize = 12.sp)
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
    allRealUsers: List<PivoUser>,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var showQuickStickers by remember { mutableStateOf(false) }
    var showGroupSettings by remember { mutableStateOf(false) }

    // DM Gallery & Voice Note states
    var showDmGallery by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordedAudioFile by remember { mutableStateOf<File?>(null) }

    val isCurrentUserAdmin = thread.isGroup && (thread.adminUids.contains(currentUser.uid) || thread.creatorUid == currentUser.uid)
    val cosmicStickers = listOf("🚀🔥", "🇮🇳👑", "💜✨", "😎💯", "🎉🥳", "❤️‍🔥🫶")

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) Toast.makeText(context, "Mic permission required for voice note", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingSeconds = 0
            while (isRecordingVoice) {
                delay(1000)
                recordingSeconds++
            }
        }
    }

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
                                    mediaType = it.getString("mediaType") ?: "text",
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

    // Instagram-style Gallery Picker for sending Photo/Video in DM
    if (showDmGallery) {
        InstagramGalleryBottomSheet(
            title = "Send Photo or Video",
            onDismiss = { showDmGallery = false },
            onMediaSelected = { uri, isVideo ->
                Toast.makeText(context, if (isVideo) "Sending video..." else "Sending photo...", Toast.LENGTH_SHORT).show()
                scope.launch {
                    val uploadedUrl = uploadPermanentMedia(context, uri, "chat_media")
                    db?.collection("pivo_chats")?.document(thread.id)
                        ?.collection("messages")
                        ?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to "",
                                "mediaUrl" to uploadedUrl,
                                "mediaType" to if (isVideo) "video" else "image",
                                "isSticker" to false,
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                    if (thread.isGroup) {
                        db?.collection("pivo_groups")?.document(thread.id)
                            ?.update("lastMessage", "@${currentUser.username}: ${if (isVideo) "🎥 Video" else "📷 Photo"}")
                    }
                }
            }
        )
    }

    // Telegram / Instagram Style Group Admin & Members Dialog
    if (showGroupSettings && thread.isGroup) {
        val allUsersIncludingMe = (allRealUsers + currentUser).distinctBy { it.uid }
        val currentMembers = allUsersIncludingMe.filter { thread.memberUids.contains(it.uid) }
        val nonMembers = allRealUsers.filter { !thread.memberUids.contains(it.uid) }

        AlertDialog(
            onDismissRequest = { showGroupSettings = false },
            containerColor = CosmicCard,
            title = {
                Text("⚙️ ${thread.title} • Group Info", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("Members (${currentMembers.size})", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    items(currentMembers) { member ->
                        val isMemberAdmin = thread.adminUids.contains(member.uid) || thread.creatorUid == member.uid
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                CosmicAvatar(name = member.username, avatarUrl = member.avatarUrl, sizeDp = 32)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(member.username, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    if (isMemberAdmin) {
                                        Text("👑 Admin", color = GoldCoin, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (isCurrentUserAdmin && member.uid != currentUser.uid && member.uid != thread.creatorUid) {
                                Row {
                                    TextButton(
                                        onClick = {
                                            val grpRef = db?.collection("pivo_groups")?.document(thread.id)
                                            if (isMemberAdmin) {
                                                grpRef?.update("adminUids", FieldValue.arrayRemove(member.uid))
                                            } else {
                                                grpRef?.update("adminUids", FieldValue.arrayUnion(member.uid))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            if (isMemberAdmin) "Remove Admin" else "Make Admin",
                                            color = ElectricBlue,
                                            fontSize = 11.sp
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            val grpRef = db?.collection("pivo_groups")?.document(thread.id)
                                            grpRef?.update("memberUids", FieldValue.arrayRemove(member.uid))
                                            grpRef?.update("adminUids", FieldValue.arrayRemove(member.uid))
                                            Toast.makeText(context, "Removed @${member.username}", Toast.LENGTH_SHORT).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text("Kick", color = CyberPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (isCurrentUserAdmin && nonMembers.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("➕ Add Members to Group", color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        items(nonMembers) { candidate ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CosmicAvatar(name = candidate.username, avatarUrl = candidate.avatarUrl, sizeDp = 30)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(candidate.username, color = TextPrimary, fontSize = 13.sp)
                                }
                                Button(
                                    onClick = {
                                        db?.collection("pivo_groups")?.document(thread.id)
                                            ?.update("memberUids", FieldValue.arrayUnion(candidate.uid))
                                        Toast.makeText(context, "Added @${candidate.username}!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                                ) {
                                    Text("Add +", color = VoidBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGroupSettings = false }) { Text("Close", color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = {
                    val grpRef = db?.collection("pivo_groups")?.document(thread.id)
                    grpRef?.update("memberUids", FieldValue.arrayRemove(currentUser.uid))
                    grpRef?.update("adminUids", FieldValue.arrayRemove(currentUser.uid))
                    showGroupSettings = false
                    onBack()
                }) {
                    Text("Leave Group", color = CyberPink)
                }
            }
        )
    }

    // imePadding() moves the message bar cleanly above the open keyboard
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = thread.isGroup) { showGroupSettings = true }
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                CosmicAvatar(name = thread.title, avatarUrl = thread.avatarUrl, sizeDp = 36)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        if (thread.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBadge(15)
                        }
                    }
                    if (thread.isGroup) {
                        Text(
                            "${thread.memberUids.size} members • Tap for Admin & Members",
                            color = ElectricBlue,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            if (thread.isGroup) {
                IconButton(onClick = { showGroupSettings = true }) {
                    Icon(Icons.Filled.ManageAccounts, contentDescription = "Group Admin", tint = GoldCoin)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        "Send text, photos, videos, stickers, or voice messages to ${thread.title}!",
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
                            .background(if (msg.isSticker) Color.Transparent else if (isMe) NeonPurple else CosmicCard.copy(alpha = 0.88f))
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
                            when (msg.mediaType) {
                                "audio" -> {
                                    var isPlaying by remember { mutableStateOf(false) }
                                    val player = remember { MediaPlayer() }
                                    DisposableEffect(msg.mediaUrl) {
                                        onDispose { runCatching { player.release() } }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (isPlaying) {
                                                    runCatching { player.pause() }
                                                    isPlaying = false
                                                } else {
                                                    runCatching {
                                                        player.reset()
                                                        player.setDataSource(msg.mediaUrl)
                                                        player.prepareAsync()
                                                        player.setOnPreparedListener {
                                                            it.start()
                                                            isPlaying = true
                                                        }
                                                        player.setOnCompletionListener { isPlaying = false }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(34.dp).background(ElectricBlue, CircleShape)
                                        ) {
                                            Icon(
                                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Play Voice",
                                                tint = VoidBlack
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (isPlaying) "Playing voice note..." else "🎤 Voice Message",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                "video" -> {
                                    val vidThumb = if (msg.mediaUrl.contains("/video/upload/")) {
                                        msg.mediaUrl.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                                    } else msg.mediaUrl
                                    Box(
                                        modifier = Modifier
                                            .size(190.dp, 230.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(msg.mediaUrl))
                                                intent.setDataAndType(Uri.parse(msg.mediaUrl), "video/*")
                                                runCatching { context.startActivity(intent) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = vidThumb,
                                            contentDescription = "Video",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier.size(44.dp).background(VoidBlack.copy(alpha = 0.65f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                }
                                else -> {
                                    AsyncImage(
                                        model = msg.mediaUrl,
                                        contentDescription = "Photo/Sticker",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(180.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                }
                            }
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
                                            "mediaType" to "sticker",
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
            IconButton(onClick = { showDmGallery = true }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = "Gallery", tint = ElectricBlue)
            }
            IconButton(onClick = { showQuickStickers = !showQuickStickers }) {
                Icon(Icons.Filled.EmojiEmotions, contentDescription = "Stickers", tint = GoldCoin)
            }

            if (isRecordingVoice) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CyberPink.copy(alpha = 0.25f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🔴 Recording... ${recordingSeconds}s", color = CyberPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    TextButton(
                        onClick = {
                            runCatching {
                                mediaRecorder?.stop()
                                mediaRecorder?.release()
                            }
                            mediaRecorder = null
                            isRecordingVoice = false
                            recordedAudioFile?.let { file ->
                                Toast.makeText(context, "Sending voice message...", Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    val audioUrl = uploadPermanentMedia(context, Uri.fromFile(file), "chat_voice")
                                    db?.collection("pivo_chats")?.document(thread.id)
                                        ?.collection("messages")
                                        ?.add(
                                            mapOf(
                                                "sender" to currentUser.username,
                                                "text" to "",
                                                "mediaUrl" to audioUrl,
                                                "mediaType" to "audio",
                                                "isSticker" to false,
                                                "liked" to false,
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                        )
                                    if (thread.isGroup) {
                                        db?.collection("pivo_groups")?.document(thread.id)
                                            ?.update("lastMessage", "@${currentUser.username}: 🎤 Voice Message")
                                    }
                                }
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("Send Voice ➤", color = EmeraldGreen, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            } else {
                StickerCapableMessageInput(
                    text = draft,
                    onTextChange = { draft = it },
                    onKeyboardStickerCommitted = { stickerUri ->
                        scope.launch {
                            val permanentStickerUrl = uploadPermanentMedia(context, stickerUri, "chat_stickers")
                            db?.collection("pivo_chats")?.document(thread.id)
                                ?.collection("messages")
                                ?.add(
                                    mapOf(
                                        "sender" to currentUser.username,
                                        "text" to "",
                                        "mediaUrl" to permanentStickerUrl,
                                        "mediaType" to "sticker",
                                        "isSticker" to true,
                                        "liked" to false,
                                        "timestamp" to System.currentTimeMillis()
                                    )
                                )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            if (draft.isBlank() && !isRecordingVoice) {
                IconButton(onClick = {
                    val hasAudioPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (!hasAudioPerm) {
                        audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        val outFile = File(context.cacheDir, "pivo_voice_${System.currentTimeMillis()}.m4a")
                        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
                        runCatching {
                            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                            recorder.setOutputFile(outFile.absolutePath)
                            recorder.prepare()
                            recorder.start()
                            mediaRecorder = recorder
                            recordedAudioFile = outFile
                            isRecordingVoice = true
                        }.onFailure {
                            Toast.makeText(context, "Mic busy or unavailable", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Icon(Icons.Filled.Mic, contentDescription = "Voice Message", tint = CyberPink)
                }
            } else if (draft.isNotBlank()) {
                IconButton(onClick = {
                    val text = draft.trim()
                    draft = ""
                    db?.collection("pivo_chats")?.document(thread.id)
                        ?.collection("messages")
                        ?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to text,
                                "mediaUrl" to "",
                                "mediaType" to "text",
                                "isSticker" to false,
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                    if (thread.isGroup) {
                        db?.collection("pivo_groups")?.document(thread.id)
                            ?.update("lastMessage", "@${currentUser.username}: $text")
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyberPink)
                }
            }
        }
    }
}

// --- Instagram-Style In-App Gallery Picker ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstagramGalleryBottomSheet(
    title: String = "Recents",
    onDismiss: () -> Unit,
    onMediaSelected: (Uri, Boolean) -> Unit
) {
    val context = LocalContext.current
    var galleryItems by remember { mutableStateOf<List<LocalGalleryMedia>>(emptyList()) }
    var selectedItem by remember { mutableStateOf<LocalGalleryMedia?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val loaded = loadDeviceGalleryMedia(context)
        galleryItems = loaded
        if (loaded.isNotEmpty()) selectedItem = loaded.first()
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permLauncher.launch(perms)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VoidBlack,
        dragHandle = null
    ) {
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f).statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextPrimary)
                }
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                TextButton(
                    enabled = selectedItem != null,
                    onClick = {
                        selectedItem?.let {
                            onMediaSelected(it.uri, it.isVideo)
                            onDismiss()
                        }
                    }
                ) {
                    Text(
                        "Next",
                        color = if (selectedItem != null) ElectricBlue else TextMuted,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(CosmicSurface),
                contentAlignment = Alignment.Center
            ) {
                if (selectedItem != null) {
                    AsyncImage(
                        model = selectedItem!!.uri,
                        contentDescription = "Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (selectedItem!!.isVideo) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VoidBlack.copy(alpha = 0.65f))
                                .padding(12.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Video", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                } else {
                    Text("No photos or videos found", color = TextMuted)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxSize().padding(top = 2.dp)
            ) {
                items(galleryItems) { item ->
                    val isSelected = selectedItem?.uri == item.uri
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clickable { selectedItem = item }
                            .border(
                                width = if (isSelected) 2.5.dp else 0.dp,
                                color = if (isSelected) ElectricBlue else Color.Transparent
                            )
                    ) {
                        AsyncImage(
                            model = item.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.22f)))
                        }
                        if (item.isVideo) {
                            val sec = (item.durationMs / 1000).coerceAtLeast(1)
                            val min = sec / 60
                            val remSec = sec % 60
                            Text(
                                text = String.format("%d:%02d", min, remSec),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .background(VoidBlack.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Keyboard Sticker & Rich Text Input ---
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
                override fun onCreateInputConnection(outAttrs: EditorInfo): android.view.inputmethod.InputConnection? {
                    val ic = super.onCreateInputConnection(outAttrs) ?: return null
                    EditorInfoCompat.setContentMimeTypes(outAttrs, arrayOf("image/png", "image/gif", "image/webp", "image/jpeg"))
                    val callback = InputConnectionCompat.OnCommitContentListener { inputContentInfo, flags, _ ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 &&
                            (flags and InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0
                        ) {
                            runCatching { inputContentInfo.requestPermission() }.onFailure { return@OnCommitContentListener false }
                        }
                        onKeyboardStickerCommitted(inputContentInfo.contentUri)
                        true
                    }
                    return InputConnectionCompat.createWrapper(this, ic, outAttrs, callback)
                }
            }.apply {
                hint = "Message or sticker..."
                setHintTextColor(android.graphics.Color.GRAY)
                setTextColor(android.graphics.Color.WHITE)
                textSize = 14f
                setPadding(36, 24, 36, 24)
                setBackgroundColor(android.graphics.Color.parseColor("#171728"))
                doAfterTextChanged { editable ->
                    val current = editable?.toString() ?: ""
                    if (current != text) onTextChange(current)
                }
            }
        },
        update = { editText ->
            if (editText.text.toString() != text) {
                editText.setText(text)
                editText.setSelection(text.length)
            }
        },
        modifier = modifier.clip(RoundedCornerShape(24.dp))
    )
}

// --- Reusable UI Helpers ---
@Composable
fun CosmicAvatar(name: String, avatarUrl: String, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(CosmicGradient),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl.startsWith("http")) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "P",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp / 2.4).sp
            )
        }
    }
}

@Composable
fun VerifiedBadge(sizeDp: Int) {
    Icon(
        Icons.Filled.Verified,
        contentDescription = "Verified",
        tint = ElectricBlue,
        modifier = Modifier.size(sizeDp.dp)
    )
}

@Composable
fun StatColumn(count: String, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Text(count, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

// --- MediaStore Device Gallery Loader ---
fun loadDeviceGalleryMedia(context: Context): List<LocalGalleryMedia> {
    val result = mutableListOf<LocalGalleryMedia>()
    val collection = MediaStore.Files.getContentUri("external")
    val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Video.Media.DURATION
    )
    val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
    val selectionArgs = arrayOf(
        MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
        MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
    )
    val sortOrder = "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"

    runCatching {
        context.contentResolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
            var count = 0
            while (cursor.moveToNext() && count < 150) {
                val id = cursor.getLong(idCol)
                val mediaType = cursor.getInt(typeCol)
                val isVid = mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val contentUri = if (isVid) {
                    ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                } else {
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                }
                val dur = if (isVid && durCol >= 0) cursor.getLong(durCol) else 0L
                result.add(LocalGalleryMedia(uri = contentUri, isVideo = isVid, durationMs = dur))
                count++
            }
        }
    }
    return result
}

// --- Cloudinary Permanent Media Uploader (Supports Image, Video & Audio) ---
suspend fun uploadPermanentMedia(context: Context, uri: Uri, folder: String): String = withContext(Dispatchers.IO) {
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
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"upload_${System.currentTimeMillis()}\"\r\nContent-Type: application/octet-stream\r\n\r\n")
            out.write(bytes)
            out.writeBytes("\r\n--$boundary--\r\n")
        }
        val responseStr = conn.inputStream.bufferedReader().use { it.readText() }
        JSONObject(responseStr).optString("secure_url", "")
    }.getOrDefault("")
}
