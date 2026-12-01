// tests/peaks.test.js
// Uji unit puncak: interpolasi parabolik + galat frekuensi pada beberapa SNR.

import test from 'node:test';
import assert from 'node:assert/strict';
import { parabolicInterpolation, ralatFrekuensi, analisisSpektrum } from '../src/audio/peaks.js';
import { sinyalSinus } from './bantu.js';

test('interpolasi parabolik: puncak tepat di tengah', () => {
  const { delta } = parabolicInterpolation(0.5, 1, 0.5);
  assert.ok(Math.abs(delta) < 1e-12);
});

test('interpolasi parabolik: puncak miring ke kanan', () => {
  const { delta } = parabolicInterpolation(0.4, 1, 0.9);
  assert.ok(delta > 0 && delta <= 0.5, `delta=${delta}`);
});

test('interpolasi parabolik: puncak miring ke kiri', () => {
  const { delta } = parabolicInterpolation(0.9, 1, 0.4);
  assert.ok(delta < 0 && delta >= -0.5, `delta=${delta}`);
});

test('dua nada: puncak terdeteksi dan terurut naik', () => {
  const sampleRate = 44100;
  const panjang = 16384;
  const a = sinyalSinus({ freq: 500, sampleRate, panjang, amplitudo: 0.5 });
  const b = sinyalSinus({ freq: 1200, sampleRate, panjang, amplitudo: 0.5, benih: 999 });
  const x = new Float64Array(panjang);
  for (let i = 0; i < panjang; i++) x[i] = a[i] + b[i];

  const hasil = analisisSpektrum(x, sampleRate, { maxPeaks: 4, minHz: 200, maxHz: 2000 });
  assert.ok(hasil.peaks.length >= 2, `puncak ditemukan: ${hasil.peaks.length}`);
  for (let i = 1; i < hasil.peaks.length; i++) {
    assert.ok(hasil.peaks[i].f_hz > hasil.peaks[i - 1].f_hz, 'puncak harus terurut naik');
  }
  const ada = (f) => hasil.peaks.some((p) => Math.abs(p.f_hz - f) < 5);
  assert.ok(ada(500), 'puncak 500 Hz tidak ditemukan');
  assert.ok(ada(1200), 'puncak 1200 Hz tidak ditemukan');
});

test('galat frekuensi pada berbagai SNR', () => {
  const sampleRate = 44100;
  const panjang = 16384;
  const f = 440.32;
  const kasus = [
    { snrDb: 60, toleransi: 0.3 },
    { snrDb: 40, toleransi: 0.6 },
    { snrDb: 20, toleransi: 2.0 },
    { snrDb: 10, toleransi: 5.0 },
  ];
  for (const { snrDb, toleransi } of kasus) {
    const x = sinyalSinus({ freq: f, sampleRate, panjang, amplitudo: 0.5, snrDb });
    const hasil = analisisSpektrum(x, sampleRate, { maxPeaks: 3, minHz: 200, maxHz: 800 });
    assert.ok(hasil.peaks.length >= 1, `SNR ${snrDb}: tidak ada puncak`);
    const terdekat = hasil.peaks.reduce((p, q) => (Math.abs(q.f_hz - f) < Math.abs(p.f_hz - f) ? q : p));
    const galat = Math.abs(terdekat.f_hz - f);
    assert.ok(galat < toleransi, `SNR ${snrDb} dB: galat ${galat.toFixed(3)} Hz (batas ${toleransi})`);
    assert.ok(terdekat.ralat_hz > 0);
  }
});

test('perkiraan ralat frekuensi wajar', () => {
  const r = ralatFrekuensi(1, 0.01, 2.7);
  assert.ok(r > 0 && r < 2.7);
});
