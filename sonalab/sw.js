// sw.js - service worker: cache aset agar app jalan offline (ROADMAP-MVP §2).

const CACHE = 'sonalab-v3';
const ASET = [
  './',
  './index.html',
  './manifest.webmanifest',
  './icon.svg',
  './src/ui/style.css',
  './src/ui/app.js',
  './src/ui/state.js',
  './src/ui/komponen.js',
  './src/ui/spektrum.js',
  './src/ui/grafik.js',
  './src/ui/screens/siapkan.js',
  './src/ui/screens/prediksi.js',
  './src/ui/screens/ukur.js',
  './src/ui/screens/jelaskan.js',
  './src/ui/screens/hasil.js',
  './src/ui/screens/konsep.js',
  './src/audio/mic.js',
  './src/audio/tone.js',
  './src/audio/fft.js',
  './src/audio/peaks.js',
  './src/audio/ranging.js',
  './src/analysis/regression.js',
  './src/analysis/uncertainty.js',
  './src/analysis/physics.js',
  './src/storage/db.js',
  './src/ai/client.js',
  './src/ai/prompts.js',
  './src/ai/guardrails.js',
  './src/export/file.js',
  './src/export/csv.js',
  './src/export/png.js',
  './src/export/summary.js',
  './src/guide/guide.js',
  './src/content/konsep.js',
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches
      .open(CACHE)
      .then((cache) => cache.addAll(ASET))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches
      .keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;
  event.respondWith(
    caches.match(req).then((cached) => {
      if (cached) return cached;
      return fetch(req)
        .then((res) => {
          if (res.ok && new URL(req.url).origin === self.location.origin) {
            const salinan = res.clone();
            caches.open(CACHE).then((cache) => cache.put(req, salinan));
          }
          return res;
        })
        .catch(() => caches.match('./index.html'));
    })
  );
});
