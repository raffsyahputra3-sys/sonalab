// src/audio/fft.js
// FFT radix-2 in-place (implementasi sendiri, resolusi frekuensi terkontrol).
// Lihat ROADMAP-MVP §2.

/**
 * FFT in-place. Panjang re/im harus pangkat dua.
 * @param {Float64Array} re
 * @param {Float64Array} im
 */
export function fft(re, im) {
  const n = re.length;
  if (n !== im.length) throw new Error('fft: panjang re dan im harus sama');
  if (n === 0 || (n & (n - 1)) !== 0) throw new Error('fft: panjang harus pangkat dua');

  for (let i = 1, j = 0; i < n; i++) {
    let bit = n >> 1;
    for (; j & bit; bit >>= 1) j ^= bit;
    j ^= bit;
    if (i < j) {
      const tr = re[i]; re[i] = re[j]; re[j] = tr;
      const ti = im[i]; im[i] = im[j]; im[j] = ti;
    }
  }

  for (let len = 2; len <= n; len <<= 1) {
    const ang = (-2 * Math.PI) / len;
    const wr = Math.cos(ang);
    const wi = Math.sin(ang);
    const half = len >> 1;
    for (let i = 0; i < n; i += len) {
      let cr = 1;
      let ci = 0;
      for (let k = 0; k < half; k++) {
        const a = i + k;
        const b = a + half;
        const vr = re[b] * cr - im[b] * ci;
        const vi = re[b] * ci + im[b] * cr;
        re[b] = re[a] - vr;
        im[b] = im[a] - vi;
        re[a] += vr;
        im[a] += vi;
        const ncr = cr * wr - ci * wi;
        ci = cr * wi + ci * wr;
        cr = ncr;
      }
    }
  }
}

function jendelaHann(n) {
  const w = new Float64Array(n);
  for (let i = 0; i < n; i++) w[i] = 0.5 - 0.5 * Math.cos((2 * Math.PI * i) / (n - 1));
  return w;
}

function pangkatDuaTerbesar(x) {
  let n = 1;
  while (n * 2 <= x) n <<= 1;
  return n;
}

/**
 * Spektrum amplitudo dari sampel time-domain.
 * @param {Float32Array|Float64Array|number[]} buffer
 * @param {number} sampleRate
 * @param {{ window?: 'hann'|'none' }} [opts]
 * @returns {{ mag: Float64Array, binHz: number, fftSize: number, sampleRate: number }}
 */
export function magnitudeSpectrum(buffer, sampleRate, opts = {}) {
  const window_ = opts.window ?? 'hann';
  const n = pangkatDuaTerbesar(buffer.length);
  if (n < 4) throw new Error('magnitudeSpectrum: sampel terlalu pendek');
  const re = new Float64Array(n);
  const im = new Float64Array(n);
  const w = window_ === 'none' ? null : jendelaHann(n);
  let sumRata = 0;
  for (let i = 0; i < n; i++) sumRata += buffer[i];
  const rata = sumRata / n;
  for (let i = 0; i < n; i++) {
    const s = buffer[i] - rata; // buang DC
    re[i] = w ? s * w[i] : s;
  }

  fft(re, im);

  const half = n >> 1;
  const mag = new Float64Array(half);
  for (let i = 0; i < half; i++) mag[i] = (2 * Math.hypot(re[i], im[i])) / n;
  return { mag, binHz: sampleRate / n, fftSize: n, sampleRate };
}
