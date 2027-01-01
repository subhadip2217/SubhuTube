export function load(key, fallback) {
  try {
    const raw = localStorage.getItem(`subhutube:${key}`);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

export function save(key, value) {
  try {
    localStorage.setItem(`subhutube:${key}`, JSON.stringify(value));
  } catch {
    /* storage full / private mode — fail silently */
  }
}

export function extractYouTubeId(input) {
  if (!input) return null;
  const s = String(input).trim();
  // Bare 11-char ID
  if (/^[A-Za-z0-9_-]{11}$/.test(s)) return s;
  const m = s.match(
    /(?:youtube\.com\/(?:watch\?v=|shorts\/|embed\/|live\/)|youtu\.be\/)([A-Za-z0-9_-]{11})/
  );
  return m ? m[1] : null;
}

export function isDirectVideoUrl(input) {
  if (!input) return false;
  try {
    const u = new URL(String(input).trim());
    return /\.(mp4|webm|mov|m4v)(\?|#|$)/i.test(u.pathname) || u.pathname.endsWith('.mp4');
  } catch {
    return false;
  }
}

export function slugify(text) {
  return String(text || 'video')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .slice(0, 60) || 'video';
}

export function formatBytes(bytes) {
  if (!bytes || Number.isNaN(bytes)) return 'Unknown size';
  const units = ['B', 'KB', 'MB', 'GB'];
  let i = 0;
  let n = bytes;
  while (n >= 1024 && i < units.length - 1) {
    n /= 1024;
    i += 1;
  }
  return `${n.toFixed(i === 0 ? 0 : 1)} ${units[i]}`;
}

export function formatDate(ts) {
  try {
    return new Date(ts).toLocaleDateString(undefined, {
      day: 'numeric', month: 'short', year: 'numeric',
    });
  } catch {
    return '';
  }
}

export function channelColor(channel, palette) {
  if (palette && palette[channel]) return palette[channel];
  let h = 0;
  for (const ch of String(channel || '?')) h = (h * 31 + ch.charCodeAt(0)) % 360;
  return `hsl(${h} 65% 42%)`;
}

export function initials(name) {
  const parts = String(name || '?').trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) return '?';
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return (parts[0][0] + parts[1][0]).toUpperCase();
}

/** Download a remote file to the device with progress callbacks (0–100). */
export async function downloadFile(url, filename, onProgress) {
  const res = await fetch(url, { mode: 'cors' });
  if (!res.ok) throw new Error(`Download failed (${res.status})`);
  const total = Number(res.headers.get('content-length') || 0);
  if (!res.body || !total) {
    const blob = await res.blob();
    triggerSave(URL.createObjectURL(blob), filename);
    if (onProgress) onProgress(100);
    return blob.size;
  }
  const reader = res.body.getReader();
  const chunks = [];
  let received = 0;
  // eslint-disable-next-line no-constant-condition
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    chunks.push(value);
    received += value.length;
    if (onProgress) onProgress(Math.min(100, Math.round((received / total) * 100)));
  }
  const blob = new Blob(chunks);
  triggerSave(URL.createObjectURL(blob), filename);
  return blob.size;
}

export function triggerSave(url, filename) {
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  // Revoke later so the browser has time to start the save.
  setTimeout(() => URL.revokeObjectURL(url), 4000);
}

export function downloadText(filename, text) {
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
  triggerSave(URL.createObjectURL(blob), filename);
}
