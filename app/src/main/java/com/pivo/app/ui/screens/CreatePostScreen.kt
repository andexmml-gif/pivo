package com.pivo.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicCard
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.PivoPrimaryButton
import com.pivo.app.ui.theme.PivoScreenShell
import com.pivo.app.ui.theme.PivoSectionCard
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun CreatePostScreen(
    repository: PivoRepository,
    onBackClick: () -> Unit,
    onPostCreated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var postMode by remember { mutableStateOf(0) } // 0 = Post, 1 = Reel, 2 = Story
    var isUploading by remember { mutableStateOf(false) }

    val modes = remember { listOf("Post", "Reel", "Story") }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
        }
    }

    PivoScreenShell {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create on PIVO",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
            }

            item {
                PivoSectionCard {
                    Text(
                        text = "Select Type",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        modes.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = postMode == idx,
                                onClick = {
                                    postMode = idx
                                    selectedUri = null
                                },
                                label = {
                                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PivoViolet,
                                    selectedLabelColor = Color.White,
                                    containerColor = CosmicCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicCard)
                            .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                            .clickable {
                                val mime = if (postMode == 1) "video/*" else "image/*"
                                mediaPicker.launch(mime)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val uri = selectedUri
                        if (uri != null) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Selected Media",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Pick Media",
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (postMode == 1) "Tap to select video reel" else "Tap to select photo",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Gallery se media chuno",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            if (postMode != 2) {
                item {
                    PivoSectionCard {
                        OutlinedTextField(
                            value = caption,
                            onValueChange = { caption = it },
                            label = { Text("Caption", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedContainerColor = CosmicSurface,
                                unfocusedContainerColor = CosmicSurface,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Location (optional)", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PivoViolet,
                                focusedContainerColor = CosmicSurface,
                                unfocusedContainerColor = CosmicSurface,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }
                }
            }

            item {
                PivoPrimaryButton(
                    text = if (isUploading) "UPLOADING..." else "Publish ${modes[postMode]}",
                    enabled = !isUploading,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val uri = selectedUri
                        if (uri == null) {
                            Toast.makeText(context, "Pehle media chuno", Toast.LENGTH_SHORT).show()
                            return@PivoPrimaryButton
                        }
                        isUploading = true
                        scope.launch {
                            val result = when (postMode) {
                                1 -> repository.createPost(
                                    context = context,
                                    mediaUri = uri,
                                    caption = caption.trim(),
                                    location = location.trim(),
                                    isReel = true
                                )
                                2 -> repository.createStory(
                                    context = context,
                                    mediaUri = uri
                                )
                                else -> repository.createPost(
                                    context = context,
                                    mediaUri = uri,
                                    caption = caption.trim(),
                                    location = location.trim(),
                                    isReel = false
                                )
                            }

                            result.onSuccess {
                                Toast.makeText(
                                    context,
                                    "${modes[postMode]} publish ho gaya!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onPostCreated()
                            }.onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.message ?: "Upload fail ho gaya",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            isUploading = false
                        }
                    }
                )
            }
        }
    }
}
