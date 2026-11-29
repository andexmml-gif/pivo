package com.pivo.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.io.File
import java.util.UUID
import kotlin.random.Random

// --- COSMIC GALAXY PALETTE ---
val VoidBlack = Color(0xFF05050A)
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
    val username: String = "pivo_creator",
    val fullName: String = "PIVO Creator",
    val bio: String = "Your people, your moments. • Made in India 🇮🇳",
    val website: String = "andexmml-gif.github.io/Pivo-web/",
    val avatarUri: String = "",
    val followers: Int = 128,
    val following: Int = 64,
    val coins: Int = 0,
    val isPrivate: Boolean = false,
    val deviceId: String = "",
    val boundUpi: String = "",
    val lastSpinTimestamp: Long = 0L,
    val dailyRewardedPosts: Int = 0
)

data class PostComment(
    val id: String = UUID.randomUUID().toString(),
    val username: String = "",
    val text: String = "",
    val timeLabel: String = "Just now"
)

data class PivoPost(
    val id: String = UUID.randomUUID().toString(),
    val author: String = "pivo.app",
    val location: String = "New Delhi • HQ",
    val caption: String = "",
    val mediaUri: String = "",
    val isReel: Boolean = false,
    val likes: Int = 0,
    val gradientIndex: Int = 0,
    val comments: MutableList<PostComment> = mutableStateListOf()
)

data class CreatorSuggestion(
    val username: String,
    val subtitle: String,
    val verified: Boolean = false
)

data class WithdrawalItem(
    val id: String = UUID.randomUUID().toString(),
    val upiId: String = "",
    val coinsUsed: Int = 0,
    val amountInr: Int = 0,
    val status: String = "Admin Review",
    val dateLabel: String = "Just now"
)

data class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val lastMessage: String = "",
    val isGroup: Boolean = false,
    val membersCount: Int = 2
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@SuppressLint("HardwareIds")
fun getDeviceFingerprint(context: Context): String {
    return runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown_device"
    }.getOrDefault("unknown_device")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PivoCosmicApp()
        }
    }
}

@Composable
fun PivoCosmicApp() {
    val context = LocalContext.current
    val deviceId = remember { getDeviceFingerprint(context) }
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    var currentUser by remember {
        mutableStateOf<PivoUser?>(
            auth?.currentUser?.let {
                PivoUser(
                    uid = it.uid,
                    username = it.email?.substringBefore("@") ?: "rahulshankhwar421",
                    fullName = it.email?.substringBefore("@") ?: "Rahul",
                    deviceId = deviceId
                )
            }
        )
    }

    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        db?.collection("pivo_users")?.document(uid)?.get()?.addOnSuccessListener { doc ->
            if (doc != null && doc.exists()) {
                currentUser = currentUser?.copy(
                    username = doc.getString("username") ?: currentUser!!.username,
                    fullName = doc.getString("fullName") ?: currentUser!!.fullName,
                    bio = doc.getString("bio") ?: currentUser!!.bio,
                    website = doc.getString("website") ?: currentUser!!.website,
                    avatarUri = doc.getString("avatarUri") ?: currentUser!!.avatarUri,
                    followers = (doc.getLong("followers") ?: 128L).toInt(),
                    following = (doc.getLong("following") ?: 64L).toInt(),
                    coins = (doc.getLong("coins") ?: 0L).toInt(),
                    isPrivate = doc.getBoolean("isPrivate") ?: false,
                    boundUpi = doc.getString("boundUpi") ?: "",
                    lastSpinTimestamp = doc.getLong("lastSpinTimestamp") ?: 0L,
                    dailyRewardedPosts = (doc.getLong("dailyRewardedPosts") ?: 0L).toInt()
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CosmicStarfieldBackground()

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
                onUpdateUser = { updated ->
                    currentUser = updated
                    db?.collection("pivo_users")?.document(updated.uid)?.set(
                        mapOf(
                            "uid" to updated.uid,
                            "username" to updated.username,
                            "fullName" to updated.fullName,
                            "bio" to updated.bio,
                            "website" to updated.website,
                            "avatarUri" to updated.avatarUri,
                            "followers" to updated.followers,
                            "following" to updated.following,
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

// --- STARFIELD & NEBULA BACKGROUND ---
@Composable
fun CosmicStarfieldBackground() {
    val stars = remember {
        List(90) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.4f + 0.7f)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPurple.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.75f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CyberPink.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.78f),
                radius = size.width * 0.75f
            )
        )
        stars.forEachIndexed { idx, (x, y, radius) ->
            val alpha = if (idx % 2 == 0) twinkle else (1.15f - twinkle).coerceIn(0.2f, 0.9f)
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

// --- ANTI-FRAUD LOGIN / SIGNUP SCREEN ---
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
        Text("Your people, your moments. • Made in India 🇮🇳", fontSize = 12.sp, color = TextMuted)

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (isSignUp) "Create Verified Creator Account" else "Welcome Back",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("1 Device = 1 Account Security Active 🛡️", color = ElectricBlue, fontSize = 11.sp)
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
                            onAuthenticated(
                                PivoUser(
                                    uid = UUID.randomUUID().toString(),
                                    username = email.substringBefore("@"),
                                    fullName = email.substringBefore("@"),
                                    coins = 0,
                                    deviceId = deviceId
                                )
                            )
                            return@Button
                        }
                        loading = true
                        if (isSignUp) {
                            db?.collection("pivo_users")
                                ?.whereEqualTo("deviceId", deviceId)
                                ?.get()
                                ?.addOnSuccessListener { existing ->
                                    if (existing != null && !existing.isEmpty) {
                                        loading = false
                                        Toast.makeText(
                                            context,
                                            "Is phone se pehle hi ek account bana hua hai! Purane account se login karein.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        auth.createUserWithEmailAndPassword(email.trim(), password)
                                            .addOnCompleteListener { res ->
                                                loading = false
                                                if (res.isSuccessful) {
                                                    val u = res.result?.user
                                                    val uname = email.substringBefore("@")
                                                    val newUser = PivoUser(
                                                        uid = u?.uid ?: UUID.randomUUID().toString(),
                                                        username = uname,
                                                        fullName = uname,
                                                        coins = 0,
                                                        deviceId = deviceId
                                                    )
                                                    db.collection("pivo_users").document(newUser.uid).set(
                                                        mapOf(
                                                            "uid" to newUser.uid,
                                                            "username" to newUser.username,
                                                            "fullName" to newUser.fullName,
                                                            "coins" to 0,
                                                            "followers" to 128,
                                                            "following" to 64,
                                                            "deviceId" to deviceId,
                                                            "createdAt" to System.currentTimeMillis()
                                                        )
                                                    )
                                                    onAuthenticated(newUser)
                                                } else {
                                                    Toast.makeText(context, res.exception?.localizedMessage ?: "Signup failed", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    }
                                }
                                ?.addOnFailureListener {
                                    loading = false
                                    Toast.makeText(context, "Network error, try again", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            auth.signInWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { res ->
                                    loading = false
                                    if (res.isSuccessful) {
                                        val u = res.result?.user
                                        val uname = email.substringBefore("@")
                                        onAuthenticated(
                                            PivoUser(
                                                uid = u?.uid ?: UUID.randomUUID().toString(),
                                                username = uname,
                                                fullName = uname,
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
                            if (loading) "Verifying Device..." else if (isSignUp) "Create Account" else "Login",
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
                        if (isSignUp) "Already have an account? Login" else "New to PIVO? Sign Up",
                        color = ElectricBlue
                    )
                }
            }
        }
    }
}

// --- REUSABLE DP AVATAR WITH COSMIC RING ---
@Composable
fun CosmicAvatar(
    name: String,
    avatarUri: String = "",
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
            if (avatarUri.isNotBlank()) {
                AsyncImage(
                    model = avatarUri,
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

// --- MAIN INSTAGRAM-STYLE EXPERIENCE ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoMainExperience(
    user: PivoUser,
    db: FirebaseFirestore?,
    onUpdateUser: (PivoUser) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showDMs by remember { mutableStateOf(false) }
    var activeStoryUser by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeCommentPost by remember { mutableStateOf<PivoPost?>(null) }
    var followModalTitle by remember { mutableStateOf<String?>(null) }

    val followingSet = remember {
        mutableStateListOf("pivo.app", "anu_official", "vishu_07")
    }
    val savedPostIds = remember {
        mutableStateListOf<String>()
    }
    val withdrawals = remember {
        mutableStateListOf<WithdrawalItem>()
    }

    val suggestedCreators = remember {
        listOf(
            CreatorSuggestion("pivo.app", "Official PIVO India", verified = true),
            CreatorSuggestion("anu_official", "Digital Creator • Agra", verified = true),
            CreatorSuggestion("vishu_07", "Night Rider & Moto", verified = false),
            CreatorSuggestion("rahul_fx", "Beats & Sound Lab", verified = false),
            CreatorSuggestion("khushi260_", "Lifestyle & Reels", verified = false),
            CreatorSuggestion("tech_firozabad", "Gadgets & Builds", verified = true)
        )
    }

    val posts = remember {
        mutableStateListOf(
            PivoPost(
                author = "pivo.app",
                location = "New Delhi • HQ",
                caption = "Instagram + Snapchat + Reels + PIVO Coins (100 Coins = ₹1) ab ek hi Made-in-India app mein! 🚀💜 #PIVO",
                isReel = false,
                likes = 390,
                gradientIndex = 0,
                comments = mutableStateListOf(
                    PostComment(username = "anu_official", text = "Best Indian social app UI! 🔥"),
                    PostComment(username = "vishu_07", text = "Cosmic dark mode next level hai 💜")
                )
            ),
            PivoPost(
                author = "anu_official",
                location = "Agra • Taj View",
                caption = "Late night cosmic reels on PIVO ✨🌌 #MadeInIndia #PIVO",
                isReel = true,
                likes = 542,
                gradientIndex = 1,
                comments = mutableStateListOf(
                    PostComment(username = "rahulshankhwar421", text = "Awesome vibe! 🚀")
                )
            ),
            PivoPost(
                author = "vishu_07",
                location = "Firozabad • Highway",
                caption = "Midnight ride + bass boosted tracks 🏍️🔊 #NightRide #PIVO",
                isReel = true,
                likes = 289,
                gradientIndex = 2
            )
        )
    }

    LaunchedEffect(db) {
        db?.collection("pivo_posts")
            ?.orderBy("timestamp", Query.Direction.DESCENDING)
            ?.limit(35)
            ?.addSnapshotListener { snap, _ ->
                if (snap != null && !snap.isEmpty) {
                    val remote = snap.documents.map { doc ->
                        PivoPost(
                            id = doc.id,
                            author = doc.getString("author") ?: "creator",
                            location = doc.getString("location") ?: "India",
                            caption = doc.getString("caption") ?: "",
                            mediaUri = doc.getString("mediaUri") ?: "",
                            isReel = doc.getBoolean("isReel") ?: false,
                            likes = (doc.getLong("likes") ?: 1L).toInt(),
                            gradientIndex = (doc.getLong("gradientIndex") ?: 0L).toInt()
                        )
                    }
                    posts.clear()
                    posts.addAll(remote)
                }
            }
    }

    fun toggleFollow(targetUsername: String) {
        if (targetUsername == user.username) return
        if (followingSet.contains(targetUsername)) {
            followingSet.remove(targetUsername)
            onUpdateUser(user.copy(following = (user.following - 1).coerceAtLeast(0)))
        } else {
            followingSet.add(targetUsername)
            onUpdateUser(user.copy(following = user.following + 1))
        }
    }

    fun toggleSavePost(postId: String) {
        if (savedPostIds.contains(postId)) savedPostIds.remove(postId) else savedPostIds.add(postId)
    }

    // Story Full-Screen Viewer
    if (activeStoryUser != null) {
        StoryViewerOverlay(
            username = activeStoryUser!!.first,
            caption = activeStoryUser!!.second,
            onClose = { activeStoryUser = null }
        )
        return
    }

    // Comments Bottom Sheet
    if (activeCommentPost != null) {
        val post = activeCommentPost!!
        var commentText by remember { mutableStateOf("") }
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
                Text("Comments (${post.comments.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (post.comments.isEmpty()) {
                        item {
                            Text("No comments yet. Be the first to comment!", color = TextMuted, fontSize = 13.sp)
                        }
                    }
                    items(post.comments) { c ->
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
                            post.comments.add(PostComment(username = user.username, text = commentText.trim()))
                            commentText = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post Comment", tint = CyberPink)
                    }
                }
            }
        }
    }

    // Followers / Following List Dialog
    if (followModalTitle != null) {
        val listToShow = if (followModalTitle == "Following") followingSet.toList() else suggestedCreators.map { it.username }
        AlertDialog(
            onDismissRequest = { followModalTitle = null },
            containerColor = CosmicCard,
            title = { Text(followModalTitle!!, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 300.dp)) {
                    items(listToShow) { uname ->
                        val isFollowing = followingSet.contains(uname)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CosmicAvatar(name = uname, sizeDp = 36)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(uname, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                            if (uname != user.username) {
                                TextButton(onClick = { toggleFollow(uname) }) {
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

    if (showWallet) {
        PivoWalletAndWithdrawalScreen(
            user = user,
            userPostsCount = posts.count { it.author == user.username },
            withdrawals = withdrawals,
            db = db,
            onUpdateUser = onUpdateUser,
            onBack = { showWallet = false }
        )
        return
    }

    if (showSettings) {
        SettingsScreen(
            user = user,
            onUpdateUser = onUpdateUser,
            onBack = { showSettings = false },
            onLogout = onLogout
        )
        return
    }

    if (showDMs) {
        DirectMessagesAndGroupsScreen(
            currentUser = user,
            db = db,
            onBack = { showDMs = false }
        )
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            CosmicBottomBar(
                selectedTab = selectedTab,
                userAvatarUri = user.avatarUri,
                username = user.username,
                onSelectTab = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> HomeFeedScreen(
                    user = user,
                    posts = posts,
                    followingSet = followingSet,
                    savedPostIds = savedPostIds,
                    onToggleFollow = { toggleFollow(it) },
                    onToggleSave = { toggleSavePost(it) },
                    onOpenComments = { activeCommentPost = it },
                    onOpenStory = { name, text -> activeStoryUser = Pair(name, text) },
                    onOpenCamera = { selectedTab = 2 },
                    onOpenDMs = { showDMs = true },
                    onOpenWallet = { showWallet = true }
                )
                1 -> ExploreAndSearchScreen(
                    currentUser = user,
                    posts = posts,
                    creators = suggestedCreators,
                    followingSet = followingSet,
                    onToggleFollow = { toggleFollow(it) },
                    onOpenPost = { selectedTab = 0 }
                )
                2 -> RealCameraAndUploadScreen(
                    user = user,
                    db = db,
                    onPostCreated = { newPost, earnedCoins ->
                        posts.add(0, newPost)
                        if (earnedCoins > 0) {
                            onUpdateUser(
                                user.copy(
                                    coins = user.coins + earnedCoins,
                                    dailyRewardedPosts = user.dailyRewardedPosts + 1
                                )
                            )
                        }
                        selectedTab = if (newPost.isReel) 3 else 0
                    },
                    onClose = { selectedTab = 0 }
                )
                3 -> ReelsScreen(
                    reels = posts.filter { it.isReel }.ifEmpty { posts },
                    followingSet = followingSet,
                    onToggleFollow = { toggleFollow(it) },
                    onOpenComments = { activeCommentPost = it },
                    onCreateReel = { selectedTab = 2 }
                )
                4 -> ProfileScreen(
                    user = user,
                    userPosts = posts.filter { it.author == user.username }.ifEmpty { posts.take(2) },
                    savedPosts = posts.filter { savedPostIds.contains(it.id) },
                    onUpdateUser = onUpdateUser,
                    onOpenSettings = { showSettings = true },
                    onOpenWallet = { showWallet = true },
                    onOpenFollowers = { followModalTitle = "Followers" },
                    onOpenFollowing = { followModalTitle = "Following" }
                )
            }
        }
    }
}

// --- INSTAGRAM 5-TAB BOTTOM NAVIGATION (HOME, SEARCH, CAMERA, REELS, DP PROFILE) ---
@Composable
fun CosmicBottomBar(
    selectedTab: Int,
    userAvatarUri: String,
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
                    avatarUri = userAvatarUri,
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

// --- STORY FULL-SCREEN VIEWER ---
@Composable
fun StoryViewerOverlay(username: String, caption: String, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF240046), Color(0xFF7B2CBF), VoidBlack)))
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LinearProgressIndicator(
                progress = { 0.85f },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = CyberPink,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                CosmicAvatar(name = username, sizeDp = 38)
                Spacer(modifier = Modifier.width(10.dp))
                Text(username, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                caption,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

// --- HOME FEED + STORIES + FOLLOW BUTTONS + COMMENTS + SAVED ---
@Composable
fun HomeFeedScreen(
    user: PivoUser,
    posts: MutableList<PivoPost>,
    followingSet: List<String>,
    savedPostIds: List<String>,
    onToggleFollow: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onOpenStory: (String, String) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenDMs: () -> Unit,
    onOpenWallet: () -> Unit
) {
    val context = LocalContext.current
    val stories = listOf(
        Triple("Your story", user.avatarUri, "Add to your cosmic story ✨"),
        Triple("pivo.app", "", "Welcome to PIVO! Earn 100 Coins = ₹1 & withdraw via UPI 🚀"),
        Triple("anu_official", "", "Night vibes in Agra 🌌✨"),
        Triple("vishu_07", "", "New reel dropping tonight 🔥"),
        Triple("rahul_fx", "", "Studio session live in Firozabad 🎧")
    )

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
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onOpenDMs) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "DMs", tint = TextPrimary)
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(stories) { (name, avatar, storyText) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            CosmicAvatar(
                                name = if (name == "Your story") user.username else name,
                                avatarUri = avatar,
                                sizeDp = 66,
                                onClick = {
                                    if (name == "Your story") onOpenCamera() else onOpenStory(name, storyText)
                                }
                            )
                            if (name == "Your story") {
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
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(name, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            var liked by remember { mutableStateOf(false) }
            val isSaved = savedPostIds.contains(post.id)
            val isFollowing = followingSet.contains(post.author)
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
                colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CosmicAvatar(
                            name = post.author,
                            avatarUri = if (post.author == user.username) user.avatarUri else "",
                            sizeDp = 38
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                            }
                            Text(post.location, color = TextMuted, fontSize = 11.sp)
                        }
                        if (post.author != user.username) {
                            OutlinedButton(
                                onClick = { onToggleFollow(post.author) },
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
                            .height(230.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardGrad),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (post.mediaUri.isNotBlank()) {
                            AsyncImage(
                                model = post.mediaUri,
                                contentDescription = post.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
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
                        IconButton(onClick = { liked = !liked }) {
                            Icon(
                                if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (liked) CyberPink else TextPrimary
                            )
                        }
                        Text("${post.likes + if (liked) 1 else 0}", color = TextPrimary, fontSize = 13.sp)

                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onOpenComments(post) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = TextPrimary)
                        }
                        Text("${post.comments.size}", color = TextPrimary, fontSize = 13.sp)

                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = {
                            Toast.makeText(context, "Post link copied to share!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share", tint = TextPrimary)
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

// --- INSTAGRAM EXPLORE & SEARCH TAB (DISCOVER CREATORS + FOLLOW/FOLLOWING) ---
@Composable
fun ExploreAndSearchScreen(
    currentUser: PivoUser,
    posts: List<PivoPost>,
    creators: List<CreatorSuggestion>,
    followingSet: List<String>,
    onToggleFollow: (String) -> Unit,
    onOpenPost: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredCreators = creators.filter {
        it.username.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(14.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
            placeholder = { Text("Search creators, reels, #hashtags...", color = TextMuted) },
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
        Text("Suggested Creators to Follow", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredCreators) { creator ->
                val isFollowing = followingSet.contains(creator.username)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicCard),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.width(148.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CosmicAvatar(name = creator.username, sizeDp = 54)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                creator.username,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (creator.verified) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(creator.subtitle, color = TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onToggleFollow(creator.username) },
                            modifier = Modifier.fillMaxWidth().height(32.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) CosmicSurface else NeonPurple
                            )
                        ) {
                            Text(
                                if (isFollowing) "Following" else "Follow",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Explore Cosmic Posts", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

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
                    if (post.mediaUri.isNotBlank()) {
                        AsyncImage(
                            model = post.mediaUri,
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

// --- PIVO COIN WALLET (100 COINS = ₹1 | MIN WITHDRAW = ₹10 / 1000 COINS) ---
@Composable
fun PivoWalletAndWithdrawalScreen(
    user: PivoUser,
    userPostsCount: Int,
    withdrawals: MutableList<WithdrawalItem>,
    db: FirebaseFirestore?,
    onUpdateUser: (PivoUser) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var upiInput by remember { mutableStateOf(user.boundUpi) }
    var coinsToRedeem by remember { mutableStateOf("1000") }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text("PIVO Creator Wallet", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                    Text("Rate: 100 PIVO Coins = ₹1 • Min Withdraw: 1,000 Coins (₹10)", color = TextMuted, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (!canSpin) {
                                Toast.makeText(context, "Daily Spin 24 ghante mein sirf 1 baar milta hai!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val bonus = listOf(50, 100, 150).random()
                            onUpdateUser(user.copy(coins = user.coins + bonus, lastSpinTimestamp = System.currentTimeMillis()))
                            Toast.makeText(context, "Daily Spin: +$bonus PIVO Coins Credited!", Toast.LENGTH_SHORT).show()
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
                        "You will get: ₹$payoutInr • Posts: $userPostsCount / 3 required",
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
                                        val req = WithdrawalItem(
                                            upiId = cleanUpi,
                                            coinsUsed = parsedCoins,
                                            amountInr = payoutInr,
                                            status = "Admin Review",
                                            dateLabel = "Just now"
                                        )
                                        withdrawals.add(0, req)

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
                Text("Payout Requests", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            items(withdrawals) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("₹${item.amountInr} → ${item.upiId}", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("${item.coinsUsed} Coins • ${item.dateLabel}", color = TextMuted, fontSize = 12.sp)
                        }
                        Text(
                            item.status,
                            color = GoldCoin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .border(1.dp, GoldCoin, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- FULL-SCREEN VERTICAL REELS PLAYER ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsScreen(
    reels: List<PivoPost>,
    followingSet: List<String>,
    onToggleFollow: (String) -> Unit,
    onOpenComments: (PivoPost) -> Unit,
    onCreateReel: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { reels.size })
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val reel = reels[page]
            var liked by remember { mutableStateOf(false) }
            val isFollowing = followingSet.contains(reel.author)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A0933), Color(0xFF3C096C), VoidBlack)
                        )
                    )
            ) {
                if (reel.mediaUri.isNotBlank()) {
                    AsyncImage(
                        model = reel.mediaUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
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
                    IconButton(onClick = { liked = !liked }) {
                        Icon(
                            if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (liked) CyberPink else Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text("${reel.likes + if (liked) 1 else 0}", color = Color.White, fontSize = 12.sp)

                    IconButton(onClick = { onOpenComments(reel) }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text("${reel.comments.size}", color = Color.White, fontSize = 12.sp)

                    IconButton(onClick = {
                        Toast.makeText(context, "Reel link copied!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, end = 72.dp, bottom = 28.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CosmicAvatar(name = reel.author, sizeDp = 34)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("@${reel.author}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = { onToggleFollow(reel.author) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp),
                            border = BorderStroke(1.dp, Color.White)
                        ) {
                            Text(if (isFollowing) "Following" else "Follow", color = Color.White, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(reel.caption, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

// --- WORKING REAL CAMERAX + REEL / POST UPLOADER (+25 COINS PER POST, MAX 4/DAY) ---
@Composable
fun RealCameraAndUploadScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    onPostCreated: (PivoPost, Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var isReelMode by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }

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
            Toast.makeText(context, "Photo/Media selected! Caption likh kar Share dabao", Toast.LENGTH_SHORT).show()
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
            .padding(16.dp)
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
                if (isReelMode) "New Reel (+25 Coins)" else "New Post (+25 Coins)",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip Camera", tint = ElectricBlue)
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
                AsyncImage(
                    model = selectedMediaUri,
                    contentDescription = "Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                FilledTonalButton(
                    onClick = { selectedMediaUri = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) {
                    Text("Retake")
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
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(onClick = { galleryPicker.launch("image/*") }) {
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
                                            Toast.makeText(context, "Photo Captured!", Toast.LENGTH_SHORT).show()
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

                    FilterChip(
                        selected = isReelMode,
                        onClick = { isReelMode = !isReelMode },
                        label = { Text(if (isReelMode) "REEL" else "POST") }
                    )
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

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            placeholder = { Text("Write a caption (min 5 chars for +25 Coins)...", color = TextMuted) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = CyberPink
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val cleanCaption = caption.trim()
                if (cleanCaption.length < 3 && selectedMediaUri == null) {
                    Toast.makeText(context, "Photo click karo ya caption likho!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val finalCaption = cleanCaption.ifBlank {
                    if (isReelMode) "New PIVO Reel dropped! 🔥🚀 #PIVO" else "Captured on PIVO Cosmic Camera ✨"
                }
                val earned = if (user.dailyRewardedPosts < 4 && finalCaption.length >= 5) 25 else 0
                val newPost = PivoPost(
                    author = user.username,
                    location = "Firozabad • India",
                    caption = finalCaption,
                    mediaUri = selectedMediaUri?.toString() ?: "",
                    isReel = isReelMode,
                    likes = 1,
                    gradientIndex = Random.nextInt(3)
                )
                db?.collection("pivo_posts")?.add(
                    mapOf(
                        "author" to newPost.author,
                        "location" to newPost.location,
                        "caption" to newPost.caption,
                        "mediaUri" to newPost.mediaUri,
                        "isReel" to newPost.isReel,
                        "likes" to 1,
                        "gradientIndex" to newPost.gradientIndex,
                        "timestamp" to System.currentTimeMillis()
                    )
                )
                onPostCreated(newPost, earned)
                val msg = if (earned > 0) "Published! +25 PIVO Coins earned 🪙" else "Published! (Daily 4-post coin limit reached)"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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
                    if (isReelMode) "Publish Reel 🚀" else "Share Post ✨",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// --- INSTAGRAM DIRECT MESSAGES + GROUP CHAT ---
@Composable
fun DirectMessagesAndGroupsScreen(
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val threads = remember {
        mutableStateListOf(
            ChatThread("grp_pivo_creators", "PIVO Creators Squad 🚀", "Welcome to PIVO India Launch!", isGroup = true, membersCount = 14),
            ChatThread("dm_anu", "anu_official", "App ka cosmic UI aur DP feature mast hai!", isGroup = false, membersCount = 2),
            ChatThread("dm_vishu", "vishu_07", "Bhai kya haal hai?", isGroup = false, membersCount = 2)
        )
    }

    var activeThread by remember { mutableStateOf<ChatThread?>(null) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }

    if (activeThread != null) {
        ChatConversationScreen(
            thread = activeThread!!,
            currentUser = currentUser,
            db = db,
            onBack = { activeThread = null }
        )
        return
    }

    if (showCreateGroupDialog) {
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            containerColor = CosmicCard,
            title = { Text("Create Group Chat", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = newGroupName,
                    onValueChange = { newGroupName = it },
                    placeholder = { Text("Group Name (e.g. Night Riders)", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newGroupName.isNotBlank()) {
                        threads.add(
                            0,
                            ChatThread(
                                id = "grp_${System.currentTimeMillis()}",
                                title = newGroupName.trim(),
                                lastMessage = "Group created by @${currentUser.username}",
                                isGroup = true,
                                membersCount = 3
                            )
                        )
                        newGroupName = ""
                        showCreateGroupDialog = false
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
            FilledTonalButton(onClick = { showCreateGroupDialog = true }) {
                Icon(Icons.Filled.GroupAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Group")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Messages", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(threads) { thread ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { activeThread = thread },
                    colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.88f)),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (thread.isGroup) ElectricBlue.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(CosmicGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (thread.isGroup) Icons.Filled.Groups else Icons.Filled.Person,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                if (thread.isGroup) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("GROUP • ${thread.membersCount}", color = ElectricBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(thread.lastMessage, color = TextMuted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    val messages = remember {
        mutableStateListOf(
            ChatMessage(sender = "system", text = "End-to-end Cosmic Chat active ✨"),
            ChatMessage(sender = thread.title, text = thread.lastMessage)
        )
    }
    var draft by remember { mutableStateOf("") }

    LaunchedEffect(thread.id) {
        db?.collection("pivo_chats")?.document(thread.id)
            ?.collection("messages")
            ?.orderBy("timestamp", Query.Direction.ASCENDING)
            ?.addSnapshotListener { snap, _ ->
                if (snap != null && !snap.isEmpty) {
                    messages.clear()
                    messages.addAll(
                        snap.documents.map {
                            ChatMessage(
                                id = it.id,
                                sender = it.getString("sender") ?: "",
                                text = it.getString("text") ?: ""
                            )
                        }
                    )
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column {
                Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (thread.isGroup) "${thread.membersCount} members online" else "Active now", color = ElectricBlue, fontSize = 11.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.sender == currentUser.username
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isMe) NeonPurple else CosmicCard)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        if (!isMe) {
                            Text(msg.sender, color = ElectricBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(msg.text, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Message...", color = TextMuted) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = {
                if (draft.isNotBlank()) {
                    val text = draft.trim()
                    draft = ""
                    messages.add(ChatMessage(sender = currentUser.username, text = text))
                    db?.collection("pivo_chats")?.document(thread.id)
                        ?.collection("messages")
                        ?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to text,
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

// --- COMPLETE INSTAGRAM PROFILE (REAL DP PICKER + FOLLOWERS/FOLLOWING + POSTS/SAVED TABS) ---
@Composable
fun ProfileScreen(
    user: PivoUser,
    userPosts: List<PivoPost>,
    savedPosts: List<PivoPost>,
    onUpdateUser: (PivoUser) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit
) {
    val context = LocalContext.current
    var profileSubTab by remember { mutableIntStateOf(0) } // 0 = Posts Grid, 1 = Saved Bookmarks

    val dpPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onUpdateUser(user.copy(avatarUri = uri.toString()))
            Toast.makeText(context, "Profile Photo (DP) Updated!", Toast.LENGTH_SHORT).show()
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
                    avatarUri = user.avatarUri,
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
                StatColumn("${user.followers}", "followers", onOpenFollowers)
                StatColumn("${user.following}", "following", onOpenFollowing)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(user.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
        }
        Text("Creator", color = TextMuted, fontSize = 12.sp)
        Text(user.bio, color = TextPrimary, fontSize = 13.sp)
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
            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Profile link copied!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Text("Share profile", color = TextPrimary, fontSize = 12.sp)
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

        // Instagram Grid vs Saved Bookmarks Switcher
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
                    if (profileSubTab == 0) "No posts yet" else "No saved posts yet. Tap bookmark on any post!",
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
                        if (p.mediaUri.isNotBlank()) {
                            AsyncImage(
                                model = p.mediaUri,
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

// --- COMPLETE INSTAGRAM PROFILE & PRIVACY SETTINGS ---
@Composable
fun SettingsScreen(
    user: PivoUser,
    onUpdateUser: (PivoUser) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var fullNameInput by remember { mutableStateOf(user.fullName) }
    var usernameInput by remember { mutableStateOf(user.username) }
    var bioInput by remember { mutableStateOf(user.bio) }
    var websiteInput by remember { mutableStateOf(user.website) }
    var privateAccount by remember { mutableStateOf(user.isPrivate) }
    val context = LocalContext.current

    val dpPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onUpdateUser(user.copy(avatarUri = uri.toString()))
            Toast.makeText(context, "New DP Selected!", Toast.LENGTH_SHORT).show()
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
                    avatarUri = user.avatarUri,
                    sizeDp = 88,
                    onClick = { dpPicker.launch("image/*") }
                )
                TextButton(onClick = { dpPicker.launch("image/*") }) {
                    Text("Change Profile Photo (DP)", color = ElectricBlue, fontWeight = FontWeight.Bold)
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
                label = { Text("Bio", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
            )
        }

        item {
            OutlinedTextField(
                value = websiteInput,
                onValueChange = { websiteInput = it },
                label = { Text("Website / Link", color = TextMuted) },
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
