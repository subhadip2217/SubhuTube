# SubhuTube Premium — Android app

A native **Android** app (Kotlin + Jetpack Compose + Media3/ExoPlayer) that works like YouTube — home feed, search, watch page, Shorts, Subscriptions, Library — with a free "Premium" experience built in: **no ad slots in our interface or player, background play, miniplayer, picture-in-picture, and free MP4 downloads** for direct/openly-licensed videos.

> Not affiliated with YouTube or Google. YouTube videos play through YouTube's official embed player (which may show YouTube's own platform ads — no third-party app can legally remove those). SubhuTube itself adds zero ad slots, and its direct-MP4 library is 100% ad-free. No YouTube streams are ever copied or downloaded; downloads only apply to direct MP4 files (open movies and content you own/are licensed to download).

## Features

- **Home** — category chips, hero banner, video cards with duration/MP4 badges, verified ticks, kebab menus (Save to Watch Later, Not interested, Share, Download).
- **Watch page** — ExoPlayer for direct MP4s (seek bar with buffered indicator, play/pause, seek ±10s, next, speed menu, fullscreen), tap-to-play official YouTube embed, like/dislike, Share, Save, Download, Subscribe, description with views/date/tags, comments (seeded + your own), Up Next with autoplay-next.
- **Shorts** — full-screen vertical pager, autoplaying centre-cropped clips, like/dislike/comments/share/download rail, subscribe button, mute toggle.
- **Search** — keyword search over the built-in library with suggestions; paste any YouTube link or direct MP4 link to open it instantly; optional **live YouTube-wide search** with your own free YouTube Data API v3 key (Settings, stored only on-device); voice search.
- **Library** — History, Watch Later, Liked, Downloads, Your Videos, Subscriptions, all persisted on-device.
- **Downloads** — free, unlimited MP4 downloads to `Downloads/SubhuTube` via Android DownloadManager, with an in-app record (title, format, size, date). For YouTube videos: thumbnail download + offline bookmark.
- **Miniplayer & background play** — shrink playback to a floating miniplayer while browsing, or switch to audio-only background play with the system media notification (Media3 session service keeps playing outside the UI).
- **Picture-in-picture** — press the PiP button (or Home) while watching a direct video.
- **Premium page** — honest feature comparison and FAQ; Premium is ₹0 forever, no checkout.
- **Settings** — profile (local only), autoplay/Premium toggles, optional YouTube API key, **"Verify all videos"** playback test that checks every MP4/YouTube source on your phone and network, and clear-all-local-data.

## Build

Requires JDK 17 and Android SDK 34.

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions (`.github/workflows/android-ci.yml`) builds the debug APK on every push and uploads it as the `SubhuTube-debug` artifact.

## App updates (in-app)

Every version bump on `main` auto-publishes a GitHub Release with the APK attached. The app checks Releases on launch (and via **Settings → Check for updates**), downloads newer builds in-app with progress, and opens the system installer — no more manual GitHub downloads after v1.0.1.


## Tech

- Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.00), Material 3
- Media3 1.4.1 (ExoPlayer + media session service) for direct MP4 playback, background play and media notification
- Official YouTube embed (`youtube-nocookie`) in a WebView for YouTube videos and Shorts
- On-device persistence via SharedPreferences + JSON — no server, no account

## Project layout

```
app/src/main/java/com/subhadip/subhutube/
├── MainActivity.kt          # activity, MediaController connection, PiP, permissions
├── data/
│   ├── Catalog.kt           # verified video catalog (Archive.org films + YouTube embeds)
│   └── Store.kt             # SharedPreferences persistence
├── playback/
│   └── PlaybackService.kt   # Media3 session service (owns the player)
└── ui/
    ├── Theme.kt             # dark theme + colors
    ├── AppState.kt          # app state (history, likes, subscriptions, downloads…)
    ├── Components.kt        # logo, cards, players (ExoPlayer host + YouTube embed)
    ├── SubhuTubeApp.kt      # shell: drawer, top bar, bottom nav, miniplayer, dialogs
    ├── HomeScreen.kt
    ├── WatchScreen.kt
    ├── ShortsScreen.kt
    └── OtherScreens.kt      # Library, lists, Subscriptions, Downloads, Premium, Settings, Search
```
