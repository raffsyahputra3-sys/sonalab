// scripts/cek-css.mjs
// Bandingkan class yang dipakai aplikasi dengan class yang didefinisikan di style.css.
// Pakai: node scripts/cek-css.mjs [berkasCss]

import { readFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';

const AKAR = fileURLToPath(new URL('..', import.meta.url));
const CSS = process.argv[2] || join(AKAR, 'src/ui/style.css');

function berkas(dir, keluar = []) {
  for (const nama of readdirSync(dir)) {
    const p = join(dir, nama);
    if (statSync(p).isDirectory()) berkas(p, keluar);
    else if (/\.(js|html)$/.test(nama)) keluar.push(p);
  }
  return keluar;
}

const dipakai = new Map(); // class -> sumber
const sumber = [join(AKAR, 'index.html'), ...berkas(join(AKAR, 'src'))];
for (const p of sumber) {
  const teks = readFileSync(p, 'utf8');
  const relatif = p.replace(AKAR, '').replace(/\\/g, '/');
  for (const m of teks.matchAll(/class="([^"]*)"/g)) {
    const bersih = m[1].replace(/\$\{[^}]*\}/g, ' ');
    for (const k of bersih.split(/\s+/)) {
      if (k && /^[a-zA-Z][\w-]*$/.test(k) && !dipakai.has(k)) dipakai.set(k, relatif);
    }
  }
}
// class yang disusun dinamis di JS
for (const k of ['aktif', 'lewat', 'pusat', 'terlihat', 'galat', 'sukses']) {
  if (!dipakai.has(k)) dipakai.set(k, '(dinamis)');
}

const css = readFileSync(CSS, 'utf8');
const ada = (k) => new RegExp('\\.' + k + '(?![\\w-])').test(css);

const hilang = [...dipakai.keys()].filter((k) => !ada(k)).sort();
const idDipakai = new Set();
for (const p of sumber) {
  for (const m of readFileSync(p, 'utf8').matchAll(/id="([^"]*)"/g)) {
    const b = m[1].replace(/\$\{[^}]*\}/g, '');
    if (/^[a-zA-Z][\w-]*$/.test(b)) idDipakai.add(b);
  }
}

console.log('class dipakai aplikasi : ' + dipakai.size);
console.log('tanpa aturan di CSS    : ' + hilang.length);
if (hilang.length) {
  console.log('');
  for (const k of hilang) console.log('  .' + k.padEnd(22) + ' <- ' + dipakai.get(k));
}
console.log('');
console.log('id dipakai: ' + [...idDipakai].sort().join(', '));
