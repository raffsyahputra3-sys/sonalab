// src/ui/state.js
// State aplikasi + persistensi (IndexedDB via storage/db.js).

import { simpanPercobaan, muatPercobaan, daftarPercobaan, hapusPercobaan } from '../storage/db.js';
import { vTeori } from '../analysis/physics.js';
import { setAiAktif } from '../ai/client.js';

const KUNCI_TERAKHIR = 'sonalab:terakhir';

export function stateAwal() {
  return {
    id: null,
    langkah: 'siapkan',
    siswa: '',
    metode: 'duahp', // 'duahp' (dua HP, tanpa alat) | 'tabung'
    mode: 'tertutup',
    L: 0.5,
    dL: 0.001,
    suhu: 27,
    prediksi: '',
    penjelasan: '',
    umpanBalik: null,
    puncak: [],
    jarak: [], // metode dua HP: { d_m, dt_ms, dipakai }
    peran: 1, // 1 = HP memancar duluan, 2 = HP menjawab
    jarakSekarang: '',
    iSayaMs: '',
    mitraMs: '',
    hasilSiswa: { gradien: '', dgradien: '', v: '', dv: '' },
    acuan: null,
    vTeori: null,
    aiAktif: false,
    tampilGarisAcuan: false,
    nadaAktif: false,
    nadaFreq: 440,
    pesan: null,
  };
}

export const state = stateAwal();

export function setPath(obj, path, value) {
  const parts = String(path).split('.');
  let cur = obj;
  for (let i = 0; i < parts.length - 1; i++) cur = cur[parts[i]];
  cur[parts[parts.length - 1]] = value;
}

export function pesan(teks, tipe = 'info') {
  state.pesan = teks ? { teks, tipe } : null;
}

export function hitungTurunan() {
  state.vTeori = vTeori(Number(state.suhu) || 0);
  setAiAktif(!!state.aiAktif);
  return state.vTeori;
}

export async function simpan() {
  hitungTurunan();
  try {
    const rec = await simpanPercobaan(state);
    state.id = rec.id;
    try {
      localStorage.setItem(KUNCI_TERAKHIR, rec.id);
    } catch {
      /* localStorage bisa diblokir */
    }
    pesan('Percobaan disimpan.', 'sukses');
    return rec;
  } catch (e) {
    pesan('Gagal menyimpan: ' + e.message, 'galat');
    return null;
  }
}

export async function muat(id) {
  const rec = await muatPercobaan(id);
  if (!rec) {
    pesan('Percobaan tidak ditemukan.', 'galat');
    return null;
  }
  Object.assign(state, stateAwal(), rec);
  hitungTurunan();
  pesan('Percobaan dimuat.', 'sukses');
  return rec;
}

export async function muatTerbaru() {
  try {
    const id = localStorage.getItem(KUNCI_TERAKHIR);
    if (id) return await muat(id);
  } catch {
    /* abaikan */
  }
  const semua = await daftarPercobaan();
  if (semua.length) return muat(semua[0].id);
  pesan('Belum ada percobaan tersimpan.', 'info');
  return null;
}

export async function daftar() {
  return daftarPercobaan();
}

export async function hapus(id) {
  await hapusPercobaan(id);
  pesan('Percobaan dihapus.', 'sukses');
}

export function baru() {
  Object.assign(state, stateAwal());
  hitungTurunan();
  pesan('Percobaan baru.', 'sukses');
}
