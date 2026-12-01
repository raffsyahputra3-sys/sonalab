# SonaLab — MVP Fase 1 (implementasi)

PWA untuk eksperimen **resonansi tabung** (mengukur kecepatan bunyi). Mengikuti
`docs/ROADMAP-MVP.md` Fase 1 (MVP-1, tanpa server): alur POE, kalibrasi dasar,
spektrum + deteksi puncak, tabel data + grafik titik, Panduan Pengerjaan,
Lembar Hasil, halaman Konsep, ekspor, offline, AI opsional.

## Menjalankan

Klik dua kali **`Jalankan SonaLab.bat`** (butuh Node.js), atau:

```bash
node scripts/serve.js          # http://localhost:5173/
```

Setelah dibuka sekali, app bisa dipasang ke layar utama (PWA) dan dipakai
**offline** tanpa server, akun, atau AI. Tidak ada CDN/font/skrip luar.

Harus lewat http/https (bukan `file://`) karena `getUserMedia` butuh origin aman.
`localhost` sudah dianggap aman.

## Metode

- **Dua HP** (bawaan): HP saling memancarkan chirp 2-6 kHz dan merekam; selang waktu bertanda dari kedua HP dijumlahkan (`2D/v`), sehingga jam dan latensi tidak perlu disamakan. Lihat `src/audio/ranging.js`.
- **Resonansi tabung**: perlu tabung atau botol.

Pemasangan di HP tanpa laptop: lihat `PASANG-DI-HP.md`.

## Menguji

```bash
node --test                    # 24 uji unit: fft, puncak, regresi, ralat, fisika, ranging dua HP
node scripts/cek-impor.mjs     # semua modul dapat diimpor
node scripts/cek-ui.mjs        # render semua layar + aksi utama (DOM tiruan)
```

## Struktur

```
index.html, manifest.webmanifest, sw.js     shell PWA + cache offline
src/audio/     fft.js  peaks.js  mic.js  tone.js
src/analysis/  regression.js  uncertainty.js  physics.js   (nilai acuan, internal)
src/guide/     guide.js        Panduan Pengerjaan (6 langkah + contoh terkerjakan)
src/ui/        app.js  state.js  komponen.js  spektrum.js  grafik.js  style.css
src/ui/screens siapkan  prediksi  ukur  jelaskan  hasil  konsep
src/storage/   db.js           IndexedDB + fallback localStorage
src/ai/        client.js  prompts.js  guardrails.js         (opsional)
src/export/    file.js  csv.js  png.js  summary.js
src/content/   konsep.js       rumus, SVG, contoh soal
src/classroom/ (kosong — Fase 2)
tests/         uji unit
docs/          PRD, DESIGN, ROADMAP-MVP, KETERBARUAN-AI
```

## Catatan penting

- **Nilai acuan tersembunyi.** Modul `src/analysis/` dan tombol "Periksa" di
  Lembar Hasil hanya dipakai untuk pemeriksaan opsional (guru/pembanding) dan
  **tidak** tampil di alur siswa sampai ditekan.
- **AI opsional.** Isi `AI_CONFIG.endpoint` di `src/ai/client.js` untuk
  mengaktifkannya. Bila kosong/gagal, umpan balik otomatis (rule-based) yang
  dipakai — alur tetap lengkap.
- **Privasi.** Rekaman audio tidak pernah disimpan atau dikirim; hanya nilai
  puncak yang dicatat.
- **Keselamatan.** Ada peringatan pendengaran dan batas volume (`BATAS_VOLUME`).
- **Belum diuji di perangkat nyata.** Rencana uji 3 HP × 2 browser ada di
  `docs/ROADMAP-MVP.md` §5; hasil pengukuran perlu diverifikasi di lapangan.

## Belum dikerjakan (Fase 2, butuh backend)

Kelas + kode kelas, akun guru, mode Kelompok, pengiriman hasil, dasbor guru,
rekap CSV, persetujuan dan privasi. Lihat `docs/ROADMAP-MVP.md` §4 (minggu 9-14).
