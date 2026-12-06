package com.pivo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.screens.ChatScreen
import com.pivo.app.ui.screens.CreatePostScreen
import com.pivo.app.ui.screens.ExploreSearchScreen
import com.pivo.app.ui.screens.HomeFeedScreen
import com.pivo.app.ui.screens.MessagesScreen
import com.pivo.app.ui.screens.PivoAuthScreen
import com.pivo.app.ui.screens.PivoSplashScreen
import com.pivo.app.ui.screens.ProfileScreen
import com.pivo.app.ui.screens.ReelsScreen
import com.pivo.app.ui.screens.SpinAndSettingsScreen
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoTheme
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack

private enum class PivoRoute {
    SPLASH,
    AUTH,
    HOME,
    EXPLORE,
    CREATE,
    REELS,
    PROFILE,
    MESSAGES,
    CHAT,
    SPIN_SETTINGS
}

private data class BottomNavTab(
    val route: PivoRoute,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PivoTheme {
                PivoAppRoot()
            }
        }
    }
}

@Composable
private fun PivoAppRoot() {
    val repository = remember { PivoRepository() }
    val startRoute = remember {
        if (repository.getCurrentUserId() != null) PivoRoute.HOME else PivoRoute.SPLASH
    }

    var currentRoute by remember { mutableStateOf(startRoute) }
    var activeChatRoomId by remember { mutableStateOf("") }
    var activeChatPeer by remember { mutableStateOf<PivoUser?>(null) }

    val bottomTabs = remember {
        listOf(
            BottomNavTab(PivoRoute.HOME, "Home", Icons.Default.Home),
            BottomNavTab(PivoRoute.EXPLORE, "Explore", Icons.Default.Explore),
            BottomNavTab(PivoRoute.CREATE, "Create", Icons.Default.AddCircle),
            BottomNavTab(PivoRoute.REELS, "Reels", Icons.Default.PlayCircle),
            BottomNavTab(PivoRoute.PROFILE, "Profile", Icons.Default.Person)
        )
    }

    val showBottomBar = currentRoute in setOf(
        PivoRoute.HOME,
        PivoRoute.EXPLORE,
        PivoRoute.REELS,
        PivoRoute.PROFILE
    )

    Scaffold(
        containerColor = VoidBlack,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CosmicSurface,
                    tonalElevation = androidx.compose.ui.unit.dp.times(0)
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentRoute = tab.route },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PivoViolet,
                                selectedTextColor = TextPrimary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = DividerSoft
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
                .background(VoidBlack)
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else androidx.compose.ui.unit.dp.times(0))
        ) {
            when (currentRoute) {
                PivoRoute.SPLASH -> {
                    PivoSplashScreen(
                        onSplashFinished = {
                            currentRoute = if (repository.getCurrentUserId() != null) {
                                PivoRoute.HOME
                            } else {
                                PivoRoute.AUTH
                            }
                        }
                    )
                }

                PivoRoute.AUTH -> {
                    PivoAuthScreen(
                        repository = repository,
                        onAuthSuccess = { currentRoute = PivoRoute.HOME }
                    )
                }

                PivoRoute.HOME -> {
                    HomeFeedScreen(
                        repository = repository,
                        onOpenMessages = { currentRoute = PivoRoute.MESSAGES },
                        onAddStory = { currentRoute = PivoRoute.CREATE }
                    )
                }

                PivoRoute.EXPLORE -> {
                    ExploreSearchScreen(
                        repository = repository
                    )
                }

                PivoRoute.CREATE -> {
                    CreatePostScreen(
                        repository = repository,
                        onPostCreated = { currentRoute = PivoRoute.HOME },
                        onBackClick = { currentRoute = PivoRoute.HOME }
                    )
                }

                PivoRoute.REELS -> {
                    ReelsScreen(repository = repository)
                }

                PivoRoute.PROFILE -> {
                    ProfileScreen(
                        repository = repository,
                        onOpenSettings = { currentRoute = PivoRoute.SPIN_SETTINGS }
                    )
                }

                PivoRoute.MESSAGES -> {
                    MessagesScreen(
                        repository = repository,
                        onBackClick = { currentRoute = PivoRoute.HOME },
                        onOpenChatRoom = { roomId, peer ->
                            activeChatRoomId = roomId
                            activeChatPeer = peer
                            currentRoute = PivoRoute.CHAT
                        }
                    )
                }

                PivoRoute.CHAT -> {
                    ChatScreen(
                        repository = repository,
                        roomId = activeChatRoomId,
                        peerUser = activeChatPeer,
                        onBackClick = { currentRoute = PivoRoute.MESSAGES }
                    )
                }

                PivoRoute.SPIN_SETTINGS -> {
                    SpinAndSettingsScreen(
                        repository = repository,
                        onBackClick = { currentRoute = PivoRoute.PROFILE },
                        onSignedOut = { currentRoute = PivoRoute.AUTH }
                    )
                }
            }
        }
    }
}
