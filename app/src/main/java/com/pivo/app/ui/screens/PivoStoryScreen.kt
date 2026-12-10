package com.pivo.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PivoStoryTheme(
    val name: String,
    val colors: List<Color>,
    val accent: Color
)

val PivoStoryThemes = listOf(
    PivoStoryTheme("Neon Pivo", listOf(Color(0xFF1A0B2E), Color(0xFF6D28D9), Color(0xFFEC4899)), Color(0xFFF472B6)),
    PivoStoryTheme("Midnight Void", listOf(Color(0xFF09090B), Color(0xFF1E1B4B), Color(0xFF312E81)), Color(0xFFA78BFA)),
    PivoStoryTheme("Sunset Vibe", listOf(Color(0xFF4C0519), Color(0xFFBE123C), Color(0xFFF59E0B)), Color(0xFFFDE047)),
    PivoStoryTheme("Cyber Aqua", listOf(Color(0xFF042F2E), Color(0xFF0F766E), Color(0xFF2563EB)), Color(0xFF5EEAD4)),
    PivoStoryTheme("Royal Gold", listOf(Color(0xFF18181B), Color(0xFF451A03), Color(0xFFB45309)), Color(0xFFFBBF24))
)

private val StoryTextColors = listOf(
    Color.White,
    Color(0xFFFDE047),
    Color(0xFFF472B6),
    Color(0xFF67E8F9),
    Color(0xFFD8B4FE),
    Color(0xFF111827)
)

private suspend fun encodeStoryBitmap(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    try {
        val stream = context.contentResolver.openInputStream(uri) ?: return@withContext ""
        val decoded = BitmapFactory.decodeStream(stream)
        stream.close()
        if (decoded == null) return@withContext ""

        val maxSide = 1080
        val scale = minOf(maxSide.toFloat() / decoded.width, maxSide.toFloat() / decoded.height, 1f)
        val resized = Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt().coerceAtLeast(1),
            (decoded.height * scale).toInt().coerceAtLeast(1),
            true
        )
        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 80, out)
        val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        "data:image/jpeg;base64,$base64"
    } catch (_: Exception) {
        ""
    }
}

@Composable
fun PivoStoryStudioScreen(
    username: String = "pivo_user",
    avatarUrl: String = "",
    onClose: () -> Unit,
    onStoryPublished: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    var selectedThemeIndex by remember { mutableIntStateOf(0) }
    var selectedTextColorIndex by remember { mutableIntStateOf(0) }
    var textSizeSp by remember { mutableFloatStateOf(22f) }
    var isSerifFont by remember { mutableStateOf(false) }
    var storyText by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isPublishing by remember { mutableStateOf(false) }

    val activeTheme = PivoStoryThemes[selectedThemeIndex]
    val activeTextColor = StoryTextColors[selectedTextColorIndex]

    val cameraUri = remember {
        val file = File(context.cacheDir, "pivo_story_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedMediaUri = uri
    }

    val cameraCapture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) selectedMediaUri = cameraUri
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = VoidBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (!isPublishing) onClose() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                }
                Text(
                    text = "Customize Story",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    enabled = !isPublishing,
                    onClick = {
                        if (selectedMediaUri == null && storyText.isBlank()) {
                            Toast.makeText(context, "Photo chuno ya story text likho!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (currentUid.isBlank()) {
                            Toast.makeText(context, "User session nahi mila", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isPublishing = true
                        scope.launch {
                            val storyId = UUID.randomUUID().toString()
                            val now = System.currentTimeMillis()
                            val mediaData = selectedMediaUri?.let { encodeStoryBitmap(context, it) }.orEmpty()

                            val storyDoc = hashMapOf<String, Any>(
                                "storyId" to storyId,
                                "userId" to currentUid,
                                "uid" to currentUid,
                                "username" to username.ifBlank { "user" },
                                "avatarUrl" to avatarUrl,
                                "mediaUrl" to mediaData,
                                "caption" to storyText.trim(),
                                "text" to storyText.trim(),
                                "themeName" to activeTheme.name,
                                "themeColors" to activeTheme.colors.map { it.value.toLong() },
                                "textColor" to activeTextColor.value.toLong(),
                                "fontSizeSp" to textSizeSp,
                                "isSerif" to isSerifFont,
                                "createdAt" to now,
                                "timestamp" to now,
                                "expiresAt" to (now + 24L * 60L * 60L * 1000L)
                            )

                            firestore.collection("pivo_stories")
                                .document(storyId)
                                .set(storyDoc)
                                .addOnSuccessListener {
                                    isPublishing = false
                                    Toast.makeText(context, "Story posted!", Toast.LENGTH_SHORT).show()
                                    onStoryPublished()
                                    onClose()
                                }
                                .addOnFailureListener { e ->
                                    isPublishing = false
                                    Toast.makeText(context, e.message ?: "Story post nahi ho payi", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PivoViolet),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Post", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live Customizable Story Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(activeTheme.colors))
                    .border(1.5.dp, activeTheme.accent.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            ) {
                if (selectedMediaUri != null) {
                    SubcomposeAsyncImage(
                        model = selectedMediaUri,
                        contentDescription = "Story Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                }

                // Top Author Pill inside Story Preview
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(activeTheme.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = username.take(1).uppercase().ifBlank { "P" },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "@${username.ifBlank { "user" }}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Centered Customizable Story Caption
                if (storyText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = storyText,
                            color = activeTextColor,
                            fontSize = textSizeSp.sp,
                            fontFamily = if (isSerifFont) FontFamily.Serif else FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Media Source Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = activeTheme.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gallery", color = TextPrimary)
                }

                Button(
                    onClick = { cameraCapture.launch(cameraUri) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = activeTheme.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera", color = TextPrimary)
                }

                if (selectedMediaUri != null) {
                    Button(
                        onClick = { selectedMediaUri = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F1D2B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear BG", color = Color(0xFFFCA5A5), fontSize = 12.sp)
                    }
                }
            }

            // Story Text Input
            OutlinedTextField(
                value = storyText,
                onValueChange = { storyText = it },
                placeholder = { Text("Apni story ka text likho...", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeTheme.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Theme Presets Customizer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicSurface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = activeTheme.accent, modifier = Modifier.size(18.dp))
                    Text("Story Background Style", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(PivoStoryThemes) { index, theme ->
                        val isSelected = index == selectedThemeIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { selectedThemeIndex = index }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(theme.colors))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(theme.name, color = if (isSelected) TextPrimary else TextSecondary, fontSize = 10.5.sp)
                        }
                    }
                }

                // Text Color & Font Customizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StoryTextColors.forEachIndexed { idx, color ->
                            val picked = idx == selectedTextColorIndex
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (picked) 2.5.dp else 1.dp,
                                        color = if (picked) PivoViolet else Color.Gray,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedTextColorIndex = idx }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { isSerifFont = !isSerifFont },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VoidBlack.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isSerifFont) "Serif" else "Sans", color = TextPrimary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { textSizeSp = if (textSizeSp >= 30f) 18f else textSizeSp + 4f },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VoidBlack.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.FormatSize, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${textSizeSp.toInt()}", color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
