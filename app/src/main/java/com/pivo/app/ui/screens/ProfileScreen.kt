package com.pivo.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.ByteArrayOutputStream
import java.util.ArrayList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private val TwitterBlueTick = Color(0xFF1D9BF0)
private val ADMIN_HANDLES = setOf("rahul", "pivo")

private data class ProfileMediaItem(
    val id: String,
    val collection: String,
    val isReel: Boolean,
    val titleOrCaption: String,
    val mediaUrl: String,
    val reelTarget: String = "",
    val viewsCount: Long = 0L
)

private data class SavedHighlightItem(
    val id: String,
    val title: String,
    val coverUrl: String
)

private data class AccountSessionEntry(
    val uid: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String,
    val isVerified: Boolean
)

private val CANDIDATE_MEDIA_COLLECTIONS = listOf(
    "posts",
    "reels",
    "pivo_posts",
    "pivo_reels",
    "feed",
    "media"
)

private fun isCurrentUserAdmin(user: PivoUser?, authUid: String): Boolean {
    val cleanHandle = user?.username
        ?.trim()
        ?.removePrefix("@")
        ?.lowercase()
        .orEmpty()
    if (cleanHandle in ADMIN_HANDLES) return true

    val cleanName = user?.fullName
        ?.trim()
        ?.lowercase()
        .orEmpty()
    return cleanName in ADMIN_HANDLES && authUid.isNotBlank()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    repository: PivoRepository,
    onOpenSettings: () -> Unit = {},
    onOpenReel: (String) -> Unit = {},
    onAddAccount: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    onSwitchAccount: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val authUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val userFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val user: PivoUser? by userFlow.collectAsState(initial = null)
    val resolvedUid = remember(authUid, user) {
        authUid.ifBlank { user?.uid.orEmpty() }
    }
    val currentUsername = remember(user) {
        user?.username?.trim().orEmpty()
    }
    val isAdminUser = remember(user, authUid) {
        isCurrentUserAdmin(user, authUid)
    }

    val allUsersFlow = remember { repository.getAllUsersFlow().catch { emit(ArrayList()) } }
    val allUsers: ArrayList<PivoUser> by allUsersFlow.collectAsState(initial = ArrayList())

    var isEditing by remember { mutableStateOf(false) }
    var fullNameInput by remember { mutableStateOf("") }
    var bioInput by remember { mutableStateOf("") }
    var websiteInput by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var isUpdatingDp by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    var showAdminBlueTickPanel by remember { mutableStateOf(false) }
    var adminSearchQuery by remember { mutableStateOf("") }
    var adminOnlyVerifiedFilter by remember { mutableStateOf(false) }
    var updatingBlueTickUid by remember { mutableStateOf<String?>(null) }

    var localDpBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var firestoreAvatarUrl by remember { mutableStateOf("") }

    var selectedTab by remember { mutableIntStateOf(0) }
    var mediaVersion by remember { mutableIntStateOf(0) }

    val mediaByCollection = remember { mutableStateMapOf<String, List<ProfileMediaItem>>() }
    var savedItems by remember { mutableStateOf<List<ProfileMediaItem>>(emptyList()) }
    var permanentHighlights by remember { mutableStateOf<List<SavedHighlightItem>>(emptyList()) }

    var loggedInAccounts by remember { mutableStateOf<List<AccountSessionEntry>>(emptyList()) }
    var showAccountSwitcherDialog by remember { mutableStateOf(false) }

    var activeListTitle by remember { mutableStateOf<String?>(null) }
    var activeUidList by remember { mutableStateOf<List<String>>(emptyList()) }
    var inspectedMedia by remember { mutableStateOf<ProfileMediaItem?>(null) }
    var inspectedHighlight by remember { mutableStateOf<SavedHighlightItem?>(null) }

    LaunchedEffect(user, isAdminUser) {
        if (!isEditing) {
            fullNameInput = user?.fullName.orEmpty()
            bioInput = user?.bio.orEmpty()
            websiteInput = user?.website.orEmpty()
        }
        if (!isAdminUser) {
            showAdminBlueTickPanel = false
        }
        if (!user?.avatarUrl.isNullOrBlank()) {
            firestoreAvatarUrl = user?.avatarUrl.orEmpty()
        }
        if (resolvedUid.isNotBlank()) {
            val currentEntry = AccountSessionEntry(
                uid = resolvedUid,
                username = user?.username?.ifBlank { "rahul" } ?: "rahul",
                fullName = user?.fullName?.ifBlank { user?.username ?: "rahul" } ?: "rahul",
                avatarUrl = firestoreAvatarUrl.ifBlank { user?.avatarUrl.orEmpty() },
                isVerified = user?.isVerified == true
            )
            val updatedList = (listOf(currentEntry) + loggedInAccounts.filter { it.uid != resolvedUid })
                .distinctBy { it.uid }
            loggedInAccounts = updatedList
            saveAccountsToPrefs(context, updatedList)
        }
    }

    LaunchedEffect(Unit) {
        val savedAccounts = loadAccountsFromPrefs(context)
        if (savedAccounts.isNotEmpty()) {
            loggedInAccounts = (loggedInAccounts + savedAccounts).distinctBy { it.uid }
        }
    }

    DisposableEffect(resolvedUid, currentUsername, refreshNonce) {
        if (resolvedUid.isBlank() && currentUsername.isBlank()) {
            mediaByCollection.clear()
            mediaVersion++
            savedItems = emptyList()
            permanentHighlights = emptyList()
            return@DisposableEffect onDispose {}
        }

        val listeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()

        if (resolvedUid.isNotBlank()) {
            listeners += firestore.collection("users").document(resolvedUid)
                .addSnapshotListener { snap, _ ->
                    if (snap != null && snap.exists()) {
                        val av = firstNonBlank(snap.get("avatarUrl"), snap.get("photoUrl"), snap.get("avatar"))
                        if (av.isNotBlank()) {
                            firestoreAvatarUrl = av
                        }
                    }
                }

            listeners += firestore.collection("users").document(resolvedUid)
                .collection("saved")
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    savedItems = snap.documents.map { doc ->
                        val data = doc.data.orEmpty()
                        val isReelFlag = (data["isReel"] as? Boolean) == true ||
                            data["type"]?.toString()?.equals("reel", ignoreCase = true) == true ||
                            firstNonBlank(data["videoUrl"], data["video"]).isNotBlank()
                        parseMediaDoc(
                            doc = doc,
                            defaultCollection = if (isReelFlag) "reels" else "posts",
                            forceReel = isReelFlag
                        )
                    }
                }

            listeners += firestore.collection("users").document(resolvedUid)
                .collection("highlights")
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    permanentHighlights = snap.documents.map { doc ->
                        val data = doc.data.orEmpty()
                        SavedHighlightItem(
                            id = doc.id,
                            title = firstNonBlank(data["title"], data["name"]).ifBlank { "Highlight" },
                            coverUrl = firstNonBlank(data["coverUrl"], data["mediaUrl"], data["imageUrl"])
                        )
                    }
                }
        }

        for (colName in CANDIDATE_MEDIA_COLLECTIONS) {
            val defaultIsReel = colName.contains("reel", ignoreCase = true)
            listeners += firestore.collection(colName)
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    val matched = snap.documents
                        .filter { doc -> docMatchesCurrentUser(doc, resolvedUid, currentUsername) }
                        .map { doc ->
                            parseMediaDoc(
                                doc = doc,
                                defaultCollection = colName,
                                forceReel = defaultIsReel
                            )
                        }
                    mediaByCollection[colName] = matched
                    mediaVersion++
                }
        }

        onDispose {
            listeners.forEach { it.remove() }
        }
    }

    fun triggerPullToRefresh() {
        if (isRefreshing) return
        isRefreshing = true
        scope.launch {
            try {
                refreshNonce++
                if (resolvedUid.isNotBlank()) {
                    val userSnap = firestore.collection("users").document(resolvedUid).get().await()
                    if (userSnap.exists()) {
                        val av = firstNonBlank(userSnap.get("avatarUrl"), userSnap.get("photoUrl"), userSnap.get("avatar"))
                        if (av.isNotBlank()) {
                            firestoreAvatarUrl = av
                        }
                    }
                }
                delay(450)
            } catch (_: Exception) {
            } finally {
                isRefreshing = false
            }
        }
    }

    fun switchToAccount(target: AccountSessionEntry) {
        showAccountSwitcherDialog = false
        if (target.uid == resolvedUid) {
            Toast.makeText(context, "Already on @${target.username}", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(context, "Switching to @${target.username}...", Toast.LENGTH_SHORT).show()
        onSwitchAccount(target.uid)
    }

    fun toggleUserBlueTick(targetUser: PivoUser, enabled: Boolean) {
        if (!isAdminUser) {
            Toast.makeText(context, "Only @rahul and @pivo have admin access", Toast.LENGTH_SHORT).show()
            return
        }
        if (targetUser.uid.isBlank()) return
        updatingBlueTickUid = targetUser.uid
        scope.launch {
            try {
                val payload = mapOf(
                    "isVerified" to enabled,
                    "verified" to enabled,
                    "blueTick" to enabled
                )
                firestore.collection("users").document(targetUser.uid)
                    .set(payload, SetOptions.merge())
                    .await()
                firestore.collection("pivo_users").document(targetUser.uid)
                    .set(payload, SetOptions.merge())
                    .await()

                Toast.makeText(
                    context,
                    if (enabled) "Blue tick granted to @${targetUser.username}" else "Blue tick removed from @${targetUser.username}",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Failed to update blue tick", Toast.LENGTH_SHORT).show()
            } finally {
                updatingBlueTickUid = null
            }
        }
    }

    val allUserMedia: List<ProfileMediaItem> = remember(mediaVersion) {
        val flatList = ArrayList<ProfileMediaItem>()
        for (entry in mediaByCollection.values) {
            flatList.addAll(entry)
        }
        flatList.distinctBy { item -> item.id }
    }

    val userReels: List<ProfileMediaItem> = remember(allUserMedia) {
        allUserMedia.filter { item -> item.isReel }
    }

    fun handleMediaTileClick(item: ProfileMediaItem) {
        inspectedMedia = item
        val target = item.reelTarget.ifBlank { item.id }
        if (target.isNotBlank()) {
            onOpenReel(target)
        }
    }

    fun saveAndSyncDp(bmp: Bitmap, dataUri: String) {
        localDpBitmap = bmp
        firestoreAvatarUrl = dataUri
        if (resolvedUid.isBlank()) {
            isUpdatingDp = false
            return
        }
        isUpdatingDp = true
        scope.launch {
            try {
                firestore.collection("users").document(resolvedUid)
                    .set(
                        mapOf(
                            "avatarUrl" to dataUri,
                            "photoUrl" to dataUri
                        ),
                        SetOptions.merge()
                    )
                    .await()

                for (colName in CANDIDATE_MEDIA_COLLECTIONS) {
                    val snap = firestore.collection(colName).get().await()
                    for (doc in snap.documents) {
                        if (docMatchesCurrentUser(doc, resolvedUid, currentUsername)) {
                            doc.reference.update("authorAvatar", dataUri)
                        }
                    }
                }

                Toast.makeText(context, "DP updated across PIVO", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Failed to save DP", Toast.LENGTH_SHORT).show()
            } finally {
                isUpdatingDp = false
            }
        }
    }

    val dpPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isUpdatingDp = true
            scope.launch {
                val processed = withContext(Dispatchers.IO) {
                    processAvatarUri(context, uri)
                }
                if (processed != null) {
                    saveAndSyncDp(processed.first, processed.second)
                } else {
                    isUpdatingDp = false
                    Toast.makeText(context, "Could not read photo", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun deleteMediaItem(item: ProfileMediaItem) {
        inspectedMedia = null
        scope.launch {
            try {
                firestore.collection(item.collection).document(item.id).delete().await()
                if (resolvedUid.isNotBlank()) {
                    firestore.collection("users").document(resolvedUid)
                        .collection("saved").document(item.id).delete().await()
                }
                Toast.makeText(
                    context,
                    if (item.isReel) "Reel deleted" else "Post deleted",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Delete failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deletePermanentHighlight(highlight: SavedHighlightItem) {
        inspectedHighlight = null
        if (resolvedUid.isBlank()) return
        scope.launch {
            try {
                firestore.collection("users").document(resolvedUid)
                    .collection("highlights").document(highlight.id).delete().await()
                Toast.makeText(context, "Highlight removed", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Could not remove highlight", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val followersIds: List<String> = user?.followersList?.filter { it.isNotBlank() } ?: emptyList()
    val followingIds: List<String> = user?.followingList?.filter { it.isNotBlank() } ?: emptyList()
    val totalMediaCount: Int = allUserMedia.size
    val bioText: String = user?.bio?.trim().orEmpty()
    val effectiveAvatarUrl: String = firestoreAvatarUrl.ifBlank { user?.avatarUrl.orEmpty() }
    val coinsCount: Long = user?.coins ?: 0L

    val activeGridItems: List<ProfileMediaItem> = when (selectedTab) {
        0 -> allUserMedia
        1 -> userReels
        else -> savedItems
    }

    val verifiedUsersCount: Int = remember(allUsers) {
        allUsers.count { it.isVerified }
    }

    val filteredAdminUsers: List<PivoUser> = remember(allUsers, adminSearchQuery, adminOnlyVerifiedFilter) {
        val q = adminSearchQuery.trim().removePrefix("@").lowercase()
        allUsers.filter { u ->
            val matchesFilter = !adminOnlyVerifiedFilter || u.isVerified
            val matchesQuery = q.isEmpty() ||
                u.username.lowercase().contains(q) ||
                u.fullName.lowercase().contains(q) ||
                u.uid.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { triggerPullToRefresh() },
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1D1135),
                        Color(0xFF0E0A16),
                        VoidBlack
                    )
                )
            )
            .statusBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "profile_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showAccountSwitcherDialog = true }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = user?.username?.ifBlank { "rahul" } ?: "rahul",
                            color = TextPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        if (user?.isVerified == true) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = TwitterBlueTick,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF2E2010),
                                            Color(0xFF2B1842)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            GoldCoin.copy(alpha = 0.70f),
                                            Color(0xFFC084FC).copy(alpha = 0.55f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(onClick = onOpenSettings)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = GoldCoin,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "$coinsCount",
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                .clickable(onClick = onOpenSettings),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item(key = "profile_summary_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF3A2166),
                                    Color(0xFF1F1630),
                                    Color(0xFF140F1F)
                                )
                            )
                        )
                        .border(
                            width = 1.3.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFC084FC).copy(alpha = 0.80f),
                                    Color(0xFFEC4899).copy(alpha = 0.50f),
                                    PivoViolet.copy(alpha = 0.60f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clickable(enabled = !isUpdatingDp) {
                                    dpPickerLauncher.launch("image/*")
                                },
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(0xFF281D40))
                                    .border(
                                        width = 2.2.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFFD8B4FE), Color(0xFFEC4899))
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isUpdatingDp) {
                                    CircularProgressIndicator(
                                        color = Color(0xFFC084FC),
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    ProfileAvatarContent(
                                        imageUrl = effectiveAvatarUrl,
                                        overrideBitmap = localDpBitmap,
                                        fallbackLabel = user?.fullName?.ifBlank { user?.username } ?: "R",
                                        iconSize = 36.dp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF9333EA), Color(0xFFEC4899))
                                        )
                                    )
                                    .border(1.5.dp, Color(0xFF1F1630), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Change profile photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatBlock(
                                label = "All",
                                value = "$totalMediaCount",
                                onClick = {
                                    selectedTab = 0
                                    scope.launch {
                                        listState.animateScrollToItem(index = 3)
                                    }
                                }
                            )
                            StatBlock(
                                label = "Followers",
                                value = "${followersIds.size}",
                                onClick = {
                                    activeListTitle = "Followers (${followersIds.size})"
                                    activeUidList = followersIds
                                }
                            )
                            StatBlock(
                                label = "Following",
                                value = "${followingIds.size}",
                                onClick = {
                                    activeListTitle = "Following (${followingIds.size})"
                                    activeUidList = followingIds
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user?.fullName?.ifBlank { "rahul" } ?: "rahul",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        )
                        if (user?.isVerified == true) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = TwitterBlueTick,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (bioText.isEmpty()) "No bio added yet." else bioText,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    if (!user?.website.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = user?.website.orEmpty(),
                            color = Color(0xFFD8B4FE),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.09f))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                                .clickable { isEditing = !isEditing },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isEditing) "Cancel" else "Edit Profile",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF9333EA).copy(alpha = 0.45f),
                                            Color(0xFFEC4899).copy(alpha = 0.35f)
                                        )
                                    )
                                )
                                .border(1.dp, Color(0xFFD8B4FE).copy(alpha = 0.50f), RoundedCornerShape(12.dp))
                                .clickable { dpPickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Change DP",
                                    tint = Color(0xFFF3E8FF),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Change DP",
                                    color = Color(0xFFF3E8FF),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (isEditing) {
                item(key = "edit_profile_form") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CosmicSurface)
                            .border(1.dp, PivoViolet.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Edit Profile",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        OutlinedTextField(
                            value = fullNameInput,
                            onValueChange = { fullNameInput = it },
                            label = { Text("Full Name", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = bioInput,
                            onValueChange = { bioInput = it },
                            label = { Text("Bio", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = websiteInput,
                            onValueChange = { websiteInput = it },
                            label = { Text("Website / Link", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                isSaving = true
                                scope.launch {
                                    val result = repository.updateProfile(
                                        fullName = fullNameInput.trim(),
                                        bio = bioInput.trim(),
                                        website = websiteInput.trim(),
                                        isPrivate = user?.isPrivate == true
                                    )
                                    isSaving = false
                                    result.onSuccess {
                                        isEditing = false
                                        Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                                    }.onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.message ?: "Could not update profile",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            enabled = !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                        ) {
                            Text(
                                text = if (isSaving) "SAVING..." else "Save Profile",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isAdminUser) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF102542),
                                                Color(0xFF21163B)
                                            )
                                        )
                                    )
                                    .border(1.dp, TwitterBlueTick.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                    .clickable { showAdminBlueTickPanel = !showAdminBlueTickPanel }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(TwitterBlueTick.copy(alpha = 0.20f))
                                            .border(1.dp, TwitterBlueTick.copy(alpha = 0.55f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = "Admin Panel",
                                            tint = TwitterBlueTick,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Admin Control • Blue Tick",
                                                color = TextPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(TwitterBlueTick.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "$verifiedUsersCount/${allUsers.size}",
                                                    color = TwitterBlueTick,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Exclusive for @rahul & @pivo • Grant or revoke blue tick",
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Text(
                                    text = if (showAdminBlueTickPanel) "Hide" else "Open",
                                    color = TwitterBlueTick,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }

                            if (showAdminBlueTickPanel) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(VoidBlack.copy(alpha = 0.72f))
                                        .border(1.dp, TwitterBlueTick.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (!adminOnlyVerifiedFilter) TwitterBlueTick.copy(alpha = 0.25f)
                                                    else CosmicSurface
                                                )
                                                .border(
                                                    1.dp,
                                                    if (!adminOnlyVerifiedFilter) TwitterBlueTick else Color.White.copy(alpha = 0.14f),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable { adminOnlyVerifiedFilter = false }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "All Users (${allUsers.size})",
                                                color = if (!adminOnlyVerifiedFilter) TextPrimary else TextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (adminOnlyVerifiedFilter) TwitterBlueTick.copy(alpha = 0.25f)
                                                    else CosmicSurface
                                                )
                                                .border(
                                                    1.dp,
                                                    if (adminOnlyVerifiedFilter) TwitterBlueTick else Color.White.copy(alpha = 0.14f),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable { adminOnlyVerifiedFilter = true }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Blue Tick ($verifiedUsersCount)",
                                                color = if (adminOnlyVerifiedFilter) TwitterBlueTick else TextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = adminSearchQuery,
                                        onValueChange = { adminSearchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = "Search by @username, name or UID",
                                                color = TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Search",
                                                tint = TwitterBlueTick,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            if (adminSearchQuery.isNotBlank()) {
                                                IconButton(onClick = { adminSearchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Clear",
                                                        tint = TextSecondary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = TwitterBlueTick,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )

                                    if (filteredAdminUsers.isEmpty()) {
                                        Text(
                                            text = "No matching users found.",
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    } else {
                                        filteredAdminUsers.forEach { targetUser ->
                                            val hasBlueTick = targetUser.isVerified
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(CosmicSurface.copy(alpha = 0.85f))
                                                    .border(
                                                        1.dp,
                                                        if (hasBlueTick) TwitterBlueTick.copy(alpha = 0.45f)
                                                        else Color.White.copy(alpha = 0.08f),
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                            .background(PivoViolet.copy(alpha = 0.25f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        ProfileAvatarContent(
                                                            imageUrl = targetUser.avatarUrl,
                                                            fallbackLabel = targetUser.fullName.ifBlank { targetUser.username },
                                                            iconSize = 18.dp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = targetUser.fullName.ifBlank { targetUser.username },
                                                                color = TextPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            if (hasBlueTick) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = "Blue tick active",
                                                                    tint = TwitterBlueTick,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = "@${targetUser.username.ifBlank { targetUser.uid.take(8) }}",
                                                            color = if (hasBlueTick) TwitterBlueTick.copy(alpha = 0.9f) else TextSecondary,
                                                            fontSize = 11.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                if (updatingBlueTickUid == targetUser.uid) {
                                                    CircularProgressIndicator(
                                                        color = TwitterBlueTick,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    Switch(
                                                        checked = hasBlueTick,
                                                        onCheckedChange = { checked ->
                                                            toggleUserBlueTick(targetUser, checked)
                                                        },
                                                        colors = SwitchDefaults.colors(
                                                            checkedThumbColor = Color.White,
                                                            checkedTrackColor = TwitterBlueTick,
                                                            uncheckedThumbColor = TextSecondary,
                                                            uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
                                                        )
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

            if (permanentHighlights.isNotEmpty()) {
                item(key = "permanent_highlights_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Highlights",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(permanentHighlights, key = { it.id }) { hl ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(68.dp)
                                        .clickable { inspectedHighlight = hl }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(CosmicSurface)
                                            .border(1.5.dp, PivoViolet.copy(alpha = 0.7f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ProfileAvatarContent(
                                            imageUrl = hl.coverUrl,
                                            fallbackLabel = hl.title,
                                            iconSize = 24.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = hl.title,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "media_tabs_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1A1429))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileTabPill(
                        label = "All (${allUserMedia.size})",
                        selected = selectedTab == 0,
                        icon = Icons.Default.GridView,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )
                    ProfileTabPill(
                        label = "Reels (${userReels.size})",
                        selected = selectedTab == 1,
                        icon = Icons.Default.VideoLibrary,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                    ProfileTabPill(
                        label = "Saved (${savedItems.size})",
                        selected = selectedTab == 2,
                        icon = Icons.Default.Bookmark,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 2 }
                    )
                }
            }

            if (activeGridItems.isEmpty()) {
                item(key = "empty_media_grid") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1E1630),
                                        Color(0xFF140F1F)
                                    )
                                )
                            )
                            .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PivoViolet.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (selectedTab) {
                                    1 -> Icons.Default.VideoLibrary
                                    2 -> Icons.Default.Bookmark
                                    else -> Icons.Default.Add
                                },
                                contentDescription = null,
                                tint = Color(0xFFD8B4FE),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = when (selectedTab) {
                                1 -> "No reels yet"
                                2 -> "No saved items yet"
                                else -> "Nothing posted yet"
                            },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tap + in the bottom bar to upload a post or reel to PIVO.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val rows = activeGridItems.chunked(3)
                items(
                    items = rows,
                    key = { rowItems -> rowItems.joinToString("_") { it.id } }
                ) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            MediaGridTile(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = { handleMediaTileClick(item) }
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (showAccountSwitcherDialog) {
            AlertDialog(
                onDismissRequest = { showAccountSwitcherDialog = false },
                containerColor = CosmicSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Accounts",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { showAccountSwitcherDialog = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (loggedInAccounts.isNotEmpty()) {
                            loggedInAccounts.forEach { acc ->
                                val isCurrent = acc.uid == resolvedUid
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isCurrent) PivoViolet.copy(alpha = 0.22f)
                                            else VoidBlack.copy(alpha = 0.6f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isCurrent) PivoViolet.copy(alpha = 0.65f)
                                            else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { switchToAccount(acc) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(PivoViolet.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ProfileAvatarContent(
                                                imageUrl = acc.avatarUrl,
                                                fallbackLabel = acc.fullName.ifBlank { acc.username },
                                                iconSize = 20.dp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = acc.username,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (acc.isVerified) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Verified",
                                                        tint = TwitterBlueTick,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = acc.fullName,
                                                color = TextSecondary,
                                                fontSize = 11.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (isCurrent) "Active" else "Switch",
                                        color = if (isCurrent) Color(0xFFD8B4FE) else TextSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.07f))
                                .clickable {
                                    showAccountSwitcherDialog = false
                                    onAddAccount()
                                }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Add account",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Add account",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(PivoViolet.copy(alpha = 0.20f))
                                .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .clickable {
                                    showAccountSwitcherDialog = false
                                    onCreateAccount()
                                }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create new account",
                                tint = Color(0xFFD8B4FE),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Create new account",
                                color = Color(0xFFF3E8FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAccountSwitcherDialog = false }) {
                        Text("Close", color = PivoViolet, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (activeListTitle != null) {
            val matchedUsers = activeUidList.map { targetId ->
                allUsers.find { it.uid == targetId } ?: PivoUser(
                    uid = targetId,
                    username = targetId.take(8),
                    fullName = "PIVO User"
                )
            }

            AlertDialog(
                onDismissRequest = { activeListTitle = null },
                containerColor = CosmicSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeListTitle.orEmpty(),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { activeListTitle = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                text = {
                    if (matchedUsers.isEmpty()) {
                        Text(
                            text = "No users found.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.height(260.dp)
                        ) {
                            items(matchedUsers) { friend ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VoidBlack.copy(alpha = 0.6f))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(PivoViolet.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ProfileAvatarContent(
                                            imageUrl = friend.avatarUrl,
                                            fallbackLabel = friend.fullName.ifBlank { friend.username },
                                            iconSize = 20.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = friend.fullName.ifBlank { friend.username },
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            if (friend.isVerified) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Verified",
                                                    tint = TwitterBlueTick,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "@${friend.username.ifBlank { friend.uid.take(8) }}",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeListTitle = null }) {
                        Text("Close", color = PivoViolet, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        val currentMedia = inspectedMedia
        if (currentMedia != null) {
            Dialog(onDismissRequest = { inspectedMedia = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CosmicSurface)
                        .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentMedia.isReel) "Reel" else "Post",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        IconButton(
                            onClick = { inspectedMedia = null },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(VoidBlack)
                            .clickable {
                                val target = currentMedia.reelTarget.ifBlank { currentMedia.id }
                                inspectedMedia = null
                                onOpenReel(target)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = remember(currentMedia.mediaUrl) {
                            decodeBase64Bitmap(currentMedia.mediaUrl)
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = currentMedia.titleOrCaption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (currentMedia.mediaUrl.startsWith("http")) {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(currentMedia.mediaUrl)
                                    .crossfade(false)
                                    .build(),
                                contentDescription = currentMedia.titleOrCaption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = if (currentMedia.isReel) Icons.Default.PlayArrow else Icons.Default.GridView,
                                contentDescription = null,
                                tint = PivoViolet,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        if (currentMedia.isReel) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play reel",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    if (currentMedia.titleOrCaption.isNotBlank()) {
                        Text(
                            text = currentMedia.titleOrCaption,
                            color = TextPrimary,
                            fontSize = 13.5.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentMedia.isReel) {
                                "${currentMedia.viewsCount} views"
                            } else {
                                "${currentMedia.viewsCount} likes"
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        TextButton(onClick = { deleteMediaItem(currentMedia) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Delete",
                                color = Color(0xFFF87171),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        val currentHighlight = inspectedHighlight
        if (currentHighlight != null) {
            Dialog(onDismissRequest = { inspectedHighlight = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CosmicSurface)
                        .border(1.dp, PivoViolet.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentHighlight.title,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        IconButton(
                            onClick = { inspectedHighlight = null },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(VoidBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfileAvatarContent(
                            imageUrl = currentHighlight.coverUrl,
                            fallbackLabel = currentHighlight.title,
                            iconSize = 42.dp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Permanent Highlight",
                            color = Color(0xFFC084FC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { deletePermanentHighlight(currentHighlight) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove Highlight",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Remove",
                                color = Color(0xFFF87171),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfileNavGestureBox(
    modifier: Modifier = Modifier,
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.combinedClickable(
            onClick = onSingleTap,
            onDoubleClick = onDoubleTap,
            onLongClick = onLongPress
        ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun docMatchesCurrentUser(
    doc: DocumentSnapshot,
    uid: String,
    username: String
): Boolean {
    val data = doc.data.orEmpty()
    val idCandidates = listOf(
        data["authorId"],
        data["userId"],
        data["uid"],
        data["ownerId"],
        data["creatorId"],
        data["postedBy"],
        data["createdBy"]
    ).mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotBlank() } }

    if (uid.isNotBlank() && idCandidates.any { it == uid }) {
        return true
    }

    if (username.isNotBlank()) {
        val handleCandidates = listOf(
            data["username"],
            data["authorUsername"],
            data["userName"]
        ).mapNotNull { it?.toString()?.trim()?.removePrefix("@")?.takeIf { s -> s.isNotBlank() } }
        val cleanUser = username.removePrefix("@")
        if (handleCandidates.any { it.equals(cleanUser, ignoreCase = true) }) {
            return true
        }
    }

    return false
}

private fun parseMediaDoc(
    doc: DocumentSnapshot,
    defaultCollection: String,
    forceReel: Boolean
): ProfileMediaItem {
    val data = doc.data.orEmpty()
    val typeStr = data["type"]?.toString().orEmpty()
    val videoSrc = firstNonBlank(data["videoUrl"], data["video"], data["reelUrl"], data["streamUrl"])
    val isReelFlag = forceReel ||
        (data["isReel"] as? Boolean) == true ||
        typeStr.equals("reel", ignoreCase = true) ||
        typeStr.equals("video", ignoreCase = true) ||
        videoSrc.isNotBlank()

    val mediaStr = firstNonBlank(
        data["thumbnailUrl"],
        data["thumbUrl"],
        data["coverUrl"],
        data["imageUrl"],
        data["photoUrl"],
        data["mediaUrl"],
        data["url"],
        videoSrc
    )

    val countVal = ((data["viewsCount"] ?: data["views"] ?: data["likesCount"] ?: data["likes"]) as? Number)?.toLong() ?: 0L
    val reelTargetStr = firstNonBlank(data["reelId"], data["id"]).ifBlank { doc.id }

    return ProfileMediaItem(
        id = doc.id,
        collection = if (isReelFlag && defaultCollection == "posts") "reels" else defaultCollection,
        isReel = isReelFlag,
        titleOrCaption = firstNonBlank(data["caption"], data["title"], data["description"], data["text"]),
        mediaUrl = mediaStr,
        reelTarget = if (videoSrc.isNotBlank()) videoSrc else reelTargetStr,
        viewsCount = countVal
    )
}

@Composable
private fun ProfileTabPill(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF9333EA).copy(alpha = 0.55f), Color(0xFFEC4899).copy(alpha = 0.35f))
                    )
                } else {
                    Brush.horizontalGradient(colors = listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (selected) TextPrimary else TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MediaGridTile(
    item: ProfileMediaItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val decodedBmp = remember(item.mediaUrl) { decodeBase64Bitmap(item.mediaUrl) }

    Box(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A1426))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (decodedBmp != null) {
            Image(
                bitmap = decodedBmp.asImageBitmap(),
                contentDescription = item.titleOrCaption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (item.mediaUrl.startsWith("http")) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.mediaUrl)
                    .crossfade(false)
                    .build(),
                contentDescription = item.titleOrCaption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(6.dp)
            ) {
                Icon(
                    imageVector = if (item.isReel) Icons.Default.PlayArrow else Icons.Default.GridView,
                    contentDescription = null,
                    tint = Color(0xFFC084FC),
                    modifier = Modifier.size(22.dp)
                )
                if (item.titleOrCaption.isNotBlank()) {
                    Text(
                        text = item.titleOrCaption,
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (item.isReel) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reel",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatarContent(
    imageUrl: String,
    fallbackLabel: String,
    iconSize: androidx.compose.ui.unit.Dp,
    overrideBitmap: Bitmap? = null
) {
    val context = LocalContext.current
    val bmp = remember(imageUrl, overrideBitmap) {
        overrideBitmap ?: decodeBase64Bitmap(imageUrl)
    }

    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = fallbackLabel,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else if (imageUrl.startsWith("http")) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(false)
                .build(),
            contentDescription = fallbackLabel,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = fallbackLabel,
            tint = TextPrimary,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun StatBlock(
    label: String,
    value: String,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = value,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}

private fun saveAccountsToPrefs(context: Context, accounts: List<AccountSessionEntry>) {
    try {
        val prefs = context.getSharedPreferences("pivo_accounts_cache", Context.MODE_PRIVATE)
        val encoded = accounts.joinToString("\n") { acc ->
            val safeUser = acc.username.replace("|", "")
            val safeName = acc.fullName.replace("|", "")
            val safeAv = acc.avatarUrl.replace("\n", "")
            "${acc.uid}|$safeUser|$safeName|${acc.isVerified}|$safeAv"
        }
        prefs.edit().putString("accounts_v1", encoded).apply()
    } catch (_: Exception) {
    }
}

private fun loadAccountsFromPrefs(context: Context): List<AccountSessionEntry> {
    return try {
        val prefs = context.getSharedPreferences("pivo_accounts_cache", Context.MODE_PRIVATE)
        val raw = prefs.getString("accounts_v1", "").orEmpty()
        if (raw.isBlank()) return emptyList()
        raw.lines().mapNotNull { line ->
            val parts = line.split("|", limit = 5)
            if (parts.size >= 4 && parts[0].isNotBlank()) {
                AccountSessionEntry(
                    uid = parts[0],
                    username = parts[1].ifBlank { "rahul" },
                    fullName = parts[2].ifBlank { parts[1] },
                    isVerified = parts[3].toBooleanStrictOrNull() == true,
                    avatarUrl = parts.getOrElse(4) { "" }
                )
            } else {
                null
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun firstNonBlank(vararg values: Any?): String {
    for (v in values) {
        val str = v?.toString()?.trim().orEmpty()
        if (str.isNotBlank()) return str
    }
    return ""
}

private fun decodeBase64Bitmap(raw: String): Bitmap? {
    if (raw.isBlank()) return null
    return try {
        val pureBase64 = if (raw.contains("base64,")) {
            raw.substringAfter("base64,")
        } else if (!raw.startsWith("http")) {
            raw
        } else {
            return null
        }
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun processAvatarUri(context: Context, uri: Uri): Pair<Bitmap, String>? {
    return try {
        val rawBmp = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val maxDim = 420
        val ratio = minOf(
            maxDim.toFloat() / rawBmp.width.coerceAtLeast(1),
            maxDim.toFloat() / rawBmp.height.coerceAtLeast(1),
            1f
        )
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                rawBmp,
                (rawBmp.width * ratio).toInt().coerceAtLeast(1),
                (rawBmp.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBmp
        }

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
        val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        Pair(scaled, "data:image/jpeg;base64,$b64")
    } catch (_: Exception) {
        null
    }
}
