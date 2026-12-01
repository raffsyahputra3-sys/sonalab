// src/ui/spektrum.js
// Gambar spektrum + tandai puncak.

import { siapkanCanvas, chartKosong, angka } from './komponen.js';

/**
 * @param {HTMLCanvasElement} canvas
 * @param {Float64Array|null} mag
 * @param {number} binHz
 * @param {Array<{f_hz:number, ralat_hz:number}>} peaks
 * @param {{ fMax?:number, judul?:string }} [opsi]
 */
export function gambarSpektrum(canvas, mag, binHz, peaks = [], opsi = {}) {
  if (!mag || mag.length < 4) {
    chartKosong(canvas, 'Mic belum aktif');
    return;
  }
  const fMax = opsi.fMax ?? 4000;
  const { g, w, h } = siapkanCanvas(canvas);
  const pad = { l: 42, r: 10, t: 16, b: 26 };

  let maks = 0;
  const batas = Math.min(mag.length, Math.floor(fMax / binHz));
  for (let i = 1; i < batas; i++) if (mag[i] > maks) maks = mag[i];
  if (maks <= 0) maks = 1e-6;
  const lantaiDb = -80;

  const X = (f) => pad.l + (f / fMax) * (w - pad.l - pad.r);
  const Y = (m) => {
    const db = 20 * Math.log10(Math.max(m, 1e-12) / maks);
    const t = Math.max(0, Math.min(1, (db - lantaiDb) / -lantaiDb));
    return pad.t + (1 - t) * (h - pad.t - pad.b);
  };

  g.fillStyle = '#141a3a';
  g.fillRect(0, 0, w, h);

  // grid
  g.strokeStyle = '#262e5c';
  g.fillStyle = '#8590bd';
  g.font = '10px system-ui, sans-serif';
  g.lineWidth = 1;
  const langkah = fMax <= 2000 ? 250 : 500;
  for (let f = 0; f <= fMax; f += langkah) {
    const x = X(f);
    g.beginPath();
    g.moveTo(x, pad.t);
    g.lineTo(x, h - pad.b);
    g.stroke();
    g.textAlign = 'center';
    g.fillText(String(f), x, h - pad.b + 12);
  }
  for (let db = lantaiDb; db <= 0; db += 20) {
    const y = Y(Math.pow(10, db / 20) * maks);
    g.beginPath();
    g.moveTo(pad.l, y);
    g.lineTo(w - pad.r, y);
    g.stroke();
    g.textAlign = 'right';
    g.fillText(`${db}`, pad.l - 4, y + 3);
  }

  // spektrum
  g.strokeStyle = '#38bdf8';
  g.lineWidth = 1.4;
  g.beginPath();
  for (let i = 1; i < batas; i++) {
    const x = X(i * binHz);
    const y = Y(mag[i]);
    if (i === 1) g.moveTo(x, y);
    else g.lineTo(x, y);
  }
  g.stroke();

  // puncak
  g.font = '11px system-ui, sans-serif';
  for (const p of peaks) {
    if (p.f_hz > fMax) continue;
    const x = X(p.f_hz);
    g.strokeStyle = '#f87171';
    g.lineWidth = 1.2;
    g.beginPath();
    g.moveTo(x, pad.t);
    g.lineTo(x, h - pad.b);
    g.stroke();
    g.fillStyle = '#fca5a5';
    g.textAlign = 'left';
    g.fillText(`${angka(p.f_hz, 1)} Hz`, Math.min(x + 3, w - 60), pad.t + 10);
  }

  g.fillStyle = '#94a3b8';
  g.font = '10px system-ui, sans-serif';
  g.textAlign = 'left';
  g.fillText(opsi.judul || 'frekuensi (Hz)', pad.l + 2, 11);
}

export function gambarBatangLevel(canvas, nilai) {
  const { g, w, h } = siapkanCanvas(canvas, 8);
  g.fillStyle = 'rgba(255,255,255,0.18)';
  g.fillRect(0, 0, w, h);
  const t =Math.max(0, Math.min(1, nilai * 4));
  g.fillStyle = t > 0.9 ? '#f87171' : t > 0.6 ? '#fbbf24' : '#34d399';
  g.fillRect(0, 0, w * t, h);
}
