// src/ui/screens/prediksi.js
// Layar Prediksi (P dari POE).

import { esc } from '../komponen.js';

const PERTANYAAN = [
  'Apa yang kamu duga akan terjadi pada amplitudo suara saat frekuensi nada didekatkan ke frekuensi resonansi tabung?',
  'Menurutmu, bagaimana frekuensi resonansi berubah bila tabung dibuat lebih panjang?',
];

const PERTANYAAN_DUA_HP = [
  'Bila jarak antar-HP dibuat dua kali lebih jauh, bagaimana selang waktu bunyi sampai ke HP lain? Mengapa?',
  'Menurutmu, apakah volume atau tinggi nada mengubah kecepatan bunyi di udara?',
];

export function render(s) {
  const daftarTanya = s.metode === 'tabung' ? PERTANYAAN : PERTANYAAN_DUA_HP;
  const html = `
  <section class="kartu">
    <h2>Prediksi</h2>
    <p class="muted">Tulis dugaanmu sebelum mengukur. Tidak apa-apa bila salah - ini titik awal penyelidikan.</p>
    <div class="daftar">
      ${daftarTanya.map((p, i) => `<div class="item"><span class="item-no">${i + 1}</span><div class="item-info"><b>${esc(p)}</b></div></div>`).join('')}
    </div>
    <textarea rows="7" data-bind="prediksi" placeholder="Prediksimu...">${esc(s.prediksi)}</textarea>
  </section>
  `;

  const nav = `
    <button class="pindah-btn" data-action="ke-siapkan">← Siapkan</button>
    <button class="pindah-btn utama" data-action="ke-ukur">Lanjut → Ukur</button>`;

  return { html, nav };
}

export const aksi = {
  'ke-siapkan': (btn, e, api) => {
    api.state.langkah = 'siapkan';
    api.render();
  },
  'ke-ukur': (btn, e, api) => {
    api.state.langkah = 'ukur';
    api.render();
  },
};
