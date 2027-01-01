package com.subhadip.subhutube.ui

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.session.MediaController
import com.subhadip.subhutube.data.LinkParser
import com.subhadip.subhutube.data.VideoItem

@Composable
private fun RailButton(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (active) RedColor else Color(0x99000000))
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortsScreen(
    state: AppState,
    shorts: List<VideoItem>,
    controller: MediaController?,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit
) {
    val context = LocalContext.current
    val toast: (String) -> Unit = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }

    if (shorts.isEmpty()) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("No Shorts yet", color = DimColor)
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { shorts.size })
    val activePage by remember { derivedStateOf { pagerState.currentPage } }
    var muted by remember { mutableStateOf(true) }

    val activeVideo = shorts.getOrNull(activePage)

    LaunchedEffect(controller, activeVideo?.id) {
        val v = activeVideo ?: return@LaunchedEffect
        val c = controller ?: return@LaunchedEffect
        if (v.isDirect) {
            playDirectItem(c, v, v.startAtSec * 1000L, repeatOne = true)
        }
    }

    LaunchedEffect(muted, controller) {
        controller?.volume = if (muted) 0f else 1f
    }

    DisposableEffect(controller) {
        onDispose { controller?.volume = 1f }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize().background(Color.Black)
    ) { page ->
        val v = shorts[page]
        val active = page == activePage
        val isLiked = state.liked.contains(v.id)
        val subscribed = state.subscriptions.contains(v.channel)

        Box(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF111111))
                    .clickable(enabled = v.isDirect && active) {
                        val c = controller
                        if (c != null) {
                            if (c.isPlaying) c.pause() else c.play()
                        }
                    }
            ) {
                // ---- media ----
                if (v.isDirect) {
                    PlayerHost(
                        player = if (active) controller else null,
                        modifier = Modifier.fillMaxSize(),
                        fillCrop = true
                    )
                } else {
                    if (active) {
                        YtPlayer(video = v, modifier = Modifier.fillMaxSize(), portrait = true, muted = muted, autoStart = true)
                    } else {
                        RemoteImage(v.thumbnail, Modifier.fillMaxSize())
                    }
                }

                // ---- top row ----
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            muted = !muted
                            if (v.isDirect) controller?.volume = if (muted) 0f else 1f
                        },
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0x99000000))
                    ) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = if (muted) "Unmute" else "Mute",
                            tint = Color.White, modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        "Shorts",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }

                // ---- bottom info ----
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 86.dp, bottom = 16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChannelAvatar(v.channel, 32)
                        Text(
                            "@" + LinkParser.slugify(v.channel),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp)
                        )
                        Button(
                            onClick = {
                                state.toggleSubscribe(v.channel)
                                toast(if (subscribed) "Unsubscribed" else "Subscribed to ${v.channel}")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (subscribed) Color(0x33000000) else Color.White,
                                contentColor = if (subscribed) Color.White else Color.Black
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(if (subscribed) "Subscribed" else "Subscribe", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        v.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                // ---- right rail ----
                Column(
                    Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RailButton(Icons.Filled.ThumbUp, v.likesLabel, isLiked) { state.toggleLike(v.id) }
                    RailButton(Icons.Filled.ThumbDown, "Dislike", state.disliked.contains(v.id)) { state.toggleDislike(v.id) }
                    RailButton(Icons.Outlined.ChatBubbleOutline, "${state.commentsFor(v.id).size}", false) {
                        toast("Comments open on the full video page")
                    }
                    RailButton(Icons.Filled.Share, "Share", false) { onShare(v) }
                    RailButton(Icons.Filled.Download, "MP4", false) { onDownload(v) }
                }
            }
        }
    }
}
