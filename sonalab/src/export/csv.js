// src/export/csv.js
// Ekspor tabel puncak + hasil lembar kerja ke CSV.

import { unduhTeks, namaBerkas } from './file.js';
import { xUntukN } from '../analysis/physics.js';

function sel(v) {
  if (v === null || v === undefined) return '';
  const s = String(v);
  return /[",;\n]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s;
}

export function toCsv(percobaan) {
  const p = percobaan || {};
  const baris = [];
  baris.push(['# SonaLab - data percobaan'].join(';'));
  baris.push(['nama', sel(p.siswa)].join(';'));
  baris.push(['tanggal', sel((p.diperbarui || new Date().toISOString()).slice(0, 10))].join(';'));
  baris.push(['metode', sel(p.metode || 'tabung')].join(';'));
  baris.push(['mode_tabung', sel(p.mode)].join(';'));
  baris.push(['panjang_L_m', sel(p.L)].join(';'));
  baris.push(['ralat_L_m', sel(p.dL)].join(';'));
  baris.push(['suhu_C', sel(p.suhu)].join(';'));
  baris.push([]);

  baris.push(['Prediksi', sel(p.prediksi)].join(';'));
  baris.push(['Penjelasan', sel(p.penjelasan)].join(';'));
  baris.push([]);

  baris.push(['n', 'x', 'f_hz', 'ralat_hz', 'dipakai'].join(';'));
  for (const k of p.puncak || []) {
    baris.push(
      [k.n, xUntukN(p.mode, k.n), round(k.f_hz, 2), round(k.ralat_hz, 3), k.dipakai ? 1 : 0].join(';')
    );
  }
  baris.push([]);

  if ((p.jarak || []).length) {
    baris.push(['jarak_m', 'dt_ms', 'dipakai'].join(';'));
    for (const k of p.jarak) baris.push([round(k.d_m, 3), round(k.dt_ms, 3), k.dipakai ? 1 : 0].join(';'));
    baris.push([]);
  }

  const h = p.hasilSiswa || {};
  baris.push(['# Lembar Hasil (isian siswa)'].join(';'));
  baris.push(['gradien', sel(h.gradien)].join(';'));
  baris.push(['ralat_gradien', sel(h.dgradien)].join(';'));
  baris.push(['v_m_s', sel(h.v)].join(';'));
  baris.push(['ralat_v_m_s', sel(h.dv)].join(';'));
  baris.push(['v_teori_m_s', sel(round(p.vTeori, 2))].join(';'));
  if (p.acuan) {
    baris.push(['# Acuan (pemeriksaan opsional, jangan dibagikan ke siswa)'].join(';'));
    baris.push(['acuan_gradien', round(p.acuan.b, 3)].join(';'));
    baris.push(['acuan_ralat_gradien', round(p.acuan.db, 3)].join(';'));
    baris.push(['acuan_v_m_s', round(p.acuan.v, 2)].join(';'));
    baris.push(['acuan_ralat_v_m_s', round(p.acuan.dv, 2)].join(';'));
    baris.push(['acuan_r2', round(p.acuan.r2, 4)].join(';'));
    baris.push(['acuan_selisih_vs_teori_persen', round(p.acuan.selisih, 2)].join(';'));
  }
  return baris.join('\r\n');
}

function round(x, d) {
  if (x === null || x === undefined || x === '' || isNaN(x)) return '';
  return Number(x).toFixed(d);
}

export function eksporCsv(percobaan) {
  unduhTeks('\uFEFF' + toCsv(percobaan), namaBerkas(percobaan, 'csv'), 'text/csv;charset=utf-8');
}
