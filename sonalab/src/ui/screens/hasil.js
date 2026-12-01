// src/ui/screens/hasil.js
// Lembar Hasil: Panduan Pengerjaan + isian hitungan siswa + pemeriksaan opsional.

import { esc, angka, subtab } from '../komponen.js';
import { gambarGrafik } from '../grafik.js';
import { regresiDariTitik } from '../../analysis/regression.js';
import { ralatV, selisihPersen, vTeori, xUntukN, vDuaHp } from '../../analysis/physics.js';
import { LANGKAH, LANGKAH_DUA_HP } from '../../guide/guide.js';
import { eksporCsv } from '../../export/csv.js';
import { eksporRingkasan } from '../../export/summary.js';
import { eksporPng } from '../../export/png.js';
import { state, pesan, hitungTurunan } from '../state.js';

let tabAktif = 'panduan';

function duaHp() {
  return state.metode !== 'tabung';
}

function labelX() {
  if (duaHp()) return 'jarak D (m)';
  return state.mode === 'terbuka' ? 'n' : '2n - 1';
}

function titikData() {
  if (duaHp()) {
    return state.jarak
      .filter((k) => k.dipakai)
      .map((k) => ({ x: Number(k.d_m) || 0, y: Number(k.dt_ms) || 0, label: '' }));
  }
  return state.puncak
    .filter((k) => k.dipakai)
    .map((k) => ({
      x: xUntukN(state.mode, Number(k.n) || 0),
      y: Number(k.f_hz) || 0,
      yerr: Number(k.ralat_hz) || 0,
      label: 'n' + k.n,
    }));
}

function panduanHtml() {
  return (duaHp() ? LANGKAH_DUA_HP : LANGKAH).map(
    (l, i) => `
    <details class="langkah"${i === 0 ? ' open' : ''}>
      <summary>${esc(l.judul)}</summary>
      <ul>${l.isi.map((t) => `<li>${esc(t)}</li>`).join('')}</ul>
      ${l.petunjuk?.length ? `<p class="muted kecil">Petunjuk:</p><ul class="petunjuk">${l.petunjuk.map((t) => `<li>${esc(t)}</li>`).join('')}</ul>` : ''}
    </details>`
  ).join('');
}

function blokAcuan() {
  const a = state.acuan;
  if (!a) return '';
  const h = state.hasilSiswa;
  const baris = [
    ['gradien', h.gradien, a.b, 3, duaHp() ? 'ms per m' : 'Hz per satuan x'],
    ['ralat gradien', h.dgradien, a.db, 3, 'Hz'],
    ['v', h.v, a.v, 2, 'm/s'],
    ['ralat v', h.dv, a.dv, 2, 'm/s'],
  ]
    .map(
      ([nama, siswa, acuan, d, sat]) => `
      <tr>
        <td>${esc(nama)}</td>
        <td class="tengah">${siswa === '' || siswa === undefined ? '-' : angka(siswa, d)}</td>
        <td class="tengah">${angka(acuan, d)}</td>
        <td class="muted kecil">${sat}</td>
      </tr>`
    )
    .join('');
  return `
  <section class="kartu acuan">
    <h3>Pemeriksaan (nilai acuan) — jangan ditunjukkan ke siswa sebelum selesai</h3>
    <table class="tabel">
      <thead><tr><th>Besaran</th><th>Jawabanmu</th><th>Acuan</th><th></th></tr></thead>
      <tbody>${baris}</tbody>
    </table>
    <p class="muted">Kesesuaian garis (R²) = <strong>${angka(a.r2, 4)}</strong>. Selisih v acuan terhadap teori = <strong>${angka(a.selisih, 2)} %</strong>.</p>
  </section>`;
}

function htmlPanduan() {
  return `
  <section class="kartu">
    <h3>Panduan Pengerjaan</h3>
    <p class="muted">Kerjakan hitunganmu di buku/lembar kerja, lalu isikan hasilnya di tab Isian.</p>
    ${panduanHtml()}
  </section>`;
}

function htmlIsian() {
  const h = state.hasilSiswa || {};
  const vt = state.vTeori;
  return `
  <section class="kartu">
    <h3>Isian siswa</h3>
    <label class="baris"><span>Gradien grafik (${duaHp() ? 'ms per m' : 'Hz per satuan x'})</span>
      <input type="number" step="0.01" data-bind="hasilSiswa.gradien" data-num="1" value="${esc(h.gradien)}">
    </label>
    <label class="baris"><span>Ralat gradien</span>
      <input type="number" step="0.01" data-bind="hasilSiswa.dgradien" data-num="1" value="${esc(h.dgradien)}">
    </label>
    <label class="baris"><span>Kecepatan bunyi v (m/s)</span>
      <input type="number" step="0.1" data-bind="hasilSiswa.v" data-num="1" value="${esc(h.v)}">
    </label>
    <label class="baris"><span>Ralat v (m/s)</span>
      <input type="number" step="0.1" data-bind="hasilSiswa.dv" data-num="1" value="${esc(h.dv)}">
    </label>
    <p class="muted" style="margin-top:10px">v teori pada ${angka(state.suhu, 1)} °C: <strong>${angka(vt, 1)} m/s</strong>${
      h.v !== '' && h.v !== undefined ? ` — selisih <strong>${angka(selisihPersen(Number(h.v), vt), 2)} %</strong>` : ''
    }</p>
  </section>`;
}

function htmlGrafikEkspor() {
  return `
  <section class="kartu">
    <h3>${duaHp() ? 'Grafik dt terhadap D' : 'Grafik f terhadap x'}</h3>
    <canvas id="grafik-hasil" class="kanvas-grafik"></canvas>
    <div class="baris-tombol">
      <button data-action="periksa">Periksa (opsional, menampilkan acuan)</button>
      <button data-action="toggle-garis-hasil"${state.acuan ? '' : ' disabled'}>${state.tampilGarisAcuan ? 'Sembunyikan garis acuan' : 'Tampilkan garis acuan'}</button>
      <button data-action="sembunyikan-acuan"${state.acuan ? '' : ' disabled'}>Sembunyikan pemeriksaan</button>
    </div>
  </section>

  ${blokAcuan()}

  <section class="kartu">
    <h3>Ekspor</h3>
    <div class="baris-tombol">
      <button data-action="ekspor-csv">CSV</button>
      <button data-action="ekspor-png">PNG grafik</button>
      <button data-action="ekspor-ringkasan">Ringkasan (teks)</button>
      <button data-action="simpan">Simpan</button>
    </div>
  </section>`;
}

export function render() {
  hitungTurunan();
  const tabs = subtab(
    [
      ['panduan', 'Panduan'],
      ['isian', 'Isian'],
      ['grafik', 'Grafik & Ekspor'],
    ],
    tabAktif,
    'tab-hasil'
  );
  const isi = tabAktif === 'isian' ? htmlIsian() : tabAktif === 'grafik' ? htmlGrafikEkspor() : htmlPanduan();
  const html = `${tabs}${isi}`;

  const nav = `
    <button class="pindah-btn" data-action="ke-jelaskan">← Jelaskan</button>
    <button class="pindah-btn utama" data-action="ke-konsep">Halaman Konsep →</button>`;

  return { html, mount, nav };
}

function mount(root) {
  const kanvas = root.querySelector('#grafik-hasil');
  if (!kanvas) return;
  gambarGrafik(kanvas, titikData(), {
    labelX: labelX(),
    labelY: duaHp() ? 'dt (ms)' : 'f (Hz)',
    garis: state.tampilGarisAcuan && state.acuan ? { a: state.acuan.a, b: state.acuan.b } : null,
  });
}

export const aksi = {
  'tab-hasil': (btn, e, api) => {
    tabAktif = ['panduan', 'isian', 'grafik'].includes(btn.dataset.tab) ? btn.dataset.tab : 'panduan';
    api.render();
  },
  periksa: (btn, e, api) => {
    if (duaHp()) {
      const pakai = state.jarak.filter((k) => k.dipakai);
      if (pakai.length < 2) {
        pesan('Perlu minimal 2 titik jarak yang dipakai untuk memeriksa.', 'galat');
        api.render();
        return;
      }
      try {
        const reg = regresiDariTitik(pakai.map((k) => ({ x: Number(k.d_m), y: Number(k.dt_ms) })));
        if (!(reg.b > 0)) throw new Error('gradien tidak positif; periksa data jarak dan dt.');
        const { v, dv } = vDuaHp(reg.b, reg.db);
        const vt = vTeori(Number(state.suhu));
        state.acuan = { a: reg.a, b: reg.b, da: reg.da, db: reg.db, r2: reg.r2, n: reg.n, v, dv, vt, selisih: selisihPersen(v, vt) };
        state.tampilGarisAcuan = true;
        pesan('Pemeriksaan selesai. Nilai acuan hanya untuk guru/pembandingmu sendiri.', 'info');
      } catch (err) {
        state.acuan = null;
        pesan('Tidak dapat memeriksa: ' + err.message, 'galat');
      }
      api.render();
      return;
    }
    const dipakai = state.puncak.filter((k) => k.dipakai);
    if (dipakai.length < 2) {
      pesan('Perlu minimal 2 titik (n) yang dipakai untuk memeriksa.', 'galat');
      api.render();
      return;
    }
    try {
      const titik = dipakai.map((k) => ({ x: xUntukN(state.mode, Number(k.n)), y: Number(k.f_hz) }));
      const reg = regresiDariTitik(titik);
      const { v, dv } = ralatV(state.mode, Number(state.L), Number(state.dL), reg.b, reg.db);
      const vt = vTeori(Number(state.suhu));
      state.acuan = {
        a: reg.a,
        b: reg.b,
        da: reg.da,
        db: reg.db,
        r2: reg.r2,
        n: reg.n,
        v,
        dv,
        vt,
        selisih: selisihPersen(v, vt),
      };
      state.tampilGarisAcuan = true;
      pesan('Pemeriksaan selesai. Nilai acuan hanya untuk guru/pembandingmu sendiri.', 'info');
    } catch (err) {
      state.acuan = null;
      pesan('Tidak dapat memeriksa: ' + err.message, 'galat');
    }
    api.render();
  },
  'toggle-garis-hasil': (btn, e, api) => {
    state.tampilGarisAcuan = !state.tampilGarisAcuan;
    api.render();
  },
  'sembunyikan-acuan': (btn, e, api) => {
    state.acuan = null;
    state.tampilGarisAcuan = false;
    pesan('Nilai acuan disembunyikan.', 'info');
    api.render();
  },
  'ekspor-csv': (btn, e, api) => {
    try {
      eksporCsv(state);
      pesan('CSV diunduh.', 'sukses');
    } catch (err) {
      pesan('Gagal ekspor CSV: ' + err.message, 'galat');
    }
    api.render();
  },
  'ekspor-png': async (btn, e, api) => {
    try {
      const kanvas = document.getElementById('grafik-hasil');
      await eksporPng(kanvas, state);
      pesan('PNG diunduh.', 'sukses');
    } catch (err) {
      pesan('Gagal ekspor PNG: ' + err.message, 'galat');
    }
    api.render();
  },
  'ekspor-ringkasan': (btn, e, api) => {
    try {
      eksporRingkasan(state);
      pesan('Ringkasan diunduh.', 'sukses');
    } catch (err) {
      pesan('Gagal ekspor ringkasan: ' + err.message, 'galat');
    }
    api.render();
  },
  simpan: async (btn, e, api) => {
    await api.simpan();
    api.render();
  },
  'ke-jelaskan': (btn, e, api) => {
    state.langkah = 'jelaskan';
    api.render();
  },
  'ke-konsep': (btn, e, api) => {
    state.langkah = 'konsep';
    api.render();
  },
};
