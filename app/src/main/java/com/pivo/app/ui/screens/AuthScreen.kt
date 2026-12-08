package com.pivo.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pivo.app.data.remote.CloudinaryUploader
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.ElectricBlue
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlinx.coroutines.delay

private data class TaglineStyle(
    val text: String,
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val accentColor: Color
)

@Composable
fun AuthScreen(
    repository: PivoRepository,
    onAuthenticated: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val uploader = remember { CloudinaryUploader() }

    var isSignUpMode by remember { mutableStateOf(false) }
    var fullNameInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var identifierInput by remember { mutableStateOf("") }
    var signUpEmailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var avatarUrlInput by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    val taglines = remember {
        listOf(
            TaglineStyle(
                text = "Create. Connect. Earn Cosmic Rewards.",
                fontFamily = FontFamily.SansSerif,
                fontStyle = FontStyle.Normal,
                accentColor = PivoViolet
            ),
            TaglineStyle(
                text = "Apni Duniya, Apna Style — PIVO",
                fontFamily = FontFamily.Cursive,
                fontStyle = FontStyle.Italic,
                accentColor = ElectricBlue
            ),
            TaglineStyle(
                text = "REELS • CHATS • DAILY SPIN COINS",
                fontFamily = FontFamily.Monospace,
                fontStyle = FontStyle.Normal,
                accentColor = GoldCoin
            ),
            TaglineStyle(
                text = "India's Next-Gen Social Universe",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                accentColor = Color(0xFFC084FC)
            )
        )
    }

    var taglineIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2800L)
            taglineIndex = (taglineIndex + 1) % taglines.size
        }
    }

    // Heavy Cosmic Logo Animation (Outer Ring + Inner Reverse Ring + Aura Pulse)
    val infiniteTransition = rememberInfiniteTransition(label = "pivo_heavy_anim")
    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_angle"
    )
    val innerAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_angle"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_scale"
    )

    fun resolveEmailFromIdentifier(
        rawInput: String,
        onResolved: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val cleaned = rawInput.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (cleaned.isEmpty()) {
            onError("Email ya Username daalo")
            return
        }
        if (cleaned.contains("@")) {
            onResolved(cleaned)
            return
        }

        firestore.collection("users")
            .whereEqualTo("usernameLower", cleaned)
            .limit(1)
            .get()
            .addOnSuccessListener { snap ->
                val email1 = snap.documents.firstOrNull()?.getString("email").orEmpty().trim()
                if (email1.isNotBlank()) {
                    onResolved(email1)
                } else {
                    firestore.collection("users")
                        .whereEqualTo("username", cleaned)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { snap2 ->
                            val email2 = snap2.documents.firstOrNull()?.getString("email").orEmpty().trim()
                            if (email2.isNotBlank()) {
                                onResolved(email2)
                            } else {
                                onError("Is username se koi account nahi mila")
                            }
                        }
                        .addOnFailureListener { err ->
                            onError(err.message ?: "Username lookup failed")
                        }
                }
            }
            .addOnFailureListener { err ->
                onError(err.message ?: "Network error")
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VoidBlack,
                        Color(0xFF170A30),
                        VoidBlack
                    )
                )
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .clip(RoundedCornerShape(24.dp))
                .background(CosmicSurface.copy(alpha = 0.94f))
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(PivoViolet, ElectricBlue, GoldCoin, PivoViolet)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HEAVY ANIMATED PIVO EMBLEM
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PivoViolet.copy(alpha = 0.36f * auraPulse),
                                ElectricBlue.copy(alpha = 0.14f * auraPulse),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRadius * auraPulse
                        ),
                        radius = maxRadius * auraPulse,
                        center = center
                    )

                    rotate(outerAngle, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(PivoViolet, ElectricBlue, GoldCoin, PivoViolet)
                            ),
                            startAngle = 0f,
                            sweepAngle = 290f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    rotate(innerAngle, pivot = center) {
                        val inset = 12.dp.toPx()
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(ElectricBlue, PivoViolet, ElectricBlue)
                            ),
                            startAngle = 35f,
                            sweepAngle = 220f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(
                                width = size.width - inset * 2f,
                                height = size.height - inset * 2f
                            ),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Text(
                    text = "PIVO",
                    color = TextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 2.5.sp,
                    modifier = Modifier.scale(coreScale)
                )
            }

            // ROTATING TAGLINES WITH DIFFERENT FONTS
            val currentTagline = taglines[taglineIndex]
            AnimatedContent(
                targetState = currentTagline,
                transitionSpec = {
                    fadeIn(animationSpec = tween(450)) togetherWith fadeOut(animationSpec = tween(350))
                },
                label = "tagline_switcher"
            ) { item ->
                Text(
                    text = item.text,
                    color = item.accentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = item.fontFamily,
                    fontStyle = item.fontStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            Text(
                text = if (isSignUpMode) "Create New Cosmic Account" else "Login with Email or Username",
                color = TextSecondary,
                fontSize = 12.sp,
                fontFamily = FontFamily.SansSerif
            )

            if (isSignUpMode) {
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
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Username (e.g. rahul)", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = signUpEmailInput,
                    onValueChange = { signUpEmailInput = it },
                    label = { Text("Email Address", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = avatarUrlInput,
                    onValueChange = { avatarUrlInput = it },
                    label = { Text("Avatar URL (Cloudinary)", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            } else {
                OutlinedTextField(
                    value = identifierInput,
                    onValueChange = { identifierInput = it },
                    label = { Text("Email ya Username (e.g. rahul)", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PivoViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Password", color = TextSecondary) },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = "Toggle Password",
                            tint = TextSecondary
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PivoViolet,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            if (!isSignUpMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val input = identifierInput.trim()
                            if (input.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    "Pehle upar Email ya Username daalo",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@clickable
                            }
                            resolveEmailFromIdentifier(
                                rawInput = input,
                                onResolved = { targetEmail ->
                                    auth.sendPasswordResetEmail(targetEmail)
                                        .addOnSuccessListener {
                                            Toast.makeText(
                                                context,
                                                "Reset link bhej diya: $targetEmail",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        .addOnFailureListener { err ->
                                            Toast.makeText(
                                                context,
                                                err.message ?: "Reset email failed",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                },
                                onError = { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LockReset,
                        contentDescription = "Reset Password",
                        tint = ElectricBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Forgot / Reset Password?",
                        color = ElectricBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    val cleanPass = passwordInput.trim()
                    if (cleanPass.length < 6) {
                        Toast.makeText(
                            context,
                            "Password kam se kam 6 characters ka daalo",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    if (isSignUpMode) {
                        val cleanEmail = signUpEmailInput.trim().lowercase(Locale.ROOT)
                        val cleanName = fullNameInput.trim().ifBlank { "PIVO Creator" }
                        val rawUser = usernameInput.trim().removePrefix("@")
                        val cleanUser = rawUser.ifBlank {
                            cleanEmail.substringBefore("@").ifBlank { "pivo_user" }
                        }
                        val cleanUserLower = cleanUser.lowercase(Locale.ROOT)

                        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
                            Toast.makeText(context, "Sahi Email daalo", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isSubmitting = true
                        auth.createUserWithEmailAndPassword(cleanEmail, cleanPass)
                            .addOnSuccessListener { authRes ->
                                val uid = authRes.user?.uid.orEmpty()
                                if (uid.isNotBlank()) {
                                    val userMap = hashMapOf(
                                        "uid" to uid,
                                        "fullName" to cleanName,
                                        "username" to cleanUser,
                                        "usernameLower" to cleanUserLower,
                                        "email" to cleanEmail,
                                        "avatarUrl" to avatarUrlInput.trim(),
                                        "coins" to 50L,
                                        "isVerified" to false,
                                        "isPrivate" to false
                                    )
                                    firestore.collection("users").document(uid).set(userMap)
                                }
                                isSubmitting = false
                                Toast.makeText(context, "Welcome @$cleanUser!", Toast.LENGTH_SHORT).show()
                                onAuthenticated()
                            }
                            .addOnFailureListener { err ->
                                isSubmitting = false
                                Toast.makeText(
                                    context,
                                    err.message ?: "Sign up failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        val rawIdentifier = identifierInput.trim()
                        if (rawIdentifier.isEmpty()) {
                            Toast.makeText(
                                context,
                                "Email ya Username daalo",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        isSubmitting = true
                        resolveEmailFromIdentifier(
                            rawInput = rawIdentifier,
                            onResolved = { resolvedEmail ->
                                auth.signInWithEmailAndPassword(resolvedEmail, cleanPass)
                                    .addOnSuccessListener {
                                        isSubmitting = false
                                        Toast.makeText(context, "Login Successful!", Toast.LENGTH_SHORT).show()
                                        onAuthenticated()
                                    }
                                    .addOnFailureListener { err ->
                                        isSubmitting = false
                                        Toast.makeText(
                                            context,
                                            err.message ?: "Galat password ya login error",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            onError = { errMsg ->
                                isSubmitting = false
                                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)
            ) {
                Text(
                    text = when {
                        isSubmitting -> "CONNECTING..."
                        isSignUpMode -> "Create PIVO Account"
                        else -> "Login to PIVO"
                    },
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                    Text(
                        text = if (isSignUpMode) "Already have account? Login" else "New here? Sign Up",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = { onAuthenticated() },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Continue",
                        color = PivoViolet,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
