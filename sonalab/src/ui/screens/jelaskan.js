// src/ui/screens/jelaskan.js
// Layar Jelaskan (E dari POE): penjelasan siswa + umpan balik (AI opsional).

import { esc } from '../komponen.js';
import { mintaUmpanBalik, aiSiap } from '../../ai/client.js';
import { state, pesan } from '../state.js';

export function render() {
  const u = state.umpanBalik;
  const html = `
  <section class="kartu">
    <h2>Jelaskan</h2>
    <p class="muted">Jelaskan mengapa data yang kamu peroleh seperti itu. Hubungkan jarak, waktu tempuh, dan kecepatan bunyi (atau panjang tabung, panjang gelombang, dan frekuensi bila memakai tabung).</p>
    <textarea rows="7" data-bind="penjelasan" placeholder="Penjelasanmu...">${esc(state.penjelasan)}</textarea>
    <div class="baris-tombol">
      <button data-action="minta-umpan-balik">Minta umpan balik</button>
      <span class="muted kecil">${aiSiap() ? 'Umpan balik AI aktif.' : 'Umpan balik otomatis bawaan, jalan offline.'}</span>
    </div>
  </section>

  ${u ? `
  <section class="kartu umpan">
    <h3>${esc(u.label)}</h3>
    <p>${esc(u.teks)}</p>
  </section>` : ''}

  `;

  const nav = `
    <button class="pindah-btn" data-action="ke-ukur">← Ukur</button>
    <button class="pindah-btn utama" data-action="ke-hasil">Lanjut → Lembar Hasil</button>`;

  return { html, nav };
}

export const aksi = {
  'minta-umpan-balik': async (btn, e, api) => {
    btn.disabled = true;
    const teksLama = btn.textContent;
    btn.textContent = 'Memproses...';
    try {
      const hasil = await mintaUmpanBalik({
        prediksi: state.prediksi,
        penjelasan: state.penjelasan,
        konteks:
          state.metode === 'duahp'
            ? `metode dua HP, suhu ${state.suhu} C`
            : `mode tabung ${state.mode}, panjang ${state.L} m, suhu ${state.suhu} C`,
      });
      state.umpanBalik = hasil;
      pesan('Umpan balik diperbarui.', 'sukses');
    } catch (err) {
      pesan('Gagal memproses umpan balik: ' + err.message, 'galat');
    } finally {
      btn.disabled = false;
      btn.textContent = teksLama;
      api.render();
    }
  },
  'ke-ukur': (btn, e, api) => {
    state.langkah = 'ukur';
    api.render();
  },
  'ke-hasil': (btn, e, api) => {
    state.langkah = 'hasil';
    api.render();
  },
};
