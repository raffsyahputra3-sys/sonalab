// scripts/cek-browser.mjs
// Uji nyata di browser: buka halaman, kumpulkan galat konsol, periksa DOM hasil
// render, lalu simpan tangkapan layar desktop + mobile.
//
// Pakai: node scripts/cek-browser.mjs [url] [folder-keluaran]
// Lingkungan: CHROME (path chrome/edge), CDP_PORT.

import { spawn } from 'node:child_process';
import { setTimeout as tunggu } from 'node:timers/promises';
import { mkdirSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const CHROME =
  process.env.CHROME ||
  (process.platform === 'win32'
    ? 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe'
    : 'google-chrome');
const URL_HAL = process.argv[2] || 'http://localhost:5189/';
const KELUAR = process.argv[3] || join(process.env.TEMP || '.', 'sonalab-shot');
const PORT = Number(process.env.CDP_PORT || 9333 + Math.floor(Math.random() * 500));
const PROFIL = join(KELUAR, 'profil-cdp-' + Date.now());

mkdirSync(KELUAR, { recursive: true });

const chrome = spawn(
  CHROME,
  [
    '--headless',
    '--disable-gpu',
    '--no-sandbox',
    '--hide-scrollbars',
    '--no-first-run',
    '--disable-extensions',
    `--remote-debugging-port=${PORT}`,
    `--user-data-dir=${PROFIL}`,
    'about:blank',
  ],
  { stdio: 'ignore' }
);

async function tungguChrome() {
  for (let i = 0; i < 80; i++) {
    try {
      const r = await fetch(`http://127.0.0.1:${PORT}/json/version`);
      if (r.ok) return r.json();
    } catch {
      /* belum siap */
    }
    await tunggu(250);
  }
  throw new Error('Chrome tidak siap dalam 20 detik');
}

let keluarKode = 0;
try {
  await tungguChrome();
  const target = await (
    await fetch(`http://127.0.0.1:${PORT}/json/new?${encodeURIComponent('about:blank')}`, {
      method: 'PUT',
    })
  ).json();

  const ws = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((res, rej) => {
    ws.onopen = res;
    ws.onerror = () => rej(new Error('gagal menyambung ke DevTools'));
  });

  let no = 0;
  const menunggu = new Map();
  const galatKonsol = [];
  const galatHalaman = [];

  ws.onmessage = (ev) => {
    const m = JSON.parse(ev.data);
    if (m.id !== undefined) {
      const cb = menunggu.get(m.id);
      if (cb) {
        menunggu.delete(m.id);
        cb(m);
      }
      return;
    }
    if (m.method === 'Runtime.exceptionThrown') {
      galatHalaman.push(m.params.exceptionDetails?.exception?.description || m.params.exceptionDetails?.text);
    } else if (m.method === 'Log.entryAdded' && m.params.entry.level === 'error') {
      galatKonsol.push(m.params.entry.text + (m.params.entry.url ? ` (${m.params.entry.url})` : ''));
    } else if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') {
      galatKonsol.push(m.params.args.map((a) => a.value ?? a.description ?? '').join(' '));
    }
  };

  const kirim = (method, params = {}) => {
    const n = ++no;
    return new Promise((res, rej) => {
      menunggu.set(n, (m) => (m.error ? rej(new Error(`${method}: ${m.error.message}`)) : res(m.result)));
      ws.send(JSON.stringify({ id: n, method, params }));
    });
  };

  await kirim('Runtime.enable');
  await kirim('Log.enable');
  await kirim('Page.enable');
  await kirim('Page.addScriptToEvaluateOnNewDocument', {
    source:
      "window.__galat=[];addEventListener('error',e=>window.__galat.push(String(e.message||e.error)));" +
      "addEventListener('unhandledrejection',e=>window.__galat.push('unhandled: '+String(e.reason&&e.reason.message||e.reason)));",
  });

  const periksa = async (lebar, tinggi, mobile, nama) => {
    await kirim('Emulation.setDeviceMetricsOverride', {
      width: lebar,
      height: tinggi,
      deviceScaleFactor: mobile ? 2 : 1,
      mobile,
    });
    await kirim('Page.navigate', { url: URL_HAL });
    await tunggu(2500);
    const expr = `JSON.stringify({
      href: location.href,
      judul: document.title,
      cuplikan: document.body.innerHTML.replace(/\\s+/g,' ').slice(0, 240),
      tab: document.querySelectorAll('#nav .tab').length,
      ikon: document.querySelectorAll('#nav .ikon').length,
      label: document.querySelectorAll('#nav .label').length,
      tabAktif: document.querySelectorAll('#nav .tab.aktif').length,
      appPanjang: (document.getElementById('app').innerHTML||'').length,
      kartu: document.querySelectorAll('#app .kartu').length,
      pindahPanjang: (document.getElementById('pindah').innerHTML||'').trim().length,
      progres: document.getElementById('progres-isi').style.width,
      info: document.getElementById('info-no').textContent,
      infoNama: document.getElementById('info-nama').textContent,
      lebarNav: Math.round(document.getElementById('nav').getBoundingClientRect().width),
      atasNav: Math.round(document.getElementById('nav').getBoundingClientRect().top),
      tinggiHeader: Math.round(document.querySelector('.topbar').getBoundingClientRect().height),
      galat: window.__galat || []
    })`;
    const hasil = JSON.parse((await kirim('Runtime.evaluate', { expression: expr, returnByValue: true })).result.value);
    const shot = await kirim('Page.captureScreenshot', { format: 'png' });
    const berkas = join(KELUAR, `${nama}.png`);
    writeFileSync(berkas, Buffer.from(shot.data, 'base64'));

    console.log(`--- ${nama} (${lebar}x${tinggi}) ---`);
    console.log(JSON.stringify(hasil, null, 2));
    console.log('screenshot: ' + berkas);
    return hasil;
  };

  const desktop = await periksa(1400, 950, false, 'desktop');
  const mobile = await periksa(412, 880, true, 'mobile');

  console.log('');
  console.log('galat halaman  : ' + (galatHalaman.length ? galatHalaman.join(' | ') : 'tidak ada'));
  console.log('galat konsol   : ' + (galatKonsol.length ? galatKonsol.join(' | ') : 'tidak ada'));

  const masalah = [];
  for (const [nama, h] of [
    ['desktop', desktop],
    ['mobile', mobile],
  ]) {
    if (h.tab !== 6) masalah.push(`${nama}: tab=${h.tab}`);
    if (h.ikon !== 6 || h.label !== 6) masalah.push(`${nama}: ikon/label tidak lengkap`);
    if (h.tabAktif !== 1) masalah.push(`${nama}: tab aktif=${h.tabAktif}`);
    if (h.kartu < 2) masalah.push(`${nama}: kartu=${h.kartu}`);
    if (!h.progres) masalah.push(`${nama}: progres kosong`);
    if (!h.pindahPanjang) masalah.push(`${nama}: pindah kosong`);
    if (h.galat.length) masalah.push(`${nama}: galat halaman -> ${h.galat.join(', ')}`);
  }
  if (galatHalaman.length) masalah.push('Runtime.exceptionThrown: ' + galatHalaman.join(', '));
  if (galatKonsol.length) masalah.push('konsol error: ' + galatKonsol.join(', '));

  console.log('');
  if (masalah.length) {
    console.log('MASALAH:');
    masalah.forEach((m) => console.log(' - ' + m));
    keluarKode = 1;
  } else {
    console.log('Browser OK: 6 tab ber-ikon, konten ter-render, tanpa galat konsol.');
  }
  ws.close();
} catch (err) {
  console.error('gagal: ' + err.message);
  keluarKode = 1;
} finally {
  chrome.kill();
}
process.exit(keluarKode);
