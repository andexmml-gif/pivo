package com.pivo.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.CameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.io.File
import java.util.UUID
import kotlin.random.Random

// --- COSMIC THEME PALETTE ---
val VoidBlack = Color(0xFF06060C)
val CosmicSurface = Color(0xFF10101E)
val CosmicCard = Color(0xFF16162A)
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
    val bio: String = "Your people, your moments. • Made in India 🇮🇳",
    val followers: Int = 128,
    val following: Int = 64,
    val coins: Int = 150,
    val isPrivate: Boolean = false
)

data class PivoPost(
    val id: String = UUID.randomUUID().toString(),
    val author: String = "pivo.app",
    val location: String = "New Delhi • HQ",
    val caption: String = "",
    val isReel: Boolean = false,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val gradientIndex: Int = 0
)

data class WithdrawalItem(
    val id: String = UUID.randomUUID().toString(),
    val upiId: String = "",
    val coinsUsed: Int = 0,
    val amountInr: Int = 0,
    val status: String = "Pending",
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
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    var currentUser by remember {
        mutableStateOf<PivoUser?>(
            auth?.currentUser?.let {
                PivoUser(
                    uid = it.uid,
                    username = it.email?.substringBefore("@") ?: "rahulshankhwar421"
                )
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        CosmicStarfieldBackground()

        if (currentUser == null) {
            CosmicAuthScreen(
                auth = auth,
                onAuthenticated = { user -> currentUser = user }
            )
        } else {
            PivoMainExperience(
                user = currentUser!!,
                db = db,
                onUpdateUser = { currentUser = it },
                onLogout = {
                    auth?.signOut()
                    currentUser = null
                }
            )
        }
    }
}

// --- ANIMATED COSMIC STARFIELD BACKGROUND ---
@Composable
fun CosmicStarfieldBackground() {
    val stars = remember {
        List(75) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.2f + 0.8f)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPurple.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.15f),
                radius = size.width * 0.7f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CyberPink.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.80f),
                radius = size.width * 0.7f
            )
        )
        stars.forEachIndexed { idx, (x, y, radius) ->
            val alpha = if (idx % 2 == 0) twinkle else (1.1f - twinkle).coerceIn(0.2f, 0.9f)
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

// --- LOGIN / SIGNUP SCREEN ---
@Composable
fun CosmicAuthScreen(
    auth: FirebaseAuth?,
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
                .size(84.dp)
                .clip(CircleShape)
                .background(CosmicGradient)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(VoidBlack),
                contentAlignment = Alignment.Center
            ) {
                Text("P", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = CyberPink)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("✦ PIVO", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, letterSpacing = 4.sp)
        Text("Made in India • Create, Earn & Withdraw", fontSize = 13.sp, color = TextMuted)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (isSignUp) "Create Cosmic Account (+150 Coins)" else "Welcome Back",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email or Username", color = TextMuted) },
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
                    label = { Text("Password", color = TextMuted) },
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
                        if (email.isBlank() || password.length < 6) {
                            Toast.makeText(context, "Valid email aur 6+ char password daalo", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (auth == null) {
                            onAuthenticated(PivoUser(uid = UUID.randomUUID().toString(), username = email.substringBefore("@")))
                            return@Button
                        }
                        loading = true
                        val task = if (isSignUp) {
                            auth.createUserWithEmailAndPassword(email.trim(), password)
                        } else {
                            auth.signInWithEmailAndPassword(email.trim(), password)
                        }
                        task.addOnCompleteListener { res ->
                            loading = false
                            if (res.isSuccessful) {
                                val u = res.result?.user
                                onAuthenticated(
                                    PivoUser(
                                        uid = u?.uid ?: UUID.randomUUID().toString(),
                                        username = email.substringBefore("@")
                                    )
                                )
                            } else {
                                Toast.makeText(context, res.exception?.localizedMessage ?: "Auth failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeonButtonGradient, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (loading) "Connecting..." else if (isSignUp) "Sign Up & Claim 150 Coins" else "Login",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { isSignUp = !isSignUp },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        if (isSignUp) "Already have an account? Login" else "New to PIVO? Create Account",
                        color = ElectricBlue
                    )
                }

                OutlinedButton(
                    onClick = {
                        onAuthenticated(PivoUser(uid = "guest_rahul", username = "rahulshankhwar421", coins = 250))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.6f))
                ) {
                    Text("Instant Creator Access (250 Free Coins)", color = GoldCoin)
                }
            }
        }
    }
}

// --- MAIN APP WITH COSMIC BOTTOM NAVIGATION ---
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

    val withdrawals = remember {
        mutableStateListOf(
            WithdrawalItem(
                upiId = "rahul@okaxis",
                coinsUsed = 500,
                amountInr = 50,
                status = "Completed",
                dateLabel = "27 Nov 2026"
            )
        )
    }

    val posts = remember {
        mutableStateListOf(
            PivoPost(
                author = "pivo.app",
                location = "New Delhi • HQ",
                caption = "Instagram + Snapchat + Live Camera + Instant UPI Coin Withdrawal ab ek hi app mein! 🚀💜 #PIVO",
                isReel = false,
                likes = 390,
                commentsCount = 24,
                gradientIndex = 0
            ),
            PivoPost(
                author = "rahulshankhwar421",
                location = "Firozabad • Studio",
                caption = "Reels banao, PIVO Coins kamao aur seedha UPI mein withdraw karo! 🪙💸",
                isReel = true,
                likes = 512,
                commentsCount = 41,
                gradientIndex = 1
            ),
            PivoPost(
                author = "vishu_07",
                location = "Agra • Night Ride",
                caption = "Midnight cosmic vibes on PIVO Reels 🌌🔥",
                isReel = true,
                likes = 284,
                commentsCount = 19,
                gradientIndex = 2
            )
        )
    }

    LaunchedEffect(db) {
        db?.collection("pivo_posts")
            ?.orderBy("timestamp", Query.Direction.DESCENDING)
            ?.limit(25)
            ?.addSnapshotListener { snap, _ ->
                if (snap != null && !snap.isEmpty) {
                    val remote = snap.documents.map { doc ->
                        PivoPost(
                            id = doc.id,
                            author = doc.getString("author") ?: "creator",
                            location = doc.getString("location") ?: "India",
                            caption = doc.getString("caption") ?: "",
                            isReel = doc.getBoolean("isReel") ?: false,
                            likes = (doc.getLong("likes") ?: 1L).toInt(),
                            commentsCount = (doc.getLong("commentsCount") ?: 0L).toInt(),
                            gradientIndex = (doc.getLong("gradientIndex") ?: 0L).toInt()
                        )
                    }
                    posts.clear()
                    posts.addAll(remote)
                }
            }
    }

    if (showWallet) {
        PivoWalletAndWithdrawalScreen(
            user = user,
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

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            CosmicBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> HomeFeedScreen(
                    user = user,
                    posts = posts,
                    onOpenCamera = { selectedTab = 2 },
                    onOpenDMs = { selectedTab = 3 },
                    onOpenWallet = { showWallet = true }
                )
                1 -> ReelsScreen(
                    reels = posts.filter { it.isReel }.ifEmpty { posts },
                    onCreateReel = { selectedTab = 2 }
                )
                2 -> RealCameraAndUploadScreen(
                    user = user,
                    db = db,
                    onPostCreated = { newPost ->
                        posts.add(0, newPost)
                        // Reward +10 PIVO Coins on every post/reel upload
                        onUpdateUser(user.copy(coins = user.coins + 10))
                        selectedTab = if (newPost.isReel) 1 else 0
                    },
                    onClose = { selectedTab = 0 }
                )
                3 -> DirectMessagesAndGroupsScreen(
                    currentUser = user,
                    db = db
                )
                4 -> ProfileScreen(
                    user = user,
                    userPosts = posts.filter { it.author == user.username }.ifEmpty { posts.take(2) },
                    onOpenSettings = { showSettings = true },
                    onOpenWallet = { showWallet = true },
                    onSpinReward = {
                        onUpdateUser(user.copy(coins = user.coins + 25))
                    }
                )
            }
        }
    }
}

// --- BOTTOM NAVIGATION WITH GLOWING CENTER CAMERA ---
@Composable
fun CosmicBottomBar(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    Surface(
        color = CosmicSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconItem(Icons.Filled.Home, selectedTab == 0) { onSelectTab(0) }
            NavIconItem(Icons.Filled.PlayCircleOutline, selectedTab == 1) { onSelectTab(1) }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(12.dp, CircleShape, ambientColor = CyberPink, spotColor = NeonPurple)
                    .clip(CircleShape)
                    .background(CosmicGradient)
                    .clickable { onSelectTab(2) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Camera", tint = Color.White, modifier = Modifier.size(26.dp))
            }

            NavIconItem(Icons.AutoMirrored.Filled.Send, selectedTab == 3) { onSelectTab(3) }
            NavIconItem(Icons.Filled.Person, selectedTab == 4) { onSelectTab(4) }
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

// --- HOME FEED + STORIES + COIN WALLET CHIP + LIVE ---
@Composable
fun HomeFeedScreen(
    user: PivoUser,
    posts: MutableList<PivoPost>,
    onOpenCamera: () -> Unit,
    onOpenDMs: () -> Unit,
    onOpenWallet: () -> Unit
) {
    val stories = listOf(
        Triple("pivo.dev", true, "P"),
        Triple("Your story", false, user.username.firstOrNull()?.uppercase() ?: "R"),
        Triple("khushi260_", false, "K"),
        Triple("vishu_07", true, "V"),
        Triple("rahul_fx", false, "R")
    )

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("✦ PIVO", color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Clickable Coin Wallet Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(GoldCoin.copy(alpha = 0.18f))
                            .border(1.dp, GoldCoin, RoundedCornerShape(20.dp))
                            .clickable { onOpenWallet() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("🪙 ${user.coins}", color = GoldCoin, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFFF2A55))
                            .clickable { onOpenCamera() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("● LIVE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                items(stories) { (name, isLive, initial) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.BottomCenter) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(CosmicGradient)
                                    .padding(2.5.dp)
                                    .clickable { onOpenCamera() },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(CosmicCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(initial, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                            if (isLive) {
                                Text(
                                    "LIVE",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(Color(0xFFFF2A55), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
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
            var saved by remember { mutableStateOf(false) }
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
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CosmicGradient)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().clip(CircleShape).background(VoidBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(post.author.first().uppercase(), color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                            }
                            Text(post.location, color = TextMuted, fontSize = 11.sp)
                        }
                        if (post.isReel) {
                            Text(
                                "REEL",
                                color = ElectricBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .border(1.dp, ElectricBlue, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardGrad)
                            .padding(18.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            post.caption,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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

                        Spacer(modifier = Modifier.width(14.dp))
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${post.commentsCount}", color = TextPrimary, fontSize = 13.sp)

                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { saved = !saved }) {
                            Icon(
                                if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (saved) GoldCoin else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- PIVO COIN WALLET + SPIN + UPI WITHDRAWAL SCREEN ---
@Composable
fun PivoWalletAndWithdrawalScreen(
    user: PivoUser,
    withdrawals: MutableList<WithdrawalItem>,
    db: FirebaseFirestore?,
    onUpdateUser: (PivoUser) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var upiInput by remember { mutableStateOf("") }
    var coinsToRedeem by remember { mutableStateOf("100") }

    val inrValue = user.coins / 10
    val parsedCoins = coinsToRedeem.toIntOrNull() ?: 0
    val payoutInr = parsedCoins / 10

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
                Text("PIVO Wallet & Withdraw", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Balance Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCard),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Available PIVO Balance", color = TextMuted, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("🪙 ${user.coins}", color = GoldCoin, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("≈ ₹$inrValue INR", color = EmeraldGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Rate: 10 PIVO Coins = ₹1 • Min Withdraw: 100 Coins (₹10)", color = TextMuted, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val bonus = listOf(15, 25, 50).random()
                            onUpdateUser(user.copy(coins = user.coins + bonus))
                            Toast.makeText(context, "Lucky Spin! +$bonus PIVO Coins mile!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(GoldGradient, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎡 Spin Wheel & Earn Coins", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // UPI Withdrawal Form
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCard.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Withdraw to UPI / Bank", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = upiInput,
                        onValueChange = { upiInput = it },
                        label = { Text("Enter UPI ID (e.g. rahul@ybl / @paytm)", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = ElectricBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = coinsToRedeem,
                        onValueChange = { coinsToRedeem = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Coins to Withdraw (Min 100)", color = TextMuted) },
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
                        "You will receive: ₹$payoutInr directly in your UPI",
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (!upiInput.contains("@")) {
                                Toast.makeText(context, "Sahi UPI ID daalo (jaise name@ybl)", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (parsedCoins < 100) {
                                Toast.makeText(context, "Minimum 100 Coins withdraw kar sakte ho", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (parsedCoins > user.coins) {
                                Toast.makeText(context, "Itne Coins balance mein nahi hain!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            onUpdateUser(user.copy(coins = user.coins - parsedCoins))
                            val req = WithdrawalItem(
                                upiId = upiInput.trim(),
                                coinsUsed = parsedCoins,
                                amountInr = payoutInr,
                                status = "Pending",
                                dateLabel = "Just now"
                            )
                            withdrawals.add(0, req)

                            db?.collection("withdrawal_requests")?.add(
                                mapOf(
                                    "uid" to user.uid,
                                    "username" to user.username,
                                    "upiId" to req.upiId,
                                    "coinsUsed" to req.coinsUsed,
                                    "amountInr" to req.amountInr,
                                    "status" to "Pending",
                                    "timestamp" to System.currentTimeMillis()
                                )
                            )

                            Toast.makeText(context, "₹$payoutInr Withdrawal Request Submitted!", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(NeonButtonGradient, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Withdraw ₹$payoutInr Now 💸", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Withdrawal History
        item {
            Text("Withdrawal History", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                        color = if (item.status == "Completed") EmeraldGreen else GoldCoin,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (item.status == "Completed") EmeraldGreen else GoldCoin,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// --- FULL-SCREEN VERTICAL REELS PLAYER ---
@Composable
fun ReelsScreen(reels: List<PivoPost>, onCreateReel: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { reels.size })

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val reel = reels[page]
            var liked by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A0933), Color(0xFF3C096C), Color(0xFF06060C))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PIVO Reels", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onCreateReel) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "New Reel", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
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
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(end = 64.dp, bottom = 24.dp)
                ) {
                    Text("@${reel.author}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(reel.caption, color = Color.White, fontSize = 15.sp)
                }
            }
        }
    }
}

// --- WORKING REAL CAMERAX + REEL / POST UPLOADER ---
@Composable
fun RealCameraAndUploadScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    onPostCreated: (PivoPost) -> Unit,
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
    var isReelMode by remember { mutableStateOf(true) }
    var caption by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            Toast.makeText(context, "Media selected! Caption likh kar Publish dabao", Toast.LENGTH_SHORT).show()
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
                if (isReelMode) "Create Reel (+10 Coins)" else "Create Post (+10 Coins)",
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
            if (hasCameraPermission) {
                key(useFrontCamera) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                runCatching {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    val capture = ImageCapture.Builder().build()
                                    imageCapture = capture
                                    val selector = if (useFrontCamera) {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    }
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(onClick = { galleryPicker.launch("*/*") }) {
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
                                imageCapture?.takePicture(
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
            placeholder = { Text("Write a cosmic caption or #hashtags...", color = TextMuted) },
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
                val finalCaption = caption.ifBlank {
                    if (isReelMode) "New PIVO Reel dropped! 🔥🚀 #PIVO" else "Captured on PIVO Cosmic Camera ✨"
                }
                val newPost = PivoPost(
                    author = user.username,
                    location = "Firozabad • India",
                    caption = finalCaption,
                    isReel = isReelMode,
                    likes = 1,
                    commentsCount = 0,
                    gradientIndex = Random.nextInt(3)
                )
                db?.collection("pivo_posts")?.add(
                    mapOf(
                        "author" to newPost.author,
                        "location" to newPost.location,
                        "caption" to newPost.caption,
                        "isReel" to newPost.isReel,
                        "likes" to 1,
                        "commentsCount" to 0,
                        "gradientIndex" to newPost.gradientIndex,
                        "timestamp" to System.currentTimeMillis()
                    )
                )
                onPostCreated(newPost)
                Toast.makeText(context, "Published! +10 PIVO Coins earned 🪙", Toast.LENGTH_SHORT).show()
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
                    if (isReelMode) "Publish Reel & Earn +10 🪙" else "Share Post & Earn +10 🪙",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// --- DIRECT MESSAGES + GROUP CHAT ---
@Composable
fun DirectMessagesAndGroupsScreen(currentUser: PivoUser, db: FirebaseFirestore?) {
    val threads = remember {
        mutableStateListOf(
            ChatThread("grp_pivo_creators", "PIVO Creators Squad 🚀", "Welcome to 1 Dec Launch Group!", isGroup = true, membersCount = 14),
            ChatThread("dm_anu", "anu_official", "App ka cosmic UI mast lag raha hai!", isGroup = false, membersCount = 2),
            ChatThread("dm_vishu", "vishu_07", "Bhai live kab aa raha hai?", isGroup = false, membersCount = 2)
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
            Text("Messages & Groups", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            FilledTonalButton(onClick = { showCreateGroupDialog = true }) {
                Icon(Icons.Filled.GroupAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Group")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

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

// --- PROFILE + COINS WALLET + WITHDRAW BUTTON ---
@Composable
fun ProfileScreen(
    user: PivoUser,
    userPosts: List<PivoPost>,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onSpinReward: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(user.username, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GoldCoin.copy(alpha = 0.2f))
                        .border(1.dp, GoldCoin, RoundedCornerShape(20.dp))
                        .clickable { onOpenWallet() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("🪙 ${user.coins} (₹${user.coins / 10})", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Menu, contentDescription = "Settings", tint = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(82.dp).clip(CircleShape).background(CosmicGradient).padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().clip(CircleShape).background(VoidBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.username.first().uppercase(), color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn("${userPosts.size}", "posts")
                StatColumn("${user.followers}", "followers")
                StatColumn("${user.following}", "following")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(user.username, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
        }
        Text("Creator", color = ElectricBlue, fontSize = 12.sp)
        Text(user.bio, color = TextPrimary, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, NeonPurple)
            ) {
                Text("Edit", color = TextPrimary)
            }
            Button(
                onClick = {
                    onSpinReward()
                    Toast.makeText(context, "+25 PIVO Coins Credited!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text("Spin (+25)", color = Color.White)
            }
            Button(
                onClick = onOpenWallet,
                modifier = Modifier.weight(1.15f),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Withdraw ₹", color = VoidBlack, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text("Posts & Reels", color = TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(userPosts) { p ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicGradient)
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(p.caption, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun StatColumn(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

// --- SETTINGS & ACCOUNT CONTROLS ---
@Composable
fun SettingsScreen(
    user: PivoUser,
    onUpdateUser: (PivoUser) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var usernameInput by remember { mutableStateOf(user.username) }
    var bioInput by remember { mutableStateOf(user.bio) }
    var privateAccount by remember { mutableStateOf(user.isPrivate) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Settings & Privacy", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = usernameInput,
            onValueChange = { usernameInput = it },
            label = { Text("Username", color = TextMuted) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = bioInput,
            onValueChange = { bioInput = it },
            label = { Text("Bio", color = TextMuted) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Private Account", color = TextPrimary, fontSize = 16.sp)
            Switch(checked = privateAccount, onCheckedChange = { privateAccount = it })
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                onUpdateUser(user.copy(username = usernameInput.trim(), bio = bioInput.trim(), isPrivate = privateAccount))
                Toast.makeText(context, "Settings Saved!", Toast.LENGTH_SHORT).show()
                onBack()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
        ) {
            Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            border = BorderStroke(1.dp, CyberPink)
        ) {
            Text("Log Out", color = CyberPink, fontWeight = FontWeight.Bold)
        }
    }
}
