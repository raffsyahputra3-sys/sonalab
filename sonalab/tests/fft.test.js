// tests/fft.test.js
// Uji unit FFT: sinus pada bin tepat + pembersihan DC.

import test from 'node:test';
import assert from 'node:assert/strict';
import { fft, magnitudeSpectrum } from '../src/audio/fft.js';
import { sinyalSinus } from './bantu.js';

test('fft menolak panjang bukan pangkat dua', () => {
  assert.throws(() => fft(new Float64Array(3), new Float64Array(3)));
});

test('fft sinus pada bin tepat memberi satu puncak di bin yang benar', () => {
  const n = 1024;
  const sampleRate = 8192; // binHz = 8
  const k = 16; // frekuensi 128 Hz
  const x = sinyalSinus({ freq: k * 8, sampleRate, panjang: n, amplitudo: 1 });
  const re = Float64Array.from(x);
  const im = new Float64Array(n);
  fft(re, im);
  const half = n / 2;
  let maks = 0;
  let bin = -1;
  for (let i = 0; i < half; i++) {
    const m = Math.hypot(re[i], im[i]);
    if (m > maks) {
      maks = m;
      bin = i;
    }
  }
  assert.equal(bin, k);
});

test('magnitudeSpectrum: puncak jendela Hann ~ A/2 pada frekuensi benar', () => {
  const sampleRate = 44100;
  const panjang = 16384;
  const binHzRencana = sampleRate / panjang;
  const bin = 372;
  const freq = bin * binHzRencana; // tepat di tengah bin -> kenaikan jendela Hann
  const x = sinyalSinus({ freq, sampleRate, panjang, amplitudo: 1 });
  const { mag, binHz, fftSize } = magnitudeSpectrum(x, sampleRate);
  assert.equal(fftSize, 16384);
  assert.ok(Math.abs(binHz - binHzRencana) < 1e-9);

  let maks = 0;
  let binMaks = -1;
  for (let i = 1; i < mag.length; i++) {
    if (mag[i] > maks) {
      maks = mag[i];
      binMaks = i;
    }
  }
  assert.equal(binMaks, bin);
  assert.ok(Math.abs(maks - 0.5) < 0.02, `magnitudo puncak ${maks}`);
});

test('magnitudeSpectrum: puncak di antara bin tetap dalam rentang wajar', () => {
  const sampleRate = 44100;
  const panjang = 16384;
  const x = sinyalSinus({ freq: 1000, sampleRate, panjang, amplitudo: 1 });
  const { mag } = magnitudeSpectrum(x, sampleRate);
  let maks = 0;
  for (let i = 1; i < mag.length; i++) if (mag[i] > maks) maks = mag[i];
  // bocoran jendela Hann membuat puncak non-bin sedikit di bawah A/2
  assert.ok(maks > 0.3 && maks < 0.55, `magnitudo puncak ${maks}`);
});

test('magnitudeSpectrum membuang komponen DC', () => {
  const sampleRate = 44100;
  const panjang = 512;
  const x = new Float64Array(panjang).fill(0.7);
  const { mag } = magnitudeSpectrum(x, sampleRate);
  assert.ok(mag[0] < 1e-9, `DC tersisa ${mag[0]}`);
});
