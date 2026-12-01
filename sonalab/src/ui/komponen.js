// src/ui/komponen.js
// Helper kecil untuk pembuatan markup.

export function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, (c) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  })[c]);
}

export function angka(x, d = 2) {
  const v = Number(x);
  return Number.isFinite(v) ? v.toFixed(d) : '-';
}

/** Nilai angka untuk atribut input (tanpa pembulatan aneh). */
export function nilaiInput(x) {
  if (x === null || x === undefined) return '';
  return String(x);
}

export function pilihan(daftar, terpilih) {
  return daftar
    .map((o) => {
      const nilai = typeof o === 'string' ? o : o.nilai;
      const label = typeof o === 'string' ? o : o.label;
      return `<option value="${esc(nilai)}"${String(nilai) === String(terpilih) ? ' selected' : ''}>${esc(label)}</option>`;
    })
    .join('');
}

/**
 * Baris tab teks (gaya "Film Score | Musical Theatre" pada referensi).
 * @param {Array<[string,string]>} daftar pasangan [id, label]
 * @param {string} aktif id tab aktif
 * @param {string} aksi nama data-action yang dipanggil saat tab ditekan
 */
export function subtab(daftar, aktif, aksi) {
  return `<div class="subtabs" role="tablist">${daftar
    .map(
      ([id, label]) =>
        `<button class="subtab${id === aktif ? ' aktif' : ''}" role="tab" aria-selected="${id === aktif}" data-action="${aksi}" data-tab="${esc(id)}">${esc(label)}</button>`
    )
    .join('')}</div>`;
}

export function chartKosong(canvas, teks) {
  if (!canvas) return;
  const dpr = window.devicePixelRatio || 1;
  const w = canvas.clientWidth || 320;
  const h = canvas.clientHeight || 220;
  canvas.width = Math.round(w * dpr);
  canvas.height = Math.round(h * dpr);
  const g = canvas.getContext('2d');
  g.setTransform(dpr, 0, 0, dpr, 0, 0);
  g.clearRect(0, 0, w, h);
  g.fillStyle = '#141a3a';
  g.fillRect(0, 0, w, h);
  g.fillStyle = '#9aa6d0';
  g.font = '13px system-ui, sans-serif';
  g.textAlign = 'center';
  g.fillText(teks, w / 2, h / 2);
}

export function siapkanCanvas(canvas, tinggi) {
  const dpr = window.devicePixelRatio || 1;
  const w = canvas.clientWidth || 320;
  const h = tinggi || canvas.clientHeight || 220;
  canvas.width = Math.round(w * dpr);
  canvas.height = Math.round(h * dpr);
  const g = canvas.getContext('2d');
  g.setTransform(dpr, 0, 0, dpr, 0, 0);
  g.clearRect(0, 0, w, h);
  return { g, w, h };
}
