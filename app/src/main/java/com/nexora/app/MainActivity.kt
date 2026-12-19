package com.nexora.app

import android.content.Context
import android.app.DownloadManager
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.net.Uri
import android.os.Bundle
import android.webkit.SslErrorHandler
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray
import org.json.JSONObject

private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF151A2B)
private val PanelLight = Color(0xFF20263A)
private val Violet = Color(0xFF9B8CFF)
private val Cyan = Color(0xFF67D8E8)
private val Muted = Color(0xFF9AA4BC)
private val White = Color(0xFFF5F6FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 11, 20)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 20)
        setContent { NexoraTheme { NexoraApp() } }
    }
}

private enum class Destination(val label: String) {
    HOME("Home"), WATCH("Watch"), BROWSER("Browser"), LIFE("Life"), PROFILE("Profile"), AI("NEXORA AI"), LEARN("Learn")
}

private data class Movie(
    val title: String,
    val subtitle: String,
    val category: String,
    val url: String,
    val credit: String
)

private val sampleMovie = Movie(
    title = "Big Buck Bunny",
    subtitle = "Open animation sample · Creative Commons",
    category = "Animation",
    url = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    credit = "Big Buck Bunny by the Blender Foundation. Licensed under Creative Commons Attribution 3.0. The sample stream is hosted by Google's public video sample bucket."
)

@Composable
private fun NexoraTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Violet,
        secondary = Cyan,
        background = Ink,
        surface = Panel,
        surfaceVariant = PanelLight,
        onBackground = White,
        onSurface = White,
        onSurfaceVariant = Muted
    )
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
private fun NexoraApp() {
    var destination by remember { mutableStateOf(Destination.HOME) }
    var browserStart by remember { mutableStateOf("https://duckduckgo.com") }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NexoraBottomBar(destination = destination, onSelect = { destination = it })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink)
                .padding(padding)
        ) {
            when (destination) {
                Destination.HOME -> HomeScreen(
                    onOpen = { destination = it },
                    onBrowserSearch = { query ->
                        browserStart = browserUrl(query)
                        destination = Destination.BROWSER
                    }
                )
                Destination.WATCH -> WatchScreen(
                    onBrowseOfficial = { query ->
                        browserStart = "https://www.youtube.com/results?search_query=" + Uri.encode(query)
                        destination = Destination.BROWSER
                    }
                )
                Destination.BROWSER -> BrowserScreen(
                    initialUrl = browserStart,
                    onNavigate = { browserStart = it }
                )
                Destination.LIFE -> LifeScreen()
                Destination.AI -> AiScreen()
                Destination.LEARN -> LearnScreen(onAskAi = { destination = Destination.AI })
                Destination.PROFILE -> ProfileScreen()
            }
        }
    }
}

@Composable
private fun NexoraBottomBar(destination: Destination, onSelect: (Destination) -> Unit) {
    val items = listOf(
        Destination.HOME to Icons.Filled.Home,
        Destination.WATCH to Icons.Filled.PlayCircle,
        Destination.BROWSER to Icons.Filled.Language,
        Destination.LIFE to Icons.Filled.EventNote,
        Destination.PROFILE to Icons.Filled.Person
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF0121625))
            .border(width = 1.dp, color = Color(0x332E3754))
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (item, icon) ->
            val active = destination == item
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(item) }
                    .background(if (active) Color(0x332F2A59) else Color.Transparent)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(icon, contentDescription = item.label, tint = if (active) Violet else Muted)
                Text(item.label, fontSize = 10.sp, color = if (active) White else Muted, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(onOpen: (Destination) -> Unit, onBrowserSearch: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("NEXORA", color = White, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, letterSpacing = 2.sp)
                Text("ONE FOR ALL.", color = Violet, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 2.sp)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PanelLight)
                    .border(1.dp, Color(0x554B5274), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.AutoAwesome, contentDescription = "NEXORA", tint = Cyan) }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF322B64), Color(0xFF172A43), Color(0xFF151A2B))))
                .border(1.dp, Color(0x557C70CB), RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("YOUR DIGITAL WORLD", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Everything starts\nwith one tap.", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                Text("Discover, watch, browse, learn and organize your day in one place.", color = Color(0xFFD1D7EA), fontSize = 13.sp)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search the web with NEXORA", color = Muted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Cyan) },
                    trailingIcon = {
                        IconButton(onClick = { if (search.isNotBlank()) onBrowserSearch(search) }) {
                            Icon(Icons.Filled.ArrowForward, contentDescription = "Search", tint = White)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x55101423),
                        unfocusedContainerColor = Color(0x55101423),
                        focusedBorderColor = Violet,
                        unfocusedBorderColor = Color(0x557D87A6)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { if (search.isNotBlank()) onBrowserSearch(search) })
                )
            }
        }

        SectionHeading("Your essentials", "The MVP tools that are ready to explore")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EssentialCard("NEXORA AI", "Assistant hub", Icons.Filled.AutoAwesome, Modifier.weight(1f)) { onOpen(Destination.AI) }
            EssentialCard("WATCH", "Free open films", Icons.Filled.PlayCircle, Modifier.weight(1f)) { onOpen(Destination.WATCH) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EssentialCard("BROWSER", "Explore the web", Icons.Filled.Language, Modifier.weight(1f)) { onOpen(Destination.BROWSER) }
            EssentialCard("MY LIFE", "Tasks and notes", Icons.Filled.EventNote, Modifier.weight(1f)) { onOpen(Destination.LIFE) }
        }

        SectionHeading("Explore NEXORA", "More services are planned for future releases")
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            FutureFeatureRow(Icons.Filled.School, "NEXORA LEARN", "Learning hub", "Open", onClick = { onOpen(Destination.LEARN) })
            FutureFeatureRow(Icons.Filled.Palette, "NEXORA CREATE", "Photo, video and design studio", "Planned")
            FutureFeatureRow(Icons.Filled.Groups, "NEXORA SOCIAL", "Community and creator profiles", "Planned")
            FutureFeatureRow(Icons.Filled.Folder, "NEXORA FILES", "Cloud document workspace", "Planned")
            FutureFeatureRow(Icons.Filled.MusicNote, "NEXORA MUSIC", "Music and podcasts", "Planned")
        }
        Text("MVP 0.1.0 · More connected services will arrive in later releases.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun EssentialCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(PanelLight, Panel)))
            .border(1.dp, Color(0x333E496B), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Violet, modifier = Modifier.size(26.dp))
        Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FutureFeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, status: String, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .border(1.dp, Color(0x222F3A5B), RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(Color(0x332C2A58)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 11.dp)) {
            Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Text(status, color = if (status == "Open") Cyan else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WatchScreen(onBrowseOfficial: (String) -> Unit) {
    var selectedCategory by remember { mutableStateOf("Featured") }
    val categories = listOf("Featured", "Movies", "Animation", "Documentary", "Shorts", "Sports", "Education")
    val query = when (selectedCategory) {
        "Documentary" -> "free full documentary official"
        "Shorts" -> "free short films official"
        "Sports" -> "free sports highlights official"
        "Education" -> "free educational videos official"
        "Animation" -> "free open licensed animation films"
        else -> "free full movies official"
    }
    val showOpenMovie = selectedCategory in listOf("Featured", "Movies", "Animation")

    ScreenColumn {
        ScreenTitle("NEXORA WATCH", "Discover free-to-watch videos from sources that permit access.")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF332D61),
                        selectedLabelColor = White
                    )
                )
            }
        }
        if (showOpenMovie) {
            MoviePlayerCard(sampleMovie)
            SectionHeading("More open movies", "Explore additional films from official and licensed catalogues")
            GlassCard {
                Text("Open movie collection", color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    "The built-in player currently features Big Buck Bunny, an openly licensed animated film. More titles can be added after their playback URLs and license terms are verified.",
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        } else {
            GlassCard {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp))
                Text("Explore $selectedCategory", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    "Find free-to-watch $selectedCategory videos from official channels and providers. NEXORA opens the provider's results rather than copying or rehosting their content.",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Button(
                    onClick = { onBrowseOfficial(query) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39316A))
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Find free $selectedCategory")
                }
            }
        }
        SectionHeading("Free and legal viewing", "Availability depends on the source and your region")
        GlassCard {
            Text("What NEXORA includes", color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            listOf(
                "Openly licensed films playable in the built-in player",
                "Official provider discovery for shorts, documentaries and other categories",
                "No unauthorised copies of commercial films",
                "No subscription required for the featured open movie"
            ).forEach { line ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, tint = Cyan, modifier = Modifier.size(17.dp))
                    Text(line, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        Text(
            "Big Buck Bunny by the Blender Foundation is licensed under Creative Commons Attribution 3.0. NEXORA does not host or redistribute commercial films. Provider availability, advertisements and regional restrictions may vary.",
            color = Muted,
            fontSize = 10.sp,
            lineHeight = 15.sp
        )
    }
}

@Composable
private fun MoviePlayerCard(movie: Movie) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val player = remember(movie.url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(movie.url))
            prepare()
            playWhenReady = false
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }

    GlassCard {
        Box(
            modifier = Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF352A63), Color(0xFF164154), Color(0xFF172033)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Filled.Movie, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                Text("OPEN MOVIE SAMPLE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
        Text(movie.title, color = White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(movie.subtitle, color = Cyan, fontSize = 11.sp)
        AndroidView(
            factory = { viewContext -> PlayerView(viewContext).apply { this.player = player; useController = true } },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().height(215.dp).clip(RoundedCornerShape(16.dp))
        )
        Text(movie.credit, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Hide license details" else "License and attribution")
        }
        if (expanded) {
            Text("Creative Commons Attribution 3.0 (CC BY 3.0). Credit the Blender Foundation and retain the license attribution when sharing this film.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BrowserScreen(initialUrl: String, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("nexora_browser", Context.MODE_PRIVATE) }
    var address by remember { mutableStateOf(initialUrl) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var progress by remember { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageTitle by remember { mutableStateOf("Private, built-in browsing") }
    var bookmarks by remember {
        mutableStateOf(preferences.getStringSet("bookmarks", emptySet())?.toList() ?: emptyList())
    }
    var showBookmarks by remember { mutableStateOf(false) }

    fun navigate(targetText: String) {
        val target = browserUrl(targetText)
        address = target
        currentUrl = target
        onNavigate(target)
        webView?.loadUrl(target)
    }

    fun toggleBookmark() {
        val updated = if (bookmarks.contains(currentUrl)) {
            bookmarks.filterNot { it == currentUrl }
        } else {
            bookmarks + currentUrl
        }
        bookmarks = updated
        preferences.edit().putStringSet("bookmarks", updated.toSet()).apply()
    }

    LaunchedEffect(initialUrl) {
        if (initialUrl != currentUrl) {
            address = initialUrl
            currentUrl = initialUrl
        }
    }
    BackHandler(enabled = webView?.canGoBack() == true) { webView?.goBack() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Text("NEXORA BROWSER", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(pageTitle, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                placeholder = { Text("Search or enter website", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Secure browser", tint = Cyan, modifier = Modifier.size(17.dp)) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Panel,
                    unfocusedContainerColor = Panel,
                    focusedBorderColor = Violet,
                    unfocusedBorderColor = Color(0x443E496B)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigate(address) })
            )
            IconButton(onClick = { navigate(address) }) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Go", tint = Violet)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { webView?.goBack() }, enabled = webView?.canGoBack() == true) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = White)
            }
            IconButton(onClick = { webView?.goForward() }, enabled = webView?.canGoForward() == true) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Forward", tint = White)
            }
            IconButton(onClick = { webView?.reload() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = White)
            }
            IconButton(onClick = { if (currentUrl.startsWith("https://") || currentUrl.startsWith("http://")) toggleBookmark() }) {
                Icon(
                    if (bookmarks.contains(currentUrl)) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Save bookmark",
                    tint = if (bookmarks.contains(currentUrl)) Cyan else White
                )
            }
            Box {
                IconButton(onClick = { showBookmarks = true }) {
                    Icon(Icons.Filled.Bookmarks, contentDescription = "Bookmarks", tint = White)
                }
                DropdownMenu(expanded = showBookmarks, onDismissRequest = { showBookmarks = false }) {
                    if (bookmarks.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No bookmarks saved") },
                            onClick = { showBookmarks = false }
                        )
                    } else {
                        bookmarks.forEach { saved ->
                            DropdownMenuItem(
                                text = { Text(saved, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                onClick = {
                                    navigate(saved)
                                    showBookmarks = false
                                }
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "YouTube" to "https://www.youtube.com",
                "Wikipedia" to "https://www.wikipedia.org",
                "Khan Academy" to "https://www.khanacademy.org",
                "Internet Archive" to "https://archive.org"
            ).forEach { (label, url) ->
                AssistChip(
                    onClick = { navigate(url) },
                    label = { Text(label, fontSize = 10.sp) }
                )
            }
        }
        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Violet,
                trackColor = PanelLight
            )
        }
        AndroidView(
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(Color.White),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    webView = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.safeBrowsingEnabled = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                        try {
                            val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                            val request = DownloadManager.Request(Uri.parse(url))
                                .setMimeType(mimeType)
                                .addRequestHeader("User-Agent", userAgent)
                                .setTitle(fileName)
                                .setDescription("Downloaded with NEXORA Browser")
                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                            CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie", it) }
                            val manager = viewContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            manager.enqueue(request)
                        } catch (_: Exception) {
                            pageTitle = "Download could not be started"
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val scheme = request?.url?.scheme?.lowercase()
                            return scheme != "http" && scheme != "https"
                        }
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            if (url != null) {
                                currentUrl = url
                                address = url
                                onNavigate(url)
                            }
                        }
                        override fun onPageFinished(view: WebView?, url: String?) {
                            progress = 100
                            pageTitle = view?.title ?: "Web page"
                        }
                        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: android.net.http.SslError?) {
                            handler?.cancel()
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progress = newProgress
                        }
                    }
                    loadUrl(currentUrl)
                }
            },
            update = { view ->
                webView = view
                if (view.url != currentUrl) view.loadUrl(currentUrl)
            }
        )
    }
}

private fun browserUrl(text: String): String {
    val value = text.trim()
    if (value.isEmpty()) return "https://duckduckgo.com"
    if (value.startsWith("https://", true) || value.startsWith("http://", true)) return value
    val looksLikeHost = !value.contains(" ") && value.contains(".") && !value.startsWith(".")
    return if (looksLikeHost) "https://" + value else "https://duckduckgo.com/?q=" + Uri.encode(value)
}

@Composable
private fun LifeScreen() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("nexora_life", Context.MODE_PRIVATE) }
    val tasks: SnapshotStateList<LifeTask> = remember {
        mutableStateListOf<LifeTask>().apply {
            try {
                val saved = JSONArray(preferences.getString("tasks", "[]"))
                for (i in 0 until saved.length()) {
                    val item = saved.getJSONObject(i)
                    add(LifeTask(item.optString("text"), item.optBoolean("done")))
                }
            } catch (_: Exception) { clear() }
        }
    }
    var draft by remember { mutableStateOf("") }
    var note by remember { mutableStateOf(preferences.getString("note", "") ?: "") }

    LaunchedEffect(tasks.toList()) {
        val array = JSONArray()
        tasks.forEach { array.put(JSONObject().put("text", it.text).put("done", it.done)) }
        preferences.edit().putString("tasks", array.toString()).apply()
    }

    ScreenColumn {
        ScreenTitle("NEXORA LIFE", "Your personal space for plans and notes.")
        GlassCard {
            Text("Quick note", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    preferences.edit().putString("note", it).apply()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                placeholder = { Text("Write an idea, reminder or note...", color = Muted) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Ink,
                    unfocusedContainerColor = Ink,
                    focusedBorderColor = Violet,
                    unfocusedBorderColor = Color(0x443E496B)
                )
            )
            Text("Saved on this device in this MVP.", color = Muted, fontSize = 10.sp)
        }
        GlassCard {
            Text("My tasks", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Add a task", color = Muted) },
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Ink,
                        unfocusedContainerColor = Ink,
                        focusedBorderColor = Violet,
                        unfocusedBorderColor = Color(0x443E496B)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (draft.isNotBlank()) { tasks.add(LifeTask(draft.trim(), false)); draft = "" }
                    })
                )
                IconButton(onClick = {
                    if (draft.isNotBlank()) { tasks.add(LifeTask(draft.trim(), false)); draft = "" }
                }) {
                    Icon(Icons.Filled.AddCircle, contentDescription = "Add task", tint = Violet, modifier = Modifier.size(30.dp))
                }
            }
            if (tasks.isEmpty()) {
                Text("Your task list is empty. Add your first task above.", color = Muted, fontSize = 11.sp)
            } else {
                tasks.forEachIndexed { index, task ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(checked = task.done, onCheckedChange = { checked -> tasks[index] = task.copy(done = checked) }, colors = CheckboxDefaults.colors(checkedColor = Violet))
                        Text(
                            task.text,
                            color = if (task.done) Muted else White,
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp
                        )
                        IconButton(onClick = { tasks.removeAt(index) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete task", tint = Muted) }
                    }
                }
            }
        }
    }
}

private data class LifeTask(val text: String, val done: Boolean)

@Composable
private fun AiScreen() {
    ScreenColumn {
        ScreenTitle("NEXORA AI", "One assistant for questions, ideas and problem solving.")
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF392F6D), Color(0xFF173344))))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp))
                Text("Your AI workspace", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("The chat interface and secure server integration are planned for the next backend step.", color = Color(0xFFD0D8E8), fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFFC46B)))
                    Text("AI provider not connected", color = Color(0xFFFFD89A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        GlassCard {
            Text("Why is AI not active yet?", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("A real AI service needs a backend gateway and provider credentials. They must stay on the server, never inside the APK. This build does not pretend a disconnected chatbot is live.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
        SectionHeading("Planned AI capabilities", "Enabled after server integration")
        listOf("Chat with conversation history", "Summarize documents and web pages", "Explain learning topics", "Voice interaction", "Multiple genuinely connected models").forEach { text ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
                Text(text, color = White, fontSize = 12.sp, modifier = Modifier.padding(start = 9.dp))
            }
        }
    }
}

@Composable
private fun LearnScreen(onAskAi: () -> Unit) {
    ScreenColumn {
        ScreenTitle("NEXORA LEARN", "A simple starting point for curious minds.")
        GlassCard {
            Icon(Icons.Filled.School, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp))
            Text("Keep learning, every day.", color = White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Explore trusted learning resources on the web. AI-powered tutoring will be added when the NEXORA AI service is connected.", color = Muted, fontSize = 12.sp)
            Button(onClick = onAskAi, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39316A))) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("View AI status")
            }
        }
        listOf("Khan Academy" to "https://www.khanacademy.org", "Wikimedia" to "https://www.wikimedia.org", "Project Gutenberg" to "https://www.gutenberg.org").forEach { pair ->
            FutureFeatureRow(Icons.Filled.OpenInNew, pair.first, pair.second, "Resource")
        }
    }
}

@Composable
private fun ProfileScreen() {
    ScreenColumn {
        ScreenTitle("YOUR NEXORA", "App information and privacy.")
        GlassCard {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Violet, Cyan))), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Ink, modifier = Modifier.size(30.dp))
            }
            Text("Guest workspace", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Accounts and cloud sync are not connected in this MVP.", color = Muted, fontSize = 11.sp)
        }
        GlassCard {
            ProfileLine("Application", "NEXORA Android")
            ProfileLine("Version", "0.1.0 · MVP")
            ProfileLine("Package", "com.nexora.app.debug")
            ProfileLine("Design", "Liquid Glass inspired")
            ProfileLine("Network", "Online features require internet")
        }
        GlassCard {
            Text("Privacy and safety", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("The browser prefers HTTPS, blocks mixed content, disables local file and content access, and cancels invalid SSL certificate navigation. Websites may still use their own cookies and tracking technologies.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
        Text("NEXORA — ONE FOR ALL.", color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    }
}

@Composable
private fun ProfileLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 11.sp)
        Text(value, color = White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ScreenTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(23.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1B2237), Color(0xFF111725))))
            .border(1.dp, Color(0x333E4A70), RoundedCornerShape(23.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}
