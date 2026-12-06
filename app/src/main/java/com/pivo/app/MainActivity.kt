package com.pivo.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle // <--- YE LINE MISSING THI, AB ADD KAR DI HAI
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// ==========================================
// 1. THEME & COLORS
// ==========================================
val VoidBlack = Color(0xFF07060C)
val CosmicSurface = Color(0xFF110F1D)
val CosmicCard = Color(0xFF1A162C)
val PivoViolet = Color(0xFF8B3DFF)
val PivoMagenta = Color(0xFFE02478)
val ElectricBlue = Color(0xFF29D3FF)
val GoldCoin = Color(0xFFFFD166)
val TextPrimary = Color(0xFFF2F0FF)
val TextSecondary = Color(0xFF8F8AA6)

@Composable
fun PivoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PivoViolet, secondary = PivoMagenta,
            background = VoidBlack, surface = CosmicSurface,
            onBackground = TextPrimary, onSurface = TextPrimary
        ),
        content = content
    )
}

// ==========================================
// 2. DATA MODELS
// ==========================================
data class PivoUser(
    @DocumentId val uid: String = "", val username: String = "", val fullName: String = "",
    val bio: String = "", val avatarUrl: String = "", val coins: Long = 0L,
    val isVerified: Boolean = false, val followersList: List<String> = emptyList(),
    val followingList: List<String> = emptyList(), val spinDate: String = "", val dailySpinsUsed: Long = 0L
)

data class Post(
    @DocumentId val id: String = "", val authorUsername: String = "", val authorAvatar: String = "",
    val authorVerified: Boolean = false, val mediaUrl: String = "", val caption: String = "",
    val location: String = "", @ServerTimestamp val createdAt: Date? = null,
    val likeCount: Long = 0L, val commentCount: Long = 0L, val isReel: Boolean = false
)

data class ChatMessage(
    @DocumentId val id: String = "", val senderId: String = "", val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 3. MEGA VIEWMODEL (All Logic Here)
// ==========================================
class MegaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // States
    val isLoggedIn = MutableStateFlow(auth.currentUser != null)
    val currentUser = MutableStateFlow<PivoUser?>(null)
    val posts = MutableStateFlow<List<Post>>(emptyList())
    val chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val spinResult = MutableStateFlow<Int?>(null)
    val errorMessage = MutableStateFlow<String?>(null)
    val isLoading = MutableStateFlow(false)

    init { if (isLoggedIn.value) listenToData() }

    private fun listenToData() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("pivo_users").document(uid).addSnapshotListener { snap, _ ->
            currentUser.value = snap?.toObject(PivoUser::class.java)
        }
        db.collection("pivo_posts").orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
            .addSnapshotListener { snap, _ ->
                posts.value = snap?.documents?.mapNotNull { it.toObject(Post::class.java) } ?: emptyList()
            }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                auth.signInWithEmailAndPassword(email, pass).await()
                isLoggedIn.value = true
                listenToData()
                onSuccess()
            } catch (e: Exception) { errorMessage.value = e.message }
            isLoading.value = false
        }
    }

    fun signUp(email: String, pass: String, username: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val res = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = res.user?.uid ?: return@launch
                val newUser = PivoUser(uid = uid, username = username, fullName = username)
                db.collection("pivo_users").document(uid).set(newUser).await()
                isLoggedIn.value = true
                listenToData()
                onSuccess()
            } catch (e: Exception) { errorMessage.value = e.message }
            isLoading.value = false
        }
    }

    fun performSpin() {
        val uid = auth.currentUser?.uid ?: return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        viewModelScope.launch {
            try {
                db.runTransaction { txn ->
                    val ref = db.collection("pivo_users").document(uid)
                    val snap = txn.get(ref)
                    var used = (snap.getLong("dailySpinsUsed") ?: 0L).toInt()
                    if (snap.getString("spinDate") != today) used = 0
                    if (used >= 2) throw Exception("Aaj ke 2 spins ho gaye!")
                    
                    val reward = listOf(25, 30, 40, 50, 75, 100).random()
                    txn.update(ref, mapOf("coins" to (snap.getLong("coins") ?: 0L) + reward, "spinDate" to today, "dailySpinsUsed" to (used + 1)))
                    reward
                }.await().let { spinResult.value = it }
            } catch (e: Exception) { errorMessage.value = e.message }
        }
    }

    fun uploadPost(context: Context, uri: Uri, caption: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                // 1. Upload to Cloudinary
                val client = OkHttpClient.Builder().connectTimeout(60, TimeUnit.SECONDS).build()
                val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: throw Exception("File error")
                
                val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("upload_preset", "pivo_unsigned")
                    .addFormDataPart("folder", "pivo_posts")
                    .addFormDataPart("file", "post.jpg", bytes.toRequestBody("image/*".toMediaTypeOrNull()))
                    .build()

                val req = Request.Builder().url("https://api.cloudinary.com/v1_1/dplj9h9e6/auto/upload").post(body).build()
                val resp = client.newCall(req).execute().body?.string()
                val secureUrl = JSONObject(resp ?: "").getString("secure_url")

                // 2. Save to Firestore
                val uid = auth.currentUser?.uid ?: ""
                val newPost = hashMapOf(
                    "authorId" to uid, "authorUsername" to (currentUser.value?.username ?: "user"),
                    "authorAvatar" to (currentUser.value?.avatarUrl ?: ""), "mediaUrl" to secureUrl,
                    "caption" to caption, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "likeCount" to 0, "commentCount" to 0, "isReel" to false
                )
                db.collection("pivo_posts").add(newPost).await()

                // 3. Grant Coins (Transaction)
                db.runTransaction { txn ->
                    val uRef = db.collection("pivo_users").document(uid)
                    val uSnap = txn.get(uRef)
                    val now = System.currentTimeMillis()
                    val last = uSnap.getLong("lastUploadAt") ?: 0L
                    if (now - last < 10000) throw Exception("10 sec cooldown. Ruko!")
                    txn.update(uRef, "coins", (uSnap.getLong("coins") ?: 0L) + 25, "lastUploadAt", now)
                }.await()

            } catch (e: Exception) { errorMessage.value = e.message }
            isLoading.value = false
        }
    }

    fun sendMessage(roomId: String, text: String) {
        val uid = auth.currentUser?.uid ?: return
        val msg = ChatMessage(senderId = uid, text = text)
        db.collection("pivo_chats").document(roomId).collection("messages").add(msg)
    }

    fun listenToChat(roomId: String) {
        db.collection("pivo_chats").document(roomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                chatMessages.value = snap?.documents?.mapNotNull { it.toObject(ChatMessage::class.java) } ?: emptyList()
            }
    }

    fun clearError() { errorMessage.value = null }
    fun clearSpin() { spinResult.value = null }
}

// ==========================================
// 4. MAIN ACTIVITY & NAVIGATION
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PivoTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
                    val navController = rememberNavController()
                    val viewModel: MegaViewModel = viewModel()
                    val loggedIn by viewModel.isLoggedIn.collectAsState()

                    NavHost(navController = navController, startDestination = if (loggedIn) "main" else "auth") {
                        composable("auth") { AuthScreen(viewModel) { navController.navigate("main") { popUpTo("auth") { inclusive = true } } } }
                        composable("main") { MainScaffold(viewModel) }
                    }

                    // Global Error/Spin Dialogs
                    val error by viewModel.errorMessage.collectAsState()
                    if (error != null) {
                        AlertDialog(onDismissRequest = { viewModel.clearError() }, containerColor = CosmicSurface,
                            title = { Text("Error", color = TextPrimary) }, text = { Text(error!!, color = TextSecondary) },
                            confirmButton = { TextButton(onClick = { viewModel.clearError() }) { Text("Ok", color = PivoViolet) } })
                    }
                    val spin by viewModel.spinResult.collectAsState()
                    if (spin != null) {
                        AlertDialog(onDismissRequest = { viewModel.clearSpin() }, containerColor = CosmicSurface,
                            title = { Text("🎉 Congrats", color = TextPrimary) }, text = { Text("Tumne $spin Coins jeete!", color = GoldCoin) },
                            confirmButton = { TextButton(onClick = { viewModel.clearSpin() }) { Text("Ok", color = PivoViolet) } })
                    }
                }
            }
        }
    }
}

@Composable
fun MainScaffold(viewModel: MegaViewModel) {
    val subNav = rememberNavController()
    val tabs = listOf(
        Triple("Home", Icons.Default.Home, "home"), Triple("Explore", Icons.Default.Search, "explore"),
        Triple("Create", Icons.Default.AddBox, "camera"), Triple("Chat", Icons.Default.Chat, "chat"),
        Triple("Profile", Icons.Default.Person, "profile")
    )
    val backStack by subNav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"

    Scaffold(
        containerColor = VoidBlack,
        bottomBar = {
            NavigationBar(containerColor = CosmicSurface) {
                tabs.forEach { (label, icon, route) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = { if (currentRoute != route) subNav.navigate(route) { popUpTo("home") { saveState = true }; launchSingleTop = true } },
                        icon = { Icon(icon, label) }, label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = PivoViolet, selectedTextColor = PivoViolet, unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary, indicatorColor = Color.Transparent)
                    )
                }
            }
        }
    ) { pad ->
        NavHost(navController = subNav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(viewModel) }
            composable("explore") { ExploreScreen() }
            composable("camera") { UploadScreen(viewModel) }
            composable("chat") { ChatListScreen(viewModel, subNav) }
            composable("chat_room/{roomId}") { back -> ChatRoomScreen(viewModel, back.arguments?.getString("roomId") ?: "") }
            composable("profile") { ProfileScreen(viewModel) }
        }
    }
}

// ==========================================
// 5. ALL SCREENS
// ==========================================

@Composable
fun AuthScreen(vm: MegaViewModel, onSuccess: () -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var uname by remember { mutableStateOf("") }
    val loading by vm.isLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Pivo", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, style = TextStyle(brush = Brush.linearGradient(listOf(PivoViolet, PivoMagenta))))
        Spacer(Modifier.height(30.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
        if (!isLogin) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = uname, onValueChange = { uname = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = { if (isLogin) vm.login(email, pass, onSuccess) else vm.signUp(email, pass, uname, onSuccess) }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)) {
            if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp)) else Text(if (isLogin) "Login" else "Sign Up")
        }
        TextButton(onClick = { isLogin = !isLogin }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(if (isLogin) "Create account" else "Already have account?", color = TextSecondary)
        }
    }
}

@Composable
fun HomeScreen(vm: MegaViewModel) {
    val posts by vm.posts.collectAsState()
    val user by vm.currentUser.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { PivoTopBar() }
        item { StoryRow(user) }
        items(posts) { post -> PostCard(post) }
    }
}

@Composable
fun UploadScreen(vm: MegaViewModel) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val loading by vm.isLoading.collectAsState()
    
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> selectedUri = uri }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("New Post", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        
        Box(modifier = Modifier.fillMaxWidth().height(300.dp).background(CosmicCard, RoundedCornerShape(16.dp)).clickable { picker.launch("image/*") }, contentAlignment = Alignment.Center) {
            if (selectedUri != null) AsyncImage(model = selectedUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)))
            else Icon(Icons.Default.AddAPhoto, null, tint = TextSecondary, modifier = Modifier.size(50.dp))
        }
        
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(value = caption, onValueChange = { caption = it }, placeholder = { Text("Write a caption...") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
        
        Spacer(Modifier.height(20.dp))
        Button(onClick = { selectedUri?.let { vm.uploadPost(context, it, caption); selectedUri = null; caption = "" } }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = PivoViolet), enabled = !loading) {
            if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp)) else Text("Upload Post (+25 Coins)")
        }
    }
}

@Composable
fun ChatListScreen(vm: MegaViewModel, nav: NavHostController) {
    val user by vm.currentUser.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))
        // Dummy chat room list
        repeat(5) { index ->
            Row(modifier = Modifier.fillMaxWidth().clickable { nav.navigate("chat_room/room_$index") }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(model = "https://picsum.photos/100?random=$index", contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(50.dp).clip(CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("User $index", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Tap to chat...", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ChatRoomScreen(vm: MegaViewModel, roomId: String) {
    val messages by vm.chatMessages.collectAsState()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(roomId) { vm.listenToChat(roomId) }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(messages) { msg ->
                Box(modifier = Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(msg.text, color = Color.White, modifier = Modifier.background(PivoViolet, RoundedCornerShape(12.dp)).padding(12.dp))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message...") }, colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
            IconButton(onClick = { if (text.isNotBlank()) { vm.sendMessage(roomId, text); text = "" } }) {
                Icon(Icons.Default.Send, null, tint = PivoViolet)
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: MegaViewModel) {
    val user by vm.currentUser.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(user?.username ?: "Username", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.Menu, null, tint = TextPrimary)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = user?.avatarUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(90.dp).clip(CircleShape).border(2.dp, PivoViolet, CircleShape).background(CosmicCard))
            Spacer(modifier = Modifier.width(20.dp))
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("Posts", "12"); StatItem("Followers", "${user?.followersList?.size ?: 0}"); StatItem("Following", "${user?.followingList?.size ?: 0}")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(user?.fullName ?: "Name", color = TextPrimary, fontWeight = FontWeight.Bold)
            Text("🪙 ${user?.coins ?: 0} Pivo Coins", color = GoldCoin, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {}, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface)) { Text("Edit Profile", color = TextPrimary) }
            Button(onClick = { vm.performSpin() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = PivoViolet)) { Text("🎰 Spin & Earn", color = Color.White) }
        }
        TabRow(selectedTabIndex = selectedTab, containerColor = VoidBlack, contentColor = PivoViolet) {
            listOf("Posts", "Reels", "Saved").forEachIndexed { index, title -> Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) }) }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(2.dp), modifier = Modifier.fillMaxSize()) {
            items(12) { index -> AsyncImage(model = "https://picsum.photos/400?random=prof$index", contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.aspectRatio(1f).background(CosmicCard)) }
        }
    }
}

@Composable
fun ExploreScreen() {
    val filters = listOf("For You", "Trending", "Audio", "People")
    var selectedFilter by remember { mutableStateOf("For You") }

    Column(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("Search Pivo", color = TextSecondary) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSecondary) }, modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CosmicSurface, unfocusedContainerColor = CosmicSurface))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters.size) { index ->
                val filter = filters[index]
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(if (selectedFilter == filter) PivoViolet else CosmicSurface).padding(horizontal = 16.dp, vertical = 8.dp).clickable { selectedFilter = filter }) {
                    Text(filter, color = if (selectedFilter == filter) Color.White else TextSecondary)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(15) { index -> AsyncImage(model = "https://picsum.photos/400?random=$index", contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.aspectRatio(1f).background(CosmicCard)) }
        }
    }
}

// ==========================================
// 6. COMPONENTS
// ==========================================
@Composable
fun PivoTopBar() {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Pivo", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, style = TextStyle(brush = Brush.linearGradient(listOf(PivoViolet, PivoMagenta))))
        Row { Icon(Icons.Default.FavoriteBorder, null, tint = TextPrimary); Spacer(Modifier.width(16.dp)); Icon(Icons.Default.Send, null, tint = TextPrimary) }
    }
}

@Composable
fun StoryRow(user: PivoUser?) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(68.dp).border(2.dp, TextSecondary, CircleShape).padding(4.dp).clip(CircleShape).background(Color.DarkGray)) {
                    AsyncImage(model = user?.avatarUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(modifier = Modifier.align(Alignment.BottomEnd).size(20.dp).background(PivoViolet, CircleShape).border(2.dp, VoidBlack, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                }
                Spacer(modifier = Modifier.height(4.dp)); Text("Your story", fontSize = 11.sp, color = TextSecondary)
            }
        }
        items(5) { index ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(68.dp).border(2.dp, Brush.linearGradient(listOf(PivoViolet, PivoMagenta)), CircleShape).padding(4.dp).clip(CircleShape)) {
                    AsyncImage(model = "https://picsum.photos/100?random=$index", contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.height(4.dp)); Text("user_$index", fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}

@Composable
fun PostCard(post: Post) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = post.authorAvatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(36.dp).clip(CircleShape).background(CosmicCard))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(post.authorUsername, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    if (post.authorVerified) { Spacer(Modifier.width(4.dp)); Icon(Icons.Default.Verified, null, tint = ElectricBlue, modifier = Modifier.size(14.dp)) }
                }
                Text(post.location.ifBlank { "Pivo Universe" }, color = TextSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Default.MoreVert, null, tint = TextSecondary)
        }
        AsyncImage(model = post.mediaUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(380.dp).padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp)).background(CosmicCard))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Favorite, null, tint = PivoMagenta, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(4.dp)); Text("${post.likeCount}", color = TextPrimary, fontSize = 12.sp)
            Spacer(Modifier.width(16.dp)); Icon(Icons.Default.ChatBubbleOutline, null, tint = TextPrimary)
            Spacer(Modifier.width(4.dp)); Text("${post.commentCount}", color = TextPrimary, fontSize = 12.sp)
            Spacer(modifier = Modifier.weight(1f)); Icon(Icons.Default.BookmarkBorder, null, tint = TextPrimary)
        }
        if (post.caption.isNotBlank()) { Text(post.caption, color = TextPrimary, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 16.dp)) }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(label, color = TextSecondary, fontSize = 12.sp) }
}

@Composable
fun ReelAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(32.dp)); Text(label, color = Color.White, fontSize = 12.sp) }
}
