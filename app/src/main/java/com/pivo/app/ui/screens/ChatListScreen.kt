
package com.pivo.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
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
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch

private data class ChatThreadUi(
    val chatId: String,
    val peerUid: String,
    val peerName: String,
    val peerHandle: String,
    val peerAvatarUrl: String,
    val lastMessage: String,
    val lastMessageType: String = "text",
    val timeLabel: String,
    val sortTimestamp: Long,
    val unreadCount: Int,
    val isPeerTyping: Boolean = false
)

@Composable
fun ChatListScreen(
    repository: PivoRepository,
    onBackClick: () -> Unit = {},
    onOpenChat: (chatId: String, peerUsername: String) -> Unit = { _, _ -> },
    onStartNewChatClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember {
        FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    }

    val usersFlow = remember {
        repository.getAllUsersFlow().catch { emit(ArrayList()) }
    }
    val allUsers: ArrayList<PivoUser> by usersFlow.collectAsState(
        initial = ArrayList()
    )

    var liveChatDocs by remember {
        mutableStateOf(emptyList<Map<String, Any>>())
    }
    var isLoadingChats by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewDmSheet by remember { mutableStateOf(false) }
    var newDmSearch by remember { mutableStateOf("") }

    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) {
            liveChatDocs = emptyList()
            isLoadingChats = false
            return@DisposableEffect onDispose {}
        }

        isLoadingChats = true

        val sub = firestore.collection("pivo_chats")
            .whereArrayContains("participants", currentUid)
            .limit(80)
            .addSnapshotListener { snap, error ->
                isLoadingChats = false

                if (error != null || snap == null) return@addSnapshotListener

                val rows = snap.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val enriched = HashMap<String, Any>(data)
                    enriched["__docId"] = doc.id
                    enriched as Map<String, Any>
                }

                liveChatDocs = rows
            }

        onDispose { sub.remove() }
    }

    val threadsList = remember(liveChatDocs, allUsers, currentUid) {
        val byPeerOrChat = LinkedHashMap<String, ChatThreadUi>()

        for (doc in liveChatDocs) {
            val docId = doc["__docId"]?.toString().orEmpty()
            val rawChatId = doc["chatId"]?.toString().orEmpty()
                .ifBlank { docId }

            if (rawChatId.isBlank()) continue

            val participants = (doc["participants"] as? List<*>)
                ?.mapNotNull { it?.toString() }
                .orEmpty()

            val peerUid = participants.firstOrNull {
                it.isNotBlank() && it != currentUid
            } ?: rawChatId.split("_").firstOrNull {
                it.isNotBlank() && it != currentUid
            }.orEmpty()

            val matchedUser = allUsers.find { it.uid == peerUid }

            val peerName = matchedUser?.fullName?.ifBlank {
                matchedUser.username
            } ?: matchedUser?.username
                ?: if (peerUid.isNotBlank()) {
                    "pivo_${peerUid.take(5)}"
                } else {
                    "PIVO User"
                }

            val peerHandle = matchedUser?.username?.ifBlank {
                peerName
            } ?: peerName

            val peerAvatar = matchedUser?.avatarUrl.orEmpty()
            val lastSenderId = doc["lastSenderId"]?.toString().orEmpty()
            val lastMsg = doc["lastMessage"]?.toString()?.trim().orEmpty()
            val lastMsgType = doc["lastMessageType"]?.toString()?.trim().orEmpty()

            val updatedAt = maxOf(
                (doc["updatedAt"] as? Number)?.toLong() ?: 0L,
                (doc["lastMessageTime"] as? Number)?.toLong() ?: 0L
            )

            val rawUnread = (
                doc["unreadCount_$currentUid"] as? Number
            )?.toInt() ?: 0

            val unread = if (
                lastSenderId.isNotBlank() && lastSenderId == currentUid
            ) {
                0
            } else {
                rawUnread.coerceAtLeast(0)
            }

            val typingByMap = doc["typingBy"] as? Map<*, *>

            val peerTypingFromMap = if (peerUid.isNotBlank()) {
                typingByMap?.get(peerUid) as? Boolean ?: false
            } else {
                typingByMap?.entries?.any {
                    it.key?.toString() != currentUid &&
                        it.value as? Boolean == true
                } ?: false
            }

            val legacyTypingFlag =
                (doc["isTyping"] as? Boolean == true) &&
                    (
                        doc["typingUserId"]?.toString()
                            ?.let { it != currentUid } ?: true
                    )

            val isPeerTyping = peerTypingFromMap || legacyTypingFlag

            val timeLabel = if (updatedAt > 0L) {
                formatThreadTime(updatedAt)
            } else {
                ""
            }

            val key = if (peerUid.isNotBlank()) peerUid else rawChatId

            val candidate = ChatThreadUi(
                chatId = rawChatId,
                peerUid = peerUid,
                peerName = peerName,
                peerHandle = peerHandle,
                peerAvatarUrl = peerAvatar,
                lastMessage = lastMsg,
                lastMessageType = lastMsgType,
                timeLabel = timeLabel,
                sortTimestamp = updatedAt,
                unreadCount = unread,
                isPeerTyping = isPeerTyping
            )

            val existing = byPeerOrChat[key]

            if (
                existing == null ||
                candidate.sortTimestamp >= existing.sortTimestamp
            ) {
                byPeerOrChat[key] = candidate
            }
        }

        byPeerOrChat.values.sortedByDescending { it.sortTimestamp }
    }

    val filteredThreads = remember(threadsList, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)

        if (q.isEmpty()) {
            threadsList
        } else {
            threadsList.filter { thread ->
                thread.peerName.lowercase(Locale.ROOT).contains(q) ||
                    thread.peerHandle.lowercase(Locale.ROOT).contains(q) ||
                    thread.lastMessage.lowercase(Locale.ROOT).contains(q)
            }
        }
    }

    val candidateUsers = remember(allUsers, currentUid, newDmSearch) {
        val q = newDmSearch.trim().lowercase(Locale.ROOT)

        allUsers
            .filter { it.uid.isNotBlank() && it.uid != currentUid }
            .filter {
                q.isEmpty() ||
                    it.fullName.lowercase(Locale.ROOT).contains(q) ||
                    it.username.lowercase(Locale.ROOT).contains(q)
            }
    }

    fun openThreadAndClearUnread(thread: ChatThreadUi) {
        if (currentUid.isNotBlank() && thread.chatId.isNotBlank()) {
            firestore.collection("pivo_chats")
                .document(thread.chatId)
                .set(
                    mapOf("unreadCount_$currentUid" to 0),
                    SetOptions.merge()
                )
        }

        onOpenChat(thread.chatId, thread.peerHandle)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF4C1D95).copy(alpha = 0.34f),
                            Color(0xFF1E1B4B).copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.18f),
                            CircleShape
                        )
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

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Messages",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Direct chats & PIVO DMs",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF9333EA),
                                    Color(0xFFEC4899)
                                )
                            )
                        )
                        .clickable {
                            if (onStartNewChatClick != null) {
                                onStartNewChatClick()
                            } else {
                                newDmSearch = ""
                                showNewDmSheet = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New message",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CosmicSurface)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.14f),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search chats",
                    tint = TextSecondary,
                    modifier = Modifier.size(19.dp)
                )

                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(PivoViolet),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search conversations...",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier.weight(1f)
                )

                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (isLoadingChats && threadsList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PivoViolet,
                        strokeWidth = 2.5.dp
                    )
                }
            } else if (filteredThreads.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.14f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color(0xFFC084FC),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (searchQuery.isBlank()) {
                            "No conversations yet"
                        } else {
                            "No matching chats"
                        },
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Tap + to start a new direct message on PIVO.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 14.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredThreads,
                        key = { it.chatId }
                    ) { thread ->
                        ChatThreadCard(
                            thread = thread,
                            onClick = {
                                openThreadAndClearUnread(thread)
                            }
                        )
                    }
                }
            }
        }

        if (showNewDmSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable { showNewDmSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 28.dp
                            )
                        )
                        .background(CosmicSurface)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.18f),
                            RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 28.dp
                            )
                        )
                        .clickable(enabled = false) {}
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New Message",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable { showNewDmSheet = false }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(VoidBlack)
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.14f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )

                        BasicTextField(
                            value = newDmSearch,
                            onValueChange = { newDmSearch = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = TextPrimary,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(PivoViolet),
                            decorationBox = { inner ->
                                if (newDmSearch.isEmpty()) {
                                    Text(
                                        "Search people...",
                                        color = TextSecondary,
                                        fontSize = 13.5.sp
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = candidateUsers,
                            key = { it.uid }
                        ) { user ->
                            val dmChatId = remember(currentUid, user.uid) {
                                listOf(currentUid, user.uid)
                                    .sorted()
                                    .joinToString("_")
                            }

                            val peerLabel = user.fullName
                                .ifBlank { user.username }
                                .ifBlank { "PIVO User" }

                            val peerHandle = user.username
                                .ifBlank { peerLabel }

                            val bmp = remember(user.avatarUrl) {
                                decodeBase64ToBitmap(user.avatarUrl)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(VoidBlack.copy(alpha = 0.65f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        showNewDmSheet = false
                                        onOpenChat(dmChatId, peerHandle)
                                    }
                                    .padding(
                                        horizontal = 12.dp,
                                        vertical = 10.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF33284A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = peerLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (user.avatarUrl.startsWith("http")) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(user.avatarUrl)
                                                .crossfade(false)
                                                .build(),
                                            contentDescription = peerLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = peerLabel
                                                .take(1)
                                                .uppercase(Locale.ROOT)
                                                .ifBlank { "P" },
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = peerLabel,
                                        color = TextPrimary,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (peerHandle.isNotBlank()) {
                                        Text(
                                            text = "@${peerHandle.removePrefix("@")}",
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
                }
            }
        }
    }
}

@Composable
private fun ChatThreadCard(
    thread: ChatThreadUi,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val initial = thread.peerName
        .take(1)
        .uppercase(Locale.ROOT)
        .ifBlank { "P" }

    val avatarBmp = remember(thread.peerAvatarUrl) {
        decodeBase64ToBitmap(thread.peerAvatarUrl)
    }

    val unread = thread.unreadCount.coerceAtLeast(0)
    val isHighlighted = unread > 0 || thread.isPeerTyping

    val cuteAndCrazyEmojis = remember {
        listOf(
            "🌚", "🧐", "🙊", "🤔", "🤨", "🤫", "🫢", "🫣",
            "😈", "👿", "👽", "👻", "💀", "☠️", "🌝", "👾",
            "🌛", "🙈", "🙉"
        )
    }

    var emojiIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(thread.isPeerTyping) {
        if (thread.isPeerTyping) {
            while (true) {
                delay(700L)
                emojiIndex = (emojiIndex + 1) % cuteAndCrazyEmojis.size
            }
        } else {
            emojiIndex = 0
        }
    }

    val pulseTransition = rememberInfiniteTransition(
        label = "unread_highlight"
    )

    val highlightScale by pulseTransition.animateFloat(
        initialValue = if (isHighlighted) 0.992f else 1f,
        targetValue = if (isHighlighted) 1.015f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 820,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "highlight_scale"
    )

    val badgeStartColor = when {
        unread >= 5 -> Color(0xFFFF003C)
        unread >= 3 -> Color(0xFFFF1E7A)
        unread >= 2 -> Color(0xFFFF4D00)
        unread == 1 -> Color(0xFFEC4899)
        else -> Color(0xFF9333EA)
    }

    val badgeEndColor = when {
        unread >= 5 -> Color(0xFFFF7A00)
        unread >= 3 -> Color(0xFFFF6A00)
        unread >= 2 -> Color(0xFFFF006E)
        unread == 1 -> Color(0xFF9333EA)
        else -> Color(0xFFEC4899)
    }

    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFFFF2A55)
            unread >= 3 -> Color(0xFFFF5E1A)
            unread >= 2 -> Color(0xFFFF3B8D)
            unread == 1 -> Color(0xFFF472B6)
            thread.isPeerTyping -> Color(0xFF38BDF8)
            else -> Color.White.copy(alpha = 0.14f)
        },
        animationSpec = tween(durationMillis = 280),
        label = "card_border_color"
    )

    val animatedCardBgStart by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFF470C1E).copy(alpha = 0.96f)
            unread >= 3 -> Color(0xFF3F1326).copy(alpha = 0.95f)
            unread >= 2 -> Color(0xFF3A1230).copy(alpha = 0.94f)
            unread == 1 -> Color(0xFF311638).copy(alpha = 0.92f)
            thread.isPeerTyping -> Color(0xFF16273B).copy(alpha = 0.90f)
            else -> Color(0xFF231C30).copy(alpha = 0.88f)
        },
        animationSpec = tween(durationMillis = 280),
        label = "card_bg_start"
    )

    val animatedCardBgEnd by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFF2A0913).copy(alpha = 0.96f)
            unread >= 3 -> Color(0xFF260D17).copy(alpha = 0.95f)
            unread >= 2 -> Color(0xFF230C1E).copy(alpha = 0.94f)
            unread == 1 -> Color(0xFF1D1024).copy(alpha = 0.92f)
            else -> Color(0xFF171221).copy(alpha = 0.88f)
        },
        animationSpec = tween(durationMillis = 280),
        label = "card_bg_end"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(if (isHighlighted) highlightScale else 1f)
            .shadow(
                if (isHighlighted) 12.dp else 4.dp,
                RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        animatedCardBgStart,
                        animatedCardBgEnd
                    )
                )
            )
            .border(
                width = if (isHighlighted) 1.8.dp else 1.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .border(
                    width = if (isHighlighted) 2.2.dp else 1.5.dp,
                    color = if (isHighlighted) {
                        badgeStartColor
                    } else {
                        Color(0xFFA855F7).copy(alpha = 0.55f)
                    },
                    shape = CircleShape
                )
                .background(Color(0xFF33284A)),
            contentAlignment = Alignment.Center
        ) {
            if (avatarBmp != null) {
                Image(
                    bitmap = avatarBmp.asImageBitmap(),
                    contentDescription = thread.peerName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (thread.peerAvatarUrl.startsWith("http")) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(thread.peerAvatarUrl)
                        .crossfade(false)
                        .build(),
                    contentDescription = thread.peerName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initial,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = thread.peerName,
                    color = TextPrimary,
                    fontSize = 15.5.sp,
                    fontWeight = if (isHighlighted) {
                        FontWeight.ExtraBold
                    } else {
                        FontWeight.Bold
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (thread.timeLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = thread.timeLabel,
                        color = if (isHighlighted) {
                            Color(0xFFFF7EB6)
                        } else {
                            TextSecondary
                        },
                        fontSize = 11.5.sp,
                        fontWeight = if (isHighlighted) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val msgType = thread.lastMessageType.lowercase(Locale.ROOT)

            val isPhotoMsg = msgType == "image" ||
                msgType == "photo" ||
                thread.lastMessage.contains("📷") ||
                thread.lastMessage.contains("photo", ignoreCase = true)

            val isVoiceMsg = msgType == "voice" ||
                msgType == "audio" ||
                thread.lastMessage.contains("🎤") ||
                thread.lastMessage.contains("voice", ignoreCase = true)

            val photoEmojiList = remember {
                listOf("📸", "🖼️", "✨", "🌅", "🔥")
            }

            val photoEmoji = photoEmojiList[
                ((thread.sortTimestamp / 1000L).toInt()
                    .mod(photoEmojiList.size))
            ]

            val statusLabel = when {
                thread.isPeerTyping ->
                    "typing..... ${cuteAndCrazyEmojis[emojiIndex]}"

                unread > 0 && isPhotoMsg ->
                    "$unread photo $photoEmoji"

                unread > 0 && isVoiceMsg ->
                    "$unread voice message 🎤"

                unread > 0 ->
                    "$unread new message"

                else ->
                    "Tap to chat"
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (thread.isPeerTyping) {
                    Text(
                        text = statusLabel,
                        color = Color(0xFF7DD3FC),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else if (unread > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        badgeStartColor,
                                        badgeEndColor
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(
                                horizontal = 9.dp,
                                vertical = 3.dp
                            )
                    ) {
                        Text(
                            text = statusLabel,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    Text(
                        text = statusLabel,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun decodeBase64ToBitmap(
    dataUriOrBase64: String
): Bitmap? {
    if (dataUriOrBase64.isBlank()) return null

    return try {
        val pureBase64 = if (dataUriOrBase64.contains("base64,")) {
            dataUriOrBase64.substringAfter("base64,")
        } else if (!dataUriOrBase64.startsWith("http")) {
            dataUriOrBase64
        } else {
            return null
        }

        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun formatThreadTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""

    val now = System.currentTimeMillis()
    val diffHours = (now - timestamp) / (1000L * 60L * 60L)

    return if (diffHours < 24L) {
        SimpleDateFormat("h:mm a", Locale.ENGLISH)
            .format(Date(timestamp))
    } else {
        SimpleDateFormat("dd MMM", Locale.ENGLISH)
            .format(Date(timestamp))
    }
}
