package com.subhadip.subhutube.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.subhadip.subhutube.data.Catalog
import com.subhadip.subhutube.data.VideoItem

@Composable
private fun ToolPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Panel2Color, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.height(38.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
        Text(label, fontSize = 13.sp, modifier = Modifier.padding(start = 7.dp))
    }
}

/**
 * Watch page, modelled on the original YouTube app:
 * the player is pinned at the top and never recycled while the details,
 * comments and Up Next scroll underneath it. Fullscreen fills the screen.
 * Back collapses to the miniplayer (or exits fullscreen first).
 */
@Composable
fun WatchScreen(
    state: AppState,
    video: VideoItem,
    controller: MediaController?,
    upNext: List<VideoItem>,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onMiniplayer: () -> Unit,
    onBackground: () -> Unit,
    onPip: () -> Unit,
    onRetryPlay: () -> Unit
) {
    val context = LocalContext.current
    var descOpen by remember(video.id) { mutableStateOf(false) }
    var speed by remember(video.id) { mutableFloatStateOf(1f) }
    var playerError by remember(video.id) { mutableStateOf<String?>(null) }
    var commentText by remember(video.id) { mutableStateOf("") }
    var commentFocused by remember(video.id) { mutableStateOf(false) }
    var likedComments by remember(video.id) { mutableStateOf<Set<String>>(emptySet()) }
    var fullscreen by remember(video.id) { mutableStateOf(false) }

    val toast: (String) -> Unit = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }

    fun setFullscreen(value: Boolean) {
        fullscreen = value
        val act = context as? Activity ?: return
        act.requestedOrientation = if (value) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        }
    }

    BackHandler(enabled = fullscreen) { setFullscreen(false) }
    BackHandler(enabled = !fullscreen) { onMiniplayer() }

    // Never leave the phone stuck in landscape when leaving the watch page.
    DisposableEffect(video.id) {
        onDispose {
            (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(controller, video.id) {
        val c = controller
        if (c != null && video.isDirect) {
            val listener = object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    playerError = error.message ?: "Playback error (code ${error.errorCode})"
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) playerError = null
                }
            }
            c.addListener(listener)
            onDispose { c.removeListener(listener) }
        } else {
            onDispose { }
        }
    }

    fun cycleSpeed() {
        val rates = listOf(1f, 1.25f, 1.5f, 2f, 0.5f)
        val idx = rates.indexOf(speed)
        val next = rates[(idx + 1) % rates.size]
        speed = next
        controller?.setPlaybackSpeed(next)
        toast("Speed: ${next}×")
    }

    val isLiked = state.liked.contains(video.id)
    val isDisliked = state.disliked.contains(video.id)
    val inLater = state.watchLater.contains(video.id)
    val subscribed = state.subscriptions.contains(video.channel)

    val seedOffset = (video.title.length % Catalog.seedComments.size)
    val seeds = remember(video.id) {
        Catalog.seedComments.mapIndexed { i, c -> Catalog.seedComments[(i + seedOffset) % Catalog.seedComments.size] }.take(4)
    }
    val myComments = state.commentsFor(video.id)

    Column(Modifier.fillMaxSize().background(BgColor)) {
        // ---------------- Sticky player (fixed, never recycled) ----------------
        Box(
            (if (fullscreen) Modifier.fillMaxSize()
            else Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                .background(Color.Black)
        ) {
            if (video.isDirect) {
                PlayerHost(player = controller, modifier = Modifier.fillMaxSize())
                if (controller == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RedColor)
                            Text("Connecting player…", color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                        }
                    }
                } else if (playerError != null) {
                    Column(
                        Modifier.fillMaxSize().background(Color(0xEE101010)).padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("This video file didn't respond", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(playerError ?: "", color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { playerError = null; onRetryPlay() }) { Text("Retry") }
                            Button(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.src)))
                                    } catch (e: Exception) {
                                        toast("No app can open this file link")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Panel2Color, contentColor = Color.White)
                            ) { Text("Open file") }
                        }
                    }
                } else {
                    DirectVideoControls(
                        player = controller,
                        isFullscreen = fullscreen,
                        onFullscreenToggle = { setFullscreen(!fullscreen) },
                        onPip = { onPip() },
                        onNext = if (upNext.isNotEmpty()) ({ onOpen(upNext.first()) }) else null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                YtPlayer(video = video, modifier = Modifier.fillMaxSize())
            }
        }

        if (!fullscreen) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 40.dp)
            ) {
                // ---------------- Player toolbar ----------------
                item {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (video.isDirect) {
                            ToolPill(Icons.Filled.PictureInPictureAlt, "PiP") { onPip() }
                            ToolPill(Icons.Filled.Headphones, "Background") { onBackground() }
                            ToolPill(Icons.Filled.RotateRight, "${speed}× speed") { cycleSpeed() }
                        }
                        ToolPill(Icons.Filled.Star, "Miniplayer") { onMiniplayer() }
                        if (!video.isDirect) {
                            ToolPill(Icons.Filled.OpenInNew, "YouTube") {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.ytId}")))
                                } catch (e: Exception) {
                                    toast("No browser found")
                                }
                            }
                        }
                        ToolPill(Icons.Filled.Fullscreen, "Fullscreen") { setFullscreen(true) }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            Modifier.clip(RoundedCornerShape(18.dp)).background(Color(0x1AFFCF5C)).padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = GoldColor, modifier = Modifier.size(13.dp))
                            Text(" Premium • No ad slots", color = GoldColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ---------------- Title + channel + actions ----------------
                item {
                    Column(Modifier.padding(horizontal = 14.dp)) {
                        Text(video.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)

                        Row(
                            Modifier.fillMaxWidth().padding(top = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChannelAvatar(video.channel, 44)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(video.channel, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    if (video.verified) {
                                        Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = DimColor, modifier = Modifier.size(14.dp).padding(start = 4.dp))
                                    }
                                }
                                Text(video.subscribers.ifBlank { "YouTube channel" }, color = DimColor, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    state.toggleSubscribe(video.channel)
                                    toast(if (subscribed) "Unsubscribed from ${video.channel}" else "Subscribed to ${video.channel}")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (subscribed) Panel2Color else Color.White,
                                    contentColor = if (subscribed) Color.White else Color.Black
                                ),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                if (subscribed) {
                                    Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(" Subscribed", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                } else {
                                    Text("Subscribe", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                Modifier.clip(RoundedCornerShape(20.dp)).background(Panel2Color),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { state.toggleLike(video.id) }) {
                                    Icon(
                                        Icons.Filled.ThumbUp, contentDescription = "Like",
                                        tint = if (isLiked) Color(0xFFFF3355) else Color.White, modifier = Modifier.size(19.dp)
                                    )
                                }
                                Text(video.likesLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Box(Modifier.padding(horizontal = 8.dp).width(1.dp).height(20.dp).background(Color(0xFF4D4D4D)))
                                IconButton(onClick = { state.toggleDislike(video.id) }) {
                                    Icon(
                                        Icons.Filled.ThumbDown, contentDescription = "Dislike",
                                        tint = if (isDisliked) Color(0xFFFF3355) else Color.White, modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            ToolPill(Icons.Filled.Share, "Share") { onShare(video) }
                            ToolPill(Icons.Filled.Download, if (video.isDirect) "Download MP4" else "Download") { onDownload(video) }
                            ToolPill(Icons.Filled.Bookmark, if (inLater) "Saved" else "Save") {
                                state.toggleWatchLater(video.id)
                                toast(if (inLater) "Removed from Watch Later" else "Saved to Watch Later")
                            }
                            if (upNext.isNotEmpty()) {
                                ToolPill(Icons.Filled.SkipNext, "Next") { onOpen(upNext.first()) }
                            }
                        }

                        // Description
                        Surface(
                            color = Panel2Color,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).clickable { if (!descOpen) descOpen = true }
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(video.viewsLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(video.age, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    video.tags.take(3).forEach { t ->
                                        Text("#$t", color = Color(0xFF9FD0FF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Text(
                                    video.description,
                                    color = Color(0xFFF1F1F1),
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    maxLines = if (descOpen) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 7.dp)
                                )
                                if (video.isDirect && descOpen) {
                                    Text(
                                        "⬇ Openly-licensed MP4 — use Download MP4 above for a free offline copy on this device.",
                                        color = Color(0xFFFFB199), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                                Row(
                                    Modifier.padding(top = 6.dp).clickable { descOpen = !descOpen },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (descOpen) "Show less" else "…more", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Icon(
                                        Icons.Filled.ExpandMore, contentDescription = null, tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ---------------- Comments ----------------
                item {
                    Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${myComments.size + seeds.size + 128} Comments", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            ChannelAvatar(state.profileName, 38)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("Add a comment…") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().onFocusChanged { commentFocused = it.isFocused }
                                )
                                if (commentFocused || commentText.isNotEmpty()) {
                                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { commentText = ""; commentFocused = false }) { Text("Cancel") }
                                        Button(
                                            onClick = {
                                                if (commentText.isNotBlank()) {
                                                    state.addComment(video.id, commentText)
                                                    commentText = ""
                                                    commentFocused = false
                                                    toast("Comment posted")
                                                }
                                            },
                                            enabled = commentText.isNotBlank()
                                        ) { Text("Comment") }
                                    }
                                }
                            }
                        }
                    }
                }

                val displayComments = myComments.mapIndexed { i, c ->
                    CommentItem(c.user, Color(0xFFFF0033), c.text, c.likes, c.time, "mine-$i" == video.id)
                } + seeds.map { s ->
                    CommentItem(s.user, Color(s.colorHex), s.text, s.likes, s.time, false)
                }
                items(displayComments) { c ->
                    val key = "${video.id}:${c.user}:${c.text.hashCode()}"
                    val commentLiked = likedComments.contains(key)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Box(
                            Modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape).background(c.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials(c.user.removePrefix("@")), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Row {
                                Text(c.user, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("  ${c.time}", color = DimColor, fontSize = 12.sp)
                            }
                            Text(c.text, color = Color(0xFFF1F1F1), fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                IconButton(
                                    onClick = {
                                        likedComments = if (commentLiked) likedComments - key else likedComments + key
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.ThumbUp, contentDescription = "Like comment",
                                        tint = if (commentLiked) Color(0xFFFF3355) else DimColor, modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(c.likes, color = DimColor, fontSize = 12.sp)
                                IconButton(onClick = { toast("Feedback shared with the creator") }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.ThumbDown, contentDescription = "Dislike comment", tint = DimColor, modifier = Modifier.size(15.dp))
                                }
                                TextButton(onClick = { toast("Replies are coming soon") }) {
                                    Text("Reply", color = DimColor, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // ---------------- Up next ----------------
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Up next", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("Autoplay", color = DimColor, fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
                        Switch(checked = state.autoplay, onCheckedChange = { state.updateAutoplay(it) })
                    }
                }
                items(upNext.take(14), key = { it.id }) { v ->
                    Box(Modifier.padding(horizontal = 8.dp)) {
                        VideoRow(v, onOpen = { onOpen(v) }, onDownload = { onDownload(v) }, compact = true)
                    }
                }
            }
        }
    }
}

private data class CommentItem(
    val user: String,
    val color: Color,
    val text: String,
    val likes: String,
    val time: String,
    val isMine: Boolean
)
