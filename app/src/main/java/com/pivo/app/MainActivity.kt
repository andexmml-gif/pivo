package com.pivo.app

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.components.PivoLaunchOverlay
import com.pivo.app.ui.screens.AuthScreen
import com.pivo.app.ui.screens.ChatListScreen
import com.pivo.app.ui.screens.ChatScreen
import com.pivo.app.ui.screens.ExploreSearchScreen
import com.pivo.app.ui.screens.HomeFeedScreen
import com.pivo.app.ui.screens.ModernPivoBottomBar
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
import kotlinx.coroutines.flow.catch

private const val PIVO_VERSION_JSON_URL = "https://andexmml-gif.github.io/Pivo-web/version.json"

private enum class MainTab(val label: String, val icon: ImageVector, val route: String) {
    HOME("Home", Icons.Default.Home, "home"),
    EXPLORE("Explore", Icons.Default.Search, "explore"),
    CREATE("Create", Icons.Default.AddCircle, "create"),
    REELS("Reels", Icons.Default.Movie, "reels"),
    CHATS("Chats", Icons.AutoMirrored.Filled.Chat, "chats"),
    PROFILE("Profile", Icons.Default.Person, "profile")
}

private val TabsWithOwnBottomBar = setOf(MainTab.EXPLORE, MainTab.CHATS)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = PivoRepository()

        setContent {
            PivoTheme {
                var showLaunchAnim by remember { mutableStateOf(true) }

                Box(modifier = Modifier.fillMaxSize()) {
                    PivoRootApp(repository = repository)

                    if (showLaunchAnim) {
                        PivoLaunchOverlay(
                            onFinished = { showLaunchAnim = false }
                        )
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
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatPeer by remember { mutableStateOf("pivo_user") }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedReelTarget by remember { mutableStateOf<String?>(null) }
    var animateReelEntry by remember { mutableStateOf(false) }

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

    fun switchTab(target: MainTab) {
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
        showAuth = true
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            showAuth = firebaseAuth.currentUser == null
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
        visitedUserProfile = null
        visitedUserReels = emptyList()
    }

    BackHandler(enabled = !showAuth && visitedUserProfile == null && showSpinAndSettings) {
        showSpinAndSettings = false
    }

    BackHandler(
        enabled = !showAuth && visitedUserProfile == null && !showSpinAndSettings && activeChatId != null
    ) {
        activeChatId = null
    }

    BackHandler(
        enabled = !showAuth && visitedUserProfile == null && !showSpinAndSettings && activeChatId == null && showStoryStudio
    ) {
        showStoryStudio = false
        currentTab = storyOriginTab
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
            activeChatId == null &&
            !showStoryStudio &&
            showStudioEditor
    ) {
        showStudioEditor = false
        currentTab = studioOriginTab
    }

    BackHandler(
        enabled = !showAuth &&
            visitedUserProfile == null &&
            !showSpinAndSettings &&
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
                showAuth = false
                visitedUserProfile = null
                visitedUserReels = emptyList()
                tabHistory.clear()
                currentTab = MainTab.HOME
            }
        )
        return
    }

    if (showSpinAndSettings) {
        SpinAndSettingsView(
            repository = repository,
            onBackClick = { showSpinAndSettings = false },
            onSignedOut = {
                auth.signOut()
                visitedUserProfile = null
                visitedUserReels = emptyList()
                showSpinAndSettings = false
                activeChatId = null
                showStoryStudio = false
                showStudioEditor = false
                tabHistory.clear()
                showAuth = true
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
            onBackClick = { activeChatId = null },
            onOpenReel = { reelId, videoUrl ->
                val target = reelId.trim().ifBlank { videoUrl.trim() }
                activeChatId = null
                if (target.isNotBlank()) {
                    if (currentTab != MainTab.REELS) {
                        tabHistory.add(currentTab)
                    }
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
                showStoryStudio = false
                currentTab = storyOriginTab
            },
            onStoryPublished = {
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
                showStudioEditor = false
                currentTab = studioOriginTab
            },
            onPublished = {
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
                visitedUserProfile = null
                visitedUserReels = emptyList()
            },
            onOpenReels = { reelId ->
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
                    if (targetState == MainTab.REELS && animateReelEntry) {
                        (fadeIn(tween(220)) + scaleIn(
                            initialScale = 0.90f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )) togetherWith fadeOut(tween(150))
                    } else {
                        fadeIn(tween(160)) togetherWith fadeOut(tween(140))
                    }
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.HOME -> HomeFeedScreen(
                        repository = repository,
                        onOpenReels = { switchTab(MainTab.REELS) },
                        onOpenMessages = { switchTab(MainTab.CHATS) },
                        onOpenCreateStory = {
                            storyOriginTab = MainTab.HOME
                            showStoryStudio = true
                        }
                    )

                    MainTab.EXPLORE -> ExploreSearchScreen(
                        repository = repository,
                        onOpenUserProfile = { target ->
                            visitedUserProfile = target
                            visitedUserReels = emptyList()
                        },
                        onOpenUserProfileById = { uid ->
                            val found = allUsers.firstOrNull { it.uid == uid }
                            if (found != null) {
                                visitedUserProfile = found
                            }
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
                                "reels" -> switchTab(MainTab.REELS)
                            }
                        }
                    )

                    MainTab.CREATE -> HomeFeedScreen(
                        repository = repository,
                        onOpenReels = { switchTab(MainTab.REELS) },
                        onOpenMessages = { switchTab(MainTab.CHATS) },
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
                                "reels" -> switchTab(MainTab.REELS)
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
        }
    }
}
