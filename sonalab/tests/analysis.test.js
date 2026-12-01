// tests/analysis.test.js
// Uji unit modul analisis: regresi vs perhitungan referensi, perambatan ralat,
// dan fisika resonansi (ROADMAP-MVP §5).

import test from 'node:test';
import assert from 'node:assert/strict';
import { linearRegression, regresiDariTitik, ralatGradienRataRata } from '../src/analysis/regression.js';
import { propagate, ralatHasilKali } from '../src/analysis/uncertainty.js';
import {
  xUntukN,
  faktorV,
  vDariGradien,
  ralatV,
  vTeori,
  lambda,
  selisihPersen,
} from '../src/analysis/physics.js';

/** Referensi independen OLS lewat aturan Cramer pada persamaan normal. */
function olsCramer(xs, ys) {
  const n = xs.length;
  let sx = 0, sy = 0, sxx = 0, sxy = 0;
  for (let i = 0; i < n; i++) {
    sx += xs[i];
    sy += ys[i];
    sxx += xs[i] * xs[i];
    sxy += xs[i] * ys[i];
  }
  const det = n * sxx - sx * sx;
  const b = (n * sxy - sx * sy) / det;
  const a = (sxx * sy - sx * sxy) / det;
  return { a, b };
}

test('regresi garis sempurna', () => {
  const xs = [1, 2, 3, 4, 5];
  const ys = xs.map((x) => 3 + 4 * x);
  const r = linearRegression(xs, ys);
  assert.ok(Math.abs(r.b - 4) < 1e-12, `b=${r.b}`);
  assert.ok(Math.abs(r.a - 3) < 1e-12, `a=${r.a}`);
  assert.ok(r.db < 1e-9);
  assert.ok(Math.abs(r.r2 - 1) < 1e-12);
});

test('regresi cocok dengan perhitungan referensi (Cramer) pada data berderau', () => {
  const xs = [1, 2, 3, 4, 5, 6, 7];
  const ys = [172.5, 517.2, 862.1, 1206.8, 1551.4, 1896.0, 2240.7];
  const r = linearRegression(xs, ys);
  const ref = olsCramer(xs, ys);
  assert.ok(Math.abs(r.b - ref.b) < 1e-9, `b=${r.b} ref=${ref.b}`);
  assert.ok(Math.abs(r.a - ref.a) < 1e-9, `a=${r.a} ref=${ref.a}`);
  // galat baku kemiringan: s / sqrt(Sxx)
  assert.ok(r.db > 0 && r.db < 1);
  assert.ok(r.r2 > 0.9999);
});

test('regresi menolak data kurang / x seragam', () => {
  assert.throws(() => linearRegression([1], [2]));
  assert.throws(() => linearRegression([2, 2, 2], [1, 2, 3]));
});

test('ralatGradienRataRata = sigmaY / akar(Sxx)', () => {
  const titik = [
    { x: 1, y: 10 },
    { x: 3, y: 30 },
    { x: 5, y: 50 },
  ];
  const sxx = (1 - 3) ** 2 + (3 - 3) ** 2 + (5 - 3) ** 2;
  const sigmaY = 0.5;
  const d = ralatGradienRataRata(titik, sigmaY);
  assert.ok(Math.abs(d - sigmaY / Math.sqrt(sxx)) < 1e-12);
});

test('perambatan ralat hasil kali v = k*L*m', () => {
  // v = 4 * 0,5 * 172,4 = 344,8 ; relatif = akar((0,001/0,5)^2 + (0,6/172,4)^2)
  const { v, dv } = ralatV('tertutup', 0.5, 0.001, 172.4, 0.6);
  const rel = Math.sqrt((0.001 / 0.5) ** 2 + (0.6 / 172.4) ** 2);
  assert.ok(Math.abs(v - 344.8) < 1e-9, `v=${v}`);
  assert.ok(Math.abs(dv - 344.8 * rel) < 1e-9, `dv=${dv}`);
});

test('propagate cocok dengan ralatHasilKali untuk f = x*y', () => {
  const nilai = [2, 3];
  const sigma = [0.02, 0.03];
  const p = propagate((x, y) => x * y, nilai, sigma);
  const h = ralatHasilKali(nilai, sigma);
  assert.ok(Math.abs(p.value - 6) < 1e-12);
  assert.ok(Math.abs(p.sigma - h.sigma) < 1e-6, `p=${p.sigma} h=${h.sigma}`);
  // nilai analitik: 6 * akar((0,01)^2 + (0,01)^2)
  const harap = 6 * Math.sqrt(0.01 ** 2 + 0.01 ** 2);
  assert.ok(Math.abs(p.sigma - harap) < 1e-6);
});

test('propagate untuk v = k*L*m', () => {
  const p = propagate((L, m) => 4 * L * m, [0.5, 172.4], [0.001, 0.6]);
  const rel = Math.sqrt((0.001 / 0.5) ** 2 + (0.6 / 172.4) ** 2);
  assert.ok(Math.abs(p.value - 344.8) < 1e-9);
  assert.ok(Math.abs(p.sigma - 344.8 * rel) < 1e-9);
});

test('fisika: x dan faktor pengali', () => {
  assert.equal(xUntukN('tertutup', 1), 1);
  assert.equal(xUntukN('tertutup', 3), 5);
  assert.equal(xUntukN('terbuka', 3), 3);
  assert.equal(faktorV('tertutup'), 4);
  assert.equal(faktorV('terbuka'), 2);
  assert.equal(vDariGradien('tertutup', 172.4, 0.5), 4 * 0.5 * 172.4);
  assert.equal(vDariGradien('terbuka', 172.4, 0.5), 2 * 0.5 * 172.4);
});

test('fisika: kecepatan bunyi terhadap suhu', () => {
  assert.ok(Math.abs(vTeori(0) - 331.3) < 1e-9);
  // nilai acuan terbitan: 343,4 m/s pada 20 C (referensi umum ~343 m/s)
  assert.ok(Math.abs(vTeori(20) - 343.4) < 0.2, `v(20)=${vTeori(20)}`);
  assert.ok(Math.abs(vTeori(27) - 347.3) < 0.2, `v(27)=${vTeori(27)}`);
});

test('fisika: lambda dan selisih persen', () => {
  assert.ok(Math.abs(lambda(343, 440) - 0.7795) < 1e-3);
  assert.ok(Math.abs(selisihPersen(344.8, 347.3) - 0.72) < 0.01);
});

test('regresiDariTitik menghasilkan gradien ~ v/(4L) pada data contoh', () => {
  const L = 0.5;
  const v = 344.8;
  const titik = [1, 2, 3, 4].map((n) => ({ x: 2 * n - 1, y: ((2 * n - 1) * v) / (4 * L) }));
  const r = regresiDariTitik(titik);
  assert.ok(Math.abs(vDariGradien('tertutup', r.b, L) - v) < 1e-9);
});
