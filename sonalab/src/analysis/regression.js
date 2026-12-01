// src/analysis/regression.js
// OLS + ralat gradien. NILAI ACUAN — TERSEMBUNYI DARI SISWA (ROADMAP-MVP §2).

/**
 * Regresi linear y = a + b x.
 * @returns {{ a:number, b:number, da:number, db:number, r2:number, n:number, s:number, dof:number }}
 */
export function linearRegression(xs, ys) {
  const n = Math.min(xs.length, ys.length);
  if (n < 2) throw new Error('Perlu minimal 2 titik data.');
  let sx = 0;
  let sy = 0;
  for (let i = 0; i < n; i++) {
    sx += xs[i];
    sy += ys[i];
  }
  const xb = sx / n;
  const yb = sy / n;

  let sxx = 0;
  let sxy = 0;
  let syy = 0;
  for (let i = 0; i < n; i++) {
    const dx = xs[i] - xb;
    const dy = ys[i] - yb;
    sxx += dx * dx;
    sxy += dx * dy;
    syy += dy * dy;
  }
  if (sxx === 0) throw new Error('Semua nilai x sama - garis tidak dapat ditentukan.');

  const b = sxy / sxx;
  const a = yb - b * xb;
  const sse = Math.max(syy - b * sxy, 0);
  const dof = n - 2;
  const s2 = dof > 0 ? sse / dof : 0;
  const s = Math.sqrt(s2);
  const db = Math.sqrt(s2 / sxx);
  const da = Math.sqrt(s2 * (1 / n + (xb * xb) / sxx));
  const r2 = syy > 0 ? 1 - sse / syy : 1;

  return { a, b, da, db, r2, n, s, dof, sxx, xb, yb };
}

/** Gradien + ralat dari daftar { x, y }. */
export function regresiDariTitik(titik) {
  const xs = titik.map((t) => t.x);
  const ys = titik.map((t) => t.y);
  return linearRegression(xs, ys);
}

/** Ralat turunan: rata-rata ralat f dibagi akar jumlah titik (bila ralat sama). */
export function ralatGradienRataRata(titik, sigmaY) {
  const n = titik.length;
  if (n < 2) throw new Error('Perlu minimal 2 titik data.');
  const xs = titik.map((t) => t.x);
  const xb = xs.reduce((a, b) => a + b, 0) / n;
  const sxx = xs.reduce((a, x) => a + (x - xb) ** 2, 0);
  return sigmaY / Math.sqrt(sxx);
}
