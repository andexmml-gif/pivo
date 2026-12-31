package com.pivo.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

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
    val isPeerTyping: Boolean = false,
    val isPinned: Boolean = false,
    val isPeerOnline: Boolean = false,
    val peerLastSeenMs: Long = 0L
)

@Composable
fun ChatListScreen(
    repository: PivoRepository,
    onBackClick: () -> Unit = {},
    onOpenChat: (chatId: String, peerUsername: String) -> Unit = { _, _ -> },
    onStartNewChatClick: (() -> Unit)? = null,
    onSelectBottomRoute: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val usersFlow = remember {
        repository.getAllUsersFlow().catch { emit(ArrayList()) }
    }

    val allUsers: ArrayList<PivoUser> by usersFlow.collectAsState(
        initial = ArrayList()
    )

    var liveChatDocs by remember {
        mutableStateOf<List>>(emptyList())
    }

    var userPresenceMap by remember {
        mutableStateOf>>(emptyMap())
    }

    var isLoadingChats by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var localPinnedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var localDeletedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var menuTarget by remember { mutableStateOf<ChatThreadUi?>(null) }
    var showStudioEditor by remember { mutableStateOf(false) }
    var nowTickerMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowTickerMs = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val currentUser = remember(allUsers, currentUid) {
        allUsers.find { it.uid == currentUid }
    }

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

                if (error != null || snap == null) {
                    return@addSnapshotListener
                }

                val rows = mutableListOf>()

                for (doc in snap.documents) {
                    val data = doc.data ?: continue
                    val enriched = HashMap<String, Any>(data)
                    enriched["__docId"] = doc.id
                    rows.add(enriched)
                }

                liveChatDocs = rows
            }

        onDispose {
            sub.remove()
        }
    }

    DisposableEffect(Unit) {
        val sub = firestore.collection("pivo_users")
            .limit(200)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val nextMap = HashMap<String, Pair<Boolean, Long>>()
                for (doc in snap.documents) {
                    val uid = doc.id
                    val online = doc.getBoolean("isOnline") ?: false
                    val lastSeen = (doc.get("lastSeen") as? Number)?.toLong() ?: 0L
                    nextMap[uid] = online to lastSeen
                }
                userPresenceMap = nextMap
            }

        onDispose {
            sub.remove()
        }
    }

    val threadsList: List<ChatThreadUi> = remember(
        liveChatDocs,
        allUsers,
        userPresenceMap,
        currentUid,
        localPinnedIds,
        localDeletedIds,
        nowTickerMs
    ) {
        val byPeerOrChat = LinkedHashMap<String, ChatThreadUi>()

        for (doc in liveChatDocs) {
            val docId = doc["__docId"]?.toString().orEmpty()
            val rawChatId = doc["chatId"]?.toString().orEmpty().ifBlank { docId }

            if (rawChatId.isBlank()) continue

            val deletedForList = doc["deletedFor"] as? List<*>

            val hiddenInDoc = deletedForList?.any {
                it?.toString() == currentUid
            } == true

            val hiddenLocally = localDeletedIds.contains(rawChatId) ||
                localDeletedIds.contains(docId)

            if (hiddenInDoc || hiddenLocally) continue

            val participants = (doc["participants"] as? List<*>)
                ?.mapNotNull { it?.toString() }
                .orEmpty()

            val peerUid = participants.firstOrNull {
                it.isNotBlank() && it != currentUid
            } ?: rawChatId.split("_")
                .firstOrNull { it.isNotBlank() && it != currentUid }
                .orEmpty()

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

            val presence = userPresenceMap[peerUid]
            val peerOnlineFlag = presence?.first == true
            val peerLastSeen = presence?.second ?: 0L
            val twoMinutesMs = 120_000L
            val isActuallyOnline = peerOnlineFlag &&
                peerLastSeen > 0L &&
                (nowTickerMs - peerLastSeen) < twoMinutesMs

            val lastSenderId = doc["lastSenderId"]?.toString().orEmpty()
            val lastMsg = doc["lastMessage"]?.toString()?.trim().orEmpty()
            val lastMsgType = doc["lastMessageType"]?.toString()?.trim().orEmpty()

            val updatedAt = maxOf(
                (doc["updatedAt"] as? Number)?.toLong() ?: 0L,
                (doc["lastMessageTime"] as? Number)?.toLong() ?: 0L
            )

            val rawUnread = (
                (doc["unreadCount_$currentUid"] as? Number)?.toInt() ?: 0
            ).coerceAtLeast(0)

            val unread = if (
                lastSenderId.isNotBlank() && lastSenderId == currentUid
            ) {
                0
            } else {
                rawUnread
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

            val legacyTypingFlag = (doc["isTyping"] as? Boolean == true) &&
                (doc["typingUserId"]?.toString()?.let {
                    it != currentUid
                } ?: true)

            val isPeerTyping = peerTypingFromMap || legacyTypingFlag

            val pinnedByMap = doc["pinnedBy"] as? Map<*, *>
            val pinnedList = doc["pinnedFor"] as? List<*>

            val pinned = pinnedByMap?.get(currentUid) as? Boolean == true ||
                pinnedList?.any { it?.toString() == currentUid } == true ||
                localPinnedIds.contains(rawChatId) ||
                localPinnedIds.contains(docId)

            val candidate = ChatThreadUi(
                chatId = rawChatId,
                peerUid = peerUid,
                peerName = peerName,
                peerHandle = peerHandle,
                peerAvatarUrl = peerAvatar,
                lastMessage = lastMsg,
                lastMessageType = lastMsgType,
                timeLabel = if (updatedAt > 0L) {
                    formatThreadTime(updatedAt)
                } else {
                    ""
                },
                sortTimestamp = updatedAt,
                unreadCount = unread,
                isPeerTyping = isPeerTyping,
                isPinned = pinned,
                isPeerOnline = isActuallyOnline,
                peerLastSeenMs = peerLastSeen
            )

            val key = if (peerUid.isNotBlank()) peerUid else rawChatId
            val existing = byPeerOrChat[key]

            if (
                existing == null ||
                candidate.sortTimestamp >= existing.sortTimestamp
            ) {
                byPeerOrChat[key] = candidate
            }
        }

        byPeerOrChat.values.sortedWith(
            compareByDescending<ChatThreadUi> { it.isPinned }
                .thenByDescending { it.sortTimestamp }
        )
    }

    val filteredThreads = remember(threadsList, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)

        if (q.isEmpty()) {
            threadsList
        } else {
            threadsList.filter {
                it.peerName.lowercase(Locale.ROOT).contains(q) ||
                    it.peerHandle.lowercase(Locale.ROOT).contains(q) ||
                    it.lastMessage.lowercase(Locale.ROOT).contains(q)
            }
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

    fun togglePinThread(thread: ChatThreadUi) {
        val targetPinned = !thread.isPinned

        localPinnedIds = if (targetPinned) {
            localPinnedIds + thread.chatId
        } else {
            localPinnedIds - thread.chatId
        }

        menuTarget = null

        if (currentUid.isNotBlank() && thread.chatId.isNotBlank()) {
            scope.launch {
                runCatching {
                    firestore.collection("pivo_chats")
                        .document(thread.chatId)
                        .set(
                            mapOf(
                                "pinnedBy" to mapOf(
                                    currentUid to targetPinned
                                )
                            ),
                            SetOptions.merge()
                        )
                        .await()
                }
            }
        }
    }

    fun deleteThreadForUser(thread: ChatThreadUi) {
        localDeletedIds = localDeletedIds + thread.chatId
        localPinnedIds = localPinnedIds - thread.chatId
        menuTarget = null

        if (currentUid.isNotBlank() && thread.chatId.isNotBlank()) {
            scope.launch {
                runCatching {
                    firestore.collection("pivo_chats")
                        .document(thread.chatId)
                        .update(
                            "deletedFor",
                            FieldValue.arrayUnion(currentUid)
                        )
                        .await()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF12091E),
                        VoidBlack,
                        Color(0xFF07050C)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF352044),
                                    Color(0xFF1C1428)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Color(0xFFC084FC).copy(alpha = 0.35f),
                            CircleShape
                        )
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(13.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "Messages",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        "YOUR PRIVATE SPACE",
                        color = Color(0xFFC084FC),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                if (onStartNewChatClick != null) {
                    Box(
                        modifier = Modifier
                            .size(43.dp)
                            .shadow(10.dp, RoundedCornerShape(15.dp))
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF9333EA),
                                        Color(0xFFEC4899)
                                    )
                                )
                            )
                            .clickable { onStartNewChatClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "New chat",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CONVERSATIONS",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF9333EA).copy(alpha = 0.22f))
                        .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "${threadsList.size}",
                        color = Color(0xFFE9D5FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "PIVO DM",
                    color = Color(0xFFEC4899),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF231933),
                                Color(0xFF171221)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color(0xFF9B5DE5).copy(alpha = 0.28f),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFFC084FC),
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(11.dp))

                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(PivoViolet),
                    decorationBox = { inner ->
                        Box {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    "Search people or conversations...",
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                if (searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(19.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isLoadingChats && threadsList.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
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
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(12.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF46205D),
                                        Color(0xFF21152E)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Color(0xFFC084FC).copy(alpha = 0.4f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color(0xFFD8B4FE),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        if (searchQuery.isBlank()) {
                            "Your space is quiet..."
                        } else {
                            "No matching conversations"
                        },
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        "Start a conversation and make some memories.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    if (onStartNewChatClick != null) {
                        Spacer(Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF9333EA),
                                            Color(0xFF6D28D9)
                                        )
                                    )
                                )
                                .clickable { onStartNewChatClick() }
                                .padding(
                                    horizontal = 22.dp,
                                    vertical = 12.dp
                                )
                        ) {
                            Text(
                                "Start a conversation",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = 15.dp,
                        vertical = 5.dp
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
                            },
                            onLongClick = {
                                menuTarget = thread
                            }
                        )
                    }
                }
            }

            ModernPivoBottomBar(
                selectedRoute = "chats",
                onSelectRoute = { route ->
                    when (route) {
                        "chats" -> Unit
                        "create" -> showStudioEditor = true
                        else -> onSelectBottomRoute(route)
                    }
                }
            )
        }

        if (showStudioEditor) {
            PivoStudioEditorScreen(
                initialMode = "post",
                username = currentUser?.username.orEmpty()
                    .ifBlank { "pivo_user" },
                avatarUrl = currentUser?.avatarUrl.orEmpty(),
                onClose = {
                    showStudioEditor = false
                },
                onPublished = {
                    showStudioEditor = false
                }
            )
        }

        val activeMenuTarget = menuTarget

        if (activeMenuTarget != null) {
            Dialog(
                onDismissRequest = {
                    menuTarget = null
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF1C1527))
                        .border(
                            1.dp,
                            Color(0xFFC084FC).copy(alpha = 0.30f),
                            RoundedCornerShape(26.dp)
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Chat options",
                                color = Color(0xFFC084FC),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                activeMenuTarget.peerName,
                                color = TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable {
                                    menuTarget = null
                                }
                        )
                    }

                    Spacer(Modifier.height(5.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFF332440))
                            .clickable {
                                togglePinThread(activeMenuTarget)
                            }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = null,
                            tint = Color(0xFFD8B4FE),
                            modifier = Modifier.size(21.dp)
                        )

                        Spacer(Modifier.width(13.dp))

                        Text(
                            if (activeMenuTarget.isPinned) {
                                "Unpin conversation"
                            } else {
                                "Pin conversation"
                            },
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Color(0xFFEF4444).copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                Color(0xFFEF4444).copy(alpha = 0.20f),
                                RoundedCornerShape(15.dp)
                            )
                            .clickable {
                                deleteThreadForUser(activeMenuTarget)
                            }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(21.dp)
                        )

                        Spacer(Modifier.width(13.dp))

                        Text(
                            "Delete chat",
                            color = Color(0xFFFCA5A5),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatThreadCard(
    thread: ChatThreadUi,
    onClick: () -> Unit,
    onLongClick: () -> Unit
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

    val emojis = remember {
        listOf("🌚", "🧐", "🙊", "🤔", "🤨", "🤫", "✨", "⚡")
    }

    var emojiIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(thread.isPeerTyping) {
        if (thread.isPeerTyping) {
            while (true) {
                delay(700L)
                emojiIndex = (emojiIndex + 1) % emojis.size
            }
        } else {
            emojiIndex = 0
        }
    }

    val pulse = rememberInfiniteTransition(label = "chat_pulse")

    val highlightScale by pulse.animateFloat(
        initialValue = if (isHighlighted) 0.995f else 1f,
        targetValue = if (isHighlighted) 1.007f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                850,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val badgeStart = when {
        unread >= 5 -> Color(0xFFFF003C)
        unread >= 3 -> Color(0xFFFF1E7A)
        unread >= 2 -> Color(0xFFFF4D00)
        unread == 1 -> Color(0xFFEC4899)
        else -> Color(0xFF9333EA)
    }

    val badgeEnd = when {
        unread >= 5 -> Color(0xFFFF7A00)
        unread >= 3 -> Color(0xFFFF6A00)
        unread >= 2 -> Color(0xFFFF006E)
        unread == 1 -> Color(0xFF9333EA)
        else -> Color(0xFFEC4899)
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFFFF2A55)
            unread >= 3 -> Color(0xFFFF5E1A)
            unread >= 2 -> Color(0xFFFF3B8D)
            unread == 1 -> Color(0xFFF472B6)
            thread.isPeerTyping -> Color(0xFF38BDF8)
            thread.isPinned -> Color(0xFFC084FC).copy(alpha = 0.55f)
            else -> Color.White.copy(alpha = 0.10f)
        },
        animationSpec = tween(300),
        label = "border"
    )

    val bgStart by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFF470C1E)
            unread >= 3 -> Color(0xFF3F1326)
            unread >= 2 -> Color(0xFF3A1230)
            unread == 1 -> Color(0xFF311638)
            thread.isPeerTyping -> Color(0xFF16273B)
            thread.isPinned -> Color(0xFF241B35)
            else -> Color(0xFF221930)
        },
        animationSpec = tween(300),
        label = "bg"
    )

    val bgEnd by animateColorAsState(
        targetValue = when {
            unread >= 5 -> Color(0xFF2A0913)
            unread >= 3 -> Color(0xFF260D17)
            unread >= 2 -> Color(0xFF230C1E)
            unread == 1 -> Color(0xFF1D1024)
            else -> Color(0xFF14101D)
        },
        animationSpec = tween(300),
        label = "bg_end"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(if (isHighlighted) highlightScale else 1f)
            .shadow(
                if (isHighlighted) 10.dp else 4.dp,
                RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(bgStart, bgEnd)
                )
            )
            .border(
                if (isHighlighted || thread.isPinned) 1.5.dp else 1.dp,
                borderColor,
                RoundedCornerShape(22.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(
                horizontal = 13.dp,
                vertical = 13.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(53.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (thread.isPeerOnline) {
                                listOf(Color(0xFF22C55E), Color(0xFF9333EA))
                            } else {
                                listOf(Color(0xFFA855F7), Color(0xFF30233F))
                            }
                        )
                    )
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF30233F)),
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
                        initial,
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (thread.isPeerOnline) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                        .border(2.dp, bgEnd, CircleShape)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        thread.peerName,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = if (isHighlighted) {
                            FontWeight.ExtraBold
                        } else {
                            FontWeight.SemiBold
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (thread.isPinned) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = Color(0xFFC084FC),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (thread.timeLabel.isNotBlank()) {
                    Text(
                        thread.timeLabel,
                        color = if (isHighlighted) {
                            Color(0xFFFF7EB6)
                        } else {
                            TextSecondary
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(5.dp))

            val msgType = thread.lastMessageType.lowercase(Locale.ROOT)

            val isPhoto = msgType == "image" ||
                msgType == "photo" ||
                thread.lastMessage.contains("📷") ||
                thread.lastMessage.contains("photo", ignoreCase = true)

            val isVoice = msgType == "voice" ||
                msgType == "audio" ||
                thread.lastMessage.contains("🎤") ||
                thread.lastMessage.contains("voice", ignoreCase = true)

            val status = when {
                thread.isPeerTyping ->
                    "typing..... ${emojis[emojiIndex]}"

                unread > 0 && isPhoto ->
                    "$unread photo 📸"

                unread > 0 && isVoice ->
                    "$unread voice message 🎤"

                unread > 0 ->
                    "$unread new message"

                thread.lastMessage.isNotBlank() ->
                    thread.lastMessage

                else ->
                    "Tap to chat"
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (thread.isPeerTyping) {
                    Text(
                        status,
                        color = Color(0xFF7DD3FC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else if (unread > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(badgeStart, badgeEnd)
                                )
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.30f),
                                RoundedCornerShape(9.dp)
                            )
                            .padding(
                                horizontal = 9.dp,
                                vertical = 4.dp
                            )
                    ) {
                        Text(
                            status,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        status,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun formatThreadTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""

    val now = System.currentTimeMillis()
    val diffHours = (now - timestamp) / (1000L * 60L * 60L)

    return if (diffHours < 24L) {
        SimpleDateFormat(
            "h:mm a",
            Locale.ENGLISH
        ).format(Date(timestamp))
    } else {
        SimpleDateFormat(
            "dd MMM",
            Locale.ENGLISH
        ).format(Date(timestamp))
    }
}
