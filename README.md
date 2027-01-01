# SubhuTube Premium

**A free, premium-style video app — built fresh in React.** No ads slots in SubhuTube's own
interface or player, miniplayer, background play, Shorts, and **free MP4 downloads** for
direct / creator-owned videos. ₹0 forever — there is no checkout.

> SubhuTube is an independent project and is **not affiliated with YouTube or Google**.
> YouTube videos play through the official embed player (`youtube-nocookie.com`).
> Downloads are provided only for direct files and content you own or are licensed to download —
> see [How downloads work](#how-downloads-work) below.

## ✦ Features

| Feature | What you get |
|---|---|
| **Ad-free experience** | Zero sponsored slots anywhere in SubhuTube's UI or its MP4 player |
| **Premium player** | PiP, miniplayer that follows you around the app, background (audio-only) play with an equalizer bar, theater mode, fullscreen, 0.5×–2× speed |
| **Free downloads** | Every direct MP4 downloads to your device with a live progress bar; records kept in the Downloads tab |
| **YouTube download options** | For YouTube videos: download thumbnail, downloadable info file, offline bookmark |
| **Shorts** | Full-screen vertical feed, snap scrolling, like / share / MP4-download per Short |
| **Home + categories** | Chips for Music, Coding, Tech, Movies, Nature, Comedy, Study, Live, Ambient |
| **Watch page** | Like/dislike, subscribe, share, save, comments (post your own), description, Up Next with autoplay |
| **Search** | Library search instantly; paste any YouTube/MP4 link to open it; optional **live YouTube-wide search** with a free YouTube Data API key (Settings) |
| **Voice search** | Where the browser supports it |
| **Library** | History, Watch Later, Liked, Subscriptions, Your Videos, Downloads — all stored locally on-device |
| **Upload / Add** | Paste a YouTube link or a direct `.mp4` link to add it to your library |
| **Premium page** | Feature list, honest comparison table, FAQ |
| **Settings** | Profile, autoplay, data saver, reduce motion, API key, clear local data |
| **Responsive + PWA-ready** | Mobile bottom nav, collapsible sidebar, installable manifest |

Keyboard: `/` focuses search, `Esc` closes menus/dialogs.

## How downloads work

- **Direct MP4 videos** (the openly-licensed Blender/Chromecast library and any MP4 link you add):
  the app fetches the file with progress and saves it to your device's Downloads folder — a true
  offline copy, recorded on the Downloads tab.
- **YouTube videos**: YouTube's terms reserve full-video downloads for YouTube Premium inside
  YouTube's own apps, so SubhuTube never copies YouTube streams. The **Download** button offers the
  thumbnail, a `.txt` info file, and an offline bookmark instead. (The official embed player may itself
  occasionally show YouTube's own platform ads — no third-party app can legally remove those.)
- Add your own channel's videos via **+ Create → Add a video** with a direct MP4 link to get full
  download/PiP/background features on them.

## Run locally

```bash
npm install
npm run dev      # http://localhost:5173
```

Production build:

```bash
npm run build    # output in dist/
npm run preview
```

## Optional: live YouTube search

1. Create a free key: Google Cloud Console → enable **YouTube Data API v3** → Credentials → API key.
2. Paste it in **Settings → Live YouTube search** (stored only in your browser), or set it at build time:

```bash
cp .env.example .env.local   # then put VITE_YOUTUBE_API_KEY=... inside
```

## Deploy on Vercel

This repo is Vercel-ready (`vercel.json` rewrites everything to the SPA):

1. Import the repo at [vercel.com/new](https://vercel.com/new) — framework preset **Vite** is auto-detected
   (build `npm run build`, output `dist`).
2. Optional: add env var `VITE_YOUTUBE_API_KEY`.
3. Deploy. Done.

## Tech stack

- **React 18 + Vite 5** (JavaScript, no build-step surprises)
- **lucide-react** icons, hand-written CSS (dark premium theme — no UI-kit lock-in)
- Plays: HTML5 `<video>` for direct MP4s · official YouTube iframe embed (`youtube-nocookie`) for YouTube
- Persistence: `localStorage` only — no server, no accounts, no tracking
- CI: GitHub Actions builds the site on every push/PR (`.github/workflows/build.yml`)

## Project structure

```
index.html                  # shell + title/meta
public/manifest.webmanifest # PWA manifest
src/
  main.jsx                  # entry
  App.jsx                   # whole app: header, sidebar, watch, shorts, premium, downloads, settings
  styles.css                # premium dark theme
  utils.js                  # localStorage, link parsing, downloader with progress
  data/catalog.js           # video library (direct MP4s + YouTube embeds)
vercel.json                 # SPA rewrite for Vercel
```

## License

Apache-2.0 — see [LICENSE](./LICENSE). Sample MP4 films belong to their respective creators
(Blender Institute open movies, Google Chromecast samples) under their own licenses.
