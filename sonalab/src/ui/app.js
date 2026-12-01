// src/ui/app.js
// Titik masuk: navigasi layar alur POE.

import { state, setPath, hitungTurunan, simpan, muatTerbaru, daftar, baru, pesan } from './state.js';
import { esc } from './komponen.js';
import * as siapkan from './screens/siapkan.js';
import * as prediksi from './screens/prediksi.js';
import * as ukur from './screens/ukur.js';
import * as jelaskan from './screens/jelaskan.js';
import * as hasil from './screens/hasil.js';
import * as konsep from './screens/konsep.js';

const LAYAR = { siapkan, prediksi, ukur, jelaskan, hasil, konsep };
const URUTAN = [
  ['siapkan', 'Siapkan'],
  ['prediksi', 'Prediksi'],
  ['ukur', 'Ukur'],
  ['jelaskan', 'Jelaskan'],
  ['hasil', 'Lembar Hasil'],
  ['konsep', 'Konsep'],
];
// Bilah bawah: 5 slot, Ukur di tengah (tombol bulat). Konsep ada di ikon header.
const NAV_BAWAH = [
  ['siapkan', 'Siapkan'],
  ['prediksi', 'Prediksi'],
  ['ukur', 'Ukur'],
  ['jelaskan', 'Jelaskan'],
  ['hasil', 'Hasil'],
];

const IKON = {
  siapkan:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 7h9M17 7h3M4 17h4M12 17h8M13 4v6M8 14v6"/></svg>',
  prediksi:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 18h6M10 21h4"/><path d="M12 3a6 6 0 0 0-4 10.5c.7.7 1 1.3 1 2.5h6c0-1.2.3-1.8 1-2.5A6 6 0 0 0 12 3z"/></svg>',
  ukur:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="9" y="2" width="6" height="11" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3M9 21h6"/></svg>',
  jelaskan:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 15a2 2 0 0 1-2 2H8l-4 4V6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2z"/><path d="M7 9h10M7 12.5h6"/></svg>',
  hasil:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 4h6a1 1 0 0 1 1 1v1H8V5a1 1 0 0 1 1-1z"/><path d="M8 6H6a2 2 0 0 0-2 2v11a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-2"/><path d="M8 12h8M8 16h5"/></svg>',
  konsep:
    '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 4.5A1.5 1.5 0 0 1 5.5 3H19v18H5.5A1.5 1.5 0 0 1 4 19.5z"/><path d="M8 3v18"/></svg>',
};

const app = document.getElementById('app');
const nav = document.getElementById('nav');
const btnKonsep = document.getElementById('btn-konsep');
const pindah = document.getElementById('pindah');
const pesanEl = document.getElementById('pesan');
const infoNo = document.getElementById('info-no');
const infoNama = document.getElementById('info-nama');
const progresIsi = document.getElementById('progres-isi');

const AKSI = {};
for (const mod of Object.values(LAYAR)) Object.assign(AKSI, mod.aksi || {});

let bersihkan = null;
let timerSimpan = null;

const api = {
  state,
  render,
  pesan,
  simpan,
  muatTerbaru,
  baru,
};

export function render() {
  hitungTurunan();
  if (bersihkan) {
    try {
      bersihkan();
    } catch {
      /* abaikan */
    }
    bersihkan = null;
  }
  const mod = LAYAR[state.langkah] || LAYAR.siapkan;
  const view = mod.render(state);
  app.innerHTML = view.html;
  if (typeof view.mount === 'function') {
    try {
      bersihkan = view.mount(app) || null;
    } catch (err) {
      console.error('mount gagal', err);
    }
  }
  renderNav();
  renderHeader();
  renderPindah(view);
  renderPesan();
  window.scrollTo(0, 0);
}

function renderNav() {
  const kini = URUTAN.findIndex(([id]) => id === state.langkah);
  nav.innerHTML = NAV_BAWAH.map(([id, label]) => {
    const i = URUTAN.findIndex(([x]) => x === id);
    const kelas = ['tab'];
    if (id === 'ukur') kelas.push('pusat');
    if (id === state.langkah) kelas.push('aktif');
    else if (i < kini) kelas.push('lewat');
    return `<button class="${kelas.join(' ')}" data-layar="${id}"${id === state.langkah ? ' aria-current="step"' : ''}>
      <span class="ikon">${IKON[id] || ''}</span>
      <span class="label">${esc(label)}</span>
    </button>`;
  }).join('');
  btnKonsep?.classList?.toggle('aktif', state.langkah === 'konsep');
}

function renderHeader() {
  const i = URUTAN.findIndex(([id]) => id === state.langkah);
  const urut = i < 0 ? 0 : i;
  if (infoNo) infoNo.textContent = `Langkah ${urut + 1} dari ${URUTAN.length}`;
  if (infoNama) infoNama.textContent = URUTAN[urut][1];
  if (progresIsi) progresIsi.style.width = `${((urut + 1) / URUTAN.length) * 100}%`;
}

function renderPindah(view) {
  if (!pindah) return;
  pindah.innerHTML = view.nav || '';
  pindah.style.display = view.nav ? '' : 'none';
}

function renderPesan() {
  if (!pesanEl) return;
  const p = state.pesan;
  pesanEl.className = p ? 'terlihat ' + p.tipe : '';
  pesanEl.textContent = p ? p.teks : '';
}

function autosimpan() {
  if (timerSimpan) clearTimeout(timerSimpan);
  timerSimpan = setTimeout(() => {
    simpan().then(renderPesan);
  }, 1500);
}

function tanganiBind(e) {
  const el = e.target.closest?.('[data-bind]');
  if (!el) return;
  let nilai;
  if (el.dataset.check) nilai = el.checked;
  else if (el.dataset.num) nilai = el.value === '' ? '' : Number(el.value);
  else nilai = el.value;
  setPath(state, el.dataset.bind, nilai);
  autosimpan();
  if (el.dataset.rerender) render();
}

function tanganiLayar(e) {
  const b = e.target.closest('[data-layar]');
  if (!b) return;
  state.langkah = b.dataset.layar;
  pesan(null);
  render();
}
nav.addEventListener('click', tanganiLayar);
if (btnKonsep) btnKonsep.addEventListener('click', tanganiLayar);

function tanganiAksi(e) {
  const b = e.target.closest?.('[data-action]');
  if (!b || b.disabled) return;
  const fn = AKSI[b.dataset.action];
  if (!fn) {
    console.warn('aksi tidak dikenal:', b.dataset.action);
    return;
  }
  Promise.resolve(fn(b, e, api))
    .then(() => autosimpan())
    .catch((err) => {
      console.error(err);
      pesan('Terjadi galat: ' + err.message, 'galat');
      render();
    });
}

app.addEventListener('click', tanganiAksi);
pindah.addEventListener('click', tanganiAksi);
app.addEventListener('input', tanganiBind);
app.addEventListener('change', tanganiBind);

(async function mulai() {
  hitungTurunan();
  try {
    const semua = await daftar();
    if (semua.length) {
      await muatTerbaru();
      pesan(null);
    }
  } catch (err) {
    console.warn('gagal memuat data tersimpan:', err);
  }
  render();

  if ('serviceWorker' in navigator && location.protocol.startsWith('http')) {
    navigator.serviceWorker.register('sw.js').catch(() => {
      /* offline opsional */
    });
  }
})();
