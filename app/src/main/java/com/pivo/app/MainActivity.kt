package com.pivo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.pivo.app.ui.screens.ProfileScreen
import com.pivo.app.ui.screens.ReelsScreen
import com.pivo.app.ui.screens.SpinAndSettingsView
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
    val auth = remember { FirebaseAuth.getInstance() }
    var showAuth by remember { mutableStateOf(auth.currentUser == null) }
    var showSpinAndSettings by remember { mutableStateOf(false) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatPeer by remember { mutableStateOf("pivo_user") }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }

    // Post & Reel Studio Editor State ("post" or "reel")
    var showStudioEditor by remember { mutableStateOf(false) }
    var studioInitialMode by remember { mutableStateOf("post") }

    // Dedicated Customizable Story Page State
    var showStoryStudio by remember { mutableStateOf(false) }

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            showAuth = firebaseAuth.currentUser == null
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (showAuth) {
        AuthScreen(
            repository = repository,
            onAuthenticated = {
                showAuth = false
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
                showSpinAndSettings = false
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
            onClose = { showStoryStudio = false },
            onStoryPublished = {
                showStoryStudio = false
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
                if (currentTab == MainTab.CREATE) {
                    currentTab = MainTab.HOME
                }
            },
            onPublished = {
                showStudioEditor = false
                currentTab = if (studioInitialMode == "reel") MainTab.REELS else MainTab.HOME
            }
        )
        return
    }

    Scaffold(
        containerColor = VoidBlack,
        bottomBar = {
            NavigationBar(
                containerColor = CosmicSurface,
                contentColor = TextPrimary
            ) {
                MainTab.entries.forEach { tab: MainTab ->
                    val selected: Boolean = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (tab == MainTab.CREATE) {
                                studioInitialMode = "post"
                                showStudioEditor = true
                            } else {
                                currentTab = tab
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.HOME -> HomeFeedScreen(
                    repository = repository,
                    onOpenReels = { currentTab = MainTab.REELS },
                    onOpenMessages = { currentTab = MainTab.CHATS },
                    onOpenCreateStory = {
                        showStoryStudio = true
                    }
                )

                MainTab.EXPLORE -> ExploreSearchScreen(
                    repository = repository,
                    onOpenUserProfile = { _ -> currentTab = MainTab.PROFILE }
                )

                MainTab.CREATE -> HomeFeedScreen(
                    repository = repository,
                    onOpenReels = { currentTab = MainTab.REELS },
                    onOpenMessages = { currentTab = MainTab.CHATS },
                    onOpenCreateStory = {
                        showStoryStudio = true
                    }
                )

                MainTab.REELS -> ReelsScreen(
                    repository = repository,
                    onOpenSpinAndSettings = { showSpinAndSettings = true }
                )

                MainTab.CHATS -> ChatListScreen(
                    repository = repository,
                    onBack = { currentTab = MainTab.HOME },
                    onOpenChatThread = { chatId: String, _: String, peerName: String ->
                        activeChatId = chatId
                        activeChatPeer = peerName
                    },
                    onOpenCoins = { showSpinAndSettings = true }
                )

                MainTab.PROFILE -> ProfileScreen(
                    repository = repository,
                    onOpenSettings = { showSpinAndSettings = true }
                )
            }
        }
    }
}
