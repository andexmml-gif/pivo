package com.pivo.app

import android.content.Context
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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
import com.pivo.app.ui.screens.PivoMotion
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
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val PIVO_VERSION_JSON_URL = "https://andexmml-gif.github.io/Pivo-web/version.json"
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    val scope = rememberCoroutineScope()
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

    LaunchedEffect(Unit) {
        if (PIVO_VERSION_JSON_URL.contains("YOUR_WEBSITE") || PIVO_VERSION_JSON_URL.isBlank()) {
            return@LaunchedEffect
        }
        val remote = PivoUpdater.checkForUpdate(PIVO_VERSION_JSON_URL)
        if (remote != null && remote.versionCode > currentVersionCode) {
            pendingUpdate = remote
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
                maybeShowPostLoginBetaPopup()
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    pendingUpdate?.let { info ->
        AlertDialog(
            onDismissRequest = { if (!info.mandatory) pendingUpdate = null },
            title = { Text("Update PIVO (${info.versionName})") },
            text = { Text(info.notes.ifBlank { "A new version of PIVO is available." }) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!PivoUpdater.canInstallApks(context)) {
                            PivoUpdater.openUnknownSourcesSettings(context)
                            Toast.makeText(
                                context,
                                "Allow install from this source, then tap Update again",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            PivoUpdater.downloadAndInstall(
                                context = context,
                                info = info,
                                onDownloadStarted = {
                                    Toast.makeText(context, "Downloading PIVO update...", Toast.LENGTH_SHORT).show()
                                }
                            )
                            pendingUpdate = null
                        }
                    }
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                if (!info.mandatory) {
                    TextButton(onClick = { pendingUpdate = null }) {
                        Text("Later")
                    }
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
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    PivoMotion.screenTransition(
                        isBack = isBackNavigation,
                        isReelOpen = targetState == MainTab.REELS && animateReelEntry
                    )
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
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
