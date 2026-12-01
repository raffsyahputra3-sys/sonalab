// src/ui/screens/konsep.js
// Halaman Konsep: rumus, ilustrasi SVG, kalkulator mini, contoh soal.

import { esc, angka } from '../komponen.js';
import { RUMUS, ILUSTRASI_SVG, CONTOH_SOAL } from '../../content/konsep.js';
import { vTeori } from '../../analysis/physics.js';
import { state } from '../state.js';

export function render() {
  const html = `
  <section class="kartu">
    <h2>Konsep</h2>
    <p class="muted">Resonansi tabung dan kecepatan bunyi.</p>
    <div class="ilustrasi">${ILUSTRASI_SVG}</div>
  </section>

  ${state.metode === 'duahp' ? `
  <section class="kartu">
    <h3>Cara kerja metode dua HP</h3>
    <p>Tiap HP memancarkan chirp pendek (2-6 kHz) dan merekam. Aplikasi mencari posisi chirp di rekaman dengan korelasi-silang, lalu menghitung selang waktu antara chirp sendiri dan chirp HP lain.</p>
    <p><code>i<sub>1</sub> = T + D/v</code> dan <code>i<sub>2</sub> = D/v − T</code>, sehingga <code>i<sub>1</sub> + i<sub>2</sub> = 2D/v</code>.</p>
    <p class="muted">T = selisih saat kedua HP memancar (berbeda tiap percobaan). T dan latensi speaker/mic hilang saat dijumlahkan, jadi jam kedua HP tidak perlu disamakan.</p>
  </section>` : ''}

  <section class="kartu">
    <h3>Rumus dasar</h3>
    <dl class="rumus">
      ${RUMUS.map(
        (r) => `<dt>${esc(r.nama)}</dt><dd><code>${esc(r.rumus)}</code><p class="muted kecil">${esc(r.keterangan)}</p></dd>`
      ).join('')}
    </dl>
  </section>

  <section class="kartu">
    <h3>Kalkulator mini</h3>

    <div class="kalkulator">
      <p class="muted kecil">lambda = v / f</p>
      <label class="baris"><span>v (m/s)</span><input id="k1-v" type="number" step="0.1" value="343"></label>
      <label class="baris"><span>f (Hz)</span><input id="k1-f" type="number" step="1" value="440"></label>
      <p>lambda = <strong id="k1-hasil">-</strong></p>
    </div>

    <div class="kalkulator">
      <p class="muted kecil">v = lambda x f</p>
      <label class="baris"><span>lambda (m)</span><input id="k2-l" type="number" step="0.001" value="0.78"></label>
      <label class="baris"><span>f (Hz)</span><input id="k2-f" type="number" step="1" value="440"></label>
      <p>v = <strong id="k2-hasil">-</strong></p>
    </div>

    <div class="kalkulator">
      <p class="muted kecil">v teori dari suhu: v = 331,3 x akar(1 + T/273,15)</p>
      <label class="baris"><span>T (°C)</span><input id="k3-t" type="number" step="0.5" value="${esc(state.suhu)}"></label>
      <p>v = <strong id="k3-hasil">-</strong></p>
    </div>
  </section>

  <section class="kartu">
    <h3>Contoh soal</h3>
    ${CONTOH_SOAL.map(
      (c, i) => `<details class="langkah"${i === 0 ? ' open' : ''}><summary>Soal ${i + 1}</summary><p>${esc(c.soal)}</p><p class="muted">Jawab: ${esc(c.jawab)}</p></details>`
    ).join('')}
  </section>

  `;

  const nav = `
    <button class="pindah-btn" data-action="ke-hasil">← Lembar Hasil</button>
    <button class="pindah-btn utama" data-action="ke-siapkan">Siapkan percobaan baru →</button>`;

  return { html, mount, nav };
}

function mount(root) {
  const q = (id) => root.querySelector(id);
  const angkaAtau = (el) => {
    const v = Number(el.value);
    return Number.isFinite(v) ? v : NaN;
  };
  const tampil = (el, v, satuan) => {
    el.textContent = Number.isFinite(v) ? `${angka(v, 3)} ${satuan}` : '-';
  };

  const k1v = q('#k1-v');
  const k1f = q('#k1-f');
  const k1h = q('#k1-hasil');
  const k2l = q('#k2-l');
  const k2f = q('#k2-f');
  const k2h = q('#k2-hasil');
  const k3t = q('#k3-t');
  const k3h = q('#k3-hasil');

  const hitung1 = () => tampil(k1h, angkaAtau(k1v) / angkaAtau(k1f), 'm');
  const hitung2 = () => tampil(k2h, angkaAtau(k2l) * angkaAtau(k2f), 'm/s');
  const hitung3 = () => tampil(k3h, vTeori(angkaAtau(k3t)), 'm/s');

  [k1v, k1f].forEach((el) => el.addEventListener('input', hitung1));
  [k2l, k2f].forEach((el) => el.addEventListener('input', hitung2));
  k3t.addEventListener('input', hitung3);
  hitung1();
  hitung2();
  hitung3();
}

export const aksi = {
  'ke-hasil': (btn, e, api) => {
    state.langkah = 'hasil';
    api.render();
  },
};
