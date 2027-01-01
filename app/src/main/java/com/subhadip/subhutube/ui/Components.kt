package com.subhadip.subhutube.ui

import android.content.Intent
import android.graphics.Matrix
import android.net.Uri
import android.view.TextureView
import android.view.View
import android.webkit.WebView
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import kotlinx.coroutines.delay
import androidx.media3.session.MediaController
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
            val progress = state.watchProgress[video.id] ?: 0f
            if (progress > 0.02f && progress < 0.98f) {
                Box(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth()
                        .height(3.dp).background(Color(0xFF3F3F3F))
                ) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxSize().background(Color(0xFFFF0033)))
                }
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

/**
 * Tracks which TextureView the shared player is currently bound to, so that
 * disposing an old host (watch page) never unbinds the new one (miniplayer).
 */
object ActiveVideoSurface {
    @Volatile var textureView: TextureView? = null

    fun bind(player: Player, view: TextureView) {
        textureView = view
        player.setVideoTextureView(view)
    }

    fun unbind(player: Player, view: TextureView) {
        if (textureView === view) {
            player.clearVideoTextureView(view)
            textureView = null
        }
    }
}

/** Letterbox-fit (or centre-crop when [fillCrop]) the video into the TextureView via a transform matrix. */
private fun applyTextureTransform(view: TextureView, video: VideoSize, fillCrop: Boolean) {
    val w = view.width.toFloat()
    val h = view.height.toFloat()
    val vw = video.width * video.pixelWidthHeightRatio
    val vh = video.height.toFloat()
    val matrix = Matrix()
    if (w > 0f && h > 0f && vw > 0f && vh > 0f) {
        val viewAspect = w / h
        val videoAspect = vw / vh
        if (fillCrop) {
            if (videoAspect > viewAspect) {
                val scale = videoAspect / viewAspect
                matrix.postScale(scale, 1f)
                matrix.postTranslate(-(scale - 1f) / 2f, 0f)
            } else {
                val scale = viewAspect / videoAspect
                matrix.postScale(1f, scale)
                matrix.postTranslate(0f, -(scale - 1f) / 2f)
            }
        } else {
            if (videoAspect > viewAspect) {
                val scale = viewAspect / videoAspect
                matrix.postScale(1f, scale)
                matrix.postTranslate(0f, (1f - scale) / 2f)
            } else {
                val scale = videoAspect / viewAspect
                matrix.postScale(scale, 1f)
                matrix.postTranslate((1f - scale) / 2f, 0f)
            }
        }
    }
    view.setTransform(matrix)
}

/**
 * Direct-video surface via TextureView (not SurfaceView).
 *
 * This is the fix for "audio plays but the picture is black": a SurfaceView
 * inside a scrolling list loses its surface when the item is recycled, while
 * a TextureView keeps rendering through scrolls, miniplayer moves and PiP.
 * Works in watch, miniplayer and shorts off the shared MediaController.
 */
@Composable
fun PlayerHost(
    player: Player?,
    modifier: Modifier = Modifier,
    fillCrop: Boolean = false
) {
    val context = LocalContext.current
    val textureView = remember { TextureView(context) }
    var videoSize by remember { mutableStateOf(VideoSize.UNKNOWN) }
    val latestSize by rememberUpdatedState(videoSize)
    val latestFillCrop by rememberUpdatedState(fillCrop)

    DisposableEffect(player) {
        val pl = player
        if (pl != null) {
            ActiveVideoSurface.bind(pl, textureView)
            val listener = object : Player.Listener {
                override fun onVideoSizeChanged(vs: VideoSize) {
                    videoSize = vs
                }
            }
            pl.addListener(listener)
            onDispose {
                pl.removeListener(listener)
                ActiveVideoSurface.unbind(pl, textureView)
            }
        } else {
            onDispose { }
        }
    }

    DisposableEffect(textureView) {
        val listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            applyTextureTransform(textureView, latestSize, latestFillCrop)
        }
        textureView.addOnLayoutChangeListener(listener)
        onDispose { textureView.removeOnLayoutChangeListener(listener) }
    }

    LaunchedEffect(videoSize, fillCrop) {
        if (videoSize.width > 0 && videoSize.height > 0) {
            textureView.post { applyTextureTransform(textureView, videoSize, fillCrop) }
        }
    }

    AndroidView(
        factory = { textureView },
        modifier = modifier.background(Color.Black)
    )
}

fun formatWatchTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    val hours = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, mins, secs) else "%d:%02d".format(mins, secs)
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
    val context = LocalContext.current
    var started by remember(video.id, portrait) { mutableStateOf(autoStart) }
    var loadFailed by remember(video.id, portrait) { mutableStateOf(false) }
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
        } else if (loadFailed) {
            Column(
                Modifier.fillMaxSize().background(Color(0xFF101010)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Couldn't load the YouTube player", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Check your connection and try again.", color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { loadFailed = false; started = false }) { Text("Retry") }
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.ytId}")))
                            } catch (e: Exception) {
                                loadFailed = false
                            }
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Panel2Color, contentColor = Color.White)
                    ) { Text("Open in YouTube") }
                }
            }
        } else {
            val html = remember(video.id, portrait, muted) { ytHtml(video.ytId, portrait, muted) }
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        // Hardware acceleration + opaque black background: prevents
                        // the classic "black video, audible sound" WebView failure.
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        webViewClient = object : WebViewClient() {
                            override fun onReceivedError(
                                view: WebView,
                                request: WebResourceRequest,
                                error: WebResourceError
                            ) {
                                if (request.isForMainFrame) loadFailed = true
                            }
                        }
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

// ---------------- YouTube-style controls for direct videos ----------------

@Composable
private fun SeekBar(
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
    onScrubbingChange: (Boolean) -> Unit,
    onSeek: (Long) -> Unit,
    slim: Boolean = false
) {
    var scrubMs by remember { mutableStateOf<Long?>(null) }
    val shownMs = scrubMs ?: positionMs
    val fraction = if (durationMs > 0) (shownMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val bufferedFraction = if (durationMs > 0) (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val containerWidth = maxWidth
        var barModifier = Modifier.fillMaxWidth().height(if (slim) 3.dp else 30.dp)
        if (!slim) {
            barModifier = barModifier.pointerInput(durationMs) {
                detectTapGestures { tap ->
                    if (durationMs > 0 && size.width > 0) {
                        val f = (tap.x / size.width).coerceIn(0f, 1f)
                        onSeek((f * durationMs).toLong())
                    }
                }
            }.pointerInput(durationMs) {
                detectDragGestures(
                    onDragStart = { start ->
                        if (durationMs > 0 && size.width > 0) {
                            val f = (start.x / size.width).coerceIn(0f, 1f)
                            scrubMs = (f * durationMs).toLong()
                            onScrubbingChange(true)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        if (durationMs > 0 && size.width > 0) {
                            val f = (change.position.x / size.width).coerceIn(0f, 1f)
                            scrubMs = (f * durationMs).toLong()
                        }
                    },
                    onDragEnd = {
                        scrubMs?.let(onSeek)
                        scrubMs = null
                        onScrubbingChange(false)
                    },
                    onDragCancel = {
                        scrubMs = null
                        onScrubbingChange(false)
                    }
                )
            }
        }
        Canvas(barModifier) {
            val centerY = size.height / 2f
            val trackStroke = 3.dp.toPx()
            drawLine(Color(0x40FFFFFF), Offset(0f, centerY), Offset(size.width, centerY), strokeWidth = trackStroke)
            if (bufferedFraction > 0f) {
                drawLine(Color(0x80FFFFFF), Offset(0f, centerY), Offset(size.width * bufferedFraction, centerY), strokeWidth = trackStroke)
            }
            if (fraction > 0f) {
                drawLine(Color(0xFFFF0033), Offset(0f, centerY), Offset(size.width * fraction, centerY), strokeWidth = if (slim) trackStroke else 4.dp.toPx())
            }
            if (!slim) {
                drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(size.width * fraction, centerY))
            }
        }
        if (!slim && scrubMs != null) {
            val bubbleX = (containerWidth * fraction - 26.dp).coerceIn(0.dp, (containerWidth - 64.dp).coerceAtLeast(0.dp))
            Box(
                Modifier.offset(x = bubbleX, y = (-32).dp)
                    .clip(RoundedCornerShape(9.dp)).background(Color(0xCC000000))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(formatWatchTime(shownMs), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * YouTube-style playback controls over the TextureView surface:
 * tap toggles chrome (auto-hides while playing), double-tap left/right
 * seeks 10s, scrubbable progress bar with buffered indicator, PiP,
 * next and fullscreen actions. The thin progress line stays when hidden.
 */
@Composable
fun DirectVideoControls(
    player: Player?,
    isFullscreen: Boolean,
    onFullscreenToggle: () -> Unit,
    onPip: (() -> Unit)?,
    onNext: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val p = player ?: return
    var playing by remember(p) { mutableStateOf(false) }
    var buffering by remember(p) { mutableStateOf(false) }
    var positionMs by remember(p) { mutableStateOf(0L) }
    var durationMs by remember(p) { mutableStateOf(0L) }
    var bufferedMs by remember(p) { mutableStateOf(0L) }
    var controlsVisible by remember(p) { mutableStateOf(true) }
    var scrubbing by remember(p) { mutableStateOf(false) }
    var seekHint by remember(p) { mutableStateOf<Int?>(null) }
    var seekToken by remember(p) { mutableStateOf(0L) }

    LaunchedEffect(p) {
        while (true) {
            playing = p.isPlaying
            buffering = p.playbackState == Player.STATE_BUFFERING
            positionMs = p.currentPosition.coerceAtLeast(0)
            durationMs = if (p.duration > 0) p.duration else 0
            bufferedMs = p.bufferedPosition.coerceAtLeast(0)
            delay(200)
        }
    }

    LaunchedEffect(playing, controlsVisible, scrubbing) {
        if (playing && controlsVisible && !scrubbing) {
            delay(2600)
            controlsVisible = false
        }
    }

    LaunchedEffect(seekToken) {
        if (seekToken > 0) {
            delay(650)
            seekHint = null
        }
    }

    fun togglePlay() {
        if (p.isPlaying) p.pause() else p.play()
    }

    Box(modifier) {
        // tap / double-tap layer
        Box(
            Modifier.fillMaxSize().pointerInput(p) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { offset ->
                        val delta = if (offset.x < size.width / 2f) -10_000L else 10_000L
                        val maxPos = if (p.duration > 0) p.duration else Long.MAX_VALUE
                        val target = (p.currentPosition + delta).coerceIn(0, maxPos)
                        p.seekTo(target)
                        positionMs = target
                        seekHint = if (delta < 0) -1 else 1
                        seekToken = System.currentTimeMillis()
                        controlsVisible = true
                    }
                )
            }
        )

        if (buffering) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).size(52.dp)
            )
        } else if (!playing) {
            IconButton(
                onClick = { togglePlay() },
                modifier = Modifier.align(Alignment.Center).size(68.dp)
                    .clip(CircleShape).background(Color(0x99000000))
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(38.dp))
            }
        }

        val hint = seekHint
        if (hint != null) {
            Box(
                Modifier.align(if (hint < 0) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 34.dp)
                    .clip(RoundedCornerShape(24.dp)).background(Color(0xAA000000))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (hint < 0) Icons.Filled.FastRewind else Icons.Filled.FastForward,
                        contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)
                    )
                    Text(" 10s", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            if (controlsVisible || scrubbing) {
                SeekBar(
                    positionMs = positionMs,
                    bufferedMs = bufferedMs,
                    durationMs = durationMs,
                    onScrubbingChange = { scrubbing = it },
                    onSeek = { target -> p.seekTo(target); positionMs = target }
                )
                Row(
                    Modifier.fillMaxWidth().background(Color(0xB3000000))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${formatWatchTime(positionMs)} / ${formatWatchTime(durationMs)}",
                        color = Color.White, fontSize = 12.5.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    if (onNext != null) {
                        IconButton(onClick = onNext) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Next video", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    if (onPip != null) {
                        IconButton(onClick = onPip) {
                            Icon(Icons.Filled.PictureInPictureAlt, contentDescription = "Picture in picture", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                    }
                    IconButton(onClick = onFullscreenToggle) {
                        Icon(
                            if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Fullscreen", tint = Color.White, modifier = Modifier.size(21.dp)
                        )
                    }
                }
            } else {
                SeekBar(
                    positionMs = positionMs,
                    bufferedMs = bufferedMs,
                    durationMs = durationMs,
                    onScrubbingChange = {},
                    onSeek = {},
                    slim = true
                )
            }
        }
    }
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
