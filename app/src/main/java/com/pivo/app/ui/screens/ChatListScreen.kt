package com.pivo.app.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Immutable
private data class RealChatNoteUi(
    val noteId: String,
    val userId: String,
    val titleLabel: String,
    val noteText: String,
    val songTitle: String,
    val songPreviewUrl: String,
    val avatarUrl: String,
    val isOwnSlot: Boolean = false
)

@Immutable
private data class RealChatThreadUi(
    val chatId: String,
    val peerUid: String,
    val name: String,
    val lastMessage: String,
    val avatarUrl: String,
    val timeLabel: String,
    val sortTimestamp: Long,
    val unreadCount: Int = 0,
    val bucket: String = "Primary"
)

@Composable
fun ChatListScreen(
    repository: PivoRepository,
    onBack: () -> Unit = {},
    onOpenChatThread: (chatId: String, peerUid: String, peerName: String) -> Unit = { _, _, _ -> },
    onOpenCoins: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = remember {
        listOf("Primary", "General", "Requests", "Archive", "Inbox", "Spam")
    }

    // Active Note Audio Player (plays ONLY when a note actually has a song URL)
    var playingNoteUserId by remember { mutableStateOf<String?>(null) }
    val mediaPlayer = remember { MediaPlayer() }
    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    // Create / Update Your Note Dialog State
    var showNoteDialog by remember { mutableStateOf(false) }
    var myNoteDraft by remember { mutableStateOf("") }
    var mySongTitleDraft by remember { mutableStateOf("") }
    var mySongUrlDraft by remember { mutableStateOf("") }

    // 1. Live Real Chats from Firestore ("pivo_chats")
    var liveChatDocs by remember { mutableStateOf<List>>(emptyList()) }
    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) return@DisposableEffect onDispose {}
        val sub = firestore.collection("pivo_chats")
            .whereArrayContains("participants", currentUid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, _ ->
                val rows = snap?.documents?.mapNotNull { d ->
                    d.data?.let { HashMap(it).apply { put("chatId", d.id) } }
                } ?: emptyList()
                liveChatDocs = rows
            }
        onDispose { sub.remove() }
    }

    // 2. Live Real Notes from Firestore ("pivo_notes") — active within 24 hours
    var liveNoteDocs by remember { mutableStateOf<List>>(emptyList()) }
    DisposableEffect(Unit) {
        val cutoff24h = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        val sub = firestore.collection("pivo_notes")
            .whereGreaterThan("createdAt", cutoff24h)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, _ ->
                val rows = snap?.documents?.mapNotNull { d ->
                    d.data?.let { HashMap(it).apply { put("noteId", d.id) } }
                } ?: emptyList()
                liveNoteDocs = rows
            }
        onDispose { sub.remove() }
    }

    val usersById = remember(allUsers) { allUsers.associateBy { it.uid } }

    // Strict Mutual Follow Set: Users I follow AND who followed me back
    val mutualFollowSet = remember(currentUser, allUsers, currentUid) {
        val iFollow = currentUser?.followingList?.toSet() ?: emptySet()
        val myFollowers = currentUser?.followersList?.toSet() ?: emptySet()

        iFollow.filter { targetUid ->
            if (targetUid.isBlank() || targetUid == currentUid) return@filter false
            val targetUser = usersById[targetUid]
            val theyFollowMeInMyList = myFollowers.contains(targetUid)
            val theyFollowMeInTheirList = targetUser?.followingList?.contains(currentUid) == true
            theyFollowMeInMyList || theyFollowMeInTheirList
        }.toSet()
    }

    // Notes Row: Your Note slot + ONLY Mutual Followers who have posted an active note
    val notesList = remember(liveNoteDocs, currentUser, currentUid, mutualFollowSet, usersById) {
        val list = ArrayList<RealChatNoteUi>()

        val myNoteDoc = liveNoteDocs.firstOrNull {
            (it["userId"]?.toString() ?: it["uid"]?.toString()) == currentUid
        }
        val mySongUrl = myNoteDoc?.get("songPreviewUrl")?.toString()?.trim().orEmpty()
        val mySongTitle = myNoteDoc?.get("songTitle")?.toString()?.trim().orEmpty()
        val myText = myNoteDoc?.get("text")?.toString()?.trim().orEmpty()

        list.add(
            RealChatNoteUi(
                noteId = myNoteDoc?.get("noteId")?.toString().orEmpty(),
                userId = currentUid,
                titleLabel = "Your note",
                noteText = myText.ifBlank { "Share a note..." },
                songTitle = mySongTitle,
                songPreviewUrl = mySongUrl,
                avatarUrl = currentUser?.avatarUrl.orEmpty(),
                isOwnSlot = true
            )
        )

        // Only Mutual Followers' active notes (NO non-mutuals, NO dummy notes)
        val seenUids = HashSet<String>()
        for (doc in liveNoteDocs) {
            val uid = (doc["userId"]?.toString() ?: doc["uid"]?.toString()).orEmpty()
            if (uid.isBlank() || uid == currentUid || seenUids.contains(uid)) continue
            if (!mutualFollowSet.contains(uid)) continue

            val noteText = doc["text"]?.toString()?.trim().orEmpty()
            val songTitle = doc["songTitle"]?.toString()?.trim().orEmpty()
            val songUrl = doc["songPreviewUrl"]?.toString()?.trim().orEmpty()

            // Skip empty notes that have neither text nor a song
            if (noteText.isBlank() && songTitle.isBlank() && songUrl.isBlank()) continue

            seenUids.add(uid)
            val peer = usersById[uid]
            val uname = peer?.username?.ifBlank { null }
                ?: peer?.fullName?.ifBlank { null }
                ?: doc["username"]?.toString().orEmpty().ifBlank { "User" }

            list.add(
                RealChatNoteUi(
                    noteId = doc["noteId"]?.toString().orEmpty(),
                    userId = uid,
                    titleLabel = "$uname note",
                    noteText = noteText,
                    songTitle = songTitle,
                    songPreviewUrl = songUrl,
                    avatarUrl = peer?.avatarUrl.orEmpty(),
                    isOwnSlot = false
                )
            )
        }
        list
    }

    // Strict Chat Threads List:
    // ONLY users with an existing real chat OR mutual follow-back.
    // Newly created accounts with no follow-back & no chat will NEVER appear here.
    val threadsList = remember(liveChatDocs, mutualFollowSet, usersById, currentUid) {
        val result = ArrayList<RealChatThreadUi>()
        val includedPeerUids = HashSet<String>()

        // 1. Existing real chats from Firestore
        for (doc in liveChatDocs) {
            val participants = (doc["participants"] as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
            val peerUid = participants.firstOrNull { it != currentUid }.orEmpty()
            if (peerUid.isBlank()) continue

            val peer = usersById[peerUid]
            val isMutual = mutualFollowSet.contains(peerUid)
            val lastSenderId = doc["lastSenderId"]?.toString().orEmpty()
            val explicitBucket = doc["bucket"]?.toString().orEmpty()

            // If someone who is NOT a mutual follower messaged first, route to "Requests"
            val resolvedBucket = when {
                explicitBucket.isNotBlank() -> explicitBucket
                !isMutual && lastSenderId.isNotBlank() && lastSenderId != currentUid -> "Requests"
                else -> "Primary"
            }

            val displayName = peer?.fullName?.ifBlank { null }
                ?: peer?.username?.ifBlank { null }
                ?: doc["peerName"]?.toString().orEmpty().ifBlank { "Pivo User" }

            val updatedAt = (doc["updatedAt"] as? Number)?.toLong()
                ?: (doc["lastMessageTime"] as? Number)?.toLong()
                ?: 0L
            val unread = ((doc["unreadCount_$currentUid"] as? Number)?.toInt() ?: 0).coerceAtLeast(0)

            includedPeerUids.add(peerUid)
            result.add(
                RealChatThreadUi(
                    chatId = doc["chatId"]?.toString().orEmpty().ifBlank {
                        if (currentUid < peerUid) "${currentUid}_$peerUid" else "${peerUid}_$currentUid"
                    },
                    peerUid = peerUid,
                    name = displayName,
                    lastMessage = doc["lastMessage"]?.toString().orEmpty(),
                    avatarUrl = peer?.avatarUrl.orEmpty(),
                    timeLabel = formatCompactAgo(updatedAt),
                    sortTimestamp = updatedAt,
                    unreadCount = unread,
                    bucket = resolvedBucket
                )
            )
        }

        // 2. Mutual Followers (Follow-Back) who don't have a chat doc yet so you can message them
        for (mutualUid in mutualFollowSet) {
            if (includedPeerUids.contains(mutualUid)) continue
            val peer = usersById[mutualUid] ?: continue
            val displayName = peer.fullName.ifBlank { peer.username }.ifBlank { "Pivo User" }
            val deterministicChatId = if (currentUid < mutualUid) {
                "${currentUid}_$mutualUid"
            } else {
                "${mutualUid}_$currentUid"
            }

            result.add(
                RealChatThreadUi(
                    chatId = deterministicChatId,
                    peerUid = mutualUid,
                    name = displayName,
                    lastMessage = "Tap to message",
                    avatarUrl = peer.avatarUrl,
                    timeLabel = "",
                    sortTimestamp = 0L,
                    unreadCount = 0,
                    bucket = "Primary"
                )
            )
        }

        result.sortByDescending { it.sortTimestamp }
        result
    }

    val requestsCount = remember(threadsList) {
        threadsList.count { it.bucket.equals("Requests", ignoreCase = true) }
    }

    val activeTabName = tabs[selectedTabIndex]
    val filteredThreads = remember(threadsList, searchQuery, activeTabName) {
        threadsList.filter { thread ->
            val matchesTab = if (activeTabName == "Inbox") {
                !thread.bucket.equals("Archive", ignoreCase = true) &&
                    !thread.bucket.equals("Spam", ignoreCase = true)
            } else {
                thread.bucket.equals(activeTabName, ignoreCase = true)
            }
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val matchesQuery = q.isEmpty() ||
                thread.name.lowercase(Locale.ROOT).contains(q) ||
                thread.lastMessage.lowercase(Locale.ROOT).contains(q)
            matchesTab && matchesQuery
        }
    }

    val cosmicBgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A0D2E),
                Color(0xFF281245),
                VoidBlack,
                Color(0xFF120921)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cosmicBgBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(key = "chats_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 16.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Pivo Chats",
                            color = TextPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFDE047), Color(0xFFEAB308), Color(0xFFCA8A04))
                                )
                            )
                            .border(1.5.dp, Color(0xFFFEF08A).copy(alpha = 0.7f), CircleShape)
                            .clickable { onOpenCoins() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S",
                            color = Color(0xFF422006),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Search Bar
            item(key = "search_bar", contentType = "search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search chats",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF231938).copy(alpha = 0.85f),
                        unfocusedContainerColor = Color(0xFF231938).copy(alpha = 0.75f),
                        focusedBorderColor = PivoViolet.copy(alpha = 0.65f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PivoViolet
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp)
                )
            }

            // Notes Row (Only Your Note + Mutual Followers' Active Notes)
            item(key = "notes_row", contentType = "notes") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(notesList, key = { _, n -> n.userId }) { _, note ->
                        val hasSong = note.songPreviewUrl.startsWith("http")
                        val isCurrentlyPlaying = playingNoteUserId == note.userId

                        NoteBubbleCard(
                            note = note,
                            hasSong = hasSong,
                            isPlayingSong = isCurrentlyPlaying,
                            onClick = {
                                if (note.isOwnSlot) {
                                    myNoteDraft = if (note.noteText == "Share a note...") "" else note.noteText
                                    mySongTitleDraft = note.songTitle
                                    mySongUrlDraft = note.songPreviewUrl
                                    showNoteDialog = true
                                } else if (hasSong) {
                                    // Play/Stop song ONLY when mutual follower attached a song
                                    try {
                                        if (isCurrentlyPlaying) {
                                            if (mediaPlayer.isPlaying) mediaPlayer.stop()
                                            playingNoteUserId = null
                                        } else {
                                            mediaPlayer.reset()
                                            mediaPlayer.setAudioAttributes(
                                                AudioAttributes.Builder()
                                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                    .build()
                                            )
                                            mediaPlayer.setDataSource(note.songPreviewUrl)
                                            mediaPlayer.setOnPreparedListener { mp ->
                                                mp.start()
                                                playingNoteUserId = note.userId
                                            }
                                            mediaPlayer.setOnCompletionListener {
                                                playingNoteUserId = null
                                            }
                                            mediaPlayer.prepareAsync()
                                        }
                                    } catch (_: Exception) {
                                        playingNoteUserId = null
                                        Toast.makeText(context, "Unable to play song", Toast.LENGTH_SHORT).show()
                                    }
                                } else if (note.noteText.isNotBlank()) {
                                    Toast.makeText(context, "${note.titleLabel}: ${note.noteText}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }

            // Filter Chips Row
            item(key = "filter_tabs", contentType = "tabs") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tabs) { index, tabTitle ->
                        val selected = selectedTabIndex == index
                        val displayLabel = if (tabTitle == "Requests" && requestsCount > 0) {
                            "Requests $requestsCount"
                        } else {
                            tabTitle
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF7C3AED), Color(0xFF9333EA), Color(0xFFC026D3))
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF241A38), Color(0xFF241A38))
                                        )
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color(0xFFE879F9).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { selectedTabIndex = index }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLabel,
                                color = if (selected) Color.White else TextSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Chat Threads List (Zero dummy entries)
            if (filteredThreads.isEmpty()) {
                item(key = "empty_chats", contentType = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A122C).copy(alpha = 0.85f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (activeTabName == "Primary") {
                                "No chats yet. Follow-back friends or start a conversation to see them here."
                            } else {
                                "No chats in $activeTabName"
                            },
                            color = TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = filteredThreads,
                    key = { it.chatId },
                    contentType = { "chat_item" }
                ) { thread ->
                    ChatThreadCard(
                        thread = thread,
                        onClick = {
                            onOpenChatThread(thread.chatId, thread.peerUid, thread.name)
                        }
                    )
                }
            }
        }

        // Dialog to post or clear your real note & optional song
        if (showNoteDialog) {
            AlertDialog(
                onDismissRequest = { showNoteDialog = false },
                containerColor = CosmicSurface,
                title = {
                    Text(
                        text = "Your Note",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = myNoteDraft,
                            onValueChange = { if (it.length <= 60) myNoteDraft = it },
                            placeholder = { Text("What's on your mind?", color = TextSecondary, fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mySongTitleDraft,
                            onValueChange = { mySongTitleDraft = it },
                            placeholder = { Text("Song name (optional)", color = TextSecondary, fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mySongUrlDraft,
                            onValueChange = { mySongUrlDraft = it },
                            placeholder = { Text("Song audio URL (optional)", color = TextSecondary, fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (currentUid.isBlank()) return@Button
                            val cleanNote = myNoteDraft.trim()
                            val cleanSongTitle = mySongTitleDraft.trim()
                            val cleanSongUrl = mySongUrlDraft.trim()
                            scope.launch {
                                try {
                                    if (cleanNote.isBlank() && cleanSongTitle.isBlank() && cleanSongUrl.isBlank()) {
                                        firestore.collection("pivo_notes").document(currentUid).delete().await()
                                        Toast.makeText(context, "Note cleared", Toast.LENGTH_SHORT).show()
                                    } else {
                                        firestore.collection("pivo_notes").document(currentUid)
                                            .set(
                                                mapOf(
                                                    "userId" to currentUid,
                                                    "username" to (currentUser?.username ?: "user"),
                                                    "text" to cleanNote,
                                                    "songTitle" to cleanSongTitle,
                                                    "songPreviewUrl" to cleanSongUrl,
                                                    "createdAt" to System.currentTimeMillis()
                                                ),
                                                SetOptions.merge()
                                            ).await()
                                        Toast.makeText(context, "Note updated!", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, e.message ?: "Failed to save note", Toast.LENGTH_SHORT).show()
                                }
                            }
                            showNoteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text("Share", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNoteDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun NoteBubbleCard(
    note: RealChatNoteUi,
    hasSong: Boolean,
    isPlayingSong: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val initial = note.titleLabel.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

    val subtitleDisplay = when {
        note.songTitle.isNotBlank() && note.noteText.isNotBlank() -> "${note.noteText} • ♫ ${note.songTitle}"
        note.songTitle.isNotBlank() -> "♫ ${note.songTitle}"
        else -> note.noteText
    }

    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF352157).copy(alpha = 0.82f),
                        Color(0xFF1F1336).copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = if (isPlayingSong) 1.5.dp else 1.dp,
                color = if (isPlayingSong) Color(0xFFEC4899) else Color(0xFFA855F7).copy(alpha = 0.30f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = note.titleLabel,
            color = TextSecondary,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color(0xFFC084FC).copy(alpha = 0.65f), CircleShape)
                    .background(Color(0xFF2D1E4A)),
                contentAlignment = Alignment.Center
            ) {
                if (note.avatarUrl.startsWith("http") || note.avatarUrl.startsWith("data:image")) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(note.avatarUrl)
                            .crossfade(false)
                            .build(),
                        contentDescription = note.titleLabel,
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

            if (note.isOwnSlot) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(PivoViolet)
                        .border(1.dp, Color(0xFF1F1336), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add note",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else if (hasSong) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isPlayingSong) Color(0xFFEC4899) else Color(0xFF7C3AED))
                        .border(1.dp, Color(0xFF1F1336), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlayingSong) Icons.Default.Stop else Icons.Default.MusicNote,
                        contentDescription = "Play song",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        Text(
            text = note.titleLabel,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        if (subtitleDisplay.isNotBlank()) {
            Text(
                text = subtitleDisplay,
                color = if (hasSong) Color(0xFFE879F9) else TextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ChatThreadCard(
    thread: RealChatThreadUi,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val initial = thread.name.take(1).uppercase(Locale.ROOT).ifBlank { "P" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF24183B).copy(alpha = 0.88f),
                        Color(0xFF1A112C).copy(alpha = 0.88f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color(0xFF9333EA).copy(alpha = 0.22f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFF332252)),
            contentAlignment = Alignment.Center
        ) {
            if (thread.avatarUrl.startsWith("http") || thread.avatarUrl.startsWith("data:image")) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(thread.avatarUrl)
                        .crossfade(false)
                        .build(),
                    contentDescription = thread.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initial,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = thread.name,
                color = TextPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (thread.lastMessage.isNotBlank()) {
                Text(
                    text = thread.lastMessage,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (thread.timeLabel.isNotBlank()) {
                Text(
                    text = thread.timeLabel,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (thread.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.unreadCount.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Quick camera",
                    tint = Color(0xFFB8B0CC),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatCompactAgo(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "now"
        mins < 60 -> "${mins}m"
        hours < 24 -> "${hours}h"
        else -> "${days}d"
    }
}
