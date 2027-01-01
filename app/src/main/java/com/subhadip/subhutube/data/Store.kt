package com.subhadip.subhutube.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class DownloadRecord(
    val uid: String,
    val videoId: String,
    val title: String,
    val channel: String,
    val thumbnail: String,
    val kind: String,        // "file" | "bookmark"
    val format: String,
    val sizeBytes: Long,
    val dateMs: Long
)

data class UserComment(
    val user: String,
    val text: String,
    val time: String,
    val likes: String = "0"
)

/** On-device persistence via SharedPreferences + JSON (no server, no account). */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("subhutube", Context.MODE_PRIVATE)

    // ---------- simple string lists ----------
    fun getIdList(key: String, def: List<String> = emptyList()): List<String> {
        val raw = prefs.getString(key, null) ?: return def
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            def
        }
    }

    fun putIdList(key: String, list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    // ---------- custom (user-added) videos ----------
    fun getCustomVideos(): List<VideoItem> {
        val raw = prefs.getString("customVideos", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                VideoItem(
                    id = o.optString("id"),
                    source = if (o.optString("source") == "direct") Source.DIRECT else Source.YOUTUBE,
                    src = o.optString("src"),
                    ytId = o.optString("ytId"),
                    title = o.optString("title"),
                    channel = o.optString("channel"),
                    category = o.optString("category", "Tech"),
                    duration = o.optString("duration", "—"),
                    viewsLabel = o.optString("viewsLabel", "0 views"),
                    age = o.optString("age", "Just now"),
                    likesLabel = o.optString("likesLabel", "0"),
                    subscribers = o.optString("subscribers", "Your channel"),
                    verified = o.optBoolean("verified", false),
                    thumbnail = o.optString("thumbnail"),
                    description = o.optString("description"),
                    startAtSec = o.optInt("startAtSec", 0)
                )
            }.filter { it.id.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun putCustomVideos(list: List<VideoItem>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(
                JSONObject()
                    .put("id", v.id)
                    .put("source", if (v.isDirect) "direct" else "youtube")
                    .put("src", v.src)
                    .put("ytId", v.ytId)
                    .put("title", v.title)
                    .put("channel", v.channel)
                    .put("category", v.category)
                    .put("duration", v.duration)
                    .put("viewsLabel", v.viewsLabel)
                    .put("age", v.age)
                    .put("likesLabel", v.likesLabel)
                    .put("subscribers", v.subscribers)
                    .put("verified", v.verified)
                    .put("thumbnail", v.thumbnail)
                    .put("description", v.description)
                    .put("startAtSec", v.startAtSec)
            )
        }
        prefs.edit().putString("customVideos", arr.toString()).apply()
    }

    // ---------- downloads ----------
    fun getDownloads(): List<DownloadRecord> {
        val raw = prefs.getString("downloads", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                DownloadRecord(
                    uid = o.optString("uid"),
                    videoId = o.optString("videoId"),
                    title = o.optString("title"),
                    channel = o.optString("channel"),
                    thumbnail = o.optString("thumbnail"),
                    kind = o.optString("kind", "file"),
                    format = o.optString("format", "MP4"),
                    sizeBytes = o.optLong("size", 0L),
                    dateMs = o.optLong("date", 0L)
                )
            }.filter { it.uid.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun putDownloads(list: List<DownloadRecord>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject()
                    .put("uid", d.uid)
                    .put("videoId", d.videoId)
                    .put("title", d.title)
                    .put("channel", d.channel)
                    .put("thumbnail", d.thumbnail)
                    .put("kind", d.kind)
                    .put("format", d.format)
                    .put("size", d.sizeBytes)
                    .put("date", d.dateMs)
            )
        }
        prefs.edit().putString("downloads", arr.toString()).apply()
    }

    // ---------- comments (user's own, per video) ----------
    fun getComments(videoId: String): List<UserComment> {
        val raw = prefs.getString("comments", null) ?: return emptyList()
        return try {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray(videoId) ?: return emptyList()
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                UserComment(
                    user = o.optString("user"),
                    text = o.optString("text"),
                    time = o.optString("time", "just now"),
                    likes = o.optString("likes", "0")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun putComments(videoId: String, list: List<UserComment>) {
        val raw = prefs.getString("comments", null)
        val obj = try {
            if (raw != null) JSONObject(raw) else JSONObject()
        } catch (e: Exception) {
            JSONObject()
        }
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().put("user", c.user).put("text", c.text)
                    .put("time", c.time).put("likes", c.likes)
            )
        }
        obj.put(videoId, arr)
        prefs.edit().putString("comments", obj.toString()).apply()
    }

    // ---------- settings ----------
    fun getString(key: String, def: String): String = prefs.getString(key, def) ?: def
    fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()
    fun getBool(key: String, def: Boolean): Boolean = prefs.getBoolean(key, def)
    fun putBool(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    // ---------- watch progress (videoId -> fraction 0f..1f, for card progress bars) ----------
    fun getProgress(): Map<String, Float> {
        val raw = prefs.getString("progress", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val out = mutableMapOf<String, Float>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optDouble(k, 0.0).toFloat()
            }
            out
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun putProgress(map: Map<String, Float>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v.toDouble()) }
        prefs.edit().putString("progress", obj.toString()).apply()
    }

    fun clearAll() = prefs.edit().clear().apply()
}
