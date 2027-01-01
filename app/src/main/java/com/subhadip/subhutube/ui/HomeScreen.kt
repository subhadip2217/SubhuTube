package com.subhadip.subhutube.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subhadip.subhutube.data.Catalog
import com.subhadip.subhutube.data.VideoItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: AppState,
    category: String,
    onCategory: (String) -> Unit,
    onOpen: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSearchChannel: (String) -> Unit,
    onOpenPremium: () -> Unit
) {
    var bannerDismissed by remember { mutableStateOf(false) }

    val videos = remember(category, state.allVideos, state.hidden) {
        var list = state.allVideos.filter { !it.isShort && !state.hidden.contains(it.id) }
        list = when (category) {
            "All" -> list
            "Study" -> list.filter {
                it.category == "Study" || it.category == "Coding" || it.tags.contains("study")
            }
            "Live" -> list.filter { it.duration == "LIVE" || it.category == "Live" }
            else -> list.filter { it.category == category }
        }
        list
    }

    @Composable
    fun PremiumBanner() {
        if (state.premium && !bannerDismissed) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PanelColor)
                    .border(1.dp, Color(0xFFFF6A00).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(PremiumBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White)
                }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("SubhuTube Premium is active — and it's free", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Ad-free interface • Background play • Miniplayer & PiP • Free MP4 downloads",
                        color = Color(0xFFD9B8AC), fontSize = 12.5.sp, lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Button(onClick = onOpenPremium, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("View")
                }
                IconButton(onClick = { bannerDismissed = true }) {
                    Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = DimColor)
                }
            }
        }
    }

    @Composable
    fun ChipsRow() {
        LazyRow(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(Catalog.categories) { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { onCategory(cat) },
                    label = { Text(cat, fontWeight = if (category == cat) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Panel2Color,
                        selectedContainerColor = Color.White,
                        labelColor = Color.White,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 700.dp
        if (wide) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(300.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(26.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { PremiumBanner() }
                item(span = { GridItemSpan(maxLineSpan) }) { ChipsRow() }
                if (videos.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyState(
                            Icons.Filled.Search,
                            "Nothing in “$category” yet",
                            "Try another category — videos you add via Create will also show up here.",
                            "Show everything"
                        ) { onCategory("All") }
                    }
                }
                items(videos, key = { it.id }) { v ->
                    VideoCard(v, state, { onOpen(v) }, { onDownload(v) }, { onShare(v) }, { onSearchChannel(v.channel) })
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(22.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item { PremiumBanner() }
                item { ChipsRow() }
                if (videos.isEmpty()) {
                    item {
                        EmptyState(
                            Icons.Filled.Search,
                            "Nothing in “$category” yet",
                            "Try another category — videos you add via Create will also show up here.",
                            "Show everything"
                        ) { onCategory("All") }
                    }
                }
                items(videos, key = { it.id }) { v ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        VideoCard(v, state, { onOpen(v) }, { onDownload(v) }, { onShare(v) }, { onSearchChannel(v.channel) })
                    }
                }
            }
        }
    }
}
