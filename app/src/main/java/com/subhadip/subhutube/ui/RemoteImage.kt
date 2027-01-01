package com.subhadip.subhutube.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections

/** Tiny in-memory bitmap cache so scrolling thumbnails do not refetch. */
object BitmapCache {
    private val map: MutableMap<String, Bitmap> = Collections.synchronizedMap(HashMap())

    operator fun get(url: String): Bitmap? = synchronized(map) { map[url] }
    operator fun set(url: String, bmp: Bitmap) {
        synchronized(map) { map[url] = bmp }
    }
}

/**
 * Loads a remote image with HttpURLConnection (no third-party image library).
 * Falls back to a dark placeholder with a play icon if the image fails.
 */
@Composable
fun RemoteImage(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    var bitmap by remember(url) { mutableStateOf(BitmapCache[url]) }
    var failed by remember(url) { mutableStateOf(false) }

    LaunchedEffect(url) {
        if (bitmap != null || url.isBlank()) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            try {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Mozilla/5.0 SubhuTube Android")
                }
                if (conn.responseCode !in 200..299) return@withContext null
                // Downsample to ~720px wide to save memory.
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                conn.inputStream.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= 720) sample *= 2
                val conn2 = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Mozilla/5.0 SubhuTube Android")
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                conn2.inputStream.use { BitmapFactory.decodeStream(it, null, opts) }
            } catch (e: Exception) {
                null
            }
        }
        if (loaded != null) {
            BitmapCache[url] = loaded
            bitmap = loaded
        } else {
            failed = true
        }
    }

    Box(modifier.background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (failed) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color(0xFF555555),
                modifier = Modifier.fillMaxSize(0.35f)
            )
        }
    }
}
