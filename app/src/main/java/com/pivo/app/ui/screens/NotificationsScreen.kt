package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pivo.app.data.remote.PivoMediaEngine
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class PivoNotificationType(val wireValue: String, val filterLabel: String) {
    FOLLOW("follow", "Follows"),
    REEL_UPLOAD("reel_upload", "Reels"),
    LIKE("like", "Likes"),
    COMMENT("comment", "Comments"),
    STORY_SHARE("story_share", "Stories"),
    VERIFICATION("verification", "Verified"),
    APP_UPDATE("app_update", "Updates");

    companion object {
        fun fromWire(raw: String): PivoNotificationType {
            return entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: LIKE
        }
    }
}

data class PivoNotificationItem(
    val id: String,
    val recipientId: String,
    val actorId: String,
    val actorUsername: String,
    val actorAvatarUrl: String,
    val type: PivoNotificationType,
    val title: String,
    val message: String,
    val targetId: String,
    val targetMediaUrl: String,
    val isRead: Boolean,
    val createdAt: Long
)

private val NeonPurple = Color(0xFFA855F7)
private val NeonPink = Color(0xFFEC4899)
private val CardDark = Color(0xFF130B22)

private fun formatRelativeTime(createdAt: Long): String {
    val diffSec = ((System.currentTimeMillis() - createdAt).coerceAtLeast(0L)) / 1000L
    return when {
        diffSec < 60L -> "Just now"
        diffSec < 3600L -> "${diffSec / 60L}m"
        diffSec < 86_400L -> "${diffSec / 3600L}h"
        diffSec < 604_800L -> "${diffSec / 86_400L}d"
        else -> "${diffSec / 604_800L}w"
    }
}

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit,
    onOpenUserProfileById: (String) -> Unit = {},
    onOpenReel: (String) -> Unit = {},
    onOpenStory: (String) -> Unit = {},
    onOpenAppUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val items = remember { mutableStateListOf<PivoNotificationItem>() }
    val deletingIds = remember { mutableStateListOf<String>() }
    var isLoading by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf<PivoNotificationType?>(null) }

    DisposableEffect(currentUid) {
        if (currentUid.isBlank()) {
            isLoading = false
            onDispose {}
        } else {
            val reg = firestore.collection("pivo_notifications")
                .whereEqualTo("recipientId", currentUid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .addSnapshotListener { snap, err ->
                    isLoading = false
                    if (err != null || snap == null) return@addSnapshotListener
                    val parsed = snap.documents.map { doc ->
                        val typeStr = doc.getString("type").orEmpty()
                        PivoNotificationItem(
                            id = doc.id,
                            recipientId = doc.getString("recipientId").orEmpty(),
                            actorId = doc.getString("actorId").orEmpty(),
                            actorUsername = doc.getString("actorUsername").orEmpty().ifBlank { "pivo" },
                            actorAvatarUrl = doc.getString("actorAvatarUrl").orEmpty(),
                            type = PivoNotificationType.fromWire(typeStr),
                            title = doc.getString("title").orEmpty(),
                            message = doc.getString("message").orEmpty(),
                            targetId = doc.getString("targetId").orEmpty(),
                            targetMediaUrl = doc.getString("targetMediaUrl").orEmpty(),
                            isRead = doc.getBoolean("isRead") ?: false,
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    }
                    items.clear()
                    items.addAll(parsed)
                }
            onDispose { reg.remove() }
        }
    }

    val filteredItems = remember(items.size, selectedFilter) {
        val filter = selectedFilter
        if (filter == null) items.toList() else items.filter { it.type == filter }
    }

    val unreadCount = items.count { !it.isRead }

    fun markAsRead(item: PivoNotificationItem) {
        if (item.isRead || item.id.isBlank()) return
        firestore.collection("pivo_notifications")
            .document(item.id)
            .update("isRead", true)
    }

    fun markAllAsRead() {
        val unread = items.filter { !it.isRead }
        if (unread.isEmpty()) return
        val batch = firestore.batch()
        unread.forEach { n ->
            batch.update(firestore.collection("pivo_notifications").document(n.id), "isRead", true)
        }
        batch.commit().addOnSuccessListener {
            Toast.makeText(context, "All notifications marked as read", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteNotification(item: PivoNotificationItem) {
        if (item.id.isBlank() || deletingIds.contains(item.id)) return
        deletingIds.add(item.id)
        scope.launch {
            delay(190)
            firestore.collection("pivo_notifications")
                .document(item.id)
                .delete()
                .addOnFailureListener {
                    deletingIds.remove(item.id)
                    Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show()
                }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F0E38), VoidBlack)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .pivoPressBounce(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Notifications",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (unreadCount > 0) "$unreadCount unread updates" else "All caught up",
                            color = if (unreadCount > 0) NeonPink else TextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }

                if (unreadCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NeonPurple.copy(alpha = 0.22f))
                            .border(1.dp, NeonPink.copy(alpha = 0.45f), CircleShape)
                            .pivoPressBounce { markAllAsRead() }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = Color(0xFFF5D0FE),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Read all",
                            color = Color(0xFFF5D0FE),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val active = selectedFilter == null
                    FilterChipPill(
                        label = "All",
                        selected = active,
                        onClick = { selectedFilter = null }
                    )
                }
                items(PivoNotificationType.entries) { type ->
                    FilterChipPill(
                        label = type.filterLabel,
                        selected = selectedFilter == type,
                        onClick = {
                            selectedFilter = if (selectedFilter == type) null else type
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            AnimatedContent(
                targetState = Triple(isLoading, filteredItems.isEmpty(), selectedFilter),
                transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(140)) },
                label = "notifications_body_state",
                modifier = Modifier.fillMaxSize()
            ) { (loading, isEmpty, _) ->
                when {
                    loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = NeonPurple, strokeWidth = 2.5.dp)
                        }
                    }

                    isEmpty -> {
                        EmptyNotificationsState(
                            hasFilter = selectedFilter != null,
                            onResetFilter = { selectedFilter = null }
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                PivoMessageBubbleMotion(
                                    visible = !deletingIds.contains(item.id),
                                    isOutgoing = false
                                ) {
                                    NotificationRowCard(
                                        item = item,
                                        onClick = {
                                            markAsRead(item)
                                            when (item.type) {
                                                PivoNotificationType.FOLLOW -> {
                                                    if (item.actorId.isNotBlank()) onOpenUserProfileById(item.actorId)
                                                }
                                                PivoNotificationType.REEL_UPLOAD,
                                                PivoNotificationType.LIKE,
                                                PivoNotificationType.COMMENT -> {
                                                    if (item.targetId.isNotBlank()) onOpenReel(item.targetId)
                                                }
                                                PivoNotificationType.STORY_SHARE -> {
                                                    if (item.targetId.isNotBlank()) onOpenStory(item.targetId)
                                                }
                                                PivoNotificationType.VERIFICATION -> {
                                                    if (item.actorId.isNotBlank()) onOpenUserProfileById(item.actorId)
                                                }
                                                PivoNotificationType.APP_UPDATE -> {
                                                    onOpenAppUpdate()
                                                }
                                            }
                                        },
                                        onDelete = { deleteNotification(item) }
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

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(NeonPurple, NeonPink))
                else Brush.horizontalGradient(listOf(Color(0xFF1A102B), Color(0xFF1A102B)))
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                shape = CircleShape
            )
            .pivoPressBounce(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun NotificationRowCard(
    item: PivoNotificationItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val (badgeIcon, badgeTint, actionText) = notificationMeta(item)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (!item.isRead) {
                    Brush.horizontalGradient(
                        listOf(NeonPurple.copy(alpha = 0.18f), CardDark)
                    )
                } else {
                    Brush.horizontalGradient(listOf(CardDark, CardDark))
                }
            )
            .border(
                width = 1.dp,
                color = if (!item.isRead) NeonPink.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .pivoPressBounce(pressedScale = 0.98f, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avatar + Type Badge
        Box(modifier = Modifier.size(48.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF271544))
                    .border(1.5.dp, badgeTint.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (item.actorAvatarUrl.startsWith("http") || item.actorAvatarUrl.startsWith("data:image")) {
                    SubcomposeAsyncImage(
                        model = PivoMediaEngine.optimizeUrl(item.actorAvatarUrl, isVideo = false),
                        imageLoader = PivoMediaEngine.getFastImageLoader(context),
                        contentDescription = item.actorUsername,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = item.actorUsername.take(1).uppercase(Locale.ROOT).ifBlank { "P" },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(VoidBlack)
                    .border(1.dp, badgeTint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        // Text Body
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = buildAnnotatedString {
                    if (item.type == PivoNotificationType.APP_UPDATE || item.type == PivoNotificationType.VERIFICATION) {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append(item.title.ifBlank { "PIVO Notice" })
                        }
                        append(" ")
                        withStyle(SpanStyle(color = TextSecondary)) {
                            append(item.message.ifBlank { actionText })
                        }
                    } else {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append("@${item.actorUsername}")
                        }
                        append(" ")
                        withStyle(SpanStyle(color = Color(0xFFE2E8F0))) {
                            append(item.message.ifBlank { actionText })
                        }
                    }
                },
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!item.isRead) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(NeonPink)
                    )
                }
                Text(
                    text = formatRelativeTime(item.createdAt),
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Optional Media Thumbnail
        if (item.targetMediaUrl.startsWith("http") || item.targetMediaUrl.startsWith("data:image")) {
            SubcomposeAsyncImage(
                model = PivoMediaEngine.optimizeUrl(item.targetMediaUrl, isVideo = false),
                imageLoader = PivoMediaEngine.getFastImageLoader(context),
                contentDescription = "Preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            )
        }

        Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Delete notification",
            tint = TextSecondary,
            modifier = Modifier
                .size(20.dp)
                .clickable(onClick = onDelete)
        )
    }
}

private data class NotificationMeta(
    val icon: ImageVector,
    val tint: Color,
    val defaultAction: String
)

private fun notificationMeta(item: PivoNotificationItem): NotificationMeta {
    return when (item.type) {
        PivoNotificationType.FOLLOW -> NotificationMeta(Icons.Default.PersonAdd, Color(0xFF38BDF8), "started following you.")
        PivoNotificationType.REEL_UPLOAD -> NotificationMeta(Icons.Default.Movie, NeonPurple, "uploaded a new reel.")
        PivoNotificationType.LIKE -> NotificationMeta(Icons.Default.Favorite, NeonPink, "liked your reel.")
        PivoNotificationType.COMMENT -> NotificationMeta(Icons.AutoMirrored.Filled.Chat, Color(0xFFFBBF24), "commented on your reel.")
        PivoNotificationType.STORY_SHARE -> NotificationMeta(Icons.Default.AutoAwesome, Color(0xFF34D399), "shared your reel to their story.")
        PivoNotificationType.VERIFICATION -> NotificationMeta(Icons.Default.Verified, Color(0xFF60A5FA), "Your account verification status updated.")
        PivoNotificationType.APP_UPDATE -> NotificationMeta(Icons.Default.SystemUpdate, Color(0xFFF472B6), "A new PIVO update is available.")
    }
}

@Composable
private fun EmptyNotificationsState(
    hasFilter: Boolean,
    onResetFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(NeonPurple.copy(alpha = 0.16f))
                .border(1.dp, NeonPink.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsNone,
                contentDescription = null,
                tint = NeonPink,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (hasFilter) "Is filter mein koi notification nahi" else "Abhi koi notification nahi hai",
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Follows, reel likes, comments, story shares, verification aur app updates yahin dikhenge.",
            color = TextSecondary,
            fontSize = 12.5.sp
        )
        if (hasFilter) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NeonPurple.copy(alpha = 0.25f))
                    .pivoPressBounce(onClick = onResetFilter)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Show All", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
