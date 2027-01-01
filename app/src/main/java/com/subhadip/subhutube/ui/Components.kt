package com.subhadip.subhutube.ui

import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.subhadip.subhutube.data.VideoItem

val PremiumBrush = Brush.linearGradient(listOf(Color(0xFFFF0033), Color(0xFFFF6A00)))

@Composable
fun Logo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(width = 38.dp, height = 27.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(PremiumBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            "Subhu",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            modifier = Modifier.padding(start = 7.dp)
        )
        Text("Tube", color = Color(0xFFFF2D55), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
        Box(
            Modifier
                .padding(start = 6.dp, bottom = 12.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color.Transparent)
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text("PREMIUM", color = GoldColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun ChannelAvatar(channel: String, size: Int = 40, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(channelColor(channel)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials(channel),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.38f).sp
        )
    }
}

@Composable
private fun DurationBadge(video: VideoItem) {
    val isLive = video.duration == "LIVE"
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isLive) Color(0xFFCC0000) else Color(0xCC000000))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(video.duration, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DirectBadge() {
    Row(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PremiumBrush)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
        Text(" MP4", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun VideoCard(
    video: VideoItem,
    state: AppState,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onSearchChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpen() }
        ) {
            RemoteImage(video.thumbnail, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.BottomEnd).padding(8.dp)) { DurationBadge(video) }
            if (video.isDirect) {
                Box(Modifier.align(Alignment.BottomStart).padding(8.dp)) { DirectBadge() }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            ChannelAvatar(video.channel, 36, Modifier.clickable { onSearchChannel() })
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(
                    video.title,
                    color = Color(0xFFF1F1F1),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onOpen() }
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                    Text(video.channel, color = DimColor, fontSize = 13.sp)
                    if (video.verified) {
                        Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = DimColor, modifier = Modifier.size(14.dp).padding(start = 2.dp))
                    }
                }
                Text("${video.viewsLabel} • ${video.age}", color = DimColor, fontSize = 13.sp)
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More actions", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(if (state.watchLater.contains(video.id)) "Remove from Watch Later" else "Save to Watch Later") },
                        leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null) },
                        onClick = { menuOpen = false; state.toggleWatchLater(video.id) }
                    )
                    DropdownMenuItem(
                        text = { Text("Download") },
                        leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null) },
                        onClick = { menuOpen = false; onDownload() }
                    )
                    DropdownMenuItem(
                        text = { Text("Share") },
                        leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                        onClick = { menuOpen = false; onShare() }
                    )
                    DropdownMenuItem(
                        text = { Text("Not interested") },
                        leadingIcon = { Icon(Icons.Filled.VisibilityOff, contentDescription = null) },
                        onClick = { menuOpen = false; state.hideVideo(video.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun VideoRow(
    video: VideoItem,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpen() }
            .padding(6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .size(width = if (compact) 168.dp else 290.dp, height = if (compact) 94.dp else 163.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            RemoteImage(video.thumbnail, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.BottomEnd).padding(6.dp)) { DurationBadge(video) }
            if (video.isDirect && !compact) {
                Box(Modifier.align(Alignment.BottomStart).padding(6.dp)) { DirectBadge() }
            }
        }
        Column(Modifier.weight(1f).padding(start = 10.dp, top = 2.dp)) {
            Text(
                video.title,
                color = Color(0xFFF1F1F1),
                fontSize = if (compact) 14.sp else 16.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text("${video.viewsLabel} • ${video.age}", color = DimColor, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 1.dp)) {
                Text(video.channel, color = DimColor, fontSize = 12.sp)
                if (video.verified) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = DimColor, modifier = Modifier.size(12.dp).padding(start = 2.dp))
                }
            }
            if (!compact && video.description.isNotBlank()) {
                Text(
                    video.description,
                    color = DimColor,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        IconButton(onClick = onDownload) {
            Icon(Icons.Filled.Download, contentDescription = "Download", tint = DimColor, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    text: String,
    actionLabel: String? = null,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(84.dp).clip(CircleShape).background(Panel2Color),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DimColor, modifier = Modifier.size(36.dp))
        }
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp), textAlign = TextAlign.Center)
        Text(text, color = DimColor, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 8.dp, bottom = 20.dp), textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** ExoPlayer surface via the shared MediaController (works in watch, miniplayer, shorts). */
@Composable
fun PlayerHost(
    player: Player?,
    modifier: Modifier = Modifier,
    useController: Boolean = true,
    resizeMode: Int = AspectRatioFrameLayout.RESIZE_MODE_FIT
) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                this.useController = useController
                this.resizeMode = resizeMode
                setShutterBackgroundColor(android.graphics.Color.BLACK)
            }
        },
        update = { pv ->
            pv.player = player
            pv.useController = useController
            pv.resizeMode = resizeMode
        },
        modifier = modifier
    )
}

fun ytHtml(ytId: String, portrait: Boolean, muted: Boolean): String {
    val params = buildString {
        append("autoplay=1&rel=0&modestbranding=1&playsinline=1")
        if (muted) append("&mute=1")
        if (portrait) append("&loop=1&playlist=").append(ytId)
    }
    val iframeStyle = if (portrait) {
        "position:absolute;top:0;left:50%;transform:translateX(-50%);width:316%;height:100%;border:0;"
    } else {
        "width:100%;height:100%;border:0;"
    }
    return """
        <html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden;position:relative}
        iframe{$iframeStyle}</style></head>
        <body><iframe src="https://www.youtube-nocookie.com/embed/$ytId?$params"
        allow="accelerometer; autoplay; encrypted-media; picture-in-picture; fullscreen"
        allowfullscreen></iframe></body></html>
    """.trimIndent()
}

/**
 * YouTube player (official embed in a WebView).
 * Watch/miniplayer: tap-to-play facade first (a user gesture lets YouTube
 * autoplay with sound). Shorts (portrait, autoStart): loads muted and loops,
 * centre-cropped to fill the 9:16 frame.
 */
@Composable
fun YtPlayer(
    video: VideoItem,
    modifier: Modifier = Modifier,
    portrait: Boolean = false,
    muted: Boolean = false,
    autoStart: Boolean = false
) {
    var started by remember(video.id, portrait) { mutableStateOf(autoStart) }
    Box(modifier.background(Color.Black)) {
        if (!started) {
            val thumb = "https://i.ytimg.com/vi/${video.ytId}/maxresdefault.jpg"
            RemoteImage(thumb, Modifier.fillMaxSize())
            Box(
                Modifier.fillMaxSize().background(Color(0x66000000)).clickable { started = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape).background(PremiumBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(36.dp))
                }
                Column(
                    Modifier.align(Alignment.BottomStart).padding(16.dp)
                ) {
                    Text(video.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Tap to play — with sound", color = Color(0xFFFFB199), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                }
            }
        } else {
            val html = remember(video.id, portrait, muted) { ytHtml(video.ytId, portrait, muted) }
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        webViewClient = WebViewClient()
                        loadDataWithBaseURL("https://www.youtube-nocookie.com", html, "text/html", "utf-8", null)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ---------------- playback helpers ----------------

fun mediaItemFor(video: VideoItem, startPosMs: Long): MediaItem {
    val metaBuilder = MediaMetadata.Builder()
        .setTitle(video.title)
        .setArtist(video.channel)
        .setAlbumTitle("SubhuTube")
    if (video.thumbnail.isNotBlank()) {
        metaBuilder.setArtworkUri(Uri.parse(video.thumbnail))
    }
    val builder = MediaItem.Builder()
        .setUri(video.src)
        .setMediaMetadata(metaBuilder.build())
    if (startPosMs > 0) {
        builder.setClippingConfiguration(
            MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(startPosMs)
                .build()
        )
    }
    return builder.build()
}

fun playDirectItem(controller: MediaController, video: VideoItem, startPosMs: Long, repeatOne: Boolean) {
    controller.setMediaItem(mediaItemFor(video, startPosMs))
    controller.repeatMode = if (repeatOne) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    controller.prepare()
    controller.play()
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        color = Color.White,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun VerifiedTick(modifier: Modifier = Modifier) {
    Icon(Icons.Filled.CheckCircle, contentDescription = "Verified", tint = DimColor, modifier = modifier.size(14.dp))
}
