package com.pivo.app

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.pivo.app.ui.screens.AuthScreen
import com.pivo.app.ui.screens.ChatListScreen
import com.pivo.app.ui.screens.ChatScreen
import com.pivo.app.ui.screens.ExploreSearchScreen
import com.pivo.app.ui.screens.HomeFeedScreen
import com.pivo.app.ui.screens.PivoStoryStudioScreen
import com.pivo.app.ui.screens.PivoStudioEditorScreen
import com.pivo.app.ui.screens.ProfileNavGestureBox
import com.pivo.app.ui.screens.ProfileScreen
import com.pivo.app.ui.screens.ReelsScreen
import com.pivo.app.ui.screens.SpinAndSettingsView
import com.pivo.app.ui.screens.UploadedVideoEntry
import com.pivo.app.ui.screens.UserProfileScreen
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoTheme
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.catch

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    EXPLORE("Explore", Icons.Default.Search),
    CREATE("Create", Icons.Default.AddCircle),
    REELS("Reels", Icons.Default.Movie),
    CHATS("Chats", Icons.AutoMirrored.Filled.Chat),
    PROFILE("Profile", Icons.Default.Person)
}

// Un tabs ki screens apna khud ka ModernPivoBottomBar dikhati hain,
// isliye in par global bottom bar hide rahega.
// Agar kisi aur tab par bhi double bar aaye to usse yahan add kar do.
private val TabsWithOwnBottomBar = setOf(MainTab.EXPLORE, MainTab.CHATS)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = PivoRepository()

        setContent {
            PivoTheme {
                PivoRootApp(repository = repository)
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

    BackHandler(enabled = !showAuth && visitedUserProfile != null) {
        visitedUserProfile = null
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
            onBackClick = { activeChatId = null }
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
            onBack = { visitedUserProfile = null },
            onOpenReels = { reelId ->
                visitedUserProfile = null
                selectedReelTarget = reelId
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
                NavigationBar(
                    containerColor = CosmicSurface,
                    contentColor = TextPrimary
                ) {
                    MainTab.entries.forEach { tab: MainTab ->
                        val selected: Boolean = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { switchTab(tab) },
                            icon = {
                                if (tab == MainTab.PROFILE) {
                                    ProfileNavGestureBox(
                                        onSingleTap = { switchTab(MainTab.PROFILE) },
                                        onDoubleTap = { switchToSecondaryAccountIfLoggedIn() },
                                        onLongPress = { switchTab(MainTab.PROFILE) }
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    color = if (selected) TextPrimary else TextSecondary
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PivoViolet,
                                unselectedIconColor = TextSecondary,
                                indicatorColor = DividerSoft.copy(alpha = 0.25f)
                            )
                        )
                    }
                }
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
