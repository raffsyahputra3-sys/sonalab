// src/analysis/physics.js
// Hubungan fisis resonansi tabung. NILAI ACUAN — TERSEMBUNYI DARI SISWA.

/**
 * x untuk harmonic ke-n.
 * - 'tertutup' (satu ujung tertutup): f_n = (2n-1) v / (4L)  -> x = 2n-1, v = 4L*gradien
 * - 'terbuka' (dua ujung terbuka):    f_n = n v / (2L)        -> x = n,   v = 2L*gradien
 */
export function xUntukN(mode, n) {
  return mode === 'terbuka' ? n : 2 * n - 1;
}

/** Faktor pengali v = k * L * gradien. */
export function faktorV(mode) {
  return mode === 'terbuka' ? 2 : 4;
}

/** v dari gradien grafik f vs x. */
export function vDariGradien(mode, gradien, L) {
  return faktorV(mode) * L * gradien;
}

/** v beserta ralatnya: v = k * L * m. */
export function ralatV(mode, L, dL, m, dm) {
  const k = faktorV(mode);
  const v = k * L * m;
  const rel = Math.sqrt((dL / L) ** 2 + (dm / m) ** 2);
  return { v, dv: Math.abs(v) * rel };
}

/** Kecepatan bunyi di udara sebagai fungsi suhu (Celsius). */
export function vTeori(suhuC) {
  return 331.3 * Math.sqrt(1 + suhuC / 273.15);
}

/** Panjang gelombang dari v dan f. */
export function lambda(v, f) {
  return v / f;
}

/** Selisih persen |a-b|/b * 100. */
export function selisihPersen(a, b) {
  if (!b) return NaN;
  return (Math.abs(a - b) / Math.abs(b)) * 100;
}

/**
 * Metode Dua HP: grafik y = dt (ms) terhadap x = jarak (m); dt = 2D/v -> gradien b (ms/m).
 * v = 2000 / b (m/s), ralat relatif v = ralat relatif b.
 */
export function vDuaHp(b, db = 0) {
  const v = 2000 / b;
  return { v, dv: Math.abs(v) * Math.abs(db / b) };
}
