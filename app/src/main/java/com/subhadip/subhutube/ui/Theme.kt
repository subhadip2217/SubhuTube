package com.subhadip.subhutube.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgColor = Color(0xFF0F0F0F)
val PanelColor = Color(0xFF1C1C1C)
val Panel2Color = Color(0xFF262626)
val RedColor = Color(0xFFFF0033)
val DimColor = Color(0xFFAAAAAA)
val GoldColor = Color(0xFFFFCF5C)

private val DarkScheme = darkColorScheme(
    primary = RedColor,
    onPrimary = Color.White,
    secondary = Color(0xFFFF6A00),
    background = BgColor,
    onBackground = Color(0xFFF1F1F1),
    surface = PanelColor,
    onSurface = Color(0xFFF1F1F1),
    surfaceVariant = Panel2Color,
    onSurfaceVariant = DimColor,
    error = Color(0xFFFF8296)
)

@Composable
fun SubhuTubeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}

fun channelColor(channel: String): Color {
    val palette = mapOf(
        "Blender" to Color(0xFFE07B39),
        "freeCodeCamp" to Color(0xFF1F7A3D),
        "Lofi Girl" to Color(0xFFB478C9),
        "Google" to Color(0xFF3B82C4),
        "Google for Developers" to Color(0xFFCC0000),
        "NatureLens" to Color(0xFF2E9E77),
        "Luis Fonsi" to Color(0xFFF0A202),
        "Ed Sheeran" to Color(0xFFD6336C),
        "Rick Astley" to Color(0xFF7C5CD6),
        "Queen Official" to Color(0xFFB8860B),
        "MrBeast" to Color(0xFF2563EB)
    )
    palette[channel]?.let { return it }
    var h = 0
    for (ch in channel) h = (h * 31 + ch.code) % 360
    return Color.hsv(h.toFloat(), 0.6f, 0.55f)
}

fun initials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    return if (parts.size == 1) parts[0].take(2).uppercase()
    else ("" + parts[0][0] + parts[1][0]).uppercase()
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "Unknown size"
    val units = arrayOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var i = 0
    while (value >= 1024 && i < units.lastIndex) {
        value /= 1024
        i++
    }
    return String.format("%.1f %s", value, units[i])
}

fun formatDate(ms: Long): String {
    if (ms <= 0) return ""
    return java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
        .format(java.util.Date(ms))
}
