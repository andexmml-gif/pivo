package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.model.PivoUser
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.DividerSoft
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun CreatePostView(
    repository: PivoRepository,
    onPostCreated: () -> Unit = {}
) {
    CreatePostScreen(
        repository = repository,
        onPostCreated = onPostCreated
    )
}

@Composable
fun CreatePostScreen(
    repository: PivoRepository,
    onPostCreated: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }

    val currentUserFlow = remember { repository.getCurrentUserFlow().catch { emit(null) } }
    val currentUser: PivoUser? by currentUserFlow.collectAsState(initial = null)

    var selectedType by remember { mutableStateOf("Post") }
    var captionInput by remember { mutableStateOf("") }
    var mediaUrlInput by remember { mutableStateOf("") }
    var isPublishing by remember { mutableStateOf(false) }

    val postTypes: List<String> = listOf("Post", "Reel", "Story")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Create",
                        tint = PivoViolet,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create on PIVO",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Select Format",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        postTypes.forEach { typeLabel: String ->
                            val isSelected: Boolean = selectedType == typeLabel
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedType = typeLabel },
                                label = {
                                    Text(
                                        text = typeLabel,
                                        color = if (isSelected) Color.White else TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PivoViolet,
                                    containerColor = VoidBlack
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedType == "Reel") {
                                Icons.Default.MovieCreation
                            } else {
                                Icons.Default.AddPhotoAlternate
                            },
                            contentDescription = "Media Type",
                            tint = PivoViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Mode: $selectedType",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CosmicSurface)
                        .border(1.dp, DividerSoft, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Content Details",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    OutlinedTextField(
                        value = captionInput,
                        onValueChange = { captionInput = it },
                        label = { Text("Write a caption...", color = TextSecondary) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PivoViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = mediaUrlInput,
                        onValueChange = { mediaUrlInput = it },
                        label = { Text("Media URL / Local Path (Optional)", color = TextSecondary) },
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
                            val cleanCaption: String = captionInput.trim()
                            val cleanMedia: String = mediaUrlInput.trim()
                            if (cleanCaption.isEmpty() && cleanMedia.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    "Enter caption or media link first",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            if (currentUid.isBlank()) {
                                Toast.makeText(context, "Please sign in first", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isPublishing = true
                            scope.launch {
                                try {
                                    val db = FirebaseFirestore.getInstance()
                                    val now = System.currentTimeMillis()
                                    val uname = currentUser?.username?.ifBlank { "राहुल" } ?: "राहुल"

                                    if (selectedType == "Story") {
                                        val storyData = hashMapOf<String, Any>(
                                            "userId" to currentUid,
                                            "uid" to currentUid,
                                            "username" to uname,
                                            "caption" to cleanCaption,
                                            "mediaUrl" to cleanMedia,
                                            "timestamp" to now
                                        )
                                        db.collection("pivo_stories").add(storyData).await()
                                    } else {
                                        val emptyComments: List<Any> = emptyList()
                                        val emptyLikes: List<String> = emptyList()
                                        val postData = hashMapOf<String, Any>(
                                            "userId" to currentUid,
                                            "uid" to currentUid,
                                            "username" to uname,
                                            "type" to selectedType.lowercase(Locale.ROOT),
                                            "caption" to cleanCaption,
                                            "mediaUrl" to cleanMedia,
                                            "videoUrl" to if (selectedType == "Reel") cleanMedia else "",
                                            "likes" to emptyLikes,
                                            "likesCount" to 0L,
                                            "comments" to emptyComments,
                                            "isVerified" to (currentUser?.isVerified == true),
                                            "timestamp" to now
                                        )
                                        db.collection("pivo_posts").add(postData).await()
                                    }

                                    isPublishing = false
                                    captionInput = ""
                                    mediaUrlInput = ""
                                    Toast.makeText(
                                        context,
                                        "$selectedType published live!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onPostCreated()
                                } catch (e: Exception) {
                                    isPublishing = false
                                    Toast.makeText(
                                        context,
                                        e.message ?: "Could not publish $selectedType",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isPublishing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
                    ) {
                        Text(
                            text = if (isPublishing) "PUBLISHING..." else "Publish $selectedType",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
