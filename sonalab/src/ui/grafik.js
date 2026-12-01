// src/ui/grafik.js
// Grafik titik (scatter) + garis lurus, Canvas 2D.

import { siapkanCanvas, chartKosong } from './komponen.js';

/**
 * @param {HTMLCanvasElement} canvas
 * @param {Array<{x:number, y:number, yerr?:number, label?:string}>} titik
 * @param {{ labelX?:string, labelY?:string, garis?:{a:number,b:number}|null, judul?:string }} [opsi]
 */
export function gambarGrafik(canvas, titik, opsi = {}) {
  const bersih = (titik || []).filter((t) => Number.isFinite(Number(t.x)) && Number.isFinite(Number(t.y)));
  if (!canvas) return;
  if (!bersih.length) {
    chartKosong(canvas, 'Belum ada data');
    return;
  }
  const { g, w, h } = siapkanCanvas(canvas);
  const pad = { l: 52, r: 12, t: 18, b: 34 };

  const xs = bersih.map((t) => Number(t.x));
  const ys = bersih.map((t) => Number(t.y));
  let xMin = Math.min(...xs);
  let xMax = Math.max(...xs);
  let yMin = Math.min(...ys);
  let yMax = Math.max(...ys);

  if (opsi.garis) {
    const { a, b } = opsi.garis;
    const y1 = a + b * xMin;
    const y2 = a + b * xMax;
    yMin = Math.min(yMin, y1, y2);
    yMax = Math.max(yMax, y1, y2);
  }
  if (xMin === xMax) {
    xMin -= 1;
    xMax += 1;
  }
  if (yMin === yMax) {
    yMin -= 1;
    yMax += 1;
  }
  const xPad = (xMax - xMin) * 0.08;
  const yPad = (yMax - yMin) * 0.1;
  xMin -= xPad;
  xMax += xPad;
  yMin = Math.min(yMin - yPad, 0);
  yMax += yPad;

  const X = (x) => pad.l + ((x - xMin) / (xMax - xMin)) * (w - pad.l - pad.r);
  const Y = (y) => h - pad.b - ((y - yMin) / (yMax - yMin)) * (h - pad.t - pad.b);

  g.fillStyle = '#141a3a';
  g.fillRect(0, 0, w, h);
  g.strokeStyle = '#2a3263';
  g.lineWidth = 1;
  g.font = '10px system-ui, sans-serif';
  g.fillStyle = '#9aa6d0';

  // grid vertikal
  for (let i = 0; i <= 4; i++) {
    const x = pad.l + ((w - pad.l - pad.r) * i) / 4;
    g.beginPath();
    g.moveTo(x, pad.t);
    g.lineTo(x, h - pad.b);
    g.stroke();
    const nilai = xMin + ((xMax - xMin) * i) / 4;
    g.textAlign = 'center';
    g.fillText(formatRingkas(nilai), x, h - pad.b + 13);
  }
  // grid horizontal
  for (let i = 0; i <= 4; i++) {
    const y = pad.t + ((h - pad.t - pad.b) * i) / 4;
    g.beginPath();
    g.moveTo(pad.l, y);
    g.lineTo(w - pad.r, y);
    g.stroke();
    const nilai = yMax - ((yMax - yMin) * i) / 4;
    g.textAlign = 'right';
    g.fillText(formatRingkas(nilai), pad.l - 5, y + 3);
  }

  // sumbu
  g.strokeStyle = '#8590bd';
  g.lineWidth = 1.4;
  g.beginPath();
  g.moveTo(pad.l, pad.t);
  g.lineTo(pad.l, h - pad.b);
  g.lineTo(w - pad.r, h - pad.b);
  g.stroke();

  // garis lurus
  if (opsi.garis) {
    g.strokeStyle = '#ff7a8a';
    g.lineWidth = 1.6;
    g.setLineDash([6, 4]);
    g.beginPath();
    g.moveTo(X(xMin), Y(opsi.garis.a + opsi.garis.b * xMin));
    g.lineTo(X(xMax), Y(opsi.garis.a + opsi.garis.b * xMax));
    g.stroke();
    g.setLineDash([]);
  }

  // titik
  for (const t of bersih) {
    const x = X(Number(t.x));
    const y = Y(Number(t.y));
    if (Number.isFinite(Number(t.yerr)) && Number(t.yerr) > 0) {
      const y1 = Y(Number(t.y) - Number(t.yerr));
      const y2 = Y(Number(t.y) + Number(t.yerr));
      g.strokeStyle = '#7dd3fc';
      g.lineWidth = 1.2;
      g.beginPath();
      g.moveTo(x, y1);
      g.lineTo(x, y2);
      g.moveTo(x - 4, y1);
      g.lineTo(x + 4, y1);
      g.moveTo(x - 4, y2);
      g.lineTo(x + 4, y2);
      g.stroke();
    }
    g.fillStyle = '#7dd3fc';
    g.beginPath();
    g.arc(x, y, 4, 0, Math.PI * 2);
    g.fill();
    if (t.label) {
      g.fillStyle = '#e6ebff';
      g.textAlign = 'left';
      g.fillText(t.label, x + 6, y - 6);
    }
  }

  g.fillStyle = '#c3cbee';
  g.font = '11px system-ui, sans-serif';
  g.textAlign = 'left';
  g.fillText(opsi.labelY || 'f (Hz)', pad.l + 2, 12);
  g.textAlign = 'center';
  g.fillText(opsi.labelX || 'x', (w + pad.l) / 2, h - 4);
  if (opsi.judul) {
    g.textAlign = 'right';
    g.fillStyle = '#9aa6d0';
    g.fillText(opsi.judul, w - pad.r, 12);
  }
}

function formatRingkas(v) {
  const a = Math.abs(v);
  if (a >= 1000) return v.toFixed(0);
  if (a >= 10) return v.toFixed(1);
  if (a >= 1) return v.toFixed(2);
  return v.toFixed(3);
}
