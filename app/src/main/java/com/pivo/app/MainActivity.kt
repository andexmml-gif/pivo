package com.pivo.app

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.components.PivoLaunchOverlay
import com.pivo.app.ui.screens.AuthScreen
import com.pivo.app.ui.screens.ChatListScreen
import com.pivo.app.ui.screens.ChatScreen
import com.pivo.app.ui.screens.ExploreSearchScreen
import com.pivo.app.ui.screens.HomeFeedScreen
import com.pivo.app.ui.screens.ModernPivoBottomBar
import com.pivo.app.ui.screens.NotificationsScreen
import com.pivo.app.ui.screens.PivoStoryStudioScreen
import com.pivo.app.ui.screens.PivoStudioEditorScreen
import com.pivo.app.ui.screens.ProfileScreen
import com.pivo.app.ui.screens.ReelsScreen
import com.pivo.app.ui.screens.SpinAndSettingsView
import com.pivo.app.ui.screens.UploadedVideoEntry
import com.pivo.app.ui.screens.UserProfileScreen
import com.pivo.app.ui.theme.PivoTheme
import com.pivo.app.ui.theme.VoidBlack
import com.pivo.app.update.PivoUpdateInfo
import com.pivo.app.update.PivoUpdater
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.io.StringWriter
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private const val PIVO_VERSION_JSON_URL = "https://pivoapp.pages.dev/version.json"
private const val PREFS_PIVO_NOTICES = "pivo_notices_prefs"
private const val KEY_POST_LOGIN_BETA_SHOWN = "shown_post_login_beta_v1"

private const val POST_LOGIN_BETA_VOICE_HI =
    "PIVO में आपका स्वागत है! हम जानते हैं कि अभी हम शुरुआत में हैं, इसलिए ऐप में ग्लिच या बग आना एक आम बात है। हम इसे एक से दो अपडेट्स में ठीक कर देंगे। आप पहले हमारा पूरा ऐप इस्तेमाल कर लें, फिर बाद में अगर कोई ग्लिच दिखे तो सेटिंग्स में जाकर अबाउट PIVO पर क्लिक करें। वहाँ व्हाट्सएप चैट और ईमेल का ऑप्शन है, वहाँ से डायरेक्ट फ़ीडबैक भेज दें।"

private const val POST_LOGIN_BETA_VOICE_EN =
    "Welcome to PIVO! We know we are just getting started, so occasional glitches and bugs are normal. We will fix them within one to two updates. Please explore the full app first, and if you spot any glitch later, go to Settings and tap About PIVO. There you have WhatsApp chat and support email options to send your feedback directly."

private enum class MainTab(val label: String, val icon: ImageVector, val route: String) {
    HOME("Home", Icons.Default.Home, "home"),
    EXPLORE("Explore", Icons.Default.Search, "explore"),
    CREATE("Create", Icons.Default.AddCircle, "create"),
    REELS("Reels", Icons.Default.Movie, "reels"),
    CHATS("Chats", Icons.AutoMirrored.Filled.Chat, "chats"),
    PROFILE("Profile", Icons.Default.Person, "profile")
}

private val TabsWithOwnBottomBar = setOf(MainTab.EXPLORE, MainTab.CHATS)

private fun updateUserPresence(isOnline: Boolean) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val payload = mapOf(
        "isOnline" to isOnline,
        "lastSeen" to System.currentTimeMillis()
    )
    FirebaseFirestore.getInstance()
        .collection("pivo_users")
        .document(uid)
        .set(payload, SetOptions.merge())
}

private suspend fun submitChatReportToFirestore(
    chatId: String,
    reporterUid: String,
    reportedUserId: String,
    messageId: String,
    messagePreview: String,
    reason: String
) {
    val firestore = FirebaseFirestore.getInstance()
    val docRef = firestore.collection("pivo_reports").document()
    val payload = hashMapOf<String, Any>(
        "reportId" to docRef.id,
        "source" to "chat_message",
        "chatId" to chatId,
        "messageId" to messageId,
        "messagePreview" to messagePreview.take(240),
        "reporterUid" to reporterUid,
        "reportedUserId" to reportedUserId,
        "reason" to reason,
        "status" to "pending",
        "createdAt" to System.currentTimeMillis()
    )
    docRef.set(payload).await()
}

class MainActivity : ComponentActivity(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(true)
            .build()
    }

    override fun onResume() {
        super.onResume()
        updateUserPresence(isOnline = true)
    }

    override fun onPause() {
        updateUserPresence(isOnline = false)
        super.onPause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // FILE-BASED CRASH CATCHER: Saves crash to file & shows AlertDialog on next launch
        val crashFile = File(filesDir, "last_crash.txt")
        if (crashFile.exists()) {
            try {
                val savedErr = crashFile.readText()
                crashFile.delete()
                if (!isFinishing) {
                    AlertDialog.Builder(this)
                        .setTitle("PIVO Crash Log")
                        .setMessage(savedErr.take(2000))
                        .setPositiveButton("Copy") { _, _ ->
                            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("PIVO_CRASH", savedErr))
                            Toast.makeText(this, "Copied! Paste in chat", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Close", null)
                        .show()
                }
            } catch (_: Exception) {}
        }

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            try {
                crashFile.writeText(sw.toString())
            } catch (_: Exception) {}
            defaultHandler?.uncaughtException(thread, throwable)
        }

        val repository = PivoRepository()

        setContent {
            PivoTheme {
                var showLaunchAnim by remember { mutableStateOf(true) }

                Box(modifier = Modifier.fillMaxSize()) {
                    PivoRootApp(repository = repository)

                    AnimatedContent(
                        targetState = showLaunchAnim,
                        transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(240)) },
                        label = "launch_overlay_transition"
                    ) { visible ->
                        if (visible) {
                            PivoLaunchOverlay(
                                onFinished = { showLaunchAnim = false }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PivoRootApp(repository: PivoRepository) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    var showAuth by remember { mutableStateOf(auth.currentUser == null) }
    var showSpinAndSettings by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var openAboutPivoDirectly by remember { mutableStateOf(false) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatPeer by remember { mutableStateOf("pivo_user") }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var isBackNavigation by remember { mutableStateOf(false) }
    var selectedReelTarget by remember { mutableStateOf<String?>(null) }
    var animateReelEntry by remember { mutableStateOf(false) }

    val noticePrefs = remember {
        context.getSharedPreferences(PREFS_PIVO_NOTICES, Context.MODE_PRIVATE)
    }
    var showPostLoginBetaPopup by remember { mutableStateOf(false) }

    var pendingUpdate by remember { mutableStateOf<PivoUpdateInfo?>(null) }
    val currentVersionCode = remember { PivoUpdater.getCurrentVersionCode(context) }
    var dismissedUpdateCode by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        if (PIVO_VERSION_JSON_URL.contains("YOUR_WEBSITE") || PIVO_VERSION_JSON_URL.isBlank()) {
            return@LaunchedEffect
        }
        // App khuli ho to har 1 minute mein check; "Update Later" ke baad wahi version dobara nahi
        val activity = context as? ComponentActivity
        while (true) {
            if (activity == null || activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                val remote = PivoUpdater.checkForUpdate(
                    "$PIVO_VERSION_JSON_URL?t=${System.currentTimeMillis()}"
                )
                if (remote != null &&
                    remote.versionCode > currentVersionCode &&
                    remote.versionCode != dismissedUpdateCode
                ) {
                    pendingUpdate = remote
                }
            }
            delay(60_000L)
        }
    }

    var visitedUserProfile by remember { mutableStateOf<PivoUser?>(null) }
    var visitedUserReels by remember { mutableStateOf<List<UploadedVideoEntry>>(emptyList()) }

    val tabHistory = remember { mutableStateListOf<MainTab>() }

    var showStudioEditor by remember { mutableStateOf(false) }
    var studioInitialMode by remember { mutableStateOf("post") }
    var studioOriginTab by remember { mutableStateOf(MainTab.HOME) }

    var showStoryStudio by remember { mutableStateOf(false) }
    var storyOriginTab by remember { mutableStateOf(MainTab.HOME) }

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers by allUsersFlow.collectAsState(initial = ArrayList())

    fun openUserProfileByUid(targetUid: String) {
        if (targetUid.isBlank()) return
        val found = allUsers.firstOrNull { it.uid == targetUid }
        visitedUserProfile = found ?: PivoUser(uid = targetUid, username = "pivo_user")
    }

    fun maybeShowPostLoginBetaPopup() {
        if (!noticePrefs.getBoolean(KEY_POST_LOGIN_BETA_SHOWN, false)) {
            showPostLoginBetaPopup = true
        }
    }

    fun dismissPostLoginBetaPopup() {
        noticePrefs.edit().putBoolean(KEY_POST_LOGIN_BETA_SHOWN, true).apply()
        showPostLoginBetaPopup = false
    }

    LaunchedEffect(showAuth, auth.currentUser?.uid) {
        if (!showAuth && auth.currentUser != null) {
            updateUserPresence(isOnline = true)
            maybeShowPostLoginBetaPopup()
        }
    }

    fun switchTab(target: MainTab) {
        isBackNavigation = false
        showNotifications = false
        visitedUserProfile = null
        visitedUserReels = emptyList()
        if (target == MainTab.CREATE) {
            studioOriginTab = if (currentTab == MainTab.CREATE) MainTab.HOME else currentTab
            studioInitialMode = "post"
            showStudioEditor = true
            return
        }
        if (target != currentTab) {
            if (currentTab != MainTab.CREATE) {
                tabHistory.add(currentTab)
            }
            currentTab = target
        }
    }

    fun stepBackInTabs() {
        isBackNavigation = true
        while (tabHistory.isNotEmpty()) {
            val prev = tabHistory.removeAt(tabHistory.lastIndex)
            if (prev != currentTab && prev != MainTab.CREATE) {
                currentTab = prev
                return
            }
        }
        if (currentTab != MainTab.HOME) {
            currentTab = MainTab.HOME
        }
    }

    fun getSecondaryAccountUid(): String? {
        val currentUid = auth.currentUser?.uid ?: currentUser?.uid.orEmpty()
        return try {
            val prefs = context.getSharedPreferences("pivo_accounts_cache", Context.MODE_PRIVATE)
            val raw = prefs.getString("accounts_v1", "").orEmpty()
            raw.lines().mapNotNull { line ->
                val uidPart = line.substringBefore("|", "").trim()
                if (uidPart.isNotBlank() && uidPart != currentUid) uidPart else null
            }.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    fun switchToSecondaryAccountIfLoggedIn() {
        val nextUid = getSecondaryAccountUid()
        if (nextUid.isNullOrBlank()) {
            Toast.makeText(context, "No other logged-in account available", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(context, "Switching account...", Toast.LENGTH_SHORT).show()
        showNotifications = false
        showAuth = true
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val isLoggedOut = firebaseAuth.currentUser == null
            showAuth = isLoggedOut
            if (isLoggedOut) {
                showNotifications = false
            } else {
                updateUserPresence(isOnline = true)
                maybeShowPostLoginBetaPopup()
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    pendingUpdate?.let { info ->
        PivoInAppUpdateDialog(
            info = info,
            onDismiss = {
                if (!info.mandatory) {
                    dismissedUpdateCode = info.versionCode
                    pendingUpdate = null
                }
            }
        )
    }

    BackHandler(enabled = !showAuth && visitedUserProfile != null) {
        isBackNavigation = true
        visitedUserProfile = null
        visitedUserReels = emptyList()
    }

    BackHandler(enabled = !showAuth && visitedUserProfile == null && showSpinAndSettings) {
        isBackNavigation = true
        showSpinAndSettings = false
        openAboutPivoDirectly = false
    }

    BackHandler(
        enabled = !showAuth && visitedUserProfile == null && !showSpinAndSettings && showNotifications
    ) {
        isBackNavigation = true
        showNotifications = false
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
            !showNotifications &&
            activeChatId != null
    ) {
        isBackNavigation = true
        activeChatId = null
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
            !showNotifications &&
            activeChatId == null &&
            showStoryStudio
    ) {
        isBackNavigation = true
        showStoryStudio = false
        currentTab = storyOriginTab
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
            !showNotifications &&
            activeChatId == null &&
            !showStoryStudio &&
            showStudioEditor
    ) {
        isBackNavigation = true
        showStudioEditor = false
        currentTab = studioOriginTab
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
            !showNotifications &&
            activeChatId == null &&
            !showStoryStudio &&
            !showStudioEditor &&
            (tabHistory.isNotEmpty() || currentTab != MainTab.HOME)
    ) {
        stepBackInTabs()
    }

    if (showAuth) {
        AuthScreen(
            repository = repository,
            onAuthenticated = {
                isBackNavigation = false
                showAuth = false
                showNotifications = false
                visitedUserProfile = null
                visitedUserReels = emptyList()
                tabHistory.clear()
                currentTab = MainTab.HOME
                updateUserPresence(isOnline = true)
                maybeShowPostLoginBetaPopup()
            }
        )
        return
    }

    if (showSpinAndSettings) {
        SpinAndSettingsView(
            repository = repository,
            onBackClick = {
                isBackNavigation = true
                showSpinAndSettings = false
                openAboutPivoDirectly = false
            },
            onSignedOut = {
                updateUserPresence(isOnline = false)
                auth.signOut()
                visitedUserProfile = null
                visitedUserReels = emptyList()
                showSpinAndSettings = false
                showNotifications = false
                openAboutPivoDirectly = false
                activeChatId = null
                showStoryStudio = false
                showStudioEditor = false
                tabHistory.clear()
                showAuth = true
            }
        )
        if (openAboutPivoDirectly) {
            LaunchedEffect(Unit) {
                Toast.makeText(context, "Settings mein About PIVO tap karein", Toast.LENGTH_SHORT).show()
                openAboutPivoDirectly = false
            }
        }
        return
    }

    if (showNotifications) {
        NotificationsScreen(
            onBackClick = {
                isBackNavigation = true
                showNotifications = false
            },
            onOpenUserProfileById = { targetUid ->
                showNotifications = false
                openUserProfileByUid(targetUid)
            },
            onOpenReel = { reelId ->
                showNotifications = false
                selectedReelTarget = reelId
                animateReelEntry = true
                currentTab = MainTab.REELS
            },
            onOpenStory = { _ ->
                showNotifications = false
                storyOriginTab = MainTab.HOME
                showStoryStudio = true
            },
            onOpenAppUpdate = {
                showNotifications = false
                openAboutPivoDirectly = true
                showSpinAndSettings = true
            }
        )
        return
    }

    val currentChatId: String? = activeChatId
    if (currentChatId != null) {
        ChatScreen(
            repository = repository,
            chatId = currentChatId,
            peerUsername = activeChatPeer,
            onBackClick = {
                isBackNavigation = true
                activeChatId = null
            },
            onOpenPeerProfile = { peerUid ->
                activeChatId = null
                openUserProfileByUid(peerUid)
            },
            onOpenReel = { reelId, videoUrl ->
                val target = reelId.trim().ifBlank { videoUrl.trim() }
                activeChatId = null
                if (target.isNotBlank()) {
                    if (currentTab != MainTab.REELS) {
                        tabHistory.add(currentTab)
                    }
                    isBackNavigation = false
                    selectedReelTarget = target
                    animateReelEntry = true
                    currentTab = MainTab.REELS
                }
            }
        )
        return
    }

    if (showStoryStudio) {
        PivoStoryStudioScreen(
            username = currentUser?.username.orEmpty(),
            avatarUrl = currentUser?.avatarUrl.orEmpty(),
            onClose = {
                isBackNavigation = true
                showStoryStudio = false
                currentTab = storyOriginTab
            },
            onStoryPublished = {
                isBackNavigation = true
                showStoryStudio = false
                tabHistory.clear()
                currentTab = MainTab.HOME
            }
        )
        return
    }

    if (showStudioEditor) {
        PivoStudioEditorScreen(
            initialMode = studioInitialMode,
            username = currentUser?.username.orEmpty().ifBlank { "pivo_user" },
            avatarUrl = currentUser?.avatarUrl.orEmpty(),
            onClose = {
                isBackNavigation = true
                showStudioEditor = false
                currentTab = studioOriginTab
            },
            onPublished = {
                isBackNavigation = false
                showStudioEditor = false
                tabHistory.clear()
                currentTab = if (studioInitialMode == "reel") MainTab.REELS else MainTab.HOME
            }
        )
        return
    }

    val activeVisitedUser = visitedUserProfile
    if (activeVisitedUser != null && activeVisitedUser.uid != auth.currentUser?.uid) {
        UserProfileScreen(
            targetUserId = activeVisitedUser.uid,
            repository = repository,
            initialUser = activeVisitedUser,
            onBack = {
                isBackNavigation = true
                visitedUserProfile = null
                visitedUserReels = emptyList()
            },
            onOpenReels = { reelId ->
                isBackNavigation = false
                visitedUserProfile = null
                visitedUserReels = emptyList()
                selectedReelTarget = reelId
                animateReelEntry = true
                currentTab = MainTab.REELS
            }
        )
        return
    }

    val hideGlobalBar = currentTab in TabsWithOwnBottomBar

    Scaffold(
        containerColor = VoidBlack,
        bottomBar = {
            if (!hideGlobalBar) {
                ModernPivoBottomBar(
                    selectedRoute = currentTab.route,
                    onSelectRoute = { route ->
                        MainTab.entries.firstOrNull { it.route == route }?.let { switchTab(it) }
                    },
                    onProfileDoubleTap = { switchToSecondaryAccountIfLoggedIn() }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = if (hideGlobalBar) 0.dp else innerPadding.calculateBottomPadding()
                )
        ) {
            when (currentTab) {
                MainTab.HOME -> HomeFeedScreen(
                    repository = repository,
                    onOpenReels = { reelId ->
                        selectedReelTarget = reelId
                        animateReelEntry = true
                        switchTab(MainTab.REELS)
                    },
                    onOpenMessages = { switchTab(MainTab.CHATS) },
                    onOpenNotifications = { showNotifications = true },
                    onOpenCreateStory = {
                        storyOriginTab = MainTab.HOME
                        showStoryStudio = true
                    },
                    onOpenUserProfile = { targetUid ->
                        openUserProfileByUid(targetUid)
                    }
                )

                MainTab.EXPLORE -> ExploreSearchScreen(
                    repository = repository,
                    onOpenUserProfile = { target ->
                        visitedUserProfile = target
                        visitedUserReels = emptyList()
                    },
                    onOpenUserProfileById = { uid ->
                        openUserProfileByUid(uid)
                    },
                    onOpenReelsFeed = { startVideoId ->
                        selectedReelTarget = startVideoId
                        animateReelEntry = true
                        switchTab(MainTab.REELS)
                    },
                    onSelectBottomRoute = { route ->
                        when (route) {
                            "home" -> switchTab(MainTab.HOME)
                            "chats" -> switchTab(MainTab.CHATS)
                            "profile" -> switchTab(MainTab.PROFILE)
                            "reels" -> {
                                animateReelEntry = true
                                switchTab(MainTab.REELS)
                            }
                        }
                    }
                )

                MainTab.CREATE -> HomeFeedScreen(
                    repository = repository,
                    onOpenReels = { reelId ->
                        selectedReelTarget = reelId
                        animateReelEntry = true
                        switchTab(MainTab.REELS)
                    },
                    onOpenMessages = { switchTab(MainTab.CHATS) },
                    onOpenNotifications = { showNotifications = true },
                    onOpenCreateStory = {
                        storyOriginTab = MainTab.HOME
                        showStoryStudio = true
                    }
                )

                MainTab.REELS -> ReelsScreen(
                    repository = repository,
                    initialReelTarget = selectedReelTarget,
                    onConsumeReelTarget = {
                        selectedReelTarget = null
                        animateReelEntry = false
                    },
                    onOpenSpinAndSettings = { showSpinAndSettings = true }
                )

                MainTab.CHATS -> ChatListScreen(
                    repository = repository,
                    onBackClick = { stepBackInTabs() },
                    onOpenChat = { chatId: String, peerUsername: String ->
                        activeChatId = chatId
                        activeChatPeer = peerUsername
                    },
                    onSelectBottomRoute = { route ->
                        when (route) {
                            "home" -> switchTab(MainTab.HOME)
                            "explore" -> switchTab(MainTab.EXPLORE)
                            "reels" -> {
                                animateReelEntry = true
                                switchTab(MainTab.REELS)
                            }
                            "profile" -> switchTab(MainTab.PROFILE)
                        }
                    }
                )

                MainTab.PROFILE -> ProfileScreen(
                    repository = repository,
                    onOpenSettings = { showSpinAndSettings = true },
                    onOpenReel = { target ->
                        selectedReelTarget = target
                        animateReelEntry = true
                        switchTab(MainTab.REELS)
                    },
                    onAddAccount = { showAuth = true },
                    onCreateAccount = { showAuth = true },
                    onSwitchAccount = { _ -> showAuth = true }
                )
            }

            if (showPostLoginBetaPopup) {
                PivoPostLoginBetaDialog(
                    onDismiss = { dismissPostLoginBetaPopup() },
                    onOpenSettings = {
                        dismissPostLoginBetaPopup()
                        openAboutPivoDirectly = false
                        showSpinAndSettings = true
                    },
                    onOpenAboutPivo = {
                        dismissPostLoginBetaPopup()
                        openAboutPivoDirectly = true
                        showSpinAndSettings = true
                    }
                )
            }
        }
    }
}

@Composable
private fun PivoPostLoginBetaDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAboutPivo: () -> Unit
) {
    val context = LocalContext.current
    var selectedLang by remember { mutableStateOf("hi") }
    var isSpeaking by remember { mutableStateOf(false) }
    var isReady by remember { mutableStateOf(false) }
    var activeQueueLang by remember { mutableStateOf<String?>(null) }
    var userStoppedOrDismissed by remember { mutableStateOf(false) }

    val glassPurple = Color(0xFF140924)
    val neonPink = Color(0xFFEC4899)
    val neonPurple = Color(0xFFA855F7)

    val tts: TextToSpeech? = remember {
        var createdEngine: TextToSpeech? = null
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        createdEngine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                isSpeaking = true
                                activeQueueLang = when (utteranceId) {
                                    "pivo_beta_en_auto", "pivo_beta_en_manual" -> "en"
                                    "pivo_beta_hi_auto", "pivo_beta_hi_manual" -> "hi"
                                    else -> activeQueueLang
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                if (userStoppedOrDismissed) {
                                    isSpeaking = false
                                    activeQueueLang = null
                                    return
                                }
                                if (utteranceId == "pivo_beta_hi_auto") {
                                    try {
                                        createdEngine?.playSilentUtterance(650L, TextToSpeech.QUEUE_ADD, "pivo_beta_gap")
                                        val enVoice = createdEngine?.voices?.firstOrNull { v ->
                                            v.locale.language == "en" && !v.isNetworkConnectionRequired
                                        }
                                        if (enVoice != null) createdEngine?.voice = enVoice else createdEngine?.language = Locale.US
                                        createdEngine?.setSpeechRate(0.96f)
                                        createdEngine?.setPitch(1.0f)
                                        createdEngine?.speak(
                                            POST_LOGIN_BETA_VOICE_EN,
                                            TextToSpeech.QUEUE_ADD,
                                            null,
                                            "pivo_beta_en_auto"
                                        )
                                    } catch (_: Exception) {
                                        isSpeaking = false
                                        activeQueueLang = null
                                    }
                                } else {
                                    isSpeaking = false
                                    activeQueueLang = null
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                isSpeaking = false
                                activeQueueLang = null
                            }
                        })
                        isReady = true
                    } catch (_: Exception) {
                        isReady = false
                    }
                }
            }
            createdEngine = TextToSpeech(context, listener)
        } catch (_: Exception) {
            createdEngine = null
        }
        createdEngine
    }

    fun applyVoiceForLang(lang: String) {
        val engine = tts ?: return
        try {
            if (lang == "en") {
                val enVoice = engine.voices?.firstOrNull { v ->
                    v.locale.language == "en" && !v.isNetworkConnectionRequired
                }
                if (enVoice != null) engine.voice = enVoice else engine.language = Locale.US
                engine.setSpeechRate(0.96f)
                engine.setPitch(1.0f)
            } else {
                val res = engine.setLanguage(Locale("hi", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale.US
                }
                val bestHi = engine.voices?.firstOrNull { v ->
                    v.locale.language == "hi" && !v.isNetworkConnectionRequired &&
                        (v.name.contains("network", ignoreCase = true) ||
                            v.name.contains("hif", ignoreCase = true) ||
                            v.name.contains("default", ignoreCase = true))
                } ?: engine.voices?.firstOrNull { it.locale.language == "hi" }
                if (bestHi != null) engine.voice = bestHi
                engine.setSpeechRate(0.92f)
                engine.setPitch(1.0f)
            }
        } catch (_: Exception) {}
    }

    fun speakSingle(lang: String, isAutoSequence: Boolean) {
        val engine = tts ?: return
        if (!isReady) return
        try {
            userStoppedOrDismissed = false
            applyVoiceForLang(lang)
            val text = if (lang == "en") POST_LOGIN_BETA_VOICE_EN else POST_LOGIN_BETA_VOICE_HI
            val utteranceId = if (isAutoSequence && lang == "hi") {
                "pivo_beta_hi_auto"
            } else if (lang == "en") {
                "pivo_beta_en_manual"
            } else {
                "pivo_beta_hi_manual"
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (_: Exception) {}
    }

    LaunchedEffect(isReady) {
        if (isReady && !userStoppedOrDismissed) {
            speakSingle(lang = "hi", isAutoSequence = true)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            userStoppedOrDismissed = true
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (_: Exception) {}
        }
    }

    fun closeWithStop(action: () -> Unit) {
        userStoppedOrDismissed = true
        isSpeaking = false
        activeQueueLang = null
        try { tts?.stop() } catch (_: Exception) {}
        action()
    }

    Dialog(onDismissRequest = { closeWithStop(onDismiss) }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(neonPink.copy(alpha = 0.65f), neonPurple.copy(alpha = 0.65f))
                    )
                )
                .padding(1.5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.5.dp))
                    .background(glassPurple)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(neonPurple.copy(alpha = 0.22f))
                            .border(1.dp, neonPink.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PIVO • EARLY BETA",
                            color = Color(0xFFF5D0FE),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF281242))
                            .clickable {
                                if (isSpeaking) {
                                    userStoppedOrDismissed = true
                                    isSpeaking = false
                                    activeQueueLang = null
                                    try { tts?.stop() } catch (_: Exception) {}
                                } else if (!isReady) {
                                    Toast.makeText(context, "Voice loading...", Toast.LENGTH_SHORT).show()
                                } else {
                                    speakSingle(lang = selectedLang, isAutoSequence = false)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isSpeaking) "■ Stop" else "🔊 Voice",
                            color = Color(0xFFF472B6),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("hi" to "हिन्दी (Default)", "en" to "English").forEach { (code, label) ->
                        val active = selectedLang == code
                        val playingThis = isSpeaking && activeQueueLang == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) neonPurple.copy(alpha = 0.35f) else Color(0xFF1D1030)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active) neonPink else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedLang = code
                                    if (isReady) {
                                        speakSingle(lang = code, isAutoSequence = false)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (playingThis) "$label •" else label,
                                color = if (active) Color.White else Color(0xFFC4B5FD),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = if (selectedLang == "en") "Welcome to PIVO!" else "PIVO में आपका स्वागत है!",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0D0618).copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selectedLang == "en") {
                            "We know we are just getting started, so occasional glitches and bugs are normal. We will fix them within 1 to 2 updates."
                        } else {
                            "हम जानते हैं कि अभी हम शुरुआत में हैं, इसलिए ऐप में ग्लिच या बग आना एक आम बात है। हम इसे 1 से 2 अपडेट्स में ठीक कर देंगे।"
                        },
                        color = Color(0xFFE2E8F0),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Text(
                        text = if (selectedLang == "en") {
                            "Please explore the full app first. If you spot any glitch later, go to Settings and tap About PIVO — you can send feedback directly via WhatsApp chat or support email."
                        } else {
                            "आप पहले हमारा पूरा ऐप इस्तेमाल कर लें — फिर बाद में अगर कोई ग्लिच दिखे, तो सेटिंग्स में जाकर About PIVO पर क्लिक करें। वहाँ WhatsApp चैट और ईमेल का ऑप्शन है, वहाँ से डायरेक्ट फ़ीडबैक भेज दें।"
                        },
                        color = Color(0xFFE879F9),
                        fontSize = 12.5.sp,
                        lineHeight = 18.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { closeWithStop(onOpenAboutPivo) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = neonPurple)
                    ) {
                        Text(
                            text = if (selectedLang == "en") "About PIVO (WhatsApp / Email)" else "About PIVO (WhatsApp / ईमेल)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { closeWithStop(onDismiss) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (selectedLang == "en") "Use App" else "ऐप इस्तेमाल करें",
                                color = Color(0xFFC4B5FD),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = { closeWithStop(onOpenSettings) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (selectedLang == "en") "Settings" else "सेटिंग्स",
                                color = Color(0xFFF472B6),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PivoInAppUpdateDialog(
    info: PivoUpdateInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var percent by remember { mutableStateOf(0) }
    var downloadedMb by remember { mutableStateOf("0.0") }
    var totalMb by remember { mutableStateOf("...") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun startInAppDownload() {
        if (!PivoUpdater.canInstallApks(context)) {
            PivoUpdater.openUnknownSourcesSettings(context)
            Toast.makeText(
                context,
                "Allow install from this source, then tap Update again",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        isDownloading = true
        errorText = null
        progress = 0f
        percent = 0

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = OkHttpClient()
                val request = Request.Builder().url(info.apkUrl).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    throw Exception("Download failed (${response.code})")
                }

                val body = response.body ?: throw Exception("Empty file")
                val totalBytes = body.contentLength()
                val apkFile = File(context.getExternalFilesDir(null), "pivo-update.apk")

                body.byteStream().use { input ->
                    FileOutputStream(apkFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var bytesRead: Int
                        var downloadedBytes = 0L

                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            if (totalBytes > 0) {
                                val pct = ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100)
                                val frac = (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                val dMb = String.format(Locale.US, "%.1f", downloadedBytes / (1024f * 1024f))
                                val tMb = String.format(Locale.US, "%.1f", totalBytes / (1024f * 1024f))

                                withContext(Dispatchers.Main) {
                                    progress = frac
                                    percent = pct
                                    downloadedMb = dMb
                                    totalMb = tMb
                                }
                            }
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    isDownloading = false
                    percent = 100
                    progress = 1f

                    // Android 6 ka installer content:// link nahi kholta
                    val apkUri = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                        Uri.fromFile(apkFile)
                    } else {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            apkFile
                        )
                    }
                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(apkUri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(installIntent)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isDownloading = false
                    errorText = "Error: ${e.message ?: "Download failed"}"
                }
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isDownloading && !info.mandatory) onDismiss()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF140924))
                .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Update PIVO (${info.versionName})",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = info.notes.ifBlank {
                    "अगर आप नए फ़ीचर्स (new features) और ऐप में आ रहे बग्स (bugs) को फिक्स करना चाहते हैं, तो कृपया ऐप अपडेट करें। अगर आप चाहें तो इसे बाद में भी कर सकते हैं।"
                },
                color = Color(0xFFD8B4FE),
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color(0xFFEC4899),
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Downloading... $percent%",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$downloadedMb / $totalMb MB",
                            color = Color(0xFFC4B5FD),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            errorText?.let {
                Text(text = it, color = Color(0xFFF87171), fontSize = 12.5.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!info.mandatory && !isDownloading) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Update Later",
                            color = Color(0xFFC4B5FD),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = { if (!isDownloading) startInAppDownload() },
                    enabled = !isDownloading,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7))
                ) {
                    Text(
                        text = if (isDownloading) "$percent%" else "Update Now",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
