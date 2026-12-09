package com.pivo.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PivoSongItem(
    val id: String,
    val title: String,
    val artist: String,
    val coverUrl: String,
    val previewAudioUrl: String,
    val autoHookStartSec: Int
)

private suspend fun searchPivoSongs(query: String): List<PivoSongItem> = withContext(Dispatchers.IO) {
    if (query.isBlank()) return@withContext emptyList()
    val encoded = URLEncoder.encode(query.trim(), "UTF-8")
    val url = URL("https://api.deezer.com/search?q=$encoded&limit=15")
    val conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 8000
    }
    try {
        val response = conn.inputStream.bufferedReader().use { it.readText() }
        val dataArray = JSONObject(response).optJSONArray("data") ?: return@withContext emptyList()
        val list = mutableListOf<PivoSongItem>()
        for (i in 0 until dataArray.length()) {
            val item = dataArray.getJSONObject(i)
            val preview = item.optString("preview")
            if (preview.isBlank()) continue
            val duration = item.optInt("duration", 30)
            val hookStart = if (duration <= 30) 0 else (duration * 0.40).toInt().coerceAtMost(duration - 30)
            list.add(
                PivoSongItem(
                    id = item.optLong("id").toString(),
                    title = item.optString("title_short", item.optString("title")),
                    artist = item.optJSONObject("artist")?.optString("name").orEmpty(),
                    coverUrl = item.optJSONObject("album")?.optString("cover_medium").orEmpty(),
                    previewAudioUrl = preview,
                    autoHookStartSec = hookStart
                )
            )
        }
        list
    } catch (_: Exception) {
        emptyList()
    } finally {
        conn.disconnect()
    }
}

private fun getSelectedVideoDurationMs(context: Context, uri: Uri): Long {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 30_000L
    } catch (_: Exception) {
        30_000L
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private suspend fun encodeImageUriToDataUrl(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext ""
        val original = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (original == null) return@withContext ""

        val maxDim = 900
        val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val scaled = Bitmap.createScaledBitmap(
            original,
            (original.width * ratio).toInt().coerceAtLeast(1),
            (original.height * ratio).toInt().coerceAtLeast(1),
            true
        )
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 78, baos)
        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        "data:image/jpeg;base64,$b64"
    } catch (_: Exception) {
        ""
    }
}

@Composable
fun PivoInstagramCreateSheet(
    initialMode: Int = 0, // 0 = POST, 1 = STORY, 2 = REEL
    username: String,
    avatarUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var selectedMode by remember { mutableIntStateOf(initialMode) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoSelected by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedSong by remember { mutableStateOf<PivoSongItem?>(null) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    val tempPhotoUri = remember {
        val file = File(context.cacheDir, "pivo_cam_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
    val tempVideoUri = remember {
        val file = File(context.cacheDir, "pivo_vid_${System.currentTimeMillis()}.mp4")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            val mime = context.contentResolver.getType(uri).orEmpty()
            isVideoSelected = mime.startsWith("video/")
        }
    }

    val cameraPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedUri = tempPhotoUri
            isVideoSelected = false
        }
    }

    val cameraVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success) {
            selectedUri = tempVideoUri
            isVideoSelected = true
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        containerColor = CosmicSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (selectedMode) {
                        1 -> "Create Story"
                        2 -> "Create Reel"
                        else -> "Create Post"
                    },
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { if (!isUploading) onDismiss() }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // POST | STORY | REEL Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(VoidBlack.copy(alpha = 0.7f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("POST", "STORY", "REEL").forEachIndexed { idx, label ->
                        val active = selectedMode == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
                                        Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFF9333EA)))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .clickable { selectedMode = idx }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Gallery + Camera + Record Video Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidBlack.copy(alpha = 0.65f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable {
                                val mediaType = if (selectedMode == 2) {
                                    ActivityResultContracts.PickVisualMedia.VideoOnly
                                } else {
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                }
                                galleryLauncher.launch(PickVisualMediaRequest(mediaType))
                            }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color(0xFFD8B4FE), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Gallery", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    if (selectedMode != 2) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VoidBlack.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { cameraPhotoLauncher.launch(tempPhotoUri) }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color(0xFFF472B6), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Camera", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidBlack.copy(alpha = 0.65f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { cameraVideoLauncher.launch(tempVideoUri) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Record Video", tint = Color(0xFFEC4899), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Record Video", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Selected Media Preview
                if (selectedUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.5f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidBlack)
                    ) {
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Selected Media",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isVideoSelected) {
                            Text(
                                text = "VIDEO SELECTED",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEC4899))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Add 30s / Auto-Sync Music Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VoidBlack.copy(alpha = 0.65f))
                        .border(1.dp, PivoViolet.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable { showMusicDialog = true }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = "Music", tint = Color(0xFFF472B6), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedSong?.let { "${it.title} • Auto-Sync Audio" } ?: "Add 30s Song (Auto-Sync)",
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Write a caption or #hashtags...", color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (selectedMode == 0) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        placeholder = { Text("Add Location (e.g. Manali, India)", color = TextSecondary, fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isUploading,
                onClick = {
                    val uri = selectedUri
                    if (uri == null && caption.isBlank()) {
                        Toast.makeText(context, "Gallery ya Camera se photo/video chuno!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (currentUid.isBlank()) return@Button

                    isUploading = true
                    scope.launch {
                        val docId = UUID.randomUUID().toString()
                        val now = System.currentTimeMillis()
                        val videoMs = if (isVideoSelected && uri != null) {
                            getSelectedVideoDurationMs(context, uri)
                        } else {
                            30_000L
                        }
                        val targetAudioMs = if (isVideoSelected && videoMs > 30_000L) videoMs else 30_000L
                        val shouldLoopLongVideo = isVideoSelected && videoMs > 30_000L

                        val mediaDataString = when {
                            uri == null -> ""
                            isVideoSelected -> uri.toString()
                            else -> encodeImageUriToDataUrl(context, uri)
                        }

                        val collectionName = when (selectedMode) {
                            1 -> "pivo_stories"
                            2 -> "pivo_reels"
                            else -> "pivo_posts"
                        }

                        val payload = hashMapOf<String, Any>(
                            "postId" to docId,
                            "storyId" to docId,
                            "reelId" to docId,
                            "uid" to currentUid,
                            "userId" to currentUid,
                            "authorId" to currentUid,
                            "username" to username.ifBlank { "user" },
                            "authorUsername" to username.ifBlank { "user" },
                            "avatarUrl" to avatarUrl,
                            "authorAvatar" to avatarUrl,
                            "mediaUrl" to mediaDataString,
                            "videoUrl" to if (isVideoSelected) mediaDataString else "",
                            "thumbnailUrl" to mediaDataString,
                            "caption" to caption.trim(),
                            "location" to location.trim(),
                            "isVideo" to isVideoSelected,
                            "likes" to emptyList<String>(),
                            "likesCount" to 0L,
                            "createdAt" to now,
                            "expiresAt" to (now + 24L * 60L * 60L * 1000L)
                        )

                        val song = selectedSong
                        if (song != null) {
                            payload["music"] = hashMapOf(
                                "songId" to song.id,
                                "songTitle" to song.title,
                                "songArtist" to song.artist,
                                "songAudioUrl" to song.previewAudioUrl,
                                "hookStartSec" to song.autoHookStartSec,
                                "audioDurationMs" to targetAudioMs,
                                "autoExtended" to shouldLoopLongVideo
                            )
                        }

                        firestore.collection(collectionName).document(docId)
                            .set(payload)
                            .addOnSuccessListener {
                                isUploading = false
                                Toast.makeText(context, "Published successfully!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                            .addOnFailureListener { err ->
                                isUploading = false
                                Toast.makeText(context, err.message ?: "Upload failed", Toast.LENGTH_SHORT).show()
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Share", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    )

    if (showMusicDialog) {
        EmbeddedMusicPickerDialog(
            onDismiss = { showMusicDialog = false },
            onSongSelected = { song ->
                selectedSong = song
                showMusicDialog = false
            }
        )
    }
}

@Composable
private fun EmbeddedMusicPickerDialog(
    onDismiss: () -> Unit,
    onSongSelected: (PivoSongItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("Arijit Singh") }
    var songs by remember { mutableStateOf<List<PivoSongItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var activeSong by remember { mutableStateOf<PivoSongItem?>(null) }
    val mediaPlayer = remember { MediaPlayer() }

    LaunchedEffect(searchQuery) {
        isLoading = true
        delay(400L)
        songs = searchPivoSongs(searchQuery)
        isLoading = false
    }

    LaunchedEffect(activeSong) {
        val song = activeSong ?: return@LaunchedEffect
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(song.previewAudioUrl)
            mediaPlayer.prepareAsync()
            mediaPlayer.setOnPreparedListener { it.start() }
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFFEC4899))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pivo Music Library", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search songs, artists...", color = TextSecondary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                val current = activeSong
                if (current != null) {
                    Button(
                        onClick = { onSongSelected(current) },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Attach ${current.title} (30s Hook)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PivoViolet, modifier = Modifier.size(28.dp))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            val isSelected = activeSong?.id == song.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) PivoViolet.copy(alpha = 0.25f) else VoidBlack.copy(alpha = 0.45f))
                                    .clickable { activeSong = song }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = song.coverUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(song.title, color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(song.artist, color = TextSecondary, fontSize = 11.5.sp, maxLines = 1)
                                }
                                Text("0:30", color = Color(0xFFD8B4FE), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
