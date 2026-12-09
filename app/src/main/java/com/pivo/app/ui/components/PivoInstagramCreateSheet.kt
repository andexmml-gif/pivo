package com.pivo.app.ui.components

import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.google.firebase.storage.FirebaseStorage
import com.pivo.app.music.PivoMediaType
import com.pivo.app.music.PivoSmartAudioSync
import com.pivo.app.music.PivoSong
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.File
import java.util.UUID

@Composable
fun PivoInstagramCreateSheet(
    initialMode: Int = 0, // 0 = POST, 1 = STORY, 2 = REEL
    username: String,
    avatarUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val storage = remember { FirebaseStorage.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var selectedMode by remember { mutableIntStateOf(initialMode) } // 0=POST, 1=STORY, 2=REEL
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isVideoSelected by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedSong by remember { mutableStateOf<PivoSong?>(null) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    // Camera temp file URI
    val tempPhotoUri = remember {
        val file = File(context.cacheDir, "pivo_cam_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
    val tempVideoUri = remember {
        val file = File(context.cacheDir, "pivo_vid_${System.currentTimeMillis()}.mp4")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    // 1. Gallery Picker (Photos & Videos)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            val mime = context.contentResolver.getType(uri).orEmpty()
            isVideoSelected = mime.startsWith("video/")
        }
    }

    // 2. Direct Camera Photo Launcher
    val cameraPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedUri = tempPhotoUri
            isVideoSelected = false
        }
    }

    // 3. Direct Camera Video Recorder Launcher (for Reels & Video Stories)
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
                // Mode Switcher: POST | STORY | REEL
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

                // Gallery + Direct Camera Photo + Direct Camera Video Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Gallery Button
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

                    // Direct Camera (Photo)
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

                    // Direct Video Camera (for Reels & Story)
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
                    val docId = UUID.randomUUID().toString()
                    val now = System.currentTimeMillis()

                    // Smart Audio Sync Plan (Photo = 30s, Long Video = Auto Extended)
                    val videoMs = if (isVideoSelected && uri != null) {
                        PivoSmartAudioSync.getVideoDurationMs(context, uri)
                    } else 0L
                    val audioPlan = PivoSmartAudioSync.buildAudioPlan(
                        mediaType = if (isVideoSelected) PivoMediaType.VIDEO else PivoMediaType.SINGLE_PHOTO,
                        videoDurationMs = videoMs
                    )

                    fun saveToFirestore(downloadUrl: String) {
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
                            "authorId" to currentUid,
                            "username" to username.ifBlank { "user" },
                            "authorUsername" to username.ifBlank { "user" },
                            "avatarUrl" to avatarUrl,
                            "authorAvatar" to avatarUrl,
                            "mediaUrl" to downloadUrl,
                            "videoUrl" to if (isVideoSelected) downloadUrl else "",
                            "thumbnailUrl" to downloadUrl,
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
                                "audioDurationMs" to audioPlan.targetDurationMs,
                                "autoExtended" to audioPlan.shouldLoopForLongVideo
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

                    if (uri != null) {
                        val ext = if (isVideoSelected) "mp4" else "jpg"
                        val ref = storage.reference.child("pivo_uploads/$currentUid/$docId.$ext")
                        ref.putFile(uri)
                            .continueWithTask { task ->
                                if (!task.isSuccessful) task.exception?.let { throw it }
                                ref.downloadUrl
                            }
                            .addOnSuccessListener { downloadUri ->
                                saveToFirestore(downloadUri.toString())
                            }
                            .addOnFailureListener { err ->
                                isUploading = false
                                Toast.makeText(context, err.message ?: "Media upload error", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        saveToFirestore("")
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
        PivoMusicPickerDialog(
            onDismiss = { showMusicDialog = false },
            onSongSelected = { song, _ ->
                selectedSong = song
                showMusicDialog = false
            }
        )
    }
}
