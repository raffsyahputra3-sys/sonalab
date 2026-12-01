import { test } from 'node:test';
import assert from 'node:assert/strict';
import { buatChirp, ukurSelang, vDariSelang } from '../src/audio/ranging.js';

const SR = 48000;

// Simulasi: HP A memancar di t=1.5 s (jam global), HP B di t=4.7 s. Rekaman B mulai terlambat.
function rekam({ mulai, panjang, pemancar, v, D }) {
  const n = Math.round(panjang * SR);
  const rek = new Float64Array(n);
  const chirp = buatChirp(SR);
  const tambah = (tGlobal, amp) => {
    const awal = Math.round((tGlobal - mulai) * SR);
    for (let i = 0; i < chirp.length; i++) if (awal + i >= 0 && awal + i < n) rek[awal + i] += amp * chirp[i];
  };
  let seed = 7;
  const acak = () => {
    seed = (seed * 16807) % 2147483647;
    return seed / 2147483647 - 0.5;
  };
  for (let i = 0; i < n; i++) rek[i] += 0.02 * acak();
  const tA = 1.5 + 0.013; // + latensi speaker A
  const tB = 4.7 + 0.041; // + latensi speaker B
  if (pemancar === 'A') {
    tambah(tA, 1);
    tambah(tB + D / v, 0.15);
  } else {
    tambah(tA + D / v, 0.15);
    tambah(tB, 1);
  }
  return rek;
}

test('dua HP: v terpulihkan dari selang bertanda (jam berbeda, latensi berbeda)', () => {
  const v = 346.2;
  for (const D of [1.0, 2.5, 4.0]) {
    const a = ukurSelang(rekam({ mulai: 0, panjang: 7, pemancar: 'A', v, D }), SR);
    const b = ukurSelang(rekam({ mulai: 0.43, panjang: 7, pemancar: 'B', v, D }), SR);
    assert.ok(a.ok && b.ok, a.alasan || b.alasan);
    assert.ok(a.selangMs > 0 && b.selangMs < 0);
    const hasil = vDariSelang(a.selangMs, b.selangMs, D);
    assert.ok(Math.abs(hasil - v) / v < 0.02, `D=${D} v=${hasil}`);
  }
});

test('dua HP: tanpa chirp lain -> gagal dengan pesan', () => {
  const rek = new Float64Array(7 * SR);
  const chirp = buatChirp(SR);
  for (let i = 0; i < chirp.length; i++) rek[Math.round(1.5 * SR) + i] = chirp[i];
  const r = ukurSelang(rek, SR);
  assert.equal(r.ok, false);
});
