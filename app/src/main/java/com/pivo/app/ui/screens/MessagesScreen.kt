package com.pivo.app.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import kotlinx.coroutines.flow.catch

@Composable
fun MessagesScreen(
    repository: PivoRepository,
    onOpenChat: (String) -> Unit = {}
) {
    MessageScreen(
        repository = repository,
        onOpenChat = onOpenChat
    )
}

@Composable
fun MessageScreen(
    repository: PivoRepository,
    onOpenChat: (String) -> Unit = {}
) {
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val chatsFlow = remember { repository.getUserChatsFlow().catch { emit(ArrayList()) } }
    val rawChats: ArrayList<HashMap<String, Any>> by chatsFlow.collectAsState(initial = ArrayList())

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    // करंट यूज़र को छोड़कर बाकी सभी दोस्त
    val otherUsers = remember(allUsers, currentUid) {
        allUsers.filter { it.uid != currentUid && it.uid.isNotBlank() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Messages",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            // दोस्तों से सीधी चैट खोलने के लिए ऊपर की लिस्ट
            if (otherUsers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(otherUsers, key = { it.uid }) { friend ->
                        val uname = friend.username.ifBlank { friend.uid.take(6) }
                        val letter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
                        // दोनों यूज़र्स की UID से एक तय chatId बनाना ताकि पुरानी या नई चैट सीधा खुले
                        val generatedChatId = listOf(currentUid, friend.uid).sorted().joinToString("_")

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .clickable { onOpenChat(generatedChatId) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet.copy(alpha = 0.25f))
                                    .border(1.5.dp, PivoViolet, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = friend.fullName.ifBlank { uname },
                                color = TextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (rawChats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (otherUsers.isEmpty()) "No conversations yet." else "Tap a friend above to open chat.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rawChats, key = { it["chatId"]?.toString() ?: it.hashCode().toString() }) { chatMap ->
                        val chatId = chatMap["chatId"]?.toString().orEmpty()
                        val participants = chatMap["participants"] as? List<*>
                        val peerUid = participants
                            ?.mapNotNull { it as? String }
                            ?.firstOrNull { it != currentUid }
                            .orEmpty()

                        val peerUser = allUsers.find { it.uid == peerUid }
                        val uname = peerUser?.username?.ifBlank { peerUid.take(8) } ?: peerUid.take(8).ifBlank { "pivo_user" }
                        val fname = peerUser?.fullName?.ifBlank { uname } ?: uname
                        val badgeLetter = uname.take(1).uppercase(Locale.ROOT).ifBlank { "P" }
                        val verified = peerUser?.isVerified == true
                        val lastMessage = chatMap["lastMessage"]?.toString()
                            ?: chatMap["lastMsg"]?.toString()
                            ?: "Tap to view messages"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CosmicSurface)
                                .border(1.dp, DividerSoft, RoundedCornerShape(14.dp))
                                .clickable {
                                    if (chatId.isNotEmpty()) {
                                        onOpenChat(chatId)
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PivoViolet.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = badgeLetter,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = fname,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (verified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verified",
                                            tint = PivoViolet,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "@$uname",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = lastMessage,
                                    color = TextSecondary,
                                    fontSize = 13.sp,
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
