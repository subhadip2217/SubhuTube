package com.subhadip.subhutube.data

enum class Source { DIRECT, YOUTUBE }

data class VideoItem(
    val id: String,
    val source: Source,
    val src: String = "",          // direct MP4 URL (DIRECT)
    val ytId: String = "",         // YouTube video id (YOUTUBE)
    val title: String,
    val channel: String,
    val category: String,
    val duration: String,
    val viewsLabel: String,
    val age: String,
    val likesLabel: String,
    val subscribers: String,
    val verified: Boolean = false,
    val thumbnail: String,
    val description: String,
    val tags: List<String> = emptyList(),
    val isShort: Boolean = false,
    val startAtSec: Int = 0        // for short clips carved from a full film
) {
    val isDirect: Boolean get() = source == Source.DIRECT
}

/**
 * Every source below was verified live before shipping:
 * - DIRECT: openly-licensed Blender films on archive.org (files confirmed in the
 *   archive.org directory listings). The old Google sample bucket
 *   (gtv-videos-bucket) returns HTTP 403 to all clients now, so it is not used.
 * - YOUTUBE: every ID verified embeddable via YouTube oEmbed. Plays through the
 *   official embed player (WebView, youtube-nocookie).
 */
object Catalog {

    private const val ARCHIVE = "https://archive.org/download"
    private fun ytThumb(id: String) = "https://i.ytimg.com/vi/$id/hqdefault.jpg"

    val categories = listOf(
        "All", "Music", "Coding", "Tech", "Movies", "Nature", "Comedy", "Study", "Live", "Ambient"
    )

    val videos: List<VideoItem> = listOf(
        // ---------------- Direct MP4 library (archive.org) ----------------
        VideoItem(
            id = "d-big-buck-bunny", source = Source.DIRECT,
            src = "$ARCHIVE/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
            thumbnail = "$ARCHIVE/BigBuckBunny_124/BigBuckBunny_124.thumbs/Content/big_buck_bunny_720p_surround_000225.jpg",
            title = "Big Buck Bunny — 4K Animated Short Film (Open Movie)",
            channel = "Blender", category = "Movies", duration = "9:56",
            viewsLabel = "128M views", age = "9 years ago", likesLabel = "2.1M",
            subscribers = "2.4M subscribers", verified = true,
            description = "A giant rabbit takes revenge on three bullying rodents in this beloved open-source animated comedy from the Blender Institute.\n\nFree to download and share — openly licensed, so Premium downloads work here.",
            tags = listOf("animation", "blender", "shortfilm", "openmovie")
        ),
        VideoItem(
            id = "d-sintel", source = Source.DIRECT,
            src = "$ARCHIVE/Sintel/sintel-2048-stereo_512kb.mp4",
            thumbnail = "$ARCHIVE/Sintel/Poster.jpg",
            title = "Sintel — Fantasy Short Film | Blender Open Movie",
            channel = "Blender", category = "Movies", duration = "14:48",
            viewsLabel = "67M views", age = "13 years ago", likesLabel = "1.4M",
            subscribers = "2.4M subscribers", verified = true,
            description = "A lonely young woman searches for the dragon she once befriended in this stunning fantasy short film.\n\nDownload it free — openly licensed content, no ads in the SubhuTube player.",
            tags = listOf("fantasy", "sintel", "blender", "dragon")
        ),
        VideoItem(
            id = "d-tears-of-steel", source = Source.DIRECT,
            src = "$ARCHIVE/tears-of-steel_202601/Tears%20of%20Steel.mp4",
            thumbnail = "$ARCHIVE/tears-of-steel_202601/__ia_thumb.jpg",
            title = "Tears of Steel — Sci-Fi Short Film That Predicted the Future",
            channel = "Blender", category = "Movies", duration = "12:14",
            viewsLabel = "41M views", age = "12 years ago", likesLabel = "890K",
            subscribers = "2.4M subscribers", verified = true,
            description = "Forty years after robots destroyed Amsterdam, a group of scientists relives the past to save the future.\n\nOpenly licensed — download in full MP4 with SubhuTube Premium (free).",
            tags = listOf("scifi", "robots", "blender", "shortfilm")
        ),
        VideoItem(
            id = "d-elephants-dream", source = Source.DIRECT,
            src = "$ARCHIVE/ElephantsDream/ed_1024_512kb.mp4",
            thumbnail = "$ARCHIVE/ElephantsDream/__ia_thumb.jpg",
            title = "Elephants Dream — The First Open Movie Ever Made",
            channel = "Blender", category = "Movies", duration = "10:53",
            viewsLabel = "19M views", age = "18 years ago", likesLabel = "312K",
            subscribers = "2.4M subscribers", verified = true,
            description = "Two travellers explore a strange, infinite machine in the world's first open-source movie.\n\nFree MP4 download included (open license).",
            tags = listOf("elephantsdream", "blender", "openmovie")
        ),

        // ---------------- Shorts ----------------
        VideoItem(
            id = "s-mrbeast-baguette", source = Source.YOUTUBE, ytId = "se50viFJ0AQ", isShort = true,
            thumbnail = ytThumb("se50viFJ0AQ"),
            title = "Would You Fly To Paris For A Baguette? 🥖 #shorts",
            channel = "MrBeast", category = "Comedy", duration = "0:58",
            viewsLabel = "1.4B views", age = "4 years ago", likesLabel = "54M",
            subscribers = "340M subscribers", verified = true,
            description = "The most-liked Short of all time. A subscriber flies to Paris for one baguette — and wins far more than $300.",
            tags = listOf("mrbeast", "shorts", "paris", "viral")
        ),
        VideoItem(
            id = "s-bbb-clip", source = Source.DIRECT, isShort = true, startAtSec = 135,
            src = "$ARCHIVE/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
            thumbnail = "$ARCHIVE/BigBuckBunny_124/BigBuckBunny_124.thumbs/Content/big_buck_bunny_720p_surround_000345.jpg",
            title = "Big Buck Bunny — Funniest Scenes 🐰 #shorts",
            channel = "Blender", category = "Comedy", duration = "0:59",
            viewsLabel = "24M views", age = "9 years ago", likesLabel = "1.2M",
            subscribers = "2.4M subscribers", verified = true,
            description = "The funniest minute of Big Buck Bunny, looping. Tap Download to save the full film instead.",
            tags = listOf("animation", "shorts", "funny")
        ),
        VideoItem(
            id = "s-sintel-clip", source = Source.DIRECT, isShort = true, startAtSec = 430,
            src = "$ARCHIVE/Sintel/sintel-2048-stereo_512kb.mp4",
            thumbnail = "$ARCHIVE/Sintel/Poster.jpg",
            title = "Sintel — The Dragon Scene 🐉 #shorts",
            channel = "Blender", category = "Movies", duration = "0:59",
            viewsLabel = "18M views", age = "13 years ago", likesLabel = "940K",
            subscribers = "2.4M subscribers", verified = true,
            description = "The moment that changes everything. Full film available in the Movies library — free MP4 download included.",
            tags = listOf("sintel", "dragon", "shorts")
        ),
        VideoItem(
            id = "s-tears-clip", source = Source.DIRECT, isShort = true, startAtSec = 390,
            src = "$ARCHIVE/tears-of-steel_202601/Tears%20of%20Steel.mp4",
            thumbnail = "$ARCHIVE/tears-of-steel_202601/__ia_thumb.jpg",
            title = "Tears of Steel — Robot Attack 🤖 #shorts",
            channel = "Blender", category = "Movies", duration = "0:59",
            viewsLabel = "11M views", age = "12 years ago", likesLabel = "620K",
            subscribers = "2.4M subscribers", verified = true,
            description = "Amsterdam vs. the machines. Watch the full open movie free in the main library.",
            tags = listOf("robots", "scifi", "shorts")
        ),

        // ---------------- YouTube (official embed, oEmbed-verified) ----------------
        VideoItem(
            id = "y-python-fcc", source = Source.YOUTUBE, ytId = "rfscVS0vtbw",
            thumbnail = ytThumb("rfscVS0vtbw"),
            title = "Python Full Course for Beginners — Learn Python in 4 Hours (freeCodeCamp)",
            channel = "freeCodeCamp", category = "Coding", duration = "4:26:52",
            viewsLabel = "49M views", age = "8 years ago", likesLabel = "1.1M",
            subscribers = "9.2M subscribers", verified = true,
            description = "Learn Python from scratch: variables, loops, functions, data structures, OOP and projects.\n\nTip: use SubhuTube's background play to keep learning while you browse.",
            tags = listOf("python", "coding", "programming", "study")
        ),
        VideoItem(
            id = "y-js-fcc", source = Source.YOUTUBE, ytId = "PkZNo7MFNFg",
            thumbnail = ytThumb("PkZNo7MFNFg"),
            title = "JavaScript Full Course — Build 15 Projects in JavaScript",
            channel = "freeCodeCamp", category = "Coding", duration = "6:37:48",
            viewsLabel = "12M views", age = "4 years ago", likesLabel = "402K",
            subscribers = "9.2M subscribers", verified = true,
            description = "Master JavaScript by building real projects — clock, calculator, games and more.\n\nSave it to Watch Later and work through it lesson by lesson.",
            tags = listOf("javascript", "webdev", "coding")
        ),
        VideoItem(
            id = "y-react-fcc", source = Source.YOUTUBE, ytId = "Bvwq_S0n2pk",
            thumbnail = ytThumb("Bvwq_S0n2pk"),
            title = "Full Stack React Developer Course with Appwrite (freeCodeCamp)",
            channel = "freeCodeCamp", category = "Coding", duration = "12:40:10",
            viewsLabel = "410K views", age = "3 years ago", likesLabel = "10.5K",
            subscribers = "9.2M subscribers", verified = true,
            description = "React hooks, router, Context API, Redux Toolkit, Tailwind and a full-stack Appwrite project — the complete course by Hitesh Choudhary.",
            tags = listOf("react", "frontend", "coding")
        ),
        VideoItem(
            id = "y-costa-rica", source = Source.YOUTUBE, ytId = "LXb3EKWsInQ",
            thumbnail = ytThumb("LXb3EKWsInQ"),
            title = "Costa Rica in 4K 60fps HDR — The Most Beautiful Place on Earth",
            channel = "NatureLens", category = "Nature", duration = "5:15",
            viewsLabel = "32M views", age = "4 years ago", likesLabel = "712K",
            subscribers = "6.1M subscribers", verified = true,
            description = "Rainforests, volcanoes and wildlife filmed in stunning 4K HDR. Perfect background ambience — try Background Play and just listen.",
            tags = listOf("nature", "4k", "ambient", "travel")
        ),
        VideoItem(
            id = "y-lofi", source = Source.YOUTUBE, ytId = "jfKfPfyJRdk",
            thumbnail = ytThumb("jfKfPfyJRdk"),
            title = "lofi hip hop radio — beats to relax/study to",
            channel = "Lofi Girl", category = "Live", duration = "LIVE",
            viewsLabel = "Live now", age = "Started streaming", likesLabel = "5.9M",
            subscribers = "14.6M subscribers", verified = true,
            description = "The endless lofi stream for studying, working and unwinding. Use the miniplayer so you can keep listening everywhere in the app.",
            tags = listOf("lofi", "study", "music", "live")
        ),
        VideoItem(
            id = "y-despacito", source = Source.YOUTUBE, ytId = "kJQP7kiw5Fk",
            thumbnail = ytThumb("kJQP7kiw5Fk"),
            title = "Luis Fonsi — Despacito ft. Daddy Yankee (Official Video)",
            channel = "Luis Fonsi", category = "Music", duration = "4:42",
            viewsLabel = "8.5B views", age = "8 years ago", likesLabel = "54M",
            subscribers = "32M subscribers", verified = true,
            description = "The most-watched video of its era. Sing along — or minimise to the miniplayer and take the music with you around the app.",
            tags = listOf("music", "despacito", "latin")
        ),
        VideoItem(
            id = "y-shape-of-you", source = Source.YOUTUBE, ytId = "JGwWNGJdvx8",
            thumbnail = ytThumb("JGwWNGJdvx8"),
            title = "Ed Sheeran — Shape of You (Official Music Video)",
            channel = "Ed Sheeran", category = "Music", duration = "4:24",
            viewsLabel = "6.1B views", age = "8 years ago", likesLabel = "31M",
            subscribers = "55M subscribers", verified = true,
            description = "Shape of You — the official video. Premium tip: minimise to the miniplayer and keep the song going while you explore.",
            tags = listOf("music", "edsheeran", "pop")
        ),
        VideoItem(
            id = "y-rick", source = Source.YOUTUBE, ytId = "dQw4w9WgXcQ",
            thumbnail = ytThumb("dQw4w9WgXcQ"),
            title = "Rick Astley — Never Gonna Give You Up (Official Video)",
            channel = "Rick Astley", category = "Music", duration = "3:33",
            viewsLabel = "1.5B views", age = "15 years ago", likesLabel = "16M",
            subscribers = "4.2M subscribers", verified = true,
            description = "You know this one. Never gonna give you up, never gonna let you down — and never gonna show you an ad slot in SubhuTube's own UI.",
            tags = listOf("music", "rickroll", "classic")
        ),
        VideoItem(
            id = "y-queen", source = Source.YOUTUBE, ytId = "fJ9rUzIMcZQ",
            thumbnail = ytThumb("fJ9rUzIMcZQ"),
            title = "Queen — Bohemian Rhapsody (Official Video Remastered)",
            channel = "Queen Official", category = "Music", duration = "5:59",
            viewsLabel = "1.7B views", age = "16 years ago", likesLabel = "15M",
            subscribers = "17M subscribers", verified = true,
            description = "Freddie Mercury at his absolute best in the remastered official video.",
            tags = listOf("queen", "rock", "music")
        ),
        VideoItem(
            id = "y-yt-devs", source = Source.YOUTUBE, ytId = "M7lc1UVf-VE",
            thumbnail = ytThumb("M7lc1UVf-VE"),
            title = "YouTube Developers Live — Embedded Web Player Customization",
            channel = "Google for Developers", category = "Tech", duration = "12:04",
            viewsLabel = "210K views", age = "9 years ago", likesLabel = "3.1K",
            subscribers = "380K subscribers", verified = true,
            description = "How the official YouTube embed player works — the same player SubhuTube uses for YouTube videos.",
            tags = listOf("youtube", "developers", "embed")
        ),
        VideoItem(
            id = "y-bbb-yt", source = Source.YOUTUBE, ytId = "aqz-KE-bpKQ",
            thumbnail = ytThumb("aqz-KE-bpKQ"),
            title = "Big Buck Bunny — Official Blender Foundation Movie on YouTube",
            channel = "Blender", category = "Movies", duration = "10:34",
            viewsLabel = "53M views", age = "14 years ago", likesLabel = "780K",
            subscribers = "2.4M subscribers", verified = true,
            description = "The Blender open movie on YouTube. Prefer downloading? Use the MP4 version in the library above — it's the same film, fully downloadable here.",
            tags = listOf("animation", "blender", "bunny")
        )
    )

    data class SeedComment(val user: String, val colorHex: Long, val text: String, val likes: String, val time: String)

    val seedComments = listOf(
        SeedComment("@priya.creates", 0xFFE91E63, "The quality on this is unreal. Watching with zero interruptions in SubhuTube Premium feels so good.", "12K", "2 days ago"),
        SeedComment("@rahul.codes", 0xFF2196F3, "Finally a player with a proper miniplayer. I keep this playing in the corner while I take notes.", "4.3K", "5 days ago"),
        SeedComment("@studywithananya", 0xFF9C27B0, "Background play + this video = perfect study session. No fumbling with the phone every two minutes.", "8.1K", "1 week ago"),
        SeedComment("@deep.films", 0xFFFF9800, "Came for one watch, stayed for the whole playlist. The Up Next queue here just gets it.", "2.7K", "2 weeks ago"),
        SeedComment("@momin.tech", 0xFF009688, "Downloaded the MP4 for my train journey. Worked perfectly offline on the device file. 10/10 feature.", "5.5K", "3 weeks ago")
    )
}

object LinkParser {
    private val ytRegex = Regex("""(?:youtube\.com/(?:watch\?v=|shorts/|embed/|live/)|youtu\.be/)([A-Za-z0-9_-]{11})""")

    fun youtubeId(input: String): String? {
        val s = input.trim()
        if (Regex("^[A-Za-z0-9_-]{11}$").matches(s)) return s
        return ytRegex.find(s)?.groupValues?.get(1)
    }

    fun isDirectUrl(input: String): Boolean {
        val s = input.trim()
        return try {
            val path = java.net.URI(s).path ?: ""
            Regex("""\.(mp4|webm|mov|m4v)$""", RegexOption.IGNORE_CASE).containsMatchIn(path)
        } catch (e: Exception) {
            false
        }
    }

    fun slugify(text: String): String =
        text.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(60).ifEmpty { "video" }
}
