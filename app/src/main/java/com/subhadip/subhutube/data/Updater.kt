package com.subhadip.subhutube.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** A newer app version found on GitHub Releases. */
data class UpdateInfo(
    val versionName: String,
    val url: String,
    val sizeBytes: Long,
    val notes: String
)

/**
 * Checks GitHub Releases for a newer SubhuTube build and downloads its APK.
 * CI publishes a release automatically on every version bump to main, so the
 * app can offer one-tap updates without visiting GitHub.
 */
object Updater {
    private const val LATEST_URL =
        "https://api.github.com/repos/subhadip2217/SubhuTube/releases/latest"

    /** Returns the latest release info, or null if unavailable (offline / no release yet). */
    suspend fun latest(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "SubhuTube Android")
            }
            val code = conn.responseCode
            if (code != 200) {
                conn.disconnect()
                return@withContext null
            }
            val root = JSONObject(conn.inputStream.bufferedReader().readText())
            conn.disconnect()
            val version = root.optString("tag_name").removePrefix("v").trim()
            if (version.isBlank()) return@withContext null
            val assets = root.optJSONArray("assets") ?: return@withContext null
            var found: UpdateInfo? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val name = a.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    found = UpdateInfo(
                        versionName = version,
                        url = a.optString("browser_download_url"),
                        sizeBytes = a.optLong("size"),
                        notes = root.optString("body").trim().take(500)
                    )
                    break
                }
            }
            found
        } catch (e: Exception) {
            null
        }
    }

    /** Downloads [url] into [dir]/subhutube-update.apk, reporting 0f..1f progress. */
    suspend fun downloadApk(url: String, dir: File, onProgress: (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            dir.mkdirs()
            val out = File(dir, "subhutube-update.apk")
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 20000
                readTimeout = 60000
                setRequestProperty("User-Agent", "SubhuTube Android")
            }
            val code = conn.responseCode
            if (code != 200) {
                conn.disconnect()
                throw Exception("Download failed (HTTP $code)")
            }
            val totalSize = conn.contentLengthLong.coerceAtLeast(1L)
            conn.inputStream.use { input ->
                out.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    var read: Int
                    var total = 0L
                    while (input.read(buf).also { read = it } > 0) {
                        output.write(buf, 0, read)
                        total += read
                        onProgress((total.toFloat() / totalSize.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            conn.disconnect()
            out
        }

    /** True when [available] is a strictly newer dotted version than [current] ("1.0.1" > "1.0.0"). */
    fun isNewer(available: String, current: String): Boolean {
        fun parts(v: String): List<Int> =
            v.split('.').map { token -> token.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val a = parts(available)
        val c = parts(current)
        val n = maxOf(a.size, c.size)
        for (i in 0 until n) {
            val av = a.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (av != cv) return av > cv
        }
        return false
    }
}
