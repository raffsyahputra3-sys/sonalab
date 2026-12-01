// src/ui/screens/siapkan.js
// Layar Siapkan: identitas, pengaturan tabung, pengaman keselamatan.

import { esc, angka } from '../komponen.js';
import { PERINGATAN_DENGAR, BATAS_VOLUME } from '../../audio/tone.js';

const SENI_HERO =
  '<svg viewBox="0 0 120 120" aria-hidden="true"><g fill="none" stroke="#fff" stroke-linecap="round" stroke-width="3">' +
  '<path opacity=".95" d="M8 60c8-34 16-34 24 0s16 34 24 0 16-34 24 0 16 34 24 0"/>' +
  '<path opacity=".55" d="M8 60c8-20 16-20 24 0s16 20 24 0 16-20 24 0 16 20 24 0"/>' +
  '<path opacity=".3" d="M8 60h104"/></g></svg>';

const SENI_TERTUTUP =
  '<svg viewBox="0 0 160 74" aria-hidden="true"><rect x="22" y="14" width="116" height="30" rx="6" fill="none" stroke="#fff" stroke-width="3"/>' +
  '<rect x="136" y="12" width="6" height="34" rx="2" fill="#fff"/><rect x="24" y="30" width="112" height="12" fill="#7dd3fc" opacity=".7"/>' +
  '<path d="M6 29h14M6 24l8 5-8 5" fill="none" stroke="#ffb3bd" stroke-width="2.4" stroke-linecap="round"/></svg>';

const SENI_TERBUKA =
  '<svg viewBox="0 0 160 74" aria-hidden="true"><rect x="22" y="14" width="116" height="30" rx="6" fill="none" stroke="#fff" stroke-width="3"/>' +
  '<path d="M6 29h14M6 24l8 5-8 5M154 29h-14M154 24l-8 5 8 5" fill="none" stroke="#ffb3bd" stroke-width="2.4" stroke-linecap="round"/></svg>';

const SENI_DUAHP =
  '<svg viewBox="0 0 160 74" aria-hidden="true"><rect x="12" y="14" width="26" height="46" rx="6" fill="none" stroke="#fff" stroke-width="3"/>' +
  '<rect x="122" y="14" width="26" height="46" rx="6" fill="none" stroke="#fff" stroke-width="3"/>' +
  '<path d="M48 27c6 6 6 14 0 20M56 21c10 10 10 26 0 36M112 27c-6 6-6 14 0 20M104 21c-10 10-10 26 0 36" fill="none" stroke="#ffb3bd" stroke-width="2.6" stroke-linecap="round"/>' +
  '<path d="M66 37h28M66 37l6-5M66 37l6 5M94 37l-6-5M94 37l-6 5" fill="none" stroke="#7dd3fc" stroke-width="2.2" stroke-linecap="round"/></svg>';

const SENI_TABUNG =
  '<svg viewBox="0 0 160 74" aria-hidden="true"><rect x="22" y="14" width="116" height="30" rx="6" fill="none" stroke="#fff" stroke-width="3"/>' +
  '<rect x="136" y="12" width="6" height="34" rx="2" fill="#fff"/><rect x="24" y="30" width="112" height="12" fill="#7dd3fc" opacity=".7"/></svg>';

export function render(s) {
  const duaHp = s.metode !== 'tabung';
  const tertutup = s.mode !== 'terbuka';
  const judulHero = duaHp ? 'Cepat Rambat Bunyi, hanya 2 HP' : 'Resonansi Tabung';

  const pengaturan = duaHp
    ? `
  <section class="kartu">
    <h3>Ukuran &amp; identitas</h3>
    <label class="baris"><span>Nama / panggilan</span>
      <input type="text" data-bind="siswa" value="${esc(s.siswa)}" placeholder="mis. Rani">
    </label>
    <label class="baris"><span>Ralat jarak (m)</span>
      <input type="number" step="0.001" min="0.0001" data-bind="dL" data-num="1" value="${esc(s.dL)}">
    </label>
    <label class="baris"><span>Suhu udara (°C)</span>
      <input type="number" step="0.5" data-bind="suhu" data-num="1" data-rerender="1" value="${esc(s.suhu)}">
    </label>
  </section>

  <section class="kartu">
    <h3>Yang dibutuhkan</h3>
    <ol class="langkah-ol">
      <li>Dua HP dengan app ini terpasang (satu per orang).</li>
      <li>Penggaris atau meteran untuk mengukur jarak antar-HP.</li>
      <li>Ruang lapang dan tenang. Tanpa tabung, tanpa laptop, tanpa internet.</li>
    </ol>
  </section>`
    : `
  <section class="kartu">
    <h3>Jenis tabung</h3>
    <div class="carousel">
      <button class="kartu-mini${tertutup ? ' terpilih' : ''}" data-action="pilih-mode" data-mode="tertutup" aria-pressed="${tertutup}">
        <span class="gambar">${SENI_TERTUTUP}</span>
        <b>Satu ujung tertutup</b><small>Tabung berisi air, ujung atas terbuka.</small>
      </button>
      <button class="kartu-mini${tertutup ? '' : ' terpilih'}" data-action="pilih-mode" data-mode="terbuka" aria-pressed="${!tertutup}">
        <span class="gambar">${SENI_TERBUKA}</span>
        <b>Dua ujung terbuka</b><small>Tabung terbuka di kedua sisi.</small>
      </button>
    </div>
  </section>

  <section class="kartu">
    <h3>Ukuran &amp; identitas</h3>
    <label class="baris"><span>Nama / panggilan</span>
      <input type="text" data-bind="siswa" value="${esc(s.siswa)}" placeholder="mis. Rani">
    </label>
    <label class="baris"><span>Panjang tabung L (m)</span>
      <input type="number" step="0.001" min="0.05" data-bind="L" data-num="1" value="${esc(s.L)}">
    </label>
    <label class="baris"><span>Ralat L (m)</span>
      <input type="number" step="0.0005" min="0.0001" data-bind="dL" data-num="1" value="${esc(s.dL)}">
    </label>
    <label class="baris"><span>Suhu udara (°C)</span>
      <input type="number" step="0.5" data-bind="suhu" data-num="1" data-rerender="1" value="${esc(s.suhu)}">
    </label>
  </section>`;

  const html = `
  <section class="kartu hero">
    <div class="hero-teks">
      <span class="kecil-atas">Eksperimen</span>
      <span class="besar">${judulHero}</span>
      <span class="angka-besar">v teori ${angka(s.vTeori, 1)} <b>m/s</b> pada ${angka(s.suhu, 1)} °C</span>
    </div>
    <div class="hero-seni">${SENI_HERO}</div>
  </section>

  <section class="kartu">
    <h3>Metode percobaan</h3>
    <div class="carousel">
      <button class="kartu-mini${duaHp ? ' terpilih' : ''}" data-action="pilih-metode" data-metode="duahp" aria-pressed="${duaHp}">
        <span class="gambar">${SENI_DUAHP}</span>
        <b>Dua HP (tanpa alat)</b><small>HP saling memancarkan dan menangkap bunyi.</small>
      </button>
      <button class="kartu-mini${duaHp ? '' : ' terpilih'}" data-action="pilih-metode" data-metode="tabung" aria-pressed="${!duaHp}">
        <span class="gambar">${SENI_TABUNG}</span>
        <b>Resonansi tabung</b><small>Perlu tabung atau botol, satu HP.</small>
      </button>
    </div>
  </section>

  ${pengaturan}

  <section class="kartu">
    <h3>Keselamatan</h3>
    <div class="peringatan" style="margin-top:0">⚠️ ${esc(PERINGATAN_DENGAR)} Volume dibatasi ${angka(BATAS_VOLUME * 100, 0)}%.</div>
  </section>

  <section class="kartu">
    <h3>Data percobaan</h3>
    <p class="muted">Semua tersimpan di perangkat ini dan jalan tanpa internet. Tidak perlu akun, server, atau AI. Rekaman audio tidak pernah disimpan atau dikirim.</p>
    <div class="baris-tombol">
      <button data-action="simpan">Simpan</button>
      <button data-action="muat-terbaru">Muat terbaru</button>
      <button data-action="baru">Baru</button>
    </div>
  </section>
  `;

  const nav = `
    <button class="pindah-btn utama" data-action="ke-prediksi">Mulai → Prediksi</button>`;

  return { html, nav };
}

export const aksi = {
  'pilih-metode': (btn, e, api) => {
    api.state.metode = btn.dataset.metode === 'tabung' ? 'tabung' : 'duahp';
    api.render();
  },
  'pilih-mode': (btn, e, api) => {
    api.state.mode = btn.dataset.mode === 'terbuka' ? 'terbuka' : 'tertutup';
    api.render();
  },
  'ke-prediksi': (btn, e, api) => {
    api.state.langkah = 'prediksi';
    api.render();
  },
  simpan: async (btn, e, api) => {
    await api.simpan();
    api.render();
  },
  'muat-terbaru': async (btn, e, api) => {
    await api.muatTerbaru();
    api.render();
  },
  baru: (btn, e, api) => {
    api.baru();
    api.render();
  },
};
