// src/audio/ranging.js
// Metode "Dua HP": dua ponsel saling memancarkan chirp pendek dan merekam.
// Tiap ponsel mengukur selang waktu antara chirp-nya sendiri dan chirp ponsel lain
// pada JAM-nya sendiri. Penjumlahan kedua selang (bertanda) membatalkan selisih
// jam dan latensi speaker/mic, sisanya = 2 * jarak / v  (prinsip BeepBeep).
//
//   i_A = (t_B_dengar_A) - (t_A_dengar_A) = T + D/v
//   i_B = (t_A_dengar_B) - (t_B_dengar_B) = D/v - T
//   i_A + i_B = 2 D / v        ->   v = 2 D / (i_A + i_B)

import { fft } from './fft.js';

export const CHIRP = { f0: 2000, f1: 6000, durMs: 30 };

/** Chirp linear ber-jendela Hann. fase=0 -> cos, fase=Math.PI/2 -> sin (kuadratur). */
export function buatChirp(sr, opsi = {}, fase = 0) {
  const { f0, f1, durMs } = { ...CHIRP, ...opsi };
  const n = Math.round((sr * durMs) / 1000);
  const T = n / sr;
  const k = (f1 - f0) / T;
  const out = new Float64Array(n);
  for (let i = 0; i < n; i++) {
    const t = i / sr;
    const w = 0.5 - 0.5 * Math.cos((2 * Math.PI * i) / (n - 1));
    out[i] = w * Math.cos(2 * Math.PI * (f0 * t + 0.5 * k * t * t) + fase);
  }
  return out;
}

function pangkatDuaMin(x) {
  let n = 1;
  while (n < x) n <<= 1;
  return n;
}

/** Selubung korelasi-silang rekaman dengan chirp (lag n = awal chirp di sampel n). */
export function selubungKorelasi(rekaman, sr, opsi = {}) {
  const tc = buatChirp(sr, opsi, 0);
  const ts = buatChirp(sr, opsi, Math.PI / 2);
  const N = pangkatDuaMin(rekaman.length + tc.length);

  const rr = new Float64Array(N);
  const ri = new Float64Array(N);
  rr.set(rekaman);
  fft(rr, ri);

  const korelasi = (tmpl) => {
    const tr = new Float64Array(N);
    const ti = new Float64Array(N);
    tr.set(tmpl);
    fft(tr, ti);
    // X = REC * conj(TMPL); lalu IFFT lewat konjugat: ifft(X) = conj(fft(conj(X))) / N
    const xr = new Float64Array(N);
    const xi = new Float64Array(N);
    for (let i = 0; i < N; i++) {
      const re = rr[i] * tr[i] + ri[i] * ti[i];
      const im = ri[i] * tr[i] - rr[i] * ti[i];
      xr[i] = re;
      xi[i] = -im;
    }
    fft(xr, xi);
    const out = new Float64Array(rekaman.length);
    for (let i = 0; i < out.length; i++) out[i] = xr[i] / N;
    return out;
  };

  const a = korelasi(tc);
  const b = korelasi(ts);
  const env = new Float64Array(rekaman.length);
  for (let i = 0; i < env.length; i++) env[i] = Math.hypot(a[i], b[i]);
  return env;
}

function medianKasar(env) {
  // median dari sampel jarang (cukup untuk lantai derau)
  const langkah = Math.max(1, Math.floor(env.length / 4000));
  const s = [];
  for (let i = 0; i < env.length; i += langkah) s.push(env[i]);
  s.sort((x, y) => x - y);
  return s[Math.floor(s.length / 2)] || 1e-12;
}

function puncakDi(env, mulai, akhir) {
  let idx = -1;
  let maks = -1;
  for (let i = Math.max(1, mulai); i < Math.min(env.length - 1, akhir); i++) {
    if (env[i] > maks) {
      maks = env[i];
      idx = i;
    }
  }
  return { idx, maks };
}

/** Interpolasi parabola -> posisi puncak sub-sampel. */
function halusi(env, i) {
  const y0 = env[i - 1];
  const y1 = env[i];
  const y2 = env[i + 1];
  const d = y0 - 2 * y1 + y2;
  return d === 0 ? i : i + (0.5 * (y0 - y2)) / d;
}

/**
 * Cari chirp sendiri (puncak terkuat) dan chirp ponsel lain (puncak terkuat di luar
 * jendela pengecualian). Mengembalikan selang bertanda (lain - sendiri) dalam ms.
 * @returns {{ ok:boolean, alasan?:string, selangMs?:number, rasioSendiri?:number, rasioLain?:number }}
 */
export function ukurSelang(rekaman, sr, opsi = {}) {
  const { jedaMinS = 0.6, rasioMin = 8 } = opsi;
  if (!rekaman || rekaman.length < sr) return { ok: false, alasan: 'Rekaman terlalu pendek.' };
  const env = selubungKorelasi(rekaman, sr, opsi);
  const lantai = medianKasar(env);

  const s = puncakDi(env, 0, env.length);
  const rasioSendiri = s.maks / lantai;
  if (s.idx < 0 || rasioSendiri < rasioMin) {
    return { ok: false, alasan: 'Chirp dari HP ini tidak terdeteksi. Naikkan volume atau kurangi derau.' };
  }
  const jeda = Math.round(jedaMinS * sr);
  const kiri = puncakDi(env, 0, s.idx - jeda);
  const kanan = puncakDi(env, s.idx + jeda, env.length);
  const l = kiri.maks >= kanan.maks ? kiri : kanan;
  const rasioLain = l.maks / lantai;
  if (l.idx < 0 || rasioLain < rasioMin || l.maks < 0.02 * s.maks) {
    return {
      ok: false,
      alasan: 'Chirp dari HP lain tidak terdeteksi. Naikkan volume, arahkan speaker ke HP lain, atau dekatkan.',
      rasioSendiri,
    };
  }
  const ts = halusi(env, s.idx) / sr;
  const tl = halusi(env, l.idx) / sr;
  return { ok: true, selangMs: (tl - ts) * 1000, rasioSendiri, rasioLain };
}

/** v dari jumlah dua selang bertanda (ms) dan jarak (m). */
export function vDariSelang(selangA_ms, selangB_ms, jarak_m) {
  const dt = (selangA_ms + selangB_ms) / 1000;
  return (2 * jarak_m) / dt;
}
