// src/export/summary.js
// Ringkasan hasil dalam teks (untuk laporan / Lembar Hasil).

import { unduhTeks, namaBerkas } from './file.js';
import { xUntukN, vTeori, selisihPersen } from '../analysis/physics.js';

const f2 = (x) => (Number.isFinite(Number(x)) ? Number(x).toFixed(2) : '-');
const f4 = (x) => (Number.isFinite(Number(x)) ? Number(x).toFixed(4) : '-');

export function ringkasan(p) {
  const h = p.hasilSiswa || {};
  const garis = [];
  garis.push('RINGKASAN PERCOBAAN - SonaLab');
  garis.push('==============================');
  garis.push(`Nama          : ${p.siswa || '-'}`);
  garis.push(`Tanggal       : ${(p.diperbarui || new Date().toISOString()).slice(0, 10)}`);
  if (p.metode === 'duahp') {
    garis.push('Metode        : dua HP (waktu tempuh bunyi)');
    garis.push(`Ralat jarak   : ${f4(p.dL)} m`);
  } else {
    garis.push(`Mode tabung   : ${p.mode === 'terbuka' ? 'dua ujung terbuka' : 'satu ujung tertutup'}`);
    garis.push(`Panjang L     : ${f4(p.L)} m  (ralat ${f4(p.dL)} m)`);
  }
  garis.push(`Suhu udara    : ${f2(p.suhu)} C`);
  garis.push('');
  garis.push(`Prediksi      : ${p.prediksi || '-'}`);
  garis.push('');
  if (p.metode === 'duahp') {
    garis.push('Data dua HP:');
    garis.push('  jarak D (m)   dt (ms)');
    for (const k of p.jarak || []) {
      garis.push(`  ${f4(k.d_m).padStart(11)}  ${f2(k.dt_ms).padStart(9)}${k.dipakai ? '' : '  (tidak dipakai)'}`);
    }
  } else {
    garis.push('Data puncak resonansi:');
    garis.push('  n   x     f (Hz)      ralat (Hz)');
  }
  for (const k of p.metode === 'duahp' ? [] : p.puncak || []) {
    garis.push(
      `  ${String(k.n).padEnd(3)} ${String(xUntukN(p.mode, k.n)).padEnd(5)} ${f2(k.f_hz).padStart(9)}  ${f2(k.ralat_hz).padStart(9)}${k.dipakai ? '' : '  (tidak dipakai)'}`
    );
  }
  garis.push('');
  garis.push('Lembar Hasil (isian siswa):');
  garis.push(`  gradien       : ${h.gradien || '-'} ${p.metode === 'duahp' ? 'ms per m' : 'Hz per satuan x'}  (ralat ${h.dgradien || '-'})`);
  garis.push(`  v             : ${h.v || '-'} m/s  (ralat ${h.dv || '-'} m/s)`);
  garis.push(`  v teori       : ${f2(p.vTeori)} m/s`);
  if (h.v && p.vTeori) {
    garis.push(`  selisih       : ${f2(selisihPersen(Number(h.v), p.vTeori))} %`);
  }
  garis.push('');
  garis.push(`Penjelasan    : ${p.penjelasan || '-'}`);
  if (p.umpanBalik) {
    garis.push('');
    garis.push(`Umpan balik (${p.umpanBalik.sumber}) : ${p.umpanBalik.teks}`);
  }
  return garis.join('\n');
}

export function eksporRingkasan(p) {
  unduhTeks(ringkasan(p), namaBerkas(p, 'txt'));
}

export { vTeori };
