// src/analysis/uncertainty.js
// Perambatan ralat. Bagian modul nilai acuan (tersembunyi dari siswa).

/**
 * Perambatan ralat umum: sigma = sqrt( sum (df/dxi * sigma_i)^2 ).
 * Turunan parsial dihitung numerik (beda tengah).
 * @param {(...args:number[]) => number} fn
 * @param {number[]} nilai
 * @param {number[]} sigma
 */
export function propagate(fn, nilai, sigma) {
  const y0 = fn(...nilai);
  const grads = nilai.map((v, i) => {
    const h = Math.max(Math.abs(v) * 1e-6, 1e-9);
    const atas = nilai.slice();
    const bawah = nilai.slice();
    atas[i] = v + h;
    bawah[i] = v - h;
    return (fn(...atas) - fn(...bawah)) / (2 * h);
  });
  const variansi = grads.reduce((s, g, i) => s + (g * sigma[i]) ** 2, 0);
  return { value: y0, sigma: Math.sqrt(variansi), grads };
}

/** Ralat hasil kali: v = k * x1 * x2 * ... (k konstan). */
export function ralatHasilKali(nilai, sigma) {
  const v = nilai.reduce((a, b) => a * b, 1);
  const rel = Math.sqrt(
    nilai.reduce((s, x, i) => s + (sigma[i] / x) ** 2, 0)
  );
  return { value: v, sigma: Math.abs(v) * rel };
}
