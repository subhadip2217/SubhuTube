package com.subhadip.subhutube.ui

import android.app.DownloadManager
import android.content.Context
import androidx.core.content.FileProvider
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.text.Html
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.subhadip.subhutube.BuildConfig
import com.subhadip.subhutube.data.Catalog
import com.subhadip.subhutube.data.DownloadRecord
import com.subhadip.subhutube.data.LinkParser
import com.subhadip.subhutube.data.Source
import com.subhadip.subhutube.data.Store
import com.subhadip.subhutube.data.UpdateInfo
import com.subhadip.subhutube.data.Updater
import com.subhadip.subhutube.data.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed interface Screen {
    data object Home : Screen
    data object Shorts : Screen
    data object Subscriptions : Screen
    data object Library : Screen
    data object Downloads : Screen
    data object Premium : Screen
    data object Settings : Screen
    data object History : Screen
    data object WatchLater : Screen
    data object Liked : Screen
    data object YourVideos : Screen
    data class Watch(val id: String) : Screen
    data class Search(val query: String) : Screen
}

enum class Overlay { None, Mini, Audio }

fun upNextList(state: AppState, v: VideoItem): List<VideoItem> {
    val rest = state.allVideos.filter { it.id != v.id && !it.isShort }
    return rest.filter { it.category == v.category } + rest.filter { it.category != v.category }
}

suspend fun fetchYouTubeSearch(apiKey: String, q: String): List<VideoItem> = withContext(Dispatchers.IO) {
    val url = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&maxResults=24&q=" +
        URLEncoder.encode(q, "UTF-8") + "&key=" + URLEncoder.encode(apiKey, "UTF-8")
    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15000
        readTimeout = 20000
        setRequestProperty("User-Agent", "Mozilla/5.0 SubhuTube Android")
    }
    val code = conn.responseCode
    val text = (if (code == 200) conn.inputStream else conn.errorStream)?.bufferedReader()?.readText() ?: ""
    conn.disconnect()
    val root = JSONObject(text)
    if (root.has("error")) {
        throw Exception(root.getJSONObject("error").optString("message", "YouTube API error"))
    }
    val items = root.optJSONArray("items") ?: return@withContext emptyList()
    List(items.length()) { i ->
        val it = items.getJSONObject(i)
        val vidId = it.getJSONObject("id").optString("videoId")
        val sn = it.getJSONObject("snippet")
        val thumbs = sn.optJSONObject("thumbnails")
        val thumb = thumbs?.optJSONObject("high")?.optString("url")
            ?: thumbs?.optJSONObject("medium")?.optString("url") ?: ""
        fun decode(s: String): String = try { Html.fromHtml(s).toString() } catch (e: Exception) { s }
        VideoItem(
            id = "y-$vidId",
            source = Source.YOUTUBE,
            ytId = vidId,
            thumbnail = thumb,
            title = decode(sn.optString("title")),
            channel = sn.optString("channelTitle"),
            category = "Tech",
            duration = "—",
            viewsLabel = "YouTube",
            age = sn.optString("publishedAt").take(10).let { if (it.length == 10) "Premiered $it" else "" },
            likesLabel = "—",
            subscribers = "",
            description = decode(sn.optString("description"))
        )
    }.filter { it.ytId.isNotBlank() }
}

private data class Notif(val channel: String, val text: String, val time: String, val videoId: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubhuTubeApp(controller: MediaController?, onPipRequest: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val store = remember { Store(context.applicationContext) }
    val state = remember { AppState(store) }
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var currentId by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf(Overlay.None) }
    var category by remember { mutableStateOf("All") }
    var uploadOpen by remember { mutableStateOf(false) }
    var downloadTarget by remember { mutableStateOf<VideoItem?>(null) }
    var notifRead by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var searchNotice by remember { mutableStateOf("") }

    // ---- in-app updater state ----
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateMessage by remember { mutableStateOf("") }
    var updateDialogDismissed by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    val savedPos = remember { mutableMapOf<String, Long>() }

    val currentVideo = state.byId(currentId)

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun playVideo(v: VideoItem, repeatOne: Boolean = false) {
        val c = controller ?: return
        if (v.isDirect) {
            val start = savedPos[v.id] ?: (v.startAtSec * 1000L)
            playDirectItem(c, v, start, repeatOne)
        } else {
            c.stop()
            c.clearMediaItems()
        }
    }

    fun openVideo(v: VideoItem) {
        currentId = v.id
        overlay = Overlay.None
        screen = Screen.Watch(v.id)
        state.addHistory(v.id)
        playVideo(v)
    }

    fun navigate(dest: Screen) {
        val wasWatch = screen is Screen.Watch
        when {
            dest is Screen.Watch -> overlay = Overlay.None
            dest == Screen.Shorts -> overlay = Overlay.None
            wasWatch && currentId != null -> overlay = Overlay.Mini
        }
        screen = dest
    }

    fun expandPlayer() {
        overlay = Overlay.None
        currentId?.let { screen = Screen.Watch(it) }
    }

    fun closePlayer() {
        overlay = Overlay.None
        controller?.stop()
        controller?.clearMediaItems()
        currentId = null
    }

    fun shareVideo(v: VideoItem) {
        val url = if (v.source == Source.YOUTUBE) "https://www.youtube.com/watch?v=${v.ytId}" else v.src
        try {
            clipboard.setText(AnnotatedString(url))
            toast("Link copied to clipboard")
        } catch (e: Exception) {
            toast("Could not copy link")
        }
    }

    fun enqueueFile(url: String, filename: String, title: String, mime: String): Boolean {
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription("SubhuTube Premium")
                .setMimeType(mime)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "SubhuTube/$filename")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            dm.enqueue(req)
            true
        } catch (e: Exception) {
            toast("Download failed: ${e.message}")
            false
        }
    }

    fun handleDownload(v: VideoItem) {
        if (v.isDirect) {
            val ok = enqueueFile(v.src, "${LinkParser.slugify(v.title)}.mp4", v.title, "video/mp4")
            if (ok) {
                state.recordDownload(
                    DownloadRecord(
                        uid = "dl-${System.currentTimeMillis()}",
                        videoId = v.id, title = v.title, channel = v.channel,
                        thumbnail = v.thumbnail, kind = "file", format = "MP4",
                        sizeBytes = 0L, dateMs = System.currentTimeMillis()
                    )
                )
                toast("Downloading “${v.title}” — see notification / Downloads folder")
            }
        } else {
            downloadTarget = v
        }
    }

    fun downloadThumbnail(v: VideoItem) {
        val url = v.thumbnail.ifBlank { "https://i.ytimg.com/vi/${v.ytId}/hqdefault.jpg" }
        val ok = enqueueFile(url, "${LinkParser.slugify(v.title)}-thumbnail.jpg", v.title, "image/jpeg")
        if (ok) {
            state.recordDownload(
                DownloadRecord(
                    uid = "dl-${System.currentTimeMillis()}",
                    videoId = v.id, title = v.title, channel = v.channel,
                    thumbnail = v.thumbnail, kind = "file", format = "JPG thumbnail",
                    sizeBytes = 0L, dateMs = System.currentTimeMillis()
                )
            )
            toast("Thumbnail downloading…")
        }
    }

    fun saveBookmark(v: VideoItem) {
        state.recordDownload(
            DownloadRecord(
                uid = "dl-${System.currentTimeMillis()}",
                videoId = v.id, title = v.title, channel = v.channel,
                thumbnail = v.thumbnail, kind = "bookmark",
                format = if (v.source == Source.YOUTUBE) "YouTube • Offline bookmark" else "MP4 • Saved",
                sizeBytes = 0L, dateMs = System.currentTimeMillis()
            )
        )
        downloadTarget = null
        toast("Saved to Downloads — find it anytime in the Downloads tab")
    }

    fun submitSearch(raw: String) {
        val q = raw.trim()
        if (q.isBlank()) {
            navigate(Screen.Home)
            return
        }
        // Only real YouTube URLs open the player from search; a bare
        // 11-character word is an ordinary query, not a video ID.
        val ytId = if (q.contains("youtube.") || q.contains("youtu.be")) LinkParser.youtubeId(q) else null
        if (ytId != null) {
            val existing = state.allVideos.firstOrNull { it.ytId == ytId }
            if (existing != null) {
                openVideo(existing)
                return
            }
            val v = VideoItem(
                id = "y-$ytId", source = Source.YOUTUBE, ytId = ytId,
                thumbnail = "https://i.ytimg.com/vi/$ytId/hqdefault.jpg",
                title = "YouTube Video", channel = "YouTube", category = "Tech",
                duration = "—", viewsLabel = "YouTube", age = "", likesLabel = "—",
                subscribers = "", description = "Opened from a pasted YouTube link. Plays here through the official embed player."
            )
            state.apiVideos = listOf(v) + state.apiVideos
            openVideo(v)
            return
        }
        if (LinkParser.isDirectUrl(q)) {
            val v = VideoItem(
                id = "u-${System.currentTimeMillis()}", source = Source.DIRECT, src = q,
                thumbnail = "", title = "Direct Video", channel = state.profileName.ifBlank { "You" },
                category = "Tech", duration = "—", viewsLabel = "0 views", age = "Just now",
                likesLabel = "0", subscribers = "", description = "Opened from a pasted direct MP4 link."
            )
            state.addCustomVideo(v)
            openVideo(v)
            return
        }
        screen = Screen.Search(q)
        searchNotice = ""
        if (state.ytApiKey.isNotBlank()) {
            searching = true
            scope.launch {
                try {
                    val res = fetchYouTubeSearch(state.ytApiKey, q)
                    state.apiVideos = res
                    searchNotice = "Showing live results from the YouTube Data API."
                } catch (e: Exception) {
                    searchNotice = "Live YouTube search unavailable (${e.message}). Showing the SubhuTube library instead."
                }
                searching = false
            }
        }
    }

    /** Search-as-you-type: filters the built-in library live (no link opening, no API calls). */
    fun liveSearch(raw: String) {
        val q = raw.trim()
        if (q.isBlank()) return
        if (q.contains("youtube.") || q.contains("youtu.be") || LinkParser.isDirectUrl(q)) return
        state.apiVideos = emptyList()
        screen = Screen.Search(q)
    }

    // ---------- in-app updater ----------
    fun checkForUpdates(showDialog: Boolean) {
        scope.launch {
            updateMessage = "Checking for updates\u2026"
            val info = Updater.latest()
            when {
                info == null -> {
                    updateMessage = "Couldn't check right now \u2014 check your connection and try again."
                }
                Updater.isNewer(info.versionName, BuildConfig.VERSION_NAME) -> {
                    updateInfo = info
                    updateMessage = "Version ${info.versionName} is available."
                    if (showDialog && !updateDialogDismissed) showUpdateDialog = true
                }
                else -> {
                    updateInfo = null
                    updateMessage = "You're up to date (SubhuTube ${BuildConfig.VERSION_NAME})."
                }
            }
        }
    }

    fun startUpdateDownload() {
        val info = updateInfo ?: return
        if (downloadingUpdate) return
        scope.launch {
            downloadingUpdate = true
            downloadProgress = 0f
            try {
                val dir = File(context.cacheDir, "updates")
                val file = Updater.downloadApk(info.url, dir) { frac -> downloadProgress = frac }
                downloadedApk = file
                updateMessage = "Update ${info.versionName} downloaded \u2014 tap Install update."
            } catch (e: Exception) {
                toast("Update download failed: ${e.message}")
                updateMessage = "Download failed \u2014 tap Download update to retry."
            }
            downloadingUpdate = false
        }
    }

    fun installDownloadedApk() {
        val file = downloadedApk ?: return
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            toast("Couldn't open the installer: ${e.message}")
        }
    }

    // Autoplay-next on track end (direct videos, watch screen).
    val latestCurrentId by rememberUpdatedState(currentId)
    val latestOverlay by rememberUpdatedState(overlay)
    val latestOpenVideo by rememberUpdatedState({ v: VideoItem -> openVideo(v) })
    val latestState by rememberUpdatedState(state)
    DisposableEffect(controller) {
        val c = controller
        if (c == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        val st = latestState
                        val v = st.byId(latestCurrentId) ?: return
                        if (v.isDirect && st.autoplay && latestOverlay == Overlay.None) {
                            val next = upNextList(st, v).firstOrNull()
                            if (next != null) latestOpenVideo(next)
                        }
                    }
                }
            }
            c.addListener(listener)
            onDispose { c.removeListener(listener) }
        }
    }

    // Silent update check once per launch (prompt only if a newer release exists).
    LaunchedEffect(Unit) {
        checkForUpdates(showDialog = true)
    }

    // Remember playback position for resume.
    LaunchedEffect(controller, currentId) {
        val c = controller ?: return@LaunchedEffect
        val id = currentId ?: return@LaunchedEffect
        while (true) {
            savedPos[id] = c.currentPosition
            val dur = c.duration
            if (dur > 0) {
                state.updateProgress(id, c.currentPosition.toFloat() / dur.toFloat())
            }
            delay(1500)
        }
    }

    // Search results (library + optional live API results first).
    val searchQuery = (screen as? Screen.Search)?.query ?: ""
    val searchResults = remember(searchQuery, state.allVideos, state.apiVideos) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val tokens = searchQuery.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
            val local = state.allVideos.filter { v ->
                val hay = (v.title + " " + v.channel + " " + v.category + " " + v.tags.joinToString(" ")).lowercase()
                tokens.all { t -> hay.contains(t) }
            }
            if (state.apiVideos.isNotEmpty()) {
                (state.apiVideos + local.filter { l ->
                    l.ytId.isBlank() || state.apiVideos.none { it.ytId == l.ytId }
                }).distinctBy { it.id }
            } else {
                local
            }
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    fun closeDrawer() {
        drawerScope.launch { drawerState.close() }
    }

    val notifications = listOf(
        Notif("Blender", "uploaded: Sintel — Fantasy Short Film", "2 hours ago", "d-sintel"),
        Notif("freeCodeCamp", "is live: JavaScript Full Course — Build 15 Projects", "6 hours ago", "y-js-fcc"),
        Notif("Lofi Girl", "uploaded: beats to relax/study to — winter evening session", "1 day ago", "y-lofi"),
        Notif("NatureLens", "uploaded: Costa Rica in 4K 60fps HDR", "3 days ago", "y-costa-rica")
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color(0xFF161616)) {
                Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
                    Row(Modifier.padding(start = 8.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Logo()
                    }
                    DrawerNavItem(Icons.Filled.Home, "Home", screen == Screen.Home) { closeDrawer(); navigate(Screen.Home) }
                    DrawerNavItem(Icons.Filled.Bolt, "Shorts", screen == Screen.Shorts) { closeDrawer(); navigate(Screen.Shorts) }
                    DrawerNavItem(Icons.Filled.Subscriptions, "Subscriptions", screen == Screen.Subscriptions) { closeDrawer(); navigate(Screen.Subscriptions) }
                    DrawerDivider()
                    Text("You", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 6.dp))
                    DrawerNavItem(Icons.Filled.History, "History", screen == Screen.History) { closeDrawer(); navigate(Screen.History) }
                    DrawerNavItem(Icons.Filled.Schedule, "Watch Later", screen == Screen.WatchLater) { closeDrawer(); navigate(Screen.WatchLater) }
                    DrawerNavItem(Icons.Filled.Favorite, "Liked videos", screen == Screen.Liked) { closeDrawer(); navigate(Screen.Liked) }
                    DrawerNavItem(Icons.Filled.Download, "Downloads", screen == Screen.Downloads) {
                        closeDrawer(); navigate(Screen.Downloads)
                    }
                    DrawerNavItem(Icons.Filled.VideoLibrary, "Your Videos", screen == Screen.YourVideos) { closeDrawer(); navigate(Screen.YourVideos) }
                    DrawerNavItem(Icons.Filled.VideoLibrary, "Library", screen == Screen.Library) { closeDrawer(); navigate(Screen.Library) }
                    DrawerDivider()
                    Text("Explore", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 6.dp))
                    val explore = listOf(
                        Triple(Icons.Filled.TrendingUp, "Trending", "All"),
                        Triple(Icons.Filled.MusicNote, "Music", "Music"),
                        Triple(Icons.Filled.SportsEsports, "Gaming", "Tech"),
                        Triple(Icons.Filled.Newspaper, "News", "Live"),
                        Triple(Icons.Filled.EmojiEvents, "Sports", "Ambient"),
                        Triple(Icons.Filled.Lightbulb, "Learning", "Study"),
                        Triple(Icons.Filled.Movie, "Movies", "Movies"),
                        Triple(Icons.Filled.Bolt, "Live", "Live")
                    )
                    explore.forEach { (icon, label, cat) ->
                        DrawerNavItem(icon, label, screen == Screen.Home && category == cat) {
                            closeDrawer(); category = cat; navigate(Screen.Home)
                        }
                    }
                    DrawerDivider()
                    DrawerNavItem(Icons.Filled.Star, "Premium", screen == Screen.Premium) { closeDrawer(); navigate(Screen.Premium) }
                    DrawerNavItem(Icons.Filled.Settings, "Settings", screen == Screen.Settings) { closeDrawer(); navigate(Screen.Settings) }
                    SpacerH(16)
                    Text(
                        "SubhuTube Premium v1.0.0\nFree forever • No ad slots\nNot affiliated with YouTube",
                        color = Color(0xFF6F6F6F), fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(start = 14.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = BgColor,
            topBar = {
                if (screen !is Screen.Watch && screen != Screen.Shorts) {
                    TopBar(
                        state = state,
                        notifRead = notifRead,
                        notifications = notifications,
                        onMenu = { drawerScope.launch { drawerState.open() } },
                        onLogo = { category = "All"; navigate(Screen.Home) },
                        onSearch = { screen = Screen.Search("") },
                        onCreate = { uploadOpen = true },
                        onOpenNotification = { n ->
                            notifRead = true
                            state.byId(n.videoId)?.let { openVideo(it) }
                        },
                        onNavigate = { navigate(it) }
                    )
                }
            },
            bottomBar = {
                if (screen !is Screen.Watch && screen != Screen.Shorts) {
                    BottomNav(
                        screen = screen,
                        onNavigate = { navigate(it) },
                        onCreate = { uploadOpen = true }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (val s = screen) {
                    is Screen.Home -> HomeScreen(
                        state = state,
                        category = category,
                        onCategory = { category = it },
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onOpenPremium = { navigate(Screen.Premium) }
                    )
                    is Screen.Shorts -> ShortsScreen(
                        state = state,
                        shorts = state.allVideos.filter { it.isShort },
                        controller = controller,
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) }
                    )
                    is Screen.Watch -> {
                        val v = state.byId(s.id)
                        if (v != null) {
                            WatchScreen(
                                state = state,
                                video = v,
                                controller = controller,
                                upNext = upNextList(state, v),
                                onOpen = { openVideo(it) },
                                onDownload = { handleDownload(it) },
                                onShare = { shareVideo(it) },
                                onMiniplayer = { overlay = Overlay.Mini; navigate(Screen.Home) },
                                onBackground = { overlay = Overlay.Audio; navigate(Screen.Home) },
                                onPip = { onPipRequest() },
                                onRetryPlay = { playVideo(v) }
                            )
                        } else {
                            EmptyState(Icons.Filled.PlayArrow, "Video unavailable", "This video is no longer in the library.", "Browse videos") {
                                navigate(Screen.Home)
                            }
                        }
                    }
                    is Screen.Search -> SearchScreen(
                        state = state,
                        initialQuery = s.query,
                        results = searchResults,
                        searching = searching,
                        notice = searchNotice,
                        onSubmitSearch = { submitSearch(it) },
                        onLiveSearch = { liveSearch(it) },
                        onOpenSettings = { navigate(Screen.Settings) },
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) }
                    )
                    is Screen.Subscriptions -> SubscriptionsScreen(
                        state = state,
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onBrowse = { category = "All"; navigate(Screen.Home) }
                    )
                    is Screen.Library -> LibraryScreen(
                        state = state,
                        onNavigate = { navigate(it) },
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) }
                    )
                    is Screen.History -> VideoListScreen(
                        title = "Watch History",
                        icon = Icons.Filled.History,
                        videos = state.history.mapNotNull { state.byId(it) },
                        state = state,
                        emptyTitle = "Videos you watch will show up here",
                        emptyText = "Your watch history lives only on this phone.",
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onBrowse = { navigate(Screen.Home) },
                        onClearAll = { state.clearHistory(); toast("Watch history cleared") }
                    )
                    is Screen.WatchLater -> VideoListScreen(
                        title = "Watch Later",
                        icon = Icons.Filled.Schedule,
                        videos = state.watchLater.mapNotNull { state.byId(it) },
                        state = state,
                        emptyTitle = "Nothing saved for later yet",
                        emptyText = "Tap Save on any video, or “Save to Watch Later” from a card menu.",
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onBrowse = { navigate(Screen.Home) }
                    )
                    is Screen.Liked -> VideoListScreen(
                        title = "Liked Videos",
                        icon = Icons.Filled.Favorite,
                        videos = state.liked.mapNotNull { state.byId(it) },
                        state = state,
                        emptyTitle = "Videos you like will live here",
                        emptyText = "Smash that thumbs-up and your personal playlist builds itself.",
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onBrowse = { navigate(Screen.Home) }
                    )
                    is Screen.YourVideos -> VideoListScreen(
                        title = "Your Videos",
                        icon = Icons.Filled.VideoLibrary,
                        videos = state.customVideos,
                        state = state,
                        emptyTitle = "No uploads yet",
                        emptyText = "Paste a YouTube link or a direct MP4 (your own or licensed content) to add it to your library.",
                        onOpen = { openVideo(it) },
                        onDownload = { handleDownload(it) },
                        onShare = { shareVideo(it) },
                        onSearchChannel = { ch -> submitSearch(ch) },
                        onBrowse = { navigate(Screen.Home) },
                        onAddVideo = { uploadOpen = true }
                    )
                    is Screen.Downloads -> DownloadsScreen(
                        state = state,
                        onOpen = { openVideo(it) },
                        onRedownload = { handleDownload(it) },
                        onBrowse = { navigate(Screen.Home) },
                        onAddVideo = { uploadOpen = true }
                    )
                    is Screen.Premium -> PremiumScreen(state = state)
                    is Screen.Settings -> SettingsScreen(
                        state = state,
                        onOpenPremium = { navigate(Screen.Premium) },
                        updateMessage = updateMessage,
                        updateAvailable = updateInfo != null,
                        updateActionLabel = if (downloadedApk != null) "Install update" else "Download update",
                        onCheckUpdates = { checkForUpdates(showDialog = false) },
                        onUpdateAction = {
                            if (downloadedApk != null) installDownloadedApk() else startUpdateDownload()
                        }
                    )
                }

                // ---- Miniplayer / audio overlays ----
                val cur = currentVideo
                val onWatch = screen is Screen.Watch
                val bottomInset = if (!onWatch && screen != Screen.Shorts) 84.dp else 14.dp
                if (cur != null && overlay == Overlay.Mini && !onWatch) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = bottomInset)
                    ) {
                        MiniPlayerCard(
                            video = cur,
                            controller = controller,
                            onExpand = { expandPlayer() },
                            onClose = { closePlayer() },
                            onAudio = { overlay = Overlay.Audio }
                        )
                    }
                }
                if (cur != null && overlay == Overlay.Audio && !onWatch && cur.isDirect) {
                    Box(
                        Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = bottomInset)
                    ) {
                        AudioBarCard(
                            video = cur,
                            controller = controller,
                            onExpand = { expandPlayer() },
                            onClose = { closePlayer() }
                        )
                    }
                }
            }
        }
    }

    val pendingUpdate = updateInfo
    if (showUpdateDialog && pendingUpdate != null) {
        UpdateDialog(
            info = pendingUpdate,
            downloading = downloadingUpdate,
            progress = downloadProgress,
            downloaded = downloadedApk != null,
            onDownload = { startUpdateDownload() },
            onInstall = { installDownloadedApk() },
            onDismiss = {
                showUpdateDialog = false
                updateDialogDismissed = true
            }
        )
    }

    if (uploadOpen) {
        UploadDialog(
            onDismiss = { uploadOpen = false },
            onAdd = { url, title, cat ->
                val ytId = LinkParser.youtubeId(url)
                when {
                    ytId != null -> {
                        val v = state.newCustomFromYouTube(ytId, title, cat)
                        state.addCustomVideo(v)
                        uploadOpen = false
                        toast("Video added to Your Videos")
                        openVideo(v)
                    }
                    LinkParser.isDirectUrl(url) -> {
                        val v = state.newCustomFromDirect(url.trim(), title, cat)
                        state.addCustomVideo(v)
                        uploadOpen = false
                        toast("Video added — downloads enabled for this MP4")
                        openVideo(v)
                    }
                    else -> toast("Paste a valid YouTube link or a direct .mp4/.webm link.")
                }
            }
        )
    }

    downloadTarget?.let { v ->
        DownloadDialog(
            video = v,
            onDismiss = { downloadTarget = null },
            onThumbnail = { downloadThumbnail(v) },
            onBookmark = { saveBookmark(v) },
            onShareLink = { shareVideo(v) },
            onWatchNow = {
                downloadTarget = null
                openVideo(v)
            }
        )
    }
}

// ============================================================
// Top bar / bottom nav / drawer bits
// ============================================================
@Composable
private fun DrawerDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp).height(1.dp).background(Color(0xFF2C2C2C)))
}

@Composable
private fun DrawerNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label, fontSize = 14.sp) },
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp)) },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Panel2Color,
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
    )
}

@Composable
private fun TopBar(
    state: AppState,
    notifRead: Boolean,
    notifications: List<Notif>,
    onMenu: () -> Unit,
    onLogo: () -> Unit,
    onSearch: () -> Unit,
    onCreate: () -> Unit,
    onOpenNotification: (Notif) -> Unit,
    onNavigate: (Screen) -> Unit
) {
    var bellOpen by remember { mutableStateOf(false) }
    var avatarOpen by remember { mutableStateOf(false) }

    Surface(color = BgColor, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu) {
                Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Box(Modifier.clickable { onLogo() }.padding(horizontal = 2.dp)) {
                Logo()
            }
            Box(Modifier.weight(1f))
            IconButton(onClick = onSearch) {
                Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.White)
            }
            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = Panel2Color, contentColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Create", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Box {
                IconButton(onClick = { bellOpen = true }) {
                    Box {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = Color.White)
                        if (!notifRead) {
                            Box(
                                Modifier.align(Alignment.TopEnd).size(9.dp).clip(CircleShape).background(RedColor)
                            )
                        }
                    }
                }
                DropdownMenu(expanded = bellOpen, onDismissRequest = { bellOpen = false }, modifier = Modifier.width(340.dp)) {
                    Text("Notifications", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    notifications.forEach { n ->
                        val v = state.byId(n.videoId)
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("${n.channel} ${n.text}", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                                    Text(n.time, color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                            },
                            leadingIcon = { ChannelAvatar(n.channel, 38) },
                            trailingIcon = {
                                if (v != null) {
                                    Box(Modifier.size(width = 72.dp, height = 42.dp).clip(RoundedCornerShape(8.dp))) {
                                        RemoteImage(v.thumbnail, Modifier.fillMaxSize())
                                    }
                                }
                            },
                            onClick = {
                                bellOpen = false
                                onOpenNotification(n)
                            }
                        )
                    }
                }
            }
            Box {
                IconButton(onClick = { avatarOpen = true }) {
                    ChannelAvatar(state.profileName, 34)
                }
                DropdownMenu(expanded = avatarOpen, onDismissRequest = { avatarOpen = false }, modifier = Modifier.width(290.dp)) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ChannelAvatar(state.profileName, 44)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(state.profileName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(state.profileEmail, color = DimColor, fontSize = 12.sp)
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(11.dp))
                                .background(Color(0x2EFF6A00)).border(1.dp, Color(0xFFFF6A00).copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                                .padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = GoldColor, modifier = Modifier.size(18.dp))
                            Column(Modifier.padding(start = 10.dp)) {
                                Text(if (state.premium) "Premium active" else "Free plan", color = Color(0xFFFFD9CD), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("₹0 plan • All features unlocked", color = Color(0xFFD8A08F), fontSize = 12.sp)
                            }
                        }
                    }
                    DropdownMenuItem(
                        text = { Text("Premium page") },
                        leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                        onClick = { avatarOpen = false; onNavigate(Screen.Premium) }
                    )
                    DropdownMenuItem(
                        text = { Text("Downloads (${state.downloads.size})") },
                        leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null) },
                        onClick = { avatarOpen = false; onNavigate(Screen.Downloads) }
                    )
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        onClick = { avatarOpen = false; onNavigate(Screen.Settings) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNav(screen: Screen, onNavigate: (Screen) -> Unit, onCreate: () -> Unit) {
    NavigationBar(containerColor = BgColor) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.White,
            unselectedIconColor = DimColor,
            selectedTextColor = Color.White,
            unselectedTextColor = DimColor,
            indicatorColor = Color.Transparent
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 11.sp, fontWeight = if (screen == Screen.Home) FontWeight.Bold else FontWeight.Normal) },
            selected = screen == Screen.Home,
            onClick = { onNavigate(Screen.Home) },
            colors = colors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Bolt, contentDescription = "Shorts") },
            label = { Text("Shorts", fontSize = 11.sp, fontWeight = if (screen == Screen.Shorts) FontWeight.Bold else FontWeight.Normal) },
            selected = screen == Screen.Shorts,
            onClick = { onNavigate(Screen.Shorts) },
            colors = colors
        )
        NavigationBarItem(
            icon = {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(PremiumBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            },
            label = { Text("", fontSize = 11.sp) },
            selected = false,
            onClick = onCreate,
            colors = colors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Subscriptions, contentDescription = "Subscriptions") },
            label = { Text("Subs", fontSize = 11.sp, fontWeight = if (screen == Screen.Subscriptions) FontWeight.Bold else FontWeight.Normal) },
            selected = screen == Screen.Subscriptions,
            onClick = { onNavigate(Screen.Subscriptions) },
            colors = colors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.VideoLibrary, contentDescription = "You") },
            label = { Text("You", fontSize = 11.sp, fontWeight = if (screen == Screen.Library) FontWeight.Bold else FontWeight.Normal) },
            selected = screen == Screen.Library,
            onClick = { onNavigate(Screen.Library) },
            colors = colors
        )
    }
}

// ============================================================
// Miniplayer / audio bar
// ============================================================
@Composable
private fun rememberIsPlaying(controller: MediaController?): Boolean {
    var playing by remember(controller) { mutableStateOf(false) }
    LaunchedEffect(controller) {
        while (true) {
            playing = controller?.isPlaying == true
            delay(400)
        }
    }
    return playing
}

@Composable
private fun MiniPlayerCard(
    video: VideoItem,
    controller: MediaController?,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    onAudio: () -> Unit
) {
    val playing = rememberIsPlaying(controller)
    Surface(
        color = Color(0xFF181818),
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 10.dp,
        modifier = Modifier.width(212.dp).border(1.dp, Color(0xFF3D3D3D), RoundedCornerShape(14.dp))
    ) {
        Column {
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black).clickable { onExpand() }
            ) {
                if (video.isDirect) {
                    PlayerHost(player = controller, modifier = Modifier.fillMaxSize())
                } else {
                    YtPlayer(video = video, modifier = Modifier.fillMaxSize(), muted = true, autoStart = true)
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(30.dp).clip(CircleShape).background(Color(0xAA000000))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close player", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(video.title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(video.channel, color = DimColor, fontSize = 11.sp)
                }
                if (video.isDirect) {
                    IconButton(onClick = {
                        val c = controller ?: return@IconButton
                        if (c.isPlaying) c.pause() else { c.volume = 1f; c.play() }
                    }, modifier = Modifier.size(36.dp)) {
                        Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onAudio, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Headphones, contentDescription = "Background play", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = onExpand, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Fullscreen, contentDescription = "Open player", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun AudioBarCard(
    video: VideoItem,
    controller: MediaController?,
    onExpand: () -> Unit,
    onClose: () -> Unit
) {
    val playing = rememberIsPlaying(controller)
    val transition = rememberInfiniteTransition(label = "eq")
    Surface(
        color = Color(0xFF1B1B1B),
        shape = RoundedCornerShape(15.dp),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF3D3D3D), RoundedCornerShape(15.dp))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.height(22.dp).padding(end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                listOf(0, 150, 300, 450).forEachIndexed { index, delayMs ->
                    val scale by transition.animateFloat(
                        initialValue = if (playing) 0.35f else 0.35f,
                        targetValue = if (playing) 1f else 0.35f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(450, delayMillis = delayMs),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "eq$index"
                    )
                    Box(
                        Modifier.width(4.dp).height(22.dp).clip(RoundedCornerShape(2.dp))
                            .background(PremiumBrush)
                            .graphicsLayer { scaleY = scale }
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(video.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${video.channel} • Background play", color = DimColor, fontSize = 12.sp)
            }
            IconButton(onClick = {
                val c = controller ?: return@IconButton
                if (c.isPlaying) c.pause() else { c.volume = 1f; c.play() }
            }) {
                Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (playing) "Pause" else "Play", tint = Color.White)
            }
            IconButton(onClick = onExpand) {
                Icon(Icons.Filled.Fullscreen, contentDescription = "Open player", tint = Color.White, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close player", tint = Color.White, modifier = Modifier.size(19.dp))
            }
        }
    }
}

// ============================================================
// Dialogs
// ============================================================
@Composable
private fun UpdateDialog(
    info: UpdateInfo,
    downloading: Boolean,
    progress: Float,
    downloaded: Boolean,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        title = { Text("Update available", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "SubhuTube ${info.versionName} is ready (you have ${BuildConfig.VERSION_NAME}).",
                    color = DimColor, fontSize = 14.sp
                )
                if (info.notes.isNotBlank()) {
                    Text(
                        info.notes,
                        color = DimColor, fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                if (downloading) {
                    SpacerH(16)
                    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                    Text(
                        "Downloading update\u2026 ${(progress * 100).toInt()}%",
                        color = DimColor, fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else if (downloaded) {
                    Text(
                        "Download complete \u2014 tap Install to update. Your library and settings stay intact.",
                        color = Color(0xFF7EE2A0), fontSize = 13.5.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (downloaded) onInstall() else onDownload() },
                enabled = !downloading
            ) {
                Text(if (downloaded) "Install update" else "Download update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !downloading) { Text("Later") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadDialog(
    onDismiss: () -> Unit,
    onAdd: (url: String, title: String, category: String) -> Unit
) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tech") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text("  Add a video", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = url, onValueChange = { url = it; error = null },
                    label = { Text("Video link") },
                    placeholder = { Text("youtube.com/watch?v=… or …/video.mp4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
                Text("Category", color = DimColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Catalog.categories.filter { it != "All" }) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                if (error != null) {
                    Text(error!!, color = Color(0xFFFF8296), fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                }
                Text(
                    "YouTube links play through the official embed. Direct .mp4/.webm links play in the ad-free SubhuTube player with full download, PiP and background play — only add files you own or are licensed to share.",
                    color = DimColor, fontSize = 12.5.sp, lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val u = url.trim()
                if (LinkParser.youtubeId(u) != null || LinkParser.isDirectUrl(u)) {
                    onAdd(u, title.trim(), category)
                } else {
                    error = "Paste a valid YouTube link (watch, shorts or youtu.be) or a direct .mp4/.webm link."
                }
            }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Text(" Add video")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DownloadDialog(
    video: VideoItem,
    onDismiss: () -> Unit,
    onThumbnail: () -> Unit,
    onBookmark: () -> Unit,
    onShareLink: () -> Unit,
    onWatchNow: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text("  Download", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(width = 132.dp, height = 76.dp).clip(RoundedCornerShape(10.dp))) {
                        RemoteImage(video.thumbnail, Modifier.fillMaxSize())
                    }
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(video.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(video.channel, color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                Text(
                    "This is a YouTube video. YouTube's terms reserve full-video downloads for YouTube Premium inside YouTube's own apps, so SubhuTube doesn't copy YouTube streams. Premium downloads here are instant for every direct MP4 in the library — and for YouTube videos you can grab:",
                    color = DimColor, fontSize = 13.sp, lineHeight = 19.sp,
                    modifier = Modifier.padding(top = 14.dp)
                )
                DownloadOption(Icons.Filled.PlayArrow, "Download thumbnail", "Full-size artwork as a JPG in your Downloads folder") { onDismiss(); onThumbnail() }
                DownloadOption(Icons.Filled.Bookmark, "Save offline bookmark", "Find it anytime in Downloads; streams when online") { onBookmark() }
                DownloadOption(Icons.Filled.Share, "Copy YouTube link", "Share it anywhere — opens on YouTube") { onDismiss(); onShareLink() }
            }
        },
        confirmButton = {
            Button(onClick = onWatchNow) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                Text(" Watch now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DownloadOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Surface(
        color = Panel2Color,
        shape = RoundedCornerShape(13.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clickable { onClick() }
    ) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x33FF0033)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFFFF8296), modifier = Modifier.size(20.dp))
            }
            Column(Modifier.padding(start = 13.dp)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}
