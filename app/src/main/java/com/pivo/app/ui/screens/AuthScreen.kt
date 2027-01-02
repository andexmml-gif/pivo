package com.pivo.app.ui.screens

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.pivo.app.data.repository.PivoRepository
import com.pivo.app.ui.theme.CosmicSurface
import com.pivo.app.ui.theme.GoldCoin
import com.pivo.app.ui.theme.PivoViolet
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val VOICE_SIGNUP_GUIDE_HI =
    "आसान है: पहले अपना पूरा नाम लिखें, फिर यूज़रनेम, जन्मतिथि व्हील से चुनें, मोबाइल या ईमेल, जेंडर और पासवर्ड डालकर साइन अप दबाएं।"

private const val VOICE_LOGIN_GUIDE_HI =
    "अपना यूज़रनेम, मोबाइल नंबर या ईमेल लिखें और पासवर्ड डालकर लॉग इन दबाएं। नया अकाउंट चाहिए तो साइन अप पर क्लिक करें।"

private const val VOICE_LOGIN_EMAIL_HI =
    "यहाँ आप अपना यूज़रनेम, फ़ोन नंबर या ईमेल डाल सकते हैं।"

private const val VOICE_LOGIN_PASSWORD_HI =
    "अब अपना पासवर्ड डालें और लॉग इन करें।"

private const val VOICE_LOGGING_IN_HI =
    "कृपया रुकें, आपका अकाउंट लॉग इन हो रहा है।"

private const val VOICE_RESET_NEED_EMAIL_HI =
    "पहले अपना यूज़रनेम या ईमेल डालें।"

private const val VOICE_RESET_GUIDE_HI =
    "रीसेट लिंक आपके ईमेल पर भेज दी गई है। इनबॉक्स और स्पैम फ़ोल्डर चेक करें।"

private data class IndianLanguageOption(
    val code: String,
    val englishName: String,
    val nativeName: String
)

private data class AuthThemeTokens(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val inputBg: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPink: Color,
    val accentPurple: Color,
    val accentText: Color,
    val coinSurface: Color,
    val guideSurface: Color
)

private data class PivoPeopleStats(
    val liveOnline: Int = 0,
    val accountsCount: Long = 0L
)

@Composable
private fun rememberAuthThemeTokens(): AuthThemeTokens {
    val isDark = isSystemInDarkTheme()
    return remember(isDark) {
        if (isDark) {
            AuthThemeTokens(
                isDark = true,
                bg = Color(0xFF09090D),
                surface = Color(0xFF141120),
                inputBg = Color(0xFF100D1A),
                border = Color(0xFFA855F7).copy(alpha = 0.34f),
                textPrimary = Color(0xFFFAFAFA),
                textSecondary = Color(0xFFA1A1AA),
                accentPink = Color(0xFFEC4899),
                accentPurple = Color(0xFF9333EA),
                accentText = Color(0xFFFFFFFF),
                coinSurface = Color(0xFF1A1423),
                guideSurface = Color(0xFF1A0B2E)
            )
        } else {
            AuthThemeTokens(
                isDark = false,
                bg = Color(0xFFF8F7FC),
                surface = Color(0xFFFFFFFF),
                inputBg = Color(0xFFF3F1F9),
                border = Color(0xFF7C3AED).copy(alpha = 0.22f),
                textPrimary = Color(0xFF09090B),
                textSecondary = Color(0xFF52525B),
                accentPink = Color(0xFFDB2777),
                accentPurple = Color(0xFF7C3AED),
                accentText = Color(0xFFFFFFFF),
                coinSurface = Color(0xFFFFFBEB),
                guideSurface = Color(0xFFF3E8FF)
            )
        }
    }
}

@Composable
fun AuthScreen(
    repository: PivoRepository,
    initialSignUpMode: Boolean = false,
    onAuthenticated: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val tokens = rememberAuthThemeTokens()

    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }

    val indianLanguages = remember {
        listOf(
            IndianLanguageOption("en", "English", "English"),
            IndianLanguageOption("hi", "Hindi", "हिन्दी"),
            IndianLanguageOption("hinglish", "Hinglish", "Hinglish"),
            IndianLanguageOption("bn", "Bengali", "বাংলা"),
            IndianLanguageOption("mr", "Marathi", "मराठी"),
            IndianLanguageOption("te", "Telugu", "తెలుగు"),
            IndianLanguageOption("ta", "Tamil", "தமிழ்"),
            IndianLanguageOption("gu", "Gujarati", "ગુજરાતી"),
            IndianLanguageOption("ur", "Urdu", "اردو"),
            IndianLanguageOption("kn", "Kannada", "ಕನ್ನಡ"),
            IndianLanguageOption("or", "Odia", "ଓଡ଼ିଆ"),
            IndianLanguageOption("ml", "Malayalam", "മലയാളം"),
            IndianLanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ"),
            IndianLanguageOption("as", "Assamese", "অসমীয়া")
        )
    }

    var selectedLang by remember { mutableStateOf(indianLanguages[0]) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDobWheelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        PivoAppLanguage.init(context)
        val savedCode = PivoAppLanguage.currentLangCode.value
        selectedLang = indianLanguages.find { it.code == savedCode } ?: indianLanguages[0]
    }

    var isSignUpMode by remember(initialSignUpMode) { mutableStateOf(initialSignUpMode) }
    var identifierInput by remember { mutableStateOf("") }
    var fullNameInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var contactInput by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("") }
    var genderInput by remember { mutableStateOf("Male") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSendingReset by remember { mutableStateOf(false) }

    var isUsernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var isCheckingUsername by remember { mutableStateOf(false) }

    var hasSpokenSignUpGuide by remember { mutableStateOf(false) }
    var voiceGuideTriggerText by remember { mutableStateOf<String?>(null) }
    var voiceGuideRequestKey by remember { mutableStateOf(0) }
    var lastSpokenStep by remember { mutableStateOf("") }
    var lastSpokenAt by remember { mutableStateOf(0L) }

    val peopleStats = rememberPivoPeopleStats(firestore)

    fun triggerVoice(text: String, cooldownMs: Long = 0L) {
        val now = System.currentTimeMillis()
        if (cooldownMs > 0L && text == lastSpokenStep && (now - lastSpokenAt) < cooldownMs) {
            return
        }
        lastSpokenStep = text
        lastSpokenAt = now
        voiceGuideTriggerText = text
        voiceGuideRequestKey += 1
    }

    LaunchedEffect(isSignUpMode) {
        if (isSignUpMode && !hasSpokenSignUpGuide) {
            hasSpokenSignUpGuide = true
            triggerVoice(VOICE_SIGNUP_GUIDE_HI)
        }
    }

    fun cacheAccountSession(
        uid: String,
        username: String,
        fullName: String,
        avatarUrl: String,
        isVerified: Boolean
    ) {
        if (uid.isBlank()) return
        try {
            val prefs = context.getSharedPreferences("pivo_accounts_cache", Context.MODE_PRIVATE)
            val existingRaw = prefs.getString("accounts_v1", "").orEmpty()
            val existingLines = existingRaw.lines().filter { line ->
                line.isNotBlank() && !line.startsWith("$uid|")
            }
            val safeUser = username.ifBlank { "rahul" }.replace("|", "")
            val safeName = fullName.ifBlank { safeUser }.replace("|", "")
            val safeAv = avatarUrl.replace("\n", "")
            val newLine = "$uid|$safeUser|$safeName|$isVerified|$safeAv"
            val merged = (listOf(newLine) + existingLines).distinct().take(8).joinToString("\n")
            prefs.edit().putString("accounts_v1", merged).apply()
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(usernameInput, isSignUpMode) {
        if (!isSignUpMode) {
            isUsernameAvailable = null
            return@LaunchedEffect
        }
        val cleanLower = usernameInput.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (cleanLower.length < 3) {
            isUsernameAvailable = null
            isCheckingUsername = false
            return@LaunchedEffect
        }
        isCheckingUsername = true
        delay(350L)
        try {
            val mappingDoc = firestore.collection("pivo_usernames").document(cleanLower).get().await()
            if (mappingDoc.exists()) {
                isUsernameAvailable = false
            } else {
                val snap = firestore.collection("pivo_users")
                    .whereEqualTo("usernameLower", cleanLower)
                    .limit(1)
                    .get()
                    .await()
                isUsernameAvailable = snap.isEmpty
            }
        } catch (_: Exception) {
            isUsernameAvailable = null
        } finally {
            isCheckingUsername = false
        }
    }

    val welcomeTitle = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "नया अकाउंट बनाएं" else "वापसी पर स्वागत है"
        else -> if (isSignUpMode) "Create account" else "Welcome back"
    }

    val welcomeSubtitle = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "1 मिनट में जुड़ें — Reels, Chats और Pivo Coins" else "Username, Phone या Email से लॉग इन करें"
        else -> if (isSignUpMode) "Sign up in seconds to join Pivo" else "Log in with username, phone, or email"
    }

    val loginButtonLabel = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "साइन अप करें" else "लॉग इन करें"
        else -> if (isSignUpMode) "Sign up" else "Log in"
    }

    val logoEntranceScale = remember { Animatable(0.25f) }
    val logoEntranceAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(22f) }
    val titleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoEntranceAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
        launch {
            logoEntranceScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            titleAlpha.animateTo(1f, tween(durationMillis = 420, delayMillis = 90))
        }
        launch {
            titleOffsetY.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pivo_logo_ambient")
    val ambientGlow by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_glow"
    )

    fun resolveEmailFromIdentifier(
        rawInput: String,
        onResolved: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val cleaned = rawInput.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (cleaned.isEmpty()) {
            onError("Username, phone या email डालें")
            return
        }
        if (cleaned.contains("@")) {
            onResolved(cleaned)
            return
        }

        val digitsOnly = cleaned.filter { it.isDigit() }
        val isPhone = digitsOnly.length >= 10 && digitsOnly.length == cleaned.removePrefix("+").length

        firestore.collection("pivo_usernames").document(cleaned).get()
            .addOnSuccessListener { mapDoc ->
                val mappedEmail = mapDoc.getString("email").orEmpty().trim()
                if (mappedEmail.isNotBlank()) {
                    onResolved(mappedEmail)
                    return@addOnSuccessListener
                }

                if (isPhone) {
                    firestore.collection("pivo_users")
                        .whereEqualTo("phone", cleaned)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { snap ->
                            val emailFromPhone = snap.documents.firstOrNull()?.getString("email").orEmpty().trim()
                            onResolved(emailFromPhone.ifBlank { "$digitsOnly@pivo.app" })
                        }
                        .addOnFailureListener {
                            onResolved("$digitsOnly@pivo.app")
                        }
                } else {
                    firestore.collection("pivo_users")
                        .whereEqualTo("usernameLower", cleaned)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { snap ->
                            val email = snap.documents.firstOrNull()?.getString("email").orEmpty().trim()
                            if (email.isNotBlank()) {
                                onResolved(email)
                            } else {
                                onError("इस username से अकाउंट नहीं मिला — email से try करें")
                            }
                        }
                        .addOnFailureListener { err ->
                            onError(err.message ?: "Lookup failed")
                        }
                }
            }
            .addOnFailureListener {
                if (isPhone) {
                    onResolved("$digitsOnly@pivo.app")
                } else {
                    onError("Username lookup failed — email से try करें")
                }
            }
    }

    fun checkUsernameUniqueAndCreateAccount(
        cleanName: String,
        cleanUser: String,
        cleanUserLower: String,
        authEmail: String,
        rawPhone: String,
        cleanDob: String,
        cleanPass: String
    ) {
        isSubmitting = true
        firestore.collection("pivo_usernames").document(cleanUserLower).get()
            .addOnSuccessListener { mapDoc ->
                if (mapDoc.exists()) {
                    isSubmitting = false
                    isUsernameAvailable = false
                    Toast.makeText(context, "@$cleanUser पहले से लिया जा चुका है!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                auth.createUserWithEmailAndPassword(authEmail, cleanPass)
                    .addOnSuccessListener { authRes ->
                        val uid = authRes.user?.uid.orEmpty()
                        if (uid.isNotBlank()) {
                            val userMap = hashMapOf(
                                "uid" to uid,
                                "fullName" to cleanName,
                                "username" to cleanUser,
                                "usernameLower" to cleanUserLower,
                                "email" to authEmail,
                                "phone" to rawPhone,
                                "dob" to cleanDob,
                                "gender" to genderInput,
                                "bio" to "",
                                "website" to "",
                                "avatarUrl" to "",
                                "coins" to 100L,
                                "followersList" to emptyList<String>(),
                                "followingList" to emptyList<String>(),
                                "isVerified" to false,
                                "isPrivate" to false,
                                "language" to selectedLang.code,
                                "createdAt" to System.currentTimeMillis()
                            )
                            firestore.collection("pivo_usernames").document(cleanUserLower).set(
                                mapOf(
                                    "uid" to uid,
                                    "email" to authEmail,
                                    "username" to cleanUser
                                )
                            )
                            firestore.collection("pivo_users").document(uid).set(userMap)
                            firestore.collection("users").document(uid).set(
                                mapOf(
                                    "uid" to uid,
                                    "fullName" to cleanName,
                                    "username" to cleanUser,
                                    "avatarUrl" to "",
                                    "coins" to 100L,
                                    "isVerified" to false
                                ),
                                SetOptions.merge()
                            )
                            cacheAccountSession(uid, cleanUser, cleanName, "", false)
                        }
                        isSubmitting = false
                        Toast.makeText(context, "Welcome to Pivo, @$cleanUser! +100 Coins", Toast.LENGTH_SHORT).show()
                        onAuthenticated()
                    }
                    .addOnFailureListener { err ->
                        isSubmitting = false
                        Toast.makeText(context, err.message ?: "Sign up failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { err ->
                isSubmitting = false
                Toast.makeText(context, err.message ?: "Network error", Toast.LENGTH_SHORT).show()
            }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tokens.inputBg,
        unfocusedContainerColor = tokens.inputBg,
        focusedBorderColor = tokens.accentPink,
        unfocusedBorderColor = tokens.border,
        focusedTextColor = tokens.textPrimary,
        unfocusedTextColor = tokens.textPrimary
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tokens.accentPink.copy(alpha = if (tokens.isDark) 0.20f else 0.09f),
                        tokens.accentPurple.copy(alpha = if (tokens.isDark) 0.09f else 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.16f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.2f, size.height * 0.16f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.guideSurface)
                        .border(1.dp, tokens.border, CircleShape)
                        .clickable {
                            triggerVoice(if (isSignUpMode) VOICE_SIGNUP_GUIDE_HI else VOICE_LOGIN_GUIDE_HI)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🔊", fontSize = 14.sp)
                    Text("Voice Guide", color = tokens.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.graphicsLayer {
                    scaleX = logoEntranceScale.value
                    scaleY = logoEntranceScale.value
                    alpha = logoEntranceAlpha.value
                }
            ) {
                Canvas(modifier = Modifier.size(104.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                tokens.accentPink.copy(alpha = if (tokens.isDark) 0.32f else 0.16f),
                                tokens.accentPurple.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            radius = (size.minDimension / 2f) * ambientGlow
                        ),
                        radius = (size.minDimension / 2f) * ambientGlow
                    )
                }
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFF472B6), Color(0xFFA855F7), Color(0xFF6366F1))))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("P", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    translationY = titleOffsetY.value
                    alpha = titleAlpha.value
                }
            ) {
                Text("Pivo", color = tokens.textPrimary, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text("A Next-Gen Social Platform", color = tokens.accentPurple, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            PivoLivePeopleStrip(stats = peopleStats, tokens = tokens)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(welcomeTitle, color = tokens.textPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(welcomeSubtitle, color = tokens.textSecondary, fontSize = 12.5.sp)
                }

                AnimatedVisibility(
                    visible = isSignUpMode,
                    enter = fadeIn(tween(220)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) { -it / 4 },
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { -it / 4 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = fullNameInput,
                            onValueChange = { fullNameInput = it },
                            placeholder = { Text("Full Name (e.g. Rahul Singh)", color = tokens.textSecondary, fontSize = 13.5.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = tokens.textSecondary, modifier = Modifier.size(19.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { usernameInput = it.replace(" ", "") },
                                placeholder = { Text("Username (e.g. rahul)", color = tokens.textSecondary, fontSize = 13.5.sp) },
                                leadingIcon = { Text("@", color = tokens.textSecondary, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                                trailingIcon = {
                                    when (isUsernameAvailable) {
                                        true -> Icon(Icons.Default.Check, "Available", tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                                        false -> Icon(Icons.Default.Close, "Taken", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        null -> {}
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = fieldColors
                            )
                            if (isCheckingUsername) {
                                Text("Checking username...", color = tokens.textSecondary, fontSize = 11.sp)
                            } else if (isUsernameAvailable == false) {
                                Text("ये username पहले से लिया जा चुका है", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            } else if (isUsernameAvailable == true) {
                                Text("Username available है!", color = Color(0xFF22C55E), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }

                        OutlinedTextField(
                            value = contactInput,
                            onValueChange = { contactInput = it },
                            placeholder = { Text("Mobile Number or Email", color = tokens.textSecondary, fontSize = 13.5.sp) },
                            leadingIcon = { Icon(Icons.Default.Email, null, tint = tokens.textSecondary, modifier = Modifier.size(19.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.inputBg)
                                .border(
                                    1.dp,
                                    if (dobInput.isNotBlank()) tokens.accentPurple.copy(alpha = 0.55f) else tokens.border,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { showDobWheelDialog = true }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Cake, "DOB", tint = tokens.textSecondary, modifier = Modifier.size(19.dp))
                                Text(
                                    text = dobInput.ifBlank { "DOB Wheel (Year • Month • Day)" },
                                    color = if (dobInput.isBlank()) tokens.textSecondary else tokens.textPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (dobInput.isBlank()) FontWeight.Normal else FontWeight.SemiBold
                                )
                            }
                            Icon(Icons.Default.KeyboardArrowDown, "Pick DOB", tint = tokens.accentPurple, modifier = Modifier.size(18.dp))
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Male", "Female", "Other").forEach { g ->
                                val selected = genderInput == g
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) tokens.accentPurple.copy(alpha = 0.24f) else tokens.inputBg)
                                        .border(1.dp, if (selected) tokens.accentPink else tokens.border, RoundedCornerShape(10.dp))
                                        .clickable { genderInput = g }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = g,
                                        color = if (selected) tokens.textPrimary else tokens.textSecondary,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isSignUpMode) {
                    OutlinedTextField(
                        value = identifierInput,
                        onValueChange = { identifierInput = it },
                        placeholder = { Text("Username, phone or email", color = tokens.textSecondary, fontSize = 13.5.sp) },
                        leadingIcon = { Icon(Icons.Default.Person, "User", tint = tokens.textSecondary, modifier = Modifier.size(19.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { state ->
                                if (state.isFocused) triggerVoice(VOICE_LOGIN_EMAIL_HI, cooldownMs = 15_000L)
                            },
                        colors = fieldColors
                    )
                }

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    placeholder = {
                        Text(
                            if (isSignUpMode) "Create Password (min 6 chars)" else "Password",
                            color = tokens.textSecondary,
                            fontSize = 13.5.sp
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Lock, "Password", tint = tokens.textSecondary, modifier = Modifier.size(19.dp)) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Password",
                                tint = tokens.accentPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            if (state.isFocused && !isSignUpMode) triggerVoice(VOICE_LOGIN_PASSWORD_HI, cooldownMs = 15_000L)
                        },
                    colors = fieldColors
                )

                if (!isSignUpMode) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text(
                            text = if (isSendingReset) "Sending reset..." else "Forgot password?",
                            color = tokens.accentPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable(enabled = !isSendingReset && !isSubmitting) {
                                val input = identifierInput.trim()
                                if (input.isEmpty()) {
                                    triggerVoice(VOICE_RESET_NEED_EMAIL_HI)
                                    Toast.makeText(context, "पहले username या email डालें", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }
                                isSendingReset = true
                                resolveEmailFromIdentifier(
                                    rawInput = input,
                                    onResolved = { targetEmail ->
                                        auth.sendPasswordResetEmail(targetEmail)
                                            .addOnSuccessListener {
                                                isSendingReset = false
                                                triggerVoice(VOICE_RESET_GUIDE_HI)
                                                Toast.makeText(context, "Reset link sent: $targetEmail", Toast.LENGTH_LONG).show()
                                            }
                                            .addOnFailureListener { err ->
                                                isSendingReset = false
                                                Toast.makeText(context, err.message ?: "Reset failed", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    onError = { msg ->
                                        isSendingReset = false
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        )
                    }
                }

                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()
                val ctaScale by animateFloatAsState(
                    targetValue = if (ctaPressed) 0.95f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "cta_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .graphicsLayer { scaleX = ctaScale; scaleY = ctaScale }
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFF472B6), Color(0xFFC084FC), tokens.accentPurple)))
                        .clickable(interactionSource = ctaInteraction, indication = null, enabled = !isSubmitting) {
                            val cleanPass = passwordInput.trim()
                            if (cleanPass.length < 6) {
                                Toast.makeText(context, "Password कम से कम 6 characters का डालें", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            if (isSignUpMode) {
                                val cleanName = fullNameInput.trim()
                                val cleanUser = usernameInput.trim().removePrefix("@")
                                val cleanUserLower = cleanUser.lowercase(Locale.ROOT)
                                val cleanContact = contactInput.trim().lowercase(Locale.ROOT)
                                val cleanDob = dobInput.trim()

                                if (cleanName.isEmpty() || cleanUser.isEmpty() || cleanContact.isEmpty() || cleanDob.isEmpty()) {
                                    Toast.makeText(context, "Name, Username, Contact और DOB भरें", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }
                                if (cleanUserLower.length < 3 || isUsernameAvailable == false) {
                                    Toast.makeText(context, "सही और available username चुनें", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }
                                val authEmail = if (cleanContact.contains("@")) {
                                    cleanContact
                                } else {
                                    val digits = cleanContact.filter { it.isDigit() }
                                    if (digits.length < 10) {
                                        Toast.makeText(context, "सही mobile number या email डालें", Toast.LENGTH_SHORT).show()
                                        return@clickable
                                    }
                                    "$digits@pivo.app"
                                }
                                val rawPhone = if (!cleanContact.contains("@")) cleanContact else ""

                                checkUsernameUniqueAndCreateAccount(
                                    cleanName, cleanUser, cleanUserLower, authEmail, rawPhone, cleanDob, cleanPass
                                )
                            } else {
                                val rawIdentifier = identifierInput.trim()
                                if (rawIdentifier.isEmpty()) {
                                    triggerVoice(VOICE_RESET_NEED_EMAIL_HI)
                                    Toast.makeText(context, "Username, phone या email डालें", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }
                                isSubmitting = true
                                triggerVoice(VOICE_LOGGING_IN_HI)
                                resolveEmailFromIdentifier(
                                    rawInput = rawIdentifier,
                                    onResolved = { resolvedEmail ->
                                        auth.signInWithEmailAndPassword(resolvedEmail, cleanPass)
                                            .addOnSuccessListener { authRes ->
                                                val signedUid = authRes.user?.uid.orEmpty()
                                                if (signedUid.isNotBlank()) {
                                                    firestore.collection("pivo_users").document(signedUid).get()
                                                        .addOnSuccessListener { doc ->
                                                            val uname = doc.getString("username") ?: resolvedEmail.substringBefore("@")
                                                            val fname = doc.getString("fullName") ?: uname
                                                            val av = doc.getString("avatarUrl") ?: ""
                                                            val ver = doc.getBoolean("isVerified") == true
                                                            cacheAccountSession(signedUid, uname, fname, av, ver)
                                                        }
                                                }
                                                isSubmitting = false
                                                Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
                                                onAuthenticated()
                                            }
                                            .addOnFailureListener { err ->
                                                isSubmitting = false
                                                Toast.makeText(context, err.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    onError = { errMsg ->
                                        isSubmitting = false
                                        Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSubmitting) "Please wait..." else loginButtonLabel,
                        color = tokens.accentText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                AuthGuideVoiceBar(
                    isSignUpMode = isSignUpMode,
                    externalTriggerText = voiceGuideTriggerText,
                    externalTriggerKey = voiceGuideRequestKey,
                    tokens = tokens
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = tokens.border)
                Text("  OR  ", color = tokens.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                HorizontalDivider(modifier = Modifier.weight(1f), color = tokens.border)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(tokens.coinSurface)
                    .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("₹", color = Color(0xFF451A03), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pivo Coins", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("100 Coins = ₹1", color = Color(0xFFB45309), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Earn by posting, liking, watching reels", color = tokens.textSecondary, fontSize = 11.5.sp)
                        Text("Withdraw via UPI", color = tokens.accentPurple, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
                HorizontalDivider(color = tokens.border)
                Text(
                    text = "India - 100 Coins = ₹1  |  USA - 100 Coins = $0.012",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, RoundedCornerShape(12.dp))
                    .clickable {
                        Toast.makeText(context, "Enter Username/Phone/Email above or Sign up", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("G", color = Color(0xFF4285F4), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Continue with Google", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = tokens.textSecondary, fontSize = 13.sp)) {
                        append(if (isSignUpMode) "Already have an account? " else "Don't have an account? ")
                    }
                    withStyle(
                        SpanStyle(
                            color = tokens.accentPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(if (isSignUpMode) "Log in" else "Sign up")
                    }
                },
                modifier = Modifier.clickable { isSignUpMode = !isSignUpMode }
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.coinSurface)
                    .border(1.dp, GoldCoin.copy(alpha = 0.5f), CircleShape)
                    .clickable { showLanguageDialog = true }
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🇮🇳  India • ${selectedLang.englishName} (${selectedLang.nativeName})",
                    color = tokens.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Default.KeyboardArrowDown, "Select Language", tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
            }
        }

        if (showDobWheelDialog) {
            PivoWheelDatePickerDialog(
                initialDob = dobInput,
                tokens = tokens,
                onDismiss = { showDobWheelDialog = false },
                onConfirm = { picked ->
                    dobInput = picked
                    showDobWheelDialog = false
                }
            )
        }

        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                containerColor = CosmicSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🇮🇳 Select Indian Language", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showLanguageDialog = false }) {
                            Icon(Icons.Default.Close, "Close", tint = Color(0xFFA1A1AA))
                        }
                    }
                },
                text = {
                    LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(indianLanguages, key = { it.code }) { lang ->
                            val isSelected = lang.code == selectedLang.code
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PivoViolet.copy(alpha = 0.25f) else Color(0xFF09090D).copy(alpha = 0.6f))
                                    .border(1.dp, if (isSelected) Color(0xFFEC4899) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedLang = lang
                                        PivoAppLanguage.setLanguage(context, lang.code)
                                        showLanguageDialog = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(lang.nativeName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(lang.englishName, color = Color(0xFFA1A1AA), fontSize = 12.sp)
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.Check, "Selected", tint = Color(0xFFEC4899), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text("Close", color = PivoViolet, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun PivoLivePeopleStrip(
    stats: PivoPeopleStats,
    tokens: AuthThemeTokens,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatPill("Live", stats.liveOnline.toString(), Color(0xFF22C55E), tokens, Modifier.weight(1f))
        StatPill("People", formatCompactCount(stats.accountsCount), tokens.accentPurple, tokens, Modifier.weight(1f))
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    dotColor: Color,
    tokens: AuthThemeTokens,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
            Text(value, color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(label, color = tokens.textSecondary, fontSize = 11.sp)
    }
}

private fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 1_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0)
    else -> count.toString()
}

@Composable
private fun rememberPivoPeopleStats(firestore: FirebaseFirestore): PivoPeopleStats {
    var stats by remember { mutableStateOf(PivoPeopleStats()) }

    DisposableEffect(firestore) {
        val metricsReg = firestore.collection("pivo_metrics").document("stats")
            .addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    val count = doc.getLong("totalAccounts") ?: doc.getLong("accountsCount") ?: stats.accountsCount
                    stats = stats.copy(accountsCount = count)
                }
            }

        val cutoff = System.currentTimeMillis() - 120_000L
        val presenceReg = firestore.collection("pivo_presence")
            .whereGreaterThan("lastSeen", cutoff)
            .addSnapshotListener { snap, _ ->
                if (snap != null) stats = stats.copy(liveOnline = snap.size())
            }

        onDispose {
            metricsReg.remove()
            presenceReg.remove()
        }
    }
    return stats
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PivoWheelDatePickerDialog(
    initialDob: String,
    tokens: AuthThemeTokens,
    onDismiss: () -> Unit,
    onConfirm: (formattedDdMmYyyy: String) -> Unit
) {
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val years = remember { (currentYear downTo 1960).toList() }
    val months = remember { listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec") }

    val parts = initialDob.split("/")
    val initDay = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(1, 31) ?: 1
    val initMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 1
    val initYear = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1960, currentYear) ?: (currentYear - 17)

    var selectedYear by remember { mutableStateOf(initYear) }
    var selectedMonth by remember { mutableStateOf(initMonth) }
    var selectedDay by remember { mutableStateOf(initDay) }

    val maxDaysInMonth = remember(selectedYear, selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    LaunchedEffect(maxDaysInMonth) {
        if (selectedDay > maxDaysInMonth) selectedDay = maxDaysInMonth
    }
    val days = remember(maxDaysInMonth) { (1..maxDaysInMonth).toList() }

    val yearState = rememberLazyListState(years.indexOf(selectedYear).coerceAtLeast(0))
    val monthState = rememberLazyListState((selectedMonth - 1).coerceAtLeast(0))
    val dayState = rememberLazyListState((selectedDay - 1).coerceAtLeast(0))

    LaunchedEffect(yearState.firstVisibleItemIndex) {
        years.getOrNull(yearState.firstVisibleItemIndex)?.let { selectedYear = it }
    }
    LaunchedEffect(monthState.firstVisibleItemIndex) {
        selectedMonth = (monthState.firstVisibleItemIndex + 1).coerceIn(1, 12)
    }
    LaunchedEffect(dayState.firstVisibleItemIndex, days) {
        days.getOrNull(dayState.firstVisibleItemIndex)?.let { selectedDay = it }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surface,
        title = {
            Column {
                Text("Select Date of Birth", color = tokens.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Year • Month • Day scroll करें", color = tokens.textSecondary, fontSize = 12.sp)
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.inputBg)
                    .border(1.dp, tokens.border, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(tokens.accentPurple.copy(alpha = 0.14f))
                        .border(1.dp, tokens.accentPurple.copy(alpha = 0.35f))
                )
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    LazyColumn(
                        state = yearState,
                        flingBehavior = rememberSnapFlingBehavior(yearState),
                        modifier = Modifier.weight(1.1f).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(years) { y ->
                            val active = y == selectedYear
                            Box(modifier = Modifier.height(42.dp).clickable { selectedYear = y }, contentAlignment = Alignment.Center) {
                                Text(y.toString(), color = if (active) tokens.textPrimary else tokens.textSecondary, fontSize = if (active) 16.sp else 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    LazyColumn(
                        state = monthState,
                        flingBehavior = rememberSnapFlingBehavior(monthState),
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(months.size) { idx ->
                            val active = (idx + 1) == selectedMonth
                            Box(modifier = Modifier.height(42.dp).clickable { selectedMonth = idx + 1 }, contentAlignment = Alignment.Center) {
                                Text(months[idx], color = if (active) tokens.textPrimary else tokens.textSecondary, fontSize = if (active) 16.sp else 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    LazyColumn(
                        state = dayState,
                        flingBehavior = rememberSnapFlingBehavior(dayState),
                        modifier = Modifier.weight(0.8f).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(days) { d ->
                            val active = d == selectedDay
                            Box(modifier = Modifier.height(42.dp).clickable { selectedDay = d }, contentAlignment = Alignment.Center) {
                                Text(d.toString().padStart(2, '0'), color = if (active) tokens.textPrimary else tokens.textSecondary, fontSize = if (active) 16.sp else 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    "${selectedDay.toString().padStart(2, '0')}/${selectedMonth.toString().padStart(2, '0')}/$selectedYear"
                )
            }) {
                Text("Confirm", color = tokens.accentPurple, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.textSecondary) }
        }
    )
}

@Composable
private fun AuthGuideVoiceBar(
    isSignUpMode: Boolean,
    externalTriggerText: String?,
    externalTriggerKey: Int,
    tokens: AuthThemeTokens,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var isReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    val defaultSpeech = if (isSignUpMode) VOICE_SIGNUP_GUIDE_HI else VOICE_LOGIN_GUIDE_HI

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        val listener = TextToSpeech.OnInitListener { status ->
            val current = engine ?: return@OnInitListener
            if (status == TextToSpeech.SUCCESS) {
                val res = current.setLanguage(Locale("hi", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    current.language = Locale.US
                }
                current.setSpeechRate(0.92f)
                current.setPitch(1.0f)
                current.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { isSpeaking = true }
                    override fun onDone(utteranceId: String?) { isSpeaking = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { isSpeaking = false }
                })
                isReady = true
                ttsEngine = current
            }
        }
        engine = try {
            TextToSpeech(context.applicationContext, listener, "com.google.android.tts")
        } catch (_: Exception) {
            TextToSpeech(context.applicationContext, listener)
        }
        onDispose {
            isReady = false
            ttsEngine = null
            engine?.stop()
            engine?.shutdown()
        }
    }

    LaunchedEffect(externalTriggerKey, isReady) {
        val msg = externalTriggerText
        val engine = ttsEngine
        if (isReady && engine != null && externalTriggerKey > 0 && !msg.isNullOrBlank()) {
            engine.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "pivo_auth_hi")
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.guideSurface)
            .border(1.dp, tokens.border, RoundedCornerShape(12.dp))
            .clickable {
                val engine = ttsEngine
                if (isSpeaking && engine != null) {
                    engine.stop()
                    isSpeaking = false
                } else if (!isReady || engine == null) {
                    Toast.makeText(context, "आवाज़ तैयार हो रही है...", Toast.LENGTH_SHORT).show()
                } else {
                    engine.speak(defaultSpeech, TextToSpeech.QUEUE_FLUSH, null, "pivo_auth_hi")
                }
            }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isSpeaking) "आवाज़ रोकें" else if (isSignUpMode) "साइन अप वॉइस गाइड" else "लॉग इन वॉइस गाइड",
            color = tokens.accentPurple,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(text = if (isSpeaking) "■" else "🔊", color = tokens.textPrimary, fontSize = 15.sp)
    }
}
