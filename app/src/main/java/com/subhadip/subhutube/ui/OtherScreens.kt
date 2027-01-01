package com.subhadip.subhutube.ui

import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subhadip.subhutube.BuildConfig
import com.subhadip.subhutube.data.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// ============================================================
// Library
// ============================================================
@Composable
fun LibraryScreen(
    state: AppState,
    onNavigate: (Screen) -> Unit,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSearchChannel: (String) -> Unit
) {
    val tiles = listOf(
        Triple(Icons.Filled.History, "History", state.history.size) to Screen.History,
        Triple(Icons.Filled.Schedule, "Watch Later", state.watchLater.size) to Screen.WatchLater,
        Triple(Icons.Filled.Favorite, "Liked videos", state.liked.size) to Screen.Liked,
        Triple(Icons.Filled.Download, "Downloads", state.downloads.size) to Screen.Downloads,
        Triple(Icons.Filled.VideoLibrary, "Your Videos", state.customVideos.size) to Screen.YourVideos,
        Triple(Icons.Filled.Subscriptions, "Subscriptions", state.subscriptions.size) to Screen.Subscriptions
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 30.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelAvatar(state.profileName, 76)
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text(state.profileName, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    "@${com.subhadip.subhutube.data.LinkParser.slugify(state.profileName)} • ${state.history.size} watched • ${state.subscriptions.size} subscriptions",
                    color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp)
                )
                Row(
                    Modifier.padding(top = 8.dp).clip(RoundedCornerShape(15.dp))
                        .background(Color(0x1AFFCF5C))
                        .border(1.dp, GoldColor.copy(alpha = 0.4f), RoundedCornerShape(15.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = GoldColor, modifier = Modifier.size(14.dp))
                    Text(" SubhuTube Premium • ₹0 plan active", color = GoldColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // tiles, 2 per row
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(2).forEach { rowTiles ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowTiles.forEach { (tile, dest) ->
                        Surface(
                            color = PanelColor,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).clickable { onNavigate(dest) }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Icon(tile.first, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(24.dp))
                                Text(tile.second, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                                Text("${tile.third} items", color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                    if (rowTiles.size == 1) Box(Modifier.weight(1f))
                }
            }
        }

        LibrarySection("History", state.history, Screen.History, state, onOpen, onDownload, onShare, onSearchChannel, onNavigate)
        LibrarySection("Watch Later", state.watchLater, Screen.WatchLater, state, onOpen, onDownload, onShare, onSearchChannel, onNavigate)
        LibrarySection("Liked videos", state.liked, Screen.Liked, state, onOpen, onDownload, onShare, onSearchChannel, onNavigate)

        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Downloads", Modifier.weight(1f))
                TextButton(onClick = { onNavigate(Screen.Downloads) }) { Text("Open Downloads") }
            }
            if (state.downloads.isEmpty()) {
                Text("No downloads yet — MP4s you download will appear here and in your device Downloads folder.", color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            } else {
                state.downloads.take(4).forEach { d ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(12.dp)).background(PanelColor).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = Color(0xFFFF8296))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(d.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${d.format} • ${if (d.sizeBytes > 0) formatBytes(d.sizeBytes) else "Bookmark"} • ${formatDate(d.dateMs)}", color = DimColor, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (state.history.isEmpty() && state.watchLater.isEmpty() && state.liked.isEmpty() && state.downloads.isEmpty()) {
            EmptyState(
                Icons.Filled.VideoLibrary,
                "Your library is empty — for now",
                "Watch a video, tap Like or Save, download an MP4 — everything collects right here."
            )
        }
    }
}

@Composable
private fun LibrarySection(
    title: String,
    ids: List<String>,
    dest: Screen,
    state: AppState,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSearchChannel: (String) -> Unit,
    onNavigate: (Screen) -> Unit
) {
    val vids = ids.mapNotNull { state.byId(it) }.take(4)
    if (vids.isEmpty()) return
    Column(Modifier.padding(top = 26.dp)) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(title, Modifier.weight(1f))
            TextButton(onClick = { onNavigate(dest) }) { Text("View all") }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            items(vids, key = { it.id }) { v ->
                Box(Modifier.size(width = 300.dp, height = 260.dp)) {
                    VideoCard(v, state, { onOpen(v) }, { onDownload(v) }, { onShare(v) }, { onSearchChannel(v.channel) })
                }
            }
        }
    }
}

// ============================================================
// Generic list (history / watch later / liked / your videos)
// ============================================================
@Composable
fun VideoListScreen(
    title: String,
    icon: ImageVector,
    videos: List<VideoItem>,
    state: AppState,
    emptyTitle: String,
    emptyText: String,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSearchChannel: (String) -> Unit,
    onBrowse: () -> Unit,
    onAddVideo: (() -> Unit)? = null,
    onClearAll: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(26.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${videos.size} videos", color = DimColor, fontSize = 13.sp)
            }
            if (onClearAll != null && videos.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(17.dp))
                    Text(" Clear all", color = Color(0xFFFF6B81))
                }
            }
            if (onAddVideo != null) {
                Button(onClick = onAddVideo) {
                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(17.dp))
                    Text(" Add video", fontSize = 13.sp)
                }
            }
        }
        if (videos.isEmpty()) {
            EmptyState(
                icon, emptyTitle, emptyText,
                if (onAddVideo != null) "Add a video" else "Browse videos",
                onAction = onAddVideo ?: onBrowse
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                items(videos, key = { it.id }) { v ->
                    VideoCard(v, state, { onOpen(v) }, { onDownload(v) }, { onShare(v) }, { onSearchChannel(v.channel) })
                }
            }
        }
    }
}

// ============================================================
// Subscriptions
// ============================================================
@Composable
fun SubscriptionsScreen(
    state: AppState,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSearchChannel: (String) -> Unit,
    onBrowse: () -> Unit
) {
    val context = LocalContext.current
    val feed = state.allVideos.filter { state.subscriptions.contains(it.channel) && !it.isShort }
    LazyColumn(contentPadding = PaddingValues(bottom = 30.dp)) {
        item {
            Column(Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Subscriptions, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(26.dp))
                    Text("Subscriptions", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                items(state.channels(), key = { it.first }) { (name, subs) ->
                    val subbed = state.subscriptions.contains(name)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.size(width = 110.dp, height = 150.dp)) {
                        ChannelAvatar(name, 54)
                        Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                        Text(subs.ifBlank { "Channel" }, color = DimColor, fontSize = 11.sp)
                        Button(
                            onClick = {
                                state.toggleSubscribe(name)
                                Toast.makeText(context, if (subbed) "Unsubscribed from $name" else "Subscribed to $name", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (subbed) Panel2Color else Color.White,
                                contentColor = if (subbed) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(top = 7.dp).height(34.dp)
                        ) {
                            Text(if (subbed) "Subscribed" else "Subscribe", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (feed.isEmpty()) {
            item {
                EmptyState(
                    Icons.Filled.Subscriptions,
                    "Channels you subscribe to will show here",
                    "Subscribe to a channel above and its latest videos land right here.",
                    "Browse videos"
                ) { onBrowse() }
            }
        } else {
            items(feed, key = { it.id }) { v ->
                Box(Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
                    VideoCard(v, state, { onOpen(v) }, { onDownload(v) }, { onShare(v) }, { onSearchChannel(v.channel) })
                }
            }
        }
    }
}

// ============================================================
// Downloads
// ============================================================
@Composable
fun DownloadsScreen(
    state: AppState,
    onOpen: (VideoItem) -> Unit,
    onRedownload: (VideoItem) -> Unit,
    onBrowse: () -> Unit,
    onAddVideo: () -> Unit
) {
    val context = LocalContext.current
    val files = state.downloads.filter { it.kind == "file" }
    val totalSize = state.downloads.sumOf { it.sizeBytes }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Download, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(26.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("Downloads", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${state.downloads.size} saved • files live in your device Downloads folder", color = DimColor, fontSize = 13.sp)
            }
            Button(onClick = onAddVideo, contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text("+ Add link", fontSize = 13.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMini("${files.size}", "MP4 files", Modifier.weight(1f))
            StatMini("${state.downloads.size - files.size}", "Bookmarks", Modifier.weight(1f))
            StatMini(formatBytes(totalSize), "Downloaded", Modifier.weight(1f))
        }
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0x1AFFCF5C)).border(1.dp, GoldColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = GoldColor, modifier = Modifier.size(18.dp))
            Text("  Premium downloads: Unlimited • ₹0", color = Color(0xFFD9B8A3), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        if (state.downloads.isEmpty()) {
            EmptyState(
                Icons.Filled.Download,
                "No downloads yet",
                "Open any MP4 video and tap Download MP4 — or tap Download on a YouTube video to save a thumbnail and offline bookmark.",
                "Browse videos"
            ) { onBrowse() }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.downloads, key = { it.uid }) { d ->
                    val video = state.byId(d.videoId)
                    Surface(color = PanelColor, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(width = 130.dp, height = 74.dp).clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = video != null) { video?.let(onOpen) }
                            ) {
                                if (video != null) {
                                    RemoteImage(video.thumbnail, Modifier.fillMaxSize())
                                } else {
                                    Box(Modifier.fillMaxSize().background(Color(0xFF222222)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = DimColor)
                                    }
                                }
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(d.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${d.channel} • ${d.format} • ${formatDate(d.dateMs)}", color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                                Text(
                                    if (d.kind == "file") "Saved to device ${if (d.sizeBytes > 0) "• " + formatBytes(d.sizeBytes) else ""}"
                                    else "Offline bookmark • streams online",
                                    color = Color(0xFFFF8296), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (video != null) {
                                    IconButton(onClick = { onOpen(video) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
                                    }
                                    if (d.kind == "file" && video.isDirect) {
                                        IconButton(onClick = { onRedownload(video) }) {
                                            Icon(Icons.Filled.Download, contentDescription = "Re-download", tint = DimColor)
                                        }
                                    }
                                }
                                IconButton(onClick = {
                                    state.removeDownload(d.uid)
                                    Toast.makeText(context, "Removed from Downloads", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = DimColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(color = PanelColor, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(label, color = DimColor, fontSize = 12.sp)
        }
    }
}

// ============================================================
// Premium
// ============================================================
@Composable
fun PremiumScreen(state: AppState) {
    val context = LocalContext.current
    var faqOpen by remember { mutableIntStateOf(0) }
    val features = listOf(
        Triple(Icons.Filled.Verified, "Ad-free interface", "No sponsored slots, no interruptions in the SubhuTube player and feed — ever. ₹0."),
        Triple(Icons.Filled.Headphones, "Background play", "Send any direct video to audio-only mode and keep listening while you use the app. The system media notification keeps controls in reach."),
        Triple(Icons.Filled.Download, "Free MP4 downloads", "Every direct / creator-owned video downloads in full MP4 to your device Downloads folder. Saved offline, yours forever."),
        Triple(Icons.Filled.PlayArrow, "Miniplayer & PiP", "Shrink playback into a floating miniplayer, or pop it into picture-in-picture over other apps (press Home while watching)."),
        Triple(Icons.Filled.Bolt, "Shorts, unlimited", "Full-screen vertical Shorts with like, share and one-tap MP4 download on every clip."),
        Triple(Icons.Filled.VideoLibrary, "Premium library", "Liked videos, Watch Later, History, Subscriptions and Downloads — all on this device, no account needed.")
    )
    val rows = listOf(
        Triple("Ads & sponsored slots", "Yes", "None in our UI or player"),
        Triple("Background / audio play", "Premium only", "Included free"),
        Triple("Miniplayer & PiP", "Premium only", "Included free"),
        Triple("Download videos", "Premium, in-app only", "Free MP4 for direct & creator-owned files"),
        Triple("Shorts", "Yes", "Yes — with MP4 download"),
        Triple("Price", "₹119/month+", "₹0 forever")
    )
    val faqs = listOf(
        "Is SubhuTube Premium really free?" to "Yes. There is no checkout and no trial expiring later — Premium features are switched on for this device at ₹0. It is supported by the project owner, not by ads.",
        "Can I download any YouTube video?" to "YouTube's terms only allow downloading through YouTube's own Premium feature, so SubhuTube never copies YouTube streams. Instead: all direct MP4s (openly-licensed films and any link you add of your own/licensed content) download free. For YouTube videos, the Download button saves the thumbnail and an offline bookmark.",
        "Will YouTube videos show ads in the embed?" to "YouTube videos play through the official embed player, so YouTube may occasionally show its own platform ads inside that player — no third-party app can legally remove those. SubhuTube itself adds zero ad slots, and our direct-MP4 library is 100% ad-free.",
        "Where do downloads go?" to "Your phone's Downloads folder (Downloads/SubhuTube), and a record is kept on the Downloads tab (title, format, date) so you can re-download or remove entries anytime."
    )

    LazyColumn(contentPadding = PaddingValues(bottom = 40.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(top = 34.dp, bottom = 8.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(78.dp).clip(RoundedCornerShape(23.dp)).background(PremiumBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Text("SUBHUTUBE PREMIUM", color = GoldColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 18.dp))
                Text(
                    "All of Premium.",
                    color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 10.dp)
                )
                Text(
                    "₹0. Forever.",
                    style = TextStyle(brush = PremiumBrush, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    "The full premium-style experience — ad-free interface, background play, miniplayer, PiP and free downloads for direct videos — without the subscription.",
                    color = DimColor, fontSize = 15.sp, lineHeight = 22.sp,
                    modifier = Modifier.padding(top = 14.dp, start = 8.dp, end = 8.dp)
                )
                if (state.premium) {
                    Row(
                        Modifier.padding(top = 22.dp).clip(RoundedCornerShape(26.dp))
                            .background(Color(0x232EA043)).border(1.dp, Color(0xFF2EA043).copy(alpha = 0.6f), RoundedCornerShape(26.dp))
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF7EE2A0), modifier = Modifier.size(19.dp))
                        Text("  Premium active on this device — ₹0 plan", color = Color(0xFF7EE2A0), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            state.updatePremium(true)
                            Toast.makeText(context, "Welcome to SubhuTube Premium — free forever", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.padding(top = 22.dp),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Activate Premium free", fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    Modifier.padding(top = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    HeroStat("₹0", "forever")
                    HeroStat("0", "ad slots")
                    HeroStat("MP4", "downloads")
                    HeroStat("∞", "Shorts")
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                features.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { (icon, title, text) ->
                            Surface(color = PanelColor, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(16.dp)) {
                                    Box(
                                        Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x33FF0033)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = Color(0xFFFF8296), modifier = Modifier.size(22.dp))
                                    }
                                    Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                                    Text(text, color = DimColor, fontSize = 12.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                        if (pair.size == 1) Box(Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Surface(
                color = PanelColor, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Free YouTube vs SubhuTube Premium", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    SpacerH(14)
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Text("Feature", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                        Text("YouTube (free)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("SubhuTube", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                    }
                    rows.forEach { (a, b, c) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
                            Text(a, color = Color(0xFFF1F1F1), fontSize = 13.sp, modifier = Modifier.weight(1.2f))
                            Text(b, color = DimColor, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text(c, color = Color(0xFF7EE2A0), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                        }
                    }
                    Text(
                        "SubhuTube is an independent project and is not affiliated with YouTube or Google. YouTube videos play through the official embed player. Downloads are provided only for direct files and content you own or are licensed to download.",
                        color = DimColor, fontSize = 12.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
        item {
            Surface(
                color = PanelColor, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Questions, answered honestly", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    faqs.forEachIndexed { i, (q, a) ->
                        Column(Modifier.padding(top = 6.dp)) {
                            Row(
                                Modifier.fillMaxWidth().clickable { faqOpen = if (faqOpen == i) -1 else i }.padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(q, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Filled.ExpandMore, contentDescription = null, tint = DimColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (faqOpen == i) {
                                Text(a, color = DimColor, fontSize = 13.5.sp, lineHeight = 20.sp, modifier = Modifier.padding(bottom = 10.dp, end = 16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(label, color = DimColor, fontSize = 12.sp)
    }
}

@Composable
fun SpacerH(h: Int) {
    Box(Modifier.height(h.dp))
}

// ============================================================
// Settings (+ playback verification)
// ============================================================
data class VerifyResult(val id: String, val title: String, val ok: Boolean, val detail: String)

suspend fun verifyDirect(video: VideoItem): VerifyResult = withContext(Dispatchers.IO) {
    try {
        val conn = (URL(video.src).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Range", "bytes=0-1023")
            setRequestProperty("User-Agent", "Mozilla/5.0 SubhuTube Android")
        }
        val code = conn.responseCode
        conn.disconnect()
        VerifyResult(
            video.id, video.title, code in 200..206,
            if (code in 200..206) "MP4 reachable (HTTP $code) — plays in ExoPlayer"
            else "Server returned HTTP $code"
        )
    } catch (e: Exception) {
        VerifyResult(video.id, video.title, false, "Network error: ${e.message ?: "blocked"}")
    }
}

suspend fun verifyYouTube(video: VideoItem): VerifyResult = withContext(Dispatchers.IO) {
    try {
        val url = "https://www.youtube.com/oembed?url=" +
            URLEncoder.encode("https://www.youtube.com/watch?v=${video.ytId}", "UTF-8") + "&format=json"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("User-Agent", "Mozilla/5.0 SubhuTube Android")
        }
        val code = conn.responseCode
        conn.disconnect()
        VerifyResult(
            video.id, video.title, code == 200,
            if (code == 200) "Embeddable — plays in the SubhuTube player"
            else "Not embeddable (HTTP $code)"
        )
    } catch (e: Exception) {
        VerifyResult(video.id, video.title, false, "Network error: ${e.message ?: "blocked"}")
    }
}

@Composable
fun SettingsScreen(
    state: AppState,
    onOpenPremium: () -> Unit,
    updateMessage: String,
    updateAvailable: Boolean,
    updateActionLabel: String,
    onCheckUpdates: () -> Unit,
    onUpdateAction: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(state.profileName) { mutableStateOf(state.profileName) }
    var email by remember(state.profileEmail) { mutableStateOf(state.profileEmail) }
    var apiKey by remember(state.ytApiKey) { mutableStateOf(state.ytApiKey) }
    var confirmClear by remember { mutableStateOf(false) }
    var verifyResults by remember { mutableStateOf<List<VerifyResult>>(emptyList()) }
    var verifying by remember { mutableStateOf(false) }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(26.dp))
                Text("Settings", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
            }
        }

        item {
            SettingsCard("Profile") {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Display name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SpacerH(12)
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email (local only)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SpacerH(14)
                Button(
                    onClick = {
                        state.saveProfile(name, email)
                        toast("Profile saved on this device")
                    }
                ) { Text("Save profile") }
                Text(
                    "Your name and email never leave this phone — there is no SubhuTube server account.",
                    color = DimColor, fontSize = 12.5.sp, modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        item {
            SettingsCard("Playback") {
                SettingToggleRow("Autoplay next video", "Automatically play the next Up Next video when one ends.", state.autoplay) {
                    state.updateAutoplay(it); toast("Autoplay ${if (it) "On" else "Off"}")
                }
                SettingToggleRow("Premium plan", "Ad-free UI, background play, miniplayer, PiP and free MP4 downloads.", state.premium) {
                    state.updatePremium(it); toast(if (it) "Premium active — ₹0" else "Premium off — free plan")
                }
                TextButton(onClick = onOpenPremium) { Text("View Premium details") }
            }
        }

        item {
            SettingsCard("App updates") {
                Text(
                    "You\u2019re on SubhuTube ${BuildConfig.VERSION_NAME}. SubhuTube checks GitHub Releases automatically when the app opens \u2014 if a newer version exists, an update prompt appears here and on launch, with one-tap download and install. No more downloading APKs from GitHub by hand.",
                    color = DimColor, fontSize = 13.sp, lineHeight = 19.sp
                )
                if (updateMessage.isNotBlank()) {
                    Text(
                        updateMessage,
                        color = if (updateAvailable) Color(0xFF7EE2A0) else DimColor,
                        fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                SpacerH(14)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onCheckUpdates) { Text("Check for updates") }
                    if (updateAvailable) {
                        Button(onClick = onUpdateAction) { Text(updateActionLabel) }
                    }
                }
            }
        }

        item {
            SettingsCard("Verify playback — can every video play?") {
                Text(
                    "Runs a real test on this phone and network: every MP4 is checked at its server, every YouTube video is checked that it allows embedding. Results update live, video by video.",
                    color = DimColor, fontSize = 13.sp, lineHeight = 19.sp
                )
                SpacerH(12)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = {
                            if (verifying) return@Button
                            verifying = true
                            verifyResults = emptyList()
                            scope.launch {
                                val list = state.allVideos
                                for (v in list) {
                                    val r = if (v.isDirect) verifyDirect(v) else verifyYouTube(v)
                                    verifyResults = verifyResults + r
                                }
                                verifying = false
                                val passed = verifyResults.count { it.ok }
                                toast("Check complete: $passed/${verifyResults.size} playable")
                            }
                        },
                        enabled = !verifying
                    ) {
                        if (verifying) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                            Text("  Verifying…")
                        } else {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("  Verify all videos now")
                        }
                    }
                    if (verifyResults.isNotEmpty() && !verifying) {
                        Text(
                            "  ${verifyResults.count { it.ok }}/${verifyResults.size} playable",
                            color = Color(0xFF7EE2A0), fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                    }
                }
                verifyResults.forEach { r ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141414)).padding(11.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            Modifier.clip(RoundedCornerShape(6.dp))
                                .background(if (r.ok) Color(0x262EA043) else Color(0x26E03131))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(if (r.ok) "✓ Plays" else "✗ Failed", color = if (r.ok) Color(0xFF7EE2A0) else Color(0xFFFF8296), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text(r.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(r.detail, color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }

        item {
            SettingsCard("Live YouTube search (optional)") {
                Text(
                    "Without a key, search covers the built-in library. Add a free YouTube Data API v3 key and search becomes live across all of YouTube — results still play here through the official embed. The key is stored only on this device. Get one at console.cloud.google.com/apis/library/youtube.googleapis.com",
                    color = DimColor, fontSize = 13.sp, lineHeight = 19.sp
                )
                SpacerH(12)
                OutlinedTextField(
                    value = apiKey, onValueChange = { apiKey = it },
                    label = { Text("YouTube Data API key") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SpacerH(12)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {
                        state.updateYtApiKey(apiKey)
                        toast(if (apiKey.isBlank()) "API key cleared — using library search" else "API key saved — search is now live")
                    }) { Text("Save key") }
                    TextButton(onClick = {
                        apiKey = ""; state.updateYtApiKey(""); toast("API key cleared")
                    }) { Text("Clear key") }
                }
            }
        }

        item {
            Surface(
                color = PanelColor, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x66E03131), RoundedCornerShape(16.dp))
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Your data on this device", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "History, likes, subscriptions, downloads list, comments and settings are stored locally on this phone only.",
                        color = DimColor, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
                    )
                    if (!confirmClear) {
                        Button(
                            onClick = { confirmClear = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA41623), contentColor = Color.White)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(17.dp))
                            Text("  Clear all local data")
                        }
                    } else {
                        Text("Delete watch history, likes, subscriptions, downloads list and settings from this phone?", color = Color(0xFFFFB3B3), fontSize = 14.sp)
                        SpacerH(12)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    state.resetAll()
                                    name = "Subhadip"; email = "hello@subhutube.app"; apiKey = ""
                                    verifyResults = emptyList()
                                    confirmClear = false
                                    toast("Local data cleared")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA41623), contentColor = Color.White)
                            ) { Text("Yes, clear everything") }
                            TextButton(onClick = { confirmClear = false }) { Text("Keep my data") }
                        }
                    }
                }
            }
        }

        item {
            Text(
                "SubhuTube Premium v1.0.0 • Kotlin + Jetpack Compose + Media3\nNot affiliated with YouTube or Google",
                color = Color(0xFF6F6F6F), fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(color = PanelColor, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 14.dp))
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = DimColor, fontSize = 12.5.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// ============================================================
// Search
// ============================================================
@Composable
fun SearchScreen(
    state: AppState,
    initialQuery: String,
    results: List<VideoItem>,
    searching: Boolean,
    notice: String,
    onSubmitSearch: (String) -> Unit,
    onLiveSearch: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit
) {
    val context = LocalContext.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    // Search-as-you-type over the built-in library (debounced), like YouTube.
    // Full submits (keyboard/init) still handle links and live API search.
    LaunchedEffect(query) {
        val q = query.trim()
        if (q.isNotBlank() && q != initialQuery.trim()) {
            delay(350)
            onLiveSearch(query)
        }
    }

    fun openBrowserSearch() {
        try {
            val url = "https://www.youtube.com/results?search_query=" +
                URLEncoder.encode(initialQuery.trim(), "UTF-8")
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show()
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) {
                query = text
                onSubmitSearch(text)
            }
        }
    }

    val suggestions = remember(query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) emptyList()
        else {
            val out = LinkedHashSet<String>()
            for (v in state.allVideos) {
                if (v.title.lowercase().contains(q)) out.add(v.title)
                if (v.channel.lowercase().contains(q)) out.add(v.channel)
            }
            out.take(7).toList()
        }
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 30.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search — or paste a YouTube / MP4 link") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).focusRequester(focusRequester),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(query) })
                )
                IconButton(onClick = { onSubmitSearch(query) }) {
                    Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.White)
                }
                IconButton(onClick = {
                    try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your search")
                        }
                        voiceLauncher.launch(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Voice search is not available on this device", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(Icons.Filled.Mic, contentDescription = "Voice search", tint = Color.White)
                }
            }
            if (searching) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = RedColor)
                    Text("  Searching YouTube live…", color = DimColor, fontSize = 13.sp)
                }
            } else if (notice.isNotBlank()) {
                Text(notice, color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            } else if (state.ytApiKey.isBlank()) {
                Text(
                    "Library search — add a free YouTube Data API key in Settings for live YouTube-wide search.",
                    color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            if (initialQuery.isNotBlank()) {
                Text(
                    "Results for “$initialQuery”",
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 4.dp)
                )
            }
        }

        if (query.isNotBlank() && results.isEmpty() && !searching && initialQuery.isBlank()) {
            items(suggestions) { s ->
                Row(
                    Modifier.fillMaxWidth().clickable {
                        query = s
                        onSubmitSearch(s)
                    }.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = DimColor, modifier = Modifier.size(17.dp))
                    Text(s, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 14.dp))
                }
            }
        }

        if (results.isEmpty() && !searching && initialQuery.isNotBlank()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 44.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = DimColor, modifier = Modifier.size(52.dp))
                    Text(
                        "No matches in the built-in library",
                        color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Text(
                        "Try different keywords, or paste a full YouTube / MP4 link above to open it directly. You can also search all of YouTube in your browser, or enable live in-app search with a free YouTube Data API key in Settings.",
                        color = DimColor, fontSize = 13.5.sp, lineHeight = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    SpacerH(18)
                    Button(onClick = { openBrowserSearch() }) { Text("Search on YouTube") }
                    SpacerH(6)
                    TextButton(onClick = onOpenSettings) { Text("Enable live search in Settings") }
                }
            }
        }

        items(results, key = { it.id }) { v ->
            Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                VideoRow(
                    video = v,
                    onOpen = { onOpen(v) },
                    onDownload = { onDownload(v) },
                    compact = false
                )
            }
        }
    }
}
