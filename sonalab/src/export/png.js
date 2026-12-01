// src/export/png.js
// Ekspor grafik (canvas) ke PNG.

import { unduhBlob, namaBerkas } from './file.js';

export function grafikKeBlob(canvas) {
  return new Promise((resolve) => canvas.toBlob((b) => resolve(b), 'image/png'));
}

export async function eksporPng(canvas, percobaan) {
  if (!canvas) throw new Error('Canvas grafik tidak tersedia.');
  const blob = await grafikKeBlob(canvas);
  if (!blob) throw new Error('Gagal membuat PNG.');
  unduhBlob(blob, namaBerkas(percobaan, 'png'));
}
