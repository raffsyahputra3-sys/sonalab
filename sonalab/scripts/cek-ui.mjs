// scripts/cek-ui.mjs
// Uji integrasi ringan: render semua layar + jalankan aksi utama dengan DOM tiruan.
// Memastikan tidak ada galat impor/undefined saat alur POE dijalankan.

let gagal = 0;
function langkah(nama, fn) {
  try {
    const r = fn();
    console.log('ok   ' + nama);
    return r;
  } catch (err) {
    gagal++;
    console.log('GAGAL ' + nama + ' -> ' + err.message);
    return null;
  }
}

// ---------- DOM tiruan ----------
function buatCtx() {
  return new Proxy(
    {},
    {
      get: (t, k) => (k in t ? t[k] : () => {}),
      set: (t, k, v) => {
        t[k] = v;
        return true;
      },
    }
  );
}

class El {
  constructor(tag = 'div') {
    this.tagName = String(tag).toUpperCase();
    this.dataset = {};
    this.style = {};
    this.children = [];
    this.attrs = {};
    this.value = '';
    this.checked = false;
    this.disabled = false;
    this.textContent = '';
    this.className = '';
    this._html = '';
    this.clientWidth = 360;
    this.clientHeight = 220;
  }
  set innerHTML(v) {
    this._html = String(v);
  }
  get innerHTML() {
    return this._html;
  }
  addEventListener() {}
  removeEventListener() {}
  appendChild(c) {
    this.children.push(c);
    return c;
  }
  remove() {}
  click() {}
  closest() {
    return null;
  }
  querySelector() {
    return new El('div');
  }
  querySelectorAll() {
    return [];
  }
  getContext() {
    if (!this._ctx) this._ctx = buatCtx();
    return this._ctx;
  }
  setAttribute(k, v) {
    this.attrs[k] = v;
  }
  getAttribute(k) {
    return this.attrs[k];
  }
  toBlob(cb) {
    cb({ size: 1, type: 'image/png' });
  }
}

class FakeCtx {
  constructor() {
    this.state = 'running';
    this.sampleRate = 44100;
    this.destination = new El();
  }
  resume() {
    return Promise.resolve();
  }
  close() {
    return Promise.resolve();
  }
  createOscillator() {
    return { type: 'sine', frequency: { value: 0 }, connect() {}, disconnect() {}, start() {}, stop() {} };
  }
  createGain() {
    return { gain: { value: 1 }, connect() {}, disconnect() {} };
  }
  createMediaStreamSource() {
    return { connect() {} };
  }
  createAnalyser() {
    return {
      fftSize: 2048,
      smoothingTimeConstant: 0,
      connect() {},
      getFloatTimeDomainData() {},
    };
  }
}

const elemen = new Map();
globalThis.document = {
  getElementById: (id) => {
    if (!elemen.has(id)) elemen.set(id, new El('div'));
    return elemen.get(id);
  },
  createElement: (tag) => new El(tag),
  body: new El('body'),
  addEventListener() {},
};
globalThis.window = { devicePixelRatio: 1, scrollTo() {}, AudioContext: FakeCtx, webkitAudioContext: FakeCtx };
// Node 21+ menyediakan `navigator` sebagai getter saja -> pakai defineProperty.
Object.defineProperty(globalThis, 'navigator', {
  value: { mediaDevices: undefined },
  configurable: true,
  writable: true,
});
globalThis.localStorage = {
  _m: new Map(),
  getItem(k) {
    return this._m.has(k) ? this._m.get(k) : null;
  },
  setItem(k, v) {
    this._m.set(k, String(v));
  },
  removeItem(k) {
    this._m.delete(k);
  },
};
globalThis.URL.createObjectURL = () => 'blob:uji';
globalThis.URL.revokeObjectURL = () => {};

// ---------- impor modul ----------
const { state } = await import('../src/ui/state.js');
const app = await import('../src/ui/app.js');
const siapkan = await import('../src/ui/screens/siapkan.js');
const prediksi = await import('../src/ui/screens/prediksi.js');
const ukur = await import('../src/ui/screens/ukur.js');
const jelaskan = await import('../src/ui/screens/jelaskan.js');
const hasil = await import('../src/ui/screens/hasil.js');
const konsep = await import('../src/ui/screens/konsep.js');

const LAYAR = { siapkan, prediksi, ukur, jelaskan, hasil, konsep };
const AKSI = {};
for (const m of Object.values(LAYAR)) Object.assign(AKSI, m.aksi || {});

const api = {
  state,
  render: () => {
    app.render();
  },
  pesan: (teks, tipe) => {
    state.pesan = teks ? { teks, tipe: tipe || 'info' } : null;
  },
  simpan: async () => {},
  muatTerbaru: async () => {},
  baru: () => {},
};

// ---------- uji render tiap layar ----------
for (const [id, mod] of Object.entries(LAYAR)) {
  langkah('render layar ' + id, () => {
    state.langkah = id;
    const view = mod.render(state);
    if (!view.html || view.html.length < 40) throw new Error('html kosong');
    if (typeof view.mount === 'function') view.mount(new El('main'));
    return view.html.length;
  });
}

// ---------- isi data contoh lalu jalankan aksi ----------
state.metode = 'tabung';
state.mode = 'tertutup';
state.L = 0.5;
state.dL = 0.001;
state.suhu = 27;
state.siswa = 'Uji';
state.prediksi = 'Frekuensi resonansi akan naik saat n naik.';
state.penjelasan = 'Resonansi terjadi karena panjang tabung cocok dengan kelipatan panjang gelombang, sehingga frekuensi naik.';
state.puncak = [
  { n: 1, f_hz: 172.5, ralat_hz: 0.1, dipakai: true },
  { n: 2, f_hz: 517.2, ralat_hz: 0.1, dipakai: true },
  { n: 3, f_hz: 862.1, ralat_hz: 0.1, dipakai: true },
  { n: 4, f_hz: 1206.8, ralat_hz: 0.1, dipakai: true },
];

const btn = (extra = {}) => {
  const b = new El('button');
  Object.assign(b.dataset, extra);
  return b;
};

await langkah('aksi: ke-ukur + render', async () => {
  await AKSI['ke-ukur'](btn(), {}, api);
  if (state.langkah !== 'ukur') throw new Error('langkah tidak berubah: ' + state.langkah);
});

await langkah('aksi: buka-mic menangani galat tanpa mic', async () => {
  await AKSI['buka-mic'](btn(), {}, api);
  if (!state.pesan || state.pesan.tipe !== 'galat') throw new Error('pesan galat tidak muncul');
  state.pesan = null;
});

await langkah('aksi: toggle-nada (dengan AudioContext tiruan)', async () => {
  await AKSI['toggle-nada'](btn(), {}, api);
  if (!state.nadaAktif) throw new Error('nada tidak aktif');
  await AKSI['toggle-nada'](btn(), {}, api);
  if (state.nadaAktif) throw new Error('nada tidak berhenti');
});

await langkah('aksi: catat-puncak tanpa analisis', async () => {
  await AKSI['catat-puncak'](btn(), {}, api);
  if (state.puncak.length !== 4) throw new Error('tabel berubah tanpa data mic');
});

await langkah('aksi: minta-umpan-balik (fallback tanpa AI)', async () => {
  await AKSI['minta-umpan-balik'](btn(), {}, api);
  if (!state.umpanBalik || !state.umpanBalik.teks) throw new Error('umpan balik kosong');
  if (state.umpanBalik.sumber !== 'aturan') throw new Error('sumber tidak sesuai: ' + state.umpanBalik.sumber);
});

await langkah('aksi: ke-hasil + periksa -> nilai acuan benar', async () => {
  await AKSI['ke-hasil'](btn(), {}, api);
  await AKSI['periksa'](btn(), {}, api);
  const a = state.acuan;
  if (!a) throw new Error('acuan kosong');
  const vHarap = 4 * 0.5 * a.b;
  if (Math.abs(a.v - vHarap) > 1e-9) throw new Error('v acuan salah');
  if (a.v < 330 || a.v > 360) throw new Error('v acuan di luar rentang wajar: ' + a.v);
  if (a.r2 < 0.999) throw new Error('R2 terlalu kecil: ' + a.r2);
  if (!(a.selisih >= 0 && a.selisih < 5)) throw new Error('selisih persen tidak wajar: ' + a.selisih);
});

await langkah('aksi: toggle-garis-hasil', async () => {
  const semula = state.tampilGarisAcuan;
  await AKSI['toggle-garis-hasil'](btn(), {}, api);
  if (state.tampilGarisAcuan === semula) throw new Error('tidak berubah');
});

await langkah('aksi: ekspor-csv', async () => {
  const { toCsv } = await import('../src/export/csv.js');
  const teks = toCsv(state);
  if (!teks.includes('f_hz')) throw new Error('CSV tidak memuat header puncak');
  if (!teks.includes('acuan_v_m_s')) throw new Error('CSV tidak memuat blok acuan');
  await AKSI['ekspor-csv'](btn(), {}, api);
});

await langkah('aksi: ekspor-ringkasan', async () => {
  const { ringkasan } = await import('../src/export/summary.js');
  const teks = ringkasan(state);
  if (!teks.includes('RINGKASAN PERCOBAAN')) throw new Error('ringkasan tidak lengkap');
  await AKSI['ekspor-ringkasan'](btn(), {}, api);
});

await langkah('aksi: ekspor-png', async () => {
  await AKSI['ekspor-png'](btn(), {}, api);
});


// ---------- metode dua HP ----------
await langkah('dua HP: render Ukur/Hasil + periksa dari data jarak', async () => {
  state.metode = 'duahp';
  state.acuan = null;
  state.jarak = [1, 2, 3, 4].map((d) => ({ d_m: d, dt_ms: (2 * d * 1000) / 346, dipakai: true }));
  for (const id of ['siapkan', 'prediksi', 'ukur', 'jelaskan', 'hasil', 'konsep']) {
    state.langkah = id;
    app.render();
    if (document.getElementById('app').innerHTML.length < 40) throw new Error('layar ' + id + ' kosong');
  }
  await AKSI['periksa'](btn(), {}, api);
  const a = state.acuan;
  if (!a) throw new Error('acuan kosong: ' + (state.pesan && state.pesan.teks));
  if (Math.abs(a.v - 346) > 0.5) throw new Error('v dua HP salah: ' + a.v);
  const { toCsv } = await import('../src/export/csv.js');
  if (!toCsv(state).includes('dt_ms')) throw new Error('CSV tanpa data jarak');
  const { ringkasan } = await import('../src/export/summary.js');
  if (!ringkasan(state).includes('dua HP')) throw new Error('ringkasan tanpa metode');
  state.metode = 'tabung';
});

await langkah('aksi: sembunyikan-acuan', async () => {
  await AKSI['sembunyikan-acuan'](btn(), {}, api);
  if (state.acuan !== null) throw new Error('acuan tidak disembunyikan');
});

await langkah('aksi: ke-konsep + kalkulator mini', async () => {
  await AKSI['ke-konsep'](btn(), {}, api);
  if (state.langkah !== 'konsep') throw new Error('langkah salah');
});

await langkah('app.render menjalankan semua layar tanpa galat', () => {
  for (const id of Object.keys(LAYAR)) {
    state.langkah = id;
    app.render();
    const el = document.getElementById('app');
    if (!el.innerHTML || el.innerHTML.length < 40) throw new Error('layar ' + id + ' kosong');
  }
});

await langkah('app: elemen #app terisi setelah dimuat', () => {
  const el = document.getElementById('app');
  if (!el.innerHTML.includes('SonaLab') && !el.innerHTML.includes('section')) {
    throw new Error('aplikasi tidak merender apa pun');
  }
});

await langkah('kerangka baru: nav 5 slot (Ukur di tengah) ber-ikon + label', () => {
  state.langkah = 'prediksi';
  app.render();
  const el = document.getElementById('nav');
  const jumlah = (el.innerHTML.match(/data-layar=/g) || []).length;
  if (jumlah !== 5) throw new Error('jumlah tab = ' + jumlah);
  const ikon = (el.innerHTML.match(/class="ikon"/g) || []).length;
  if (ikon !== 5) throw new Error('ikon = ' + ikon);
  if ((el.innerHTML.match(/class="label"/g) || []).length !== 5) throw new Error('label tidak lengkap');
  if (!el.innerHTML.includes('tab pusat')) throw new Error('tombol tengah tidak ada');
  if (!el.innerHTML.includes('tab aktif')) throw new Error('tidak ada tab aktif');
  if (!el.innerHTML.includes('tab lewat')) throw new Error('tidak ada tab lewat');
});

await langkah('kerangka baru: header info + progres', () => {
  state.langkah = 'hasil';
  app.render();
  const no = document.getElementById('info-no');
  const nama = document.getElementById('info-nama');
  const progres = document.getElementById('progres-isi');
  if (!String(no.textContent).includes('Langkah 5 dari 6')) throw new Error('info-no: ' + no.textContent);
  if (nama.textContent !== 'Lembar Hasil') throw new Error('info-nama: ' + nama.textContent);
  if (progres.style.width !== '83.33333333333334%' && progres.style.width !== '83.33333333333333%') {
    throw new Error('progres: ' + progres.style.width);
  }
});

await langkah('kerangka baru: tombol pindah bawah terisi', () => {
  app.render();
  const el = document.getElementById('pindah');
  if (!el.innerHTML.includes('ke-jelaskan')) throw new Error('pindah kosong');
  if (!el.innerHTML.includes('pindah-btn utama')) throw new Error('tombol utama tidak ada');
});

await langkah('kerangka baru: semua class dipakai ada di style.css', async () => {
  const { readFileSync } = await import('node:fs');
  const css = readFileSync(new URL('../src/ui/style.css', import.meta.url), 'utf8');
  const kelas = new Set();
  for (const mod of Object.values(LAYAR)) {
    const v = mod.render(state);
    for (const cocok of (v.html + (v.nav || '')).matchAll(/class="([^"]+)"/g)) {
      cocok[1].split(/\s+/).forEach((k) => k && kelas.add(k));
    }
  }
  app.render();
  for (const cocok of document.getElementById('nav').innerHTML.matchAll(/class="([^"]+)"/g)) {
    cocok[1].split(/\s+/).forEach((k) => k && kelas.add(k));
  }
  ['halaman', 'pindah', 'pindah-btn', 'ikon', 'label', 'progres', 'progres-isi', 'terlihat', 'galat', 'sukses'].forEach(
    (k) => kelas.add(k)
  );
  const kurang = [...kelas].filter((k) => !new RegExp('\\.' + k + '(?![\\w-])').test(css));
  if (kurang.length) throw new Error('class tanpa aturan CSS: ' + kurang.join(', '));
  return kelas.size;
});

console.log('');
if (gagal) {
  console.log(`${gagal} langkah GAGAL.`);
  process.exitCode = 1;
} else {
  console.log('Semua langkah uji UI lulus.');
}
