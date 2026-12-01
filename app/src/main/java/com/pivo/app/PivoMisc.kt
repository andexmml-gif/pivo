package com.pivo.app

import android.Manifest
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import coil.compose.AsyncImage
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

// ───────────────────────── LIVE ─────────────────────────

@Composable
fun PivoLiveStreamScreen(currentUser: PivoUser, onClose: () -> Unit) {
    var liveComment by remember { mutableStateOf("") }
    val liveChat = remember {
        mutableStateListOf(
            "system" to "Live session started on PIVO",
            currentUser.username to "Welcome to my live stream!"
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2A0D4D), VoidBlack)))
            .statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PivoMagenta).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text("LIVE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                    Surface(color = VoidBlack.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("1", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("@${currentUser.username}", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "End Live", tint = Color.White)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liveChat) { (u, msg) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PivoAvatar(u, "", 30)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(u, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(msg, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = liveComment,
                        onValueChange = { liveComment = it },
                        placeholder = { Text("Add a comment...", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (liveComment.isNotBlank()) {
                            liveChat.add(currentUser.username to liveComment.trim())
                            liveComment = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PivoLilac)
                    }
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color.White, modifier = Modifier.padding(end = 6.dp))
                }
            }
        }
    }
}

// ───────────────────────── BROADCAST ─────────────────────────

@Composable
fun PivoBroadcastChannelScreen(currentUser: PivoUser, onBack: () -> Unit) {
    var selectedPoll by remember { mutableStateOf<String?>(null) }
    var noticeText by remember { mutableStateOf("") }
    val notices = remember { mutableStateListOf("Welcome to Pivo Creators Broadcast Channel!") }
    val options = listOf("Reels & Coins", "Private Chats", "Explore & Search")
    val votes = remember { mutableStateMapOf("Reels & Coins" to 0, "Private Chats" to 0, "Explore & Search" to 0) }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            PivoLogoMark(sizeDp = 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("Pivo Creators", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Broadcast Channel", color = TextMuted, fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notices) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PivoBubbleGradient)
                        .padding(14.dp)
                ) {
                    Text(item, color = Color.White, fontSize = 13.sp)
                }
            }
            item {
                val total = votes.values.sum()
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicCard).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Poll", color = TextPrimary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text("Which feature do you use most?", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    options.forEach { opt ->
                        val count = votes[opt] ?: 0
                        val frac = if (total == 0) 0f else count.toFloat() / total.toFloat()
                        val picked = selectedPoll == opt
                        Column(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val prev = selectedPoll
                                if (prev != null) votes[prev] = ((votes[prev] ?: 1) - 1).coerceAtLeast(0)
                                if (prev == opt) {
                                    selectedPoll = null
                                } else {
                                    votes[opt] = (votes[opt] ?: 0) + 1
                                    selectedPoll = opt
                                }
                            }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(opt, color = if (picked) PivoLilac else TextPrimary, fontSize = 13.sp, fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal)
                                Text("${(frac * 100).toInt()}%", color = TextMuted, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(CosmicSurface)) {
                                if (frac > 0f) {
                                    Box(modifier = Modifier.fillMaxWidth(frac).height(5.dp).clip(CircleShape).background(PivoBrandGradient))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = noticeText,
                onValueChange = { noticeText = it },
                placeholder = { Text("Post channel announcement...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (noticeText.isNotBlank()) {
                    notices.add("${currentUser.username}: ${noticeText.trim()}")
                    noticeText = ""
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PivoLilac)
            }
        }
    }
}

// ───────────────────────── SETTINGS ─────────────────────────

@Composable
fun PivoSettingsScreen(
    user: PivoUser,
    db: FirebaseFirestore?,
    currentVersionCode: Int,
    releaseInfo: AppReleaseInfo?,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var privateAccount by remember { mutableStateOf(user.isPrivate) }
    var dataSaver by remember { mutableStateOf(false) }
    var verifyNote by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }

    fun soon(label: String) {
        Toast.makeText(context, "$label settings coming soon", Toast.LENGTH_SHORT).show()
    }

    val settingItems = listOf(
        SettingItem("Account", Icons.Outlined.AccountCircle, onClick = { soon("Account") }),
        SettingItem(
            "Privacy", Icons.Outlined.Lock,
            trailing = if (privateAccount) "Private" else "Public",
            switchValue = privateAccount,
            onSwitch = {
                privateAccount = it
                db?.collection("pivo_users")?.document(user.uid)?.update("isPrivate", it)
            }
        ),
        SettingItem("Notifications", Icons.Outlined.Notifications, onClick = { soon("Notification") }),
        SettingItem("Messages & calls", Icons.Outlined.ChatBubbleOutline, onClick = { soon("Messages") }),
        SettingItem("Creator tools", Icons.Outlined.AutoAwesome, onClick = onOpenWallet),
        SettingItem("Business", Icons.Outlined.Business, onClick = { soon("Business") }),
        SettingItem("Payments & monetization", Icons.Outlined.Payments, onClick = onOpenWallet),
        SettingItem("Your activity", Icons.Outlined.History, onClick = { soon("Activity") }),
        SettingItem(
            "Content preferences", Icons.Outlined.Tune,
            trailing = "Data Saver",
            switchValue = dataSaver,
            onSwitch = { dataSaver = it }
        ),
        SettingItem("Security", Icons.Outlined.Security, onClick = { soon("Security") }),
        SettingItem("Accessibility", Icons.Outlined.Accessibility, onClick = { soon("Accessibility") }),
        SettingItem("Language", Icons.Outlined.Language, onClick = { soon("Language") }),
        SettingItem("Theme", Icons.Outlined.DarkMode, trailing = "Dark")
    )
    val shownItems = settingItems.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("Settings", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(48.dp))
        }

        PivoSearchField(value = query, onChange = { query = it }, hint = "Search settings")

        if (user.isAdmin) {
            PivoGradientButton(text = "Open Admin Control Panel", modifier = Modifier.fillMaxWidth(), onClick = onOpenAdmin)
        }

        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicSurface.copy(alpha = 0.7f))) {
            shownItems.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { item.onClick() }.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(item.icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(item.title, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    if (item.switchValue != null) {
                        Switch(checked = item.switchValue, onCheckedChange = item.onSwitch)
                    } else {
                        if (item.trailing.isNotBlank()) {
                            Text(item.trailing, color = PivoLilac, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                    }
                }
            }
        }

        if (!user.isVerified) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CosmicCard).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Request Blue Tick Verification", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = verifyNote,
                    onValueChange = { verifyNote = it },
                    placeholder = { Text("Why should your account get verified?", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                PivoGradientButton(
                    text = "Apply for Blue Tick",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (db != null) {
                            scope.launch {
                                db.collection("verification_requests").add(
                                    mapOf(
                                        "uid" to user.uid,
                                        "username" to user.username,
                                        "note" to verifyNote.trim(),
                                        "status" to "pending",
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                ).await()
                                verifyNote = ""
                                Toast.makeText(context, "Verification request submitted", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        TextButton(onClick = {
            val url = releaseInfo?.apkUrl ?: ""
            if (url.startsWith("http")) {
                downloadAndInstallApk(context, url, "pivo_update_${releaseInfo?.latestVersionCode ?: currentVersionCode}.apk")
            } else {
                Toast.makeText(context, "Version $currentVersionCode • No new APK URL configured", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("In-App Update (v$currentVersionCode)", color = ElectricBlue, fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = onOpenWallet) {
            Text("Pivo Coins & Spin (${user.coins} Coins)", color = GoldCoin, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onSignOut) {
            Text("Log Out", color = PivoMagenta, fontWeight = FontWeight.Bold)
        }
    }
}

// ───────────────────────── GALLERY / INPUT ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivoGalleryPickerSheet(
    onDismiss: () -> Unit,
    onPick: (Uri, Boolean) -> Unit
) {
    val context = LocalContext.current
    var itemsList by remember { mutableStateOf<List<LocalGalleryMedia>>(emptyList()) }
    var selected by remember { mutableStateOf<LocalGalleryMedia?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val loaded = loadGalleryItems(context)
        itemsList = loaded
        if (loaded.isNotEmpty()) selected = loaded.first()
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        launcher.launch(perms)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = VoidBlack) {
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
                Text("Gallery", color = TextPrimary, fontWeight = FontWeight.Bold)
                TextButton(
                    enabled = selected != null,
                    onClick = {
                        selected?.let { onPick(it.uri, it.isVideo) }
                        onDismiss()
                    }
                ) { Text("Select", color = PivoLilac, fontWeight = FontWeight.Bold) }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(itemsList) { item ->
                    val isSel = selected?.uri == item.uri
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selected = item }
                            .border(if (isSel) 2.5.dp else 0.dp, if (isSel) PivoLilac else Color.Transparent, RoundedCornerShape(6.dp))
                    ) {
                        AsyncImage(model = item.uri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        if (item.isVideo) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickerCapableMessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER") onKeyboardStickerCommitted: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            EditText(ctx).apply {
                hint = "Message..."
                setHintTextColor(android.graphics.Color.GRAY)
                setTextColor(android.graphics.Color.WHITE)
                textSize = 14f
                setPadding(40, 24, 40, 24)
                setBackgroundColor(android.graphics.Color.parseColor("#1A162C"))
                doAfterTextChanged { ed ->
                    val cur = ed?.toString() ?: ""
                    if (cur != text) onTextChange(cur)
                }
            }
        },
        update = { edit ->
            if (edit.text.toString() != text) {
                edit.setText(text)
                edit.setSelection(text.length)
            }
        },
        modifier = modifier.clip(RoundedCornerShape(26.dp))
    )
}

// ───────────────────────── UPDATE / MEDIA / UPLOAD ─────────────────────────

fun downloadAndInstallApk(context: Context, apkUrl: String, fileName: String) {
    runCatching {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("PIVO Update")
            .setDescription("Downloading PIVO APK...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

        val downloadId = dm.enqueue(request)
        Toast.makeText(context, "Downloading update...", Toast.LENGTH_SHORT).show()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                if (id == downloadId) {
                    runCatching { context.unregisterReceiver(this) }
                    val apkFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
                    if (apkFile.exists()) {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(installIntent)
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
    }.onFailure {
        Toast.makeText(context, it.localizedMessage ?: "Update failed", Toast.LENGTH_LONG).show()
    }
}

fun loadGalleryItems(context: Context): List<LocalGalleryMedia> {
    val list = mutableListOf<LocalGalleryMedia>()
    val collection = MediaStore.Files.getContentUri("external")
    val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Video.Media.DURATION
    )
    val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
    val args = arrayOf(
        MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
        MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
    )
    runCatching {
        context.contentResolver.query(collection, projection, selection, args, "${MediaStore.Files.FileColumns.DATE_ADDED} DESC")?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val typeCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val durCol = c.getColumnIndex(MediaStore.Video.Media.DURATION)
            var count = 0
            while (c.moveToNext() && count < 150) {
                val id = c.getLong(idCol)
                val isVid = c.getInt(typeCol) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val uri = if (isVid) {
                    ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                } else {
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                }
                val dur = if (isVid && durCol >= 0) c.getLong(durCol) else 0L
                list.add(LocalGalleryMedia(uri, isVid, dur))
                count++
            }
        }
    }
    return list
}

suspend fun uploadToCloudinary(context: Context, uri: Uri, folder: String): String = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext ""
        val boundary = "----PivoBoundary${UUID.randomUUID()}"
        val url = URL("https://api.cloudinary.com/v1_1/dplj9h9e6/auto/upload")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        DataOutputStream(conn.outputStream).use { out ->
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\npivo_unsigned\r\n")
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"folder\"\r\n\r\n$folder\r\n")
            out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"pivo_${System.currentTimeMillis()}\"\r\nContent-Type: application/octet-stream\r\n\r\n")
            out.write(bytes)
            out.writeBytes("\r\n--$boundary--\r\n")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        JSONObject(body).optString("secure_url", "")
    }.getOrDefault("")
}
