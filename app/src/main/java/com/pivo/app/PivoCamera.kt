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

// ───────────────────────── CAMERA / CREATE ─────────────────────────

@Composable
fun PivoCameraStudioScreen(
    currentUser: PivoUser,
    db: FirebaseFirestore?,
    onOpenLive: () -> Unit,
    onPublished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf("STORY") }
    var useFrontCamera by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("Normal") }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedIsVideo by remember { mutableStateOf(false) }
    var showGalleryPicker by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var cameraDeviceRef by remember { mutableStateOf<CameraDevice?>(null) }
    var captureSessionRef by remember { mutableStateOf<CameraCaptureSession?>(null) }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPerm = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) camPermLauncher.launch(Manifest.permission.CAMERA)
    }

    fun closeCameraSession() {
        runCatching { captureSessionRef?.close() }
        captureSessionRef = null
        runCatching { cameraDeviceRef?.close() }
        cameraDeviceRef = null
    }

    fun startCamera2Preview(tv: TextureView) {
        if (!hasCameraPerm || !tv.isAvailable) return
        closeCameraSession()
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val targetFacing = if (useFrontCamera) {
                CameraCharacteristics.LENS_FACING_FRONT
            } else {
                CameraCharacteristics.LENS_FACING_BACK
            }
            val chosenId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == targetFacing
            } ?: manager.cameraIdList.firstOrNull() ?: return

            manager.openCamera(chosenId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDeviceRef = camera
                    val surfaceTexture = tv.surfaceTexture ?: return
                    surfaceTexture.setDefaultBufferSize(1280, 720)
                    val previewSurface = Surface(surfaceTexture)
                    val reqBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                        addTarget(previewSurface)
                        if (!useFrontCamera) {
                            set(
                                CaptureRequest.CONTROL_AE_MODE,
                                if (flashEnabled) {
                                    CaptureRequest.CONTROL_AE_MODE_ON_ALWAYS_FLASH
                                } else {
                                    CaptureRequest.CONTROL_AE_MODE_ON
                                }
                            )
                        }
                    }
                    @Suppress("DEPRECATION")
                    camera.createCaptureSession(
                        listOf(previewSurface),
                        object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(session: CameraCaptureSession) {
                                captureSessionRef = session
                                runCatching {
                                    session.setRepeatingRequest(reqBuilder.build(), null, null)
                                }
                            }
                            override fun onConfigureFailed(session: CameraCaptureSession) {}
                        },
                        null
                    )
                }
                override fun onDisconnected(camera: CameraDevice) {
                    runCatching { camera.close() }
                }
                override fun onError(camera: CameraDevice, error: Int) {
                    runCatching { camera.close() }
                }
            }, null)
        }
    }

    DisposableEffect(useFrontCamera, flashEnabled, hasCameraPerm, pickedUri) {
        val tv = textureViewRef
        if (pickedUri == null && hasCameraPerm && tv != null && tv.isAvailable) {
            startCamera2Preview(tv)
        }
        onDispose {
            if (pickedUri != null) closeCameraSession()
        }
    }

    DisposableEffect(Unit) {
        onDispose { closeCameraSession() }
    }

    fun capturePhotoFromTexture() {
        val bmp = textureViewRef?.bitmap
        if (bmp == null) {
            Toast.makeText(context, "Camera preview not ready yet", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val file = File(context.cacheDir, "pivo_cam_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            closeCameraSession()
            pickedUri = Uri.fromFile(file)
            pickedIsVideo = false
            Toast.makeText(context, "Photo captured", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, it.localizedMessage ?: "Capture failed", Toast.LENGTH_SHORT).show()
        }
    }

    if (showGalleryPicker) {
        PivoGalleryPickerSheet(
            onDismiss = { showGalleryPicker = false },
            onPick = { uri, isVid ->
                closeCameraSession()
                pickedUri = uri
                pickedIsVideo = isVid
                if (isVid) mode = "REEL"
            }
        )
    }

    fun publishContent() {
        if (db == null || isUploading) return
        if (pickedUri == null && caption.isBlank()) {
            Toast.makeText(context, "Select media or write caption", Toast.LENGTH_SHORT).show()
            return
        }
        val now = System.currentTimeMillis()
        if (now - currentUser.lastUploadAt < 10_000L) {
            Toast.makeText(context, "Wait a few seconds before posting again", Toast.LENGTH_SHORT).show()
            return
        }

        isUploading = true
        scope.launch {
            runCatching {
                val url = pickedUri?.let {
                    uploadToCloudinary(context, it, if (mode == "REEL") "pivo_reels" else "pivo_posts")
                } ?: ""

                if (mode == "STORY") {
                    val storyMedia = if (pickedIsVideo && url.contains("/video/upload/")) {
                        url.replace("/video/upload/", "/video/upload/so_0/").substringBeforeLast(".") + ".jpg"
                    } else url
                    db.collection("pivo_stories").add(
                        mapOf(
                            "authorUid" to currentUser.uid,
                            "author" to currentUser.username,
                            "authorAvatar" to currentUser.avatarUrl,
                            "mediaUrl" to storyMedia,
                            "caption" to caption.trim(),
                            "expiresAt" to (now + 24L * 3600L * 1000L)
                        )
                    ).await()
                    Toast.makeText(context, "Story published!", Toast.LENGTH_SHORT).show()
                } else {
                    val isReelPost = (mode == "REEL") || pickedIsVideo
                    val rewardCoins = if (isReelPost) 75 else 25
                    db.collection("pivo_posts").add(
                        mapOf(
                            "authorUid" to currentUser.uid,
                            "author" to currentUser.username,
                            "authorAvatar" to currentUser.avatarUrl,
                            "isVerified" to currentUser.isVerified,
                            "location" to location.trim(),
                            "caption" to caption.trim(),
                            "mediaUrl" to url,
                            "filterName" to selectedFilter,
                            "isVideo" to pickedIsVideo,
                            "isReel" to isReelPost,
                            "isRepost" to false,
                            "likedBy" to emptyList<String>(),
                            "savedBy" to emptyList<String>(),
                            "createdAt" to now
                        )
                    ).await()

                    db.collection("pivo_users").document(currentUser.uid).update(
                        mapOf(
                            "coins" to FieldValue.increment(rewardCoins.toLong()),
                            "lastUploadAt" to now
                        )
                    ).await()
                    Toast.makeText(context, "Published! +$rewardCoins PIVO Coins", Toast.LENGTH_SHORT).show()
                }
                pickedUri = null
                caption = ""
                onPublished()
            }.onFailure {
                Toast.makeText(context, it.localizedMessage ?: "Upload failed", Toast.LENGTH_LONG).show()
            }
            isUploading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack).statusBarsPadding()) {
        if (pickedUri != null) {
            // ── New Post / Reel / Story editor ──
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { pickedUri = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (mode == "REEL") "New Reel" else if (mode == "STORY") "New Story" else "New Post",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        if (mode == "REEL") Text("+75 Coins", color = GoldCoin, fontSize = 11.sp)
                        else if (mode == "POST") Text("+25 Coins", color = GoldCoin, fontSize = 11.sp)
                    }
                    TextButton(enabled = !isUploading, onClick = { publishContent() }) {
                        Text(if (isUploading) "Posting..." else "Share", color = PivoLilac, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = pickedUri,
                    contentDescription = "Preview",
                    colorFilter = filterMatrixFor(selectedFilter),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(18.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Filter", "Adjust", "Enhance").forEach { t ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (t != "Filter") Toast.makeText(context, "$t ready in Pivo Studio", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(
                                t,
                                color = if (t == "Filter") PivoLilac else TextMuted,
                                fontWeight = if (t == "Filter") FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier.width(70.dp).height(2.dp)
                                    .background(if (t == "Filter") PivoLilac else Color.Transparent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(listOf("Normal", "Vivid", "Warm", "Cool")) { flt ->
                        val sel = selectedFilter == flt
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { selectedFilter = flt }) {
                            AsyncImage(
                                model = pickedUri,
                                contentDescription = null,
                                colorFilter = filterMatrixFor(flt),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(if (sel) 2.dp else 0.dp, if (sel) PivoLilac else Color.Transparent, RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(flt, color = if (sel) TextPrimary else TextMuted, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Write a caption, #hashtags, @mentions...", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text("Add location", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // ── Live camera ──
            if (hasCameraPerm) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            textureViewRef = this
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                    startCamera2Preview(this@apply)
                                }
                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    closeCameraSession()
                                    return true
                                }
                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    PivoGradientButton(
                        text = "Allow Camera Permission",
                        modifier = Modifier.padding(32.dp),
                        onClick = { camPermLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onPublished() }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
                IconButton(onClick = { flashEnabled = !flashEnabled }) {
                    Icon(
                        if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = "Flash",
                        tint = if (flashEnabled) GoldCoin else Color.White
                    )
                }
                IconButton(onClick = { showGalleryPicker = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Studio", tint = Color.White)
                }
            }

            Column(
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                val tools = listOf(
                    Pair("Text", null as ImageVector?),
                    Pair("Boomerang", Icons.Outlined.AllInclusive),
                    Pair("Layout", Icons.Outlined.GridView),
                    Pair("Music", Icons.Filled.MusicNote),
                    Pair("Sticker", Icons.Outlined.EmojiEmotions)
                )
                tools.forEach { (label, icon) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            if (label == "Text") {
                                caption = if (caption.isBlank()) "Pivo Moment" else caption
                            } else {
                                Toast.makeText(context, "$label ready in Pivo Studio", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        if (icon == null) {
                            Text("Aa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        } else {
                            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text(label, color = Color.White, fontSize = 10.sp)
                    }
                }
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White)
            }

            Column(
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 14.dp, top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(CosmicCard)
                            .border(1.5.dp, Color.White, RoundedCornerShape(10.dp)).clickable { showGalleryPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = "Gallery", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(7.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                if (mode == "LIVE") onOpenLive()
                                else if (hasCameraPerm) capturePhotoFromTexture()
                                else showGalleryPicker = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (mode == "LIVE") {
                            Icon(Icons.Filled.Videocam, contentDescription = "Go Live", tint = PivoMagenta, modifier = Modifier.size(30.dp))
                        }
                    }
                    IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                        Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip Camera", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("POST", "STORY", "REEL", "LIVE").forEach { m ->
                        val active = mode == m
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) PivoViolet else Color.Transparent)
                                .clickable {
                                    mode = m
                                    if (m == "LIVE") onOpenLive()
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                m,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.7f),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
