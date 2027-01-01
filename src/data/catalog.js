// SubhuTube Premium catalog.
//
// Two kinds of sources:
//  1. "direct"  — openly-licensed sample MP4 files (Google GTV sample bucket).
//     These play in our own player: zero ad slots, PiP, background/audio play,
//     speed control and REAL downloads (the app fetches the MP4 and saves it).
//  2. "youtube" — played through the official YouTube embed player on
//     youtube-nocookie.com. Full YouTube videos cannot legally be downloaded
//     by third-party apps, so for these the Download button saves the
//     thumbnail / an offline bookmark instead (see the download modal).
//
// To add your own channel's videos, use Upload → paste an MP4 link (your own /
// licensed file) or a YouTube link.

const GTV = 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample';
const GTV_IMG = `${GTV}/images`;
const YT_THUMB = (id) => `https://i.ytimg.com/vi/${id}/hqdefault.jpg`;

export const CATEGORIES = [
  'All', 'Music', 'Coding', 'Tech', 'Movies', 'Nature', 'Comedy', 'Study', 'Live', 'Ambient',
];

export const CHANNEL_COLORS = {
  Blender: '#e07b39', freeCodeCamp: '#1f7a3d', 'Lofi Girl': '#b478c9', Google: '#3b82c4',
  Chromecast: '#7c5cd6', NatureLens: '#2e9e77', 'Arijit Singh': '#d6336c', 'Comedy Central IN': '#f0a202',
  'YouTube Developers': '#cc0000', 'T-Series': '#0ea5b7', 'MrBeast': '#2563eb', 'SubhuPlay Study': '#0f766e',
};

export const CATALOG = [
  // ---------- Direct MP4 library (downloadable, ad-free player) ----------
  {
    id: 'd-big-buck-bunny', source: 'direct',
    src: `${GTV}/BigBuckBunny.mp4`, thumbnail: `${GTV_IMG}/BigBuckBunny.jpg`,
    title: 'Big Buck Bunny — 4K Animated Short Film (Open Movie)',
    channel: 'Blender', category: 'Movies', duration: '9:56',
    viewsLabel: '128M views', age: '9 years ago', likesLabel: '2.1M',
    subscribers: '2.4M subscribers', verified: true,
    description: 'A giant rabbit takes revenge on three bullying rodents in this beloved open-source animated comedy from the Blender Institute.\n\nFree to download and share — this is an openly licensed film, so Premium downloads work here.',
    tags: ['animation', 'blender', 'shortfilm', 'openmovie'],
  },
  {
    id: 'd-sintel', source: 'direct',
    src: `${GTV}/Sintel.mp4`, thumbnail: `${GTV_IMG}/Sintel.jpg`,
    title: 'Sintel — Fantasy Short Film | Blender Open Movie',
    channel: 'Blender', category: 'Movies', duration: '14:48',
    viewsLabel: '67M views', age: '13 years ago', likesLabel: '1.4M',
    subscribers: '2.4M subscribers', verified: true,
    description: 'A lonely young woman searches for the dragon she once befriended in this stunning fantasy short film.\n\nDownload it free — openly licensed content, no ads in the SubhuTube player.',
    tags: ['fantasy', 'sintel', 'blender', 'dragon'],
  },
  {
    id: 'd-tears-of-steel', source: 'direct',
    src: `${GTV}/TearsOfSteel.mp4`, thumbnail: `${GTV_IMG}/TearsOfSteel.jpg`,
    title: 'Tears of Steel — Sci-Fi Short Film That Predicted the Future',
    channel: 'Blender', category: 'Movies', duration: '12:14',
    viewsLabel: '41M views', age: '12 years ago', likesLabel: '890K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'Forty years after robots destroyed Amsterdam, a group of scientists relives the past to save the future.\n\nOpenly licensed — download in full MP4 with SubhuTube Premium (free).',
    tags: ['scifi', 'robots', 'blender', 'shortfilm'],
  },
  {
    id: 'd-elephants-dream', source: 'direct',
    src: `${GTV}/ElephantsDream.mp4`, thumbnail: `${GTV_IMG}/ElephantsDream.jpg`,
    title: 'Elephants Dream — The First Open Movie Ever Made',
    channel: 'Blender', category: 'Movies', duration: '10:53',
    viewsLabel: '19M views', age: '18 years ago', likesLabel: '312K',
    subscribers: '2.4M subscribers', verified: true,
    description: 'Two travellers explore a strange, infinite machine in the world\'s first open-source movie.\n\nFree MP4 download included (open license).',
    tags: ['elephantsdream', 'blender', 'openmovie'],
  },
  {
    id: 'd-for-bigger-fun', source: 'direct', short: true,
    src: `${GTV}/ForBiggerFun.mp4`, thumbnail: `${GTV_IMG}/ForBiggerFun.jpg`,
    title: 'For Bigger Fun — Chromecast Ultra Launch Film',
    channel: 'Chromecast', category: 'Tech', duration: '1:00',
    viewsLabel: '8.6M views', age: '7 years ago', likesLabel: '96K',
    subscribers: '1.1M subscribers', verified: true,
    description: 'Big-screen fun, faster. A one-minute celebration of movies, games and couch time.\n\nShort, sweet and free to download.',
    tags: ['chromecast', 'fun', 'shorts'],
  },
  {
    id: 'd-for-bigger-blazes', source: 'direct', short: true,
    src: `${GTV}/ForBiggerBlazes.mp4`, thumbnail: `${GTV_IMG}/ForBiggerBlazes.jpg`,
    title: 'For Bigger Blazes — When the Movie Gets Real',
    channel: 'Chromecast', category: 'Comedy', duration: '0:15',
    viewsLabel: '12M views', age: '7 years ago', likesLabel: '210K',
    subscribers: '1.1M subscribers', verified: true,
    description: 'Some movie nights heat up fast. Fifteen seconds of pure weekend energy.',
    tags: ['funny', 'shorts', 'chromecast'],
  },
  {
    id: 'd-for-bigger-escapes', source: 'direct', short: true,
    src: `${GTV}/ForBiggerEscapes.mp4`, thumbnail: `${GTV_IMG}/ForBiggerEscapes.jpg`,
    title: 'For Bigger Escapes — Adventures From Your Couch',
    channel: 'Chromecast', category: 'Ambient', duration: '0:15',
    viewsLabel: '9.4M views', age: '7 years ago', likesLabel: '154K',
    subscribers: '1.1M subscribers', verified: true,
    description: 'Press play and escape anywhere. A tiny film with big wanderlust.',
    tags: ['travel', 'shorts', 'escape'],
  },
  {
    id: 'd-for-bigger-joyrides', source: 'direct', short: true,
    src: `${GTV}/ForBiggerJoyrides.mp4`, thumbnail: `${GTV_IMG}/ForBiggerJoyrides.jpg`,
    title: 'For Bigger Joyrides — Buckle Up!',
    channel: 'Chromecast', category: 'Comedy', duration: '0:15',
    viewsLabel: '7.9M views', age: '7 years ago', likesLabel: '131K',
    subscribers: '1.1M subscribers', verified: true,
    description: 'Fifteen seconds, one joyride, zero boring moments.',
    tags: ['joyride', 'shorts', 'fun'],
  },
  {
    id: 'd-for-bigger-meltdowns', source: 'direct', short: true,
    src: `${GTV}/ForBiggerMeltdowns.mp4`, thumbnail: `${GTV_IMG}/ForBiggerMeltdowns.jpg`,
    title: 'For Bigger Meltdowns — Movie Night Gone Wild',
    channel: 'Chromecast', category: 'Comedy', duration: '0:15',
    viewsLabel: '11M views', age: '7 years ago', likesLabel: '188K',
    subscribers: '1.1M subscribers', verified: true,
    description: 'When the snacks run out at the best part… everyone loses it. Classic!',
    tags: ['comedy', 'shorts', 'meltdown'],
  },
  {
    id: 'd-subaru', source: 'direct', short: true,
    src: `${GTV}/SubaruOutbackOnStreetAndDirt.mp4`, thumbnail: `${GTV_IMG}/SubaruOutbackOnStreetAndDirt.jpg`,
    title: 'Subaru Outback — Street and Dirt Test Drive',
    channel: 'Google', category: 'Tech', duration: '0:35',
    viewsLabel: '3.2M views', age: '8 years ago', likesLabel: '28K',
    subscribers: '4.8M subscribers', verified: true,
    description: 'From city streets to muddy trails — the Outback handles both. A quick, satisfying test-drive clip.',
    tags: ['cars', 'subaru', 'drive'],
  },

  // ---------- YouTube (official embed) ----------
  {
    id: 'y-python-fcc', source: 'youtube', ytId: 'rfscVS0vtbw', thumbnail: YT_THUMB('rfscVS0vtbw'),
    title: 'Python Full Course for Beginners — Learn Python in 11 Hours (freeCodeCamp)',
    channel: 'freeCodeCamp', category: 'Coding', duration: '11:14:00',
    viewsLabel: '48M views', age: '5 years ago', likesLabel: '1.1M',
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
    id: 'y-react-fcc', source: 'youtube', ytId: 'Ke90Tje7Od0', thumbnail: YT_THUMB('Ke90Tje7Od0'),
    title: 'Learn React — Beginner to Advanced in One Video (2024)',
    channel: 'freeCodeCamp', category: 'Coding', duration: '2:15:16',
    viewsLabel: '2.8M views', age: '2 years ago', likesLabel: '88K',
    subscribers: '9.2M subscribers', verified: true,
    description: 'Components, hooks, state, props and deployment — everything you need to ship your first React app. (This very app is built with React!)',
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
    channel: 'YouTube Developers', category: 'Tech', duration: '12:04',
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
