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

// ───────────────────────── ROOT / AUTH ─────────────────────────

@Composable
fun PivoAppRoot() {
    val context = LocalContext.current
    val auth = remember { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    val db = remember { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<PivoUser?>(null) }
    var checkingAuth by remember { mutableStateOf(true) }

    LaunchedEffect(auth) {
        val fbUser = auth?.currentUser
        if (fbUser != null && db != null) {
            runCatching {
                val snap = db.collection("pivo_users").document(fbUser.uid).get().await()
                if (snap.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                    @Suppress("UNCHECKED_CAST")
                    val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                    val uname = snap.getString("username") ?: (fbUser.email?.substringBefore("@") ?: "pivo_user")
                    currentUser = PivoUser(
                        uid = fbUser.uid,
                        username = uname,
                        fullName = snap.getString("fullName") ?: "PIVO Creator",
                        bio = snap.getString("bio") ?: "Creator • Storyteller • Made in India",
                        website = snap.getString("website") ?: "pivo.in",
                        avatarUrl = snap.getString("avatarUrl") ?: "",
                        coins = (snap.getLong("coins") ?: 25L).toInt(),
                        isVerified = snap.getBoolean("isVerified") ?: false,
                        isAdmin = (snap.getBoolean("isAdmin") ?: false) || uname.contains("rahul"),
                        isPrivate = snap.getBoolean("isPrivate") ?: false,
                        spinDate = snap.getString("spinDate") ?: "",
                        dailySpinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L).toInt(),
                        lastUploadAt = snap.getLong("lastUploadAt") ?: 0L,
                        followersList = followers,
                        followingList = following
                    )
                }
            }
        }
        checkingAuth = false
    }

    if (showSplash) {
        PivoSplashIntro(onFinished = { showSplash = false })
    } else if (checkingAuth) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PivoViolet)
        }
    } else if (currentUser == null) {
        PivoAuthScreen(
            auth = auth,
            db = db,
            onAuthenticated = {
                currentUser = it
                Toast.makeText(context, "Welcome to PIVO!", Toast.LENGTH_SHORT).show()
            }
        )
    } else {
        PivoMainShell(
            initialUser = currentUser!!,
            db = db,
            onSignOut = {
                auth?.signOut()
                currentUser = null
            }
        )
    }
}

@Composable
fun PivoAuthScreen(
    auth: FirebaseAuth?,
    db: FirebaseFirestore?,
    onAuthenticated: (PivoUser) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PivoLogoMark(sizeDp = 78)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Pivo", fontSize = 44.sp, fontWeight = FontWeight.Black, color = TextPrimary)
        Text("A Next-Gen Social Platform", color = TextMuted, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(30.dp))

        if (isSignUp) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.trim().lowercase() },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(22.dp))

        PivoGradientButton(
            text = if (loading) "Please wait..." else if (isSignUp) "Sign Up" else "Log In",
            enabled = !loading && email.isNotBlank() && password.length >= 6,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (auth == null || db == null) {
                    Toast.makeText(context, "Firebase not ready", Toast.LENGTH_SHORT).show()
                    return@PivoGradientButton
                }
                loading = true
                scope.launch {
                    runCatching {
                        if (isSignUp) {
                            val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
                            if (cleanUser.length < 3) throw IllegalStateException("Username must be at least 3 chars")
                            val isOwnerAdmin = cleanUser.contains("rahul") || email.lowercase().contains("rahul")
                            if (PROTECTED_HANDLES.contains(cleanUser) && !isOwnerAdmin) {
                                throw IllegalStateException("'$cleanUser' is a protected/premium username")
                            }
                            val res = auth.createUserWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val handleRef = db.collection("reserved_usernames").document(cleanUser)
                            db.runTransaction { tx ->
                                val hSnap = tx.get(handleRef)
                                val existingOwner = hSnap.getString("ownerUid") ?: ""
                                if (existingOwner.isNotBlank() && existingOwner != uid && !isOwnerAdmin) {
                                    throw IllegalStateException("Username @$cleanUser is already taken or reserved")
                                }
                                tx.set(
                                    handleRef,
                                    mapOf(
                                        "handle" to cleanUser,
                                        "ownerUid" to uid,
                                        "isReserved" to (cleanUser.length <= 4 || PROTECTED_HANDLES.contains(cleanUser)),
                                        "updatedAt" to System.currentTimeMillis()
                                    )
                                )
                            }.await()

                            val u = PivoUser(
                                uid = uid,
                                username = cleanUser,
                                fullName = cleanUser,
                                coins = 25,
                                isVerified = isOwnerAdmin,
                                isAdmin = isOwnerAdmin,
                                spinDate = todayKey(),
                                dailySpinsUsed = 0
                            )
                            db.collection("pivo_users").document(uid).set(
                                mapOf(
                                    "uid" to uid,
                                    "username" to cleanUser,
                                    "fullName" to cleanUser,
                                    "bio" to u.bio,
                                    "website" to u.website,
                                    "avatarUrl" to "",
                                    "coins" to 25,
                                    "isVerified" to isOwnerAdmin,
                                    "isAdmin" to isOwnerAdmin,
                                    "isPrivate" to false,
                                    "spinDate" to todayKey(),
                                    "dailySpinsUsed" to 0,
                                    "lastUploadAt" to 0L,
                                    "followersList" to emptyList<String>(),
                                    "followingList" to emptyList<String>()
                                )
                            ).await()
                            onAuthenticated(u)
                        } else {
                            val res = auth.signInWithEmailAndPassword(email, password).await()
                            val uid = res.user!!.uid
                            val snap = db.collection("pivo_users").document(uid).get().await()
                            @Suppress("UNCHECKED_CAST")
                            val followers = (snap.get("followersList") as? List<String>) ?: emptyList()
                            @Suppress("UNCHECKED_CAST")
                            val following = (snap.get("followingList") as? List<String>) ?: emptyList()
                            val uname = snap.getString("username") ?: email.substringBefore("@")
                            onAuthenticated(
                                PivoUser(
                                    uid = uid,
                                    username = uname,
                                    fullName = snap.getString("fullName") ?: "PIVO User",
                                    bio = snap.getString("bio") ?: "Creator • Storyteller • Made in India",
                                    website = snap.getString("website") ?: "pivo.in",
                                    avatarUrl = snap.getString("avatarUrl") ?: "",
                                    coins = (snap.getLong("coins") ?: 25L).toInt(),
                                    isVerified = snap.getBoolean("isVerified") ?: false,
                                    isAdmin = (snap.getBoolean("isAdmin") ?: false) || uname.contains("rahul"),
                                    isPrivate = snap.getBoolean("isPrivate") ?: false,
                                    spinDate = snap.getString("spinDate") ?: "",
                                    dailySpinsUsed = (snap.getLong("dailySpinsUsed") ?: 0L).toInt(),
                                    lastUploadAt = snap.getLong("lastUploadAt") ?: 0L,
                                    followersList = followers,
                                    followingList = following
                                )
                            )
                        }
                    }.onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Auth error", Toast.LENGTH_LONG).show()
                    }
                    loading = false
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = { isSignUp = !isSignUp }) {
            Text(
                if (isSignUp) "Have an account? Log In" else "Create new PIVO account",
                color = ElectricBlue
            )
        }
    }
}
