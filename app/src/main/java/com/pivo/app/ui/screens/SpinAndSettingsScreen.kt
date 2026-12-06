package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pivo.app.core.Constants
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoGradient
import com.pivo.app.ui.theme.PivoMagenta
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SpinAndSettingsViewModel(private val repository: PivoRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<PivoUser?>(null)
    val currentUser: StateFlow<PivoUser?> = _currentUser.asStateFlow()

    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()

    private val _releaseInfo = MutableStateFlow<String?>(null)
    val releaseInfo: StateFlow<String?> = _releaseInfo.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getCurrentUserFlow().collectLatest { _currentUser.value = it }
        }
    }

    fun spinWheel() {
        viewModelScope.launch {
            _isSpinning.value = true
            repository.performDailySpin()
                .onSuccess { earned ->
                    _feedbackMessage.value = "You won +$earned PIVO Coins!"
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Spin failed"
                }
            _isSpinning.value = false
        }
    }

    fun checkLatestRelease() {
        viewModelScope.launch {
            repository.getLatestReleaseConfig()
                .onSuccess { map ->
                    val version = map["versionName"]?.toString()
                        ?: map["version"]?.toString()
                        ?: "Latest"
                    val notes = map["notes"]?.toString()
                        ?: map["changelog"]?.toString()
                        ?: ""
                    _releaseInfo.value = if (notes.isNotBlank()) "$version — $notes" else "Version: $version"
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Could not fetch release info"
                }
        }
    }

    fun reserveHandle(handle: String, targetUid: String) {
        if (handle.isBlank() || targetUid.isBlank()) {
            _feedbackMessage.value = "Enter both handle and UID."
            return
        }
        viewModelScope.launch {
            repository.adminReserveUsername(handle.trim(), targetUid.trim())
                .onSuccess {
                    _feedbackMessage.value = "Reserved @${handle.trim().lowercase()}"
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Reserve failed"
                }
        }
    }

    fun grantCoins(targetUid: String, amountText: String) {
        val amount = amountText.trim().toLongOrNull()
        if (targetUid.isBlank() || amount == null || amount <= 0L) {
            _feedbackMessage.value = "Enter valid UID and positive coin amount."
            return
        }
        viewModelScope.launch {
            repository.adminGrantCoins(targetUid.trim(), amount)
                .onSuccess {
                    _feedbackMessage.value = "Granted +$amount coins!"
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Grant coins failed"
                }
        }
    }

    fun approveVerification(targetUid: String, approve: Boolean) {
        if (targetUid.isBlank()) {
            _feedbackMessage.value = "Enter target UID."
            return
        }
        viewModelScope.launch {
            repository.adminApproveVerification(targetUid.trim(), approve)
                .onSuccess {
                    _feedbackMessage.value = if (approve) "User verified!" else "Request rejected."
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Action failed"
                }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        repository.signOut()
        onSignedOut()
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    class Factory(private val repository: PivoRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SpinAndSettingsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return SpinAndSettingsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Composable
fun SpinAndSettingsScreen(
    repository: PivoRepository,
    onBackClick: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: SpinAndSettingsViewModel = viewModel(
        factory = SpinAndSettingsViewModel.Factory(repository)
    )

    val user by viewModel.currentUser.collectAsState()
    val isSpinning by viewModel.isSpinning.collectAsState()
    val releaseInfo by viewModel.releaseInfo.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()

    var adminHandle by remember { mutableStateOf("") }
    var adminUid by remember { mutableStateOf("") }
    var adminCoinsAmount by remember { mutableStateOf("100") }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearFeedback()
        }
    }

    val isAdminUser = user?.isAdmin == true || user?.username?.equals("rahul", ignoreCase = true) == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 36.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Spin & Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(brush = PivoGradient),
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CosmicSurface)
                .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Casino, contentDescription = "Spin", tint = PivoMagenta, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Daily Spin & Win", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }

                Row(
                    modifier = Modifier
                        .background(CosmicCard, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = "Coins", tint = GoldCoin, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${user?.coins ?: 0L}", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Up to ${Constants.DAILY_SPINS} spins per day • Post: +${Constants.COINS_POST} coins • Reel: +${Constants.COINS_REEL} coins",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { viewModel.spinWheel() },
                enabled = !isSpinning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
            ) {
                if (isSpinning) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Spin Now", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CosmicSurface)
                .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SystemUpdate, contentDescription = "Update", tint = ElectricBlue, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("App Release Config", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (releaseInfo != null) {
                Text(text = releaseInfo.orEmpty(), color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedButton(
                onClick = { viewModel.checkLatestRelease() },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Check Latest Release", color = TextPrimary, fontSize = 13.sp)
            }
        }

        if (isAdminUser) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicSurface)
                    .border(1.dp, PivoViolet.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = GoldCoin, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PIVO Admin Controls", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                OutlinedTextField(
                    value = adminUid,
                    onValueChange = { adminUid = it },
                    label = { Text("Target User UID", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = adminHandle,
                    onValueChange = { adminHandle = it },
                    label = { Text("Reserve Username", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Button(
                    onClick = { viewModel.reserveHandle(adminHandle, adminUid) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                ) {
                    Text("Reserve Handle", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = adminCoinsAmount,
                        onValueChange = { adminCoinsAmount = it },
                        label = { Text("Coins", color = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Button(
                        onClick = { viewModel.grantCoins(adminUid, adminCoinsAmount) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldCoin)
                    ) {
                        Text("Grant", color = VoidBlack, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.approveVerification(adminUid, true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Text("Verify User", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.approveVerification(adminUid, false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = TextSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = DividerSoft, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { viewModel.signOut(onSignedOut) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = PivoMagenta)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", color = PivoMagenta, fontWeight = FontWeight.Bold)
        }
    }
}
