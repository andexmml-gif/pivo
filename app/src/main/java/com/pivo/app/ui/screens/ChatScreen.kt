package com.pivo.app.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Immutable
data class ChatBackgroundConfig(
    val solidColor: Color = VoidBlack,
    val gradientColors: List<Color> = emptyList(),
    val wallpaperImageUrl: String = "",
    val dimOverlayAlpha: Float = 0.25f
)

@Composable
fun ChatScreen(
    repository: PivoRepository,
    chatId: String = "chat_1",
    peerUsername: String = "pivo_user",
    backgroundConfig: ChatBackgroundConfig = ChatBackgroundConfig(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val messagesFlow = remember(chatId) {
        repository.getChatMessagesFlow(chatId).catch { emit(ArrayList()) }
    }
    val rawMessages: ArrayList<HashMap<String, Any>> by messagesFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    // chatId या username से दूसरे यूज़र की जानकारी निकालना
    val peerUid = remember(chatId, currentUid) {
        chatId.removePrefix("preview_").split("_").firstOrNull { it.isNotBlank() && it != currentUid }.orEmpty()
    }
    val peerUser = remember(allUsers, peerUid, peerUsername) {
        allUsers.find { it.uid == peerUid }
            ?: allUsers.find {
                it.username.equals(peerUsername, ignoreCase = true) ||
                    it.fullName.equals(peerUsername, ignoreCase = true)
            }
    }
    val resolvedPeerUid = peerUser?.uid ?: peerUid
    val displayPeerName = peerUser?.fullName?.ifBlank { peerUser.username }
        ?: peerUser?.username?.ifBlank { peerUsername }
        ?: peerUsername.ifBlank { "pivo_user" }
    val peerAvatarUrl = peerUser?.avatarUrl.orEmpty()

    // अलग से कस्टमाइज़ होने वाला चैट बैकग्राउंड
    var activeBgConfig by remember(backgroundConfig) { mutableStateOf(backgroundConfig) }
    var showBgCustomizerDialog by remember { mutableStateOf(false) }

    // सामने वाले का एक्टिव 24h नोट (केवल तभी दिखेगा जब उन्होंने नोट डाला हो)
    var peerNoteBanner by remember { mutableStateOf("") }
    DisposableEffect(resolvedPeerUid) {
        if (resolvedPeerUid.isBlank()) return@DisposableEffect onDispose {}
        val cutoff24h = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        val sub = firestore.collection("pivo_notes").document(resolvedPeerUid)
            .addSnapshotListener { doc, _ ->
                val createdAt = (doc?.get("createdAt") as? Number)?.toLong() ?: 0L
                if (doc != null && doc.exists() && createdAt >= cutoff24h) {
                    val noteTxt = doc.get("text")?.toString()?.trim().orEmpty()
                    val songTxt = doc.get("songTitle")?.toString()?.trim().orEmpty()
                    peerNoteBanner = when {
                        noteTxt.isNotBlank() && songTxt.isNotBlank() -> "$noteTxt • ♫ $songTxt"
                        songTxt.isNotBlank() -> "♫ $songTxt"
                        else -> noteTxt
                    }
                } else {
                    peerNoteBanner = ""
                }
            }
        onDispose { sub.remove() }
    }

    // वॉइस नोट प्लेयर
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    val voicePlayer = remember { MediaPlayer() }
    DisposableEffect(Unit) {
        onDispose {
            try {
                if (voicePlayer.isPlaying) voicePlayer.stop()
                voicePlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    var messageInput by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    LaunchedEffect(rawMessages.size) {
        if (rawMessages.isNotEmpty()) {
            listState.animateScrollToItem(rawMessages.size - 1)
        }
    }

    fun sendTextNow(rawText: String) {
        val trimmed: String = rawText.trim()
        if (trimmed.isNotEmpty() && !isSending) {
            isSending = true
            messageInput = ""
            scope.launch {
                val res = repository.sendChatMessage(
                    chatId = chatId,
                    peerUid = resolvedPeerUid,
                    text = trimmed
                )
                isSending = false
                res.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Failed to send message",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val pickedName = uri.lastPathSegment?.substringAfterLast('/') ?: "IMG_${System.currentTimeMillis()}.JPG"
            sendTextNow("📷 $pickedName")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // 1. अलग कस्टमाइज़ेबल बैकग्राउंड लेयर (डिफ़ॉल्ट साफ़ डार्क)
        CustomizableChatBackgroundLayer(config = activeBgConfig)

        // 2. मेन चैट लेआउट
        Column(modifier = Modifier.fillMaxSize()) {
            // टॉप फ्रोस्टेड कैप्सूल हेडर (बिना कॉल बटन के)
            ChatTopCapsuleHeader(
                peerName = displayPeerName,
                avatarUrl = peerAvatarUrl,
                isActiveNow = true,
                onBackClick = onBackClick,
                onInfoClick = { showBgCustomizerDialog = true }
            )

            // चैट मैसेज लिस्ट
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // सामने वाले का नोट पिल (अगर एक्टिव नोट है)
                if (peerNoteBanner.isNotBlank()) {
                    item(key = "peer_note_banner") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF2B2438).copy(alpha = 0.78f))
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFA78BFA).copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "♫",
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${displayPeerName.substringBefore(" ")}'s note:",
                                        color = TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = peerNoteBanner,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (rawMessages.isEmpty()) {
                    item(key = "empty_msg_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No messages yet. Say hi!",
                                color = TextSecondary,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = rawMessages,
                        key = { index, msgMap ->
                            msgMap["messageId"]?.toString()
                                ?: msgMap["id"]?.toString()
                                ?: "${index}_${msgMap.hashCode()}"
                        }
                    ) { index, msgMap ->
                        val senderId = msgMap["senderId"]?.toString()
                            ?: msgMap["senderUid"]?.toString()
                            ?: msgMap["from"]?.toString()
                            .orEmpty()
                        val isMine = senderId == currentUid

                        val text = msgMap["text"]?.toString()
                            ?: msgMap["message"]?.toString()
                            ?: msgMap["content"]?.toString()
                            .orEmpty()
                        val msgType = msgMap["type"]?.toString().orEmpty().ifBlank { "text" }
                        val mediaUrl = msgMap["mediaUrl"]?.toString().orEmpty()
                        val fileName = msgMap["fileName"]?.toString().orEmpty()
                        val durationSec = (msgMap["durationSec"] as? Number)?.toInt() ?: 0
                        val timestamp = extractMessageTimestamp(msgMap)
                        val msgId = msgMap["messageId"]?.toString() ?: index.toString()

                        val currentDayKey = getDayIdentifier(timestamp)
                        val prevTimestamp = if (index > 0) extractMessageTimestamp(rawMessages[index - 1]) else 0L
                        val prevDayKey = getDayIdentifier(prevTimestamp)

                        // तारीख/दिन सिर्फ दिन बदलने पर (जैसे रात 12:00 बजे के बाद) एक बार दिखेगा
                        val showDateHeader = timestamp > 0L && currentDayKey != prevDayKey

                        if (text.isNotBlank() || mediaUrl.isNotBlank()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (showDateHeader) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF2A2438).copy(alpha = 0.72f))
                                                .border(
                                                    width = 1.dp,
                                                    color = Color.White.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = formatSmartDayHeader(timestamp),
                                                color = TextSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }

                                ChatBubbleRow(
                                    text = text,
                                    type = msgType,
                                    mediaUrl = mediaUrl,
                                    fileName = fileName,
                                    durationSec = durationSec,
                                    timestamp = timestamp,
                                    isMine = isMine,
                                    isPlayingVoice = playingMsgId == msgId,
                                    onToggleVoice = {
                                        if (mediaUrl.isBlank()) return@ChatBubbleRow
                                        try {
                                            if (playingMsgId == msgId) {
                                                if (voicePlayer.isPlaying) voicePlayer.stop()
                                                playingMsgId = null
                                            } else {
                                                voicePlayer.reset()
                                                voicePlayer.setAudioAttributes(
                                                    AudioAttributes.Builder()
                                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                                        .build()
                                                )
                                                voicePlayer.setDataSource(mediaUrl)
                                                voicePlayer.setOnPreparedListener { mp ->
                                                    mp.start()
                                                    playingMsgId = msgId
                                                }
                                                voicePlayer.setOnCompletionListener {
                                                    playingMsgId = null
                                                }
                                                voicePlayer.prepareAsync()
                                            }
                                        } catch (_: Exception) {
                                            playingMsgId = null
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // नीचे फ्रोस्टेड कैप्सूल इनपुट बार
            ChatBottomCapsuleInput(
                value = messageInput,
                onValueChange = { messageInput = it },
                onPlusClick = { galleryPicker.launch("image/*") },
                onEmojiClick = { messageInput += "🔥" },
                onGalleryClick = { galleryPicker.launch("image/*") },
                onCameraClick = { galleryPicker.launch("image/*") },
                onSendClick = { sendTextNow(messageInput) }
            )
        }

        // चैट बैकग्राउंड कस्टमाइज़ करने का डायलॉग (Info बटन से खुलेगा)
        if (showBgCustomizerDialog) {
            AlertDialog(
                onDismissRequest = { showBgCustomizerDialog = false },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Customize Chat Background",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Select background theme:",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        BgPresetOptionRow("Pure Dark (Default)") {
                            activeBgConfig = ChatBackgroundConfig(solidColor = VoidBlack)
                            showBgCustomizerDialog = false
                        }
                        BgPresetOptionRow("Midnight Slate") {
                            activeBgConfig = ChatBackgroundConfig(
                                gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            )
                            showBgCustomizerDialog = false
                        }
                        BgPresetOptionRow("Emerald Night") {
                            activeBgConfig = ChatBackgroundConfig(
                                gradientColors = listOf(Color(0xFF06201B), Color(0xFF0B2E26))
                            )
                            showBgCustomizerDialog = false
                        }
                        BgPresetOptionRow("Velvet Dusk") {
                            activeBgConfig = ChatBackgroundConfig(
                                gradientColors = listOf(Color(0xFF1E132B), Color(0xFF2D1B42))
                            )
                            showBgCustomizerDialog = false
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showBgCustomizerDialog = false }) {
                        Text("Close", color = PivoViolet, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun BgPresetOptionRow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CustomizableChatBackgroundLayer(config: ChatBackgroundConfig) {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize()) {
        if (config.wallpaperImageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(config.wallpaperImageUrl)
                    .crossfade(false)
                    .build(),
                contentDescription = "Chat wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.dimOverlayAlpha))
            )
        } else if (config.gradientColors.size >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = config.gradientColors))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(config.solidColor)
            )
        }
    }
}

@Composable
private fun ChatTopCapsuleHeader(
    peerName: String,
    avatarUrl: String,
    isActiveNow: Boolean,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    val context = LocalContext.current
    val initial = peerName.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF282236).copy(alpha = 0.85f),
                        Color(0xFF1F1A2B).copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .background(Color(0xFF33284A)),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.startsWith("http") || avatarUrl.startsWith("data:image")) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(avatarUrl)
                            .crossfade(false)
                            .build(),
                        contentDescription = peerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            if (isActiveNow) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                        .border(2.dp, Color(0xFF1F1A2B), CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = peerName,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                )
                Text(
                    text = "Active now",
                    color = Color(0xFF86EFAC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                .clickable(onClick = onInfoClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Chat background settings",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ChatBubbleRow(
    text: String,
    type: String,
    mediaUrl: String,
    fileName: String,
    durationSec: Int,
    timestamp: Long,
    isMine: Boolean,
    isPlayingVoice: Boolean,
    onToggleVoice: () -> Unit
) {
    val context = LocalContext.current
    val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    val timeText = formatMessageClockTime(timestamp)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        when (type) {
            "voice" -> {
                val waveformHeights = remember {
                    listOf(
                        6, 12, 18, 10, 22, 16, 8, 20, 24, 14,
                        9, 19, 25, 15, 11, 22, 18, 10, 16, 12,
                        8, 14, 10, 6
                    )
                }
                val sec = durationSec.coerceAtLeast(1)
                val formattedDuration = String.format(Locale.US, "%d:%02d", sec / 60, sec % 60)

                Column(
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(min = 210.dp, max = 270.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                if (isMine) {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF6D4AFF), Color(0xFF9366FF))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF2D263B), Color(0xFF241E30))
                                    )
                                }
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(24.dp))
                            .clickable(onClick = onToggleVoice)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingVoice) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play voice note",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                        ) {
                            waveformHeights.forEach { h ->
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(h.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color.White.copy(alpha = 0.85f))
                                )
                            }
                        }

                        Text(
                            text = formattedDuration,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (timeText.isNotBlank()) {
                        Text(
                            text = timeText,
                            color = TextSecondary.copy(alpha = 0.78f),
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }

            "image" -> {
                Column(
                    modifier = Modifier
                        .width(205.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF262033).copy(alpha = 0.90f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFF1A1524))
                    ) {
                        if (mediaUrl.isNotBlank()) {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(mediaUrl)
                                    .crossfade(false)
                                    .build(),
                                contentDescription = fileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fileName.ifBlank { "Photo" },
                            color = TextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (timeText.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = timeText,
                                color = TextSecondary.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            else -> {
                val bubbleShape = if (isMine) {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
                } else {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 270.dp)
                        .clip(bubbleShape)
                        .background(
                            if (isMine) {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF7C4DFF), Color(0xFFA855F7))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF2D273B).copy(alpha = 0.88f),
                                        Color(0xFF231E2E).copy(alpha = 0.88f)
                                    )
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = if (isMine) 0.25f else 0.16f),
                            shape = bubbleShape
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = text,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp
                    )
                    if (timeText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = timeText,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBottomCapsuleInput(
    value: String,
    onValueChange: (String) -> Unit,
    onPlusClick: () -> Unit,
    onEmojiClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSendClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF262033).copy(alpha = 0.88f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(32.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .clickable(onClick = onPlusClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Attach",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = "Message...",
                    color = TextSecondary,
                    fontSize = 14.5.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = TextPrimary,
                    fontSize = 14.5.sp
                ),
                cursorBrush = SolidColor(PivoViolet),
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Icon(
            imageVector = Icons.Default.SentimentSatisfiedAlt,
            contentDescription = "Emoji",
            tint = TextPrimary.copy(alpha = 0.85f),
            modifier = Modifier
                .size(22.dp)
                .clickable(onClick = onEmojiClick)
        )

        Icon(
            imageVector = Icons.Default.Image,
            contentDescription = "Gallery",
            tint = TextPrimary.copy(alpha = 0.85f),
            modifier = Modifier
                .size(22.dp)
                .clickable(onClick = onGalleryClick)
        )

        Icon(
            imageVector = Icons.Default.PhotoCamera,
            contentDescription = "Camera",
            tint = TextPrimary.copy(alpha = 0.85f),
            modifier = Modifier
                .size(22.dp)
                .clickable(onClick = onCameraClick)
        )

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF9333EA), Color(0xFFC084FC))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                .clickable(onClick = onSendClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun extractMessageTimestamp(msgMap: HashMap<String, Any>): Long {
    val raw = msgMap["timestamp"] ?: msgMap["createdAt"] ?: msgMap["time"] ?: msgMap["sentAt"]
    return when (raw) {
        is Number -> raw.toLong()
        is com.google.firebase.Timestamp -> raw.toDate().time
        is String -> raw.toLongOrNull() ?: 0L
        else -> 0L
    }
}

private fun getDayIdentifier(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))
}

private fun formatSmartDayHeader(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val nowCal = Calendar.getInstance()
    val msgCal = Calendar.getInstance().apply { timeInMillis = timestamp }

    val nowYear = nowCal.get(Calendar.YEAR)
    val nowDayOfYear = nowCal.get(Calendar.DAY_OF_YEAR)
    val msgYear = msgCal.get(Calendar.YEAR)
    val msgDayOfYear = msgCal.get(Calendar.DAY_OF_YEAR)

    if (nowYear == msgYear && nowDayOfYear == msgDayOfYear) {
        return "Today"
    }

    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (yesterdayCal.get(Calendar.YEAR) == msgYear &&
        yesterdayCal.get(Calendar.DAY_OF_YEAR) == msgDayOfYear
    ) {
        return "Yesterday"
    }

    val diffDays = ((nowCal.timeInMillis - msgCal.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
    if (diffDays in 2..6) {
        return SimpleDateFormat("EEEE", Locale.ENGLISH).format(Date(timestamp))
    }

    return SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(timestamp))
}

private fun formatMessageClockTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(timestamp))
}
