import { useEffect, useMemo, useRef, useState } from 'react';
import {
  BadgeCheck, Bell, Bookmark, ChevronDown, ChevronRight, CirclePlay, Clock, Clapperboard,
  Crown, Download, EllipsisVertical, ExternalLink, EyeOff, Flame, Gamepad2, Headphones,
  Heart, History, House, Library, Lightbulb, Maximize, Menu, MessagesSquare, Mic, Minimize,
  Monitor, Music, Newspaper, Pause, PictureInPicture2, Play, Plus, Radio, RotateCcw, RotateCw,
  Search, Settings, Share2, Sparkles, SquarePlay, ThumbsDown, ThumbsUp, Trash2, Trophy,
  Upload, Users, Video, Volume2, VolumeX, X, Zap,
} from 'lucide-react';
import { CATALOG, CATEGORIES, CHANNEL_COLORS, NOTIFICATIONS, SEED_COMMENTS } from './data/catalog.js';
import {
  channelColor, downloadFile, downloadText, extractYouTubeId, formatBytes, formatDate,
  initials, isDirectVideoUrl, load, save, slugify, triggerSave,
} from './utils.js';

function decodeEntities(str) {
  const ta = document.createElement('textarea');
  ta.innerHTML = str || '';
  return ta.value;
}

function Avatar({ name, size = 40, className = '' }) {
  return (
    <span
      className={`avatar ${className}`}
      style={{ width: size, height: size, background: channelColor(name, CHANNEL_COLORS), fontSize: size * 0.38 }}
      aria-hidden="true"
    >
      {initials(name)}
    </span>
  );
}

function ThumbImage({ video, className = '' }) {
  const [err, setErr] = useState(false);
  const src = err ? `https://picsum.photos/seed/${video.id}/640/360` : video.thumbnail;
  return <img className={`thumb-img ${className}`} src={src} alt="" loading="lazy" onError={() => setErr(true)} />;
}

function Toggle({ on, onChange, label }) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={on}
      aria-label={label}
      className={`switch ${on ? 'on' : ''}`}
      onClick={() => onChange(!on)}
    >
      <span className="switch-knob" />
    </button>
  );
}

/**
 * Direct MP4 player that cannot silently fail:
 * - starts muted (browsers block unmuted autoplay) with a visible "tap for sound" badge
 * - shows a retry / open-file overlay if the source does not respond
 * - supports startAt (resume / short-clip offset) and loopFrom (shorts looping)
 */
function DirectVideo({
  video, innerRef, autoPlay = true, mutedStart = true, controls = true,
  startAt = 0, speed = 1, loopFrom = null, preload = 'auto',
  onEnded, onTimeUpdate, className = 'player-video', showUnmute = true,
}) {
  const localRef = useRef(null);
  const [error, setError] = useState(false);
  const [retryKey, setRetryKey] = useState(0);
  const [isMuted, setIsMuted] = useState(mutedStart);

  const setRefs = (el) => {
    localRef.current = el;
    if (innerRef && typeof innerRef === 'object') innerRef.current = el;
  };

  useEffect(() => {
    const el = localRef.current;
    if (!el) return undefined;
    el.muted = mutedStart;
    if (autoPlay) {
      const p = el.play();
      if (p && p.catch) p.catch(() => { el.muted = true; setIsMuted(true); el.play().catch(() => {}); });
    } else {
      el.pause();
    }
    return undefined;
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [autoPlay, mutedStart, retryKey, video.id]);

  if (error) {
    return (
      <div className={`player-error ${className === 'player-video' ? '' : 'small'}`}>
        <CirclePlay size={40} />
        <strong>This video file didn&apos;t respond</strong>
        <span>The host may be slow or blocked by your network. Try again, or open the file directly.</span>
        <div className="btn-row center">
          <button type="button" className="btn-primary small" onClick={() => { setError(false); setRetryKey((k) => k + 1); }}>
            <RotateCcw size={15} /> Retry
          </button>
          <a className="btn-ghost" href={video.src} target="_blank" rel="noreferrer">Open file ↗</a>
        </div>
      </div>
    );
  }

  const src = retryKey ? `${video.src}${video.src.includes('?') ? '&' : '?'}retry=${retryKey}` : video.src;
  return (
    <div className="direct-wrap">
      <video
        key={`${video.id}-${retryKey}`}
        ref={setRefs}
        className={className}
        src={src}
        poster={video.thumbnail}
        controls={controls}
        autoPlay={autoPlay}
        muted={mutedStart}
        playsInline
        preload={preload}
        onLoadedMetadata={(e) => {
          const el = e.currentTarget;
          const s = startAt || 0;
          if (s > 0) { try { el.currentTime = s; } catch { /* noop */ } }
          if (speed && speed !== 1) el.playbackRate = speed;
          setIsMuted(el.muted);
        }}
        onVolumeChange={(e) => setIsMuted(e.currentTarget.muted)}
        onClick={(e) => {
          const el = e.currentTarget;
          if (el.muted) { el.muted = false; setIsMuted(false); }
        }}
        onTimeUpdate={onTimeUpdate}
        onEnded={(e) => {
          if (loopFrom != null) {
            e.currentTarget.currentTime = loopFrom;
            e.currentTarget.play().catch(() => {});
          } else if (onEnded) onEnded();
        }}
        onError={() => setError(true)}
      />
      {showUnmute && isMuted && (
        <button
          type="button"
          className="unmute-badge"
          onClick={() => {
            const el = localRef.current;
            if (el) { el.muted = false; setIsMuted(false); el.play().catch(() => {}); }
          }}
        >
          <VolumeX size={16} /> Playing muted — tap for sound
        </button>
      )}
    </div>
  );
}

/**
 * YouTube player with a click-to-play facade. Clicking counts as a user
 * gesture, so YouTube is allowed to autoplay WITH sound. If autoStart is
 * set (miniplayer / shorts), it autoplays muted and then asks YouTube
 * (via postMessage) to unmute.
 */
function YtPlayer({ video, startAt = 0, autoStart = false, mutedAuto = false }) {
  const [started, setStarted] = useState(autoStart);
  const [thumbErr, setThumbErr] = useState(false);
  const frameRef = useRef(null);

  const src = `https://www.youtube-nocookie.com/embed/${video.ytId}?autoplay=1&rel=0&modestbranding=1&playsinline=1${mutedAuto ? '&mute=1' : ''}${startAt > 3 ? `&start=${Math.floor(startAt)}` : ''}`;

  function tryUnmute() {
    setTimeout(() => {
      try {
        frameRef.current?.contentWindow?.postMessage(JSON.stringify({ event: 'command', func: 'unMute', args: '' }), '*');
      } catch { /* cross-origin postMessage is best-effort */ }
    }, 1400);
  }

  if (!started) {
    const thumb = thumbErr
      ? `https://i.ytimg.com/vi/${video.ytId}/hqdefault.jpg`
      : `https://i.ytimg.com/vi/${video.ytId}/maxresdefault.jpg`;
    return (
      <button type="button" className="yt-facade" onClick={() => setStarted(true)} aria-label={`Play ${video.title}`}>
        <img src={thumb} alt="" onError={() => setThumbErr(true)} />
        <span className="yt-facade-shade" />
        <span className="yt-facade-play"><Play size={30} fill="currentColor" /></span>
        <span className="yt-facade-title">{video.title}</span>
        <span className="yt-facade-hint">Tap to play — with sound</span>
      </button>
    );
  }

  return (
    <iframe
      ref={frameRef}
      className="player-video"
      src={src}
      title={video.title}
      allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
      allowFullScreen
      onLoad={mutedAuto ? tryUnmute : undefined}
    />
  );
}

function EmptyState({ icon: Icon, title, text, actionLabel, onAction }) {
  return (
    <div className="empty">
      <div className="empty-icon"><Icon size={34} /></div>
      <h2>{title}</h2>
      <p>{text}</p>
      {actionLabel && (
        <button type="button" className="btn-primary" onClick={onAction}>{actionLabel}</button>
      )}
    </div>
  );
}

export default function App() {
  // ---------- persisted state ----------
  const [historyList, setHistoryList] = useState(() => load('history', []));
  const [liked, setLiked] = useState(() => load('liked', []));
  const [disliked, setDisliked] = useState(() => load('disliked', []));
  const [watchLater, setWatchLater] = useState(() => load('watchLater', []));
  const [subscriptions, setSubscriptions] = useState(() => load('subscriptions', ['Blender', 'freeCodeCamp']));
  const [downloads, setDownloads] = useState(() => load('downloads', []));
  const [customVideos, setCustomVideos] = useState(() => load('customVideos', []));
  const [commentsMap, setCommentsMap] = useState(() => load('comments', {}));
  const [hiddenIds, setHiddenIds] = useState(() => load('hidden', []));
  const [premium, setPremium] = useState(() => load('premium', true));
  const [autoplay, setAutoplay] = useState(() => load('autoplay', true));
  const [dataSaver, setDataSaver] = useState(() => load('dataSaver', false));
  const [reduceMotion, setReduceMotion] = useState(() => load('reduceMotion', false));
  const [profileName, setProfileName] = useState(() => load('profileName', 'Subhadip'));
  const [profileEmail, setProfileEmail] = useState(() => load('profileEmail', 'hello@subhutube.app'));
  const [ytKey, setYtKey] = useState(() => load('ytKey', import.meta.env.VITE_YOUTUBE_API_KEY || ''));

  // ---------- ephemeral state ----------
  const [view, setView] = useState('home');
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [mobileSidebar, setMobileSidebar] = useState(false);
  const [category, setCategory] = useState('All');
  const [searchText, setSearchText] = useState('');
  const [query, setQuery] = useState('');
  const [showSuggest, setShowSuggest] = useState(false);
  const [searching, setSearching] = useState(false);
  const [apiVideos, setApiVideos] = useState([]);
  const [apiNotice, setApiNotice] = useState('');
  const [currentId, setCurrentId] = useState(null);
  const [playerMode, setPlayerMode] = useState(null); // null | 'mini' | 'audio'
  const [miniPlaying, setMiniPlaying] = useState(true);
  const [theater, setTheater] = useState(false);
  const [bannerDismissed, setBannerDismissed] = useState(false);
  const [openMenuId, setOpenMenuId] = useState(null);
  const [notifOpen, setNotifOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [notifRead, setNotifRead] = useState(false);
  const [mobileSearch, setMobileSearch] = useState(false);
  const [toast, setToast] = useState(null);
  const [uploadOpen, setUploadOpen] = useState(false);
  const [downloadTarget, setDownloadTarget] = useState(null);
  const [progress, setProgress] = useState({});
  const [descOpen, setDescOpen] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [commentFocused, setCommentFocused] = useState(false);
  const [likedComments, setLikedComments] = useState([]);
  const [speed, setSpeed] = useState(1);
  const [faqOpen, setFaqOpen] = useState(0);
  const [confirmClear, setConfirmClear] = useState(false);
  const [activeShortId, setActiveShortId] = useState(null);
  const [shortsMuted, setShortsMuted] = useState(true);
  const [settingsName, setSettingsName] = useState(profileName);
  const [settingsEmail, setSettingsEmail] = useState(profileEmail);
  const [settingsKey, setSettingsKey] = useState(ytKey);
  const [verifyResults, setVerifyResults] = useState(null);
  const [verifying, setVerifying] = useState(false);
  const [uploadError, setUploadError] = useState('');

  const toastTimer = useRef(null);
  const searchRef = useRef(null);
  const watchVideoRef = useRef(null);
  const miniVideoRef = useRef(null);
  const watchBoxRef = useRef(null);
  const savedTimeRef = useRef({});
  const shortsWrapRef = useRef(null);

  // ---------- persistence ----------
  useEffect(() => save('history', historyList), [historyList]);
  useEffect(() => save('liked', liked), [liked]);
  useEffect(() => save('disliked', disliked), [disliked]);
  useEffect(() => save('watchLater', watchLater), [watchLater]);
  useEffect(() => save('subscriptions', subscriptions), [subscriptions]);
  useEffect(() => save('downloads', downloads), [downloads]);
  useEffect(() => save('customVideos', customVideos), [customVideos]);
  useEffect(() => save('comments', commentsMap), [commentsMap]);
  useEffect(() => save('hidden', hiddenIds), [hiddenIds]);
  useEffect(() => save('premium', premium), [premium]);
  useEffect(() => save('autoplay', autoplay), [autoplay]);
  useEffect(() => save('dataSaver', dataSaver), [dataSaver]);
  useEffect(() => save('reduceMotion', reduceMotion), [reduceMotion]);
  useEffect(() => save('ytKey', ytKey), [ytKey]);

  // ---------- derived data ----------
  const allVideos = useMemo(() => {
    const seen = new Set();
    const out = [];
    for (const v of [...customVideos, ...CATALOG, ...apiVideos]) {
      if (!seen.has(v.id)) { seen.add(v.id); out.push(v); }
    }
    return out;
  }, [customVideos, apiVideos]);

  const byId = useMemo(() => Object.fromEntries(allVideos.map((v) => [v.id, v])), [allVideos]);
  const current = currentId ? byId[currentId] : null;

  const channels = useMemo(() => {
    const map = new Map();
    for (const v of allVideos) {
      if (!map.has(v.channel)) {
        map.set(v.channel, { name: v.channel, subs: v.subscribers || '—', verified: !!v.verified, videos: 0 });
      }
      map.get(v.channel).videos += 1;
    }
    return [...map.values()];
  }, [allVideos]);

  const homeVideos = useMemo(() => {
    let list = allVideos.filter((v) => !v.short && !hiddenIds.includes(v.id));
    if (category !== 'All') {
      if (category === 'Study') {
        list = list.filter((v) => v.category === 'Study' || v.category === 'Coding' || (v.tags || []).includes('study'));
      } else if (category === 'Live') {
        list = list.filter((v) => v.duration === 'LIVE' || v.category === 'Live');
      } else {
        list = list.filter((v) => v.category === category);
      }
    }
    return list;
  }, [allVideos, category, hiddenIds]);

  const upNext = useMemo(() => {
    if (!current) return allVideos.slice(0, 10);
    const rest = allVideos.filter((v) => v.id !== current.id && !v.short);
    return [
      ...rest.filter((v) => v.category === current.category),
      ...rest.filter((v) => v.category !== current.category),
    ];
  }, [current, allVideos]);

  const suggestions = useMemo(() => {
    const q = searchText.trim().toLowerCase();
    if (!q) return [];
    const out = new Set();
    for (const v of allVideos) {
      if (v.title.toLowerCase().includes(q)) out.add(v.title);
      if (v.channel.toLowerCase().includes(q)) out.add(v.channel);
    }
    return [...out].slice(0, 7);
  }, [searchText, allVideos]);

  const searchResults = useMemo(() => {
    if (view !== 'search') return [];
    const q = query.trim().toLowerCase();
    if (!q) return allVideos;
    const tokens = q.split(/\s+/);
    const local = allVideos.filter((v) => {
      const hay = `${v.title} ${v.channel} ${v.category} ${(v.tags || []).join(' ')}`.toLowerCase();
      return tokens.every((t) => hay.includes(t));
    });
    const fromApi = apiVideos.filter((v) => !local.some((l) => l.id === v.id));
    // When a live API search ran, its results come first.
    return apiVideos.length ? [...apiVideos, ...local.filter((l) => !fromApi.some((a) => a.ytId && a.ytId === l.ytId))] : local;
  }, [view, query, allVideos, apiVideos]);

  const shortsList = useMemo(() => allVideos.filter((v) => v.short && v.source === 'direct'), [allVideos]);

  // ---------- helpers ----------
  function showToast(msg) {
    setToast(msg);
    clearTimeout(toastTimer.current);
    toastTimer.current = setTimeout(() => setToast(null), 3000);
  }

  function navigate(next) {
    setMobileSidebar(false);
    setOpenMenuId(null);
    setNotifOpen(false);
    setProfileOpen(false);
    if (next !== 'watch' && currentId) {
      if (next === 'shorts') setPlayerMode(null);
      else setPlayerMode((m) => m || 'mini');
    }
    if (next !== 'watch') setView(next);
    else setView(next);
    window.scrollTo({ top: 0 });
  }

  function openVideo(video) {
    if (!video) return;
    setCurrentId(video.id);
    setView('watch');
    setPlayerMode(null);
    setDescOpen(false);
    setCommentText('');
    setSpeed(1);
    setTheater(false);
    setOpenMenuId(null);
    setHistoryList((h) => [video.id, ...h.filter((id) => id !== video.id)].slice(0, 60));
    requestAnimationFrame(() => window.scrollTo({ top: 0 }));
  }

  function closePlayer() {
    setPlayerMode(null);
    setCurrentId(null);
    setMiniPlaying(true);
  }

  function playNext() {
    if (upNext.length) openVideo(upNext[0]);
  }

  function onPlayerEnded(video) {
    savedTimeRef.current[video.id] = 0;
    if (autoplay) playNext();
    else showToast('Autoplay is off — pick what to watch next.');
  }

  function toggleInList(list, setList, id) {
    setList(list.includes(id) ? list.filter((x) => x !== id) : [id, ...list]);
  }

  function toggleLike(video) {
    if (liked.includes(video.id)) { setLiked(liked.filter((x) => x !== video.id)); return; }
    setLiked([video.id, ...liked]);
    setDisliked(disliked.filter((x) => x !== video.id));
  }

  function toggleDislike(video) {
    if (disliked.includes(video.id)) { setDisliked(disliked.filter((x) => x !== video.id)); return; }
    setDisliked([video.id, ...disliked]);
    setLiked(liked.filter((x) => x !== video.id));
  }

  function toggleSubscribe(channel) {
    if (subscriptions.includes(channel)) {
      setSubscriptions(subscriptions.filter((c) => c !== channel));
      showToast(`Unsubscribed from ${channel}`);
    } else {
      setSubscriptions([channel, ...subscriptions]);
      showToast(`Subscribed to ${channel}`);
    }
  }

  async function shareVideo(video) {
    const url = video.source === 'youtube' && video.ytId
      ? `https://www.youtube.com/watch?v=${video.ytId}`
      : video.src || window.location.href;
    try {
      if (navigator.share && video.source !== 'youtube') {
        await navigator.share({ title: video.title, url });
        return;
      }
      await navigator.clipboard.writeText(url);
      showToast('Link copied to clipboard');
    } catch {
      showToast('Could not copy the link — long-press the URL to copy it manually.');
    }
  }

  async function doSearch(raw) {
    const q = String(raw ?? searchText).trim();
    setShowSuggest(false);
    setMobileSearch(false);
    if (!q) { setQuery(''); setView('home'); return; }

    const ytId = extractYouTubeId(q);
    if (ytId) {
      const existing = allVideos.find((v) => v.ytId === ytId);
      if (existing) { openVideo(existing); return; }
      const synthetic = {
        id: `y-${ytId}`, source: 'youtube', ytId,
        thumbnail: `https://i.ytimg.com/vi/${ytId}/hqdefault.jpg`,
        title: 'YouTube Video', channel: 'YouTube', category: 'Tech', duration: '—',
        viewsLabel: 'YouTube', age: '', likesLabel: '—', subscribers: '', verified: false,
        description: 'Opened from a pasted YouTube link. Plays here through the official embed player.',
        tags: ['youtube'],
      };
      setApiVideos((prev) => [synthetic, ...prev]);
      openVideo(synthetic);
      return;
    }
    if (isDirectVideoUrl(q)) {
      const synthetic = {
        id: `u-direct-${Date.now()}`, source: 'direct', src: q.trim(),
        thumbnail: `https://picsum.photos/seed/${Date.now()}/640/360`,
        title: 'Direct Video', channel: profileName || 'You', category: 'Tech', duration: '—',
        viewsLabel: '0 views', age: 'Just now', likesLabel: '0', subscribers: '', verified: false,
        description: 'Opened from a pasted direct MP4 link.', tags: [],
      };
      setCustomVideos((prev) => [synthetic, ...prev]);
      openVideo(synthetic);
      return;
    }

    setSearchText(q);
    setQuery(q);
    setApiNotice('');
    setView('search');
    window.scrollTo({ top: 0 });

    if (ytKey) {
      setSearching(true);
      try {
        const url = `https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&maxResults=24&q=${encodeURIComponent(q)}&key=${encodeURIComponent(ytKey)}`;
        const res = await fetch(url);
        const data = await res.json();
        if (!res.ok) throw new Error(data?.error?.message || `YouTube API error ${res.status}`);
        const mapped = (data.items || [])
          .filter((it) => it.id?.videoId)
          .map((it) => ({
            id: `y-${it.id.videoId}`, source: 'youtube', ytId: it.id.videoId,
            thumbnail: it.snippet.thumbnails?.high?.url || it.snippet.thumbnails?.medium?.url || '',
            title: decodeEntities(it.snippet.title), channel: it.snippet.channelTitle,
            category: 'Tech', duration: '—', viewsLabel: 'YouTube',
            age: it.snippet.publishedAt ? `Premiered ${formatDate(it.snippet.publishedAt)}` : '',
            likesLabel: '—', subscribers: '', verified: false,
            description: decodeEntities(it.snippet.description || ''), tags: ['youtube'],
          }));
        setApiVideos(mapped);
        setApiNotice('Showing live results from the YouTube Data API.');
      } catch (e) {
        setApiNotice(`Live YouTube search unavailable (${e.message}). Showing the SubhuTube library instead.`);
      } finally {
        setSearching(false);
      }
    }
  }

  function voiceSearch() {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) { showToast('Voice search is not supported in this browser — type your search instead.'); return; }
    const rec = new SR();
    rec.lang = 'en-IN';
    rec.interimResults = false;
    rec.onresult = (e) => {
      const text = e.results[0][0].transcript;
      setSearchText(text);
      doSearch(text);
    };
    rec.onerror = () => showToast('Could not hear that — please try voice search again.');
    try { rec.start(); showToast('Listening… speak your search now'); } catch { showToast('Voice search could not start.'); }
  }

  // ---------- downloads ----------
  function recordDownload(video, kind, format, size) {
    setDownloads((prev) => [
      {
        uid: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        videoId: video.id, title: video.title, channel: video.channel,
        thumbnail: video.thumbnail, kind, format, size: size || 0, date: Date.now(),
      },
      ...prev.filter((d) => !(d.videoId === video.id && d.kind === kind)),
    ]);
  }

  async function handleDownload(video) {
    if (video.source !== 'direct') { setDownloadTarget(video); return; }
    try {
      setProgress((p) => ({ ...p, [video.id]: 0 }));
      const size = await downloadFile(video.src, `${slugify(video.title)}.mp4`, (pct) => {
        setProgress((p) => ({ ...p, [video.id]: pct }));
      });
      recordDownload(video, 'file', 'MP4', size);
      showToast(`Downloaded “${video.title}” (${formatBytes(size)})`);
    } catch (e) {
      showToast(`Direct download failed (${e.message}). Opening the file instead.`);
      window.open(video.src, '_blank', 'noopener');
    } finally {
      setTimeout(() => setProgress((p) => { const n = { ...p }; delete n[video.id]; return n; }), 600);
    }
  }

  async function downloadThumbnail(video) {
    try {
      const res = await fetch(video.thumbnail, { mode: 'cors' });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const blob = await res.blob();
      triggerSave(URL.createObjectURL(blob), `${slugify(video.title)}-thumbnail.jpg`);
      showToast('Thumbnail saved');
    } catch {
      window.open(video.thumbnail, '_blank', 'noopener');
    }
  }

  function downloadInfo(video) {
    const text = [
      `Title: ${video.title}`,
      `Channel: ${video.channel}`,
      `Source: ${video.source === 'youtube' ? `https://www.youtube.com/watch?v=${video.ytId}` : video.src}`,
      `Views: ${video.viewsLabel}   Age: ${video.age}   Duration: ${video.duration}`,
      '',
      video.description || '',
    ].join('\n');
    downloadText(`${slugify(video.title)}-info.txt`, text);
    showToast('Video details saved as a .txt file');
  }

  function saveOfflineBookmark(video) {
    recordDownload(video, 'bookmark', video.source === 'youtube' ? 'YouTube • Offline bookmark' : 'MP4 • Saved', video.source === 'direct' ? 0 : 0);
    setDownloadTarget(null);
    showToast('Saved to Downloads — find it anytime in the Downloads tab (needs internet to stream).');
  }

  // ---------- upload (add video) ----------
  function submitUpload(e) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    const url = String(fd.get('url') || '').trim();
    const title = String(fd.get('title') || '').trim();
    const cat = String(fd.get('category') || 'Tech');
    const ytId = extractYouTubeId(url);
    if (ytId) {
      const video = {
        id: `u-${Date.now()}`, source: 'youtube', ytId,
        thumbnail: `https://i.ytimg.com/vi/${ytId}/hqdefault.jpg`,
        title: title || 'My YouTube Video', channel: profileName || 'You', category: cat,
        duration: '—', viewsLabel: '0 views', age: 'Just now', likesLabel: '0',
        subscribers: 'Your channel', verified: false,
        description: 'Added by you via Upload. Plays through the official YouTube embed.', tags: [],
      };
      setCustomVideos((prev) => [video, ...prev]);
      setUploadOpen(false); setUploadError('');
      showToast('Video added to Your Videos');
      openVideo(video);
      return;
    }
    if (isDirectVideoUrl(url)) {
      const video = {
        id: `u-${Date.now()}`, source: 'direct', src: url,
        thumbnail: `https://picsum.photos/seed/${Date.now()}/640/360`,
        title: title || 'My Direct Video', channel: profileName || 'You', category: cat,
        duration: '—', viewsLabel: '0 views', age: 'Just now', likesLabel: '0',
        subscribers: 'Your channel', verified: false,
        description: 'Added by you via Upload — direct MP4, fully downloadable in SubhuTube Premium.', tags: [],
      };
      setCustomVideos((prev) => [video, ...prev]);
      setUploadOpen(false); setUploadError('');
      showToast('Video added — downloads enabled for this MP4');
      openVideo(video);
      return;
    }
    setUploadError('Paste a valid YouTube link (watch, shorts or youtu.be) or a direct .mp4/.webm link.');
  }

  // ---------- instructions / effects ----------
  useEffect(() => {
    function onKey(e) {
      const tag = (e.target.tagName || '').toLowerCase();
      if (tag === 'input' || tag === 'textarea' || tag === 'select') return;
      if (e.key === '/') {
        e.preventDefault();
        if (searchRef.current) searchRef.current.focus();
      }
      if (e.key === 'Escape') {
        setUploadOpen(false); setDownloadTarget(null); setOpenMenuId(null);
        setNotifOpen(false); setProfileOpen(false); setMobileSidebar(false); setShowSuggest(false);
      }
    }
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  useEffect(() => {
    if (view !== 'shorts') return;
    const root = shortsWrapRef.current;
    if (!root) return;
    const observer = new IntersectionObserver(
      (entries) => {
        for (const en of entries) {
          if (en.isIntersecting) setActiveShortId(en.target.getAttribute('data-short-id'));
        }
      },
      { root, threshold: 0.6 }
    );
    root.querySelectorAll('[data-short-id]').forEach((el) => observer.observe(el));
    return () => observer.disconnect();
  }, [view, shortsList.length]);

  // ---------- render helpers ----------
  const toggleList = (list, setList) => (id) => toggleInList(list, setList, id);

  function renderVideoCard(v) {
    const isDirect = v.source === 'direct';
    const menuOpen = openMenuId === v.id;
    return (
      <article key={v.id} className="video-card">
        <button type="button" className="thumb-wrap" onClick={() => openVideo(v)} aria-label={v.title}>
          <ThumbImage video={v} />
          <span className="thumb-shade" />
          <span className="play-badge"><Play size={22} fill="currentColor" /></span>
          {v.duration === 'LIVE'
            ? <span className="duration-badge live-badge">LIVE</span>
            : <span className="duration-badge">{v.duration}</span>}
          {isDirect && (
            <span className="source-badge"><Download size={11} /> MP4</span>
          )}
        </button>
        <div className="card-meta">
          <button type="button" className="channel-hit" aria-label={`Search ${v.channel}`}
            onClick={() => { setSearchText(v.channel); doSearch(v.channel); }}>
            <Avatar name={v.channel} size={36} />
          </button>
          <div className="card-text">
            <h3>
              <button type="button" className="card-title" onClick={() => openVideo(v)}>{v.title}</button>
            </h3>
            <div className="card-sub">
              <span className="channel-name">{v.channel}
                {v.verified && <BadgeCheck size={13} className="verified" />}
              </span>
              <span>{v.viewsLabel} • {v.age}</span>
            </div>
          </div>
          <div className="menu-wrap">
            <button type="button" className="icon-btn small" aria-label="More actions"
              onClick={(e) => { e.stopPropagation(); setOpenMenuId(menuOpen ? null : v.id); }}>
              <EllipsisVertical size={17} />
            </button>
            {menuOpen && (
              <div className="card-menu" onMouseLeave={() => setOpenMenuId(null)}>
                <button type="button" onClick={() => { toggleInList(watchLater, setWatchLater, v.id); setOpenMenuId(null); showToast(watchLater.includes(v.id) ? 'Removed from Watch Later' : 'Saved to Watch Later'); }}>
                  <Clock size={16} /> {watchLater.includes(v.id) ? 'Remove from Watch Later' : 'Save to Watch Later'}
                </button>
                <button type="button" onClick={() => { setOpenMenuId(null); handleDownload(v); }}>
                  <Download size={16} /> Download
                </button>
                <button type="button" onClick={() => { setOpenMenuId(null); shareVideo(v); }}>
                  <Share2 size={16} /> Share
                </button>
                <button type="button" onClick={() => { setHiddenIds([...hiddenIds, v.id]); setOpenMenuId(null); showToast('Got it — we will show fewer videos like this.'); }}>
                  <EyeOff size={16} /> Not interested
                </button>
              </div>
            )}
          </div>
        </div>
      </article>
    );
  }

  function renderVideoRow(v) {
    const isDirect = v.source === 'direct';
    return (
      <article key={v.id} className="video-row" onClick={() => openVideo(v)}>
        <div className="row-thumb">
          <ThumbImage video={v} />
          {v.duration === 'LIVE'
            ? <span className="duration-badge live-badge">LIVE</span>
            : <span className="duration-badge">{v.duration}</span>}
          <span className="row-play"><Play size={18} fill="currentColor" /></span>
        </div>
        <div className="row-text">
          <h3>{v.title}</h3>
          <div className="card-sub">
            <span>{v.viewsLabel} • {v.age}</span>
            <span className="channel-name">{v.channel}{v.verified && <BadgeCheck size={13} className="verified" />}</span>
            {isDirect && <span className="mini-chip"><Download size={11} /> MP4 download</span>}
          </div>
          <p className="row-desc">{v.description}</p>
        </div>
        <button
          type="button" className="icon-btn row-dl" aria-label="Download"
          onClick={(e) => { e.stopPropagation(); handleDownload(v); }}
        >
          <Download size={17} />
        </button>
      </article>
    );
  }

  function renderGrid(list, showEmpty) {
    if (!list.length && showEmpty) return null;
    return <div className="video-grid">{list.map(renderVideoCard)}</div>;
  }

  function playerSrc(video, startAt) {
    const base = `https://www.youtube-nocookie.com/embed/${video.ytId}?autoplay=1&rel=0&modestbranding=1&playsinline=1`;
    return startAt > 3 ? `${base}&start=${Math.floor(startAt)}` : base;
  }

  function renderWatchPlayer(video) {
    if (video.source === 'direct') {
      return (
        <DirectVideo
          key={video.id}
          video={video}
          innerRef={watchVideoRef}
          speed={speed}
          startAt={savedTimeRef.current[video.id] || 0}
          onTimeUpdate={(e) => { savedTimeRef.current[video.id] = e.currentTarget.currentTime; }}
          onEnded={() => onPlayerEnded(video)}
        />
      );
    }
    return (
      <YtPlayer
        key={video.id}
        video={video}
        startAt={savedTimeRef.current[video.id] || 0}
      />
    );
  }

  function renderMiniPlayer() {
    if (!current || !playerMode || view === 'watch') return null;
    const v = current;
    if (playerMode === 'audio' && v.source === 'direct') {
      return (
        <div className="audio-bar card-pop">
          <video
            ref={miniVideoRef}
            src={v.src}
            autoPlay
            playsInline
            className="audio-hidden"
            onPlay={() => setMiniPlaying(true)}
            onPause={() => setMiniPlaying(false)}
            onEnded={() => onPlayerEnded(v)}
          />
          <div className={`eq ${miniPlaying ? 'playing' : ''}`} aria-hidden="true"><span /><span /><span /><span /></div>
          <div className="audio-info">
            <strong>{v.title}</strong>
            <span>{v.channel} • Background play</span>
          </div>
          <button type="button" className="icon-btn" aria-label={miniPlaying ? 'Pause' : 'Play'}
            onClick={() => { const el = miniVideoRef.current; if (!el) return; if (el.paused) { el.muted = false; el.play().catch(() => {}); setMiniPlaying(true); } else { el.pause(); setMiniPlaying(false); } }}>
            {miniPlaying ? <Pause size={19} /> : <Play size={19} />}
          </button>
          <button type="button" className="icon-btn" aria-label="Open player" onClick={() => { setPlayerMode(null); setView('watch'); window.scrollTo({ top: 0 }); }}>
            <Maximize size={17} />
          </button>
          <button type="button" className="icon-btn" aria-label="Close player" onClick={closePlayer}><X size={18} /></button>
        </div>
      );
    }
    return (
      <div className="miniplayer card-pop">
        <button type="button" className="mini-close icon-btn" aria-label="Close player" onClick={closePlayer}><X size={16} /></button>
        <div className="mini-screen" onClick={() => { setPlayerMode(null); setView('watch'); window.scrollTo({ top: 0 }); }}>
          {v.source === 'direct' ? (
            <DirectVideo
              video={v}
              innerRef={miniVideoRef}
              controls={false}
              showUnmute={false}
              startAt={savedTimeRef.current[v.id] || 0}
              onTimeUpdate={(e) => { savedTimeRef.current[v.id] = e.currentTarget.currentTime; }}
              onEnded={() => onPlayerEnded(v)}
            />
          ) : (
            <YtPlayer video={v} autoStart mutedAuto startAt={savedTimeRef.current[v.id] || 0} />
          )}
        </div>
        <div className="mini-bar">
          <div className="mini-info">
            <strong>{v.title}</strong>
            <span>{v.channel}</span>
          </div>
          {v.source === 'direct' && (
            <>
              <button type="button" className="icon-btn small" aria-label={miniPlaying ? 'Pause' : 'Play'}
                onClick={() => { const el = miniVideoRef.current; if (!el) return; if (el.paused) { el.muted = false; el.play().catch(() => {}); setMiniPlaying(true); } else { el.pause(); setMiniPlaying(false); } }}>
                {miniPlaying ? <Pause size={16} /> : <Play size={16} />}
              </button>
              <button type="button" className="icon-btn small" aria-label="Background (audio only) play"
                onClick={() => setPlayerMode('audio')}>
                <Headphones size={16} />
              </button>
            </>
          )}
          <button type="button" className="icon-btn small" aria-label="Expand player"
            onClick={() => { setPlayerMode(null); setView('watch'); window.scrollTo({ top: 0 }); }}>
            <Maximize size={16} />
          </button>
        </div>
      </div>
    );
  }

  // ---------- watch page ----------
  function renderWatch() {
    const v = current;
    if (!v) {
      return (
        <EmptyState icon={CirclePlay} title="Nothing playing" text="Pick a video from the home feed to start watching — with miniplayer, background play and downloads right here."
          actionLabel="Browse videos" onAction={() => navigate('home')} />
      );
    }
    const isLiked = liked.includes(v.id);
    const isDisliked = disliked.includes(v.id);
    const inLater = watchLater.includes(v.id);
    const subscribed = subscriptions.includes(v.channel);
    const seedOffset = (v.title.length || 0) % SEED_COMMENTS.length;
    const seedComments = SEED_COMMENTS.map((_, i) => SEED_COMMENTS[(i + seedOffset) % SEED_COMMENTS.length]).slice(0, 4);
    const myComments = commentsMap[v.id] || [];
    const allComments = [...myComments, ...seedComments];

    const comments = allComments.map((c, i) => ({
      ...c,
      key: `${v.id}-c${i}`,
      likesLabel: c.likesLabel || c.likes,
      liked: likedComments.includes(`${v.id}-c${i}`),
    }));

    async function togglePiP() {
      const el = watchVideoRef.current;
      if (!el) { showToast('Picture-in-picture works with direct MP4 videos in this player.'); return; }
      try {
        if (document.pictureInPictureElement) await document.exitPictureInPicture();
        else await el.requestPictureInPicture();
      } catch { showToast('Picture-in-picture was blocked by the browser.'); }
    }

    function cycleSpeed() {
      const rates = [1, 1.25, 1.5, 2, 0.5];
      const next = rates[(rates.indexOf(speed) + 1) % rates.length];
      setSpeed(next);
      if (watchVideoRef.current) watchVideoRef.current.playbackRate = next;
      showToast(`Playback speed: ${next}×`);
    }

    function toggleFullscreen() {
      const box = watchBoxRef.current;
      if (!box) return;
      if (document.fullscreenElement) document.exitFullscreen().catch(() => {});
      else if (box.requestFullscreen) box.requestFullscreen().catch(() => showToast('Fullscreen blocked by the browser.'));
    }

    function submitComment() {
      const text = commentText.trim();
      if (!text) return;
      const entry = {
        user: `@${slugify(profileName || 'you')}`,
        color: '#ff0033',
        text,
        likes: '0',
        time: 'just now',
      };
      setCommentsMap((m) => ({ ...m, [v.id]: [entry, ...(m[v.id] || [])] }));
      setCommentText('');
      setCommentFocused(false);
      showToast('Comment posted');
    }

    return (
      <div className={`watch-layout ${theater ? 'theater' : ''}`}>
        <div className="watch-main">
          <div className="watch-box" ref={watchBoxRef}>
            {renderWatchPlayer(v)}
          </div>

          <div className="player-toolbar">
            {v.source === 'direct' ? (
              <>
                <button type="button" className="tool-btn" onClick={togglePiP}><PictureInPicture2 size={16} /> PiP</button>
                <button type="button" className="tool-btn" onClick={() => { savedTimeRef.current[v.id] = watchVideoRef.current?.currentTime || 0; setPlayerMode('mini'); navigate('home'); }}>
                  <Minimize size={16} /> Miniplayer
                </button>
                <button type="button" className="tool-btn" onClick={() => { savedTimeRef.current[v.id] = watchVideoRef.current?.currentTime || 0; setPlayerMode('audio'); navigate('home'); }}>
                  <Headphones size={16} /> Background play
                </button>
                <button type="button" className="tool-btn" onClick={cycleSpeed}><RotateCw size={16} /> {speed}× speed</button>
              </>
            ) : (
              <>
                <button type="button" className="tool-btn" onClick={() => { setPlayerMode('mini'); navigate('home'); }}>
                  <Minimize size={16} /> Miniplayer
                </button>
                <a className="tool-btn" href={`https://www.youtube.com/watch?v=${v.ytId}`} target="_blank" rel="noreferrer">
                  <ExternalLink size={16} /> Open on YouTube
                </a>
              </>
            )}
            <button type="button" className={`tool-btn ${theater ? 'active' : ''}`} onClick={() => setTheater(!theater)}>
              {theater ? <Minimize size={16} /> : <Maximize size={16} />} Theater
            </button>
            <button type="button" className="tool-btn" onClick={toggleFullscreen}><Maximize size={16} /> Fullscreen</button>
            <span className="tool-spacer" />
            <span className="premium-chip"><Crown size={13} /> Premium • No ad slots in this player</span>
          </div>

          <h1 className="watch-title">{v.title}</h1>

          <div className="watch-actions-row">
            <div className="channel-block">
              <Avatar name={v.channel} size={44} />
              <div className="channel-text">
                <strong>{v.channel} {v.verified && <BadgeCheck size={14} className="verified inline" />}</strong>
                <span>{v.subscribers || 'YouTube channel'}</span>
              </div>
              <button
                type="button"
                className={`subscribe-btn ${subscribed ? 'subscribed' : ''}`}
                onClick={() => toggleSubscribe(v.channel)}
              >
                {subscribed ? 'Subscribed' : 'Subscribe'}
              </button>
            </div>
            <div className="action-buttons">
              <div className="like-group">
                <button type="button" className={isLiked ? 'active' : ''} onClick={() => toggleLike(v)} aria-label="Like">
                  <ThumbsUp size={17} /> {v.likesLabel}
                </button>
                <span className="like-div" />
                <button type="button" className={isDisliked ? 'active' : ''} onClick={() => toggleDislike(v)} aria-label="Dislike">
                  <ThumbsDown size={17} />
                </button>
              </div>
              <button type="button" className="pill-btn" onClick={() => shareVideo(v)}><Share2 size={16} /> Share</button>
              <button type="button" className="pill-btn premium-dl" onClick={() => handleDownload(v)}>
                <Download size={16} /> {v.source === 'direct' ? 'Download MP4' : 'Download'}
              </button>
              <button
                type="button" className={`pill-btn ${inLater ? 'active' : ''}`}
                onClick={() => { toggleInList(watchLater, setWatchLater, v.id); showToast(inLater ? 'Removed from Watch Later' : 'Saved to Watch Later'); }}
              >
                <Bookmark size={16} /> {inLater ? 'Saved' : 'Save'}
              </button>
              <button type="button" className="pill-btn" onClick={playNext}><RotateCw size={16} /> Next</button>
            </div>
          </div>

          <div className={`description-box ${descOpen ? 'open' : ''}`} onClick={() => !descOpen && setDescOpen(true)} role="button" tabIndex={0}
            onKeyDown={(e) => { if (e.key === 'Enter') setDescOpen(!descOpen); }}>
            <div className="desc-meta">
              <strong>{v.viewsLabel}</strong><span>{v.age}</span>
              {(v.tags || []).map((t) => <span key={t} className="tag">#{t}</span>)}
            </div>
            <p>{v.description}</p>
            {v.source === 'direct' && (
              <p className="desc-note"><Download size={13} /> Openly-licensed MP4 — use Download MP4 above for a free offline copy on this device.</p>
            )}
            <button type="button" className="collapse-btn" onClick={(e) => { e.stopPropagation(); setDescOpen(!descOpen); }}>
              {descOpen ? 'Show less' : '…more'} <ChevronDown size={14} className={descOpen ? 'flip' : ''} />
            </button>
          </div>

          <section className="comments">
            <div className="comments-head">
              <h2>{comments.length + 128} Comments</h2>
              <span className="sort-hint">Sort by Top <ChevronDown size={14} /></span>
            </div>
            <div className="comment-compose">
              <Avatar name={profileName} size={38} />
              <div className="compose-box">
                <input
                  value={commentText}
                  placeholder="Add a comment…"
                  onChange={(e) => setCommentText(e.target.value)}
                  onFocus={() => setCommentFocused(true)}
                  onKeyDown={(e) => { if (e.key === 'Enter' && commentText.trim()) submitComment(); }}
                />
                {(commentFocused || commentText) && (
                  <div className="compose-actions">
                    <button type="button" className="btn-ghost" onClick={() => { setCommentText(''); setCommentFocused(false); }}>Cancel</button>
                    <button type="button" className="btn-primary small" disabled={!commentText.trim()} onClick={submitComment}>Comment</button>
                  </div>
                )}
              </div>
            </div>
            {comments.map((c) => (
              <div key={c.key} className="comment">
                <span className="avatar" style={{ width: 38, height: 38, background: c.color || channelColor(c.user) }}>{initials(c.user.replace('@', ''))}</span>
                <div>
                  <div className="comment-meta"><strong>{c.user}</strong><span>{c.time}</span></div>
                  <p>{c.text}</p>
                  <div className="comment-actions">
                    <button type="button" className={c.liked ? 'active' : ''}
                      onClick={() => setLikedComments((arr) => arr.includes(c.key) ? arr.filter((x) => x !== c.key) : [...arr, c.key])}>
                      <ThumbsUp size={14} /> {c.likesLabel}
                    </button>
                    <button type="button" aria-label="Dislike comment"><ThumbsDown size={14} /></button>
                    <button type="button" className="reply-btn">Reply</button>
                  </div>
                </div>
              </div>
            ))}
          </section>
        </div>

        <aside className="upnext">
          <div className="upnext-head">
            <strong>Up next</strong>
            <label className="autoplay-wrap">
              <span>Autoplay</span>
              <Toggle on={autoplay} onChange={setAutoplay} label="Autoplay next video" />
            </label>
          </div>
          <div className="upnext-list">
            {upNext.slice(0, 14).map(renderVideoRow)}
          </div>
        </aside>
      </div>
    );
  }

  // ---------- shorts ----------
  function renderShorts() {
    return (
      <div className="shorts-wrap" ref={shortsWrapRef}>
        {shortsList.map((v) => {
          const active = activeShortId === v.id;
          const isLiked = liked.includes(v.id);
          return (
            <section key={v.id} className="short-slide" data-short-id={v.id}>
              <div className="short-frame">
                {v.source === 'youtube' ? (
                  active ? (
                    <div className="short-yt-crop">
                      <iframe
                        src={`https://www.youtube-nocookie.com/embed/${v.ytId}?autoplay=1&mute=1&rel=0&modestbranding=1&playsinline=1&loop=1&playlist=${v.ytId}`}
                        title={v.title}
                        allow="accelerometer; autoplay; encrypted-media; picture-in-picture; fullscreen"
                        allowFullScreen
                      />
                    </div>
                  ) : (
                    <img className="short-poster" src={v.thumbnail} alt="" loading="lazy"
                      onError={(e) => { e.currentTarget.src = `https://picsum.photos/seed/${v.id}/360/640`; }} />
                  )
                ) : (
                  <DirectVideo
                    video={v}
                    autoPlay={active}
                    mutedStart={shortsMuted}
                    controls={false}
                    showUnmute={false}
                    startAt={v.startAt || 0}
                    loopFrom={v.startAt || 0}
                    preload={active ? 'auto' : 'metadata'}
                    className="player-video short-video"
                  />
                )}
                <button type="button" className="short-mute" aria-label={shortsMuted ? 'Unmute' : 'Mute'} onClick={() => setShortsMuted(!shortsMuted)}>
                  {shortsMuted ? <VolumeX size={18} /> : <Volume2 size={18} />}
                </button>
                <div className="short-info">
                  <div className="short-channel">
                    <Avatar name={v.channel} size={32} />
                    <span>@{slugify(v.channel)}</span>
                    <button type="button" className="subscribe-btn small light" onClick={() => toggleSubscribe(v.channel)}>
                      {subscriptions.includes(v.channel) ? 'Subscribed' : 'Subscribe'}
                    </button>
                  </div>
                  <p>{v.title}</p>
                </div>
                <div className="short-rail">
                  <div className="rail-item">
                    <button type="button" className={isLiked ? 'active' : ''} aria-label="Like Short" onClick={() => toggleLike(v)}><ThumbsUp size={21} /></button>
                    <span>{v.likesLabel}</span>
                  </div>
                  <div className="rail-item">
                    <button type="button" aria-label="Dislike Short" onClick={() => toggleDislike(v)}><ThumbsDown size={21} /></button>
                    <span>Dislike</span>
                  </div>
                  <div className="rail-item">
                    <button type="button" aria-label="Comments" onClick={() => showToast('Comments for Shorts open on the full video page.')}><MessagesSquare size={21} /></button>
                    <span>{commentsMap[v.id]?.length || 0}</span>
                  </div>
                  <div className="rail-item">
                    <button type="button" aria-label="Share Short" onClick={() => shareVideo(v)}><Share2 size={21} /></button>
                    <span>Share</span>
                  </div>
                  <div className="rail-item">
                    <button type="button" aria-label="Download Short (MP4)" onClick={() => handleDownload(v)}><Download size={21} /></button>
                    <span>MP4</span>
                  </div>
                </div>
              </div>
            </section>
          );
        })}
        {!shortsList.length && (
          <EmptyState icon={Zap} title="No Shorts yet" text="Shorts appear here from the direct-video library." actionLabel="Go Home" onAction={() => navigate('home')} />
        )}
      </div>
    );
  }

  // ---------- premium ----------
  function renderPremium() {
    const features = [
      { icon: EyeOff, title: 'Ad-free interface', text: 'No sponsored slots, no interruptions in the SubhuTube player and feed — ever. ₹0.' },
      { icon: Headphones, title: 'Background play', text: 'Send any direct video to audio-only mode and keep listening while you browse the app.' },
      { icon: Download, title: 'Free MP4 downloads', text: 'Every direct / creator-owned video downloads in full MP4 with a live progress bar. Saved to your device, yours offline.' },
      { icon: Minimize, title: 'Miniplayer & PiP', text: 'Shrink playback into a floating miniplayer, or pop it into picture-in-picture over other apps.' },
      { icon: Zap, title: 'Shorts, unlimited', text: 'Full-screen vertical Shorts with like, share and one-tap MP4 download on every clip.' },
      { icon: Crown, title: 'Premium library', text: 'Liked videos, Watch Later, History, Subscriptions and Downloads — all synced to this device, no account needed.' },
    ];
    const rows = [
      ['Ads & sponsored slots', 'Yes', 'None in our UI or player'],
      ['Background / audio play', 'Premium only', 'Included free'],
      ['Miniplayer & PiP', 'Premium only', 'Included free'],
      ['Download videos', 'Premium, in-app only', 'Free MP4 for direct & creator-owned files'],
      ['Shorts', 'Yes', 'Yes — with MP4 download'],
      ['Price', '₹119/month+', '₹0 forever'],
    ];
    const faqs = [
      ['Is SubhuTube Premium really free?', 'Yes. There is no checkout and no trial expiring later — Premium features are switched on for this device (and every visitor to the deployed site) at ₹0. Development is supported by the project owner, not by ads.'],
      ['Can I download any YouTube video?', 'YouTube\'s terms only allow downloading through YouTube\'s own Premium feature, so SubhuTube never rips YouTube streams. Instead: all direct MP4s (openly-licensed films and any link you add of your own/licensed content) download free. For YouTube videos, the Download button saves the thumbnail, a downloadable info file, and an offline bookmark.'],
      ['Will YouTube videos show ads in the embed?', 'YouTube videos play through the official embedded player, so YouTube may occasionally show its own platform ads inside that player — no third-party app can legally remove those. SubhuTube itself adds zero ad slots, and our direct-MP4 library is 100% ad-free.'],
      ['Where do downloads go?', 'Your browser\'s standard Downloads folder on this device, and a record is kept on the Downloads tab here (title, format, size, date) so you can re-download or remove entries anytime.'],
    ];
    return (
      <div className="premium-page">
        <section className="premium-hero">
          <div className="premium-crown"><Crown size={38} /></div>
          <p className="premium-eyebrow">SUBHUTUBE PREMIUM</p>
          <h1>All of Premium.<br /><span className="grad-text">₹0. Forever.</span></h1>
          <p className="premium-sub">The full premium-style experience — ad-free interface, background play, miniplayer, PiP and free downloads for direct videos — without the subscription.</p>
          {premium ? (
            <div className="premium-active"><BadgeCheck size={19} /> Premium active on this device — ₹0 plan</div>
          ) : (
            <button type="button" className="btn-premium" onClick={() => { setPremium(true); showToast('Welcome to SubhuTube Premium — free forever'); }}>
              <Crown size={18} /> Activate Premium free
            </button>
          )}
          <div className="hero-stats">
            <span><strong>₹0</strong> forever</span><span><strong>0</strong> ad slots</span><span><strong>MP4</strong> downloads</span><span><strong>∞</strong> Shorts</span>
          </div>
        </section>

        <section className="feature-grid">
          {features.map((f) => (
            <div key={f.title} className="feature-card">
              <div className="feature-icon"><f.icon size={22} /></div>
              <h3>{f.title}</h3>
              <p>{f.text}</p>
            </div>
          ))}
        </section>

        <section className="compare-card">
          <h2>Free YouTube vs SubhuTube Premium</h2>
          <div className="compare-table">
            <div className="compare-row head"><span>Feature</span><span>YouTube (free)</span><span>SubhuTube Premium</span></div>
            {rows.map(([a, b, c]) => (
              <div key={a} className="compare-row"><span>{a}</span><span className="dim">{b}</span><span className="good">{c}</span></div>
            ))}
          </div>
          <p className="legal-note">
            SubhuTube is an independent project and is not affiliated with YouTube or Google.
            YouTube videos play through the official embed player. Downloads are provided only for
            direct files and content you own or are licensed to download.
          </p>
        </section>

        <section className="faq-card">
          <h2>Questions, answered honestly</h2>
          {faqs.map(([q, a], i) => (
            <div key={q} className="faq-item">
              <button type="button" className="faq-q" onClick={() => setFaqOpen(faqOpen === i ? -1 : i)} aria-expanded={faqOpen === i}>
                {q} <ChevronDown size={17} className={faqOpen === i ? 'flip' : ''} />
              </button>
              {faqOpen === i && <p className="faq-a">{a}</p>}
            </div>
          ))}
        </section>
      </div>
    );
  }

  // ---------- downloads ----------
  function renderDownloads() {
    const files = downloads.filter((d) => d.kind === 'file');
    const totalSize = downloads.reduce((s, d) => s + (d.size || 0), 0);
    return (
      <div className="page-wrap">
        <div className="page-head">
          <div>
            <h1><Download size={26} className="head-icon" /> Downloads</h1>
            <p>{downloads.length} saved item{downloads.length === 1 ? '' : 's'} • {formatBytes(totalSize)} downloaded • files live in your device Downloads folder</p>
          </div>
          <button type="button" className="btn-primary" onClick={() => setUploadOpen(true)}><Plus size={16} /> Add a video link</button>
        </div>
        <div className="stat-row">
          <div className="stat-card"><strong>{files.length}</strong><span>MP4 files on device</span></div>
          <div className="stat-card"><strong>{downloads.length - files.length}</strong><span>Offline bookmarks</span></div>
          <div className="stat-card"><strong>{formatBytes(totalSize)}</strong><span>Total downloaded</span></div>
          <div className="stat-card premium-stat"><Crown size={18} /><span>Premium downloads: <b>Unlimited • ₹0</b></span></div>
        </div>
        {!downloads.length ? (
          <EmptyState icon={Download} title="No downloads yet" text="Open any MP4 video and tap Download MP4 — or tap Download on a YouTube video to save a thumbnail and offline bookmark."
            actionLabel="Browse videos" onAction={() => navigate('home')} />
        ) : (
          <div className="download-list">
            {downloads.map((d) => {
              const video = byId[d.videoId];
              return (
                <div key={d.uid} className="download-item">
                  {video ? (
                    <button type="button" className="dl-thumb" onClick={() => openVideo(video)} aria-label={d.title}>
                      {video.source === 'direct'
                        ? <video src={video.src} poster={video.thumbnail} preload="metadata" muted playsInline />
                        : <ThumbImage video={video} />}
                      <span className="row-play"><Play size={16} fill="currentColor" /></span>
                    </button>
                  ) : (
                    <div className="dl-thumb placeholder"><Video size={20} /></div>
                  )}
                  <div className="dl-info">
                    <strong>{d.title}</strong>
                    <span>{d.channel} • {d.format} • {d.kind === 'file' ? 'Saved to device' : 'Bookmark'} • {formatDate(d.date)}</span>
                    <span className="dl-size">{d.size ? formatBytes(d.size) : 'Streams online'}</span>
                  </div>
                  <div className="dl-actions">
                    {video && d.kind === 'file' && video.source === 'direct' && (
                      <button type="button" className="pill-btn" onClick={() => handleDownload(video)}><Download size={15} /> Re-download</button>
                    )}
                    {video && (
                      <button type="button" className="pill-btn" onClick={() => openVideo(video)}><Play size={15} /> Play</button>
                    )}
                    <button type="button" className="icon-btn" aria-label="Remove download record"
                      onClick={() => { setDownloads(downloads.filter((x) => x.uid !== d.uid)); showToast('Removed from Downloads'); }}>
                      <Trash2 size={17} />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    );
  }

  // ---------- settings ----------
  function renderSettings() {
    return (
      <div className="page-wrap narrow">
        <div className="page-head"><h1><Settings size={26} className="head-icon" /> Settings</h1></div>

        <section className="settings-card">
          <h2>Profile</h2>
          <div className="field-row">
            <label>Display name
              <input value={settingsName} onChange={(e) => setSettingsName(e.target.value)} placeholder="Your name" />
            </label>
            <label>Email (local only)
              <input value={settingsEmail} onChange={(e) => setSettingsEmail(e.target.value)} placeholder="you@example.com" />
            </label>
          </div>
          <button type="button" className="btn-primary" onClick={() => { setProfileName(settingsName.trim() || 'Subhadip'); setProfileEmail(settingsEmail.trim()); save('profileName', settingsName.trim() || 'Subhadip'); save('profileEmail', settingsEmail.trim()); showToast('Profile saved on this device'); }}>
            Save profile
          </button>
          <p className="hint">Your name and email never leave this browser — there is no SubhuTube server account.</p>
        </section>

        <section className="settings-card">
          <h2>Playback</h2>
          {[
            ['Autoplay next video', 'Automatically play the next Up Next video when one ends.', autoplay, setAutoplay],
            ['Data saver', 'Prefer smaller previews and lower-bandwidth artwork on this device.', dataSaver, setDataSaver],
            ['Reduce motion', 'Calms animations and transitions across the app.', reduceMotion, setReduceMotion],
          ].map(([title, text, val, setter]) => (
            <div key={title} className="setting-row">
              <div><strong>{title}</strong><span>{text}</span></div>
              <Toggle on={val} onChange={(v) => { setter(v); showToast(`${title}: ${v ? 'On' : 'Off'}`); }} label={title} />
            </div>
          ))}
          <div className="setting-row">
            <div><strong>Premium plan</strong><span>Ad-free UI, background play, miniplayer, PiP and free MP4 downloads.</span></div>
            <span className={`plan-pill ${premium ? 'on' : ''}`}>{premium ? 'Premium • ₹0 active' : 'Free'}</span>
          </div>
          <button type="button" className="btn-ghost" onClick={() => navigate('premium')}>View Premium details <ChevronRight size={15} /></button>
        </section>

        <section className="settings-card">
          <h2>Live YouTube search (optional)</h2>
          <p className="hint">
            Without a key, search covers the built-in library. Add a free YouTube Data API v3 key and search
            becomes live across all of YouTube — results still play here through the official embed.
            The key is stored only in this browser. Get one at{' '}
            <a href="https://console.cloud.google.com/apis/library/youtube.googleapis.com" target="_blank" rel="noreferrer">Google Cloud Console</a>.
          </p>
          <div className="field-row">
            <label className="grow">YouTube Data API key
              <input type="password" value={settingsKey} onChange={(e) => setSettingsKey(e.target.value)} placeholder="AIza…" autoComplete="off" />
            </label>
          </div>
          <div className="btn-row">
            <button type="button" className="btn-primary" onClick={() => { setYtKey(settingsKey.trim()); save('ytKey', settingsKey.trim()); showToast(settingsKey.trim() ? 'API key saved — search is now live' : 'API key cleared — using library search'); }}>Save key</button>
            <button type="button" className="btn-ghost" onClick={() => { setSettingsKey(''); setYtKey(''); save('ytKey', ''); showToast('API key cleared'); }}>Clear key</button>
          </div>
        </section>

        <section className="settings-card">
          <h2>Verify playback — can every video play?</h2>
          <p className="hint">
            Runs a real test in this browser, on your network: every MP4 is loaded and decode-checked,
            every YouTube video is checked that it allows embedding. Results update live, video by video.
          </p>
          <div className="btn-row" style={{ marginBottom: verifyResults ? 14 : 0 }}>
            <button type="button" className="btn-primary" onClick={runVerify} disabled={verifying}>
              <CirclePlay size={16} /> {verifying ? 'Verifying…' : 'Verify all videos now'}
            </button>
            {verifyResults && !verifying && (
              <span className="verify-summary">
                {verifyResults.filter((r) => r.ok).length}/{verifyResults.length} playable
              </span>
            )}
          </div>
          {verifyResults && (
            <div className="verify-list">
              {verifyResults.map((r) => (
                <div key={r.id} className={`verify-row ${r.ok ? 'ok' : 'fail'}`}>
                  <span className="verify-badge">{r.ok ? '✓ Plays' : '✗ Failed'}</span>
                  <div className="verify-text">
                    <strong>{r.title}</strong>
                    <span>{r.detail}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

        <section className="settings-card danger">
          <h2>Your data on this device</h2>
          <p className="hint">History, likes, subscriptions, downloads list, comments and settings are stored locally in this browser only.</p>
          {!confirmClear ? (
            <button type="button" className="btn-danger" onClick={() => setConfirmClear(true)}><Trash2 size={16} /> Clear all local data</button>
          ) : (
            <div className="confirm-box">
              <span>Delete watch history, likes, subscriptions, downloads list and settings from this browser?</span>
              <div className="btn-row">
                <button type="button" className="btn-danger" onClick={() => {
                  Object.keys(localStorage).filter((k) => k.startsWith('subhutube:')).forEach((k) => localStorage.removeItem(k));
                  setHistoryList([]); setLiked([]); setDisliked([]); setWatchLater([]); setDownloads([]);
                  setCustomVideos([]); setCommentsMap({}); setHiddenIds([]); setSubscriptions([]);
                  setProfileName('Subhadip'); setSettingsName('Subhadip'); setPremium(true);
                  setConfirmClear(false);
                  showToast('Local data cleared');
                }}>Yes, clear everything</button>
                <button type="button" className="btn-ghost" onClick={() => setConfirmClear(false)}>Keep my data</button>
              </div>
            </div>
          )}
        </section>

        <p className="version-line">SubhuTube Premium v1.0.0 • React + Vite • Not affiliated with YouTube or Google</p>
      </div>
    );
  }

  // ---------- generic list views ----------
  const LIST_VIEWS = {
    history: { title: 'Watch History', icon: History, ids: historyList, emptyTitle: 'Videos you watch will show up here', emptyText: 'Your watch history lives only on this device.' },
    watchlater: { title: 'Watch Later', icon: Clock, ids: watchLater, emptyTitle: 'Nothing saved for later yet', emptyText: 'Tap Save on any video, or “Save to Watch Later” from a card menu.' },
    liked: { title: 'Liked Videos', icon: Heart, ids: liked, emptyTitle: 'Videos you like will live here', emptyText: 'Smash that thumbs-up and your personal playlist builds itself.' },
    subscriptions: { title: 'Subscriptions', icon: Users, ids: null, emptyTitle: 'Channels you subscribe to will show here', emptyText: 'Subscribe to a channel and its latest videos land right here.' },
    yourvideos: { title: 'Your Videos', icon: Video, ids: customVideos.map((v) => v.id), emptyTitle: 'No uploads yet', emptyText: 'Paste a YouTube link or a direct MP4 (your own or licensed content) to add it to your library.' },
  };

  function renderListView(kind) {
    const cfg = LIST_VIEWS[kind];
    const Icon = cfg.icon;
    let videos;
    if (kind === 'subscriptions') {
      videos = allVideos.filter((v) => subscriptions.includes(v.channel));
    } else {
      videos = (cfg.ids || []).map((id) => byId[id]).filter(Boolean);
    }
    return (
      <div className="page-wrap">
        <div className="page-head">
          <div>
            <h1><Icon size={26} className="head-icon" /> {cfg.title}</h1>
            <p>{videos.length} video{videos.length === 1 ? '' : 's'}</p>
          </div>
          {kind === 'history' && videos.length > 0 && (
            <button type="button" className="btn-ghost danger-text" onClick={() => { setHistoryList([]); showToast('Watch history cleared'); }}>
              <Trash2 size={16} /> Clear all history
            </button>
          )}
          {kind === 'yourvideos' && (
            <button type="button" className="btn-primary" onClick={() => setUploadOpen(true)}><Upload size={16} /> Add a video</button>
          )}
        </div>
        {kind === 'subscriptions' && (
          <div className="channel-strip">
            {channels.map((c) => (
              <div key={c.name} className="channel-chip-card">
                <Avatar name={c.name} size={52} />
                <strong>{c.name}</strong>
                <span>{c.subs}</span>
                <button type="button" className={`subscribe-btn small ${subscriptions.includes(c.name) ? 'subscribed' : ''}`}
                  onClick={() => toggleSubscribe(c.name)}>
                  {subscriptions.includes(c.name) ? 'Subscribed' : 'Subscribe'}
                </button>
              </div>
            ))}
          </div>
        )}
        {videos.length
          ? renderGrid(videos, false)
          : <EmptyState icon={Icon} title={cfg.emptyTitle} text={cfg.emptyText}
              actionLabel={kind === 'yourvideos' ? 'Add a video' : 'Browse videos'}
              onAction={kind === 'yourvideos' ? () => setUploadOpen(true) : () => navigate('home')} />}
      </div>
    );
  }

  function renderLibrary() {
    const counts = [
      { icon: History, label: 'History', count: historyList.length, go: 'history' },
      { icon: Clock, label: 'Watch Later', count: watchLater.length, go: 'watchlater' },
      { icon: Heart, label: 'Liked videos', count: liked.length, go: 'liked' },
      { icon: Download, label: 'Downloads', count: downloads.length, go: 'downloads' },
      { icon: SquarePlay, label: 'Your Videos', count: customVideos.length, go: 'yourvideos' },
      { icon: Users, label: 'Subscriptions', count: subscriptions.length, go: 'subscriptions' },
    ];
    const section = (title, ids, go) => {
      const vids = ids.map((id) => byId[id]).filter(Boolean).slice(0, 4);
      if (!vids.length) return null;
      return (
        <section className="lib-section" key={title}>
          <div className="lib-section-head">
            <h2>{title}</h2>
            <button type="button" className="btn-ghost" onClick={() => navigate(go)}>View all <ChevronRight size={15} /></button>
          </div>
          {renderGrid(vids, false)}
        </section>
      );
    };
    return (
      <div className="page-wrap">
        <div className="library-head">
          <Avatar name={profileName} size={84} />
          <div>
            <h1>{profileName}</h1>
            <p>@{slugify(profileName)} • {historyList.length} watched • {subscriptions.length} subscriptions</p>
            <span className="premium-inline"><Crown size={14} /> SubhuTube Premium • ₹0 plan active</span>
          </div>
          <button type="button" className="btn-ghost" onClick={() => navigate('premium')}>Premium page</button>
        </div>
        <div className="lib-tiles">
          {counts.map((c) => (
            <button key={c.label} type="button" className="lib-tile" onClick={() => navigate(c.go)}>
              <c.icon size={22} />
              <strong>{c.label}</strong>
              <span>{c.count} item{c.count === 1 ? '' : 's'}</span>
            </button>
          ))}
        </div>
        {section('History', historyList, 'history')}
        {section('Watch Later', watchLater, 'watchlater')}
        {section('Liked videos', liked, 'liked')}
        <section className="lib-section">
          <div className="lib-section-head">
            <h2>Downloads</h2>
            <button type="button" className="btn-ghost" onClick={() => navigate('downloads')}>Open Downloads <ChevronRight size={15} /></button>
          </div>
          {downloads.length ? (
            <div className="download-list compact">
              {downloads.slice(0, 4).map((d) => (
                <div key={d.uid} className="download-item">
                  <div className="dl-thumb placeholder"><Download size={18} /></div>
                  <div className="dl-info"><strong>{d.title}</strong><span>{d.format} • {d.size ? formatBytes(d.size) : 'Bookmark'} • {formatDate(d.date)}</span></div>
                </div>
              ))}
            </div>
          ) : <p className="hint pad">No downloads yet — MP4s you download will appear here and in your device Downloads folder.</p>}
        </section>
        {!historyList.length && !watchLater.length && !liked.length && !downloads.length && (
          <EmptyState icon={Library} title="Your library is empty — for now" text="Watch a video, tap Like or Save, download an MP4 — everything collects right here."
            actionLabel="Start watching" onAction={() => navigate('home')} />
        )}
      </div>
    );
  }

  function renderHome() {
    return (
      <div className="page-wrap">
        {premium && !bannerDismissed && (
          <section className="premium-banner">
            <div className="banner-crown"><Crown size={26} /></div>
            <div className="banner-text">
              <strong>SubhuTube Premium is active — and it's free</strong>
              <p>Ad-free interface • Background play • Miniplayer & PiP • Free MP4 downloads for direct videos • Unlimited Shorts</p>
            </div>
            <button type="button" className="btn-premium small" onClick={() => navigate('premium')}>View Premium</button>
            <button type="button" className="icon-btn" aria-label="Dismiss" onClick={() => setBannerDismissed(true)}><X size={17} /></button>
          </section>
        )}
        <div className="chips-row" role="tablist" aria-label="Categories">
          {CATEGORIES.map((c) => (
            <button
              key={c} type="button" role="tab" aria-selected={category === c}
              className={`chip ${category === c ? 'active' : ''}`}
              onClick={() => setCategory(c)}
            >
              {c}
            </button>
          ))}
        </div>
        {homeVideos.length
          ? renderGrid(homeVideos, false)
          : (
            <EmptyState icon={Search} title={`Nothing in “${category}” yet`} text="Try another category — new direct MP4s you add via Upload will also show up here."
              actionLabel="Show everything" onAction={() => setCategory('All')} />
          )}
      </div>
    );
  }

  function renderSearch() {
    return (
      <div className="page-wrap narrow-list">
        <div className="search-head">
            <h1>{query ? <>Results for “<span className="grad-text">{query}</span>”</> : 'Search'}</h1>
          {searching && <span className="searching-note">Searching YouTube live…</span>}
          {apiNotice && !searching && <span className="searching-note">{apiNotice}</span>}
          {!apiNotice && !ytKey && <span className="searching-note">Library search — add a free YouTube Data API key in Settings for live YouTube-wide search.</span>}
        </div>
        {searchResults.length
          ? <div className="row-list">{searchResults.map(renderVideoRow)}</div>
          : !searching && (
            <EmptyState icon={Search} title="No matches found" text="Try different keywords — or paste a full YouTube / MP4 link into the search box to open it directly."
              actionLabel="Browse the library" onAction={() => navigate('home')} />
          )}
      </div>
    );
  }

  // ---------- sidebar ----------
  const SIDE_MAIN = [
    { icon: House, label: 'Home', go: 'home' },
    { icon: Zap, label: 'Shorts', go: 'shorts' },
    { icon: Users, label: 'Subscriptions', go: 'subscriptions' },
  ];
  const SIDE_YOU = [
    { icon: History, label: 'History', go: 'history' },
    { icon: Clock, label: 'Watch Later', go: 'watchlater' },
    { icon: Heart, label: 'Liked videos', go: 'liked' },
    { icon: Download, label: 'Downloads', go: 'downloads' },
    { icon: SquarePlay, label: 'Your Videos', go: 'yourvideos' },
    { icon: Library, label: 'Library', go: 'library' },
  ];
  const SIDE_EXPLORE = [
    { icon: Flame, label: 'Trending', cat: 'All' },
    { icon: Music, label: 'Music', cat: 'Music' },
    { icon: Gamepad2, label: 'Gaming', cat: 'Tech' },
    { icon: Newspaper, label: 'News', cat: 'Live' },
    { icon: Trophy, label: 'Sports', cat: 'Ambient' },
    { icon: Lightbulb, label: 'Learning', cat: 'Study' },
    { icon: Clapperboard, label: 'Movies', cat: 'Movies' },
    { icon: Radio, label: 'Live', cat: 'Live' },
  ];

  function sideItem(icon, label, active, onClick) {
    return (
      <button key={label} type="button" className={`side-item ${active ? 'active' : ''}`} onClick={onClick} title={label}>
        {typeof icon === 'string' ? null : (() => { const I = icon; return <I size={21} />; })()}
        <span>{label}</span>
        {label === 'Downloads' && downloads.length > 0 && <span className="side-count">{downloads.length}</span>}
      </button>
    );
  }

  function renderSidebarContent() {
    return (
      <>
        <nav className="side-group">
          {SIDE_MAIN.map((s) => sideItem(s.icon, s.label, view === s.go && !(s.go === 'home' && view === 'watch'), () => navigate(s.go)))}
        </nav>
        <div className="side-div" />
        <nav className="side-group">
          <div className="side-heading">You <ChevronRight size={14} /></div>
          {SIDE_YOU.map((s) => sideItem(s.icon, s.label, view === s.go, () => navigate(s.go)))}
        </nav>
        <div className="side-div" />
        <nav className="side-group">
          <div className="side-heading">Explore</div>
          {SIDE_EXPLORE.map((s) => sideItem(s.icon, s.label, view === 'home' && category === s.cat, () => { setCategory(s.cat); navigate('home'); }))}
        </nav>
        <div className="side-div" />
        <nav className="side-group">
          <button type="button" className="side-item premium-item" onClick={() => navigate('premium')} title="Premium">
            <Crown size={21} /><span>Premium</span><span className="premium-free">FREE</span>
          </button>
          {sideItem(Settings, 'Settings', view === 'settings', () => navigate('settings'))}
        </nav>
        <p className="side-foot">SubhuTube Premium v1.0.0<br />Free forever • No ad slots<br />Not affiliated with YouTube</p>
      </>
    );
  }

  function renderCollapsedSidebar() {
    const items = [
      { icon: House, label: 'Home', go: 'home' },
      { icon: Zap, label: 'Shorts', go: 'shorts' },
      { icon: Users, label: 'Subs', go: 'subscriptions' },
      { icon: Library, label: 'You', go: 'library' },
      { icon: Download, label: 'Downloads', go: 'downloads' },
    ];
    return (
      <nav>
        {items.map((s) => {
          const I = s.icon;
          return (
            <button key={s.label} type="button" className={`rail-item-btn ${view === s.go ? 'active' : ''}`} onClick={() => navigate(s.go)} title={s.label}>
              <I size={21} /><span>{s.label}</span>
            </button>
          );
        })}
      </nav>
    );
  }

  function onMenuClick() {
    if (window.innerWidth >= 1100) setSidebarCollapsed((c) => !c);
    else setMobileSidebar(true);
  }

  // ---------- modals ----------
  function renderUploadModal() {
    if (!uploadOpen) return null;
    return (
      <div className="modal-backdrop" onClick={() => setUploadOpen(false)}>
        <div className="modal card-pop" role="dialog" aria-label="Add a video" onClick={(e) => e.stopPropagation()}>
          <div className="modal-head">
            <h2><Upload size={20} /> Add a video</h2>
            <button type="button" className="icon-btn" aria-label="Close" onClick={() => setUploadOpen(false)}><X size={19} /></button>
          </div>
          <form onSubmit={submitUpload}>
            <label className="field">Video link
              <input name="url" placeholder="https://www.youtube.com/watch?v=…  or  https://…/your-video.mp4" required autoFocus />
            </label>
            <label className="field">Title (optional)
              <input name="title" placeholder="Give it a title — auto-filled from the link if blank" />
            </label>
            <label className="field">Category
              <select name="category" defaultValue="Tech">
                {CATEGORIES.filter((c) => c !== 'All').map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
            </label>
            {uploadError && <p className="form-error">{uploadError}</p>}
            <p className="hint">
              YouTube links play through the official embed. Direct <b>.mp4/.webm</b> links play in the ad-free
              SubhuTube player with full download, PiP and background play — only add files you own or are licensed to share.
            </p>
            <div className="modal-actions">
              <button type="button" className="btn-ghost" onClick={() => setUploadOpen(false)}>Cancel</button>
              <button type="submit" className="btn-primary"><Plus size={16} /> Add video</button>
            </div>
          </form>
        </div>
      </div>
    );
  }

  function renderDownloadModal() {
    const v = downloadTarget;
    if (!v) return null;
    return (
      <div className="modal-backdrop" onClick={() => setDownloadTarget(null)}>
        <div className="modal card-pop" role="dialog" aria-label="Download options" onClick={(e) => e.stopPropagation()}>
          <div className="modal-head">
            <h2><Download size={20} /> Download</h2>
            <button type="button" className="icon-btn" aria-label="Close" onClick={() => setDownloadTarget(null)}><X size={19} /></button>
          </div>
          <div className="dl-modal-video">
            <img src={v.thumbnail} alt="" onError={(e) => { e.currentTarget.src = `https://picsum.photos/seed/${v.id}/320/180`; }} />
            <div><strong>{v.title}</strong><span>{v.channel}</span></div>
          </div>
          <p className="hint">
            This is a YouTube video. YouTube&apos;s terms reserve full-video downloads for YouTube Premium inside
            YouTube&apos;s own apps, so SubhuTube doesn&apos;t copy YouTube streams. Premium downloads here are instant
            for every <b>direct MP4</b> in the library — and for YouTube videos you can grab the options below:
          </p>
          <div className="dl-options">
            <button type="button" className="dl-option" onClick={() => downloadThumbnail(v)}>
              <span className="dl-option-icon"><Video size={19} /></span>
              <span><strong>Download thumbnail</strong><small>Full-size artwork as a JPG on this device</small></span>
            </button>
            <button type="button" className="dl-option" onClick={() => saveOfflineBookmark(v)}>
              <span className="dl-option-icon"><Bookmark size={19} /></span>
              <span><strong>Save offline bookmark</strong><small>Find it anytime in Downloads; streams when online</small></span>
            </button>
            <button type="button" className="dl-option" onClick={() => downloadInfo(v)}>
              <span className="dl-option-icon"><Download size={19} /></span>
              <span><strong>Download video details</strong><small>Title, channel, link & description as .txt</small></span>
            </button>
          </div>
          <div className="modal-actions">
            <button type="button" className="btn-ghost" onClick={() => setDownloadTarget(null)}>Close</button>
            <button type="button" className="btn-primary" onClick={() => { setDownloadTarget(null); openVideo(v); }}><Play size={16} /> Watch now</button>
          </div>
        </div>
      </div>
    );
  }

  // ---------- header search box ----------
  function renderSearchBox(idSuffix) {
    return (
      <div className="search-wrap">
        <div className="search-box">
          <Search size={17} className="search-box-icon" />
          <input
            ref={idSuffix === 'main' ? searchRef : undefined}
            value={searchText}
            placeholder="Search — or paste a YouTube / MP4 link"
            onChange={(e) => { setSearchText(e.target.value); setShowSuggest(true); }}
            onFocus={() => setShowSuggest(true)}
            onKeyDown={(e) => { if (e.key === 'Enter') doSearch(searchText); }}
            aria-label="Search"
          />
          {searchText && (
            <button type="button" className="search-clear" aria-label="Clear search" onClick={() => { setSearchText(''); setQuery(''); }}>
              <X size={16} />
            </button>
          )}
        </div>
        <button type="button" className="search-btn" aria-label="Search" onClick={() => doSearch(searchText)}><Search size={19} /></button>
        {showSuggest && suggestions.length > 0 && (
          <div className="suggest-pop" onMouseLeave={() => setShowSuggest(false)}>
            {suggestions.map((s) => (
              <button key={s} type="button" className="suggest-item" onClick={() => doSearch(s)}>
                <Search size={15} /> <span>{s}</span>
              </button>
            ))}
          </div>
        )}
      </div>
    );
  }

  return (
    <div className={`app ${reduceMotion ? 'reduce-motion' : ''} ${sidebarCollapsed ? 'sidebar-collapsed' : ''}`}>
      {/* ================= Header ================= */}
      <header className="topbar">
        <div className="topbar-left">
          <button type="button" className="icon-btn menu-btn" aria-label="Menu" onClick={onMenuClick}><Menu size={21} /></button>
          <button type="button" className="logo" onClick={() => { setCategory('All'); navigate('home'); }} aria-label="SubhuTube home">
            <span className="logo-mark"><Play size={17} fill="#fff" /></span>
            <span className="logo-word">Subhu<span>Tube</span></span>
            <span className="logo-premium">PREMIUM</span>
          </button>
        </div>

        <div className="topbar-center">
          {renderSearchBox('main')}
          <button type="button" className="icon-btn mic-btn" aria-label="Voice search" title="Voice search" onClick={voiceSearch}><Mic size={19} /></button>
        </div>

        <div className="topbar-right">
          <button type="button" className="icon-btn mobile-search-btn" aria-label="Search" onClick={() => setMobileSearch(!mobileSearch)}><Search size={20} /></button>
          <button type="button" className="create-btn" onClick={() => setUploadOpen(true)}><Plus size={18} /> <span>Create</span></button>
          <div className="topbar-menu-wrap">
            <button type="button" className="icon-btn" aria-label="Notifications"
              onClick={() => { setNotifOpen(!notifOpen); setProfileOpen(false); if (!notifOpen) setNotifRead(true); }}>
              <Bell size={20} />
              {!notifRead && <span className="notif-dot" />}
            </button>
            {notifOpen && (
              <>
                <button type="button" className="dropdown-backdrop" aria-label="Close notifications" onClick={() => setNotifOpen(false)} />
                <div className="dropdown notif-dropdown card-pop">
                  <div className="dropdown-head"><strong>Notifications</strong><Bell size={16} /></div>
                  {NOTIFICATIONS.map((n) => {
                    const vid = byId[n.thumb];
                    return (
                      <button key={n.id} type="button" className="notif-item"
                        onClick={() => { setNotifOpen(false); if (vid) openVideo(vid); }}>
                        <Avatar name={n.channel} size={40} />
                        <span className="notif-text"><strong>{n.channel}</strong> {n.text}<small>{n.time}</small></span>
                        {vid && <img className="notif-thumb" src={vid.thumbnail} alt="" onError={(e) => { e.currentTarget.src = `https://picsum.photos/seed/${vid.id}/120/68`; }} />}
                      </button>
                    );
                  })}
                </div>
              </>
            )}
          </div>
          <div className="topbar-menu-wrap">
            <button type="button" className="avatar-btn" aria-label="Account" onClick={() => { setProfileOpen(!profileOpen); setNotifOpen(false); }}>
              <Avatar name={profileName} size={34} />
            </button>
            {profileOpen && (
              <>
                <button type="button" className="dropdown-backdrop" aria-label="Close profile menu" onClick={() => setProfileOpen(false)} />
                <div className="dropdown profile-dropdown card-pop">
                  <div className="profile-head">
                    <Avatar name={profileName} size={44} />
                    <div><strong>{profileName}</strong><span>{profileEmail}</span></div>
                  </div>
                  <div className="profile-premium">
                    <Crown size={17} />
                    <span><strong>{premium ? 'Premium active' : 'Free plan'}</strong><small>₹0 plan • All features unlocked</small></span>
                  </div>
                  <button type="button" className="drop-item" onClick={() => { setProfileOpen(false); navigate('premium'); }}><Crown size={17} /> Premium page</button>
                  <button type="button" className="drop-item" onClick={() => { setProfileOpen(false); navigate('downloads'); }}><Download size={17} /> Downloads <span className="drop-count">{downloads.length}</span></button>
                  <button type="button" className="drop-item" onClick={() => { setProfileOpen(false); setUploadOpen(true); }}><Upload size={17} /> Add a video</button>
                  <button type="button" className="drop-item" onClick={() => { setProfileOpen(false); navigate('settings'); }}><Settings size={17} /> Settings</button>
                  <p className="dropdown-foot">Signed in locally on this device</p>
                </div>
              </>
            )}
          </div>
        </div>
        {mobileSearch && (
          <div className="mobile-search-row">
            {renderSearchBox('mobile')}
            <button type="button" className="icon-btn mic-btn" aria-label="Voice search" onClick={voiceSearch}><Mic size={19} /></button>
          </div>
        )}
      </header>

      {/* ================= Sidebar (desktop) ================= */}
      <aside className={`sidebar ${sidebarCollapsed ? 'collapsed' : ''}`}>
        {sidebarCollapsed ? renderCollapsedSidebar() : renderSidebarContent()}
      </aside>

      {/* ================= Sidebar (mobile drawer) ================= */}
      {mobileSidebar && (
        <>
          <button type="button" className="drawer-backdrop" aria-label="Close menu" onClick={() => setMobileSidebar(false)} />
          <aside className="drawer card-pop">
            <div className="drawer-head">
              <span className="logo-mark"><Play size={15} fill="#fff" /></span>
              <span className="logo-word">Subhu<span>Tube</span></span>
              <button type="button" className="icon-btn" aria-label="Close menu" onClick={() => setMobileSidebar(false)}><X size={19} /></button>
            </div>
            {renderSidebarContent()}
          </aside>
        </>
      )}

      {/* ================= Main ================= */}
      <main className="main">
        {view === 'home' && renderHome()}
        {view === 'watch' && renderWatch()}
        {view === 'shorts' && renderShorts()}
        {view === 'search' && renderSearch()}
        {view === 'premium' && renderPremium()}
        {view === 'downloads' && renderDownloads()}
        {view === 'settings' && renderSettings()}
        {view === 'library' && renderLibrary()}
        {LIST_VIEWS[view] && renderListView(view)}
      </main>

      {/* ================= Mobile bottom nav ================= */}
      <nav className="bottom-nav" aria-label="Primary">
        <button type="button" className={view === 'home' ? 'active' : ''} onClick={() => { setCategory('All'); navigate('home'); }}>
          <House size={21} /><span>Home</span>
        </button>
        <button type="button" className={view === 'shorts' ? 'active' : ''} onClick={() => navigate('shorts')}>
          <Zap size={21} /><span>Shorts</span>
        </button>
        <button type="button" className="bottom-create" aria-label="Create" onClick={() => setUploadOpen(true)}>
          <span className="bottom-create-circle"><Plus size={22} /></span>
        </button>
        <button type="button" className={view === 'subscriptions' ? 'active' : ''} onClick={() => navigate('subscriptions')}>
          <Users size={21} /><span>Subs</span>
        </button>
        <button type="button" className={view === 'library' ? 'active' : ''} onClick={() => navigate('library')}>
          <Library size={21} /><span>You</span>
        </button>
      </nav>

      {renderMiniPlayer()}
      {renderUploadModal()}
      {renderDownloadModal()}

      {/* download progress pills */}
      {Object.entries(progress).map(([id, pct]) => (
        <div key={id} className="progress-pill card-pop">
          <Download size={16} />
          <div className="progress-info">
            <strong>{byId[id]?.title || 'Downloading…'}</strong>
            <div className="progress-track"><span style={{ width: `${pct}%` }} /></div>
          </div>
          <span className="progress-pct">{pct}%</span>
        </div>
      ))}

      {toast && (
        <div className="toast card-pop" role="status">
          <span className="toast-check">✓</span> {toast}
        </div>
      )}
    </div>
  );
}
