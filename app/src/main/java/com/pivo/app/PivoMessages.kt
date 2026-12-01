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

// ───────────────────────── MESSAGES ─────────────────────────

@Composable
fun MessagesHubScreen(
    currentUser: PivoUser,
    peers: List<PivoUser>,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    var folder by remember { mutableStateOf("Primary") }
    var search by remember { mutableStateOf("") }
    var myNote by remember { mutableStateOf("") }
    var activeThread by remember { mutableStateOf<ChatThread?>(null) }

    if (activeThread != null) {
        PivoChatRoomScreen(
            thread = activeThread!!,
            currentUser = currentUser,
            db = db,
            onBack = { activeThread = null }
        )
        return
    }

    val filteredPeers = peers.filter {
        search.isBlank() || it.username.contains(search, ignoreCase = true) || it.fullName.contains(search, ignoreCase = true)
    }

    fun openChat(peer: PivoUser) {
        val roomId = listOf(currentUser.uid, peer.uid).sorted().joinToString("_")
        activeThread = ChatThread(
            id = roomId,
            title = peer.username,
            subtitle = peer.fullName,
            category = folder,
            avatarUrl = peer.avatarUrl,
            isVerified = peer.isVerified
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Messages", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        PivoSearchField(value = search, onChange = { search = it }, hint = "Search chats")

        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                    PivoRingAvatar(currentUser.username, currentUser.avatarUrl, 50)
                    Text(myNote.ifBlank { "Your note" }, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                }
            }
            items(peers.take(12)) { peer ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp).clickable { openChat(peer) }
                ) {
                    PivoRingAvatar(peer.username, peer.avatarUrl, 50)
                    Text(peer.username, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = myNote,
            onValueChange = { myNote = it.take(45) },
            placeholder = { Text("Share a quick note...", color = TextMuted, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Primary", "General", "Requests").forEach { tab ->
                PivoChip(text = tab, selected = folder == tab, onClick = { folder = tab })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        if (filteredPeers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No other users online yet.", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
                items(filteredPeers) { peer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { openChat(peer) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PivoAvatar(peer.username, peer.avatarUrl, 48)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(peer.username, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (peer.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedTick(14)
                                }
                            }
                            Text("Tap to send photo, video or voice note", color = TextMuted, fontSize = 12.sp, maxLines = 1)
                        }
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun PivoChatRoomScreen(
    thread: ChatThread,
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var showGallery by remember { mutableStateOf(false) }
    var sendingMedia by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "Mic permission required for voice message", Toast.LENGTH_SHORT).show()
    }

    DisposableEffect(thread.id) {
        if (db == null) onDispose { } else {
            val reg = db.collection("pivo_chats").document(thread.id).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        messages.clear()
                        messages.addAll(snap.documents.map {
                            ChatMessage(
                                id = it.id,
                                sender = it.getString("sender") ?: "",
                                text = it.getString("text") ?: "",
                                mediaUrl = it.getString("mediaUrl") ?: "",
                                mediaType = it.getString("mediaType") ?: "text",
                                liked = it.getBoolean("liked") ?: false
                            )
                        })
                    }
                }
            onDispose { reg.remove() }
        }
    }

    if (showGallery) {
        PivoGalleryPickerSheet(
            onDismiss = { showGallery = false },
            onPick = { uri, isVid ->
                sendingMedia = true
                scope.launch {
                    val url = uploadToCloudinary(context, uri, "pivo_chat")
                    if (url.startsWith("http")) {
                        db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.add(
                            mapOf(
                                "sender" to currentUser.username,
                                "text" to "",
                                "mediaUrl" to url,
                                "mediaType" to if (isVid) "video" else "image",
                                "liked" to false,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                        Toast.makeText(context, "Media sent", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Media upload failed", Toast.LENGTH_SHORT).show()
                    }
                    sendingMedia = false
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            PivoAvatar(thread.title, thread.avatarUrl, 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (thread.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedTick(14)
                    }
                }
                if (thread.subtitle.isNotBlank()) Text(thread.subtitle, color = TextMuted, fontSize = 11.sp)
            }
            if (sendingMedia) {
                Spacer(modifier = Modifier.width(10.dp))
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ElectricBlue, strokeWidth = 2.dp)
            }
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                val mine = msg.sender == currentUser.username
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (mine) PivoBubbleGradient else Brush.linearGradient(listOf(CosmicCard, CosmicCard)))
                            .clickable {
                                db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.document(msg.id)
                                    ?.update("liked", !msg.liked)
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        if (msg.mediaUrl.startsWith("http")) {
                            if (msg.mediaType == "audio") {
                                var playing by remember { mutableStateOf(false) }
                                val mp = remember { MediaPlayer() }
                                DisposableEffect(msg.mediaUrl) { onDispose { runCatching { mp.release() } } }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        if (playing) { runCatching { mp.pause() }; playing = false }
                                        else runCatching {
                                            mp.reset(); mp.setDataSource(msg.mediaUrl); mp.prepareAsync()
                                            mp.setOnPreparedListener { it.start(); playing = true }
                                            mp.setOnCompletionListener { playing = false }
                                        }
                                    }) {
                                        Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                    }
                                    Text(if (playing) "Playing Voice..." else "Voice Message", color = Color.White, fontSize = 13.sp)
                                }
                            } else {
                                AsyncImage(
                                    model = msg.mediaUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(190.dp).clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                        if (msg.text.isNotBlank()) {
                            Text(msg.text, color = Color.White, fontSize = 14.sp)
                        }
                        if (msg.liked) Text("♥", color = PivoMagenta, fontSize = 12.sp)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { showGallery = true }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = "Photo", tint = PivoLilac)
            }
            StickerCapableMessageInput(
                text = draft,
                onTextChange = { draft = it },
                onKeyboardStickerCommitted = {},
                modifier = Modifier.weight(1f)
            )
            if (draft.isBlank()) {
                IconButton(onClick = {
                    if (!isRecording) {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (!granted) { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO); return@IconButton }
                        val f = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
                        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
                        runCatching {
                            r.setAudioSource(MediaRecorder.AudioSource.MIC)
                            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                            r.setOutputFile(f.absolutePath)
                            r.prepare(); r.start()
                            recorder = r; audioFile = f; isRecording = true
                            Toast.makeText(context, "Recording voice... tap Stop to send", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(context, it.localizedMessage ?: "Mic error", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        runCatching { recorder?.stop(); recorder?.release() }
                        recorder = null; isRecording = false
                        audioFile?.let { f ->
                            sendingMedia = true
                            scope.launch {
                                val url = uploadToCloudinary(context, Uri.fromFile(f), "pivo_voice")
                                if (url.startsWith("http")) {
                                    db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.add(
                                        mapOf(
                                            "sender" to currentUser.username,
                                            "text" to "",
                                            "mediaUrl" to url,
                                            "mediaType" to "audio",
                                            "liked" to false,
                                            "timestamp" to System.currentTimeMillis()
                                        )
                                    )
                                    Toast.makeText(context, "Voice message sent", Toast.LENGTH_SHORT).show()
                                }
                                sendingMedia = false
                            }
                        }
                    }
                }) {
                    Icon(
                        if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = "Voice",
                        tint = if (isRecording) PivoMagenta else PivoLilac
                    )
                }
            } else {
                IconButton(onClick = {
                    val clean = draft.trim()
                    draft = ""
                    db?.collection("pivo_chats")?.document(thread.id)?.collection("messages")?.add(
                        mapOf(
                            "sender" to currentUser.username,
                            "text" to clean,
                            "mediaUrl" to "",
                            "mediaType" to "text",
                            "liked" to false,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PivoLilac)
                }
            }
        }
    }
}
