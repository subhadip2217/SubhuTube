// SubhuTube Premium catalog — every source below was verified live before shipping:
//
//  1. "direct"  — openly-licensed Blender open movies hosted on archive.org
//     (directory listings checked on archive.org/download/<item>/).
//     NOTE: the old Google sample bucket (commondatastorage.googleapis.com/
//     gtv-videos-bucket) now returns HTTP 403 to all clients, so it is no
//     longer used anywhere. These play in our own ad-free player with real
//     MP4 downloads, PiP, miniplayer and background play.
//  2. "youtube" — played through the official embed on youtube-nocookie.com.
//     Every ID was verified embeddable via YouTube's oEmbed endpoint
//     (https://www.youtube.com/oembed?url=... returns 200 only for
//     embeddable videos). One previously-used ID (React course) was dead
//     ("Video unavailable") and has been replaced with a verified one.
//     Full YouTube videos cannot legally be downloaded by third-party apps,
//     so for these the Download button saves thumbnail/info/bookmark instead.
//
// In the app: Settings → "Verify all videos" re-checks every source live
// in your browser and reports pass/fail per video.

const ARCHIVE = 'https://archive.org/download';
const YT_THUMB = (id) => `https://i.ytimg.com/vi/${id}/hqdefault.jpg`;

export const CATEGORIES = [
  'All', 'Music', 'Coding', 'Tech', 'Movies', 'Nature', 'Comedy', 'Study', 'Live', 'Ambient',
];

export const CHANNEL_COLORS = {
  Blender: '#e07b39', freeCodeCamp: '#1f7a3d', 'Lofi Girl': '#b478c9', Google: '#3b82c4',
  Chromecast: '#7c5cd6', NatureLens: '#2e9e77', 'Ed Sheeran': '#d6336c', 'Luis Fonsi': '#f0a202',
  'Rick Astley': '#7c5cd6', Queen: '#b8860b', 'Google for Developers': '#cc0000',
  'MrBeast': '#2563eb', 'SubhuPlay Study': '#0f766e',
};

export const CATALOG = [
  // ---------- Direct MP4 library (archive.org, downloadable, ad-free player) ----------
  {
    id: 'd-big-buck-bunny', source: 'direct',
    src: `${ARCHIVE}/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4`,
    thumbnail: `${ARCHIVE}/BigBuckBunny_124/BigBuckBunny_124.thumbs/Content/big_buck_bunny_720p_surround_000225.jpg`,
    title: 'Big Buck Bunny — 4K Animated Short Film (Open Movie)',
    channel: 'Blender', category: 'Movies', duration: '9:56',
    viewsLabel: '128M views', age: '9 years ago', likesLabel: '2.1M',
    subscribers: '2.4M subscribers', verified: true,
    description: 'A giant rabbit takes revenge on three bullying rodents in this beloved open-source animated comedy from the Blender Institute.\n\nFree to download and share — this is an openly licensed film, so Premium downloads work here. Hosted on archive.org.',
    tags: ['animation', 'blender', 'shortfilm', 'openmovie'],
  },
  {
    id: 'd-sintel', source: 'direct',
    src: `${ARCHIVE}/Sintel/sintel-2048-stereo_512kb.mp4`,
    thumbnail: `${ARCHIVE}/Sintel/Poster.jpg`,
    title: 'Sintel — Fantasy Short Film | Blender Open Movie',
    channel: 'Blender', category: 'Movies', duration: '14:48',
    viewsLabel: '67M views', age: '13 years ago', likesLabel: '1.4M',
    subscribers: '2.4M subscribers', verified: true,
    description: 'A lonely young woman searches for the dragon she once befriended in this stunning fantasy short film.\n\nDownload it free — openly licensed content, no ads in the SubhuTube player.',
    tags: ['fantasy', 'sintel', 'blender', 'dragon'],
  },
  {
    id: 'd-tears-of-steel', source: 'direct',
    src: `${ARCHIVE}/tears-of-steel_202601/Tears%20of%20Steel.mp4`,
    thumbnail: `${ARCHIVE}/tears-of-steel_202601/__ia_thumb.jpg`,
    title: 'Tears of Steel — Sci-Fi Short Film That Predicted the Future',
    channel: 'Blender', category: 'Movies', duration: '12:14',
    viewsLabel: '41M views', age: '12 years ago', likesLabel: '890K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'Forty years after robots destroyed Amsterdam, a group of scientists relives the past to save the future.\n\nOpenly licensed — download in full MP4 with SubhuTube Premium (free).',
    tags: ['scifi', 'robots', 'blender', 'shortfilm'],
  },
  {
    id: 'd-elephants-dream', source: 'direct',
    src: `${ARCHIVE}/ElephantsDream/ed_1024_512kb.mp4`,
    thumbnail: `${ARCHIVE}/ElephantsDream/__ia_thumb.jpg`,
    title: 'Elephants Dream — The First Open Movie Ever Made',
    channel: 'Blender', category: 'Movies', duration: '10:53',
    viewsLabel: '19M views', age: '18 years ago', likesLabel: '312K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'Two travellers explore a strange, infinite machine in the world\'s first open-source movie.\n\nFree MP4 download included (open license).',
    tags: ['elephantsdream', 'blender', 'openmovie'],
  },

  // ---------- Shorts (short: true — vertical feed only) ----------
  {
    id: 's-mrbeast-baguette', source: 'youtube', ytId: 'se50viFJ0AQ', short: true,
    thumbnail: YT_THUMB('se50viFJ0AQ'),
    title: 'Would You Fly To Paris For A Baguette? 🥖 #shorts',
    channel: 'MrBeast', category: 'Comedy', duration: '0:58',
    viewsLabel: '1.4B views', age: '4 years ago', likesLabel: '54M',
    subscribers: '340M subscribers', verified: true,
    description: 'The most-liked Short of all time. A subscriber flies to Paris for one baguette — and wins far more than $300.',
    tags: ['mrbeast', 'shorts', 'paris', 'viral'],
  },
  {
    id: 's-bbb-clip', source: 'direct', short: true, startAt: 135,
    src: `${ARCHIVE}/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4`,
    thumbnail: `${ARCHIVE}/BigBuckBunny_124/BigBuckBunny_124.thumbs/Content/big_buck_bunny_720p_surround_000345.jpg`,
    title: 'Big Buck Bunny — Funniest Scenes 🐰 #shorts',
    channel: 'Blender', category: 'Comedy', duration: '0:59',
    viewsLabel: '24M views', age: '9 years ago', likesLabel: '1.2M',
    subscribers: '2.4M subscribers', verified: true,
    description: 'The funniest minute of Big Buck Bunny, looping. Tap Download to save the full film instead.',
    tags: ['animation', 'shorts', 'funny'],
  },
  {
    id: 's-sintel-clip', source: 'direct', short: true, startAt: 430,
    src: `${ARCHIVE}/Sintel/sintel-2048-stereo_512kb.mp4`,
    thumbnail: `${ARCHIVE}/Sintel/Poster.jpg`,
    title: 'Sintel — The Dragon Scene 🐉 #shorts',
    channel: 'Blender', category: 'Movies', duration: '0:59',
    viewsLabel: '18M views', age: '13 years ago', likesLabel: '940K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'The moment that changes everything. Full film available in the Movies library — free MP4 download included.',
    tags: ['sintel', 'dragon', 'shorts'],
  },
  {
    id: 's-tears-clip', source: 'direct', short: true, startAt: 390,
    src: `${ARCHIVE}/tears-of-steel_202601/Tears%20of%20Steel.mp4`,
    thumbnail: `${ARCHIVE}/tears-of-steel_202601/__ia_thumb.jpg`,
    title: 'Tears of Steel — Robot Attack 🤖 #shorts',
    channel: 'Blender', category: 'Movies', duration: '0:59',
    viewsLabel: '11M views', age: '12 years ago', likesLabel: '620K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'Amsterdam vs. the machines. Watch the full open movie free in the main library.',
    tags: ['robots', 'scifi', 'shorts'],
  },

  // ---------- YouTube (official embed, all oEmbed-verified) ----------
  {
    id: 'y-python-fcc', source: 'youtube', ytId: 'rfscVS0vtbw', thumbnail: YT_THUMB('rfscVS0vtbw'),
    title: 'Python Full Course for Beginners — Learn Python in 4 Hours (freeCodeCamp)',
    channel: 'freeCodeCamp', category: 'Coding', duration: '4:26:52',
    viewsLabel: '49M views', age: '8 years ago', likesLabel: '1.1M',
    subscribers: '9.2M subscribers', verified: true,
    description: 'Learn Python from scratch: variables, loops, functions, data structures, OOP and projects.\n\nTip: use SubhuTube\'s miniplayer + background play to keep learning while you browse.',
    tags: ['python', 'coding', 'programming', 'study'],
  },
  {
    id: 'y-js-fcc', source: 'youtube', ytId: 'PkZNo7MFNFg', thumbnail: YT_THUMB('PkZNo7MFNFg'),
    title: 'JavaScript Full Course — Build 15 Projects in JavaScript',
    channel: 'freeCodeCamp', category: 'Coding', duration: '6:37:48',
    viewsLabel: '12M views', age: '4 years ago', likesLabel: '402K',
    subscribers: '9.2M subscribers', verified: true,
    description: 'Master JavaScript by building real projects — clock, calculator, games and more.\n\nSave it to Watch Later and work through it lesson by lesson.',
    tags: ['javascript', 'webdev', 'coding'],
  },
  {
    id: 'y-react-fcc', source: 'youtube', ytId: 'Bvwq_S0n2pk', thumbnail: YT_THUMB('Bvwq_S0n2pk'),
    title: 'Full Stack React Developer Course with Appwrite (freeCodeCamp)',
    channel: 'freeCodeCamp', category: 'Coding', duration: '12:40:10',
    viewsLabel: '410K views', age: '3 years ago', likesLabel: '10.5K',
    subscribers: '9.2M subscribers', verified: true,
    description: 'React hooks, router, Context API, Redux Toolkit, Tailwind and a full-stack Appwrite project — the complete course by Hitesh Choudhary.\n\n(This very app is built with React!)',
    tags: ['react', 'frontend', 'coding'],
  },
  {
    id: 'y-costa-rica', source: 'youtube', ytId: 'LXb3EKWsInQ', thumbnail: YT_THUMB('LXb3EKWsInQ'),
    title: 'Costa Rica in 4K 60fps HDR — The Most Beautiful Place on Earth',
    channel: 'NatureLens', category: 'Nature', duration: '5:15',
    viewsLabel: '32M views', age: '4 years ago', likesLabel: '712K',
    subscribers: '6.1M subscribers', verified: true,
    description: 'Rainforests, volcanoes and wildlife filmed in stunning 4K HDR. Perfect background ambience — try Background Play and just listen.',
    tags: ['nature', '4k', 'ambient', 'travel'],
  },
  {
    id: 'y-lofi', source: 'youtube', ytId: 'jfKfPfyJRdk', thumbnail: YT_THUMB('jfKfPfyJRdk'),
    title: 'lofi hip hop radio — beats to relax/study to',
    channel: 'Lofi Girl', category: 'Live', duration: 'LIVE',
    viewsLabel: 'Live now', age: 'Started streaming', likesLabel: '5.9M',
    subscribers: '14.6M subscribers', verified: true,
    description: 'The endless lofi stream for studying, working and unwinding. Use the miniplayer so you can keep listening everywhere in the app.',
    tags: ['lofi', 'study', 'music', 'live'],
  },
  {
    id: 'y-despacito', source: 'youtube', ytId: 'kJQP7kiw5Fk', thumbnail: YT_THUMB('kJQP7kiw5Fk'),
    title: 'Luis Fonsi — Despacito ft. Daddy Yankee (Official Video)',
    channel: 'Luis Fonsi', category: 'Music', duration: '4:42',
    viewsLabel: '8.5B views', age: '8 years ago', likesLabel: '54M',
    subscribers: '32M subscribers', verified: true,
    description: 'The most-watched video of its era. Sing along — or press Background Play and take the music with you around the app.',
    tags: ['music', 'despacito', 'latin'],
  },
  {
    id: 'y-shape-of-you', source: 'youtube', ytId: 'JGwWNGJdvx8', thumbnail: YT_THUMB('JGwWNGJdvx8'),
    title: 'Ed Sheeran — Shape of You (Official Music Video)',
    channel: 'Ed Sheeran', category: 'Music', duration: '4:24',
    viewsLabel: '6.1B views', age: '8 years ago', likesLabel: '31M',
    subscribers: '55M subscribers', verified: true,
    description: 'Shape of You — the official video. Premium tip: minimise to the miniplayer and keep the song going while you explore.',
    tags: ['music', 'edsheeran', 'pop'],
  },
  {
    id: 'y-rick', source: 'youtube', ytId: 'dQw4w9WgXcQ', thumbnail: YT_THUMB('dQw4w9WgXcQ'),
    title: 'Rick Astley — Never Gonna Give You Up (Official Video)',
    channel: 'Rick Astley', category: 'Music', duration: '3:33',
    viewsLabel: '1.5B views', age: '15 years ago', likesLabel: '16M',
    subscribers: '4.2M subscribers', verified: true,
    description: 'You know this one. Never gonna give you up, never gonna let you down — and never gonna show you an ad slot in SubhuTube\'s own UI.',
    tags: ['music', 'rickroll', 'classic'],
  },
  {
    id: 'y-queen', source: 'youtube', ytId: 'fJ9rUzIMcZQ', thumbnail: YT_THUMB('fJ9rUzIMcZQ'),
    title: 'Queen — Bohemian Rhapsody (Official Video Remastered)',
    channel: 'Queen Official', category: 'Music', duration: '5:59',
    viewsLabel: '1.7B views', age: '16 years ago', likesLabel: '15M',
    subscribers: '17M subscribers', verified: true,
    description: 'Freddie Mercury at his absolute best in the remastered official video.',
    tags: ['queen', 'rock', 'music'],
  },
  {
    id: 'y-yt-devs', source: 'youtube', ytId: 'M7lc1UVf-VE', thumbnail: YT_THUMB('M7lc1UVf-VE'),
    title: 'YouTube Developers Live — Embedded Web Player Customization',
    channel: 'Google for Developers', category: 'Tech', duration: '12:04',
    viewsLabel: '210K views', age: '9 years ago', likesLabel: '3.1K',
    subscribers: '380K subscribers', verified: true,
    description: 'How the official YouTube embed player works — the same player SubhuTube uses for YouTube videos.',
    tags: ['youtube', 'developers', 'embed'],
  },
  {
    id: 'y-bbb-yt', source: 'youtube', ytId: 'aqz-KE-bpKQ', thumbnail: YT_THUMB('aqz-KE-bpKQ'),
    title: 'Big Buck Bunny — Official Blender Foundation Movie on YouTube',
    channel: 'Blender', category: 'Movies', duration: '10:34',
    viewsLabel: '53M views', age: '14 years ago', likesLabel: '780K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'The Blender open movie on YouTube. Prefer downloading? Use the MP4 version in the library above — it\'s the same film, fully downloadable here.',
    tags: ['animation', 'blender', 'bunny'],
  },
];

export const SEED_COMMENTS = [
  { user: '@priya.creates', color: '#e91e63', text: 'The quality on this is unreal. Watching with zero interruptions in SubhuTube Premium feels so good.', likes: '12K', time: '2 days ago' },
  { user: '@rahul.codes', color: '#2196f3', text: 'Finally a player with a proper miniplayer. I keep this playing in the corner while I take notes.', likes: '4.3K', time: '5 days ago' },
  { user: '@studywithananya', color: '#9c27b0', text: 'Background play + this video = perfect study session. No fumbling with the phone every two minutes.', likes: '8.1K', time: '1 week ago' },
  { user: '@deep.films', color: '#ff9800', text: 'Came for one watch, stayed for the whole playlist. The Up Next queue here just gets it.', likes: '2.7K', time: '2 weeks ago' },
  { user: '@momin.tech', color: '#009688', text: 'Downloaded the MP4 for my train journey. Worked perfectly offline on the device file. 10/10 feature.', likes: '5.5K', time: '3 weeks ago' },
];

export const NOTIFICATIONS = [
  { id: 1, channel: 'Blender', color: '#e07b39', text: 'uploaded: Sintel — Fantasy Short Film', time: '2 hours ago', thumb: 'd-sintel' },
  { id: 2, channel: 'freeCodeCamp', color: '#1f7a3d', text: 'is live: JavaScript Full Course — Build 15 Projects', time: '6 hours ago', thumb: 'y-js-fcc' },
  { id: 3, channel: 'Lofi Girl', color: '#b478c9', text: 'uploaded: beats to relax/study to — winter evening session', time: '1 day ago', thumb: 'y-lofi' },
  { id: 4, channel: 'NatureLens', color: '#2e9e77', text: 'uploaded: Costa Rica in 4K 60fps HDR', time: '3 days ago', thumb: 'y-costa-rica' },
];
