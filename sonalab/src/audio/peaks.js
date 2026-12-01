// src/audio/peaks.js
// Deteksi puncak + interpolasi parabolik pada bin terbesar.
// Lihat ROADMAP-MVP §2 dan §5 (uji: sinus sintetis + noise pada SNR berbeda).

import { magnitudeSpectrum } from './fft.js';

/**
 * Interpolasi parabolik di sekitar bin puncak.
 * @returns {{ delta: number, peak: number }} delta = pergeseran bin dari bin tengah (-0.5..0.5)
 */
export function parabolicInterpolation(yL, yC, yR) {
  const denom = yL - 2 * yC + yR;
  if (!isFinite(denom) || denom === 0) return { delta: 0, peak: yC };
  let delta = (0.5 * (yL - yR)) / denom;
  if (!isFinite(delta) || delta < -0.5 || delta > 0.5) delta = 0;
  const peak = yC - 0.25 * (yL - yR) * delta;
  return { delta, peak };
}

/**
 * Perkiraan ralat frekuensi (heuristik) dari SNR puncak.
 * Dasar: resolusi interpolasi ~ setengah lebar bin, diperbaiki oleh akar SNR.
 */
export function ralatFrekuensi(peakMag, floor, binHz) {
  const snr = peakMag / Math.max(floor, 1e-12);
  const sigmaBin = 0.5 / Math.sqrt(Math.max(snr, 1));
  return sigmaBin * binHz;
}

function median(arr) {
  const s = Float64Array.from(arr).sort();
  const n = s.length;
  if (!n) return 0;
  return n % 2 ? s[(n - 1) >> 1] : (s[n / 2 - 1] + s[n / 2]) / 2;
}

/**
 * Cari puncak tonal di spektrum.
 * @param {Float64Array} mag
 * @param {number} binHz
 * @param {{ maxPeaks?: number, thresholdK?: number, minHz?: number, maxHz?: number }} [opts]
 * @returns {Array<{ f_hz: number, ralat_hz: number, mag: number }>} terurut naik berdasarkan f
 */
export function findPeaks(mag, binHz, opts = {}) {
  const { maxPeaks = 8, thresholdK = 5, minHz = 60, maxHz = 6000 } = opts;
  const n = mag.length;
  if (n < 3) return [];

  const floor = Math.max(median(mag), 1e-12);
  const threshold = floor * thresholdK;

  const kandidat = [];
  for (let i = 1; i < n - 1; i++) {
    const yC = mag[i];
    if (yC <= threshold) continue;
    if (!(yC > mag[i - 1] && yC >= mag[i + 1])) continue;
    const f = i * binHz;
    if (f < minHz || f > maxHz) continue;
    kandidat.push({ i, mag: yC });
  }

  // gabung puncak yang berdekatan (<= 3 bin): ambil yang terkuat
  kandidat.sort((a, b) => b.mag - a.mag);
  const terpilih = [];
  for (const k of kandidat) {
    if (terpilih.some((t) => Math.abs(t.i - k.i) <= 3)) continue;
    terpilih.push(k);
    if (terpilih.length >= maxPeaks) break;
  }

  const hasil = terpilih.map((k) => {
    const { delta, peak } = parabolicInterpolation(mag[k.i - 1], mag[k.i], mag[k.i + 1]);
    const f_hz = (k.i + delta) * binHz;
    return { f_hz, ralat_hz: ralatFrekuensi(peak, floor, binHz), mag: peak };
  });

  return hasil.sort((a, b) => a.f_hz - b.f_hz);
}

/**
 * Jalur utama UI: sampel time-domain -> spektrum -> puncak.
 */
export function analisisSpektrum(buffer, sampleRate, opts = {}) {
  const { mag, binHz, fftSize } = magnitudeSpectrum(buffer, sampleRate, opts);
  const peaks = findPeaks(mag, binHz, opts);
  return { mag, binHz, fftSize, peaks, floor: median(mag) };
}
