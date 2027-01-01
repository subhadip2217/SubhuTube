package com.subhadip.subhutube.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.subhadip.subhutube.data.Catalog
import com.subhadip.subhutube.data.DownloadRecord
import com.subhadip.subhutube.data.LinkParser
import com.subhadip.subhutube.data.Source
import com.subhadip.subhutube.data.Store
import com.subhadip.subhutube.data.UserComment
import com.subhadip.subhutube.data.VideoItem

/**
 * Holds all app state, persisted on-device through [Store].
 * Every mutation writes through to SharedPreferences immediately.
 */
class AppState(val store: Store) {

    var history by mutableStateOf(store.getIdList("history"))
        private set
    var liked by mutableStateOf(store.getIdList("liked"))
        private set
    var disliked by mutableStateOf(store.getIdList("disliked"))
        private set
    var watchLater by mutableStateOf(store.getIdList("watchLater"))
        private set
    var subscriptions by mutableStateOf(
        store.getIdList("subscriptions", listOf("Blender", "freeCodeCamp"))
    )
        private set
    var hidden by mutableStateOf(store.getIdList("hidden"))
        private set
    var downloads by mutableStateOf(store.getDownloads())
        private set
    var customVideos by mutableStateOf(store.getCustomVideos())
        private set
    var apiVideos by mutableStateOf<List<VideoItem>>(emptyList())
    var commentsVersion by mutableIntStateOf(0)
    var watchProgress by mutableStateOf(store.getProgress())
        private set

    var premium by mutableStateOf(store.getBool("premium", true))
    var autoplay by mutableStateOf(store.getBool("autoplay", true))
    var profileName by mutableStateOf(store.getString("profileName", "Subhadip"))
    var profileEmail by mutableStateOf(store.getString("profileEmail", "hello@subhutube.app"))
    var ytApiKey by mutableStateOf(store.getString("ytKey", ""))

    val allVideos: List<VideoItem>
        get() = (customVideos + Catalog.videos + apiVideos).distinctBy { it.id }

    fun byId(id: String?): VideoItem? {
        if (id == null) return null
        return allVideos.firstOrNull { it.id == id }
    }

    fun channels(): List<Pair<String, String>> {
        val map = LinkedHashMap<String, String>()
        for (v in Catalog.videos + customVideos) {
            if (!map.containsKey(v.channel)) map[v.channel] = v.subscribers
        }
        return map.entries.map { it.key to it.value }
    }

    // ---------- history ----------
    fun addHistory(id: String) {
        history = (listOf(id) + history.filter { it != id }).take(60)
        store.putIdList("history", history)
    }

    fun clearHistory() {
        history = emptyList()
        store.putIdList("history", history)
    }

    // ---------- likes / save ----------
    fun toggleLike(id: String) {
        if (liked.contains(id)) {
            liked = liked.filter { it != id }
        } else {
            liked = listOf(id) + liked
            disliked = disliked.filter { it != id }
            store.putIdList("disliked", disliked)
        }
        store.putIdList("liked", liked)
    }

    fun toggleDislike(id: String) {
        if (disliked.contains(id)) {
            disliked = disliked.filter { it != id }
        } else {
            disliked = listOf(id) + disliked
            liked = liked.filter { it != id }
            store.putIdList("liked", liked)
        }
        store.putIdList("disliked", disliked)
    }

    fun toggleWatchLater(id: String) {
        watchLater = if (watchLater.contains(id)) watchLater.filter { it != id }
        else listOf(id) + watchLater
        store.putIdList("watchLater", watchLater)
    }

    fun hideVideo(id: String) {
        hidden = hidden + id
        store.putIdList("hidden", hidden)
    }

    // ---------- subscriptions ----------
    fun toggleSubscribe(channel: String) {
        subscriptions = if (subscriptions.contains(channel)) subscriptions.filter { it != channel }
        else listOf(channel) + subscriptions
        store.putIdList("subscriptions", subscriptions)
    }

    // ---------- downloads ----------
    fun recordDownload(rec: DownloadRecord) {
        downloads = listOf(rec) + downloads.filter {
            !(it.videoId == rec.videoId && it.kind == rec.kind)
        }
        store.putDownloads(downloads)
    }

    fun removeDownload(uid: String) {
        downloads = downloads.filter { it.uid != uid }
        store.putDownloads(downloads)
    }

    // ---------- watch progress ----------
    fun updateProgress(id: String, fraction: Float) {
        val f = fraction.coerceIn(0f, 1f)
        if (f < 0.02f) {
            if (watchProgress.containsKey(id)) {
                watchProgress = watchProgress - id
                store.putProgress(watchProgress)
            }
            return
        }
        val prev = watchProgress[id] ?: 0f
        if (kotlin.math.abs(prev - f) < 0.01f) return
        watchProgress = watchProgress + (id to f)
        store.putProgress(watchProgress)
    }

    // ---------- custom videos ----------
    fun addCustomVideo(v: VideoItem) {
        customVideos = listOf(v) + customVideos
        store.putCustomVideos(customVideos)
    }

    // ---------- comments ----------
    fun commentsFor(videoId: String): List<UserComment> {
        // Reading commentsVersion subscribes callers to changes.
        @Suppress("UNUSED_EXPRESSION") commentsVersion
        return store.getComments(videoId)
    }

    fun addComment(videoId: String, text: String) {
        val entry = UserComment(
            user = "@" + LinkParser.slugify(profileName.ifBlank { "you" }),
            text = text.trim(),
            time = "just now",
            likes = "0"
        )
        store.putComments(videoId, listOf(entry) + store.getComments(videoId))
        commentsVersion++
    }

    // ---------- settings ----------
    fun saveProfile(name: String, email: String) {
        profileName = name.ifBlank { "Subhadip" }
        profileEmail = email
        store.putString("profileName", profileName)
        store.putString("profileEmail", profileEmail)
    }

    fun updateAutoplay(value: Boolean) {
        autoplay = value
        store.putBool("autoplay", value)
    }

    fun updatePremium(value: Boolean) {
        premium = value
        store.putBool("premium", value)
    }

    fun updateYtApiKey(value: String) {
        ytApiKey = value.trim()
        store.putString("ytKey", ytApiKey)
    }

    fun resetAll() {
        store.clearAll()
        history = emptyList()
        liked = emptyList()
        disliked = emptyList()
        watchLater = emptyList()
        subscriptions = emptyList()
        hidden = emptyList()
        downloads = emptyList()
        watchProgress = emptyMap()
        customVideos = emptyList()
        apiVideos = emptyList()
        profileName = "Subhadip"
        profileEmail = "hello@subhutube.app"
        ytApiKey = ""
        autoplay = true
        premium = true
        commentsVersion++
    }

    // ---------- helpers for creating items ----------
    fun newCustomFromYouTube(ytId: String, title: String, category: String): VideoItem =
        VideoItem(
            id = "u-${System.currentTimeMillis()}",
            source = Source.YOUTUBE,
            ytId = ytId,
            thumbnail = "https://i.ytimg.com/vi/$ytId/hqdefault.jpg",
            title = title.ifBlank { "My YouTube Video" },
            channel = profileName.ifBlank { "You" },
            category = category,
            duration = "—",
            viewsLabel = "0 views",
            age = "Just now",
            likesLabel = "0",
            subscribers = "Your channel",
            description = "Added by you via Create. Plays through the official YouTube embed."
        )

    fun newCustomFromDirect(url: String, title: String, category: String): VideoItem =
        VideoItem(
            id = "u-${System.currentTimeMillis()}",
            source = Source.DIRECT,
            src = url,
            thumbnail = "",
            title = title.ifBlank { "My Direct Video" },
            channel = profileName.ifBlank { "You" },
            category = category,
            duration = "—",
            viewsLabel = "0 views",
            age = "Just now",
            likesLabel = "0",
            subscribers = "Your channel",
            description = "Added by you via Create — direct MP4, fully downloadable in SubhuTube Premium."
        )
}
