/* Service Worker hry Topograf – offline režim.
   Při vydání nové verze zvyš číslo ve VERZE, stará mezipaměť se smaže. */
const VERZE = 'topograf-v59';
const SOUBORY = ['./', 'index.html', 'cs.html', 'manifest.json', 'icons/icon-192.png', 'icons/icon-512.png', 'icons/icon-maskable-512.png', 'icons/apple-touch-icon.png',
  'fonts/baloo-latin.woff2', 'fonts/baloo-latin-ext.woff2', 'fonts/nunito-latin.woff2', 'fonts/nunito-latin-ext.woff2'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(VERZE).then(c => c.addAll(SOUBORY)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  // Mažeme jen vlastní mezipaměti: na stejné doméně mohou běžet i jiné aplikace.
  e.waitUntil(caches.keys()
    .then(k => Promise.all(k.filter(n => n.startsWith('topograf-') && n !== VERZE).map(n => caches.delete(n))))
    .then(() => self.clients.claim()));
});

self.addEventListener('fetch', e => {
  const r = e.request;
  if (r.method !== 'GET' || new URL(r.url).origin !== location.origin) return;
  if (r.mode === 'navigate') {
    // Stránka: nejdřív síť (aktuální verze), bez připojení mezipaměť
    const klic = new URL(r.url).pathname.endsWith('/cs.html') ? 'cs.html' : new URL(r.url).pathname.endsWith('.html') && !r.url.includes('index.html') ? null : './'; // jazyky mají každý svou stránku
    e.respondWith(fetch(r).then(o => {
      if (o.ok && klic) { const k = o.clone(); e.waitUntil(caches.open(VERZE).then(c => c.put(klic, k))); }
      return o;
    }).catch(() => caches.match(klic || './')));
    return;
  }
  // Ostatní soubory: nejdřív mezipaměť
  e.respondWith(caches.match(r).then(o => o || fetch(r)));
});
