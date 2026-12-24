package com.pivo.app.ui.screens

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.shadow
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
import com.pivo.app.ui.theme.TextPrimary
import com.pivo.app.ui.theme.TextSecondary
import com.pivo.app.ui.theme.VoidBlack
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val VOICE_SIGNUP_GUIDE_HI =
    "पहले अपना पूरा नाम डालें, फिर यूज़रनेम चुनें, जन्मतिथि, मोबाइल या ईमेल और जेंडर चुनें, पासवर्ड बनाएं और साइन अप दबाएं।"

private const val VOICE_LOGIN_GUIDE_HI =
    "अपना वह ईमेल डालें जिससे आपने पहले अकाउंट बनाया था। नए यूज़र हैं तो नीचे स्क्रॉल करके साइन अप पर क्लिक करें।"

private const val VOICE_LOGIN_EMAIL_HI =
    "अपना ईमेल डालें जिससे आपने पहले अकाउंट बनाया था।"

private const val VOICE_LOGIN_PASSWORD_HI =
    "अब अपना वह पासवर्ड डालें जिससे आपने अकाउंट बनाया था, और लॉग इन पर क्लिक करें।"

private const val VOICE_LOGGING_IN_HI =
    "कृपया प्रतीक्षा करें, आपका अकाउंट लॉग इन हो रहा है।"

private const val VOICE_RESET_NEED_EMAIL_HI =
    "पहले अपना वह ईमेल डालें जिससे आपने अकाउंट बनाया था।"

private const val VOICE_RESET_GUIDE_HI =
    "आपकी रीसेट लिंक आपके उस ईमेल पर भेज दी गई है जिससे आपने अकाउंट बनाया था। कृपया इनबॉक्स और स्पैम फ़ोल्डर में ज़रूर चेक कर लें।"

private data class IndianLanguageOption(
    val code: String,
    val englishName: String,
    val nativeName: String
)

@Composable
fun AuthScreen(
    repository: PivoRepository,
    initialSignUpMode: Boolean = false,
    onAuthenticated: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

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
        delay(450L)
        try {
            val snap1 = firestore.collection("pivo_users")
                .whereEqualTo("usernameLower", cleanLower)
                .limit(1)
                .get()
                .await()
            if (!snap1.isEmpty) {
                isUsernameAvailable = false
            } else {
                val snap2 = firestore.collection("pivo_users")
                    .whereEqualTo("username", cleanLower)
                    .limit(1)
                    .get()
                    .await()
                isUsernameAvailable = snap2.isEmpty
            }
        } catch (_: Exception) {
            isUsernameAvailable = null
        } finally {
            isCheckingUsername = false
        }
    }

    val welcomeTitle = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "नया अकाउंट बनाएं" else "वापसी पर स्वागत है"
        "bn" -> if (isSignUpMode) "অ্যাকাউন্ট তৈরি করুন" else "আবার স্বাগতম"
        "mr" -> if (isSignUpMode) "नवीन खाते तयार करा" else "पुन्हा स्वागत आहे"
        "te" -> if (isSignUpMode) "ఖాతా సృష్టించండి" else "తిరిగి స్వాగతం"
        "ta" -> if (isSignUpMode) "கணக்கை உருவாக்கவும்" else "மீண்டும் வரவேற்கிறோம்"
        "gu" -> if (isSignUpMode) "નવું એકાઉન્ટ બનાવો" else "ફરીથી સ્વાગત છે"
        "pa" -> if (isSignUpMode) "ਨਵਾਂ ਖਾਤਾ ਬਣਾਓ" else "ਜੀ ਆਇਆਂ ਨੂੰ"
        else -> if (isSignUpMode) "Create account" else "Welcome back"
    }

    val welcomeSubtitle = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "रील्स, पोस्ट और Pivo Coins कमाने के लिए जुड़ें" else "Pivo पर जारी रखने के लिए लॉग इन करें"
        else -> if (isSignUpMode) "Sign up to see photos, reels & earn Pivo Coins" else "Log in to continue to Pivo"
    }

    val loginButtonLabel = when (selectedLang.code) {
        "hi" -> if (isSignUpMode) "साइन अप करें" else "लॉग इन करें"
        "bn" -> if (isSignUpMode) "সাইন আপ" else "লগ ইন"
        "mr" -> if (isSignUpMode) "साइन अप करा" else "लॉग इन करा"
        "gu" -> if (isSignUpMode) "સાઇન અપ" else "લૉગ ઇન"
        "pa" -> if (isSignUpMode) "ਸਾਈਨ ਅੱਪ" else "ਲੌਗ ਇਨ"
        else -> if (isSignUpMode) "Sign up" else "Log in"
    }

    val logoEntranceScale = remember { Animatable(0.18f) }
    val logoEntranceAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(28f) }
    val titleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoEntranceAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoEntranceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            titleAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, delayMillis = 200)
            )
        }
        launch {
            titleOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 650,
                    delayMillis = 200,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pivo_logo_ambient")
    val ambientGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_glow"
    )

    val pinkMagenta = Color(0xFFEC4899)
    val neonPurple = Color(0xFF8B5CF6)
    val glassBg = Color(0xFF171126).copy(alpha = 0.72f)
    val glassBorder = Color(0xFFA855F7).copy(alpha = 0.35f)
    val inputBg = Color(0xFF100C1D).copy(alpha = 0.85f)

    fun resolveEmailFromIdentifier(
        rawInput: String,
        onResolved: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val cleaned = rawInput.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (cleaned.isEmpty()) {
            onError("Username, email ya phone daalo")
            return
        }
        if (cleaned.contains("@")) {
            onResolved(cleaned)
            return
        }

        val digitsOnly = cleaned.filter { it.isDigit() }
        if (digitsOnly.length >= 10 && digitsOnly.length == cleaned.removePrefix("+").length) {
            firestore.collection("pivo_users")
                .whereEqualTo("phone", cleaned)
                .limit(1)
                .get()
                .addOnSuccessListener { snap ->
                    val emailFromPhone = snap.documents.firstOrNull()?.getString("email").orEmpty().trim()
                    if (emailFromPhone.isNotBlank()) {
                        onResolved(emailFromPhone)
                    } else {
                        onResolved("$digitsOnly@pivo.app")
                    }
                }
                .addOnFailureListener {
                    onResolved("$digitsOnly@pivo.app")
                }
            return
        }

        firestore.collection("pivo_users")
            .whereEqualTo("usernameLower", cleaned)
            .limit(1)
            .get()
            .addOnSuccessListener { snap ->
                val email1 = snap.documents.firstOrNull()?.getString("email").orEmpty().trim()
                if (email1.isNotBlank()) {
                    onResolved(email1)
                } else {
                    firestore.collection("pivo_users")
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
                            onError(err.message ?: "Lookup failed")
                        }
                }
            }
            .addOnFailureListener { err ->
                onError(err.message ?: "Network error")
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
        firestore.collection("pivo_users")
            .whereEqualTo("usernameLower", cleanUserLower)
            .limit(1)
            .get()
            .addOnSuccessListener { snap ->
                if (!snap.isEmpty) {
                    isSubmitting = false
                    isUsernameAvailable = false
                    Toast.makeText(
                        context,
                        "@$cleanUser pehle se kisi aur ne le rakha hai! Doosra username chuno",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    firestore.collection("pivo_users")
                        .whereEqualTo("username", cleanUser)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { snap2 ->
                            if (!snap2.isEmpty) {
                                isSubmitting = false
                                isUsernameAvailable = false
                                Toast.makeText(
                                    context,
                                    "@$cleanUser pehle se kisi aur ne le rakha hai! Doosra username chuno",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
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
                                            cacheAccountSession(
                                                uid = uid,
                                                username = cleanUser,
                                                fullName = cleanName,
                                                avatarUrl = "",
                                                isVerified = false
                                            )
                                        }
                                        isSubmitting = false
                                        Toast.makeText(
                                            context,
                                            "Welcome to Pivo, @$cleanUser! +100 Coins",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onAuthenticated()
                                    }
                                    .addOnFailureListener { err ->
                                        isSubmitting = false
                                        Toast.makeText(context, err.message ?: "Sign up failed", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                        .addOnFailureListener { err ->
                            isSubmitting = false
                            Toast.makeText(context, err.message ?: "Verification error", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener { err ->
                isSubmitting = false
                Toast.makeText(context, err.message ?: "Network error", Toast.LENGTH_SHORT).show()
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        pinkMagenta.copy(alpha = 0.28f),
                        neonPurple.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.22f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.15f, size.height * 0.22f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonPurple.copy(alpha = 0.32f),
                        pinkMagenta.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.55f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.88f, size.height * 0.55f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        pinkMagenta.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.3f, size.height * 0.88f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.3f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1A0B2E))
                        .border(1.dp, neonPurple.copy(alpha = 0.55f), CircleShape)
                        .clickable {
                            triggerVoice(
                                if (isSignUpMode) VOICE_SIGNUP_GUIDE_HI else VOICE_LOGIN_GUIDE_HI
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🔊",
                        color = Color(0xFFE879F9),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Login Guide",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
                Canvas(modifier = Modifier.size(116.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                pinkMagenta.copy(alpha = 0.42f),
                                neonPurple.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            radius = (size.minDimension / 2f) * ambientGlow
                        ),
                        radius = (size.minDimension / 2f) * ambientGlow
                    )
                }

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = pinkMagenta,
                            spotColor = neonPurple
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFF472B6),
                                    Color(0xFFA855F7),
                                    Color(0xFF6366F1)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "P",
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    translationY = titleOffsetY.value
                    alpha = titleAlpha.value
                }
            ) {
                Text(
                    text = "Pivo",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "A Next-Gen Social Platform",
                    color = Color(0xFFD8B4FE),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(glassBg)
                    .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = welcomeTitle,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = welcomeSubtitle,
                        color = TextSecondary,
                        fontSize = 12.5.sp
                    )
                }

                if (isSignUpMode) {
                    OutlinedTextField(
                        value = fullNameInput,
                        onValueChange = { fullNameInput = it },
                        placeholder = { Text("Full Name (e.g. Rahul Singh)", color = TextSecondary, fontSize = 13.5.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(19.dp))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBg,
                            unfocusedContainerColor = inputBg,
                            focusedBorderColor = pinkMagenta,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { raw ->
                                usernameInput = raw.replace(" ", "")
                            },
                            placeholder = { Text("Username (e.g. rahul)", color = TextSecondary, fontSize = 13.5.sp) },
                            leadingIcon = {
                                Text("@", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            },
                            trailingIcon = {
                                when (isUsernameAvailable) {
                                    true -> Icon(Icons.Default.Check, contentDescription = "Available", tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                                    false -> Icon(Icons.Default.Close, contentDescription = "Taken", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                    null -> {}
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = inputBg,
                                unfocusedContainerColor = inputBg,
                                focusedBorderColor = when (isUsernameAvailable) {
                                    true -> Color(0xFF22C55E)
                                    false -> Color(0xFFEF4444)
                                    null -> pinkMagenta
                                },
                                unfocusedBorderColor = when (isUsernameAvailable) {
                                    true -> Color(0xFF22C55E).copy(alpha = 0.6f)
                                    false -> Color(0xFFEF4444).copy(alpha = 0.6f)
                                    null -> Color.White.copy(alpha = 0.14f)
                                },
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        if (isCheckingUsername) {
                            Text(
                                text = "Checking username...",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        } else if (isUsernameAvailable == false) {
                            Text(
                                text = "Ye username pehle se kisi aur ka hai, doosra try karo",
                                color = Color(0xFFEF4444),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        } else if (isUsernameAvailable == true) {
                            Text(
                                text = "Username available hai!",
                                color = Color(0xFF22C55E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = contactInput,
                        onValueChange = { contactInput = it },
                        placeholder = { Text("Mobile Number or Email", color = TextSecondary, fontSize = 13.5.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(19.dp))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBg,
                            unfocusedContainerColor = inputBg,
                            focusedBorderColor = pinkMagenta,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = dobInput,
                        onValueChange = { dobInput = it },
                        placeholder = { Text("Date of Birth (DD/MM/YYYY)", color = TextSecondary, fontSize = 13.5.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Cake, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(19.dp))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBg,
                            unfocusedContainerColor = inputBg,
                            focusedBorderColor = pinkMagenta,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            val selected = genderInput == g
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) PivoViolet.copy(alpha = 0.35f) else inputBg)
                                    .border(
                                        1.dp,
                                        if (selected) pinkMagenta else Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { genderInput = g }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = g,
                                    color = if (selected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = identifierInput,
                        onValueChange = { identifierInput = it },
                        placeholder = {
                            Text(
                                text = "Username, email or phone",
                                color = TextSecondary,
                                fontSize = 13.5.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User",
                                tint = TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { state ->
                                if (state.isFocused && !isSignUpMode) {
                                    triggerVoice(VOICE_LOGIN_EMAIL_HI, cooldownMs = 15_000L)
                                }
                            },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBg,
                            unfocusedContainerColor = inputBg,
                            focusedBorderColor = pinkMagenta,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    placeholder = {
                        Text(
                            text = if (isSignUpMode) "Create Password (min 6 chars)" else "Password",
                            color = TextSecondary,
                            fontSize = 13.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password",
                            tint = TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Password",
                                tint = Color(0xFFD946EF),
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
                            if (state.isFocused && !isSignUpMode) {
                                triggerVoice(VOICE_LOGIN_PASSWORD_HI, cooldownMs = 15_000L)
                            }
                        },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg,
                        focusedBorderColor = pinkMagenta,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (!isSignUpMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (isSendingReset) "Sending reset..." else "Forgot password?",
                            color = Color(0xFFE879F9),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable(enabled = !isSendingReset && !isSubmitting) {
                                val input = identifierInput.trim()
                                if (input.isEmpty()) {
                                    triggerVoice(VOICE_RESET_NEED_EMAIL_HI)
                                    Toast.makeText(context, "Pehle username ya email daalo", Toast.LENGTH_SHORT).show()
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
                                                Toast.makeText(
                                                    context,
                                                    "Reset link sent: $targetEmail (Inbox/Spam check karo)",
                                                    Toast.LENGTH_LONG
                                                ).show()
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFF472B6),
                                    Color(0xFFC084FC),
                                    Color(0xFF9333EA)
                                )
                            )
                        )
                        .clickable(enabled = !isSubmitting) {
                            val cleanPass = passwordInput.trim()
                            if (cleanPass.length < 6) {
                                Toast.makeText(context, "Password kam se kam 6 characters ka daalo", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            if (isSignUpMode) {
                                val cleanName = fullNameInput.trim()
                                val cleanUser = usernameInput.trim().removePrefix("@")
                                val cleanUserLower = cleanUser.lowercase(Locale.ROOT)
                                val cleanContact = contactInput.trim().lowercase(Locale.ROOT)
                                val cleanDob = dobInput.trim()

                                if (cleanName.isEmpty() || cleanUser.isEmpty() || cleanContact.isEmpty() || cleanDob.isEmpty()) {
                                    Toast.makeText(context, "Saari details (Name, Username, Contact, DOB) bharo", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }

                                if (cleanUserLower.length < 3) {
                                    Toast.makeText(context, "Username kam se kam 3 letters ka rakho", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }

                                if (isUsernameAvailable == false) {
                                    Toast.makeText(context, "Ye username pehle se liya ja chuka hai!", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }

                                val authEmail = if (cleanContact.contains("@")) {
                                    cleanContact
                                } else {
                                    val digits = cleanContact.filter { it.isDigit() }
                                    if (digits.length < 10) {
                                        Toast.makeText(context, "Sahi mobile number ya email daalo", Toast.LENGTH_SHORT).show()
                                        return@clickable
                                    }
                                    "$digits@pivo.app"
                                }

                                val rawPhone = if (!cleanContact.contains("@")) cleanContact else ""

                                checkUsernameUniqueAndCreateAccount(
                                    cleanName = cleanName,
                                    cleanUser = cleanUser,
                                    cleanUserLower = cleanUserLower,
                                    authEmail = authEmail,
                                    rawPhone = rawPhone,
                                    cleanDob = cleanDob,
                                    cleanPass = cleanPass
                                )
                            } else {
                                val rawIdentifier = identifierInput.trim()
                                if (rawIdentifier.isEmpty()) {
                                    triggerVoice(VOICE_RESET_NEED_EMAIL_HI)
                                    Toast.makeText(context, "Username, email ya phone daalo", Toast.LENGTH_SHORT).show()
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
                                                            val uname = doc.getString("username")
                                                                ?: resolvedEmail.substringBefore("@")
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
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                AuthGuideVoiceBar(
                    isSignUpMode = isSignUpMode,
                    externalTriggerText = voiceGuideTriggerText,
                    externalTriggerKey = voiceGuideRequestKey,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.16f)
                )
                Text(
                    text = "  OR  ",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.16f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1A1423).copy(alpha = 0.85f))
                    .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFDE047), Color(0xFFD97706))
                                )
                            )
                            .border(1.5.dp, Color(0xFFFEF08A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹",
                            color = Color(0xFF451A03),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Pivo Coins",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "100 Pivo Coins = 1 Rupee",
                                color = GoldCoin,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Earn by posting, liking, watching reels",
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = "Withdraw via UPI",
                            color = Color(0xFFD8B4FE),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                Text(
                    text = "India - 100 Coins = ₹1  |  USA - 100 Coins = $0.012",
                    color = TextSecondary,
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
                    .background(Color(0xFF141022).copy(alpha = 0.9f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                    .clickable {
                        Toast.makeText(
                            context,
                            "Enter Email/Username above or Sign up with Email",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "G",
                    color = Color(0xFF4285F4),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Continue with Google",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextSecondary, fontSize = 13.sp)) {
                        append(if (isSignUpMode) "Already have an account? " else "Don't have an account? ")
                    }
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFE879F9),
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
                    .background(Color(0xFF231B12).copy(alpha = 0.9f))
                    .border(1.dp, GoldCoin.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(GoldCoin),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pivo Coins • 100 coins = 1 rupee",
                    color = Color(0xFFFDE68A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .clickable { showLanguageDialog = true }
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🇮🇳  India • ${selectedLang.englishName} (${selectedLang.nativeName})",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select Language",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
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
                        Text(
                            text = "🇮🇳 Select Indian Language",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showLanguageDialog = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                text = {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(indianLanguages, key = { it.code }) { lang ->
                            val isSelected = lang.code == selectedLang.code
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) PivoViolet.copy(alpha = 0.25f) else VoidBlack.copy(alpha = 0.55f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) pinkMagenta else Color.White.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedLang = lang
                                        PivoAppLanguage.setLanguage(context, lang.code)
                                        showLanguageDialog = false
                                        Toast.makeText(
                                            context,
                                            "Language: ${lang.englishName} (${lang.nativeName})",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = lang.nativeName,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = lang.englishName,
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = pinkMagenta,
                                        modifier = Modifier.size(20.dp)
                                    )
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
private fun AuthGuideVoiceBar(
    isSignUpMode: Boolean,
    externalTriggerText: String?,
    externalTriggerKey: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var isReady by remember { mutableStateOf(false) }

    val defaultSpeech = if (isSignUpMode) VOICE_SIGNUP_GUIDE_HI else VOICE_LOGIN_GUIDE_HI

    val tts = remember {
        lateinit var engine: TextToSpeech
        val listener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine.setLanguage(Locale("hi", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale.US
                }
                val bestVoice = engine.voices?.firstOrNull { v ->
                    v.locale.language == "hi" && !v.isNetworkConnectionRequired &&
                        (v.name.contains("network", ignoreCase = true) ||
                            v.name.contains("hif", ignoreCase = true) ||
                            v.name.contains("default", ignoreCase = true))
                } ?: engine.voices?.firstOrNull { it.locale.language == "hi" }
                if (bestVoice != null) engine.voice = bestVoice

                engine.setSpeechRate(0.92f)
                engine.setPitch(1.0f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { isSpeaking = true }
                    override fun onDone(utteranceId: String?) { isSpeaking = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { isSpeaking = false }
                })
                isReady = true
            }
        }
        engine = try {
            TextToSpeech(context, listener, "com.google.android.tts")
        } catch (_: Exception) {
            TextToSpeech(context, listener)
        }
        engine
    }

    fun speakHindi(text: String) {
        if (!isReady) return
        tts.setSpeechRate(0.92f)
        tts.setPitch(1.0f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pivo_auth_hi")
    }

    LaunchedEffect(externalTriggerKey, isReady) {
        val msg = externalTriggerText
        if (isReady && externalTriggerKey > 0 && !msg.isNullOrBlank()) {
            speakHindi(msg)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A0B2E))
            .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable {
                if (isSpeaking) {
                    tts.stop()
                    isSpeaking = false
                } else if (!isReady) {
                    Toast.makeText(context, "आवाज़ तैयार हो रही है...", Toast.LENGTH_SHORT).show()
                } else {
                    speakHindi(defaultSpeech)
                }
            }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isSpeaking) "आवाज़ रोकें" else if (isSignUpMode) "साइन अप वॉइस गाइड" else "लॉग इन वॉइस गाइड",
            color = Color(0xFFE879F9),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (isSpeaking) "■" else "🔊",
            color = Color.White,
            fontSize = 15.sp
        )
    }
}
