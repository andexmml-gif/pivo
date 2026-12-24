package com.pivo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.update.PivoNotificationSounds
import com.pivo.app.update.PivoSoundOption
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private const val SUPPORT_EMAIL = "pivo.app.support@gmail.com"
private const val SUPPORT_HELPLINE = "7464963392"
private const val WHATSAPP_NUMBER = "917464963392"

private val VoidBg = Color(0xFF0B0314)
private val DeepPlumBg = Color(0xFF160529)
private val CardSurface = Color(0xFF1B092E)
private val CardSurfaceElevated = Color(0xFF240B3D)
private val NeonViolet = Color(0xFFA855F7)
private val MagentaGlow = Color(0xFFD946EF)
private val CoinGold = Color(0xFFFACC15)
private val ElectricCyan = Color(0xFF38BDF8)
private val PrimaryInk = Color(0xFFF8FAFC)
private val SecondaryInk = Color(0xFFC4B5FD)
private val MutedInk = Color(0xFF94A3B8)

private enum class SettingsSubPage {
    MAIN,
    PRIVACY_SECURITY,
    NOTIFICATIONS,
    NOTIFICATION_SOUNDS,
    DARK_MODE,
    HELP_CONTACT,
    ABOUT_APP,
    RELEASE_STATUS,
    ADMIN_CONTROLS
}

@Composable
fun SpinAndSettingsView(
    repository: PivoRepository,
    onBackClick: () -> Unit,
    onSignedOut: () -> Unit,
    onAddAccountClick: () -> Unit = {},
    isAppDarkMode: Boolean = true,
    onAppDarkModeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val userFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser by userFlow.collectAsState(initial = null)

    val (versionName, versionCode) = remember(context) {
        readPackageVersion(context)
    }

    var activePage by remember { mutableStateOf(SettingsSubPage.MAIN) }
    var darkModeEnabled by remember(isAppDarkMode) { mutableStateOf(isAppDarkMode) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var selectedSound by remember { mutableStateOf(PivoNotificationSounds.getSelectedSound(context)) }
    var releaseStatusText by remember { mutableStateOf("Tap button to check latest release config") }
    var isCheckingRelease by remember { mutableStateOf(false) }

    var adminHandleInput by remember { mutableStateOf("") }
    var adminTargetUidInput by remember { mutableStateOf("") }
    var adminCoinsInput by remember { mutableStateOf("100") }

    val isAdmin = remember(currentUser) {
        currentUser?.isAdmin == true ||
            currentUser?.username.equals("rahul", ignoreCase = true) ||
            currentUser?.username.equals("pivo", ignoreCase = true)
    }

    val displayName = currentUser?.fullName?.takeIf { it.isNotBlank() } ?: "PIVO User"
    val handleText = currentUser?.username?.takeIf { it.isNotBlank() }
        ?.let { if (it.startsWith("@")) it else "@$it" }
        ?: "@pivo"
    val coinsCount = currentUser?.coins ?: 0L
    val isPrivateAccount = currentUser?.isPrivate == true

    fun toggleAppDarkMode(enabled: Boolean) {
        darkModeEnabled = enabled
        onAppDarkModeChange(enabled)
        Toast.makeText(
            context,
            if (enabled) "App Dark Mode enabled" else "App Dark Mode disabled",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun copyToClipboard(label: String, value: String, toastMsg: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
    }

    fun openExternalUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
            .onFailure {
                Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepPlumBg, VoidBg, VoidBg)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MagentaGlow.copy(alpha = 0.28f),
                            NeonViolet.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(x = 900f, y = 40f),
                        radius = 680f
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AnimatedContent(targetState = activePage, label = "settings_pages") { page ->
                when (page) {
                    SettingsSubPage.MAIN -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                CosmicTopBar(
                                    title = "Settings",
                                    subtitle = "Manage your account and preferences",
                                    onBackClick = onBackClick
                                )
                            }

                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    CardSurfaceElevated.copy(alpha = 0.95f),
                                                    CardSurface.copy(alpha = 0.92f)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    NeonViolet.copy(alpha = 0.65f),
                                                    MagentaGlow.copy(alpha = 0.45f)
                                                )
                                            ),
                                            RoundedCornerShape(20.dp)
                                        )
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(62.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(MagentaGlow, NeonViolet)
                                                        )
                                                    )
                                                    .padding(2.dp)
                                                    .clip(CircleShape)
                                                    .background(DeepPlumBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = displayName.firstOrNull()?.uppercase() ?: "P",
                                                    color = PrimaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 24.sp
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(CardSurfaceElevated)
                                                    .border(1.dp, NeonViolet.copy(alpha = 0.7f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CameraAlt,
                                                    contentDescription = "Profile badge",
                                                    tint = PrimaryInk,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = displayName,
                                                    color = PrimaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 17.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (currentUser?.isVerified == true || isAdmin) {
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.Verified,
                                                        contentDescription = "Verified",
                                                        tint = MagentaGlow,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = handleText,
                                                color = SecondaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(VoidBg.copy(alpha = 0.75f))
                                                .border(1.dp, CoinGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MonetizationOn,
                                                contentDescription = "Coins balance",
                                                tint = CoinGold,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "$coinsCount",
                                                color = CoinGold,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                SectionHeading(title = "Account & App")
                            }

                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(CardSurface.copy(alpha = 0.9f))
                                        .border(1.dp, NeonViolet.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                ) {
                                    SettingsRow(
                                        icon = Icons.Default.Lock,
                                        accentTint = MagentaGlow,
                                        title = "Privacy & Security",
                                        subtitle = if (isPrivateAccount) "Private account" else "Public account",
                                        onClick = { activePage = SettingsSubPage.PRIVACY_SECURITY }
                                    )
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.Notifications,
                                        accentTint = NeonViolet,
                                        title = "Notifications",
                                        subtitle = if (notificationsEnabled) {
                                            "Enabled • ${selectedSound.title}"
                                        } else {
                                            "Muted"
                                        },
                                        onClick = { activePage = SettingsSubPage.NOTIFICATIONS }
                                    )
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.DarkMode,
                                        accentTint = MagentaGlow,
                                        title = "Dark Mode",
                                        subtitle = if (darkModeEnabled) "Full App Dark Mode ON" else "Full App Dark Mode OFF",
                                        onClick = { activePage = SettingsSubPage.DARK_MODE }
                                    )
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.SupportAgent,
                                        accentTint = NeonViolet,
                                        title = "Help & Support",
                                        subtitle = "Contact • $SUPPORT_EMAIL",
                                        onClick = { activePage = SettingsSubPage.HELP_CONTACT }
                                    )
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.Info,
                                        accentTint = ElectricCyan,
                                        title = "About PIVO",
                                        subtitle = "$versionName ($versionCode) • WhatsApp helpline",
                                        onClick = { activePage = SettingsSubPage.ABOUT_APP }
                                    )
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.SystemUpdate,
                                        accentTint = MagentaGlow,
                                        title = "App Release Status",
                                        subtitle = "Check latest release config",
                                        onClick = { activePage = SettingsSubPage.RELEASE_STATUS }
                                    )
                                    if (isAdmin) {
                                        RowDivider()
                                        SettingsRow(
                                            icon = Icons.Default.Security,
                                            accentTint = ElectricCyan,
                                            title = "Admin Controls",
                                            subtitle = "Handles, coins & user verification",
                                            onClick = { activePage = SettingsSubPage.ADMIN_CONTROLS }
                                        )
                                    }
                                    RowDivider()
                                    SettingsRow(
                                        icon = Icons.Default.PersonAdd,
                                        accentTint = ElectricCyan,
                                        title = "Log In New Account",
                                        subtitle = "Add or switch to another PIVO account",
                                        onClick = onAddAccountClick
                                    )
                                }
                            }

                            item {
                                Button(
                                    onClick = onSignedOut,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D).copy(alpha = 0.85f))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "Sign Out",
                                        tint = PrimaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sign Out",
                                        color = PrimaryInk,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    SettingsSubPage.ABOUT_APP -> {
                        AboutAppPage(
                            versionName = versionName,
                            versionCode = versionCode,
                            onBack = { activePage = SettingsSubPage.MAIN },
                            onCopySupport = { label, value, msg ->
                                copyToClipboard(label, value, msg)
                            },
                            onOpenUrl = { url -> openExternalUrl(url) }
                        )
                    }

                    SettingsSubPage.PRIVACY_SECURITY -> {
                        SubPageScaffold(
                            title = "Privacy & Security",
                            subtitle = "Account visibility and security controls",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                CosmicCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Private Account",
                                                color = PrimaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = if (isPrivateAccount) {
                                                    "Only approved followers can view your activity"
                                                } else {
                                                    "Your account is currently public"
                                                },
                                                color = SecondaryInk.copy(alpha = 0.8f),
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Switch(
                                            checked = isPrivateAccount,
                                            onCheckedChange = { nextPrivate ->
                                                val user = currentUser
                                                if (user == null) {
                                                    Toast.makeText(context, "User not signed in", Toast.LENGTH_SHORT).show()
                                                    return@Switch
                                                }
                                                scope.launch {
                                                    val result = repository.updateProfile(
                                                        fullName = user.fullName,
                                                        bio = user.bio,
                                                        website = user.website,
                                                        isPrivate = nextPrivate
                                                    )
                                                    result.onSuccess {
                                                        Toast.makeText(
                                                            context,
                                                            if (nextPrivate) "Private account enabled" else "Public account enabled",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }.onFailure { err ->
                                                        Toast.makeText(
                                                            context,
                                                            err.message ?: "Update failed",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = PrimaryInk,
                                                checkedTrackColor = MagentaGlow,
                                                uncheckedThumbColor = SecondaryInk,
                                                uncheckedTrackColor = VoidBg
                                            )
                                        )
                                    }
                                }
                            }
                            item {
                                SubPagePlaceholderCard(
                                    title = "Additional Security Options",
                                    description = "More security controls will be added here in upcoming updates."
                                )
                            }
                        }
                    }

                    SettingsSubPage.NOTIFICATIONS -> {
                        SubPageScaffold(
                            title = "Notifications",
                            subtitle = "Manage alert preferences & tones",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                CosmicCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Push Notifications",
                                                color = PrimaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = if (notificationsEnabled) "Notifications are active" else "Notifications are muted",
                                                color = SecondaryInk.copy(alpha = 0.8f),
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Switch(
                                            checked = notificationsEnabled,
                                            onCheckedChange = { enabled ->
                                                notificationsEnabled = enabled
                                                Toast.makeText(
                                                    context,
                                                    if (enabled) "Notifications enabled" else "Notifications muted",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = PrimaryInk,
                                                checkedTrackColor = NeonViolet,
                                                uncheckedThumbColor = SecondaryInk,
                                                uncheckedTrackColor = VoidBg
                                            )
                                        )
                                    }
                                }
                            }
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(CardSurface.copy(alpha = 0.92f))
                                        .border(1.dp, NeonViolet.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                ) {
                                    SettingsRow(
                                        icon = Icons.Default.MusicNote,
                                        accentTint = ElectricCyan,
                                        title = "Notification Sounds",
                                        subtitle = "Selected: ${selectedSound.title}",
                                        onClick = { activePage = SettingsSubPage.NOTIFICATION_SOUNDS }
                                    )
                                }
                            }
                            item {
                                SubPagePlaceholderCard(
                                    title = "Notification Categories",
                                    description = "Selected tone messages, updates, reels aur auto alerts ke channels par apply hota hai."
                                )
                            }
                        }
                    }

                    SettingsSubPage.NOTIFICATION_SOUNDS -> {
                        NotificationSoundsSubPage(
                            context = context,
                            selectedSound = selectedSound,
                            onSelectSound = { option ->
                                selectedSound = option
                                PivoNotificationSounds.setSelectedSound(context, option)
                                Toast.makeText(
                                    context,
                                    "Notification sound set: ${option.title}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onBack = { activePage = SettingsSubPage.NOTIFICATIONS }
                        )
                    }

                    SettingsSubPage.DARK_MODE -> {
                        SubPageScaffold(
                            title = "Dark Mode",
                            subtitle = "Apply dark mode across the entire PIVO app",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                CosmicCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Full App Dark Mode",
                                                color = PrimaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = if (darkModeEnabled) {
                                                    "Entire app is set to Dark Mode"
                                                } else {
                                                    "App Dark Mode is currently off"
                                                },
                                                color = SecondaryInk.copy(alpha = 0.8f),
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Switch(
                                            checked = darkModeEnabled,
                                            onCheckedChange = { toggleAppDarkMode(it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = PrimaryInk,
                                                checkedTrackColor = MagentaGlow,
                                                uncheckedThumbColor = SecondaryInk,
                                                uncheckedTrackColor = VoidBg
                                            )
                                        )
                                    }
                                }
                            }
                            item {
                                SubPagePlaceholderCard(
                                    title = "Theme Modes",
                                    description = "Full-app dark mode switch is active; additional theme presets can be added later."
                                )
                            }
                        }
                    }

                    SettingsSubPage.HELP_CONTACT -> {
                        SubPageScaffold(
                            title = "Help & Support",
                            subtitle = "Contact PIVO support team",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                SectionHeading(title = "Contact")
                            }
                            item {
                                CosmicCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(VoidBg.copy(alpha = 0.65f))
                                                .clickable {
                                                    copyToClipboard(
                                                        label = "Support Email",
                                                        value = SUPPORT_EMAIL,
                                                        toastMsg = "Support email copied"
                                                    )
                                                }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = "Email",
                                                tint = MagentaGlow,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Support Email",
                                                    color = PrimaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = SUPPORT_EMAIL,
                                                    color = SecondaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(VoidBg.copy(alpha = 0.65f))
                                                .clickable {
                                                    copyToClipboard(
                                                        label = "Support Helpline",
                                                        value = SUPPORT_HELPLINE,
                                                        toastMsg = "Helpline number copied"
                                                    )
                                                }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "Helpline",
                                                tint = NeonViolet,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "WhatsApp Helpline",
                                                    color = PrimaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "+91 $SUPPORT_HELPLINE",
                                                    color = SecondaryInk,
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                openExternalUrl(
                                                    "https://wa.me/$WHATSAPP_NUMBER?text=Hi%20PIVO%20Support%2C%20I%20need%20help%20with%20the%20app."
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                                        ) {
                                            Text(
                                                text = "Chat on WhatsApp",
                                                color = PrimaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("mailto:$SUPPORT_EMAIL")
                                                    putExtra(Intent.EXTRA_SUBJECT, "PIVO App Support")
                                                }
                                                runCatching { context.startActivity(intent) }
                                                    .onFailure {
                                                        copyToClipboard(
                                                            label = "Support Email",
                                                            value = SUPPORT_EMAIL,
                                                            toastMsg = "Copied $SUPPORT_EMAIL"
                                                        )
                                                    }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
                                        ) {
                                            Text(
                                                text = "Contact via Email",
                                                color = PrimaryInk,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                SubPagePlaceholderCard(
                                    title = "Help Center",
                                    description = "FAQs and guided help topics will be added here soon."
                                )
                            }
                        }
                    }

                    SettingsSubPage.RELEASE_STATUS -> {
                        SubPageScaffold(
                            title = "App Release Status",
                            subtitle = "Check current build and release configuration",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                CosmicCard {
                                    Text(
                                        text = "Release Config",
                                        color = PrimaryInk,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = releaseStatusText,
                                        color = SecondaryInk,
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedButton(
                                        onClick = {
                                            if (isCheckingRelease) return@OutlinedButton
                                            isCheckingRelease = true
                                            scope.launch {
                                                try {
                                                    releaseStatusText = repository.getLatestReleaseConfig()
                                                } catch (_: Exception) {
                                                    releaseStatusText = "Could not fetch release config right now."
                                                } finally {
                                                    isCheckingRelease = false
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.55f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Check Update",
                                            tint = PrimaryInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isCheckingRelease) "Checking..." else "Check Release Config",
                                            color = PrimaryInk,
                                            fontFamily = FontFamily.SansSerif,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsSubPage.ADMIN_CONTROLS -> {
                        SubPageScaffold(
                            title = "Admin Controls",
                            subtitle = "Administrative actions for authorized handles",
                            onBack = { activePage = SettingsSubPage.MAIN }
                        ) {
                            item {
                                CosmicCard {
                                    OutlinedTextField(
                                        value = adminHandleInput,
                                        onValueChange = { adminHandleInput = it },
                                        label = { Text("Reserve Handle", color = SecondaryInk) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MagentaGlow,
                                            unfocusedBorderColor = NeonViolet.copy(alpha = 0.4f),
                                            focusedTextColor = PrimaryInk,
                                            unfocusedTextColor = PrimaryInk
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            val h = adminHandleInput.trim()
                                            if (h.isBlank()) return@Button
                                            adminHandleInput = ""
                                            Toast.makeText(context, "Handle '$h' noted", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
                                    ) {
                                        Text("Reserve Handle", color = PrimaryInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = adminTargetUidInput,
                                        onValueChange = { adminTargetUidInput = it },
                                        label = { Text("Target User UID", color = SecondaryInk) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MagentaGlow,
                                            unfocusedBorderColor = NeonViolet.copy(alpha = 0.4f),
                                            focusedTextColor = PrimaryInk,
                                            unfocusedTextColor = PrimaryInk
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = adminCoinsInput,
                                        onValueChange = { adminCoinsInput = it },
                                        label = { Text("Grant Coins Amount", color = SecondaryInk) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MagentaGlow,
                                            unfocusedBorderColor = NeonViolet.copy(alpha = 0.4f),
                                            focusedTextColor = PrimaryInk,
                                            unfocusedTextColor = PrimaryInk
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                val uid = adminTargetUidInput.trim()
                                                val amount = adminCoinsInput.trim().toLongOrNull() ?: 0L
                                                if (uid.isBlank() || amount <= 0L) return@Button
                                                Toast.makeText(context, "Granted $amount coins to $uid", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Grant Coins", color = VoidBg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val uid = adminTargetUidInput.trim()
                                                if (uid.isBlank()) return@OutlinedButton
                                                Toast.makeText(context, "Verified $uid", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.55f))
                                        ) {
                                            Text("Verify User", color = PrimaryInk, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutAppPage(
    versionName: String,
    versionCode: Long,
    onBack: () -> Unit,
    onCopySupport: (label: String, value: String, msg: String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CosmicTopBar(
                title = "About PIVO",
                subtitle = "App info, support & release details",
                onBackClick = onBack
            )
        }

        item {
            CosmicCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(MagentaGlow, NeonViolet))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = PrimaryInk,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PIVO",
                                color = PrimaryInk,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "BETA",
                                color = CoinGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CoinGold.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "India's independent social space for reels, chats, communities & rewards.",
                            color = SecondaryInk,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            CosmicCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboutMetaRow("Version", "$versionName ($versionCode)")
                    RowDivider()
                    AboutMetaRow("Handles", "@pivo.app · @pivo.developers")
                    RowDivider()
                    AboutMetaRow("WhatsApp", "+91 $SUPPORT_HELPLINE")
                    RowDivider()
                    AboutMetaRow("Support Email", SUPPORT_EMAIL)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onOpenUrl(
                            "https://wa.me/$WHATSAPP_NUMBER?text=Hi%20PIVO%20Support%2C%20I%20need%20help%20with%20the%20app."
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Chat on WhatsApp", color = PrimaryInk, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onCopySupport("Support Email", SUPPORT_EMAIL, "Support email copied") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
                    ) {
                        Text("Copy Email", color = PrimaryInk, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { onCopySupport("WhatsApp Helpline", SUPPORT_HELPLINE, "Helpline number copied") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
                    ) {
                        Text("Copy Number", color = PrimaryInk, fontSize = 12.sp)
                    }
                }
                Text(
                    text = "PIVO Developers • Built in India",
                    color = MutedInk,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun AboutMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MutedInk, fontSize = 12.sp)
        Text(
            text = value,
            color = PrimaryInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun readPackageVersion(context: Context): Pair<String, Long> {
    return runCatching {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        (info.versionName ?: "0.1.0-beta") to code
    }.getOrDefault("0.1.0-beta" to 1L)
}

@Composable
private fun NotificationSoundsSubPage(
    context: Context,
    selectedSound: PivoSoundOption,
    onSelectSound: (PivoSoundOption) -> Unit,
    onBack: () -> Unit
) {
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun playPreview(option: PivoSoundOption) {
        activePlayer?.runCatching {
            stop()
            release()
        }
        activePlayer = MediaPlayer.create(context, option.rawResId)?.apply {
            setOnCompletionListener { mp ->
                mp.release()
                if (activePlayer === mp) activePlayer = null
            }
            start()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activePlayer?.runCatching {
                stop()
                release()
            }
            activePlayer = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CosmicTopBar(
                title = "Notification Sounds",
                subtitle = "Messages, updates, reels aur auto alerts ke liye tone chuno",
                onBackClick = onBack
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface.copy(alpha = 0.92f))
                    .border(1.dp, NeonViolet.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            ) {
                PivoSoundOption.entries.forEachIndexed { index, option ->
                    val isSelected = option == selectedSound
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectSound(option)
                                playPreview(option)
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MagentaGlow,
                                unselectedColor = SecondaryInk
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                color = PrimaryInk,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${option.id}.mp3",
                                color = SecondaryInk.copy(alpha = 0.78f),
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(VoidBg.copy(alpha = 0.7f))
                                .border(1.dp, NeonViolet.copy(alpha = 0.4f), CircleShape)
                                .clickable { playPreview(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Preview ${option.title}",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (index < PivoSoundOption.entries.lastIndex) {
                        RowDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SubPageScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CosmicTopBar(
                title = title,
                subtitle = subtitle,
                onBackClick = onBack
            )
        }
        content()
    }
}

@Composable
private fun CosmicTopBar(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CardSurface.copy(alpha = 0.85f))
                .border(1.dp, NeonViolet.copy(alpha = 0.35f), CircleShape)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = PrimaryInk,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                color = PrimaryInk,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            )
            Text(
                text = subtitle,
                color = SecondaryInk.copy(alpha = 0.8f),
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CosmicCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface.copy(alpha = 0.92f))
            .border(1.dp, NeonViolet.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun SubPagePlaceholderCard(
    title: String,
    description: String
) {
    CosmicCard {
        Text(
            text = title,
            color = PrimaryInk,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            color = MutedInk,
            fontFamily = FontFamily.SansSerif,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SectionHeading(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MagentaGlow, NeonViolet)
                    )
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = PrimaryInk,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = NeonViolet.copy(alpha = 0.18f)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    accentTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = PrimaryInk,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = SecondaryInk.copy(alpha = 0.78f),
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MutedInk
        )
    }
}
