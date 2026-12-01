// src/content/konsep.js
// Halaman Konsep: rumus dasar, ilustrasi SVG, kalkulator mini. Konten statis.

export const RUMUS = [
  {
    id: 'lambda',
    nama: 'Panjang gelombang',
    rumus: 'lambda = v / f',
    keterangan: 'lambda = panjang gelombang (m), v = kecepatan bunyi (m/s), f = frekuensi (Hz).',
  },
  {
    id: 'tertutup',
    nama: 'Resonansi tabung satu ujung tertutup',
    rumus: 'L = (2n - 1) * lambda / 4  dan  f_n = (2n - 1) * v / (4L)',
    keterangan: 'n = 1, 2, 3 ... Selisih frekuensi antar resonansi berdekatan v / (2L).',
  },
  {
    id: 'terbuka',
    nama: 'Resonansi tabung dua ujung terbuka',
    rumus: 'L = n * lambda / 2  dan  f_n = n * v / (2L)',
    keterangan: 'Frekuensi resonansi berjarak sama: v / (2L).',
  },
  {
    id: 'v',
    nama: 'Kecepatan bunyi dari gradien',
    rumus: 'v = 4 * L * gradien  (tertutup),  v = 2 * L * gradien  (terbuka)',
    keterangan: 'gradien = kemiringan grafik f terhadap x.',
  },
  {
    id: 'teori',
    nama: 'Kecepatan bunyi terhadap suhu',
    rumus: 'v = 331,3 * akar(1 + T / 273,15)',
    keterangan: 'T = suhu udara dalam derajat Celsius.',
  },
  {
    id: 'ralat',
    nama: 'Perambatan ralat hasil kali',
    rumus: 'dv / v = akar( (dL / L)^2 + (dm / m)^2 )',
    keterangan: 'Berlaku karena v = k * L * m dengan k konstan.',
  },
];

export const CONTOH_SOAL = [
  {
    soal:
      'Sebuah tabung satu ujung tertutup panjang 0,50 m menghasilkan resonansi berturut-turut pada x = 1, 3, 5, 7 dengan gradien grafik 172,4 Hz. Hitung v.',
    jawab: 'v = 4 * L * gradien = 4 * 0,50 * 172,4 = 344,8 m/s.',
  },
  {
    soal: 'Udara bersuhu 27 C. Berapa v teori?',
    jawab: 'v = 331,3 * akar(1 + 27/273,15) = 347,3 m/s.',
  },
  {
    soal: 'Dari dua soal di atas, berapa selisih persen v hasil ukur terhadap teori?',
    jawab: 'selisih = |344,8 - 347,3| / 347,3 * 100% = 0,72%.',
  },
];

export const ILUSTRASI_SVG = `
<svg viewBox="0 0 420 200" role="img" aria-label="Ilustrasi resonansi tabung" xmlns="http://www.w3.org/2000/svg">
  <rect x="0" y="0" width="420" height="200" fill="#f8fafc"/>
  <rect x="60" y="30" width="40" height="140" fill="#94a3b8" stroke="#334155" stroke-width="2"/>
  <rect x="100" y="30" width="220" height="140" fill="none" stroke="#334155" stroke-width="2"/>
  <path d="M100 100 Q140 50 180 100 T260 100 T320 100" fill="none" stroke="#2563eb" stroke-width="3"/>
  <line x1="100" y1="170" x2="320" y2="170" stroke="#334155" stroke-width="1" stroke-dasharray="4 4"/>
  <text x="200" y="190" font-size="13" fill="#334155" text-anchor="middle">tabung (air di kiri)</text>
  <text x="200" y="20" font-size="13" fill="#334155" text-anchor="middle">gelombang berdiri di dalam tabung</text>
</svg>`;
