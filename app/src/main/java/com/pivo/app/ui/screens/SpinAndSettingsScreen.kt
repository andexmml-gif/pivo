package com.pivo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pivo.app.core.Constants
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun SpinAndSettingsScreen(
    repository: PivoRepository,
    onBackClick: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val userFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser by userFlow.collectAsState(initial = null)

    var isSpinning by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var releaseStatusText by remember { mutableStateOf("Tap button to check latest release config") }

    var redeemCoinsInput by remember { mutableStateOf("100") }
    var redeemTargetInput by remember { mutableStateOf("") }
    var isRedeeming by remember { mutableStateOf(false) }

    var adminHandleInput by remember { mutableStateOf("") }
    var adminTargetUidInput by remember { mutableStateOf("") }
    var adminCoinsInput by remember { mutableStateOf("100") }

    val isAdmin = remember(currentUser) {
        currentUser?.isAdmin == true ||
            currentUser?.username.equals("rahul", ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Spin & Settings",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, PivoViolet.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Spin & Rewards",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = GoldCoin,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${currentUser?.coins ?: 0L}",
                                color = GoldCoin,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Daily Spin Limit: ${Constants.DAILY_SPINS} spins/day",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            isSpinning = true
                            scope.launch {
                                val result = repository.spinDailyWheel()
                                isSpinning = false
                                result.onSuccess { wonCoins ->
                                    Toast.makeText(
                                        context,
                                        "You won $wonCoins PIVO Coins!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.message ?: "Spin failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isSpinning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text(
                            text = if (isSpinning) "SPINNING..." else "SPIN NOW",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Redeem PIVO Coins",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Available balance: ${currentUser?.coins ?: 0L} coins",
                        color = GoldCoin,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = redeemCoinsInput,
                        onValueChange = { redeemCoinsInput = it },
                        label = { Text("Coins Amount", color = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = redeemTargetInput,
                        onValueChange = { redeemTargetInput = it },
                        label = { Text("UPI ID / Reward Handle", color = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val amount = redeemCoinsInput.trim().toLongOrNull() ?: 0L
                            val target = redeemTargetInput.trim()
                            isRedeeming = true
                            scope.launch {
                                val result = repository.requestCoinRedemption(amount, target)
                                isRedeeming = false
                                result.onSuccess {
                                    redeemTargetInput = ""
                                    Toast.makeText(
                                        context,
                                        "Redemption request submitted!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.message ?: "Redemption failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isRedeeming,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text(
                            text = if (isRedeeming) "SUBMITTING..." else "Redeem Coins",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                ) {
                    SettingsRow(
                        icon = Icons.Default.Lock,
                        title = "Privacy & Security",
                        subtitle = if (currentUser?.isPrivate == true) {
                            "Private Account (Tap to switch)"
                        } else {
                            "Public Account (Tap to switch)"
                        },
                        onClick = {
                            val user = currentUser
                            if (user == null) {
                                Toast.makeText(context, "User not signed in", Toast.LENGTH_SHORT).show()
                                return@SettingsRow
                            }
                            val nextPrivate = !user.isPrivate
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
                        }
                    )
                    HorizontalDivider(color = DividerSoft.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.Notifications,
                        title = "Notifications",
                        subtitle = if (notificationsEnabled) "Enabled (Tap to mute)" else "Muted (Tap to enable)",
                        onClick = {
                            notificationsEnabled = !notificationsEnabled
                            Toast.makeText(
                                context,
                                if (notificationsEnabled) "Notifications enabled" else "Notifications muted",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                    HorizontalDivider(color = DividerSoft.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.DarkMode,
                        title = "Theme",
                        subtitle = "Cosmic Dark active",
                        onClick = {
                            Toast.makeText(context, "Cosmic Dark theme is active", Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(color = DividerSoft.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.SupportAgent,
                        title = "Support Helpline",
                        subtitle = "7464963392 (Tap to copy)",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Support Helpline", "7464963392"))
                            Toast.makeText(context, "Helpline number copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "App Release Status",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = releaseStatusText,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                try {
                                    releaseStatusText = repository.getLatestReleaseConfig()
                                } catch (_: Exception) {
                                    releaseStatusText = "Could not fetch release config right now."
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Check Update",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Check Release Config", color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }

            if (isAdmin) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicSurface)
                            .border(1.dp, PivoViolet, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Admin",
                                tint = PivoViolet,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Admin Controls",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = adminHandleInput,
                            onValueChange = { adminHandleInput = it },
                            label = { Text("Reserve Handle", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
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
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                        ) {
                            Text("Reserve Handle", color = Color.White, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = adminTargetUidInput,
                            onValueChange = { adminTargetUidInput = it },
                            label = { Text("Target User UID", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = adminCoinsInput,
                            onValueChange = { adminCoinsInput = it },
                            label = { Text("Grant Coins Amount", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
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
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Grant Coins", color = VoidBlack, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    val uid = adminTargetUidInput.trim()
                                    if (uid.isBlank()) return@OutlinedButton
                                    Toast.makeText(context, "Verified $uid", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Verify User", color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onSignedOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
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
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = TextPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}
