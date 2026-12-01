# ROADMAP-MVP.md — SonaLab (nama kerja)

Rencana teknis dan jadwal MVP. Estimasi waktu adalah perkiraan awal untuk 1 pengembang dan perlu dikoreksi setelah prototipe pertama.

---

## 1. Lingkup MVP (ringkas)

**Fase 1 (MVP-1), tanpa server:** 1 eksperimen (resonansi tabung), alur POE, kalibrasi dasar, tabel data + grafik titik, **Panduan Pengerjaan** (gradien, ralat, v, bandingkan teori) dengan **Lembar Hasil** isian siswa, halaman Konsep (rumus dasar + ilustrasi SVG + kalkulator mini), mode Mandiri, ekspor, offline dasar, AI opsional (1 fitur: pelatih POE/umpan balik penjelasan).

**Fase 2 (MVP-2), butuh backend:** kelas + kode kelas, akun guru, mode Kelompok (gabung data multi-HP), pengiriman hasil, dasbor guru, rekap CSV, persetujuan dan privasi.

**Tidak masuk:** dasbor real-time/live, eksperimen lain, visualisasi dari data mic mentah, aplikasi native, akun lengkap untuk siswa.

## 2. Keputusan Teknis

| Aspek | Pilihan | Alasan |
|---|---|---|
| Platform | PWA (HTML + JS) | Tanpa instal, lintas HP, mudah dibagikan lewat tautan |
| Audio | Web Audio API (`getUserMedia`, `AnalyserNode`, `OscillatorNode`) | Bawaan browser |
| Mic constraint | `echoCancellation`, `noiseSuppression`, `autoGainControl` = false | Mengurangi pengolahan sinyal; **hasil tergantung browser/perangkat dan harus diuji** |
| FFT | `AnalyserNode` untuk tampilan; FFT sendiri (atau pustaka kecil) untuk analisis puncak akurat | Resolusi frekuensi lebih terkontrol |
| Puncak | Interpolasi parabolik pada bin terbesar | Meningkatkan presisi di antara bin |
| Nilai acuan | Implementasi sendiri (OLS + ralat gradien + perambatan ralat), **tersembunyi dari siswa**; dipakai untuk data contoh di Panduan, pemeriksaan opsional, dan dasbor guru | Ringan; siswa tetap menghitung sendiri |
| Penyimpanan | IndexedDB (fallback localStorage) | Offline |
| Offline | Service worker (cache aset) | Cocok untuk laboratorium dengan sinyal buruk |
| Grafik | Canvas 2D sendiri atau pustaka kecil | Ukuran kecil |
| AI | Fungsi serverless sebagai perantara ke API LLM (model-agnostik) | Kunci API aman, bisa ganti penyedia |
| Konten | Materi dan ilustrasi sebagai file statis (SVG + JSON/Markdown) | Offline, mudah direvisi dosen |
| Backend (Fase 2) | BaaS (mis. Supabase atau Firebase) atau server sendiri | Auth guru, database, aturan akses per kelas. **Belum dibandingkan di sini**; pilih setelah cek harga/kuota dan lokasi data |
| Autentikasi | Guru: login (email/Google). Siswa: kode kelas + nama panggilan | Menghindari pengumpulan akun siswa |
| Sinkronisasi | Kirim hasil terolah saat tombol Kirim ditekan + antrean offline | Sederhana; real-time ditunda |

## 3. Struktur Proyek (usulan)

```
sonalab/
├─ index.html
├─ manifest.webmanifest
├─ sw.js
├─ src/
│  ├─ audio/        # mic.js, tone.js, fft.js, peaks.js
│  ├─ analysis/     # nilai acuan: regression.js, uncertainty.js, physics.js
│  ├─ guide/        # Panduan Pengerjaan: langkah, contoh terkerjakan, petunjuk
│  ├─ ui/           # screens, components
│  ├─ storage/      # db.js
│  ├─ ai/           # client.js, prompts.js, guardrails.js
│  ├─ export/       # csv.js, png.js, summary.js
│  ├─ classroom/    # kelas, kelompok, sinkronisasi (Fase 2)
│  └─ content/      # konsep (rumus, contoh soal, kuis), ilustrasi SVG
├─ tests/           # uji unit untuk analysis/ dan peaks.js
└─ docs/            # PRD.md, DESIGN.md, ROADMAP-MVP.md
```

## 4. Milestone

| Minggu | Sasaran | Keluaran |
|---|---|---|
| 1 | Fondasi: spektrum live + pembangkit nada + izin mic | Prototipe audio berjalan di 2–3 HP berbeda |
| 2 | Deteksi puncak + kalibrasi | Puncak stabil untuk nada referensi; offset terukur |
| 3 | Tabel data + grafik titik; modul nilai acuan; kerangka Panduan Pengerjaan | Modul `analysis/` lulus uji unit; langkah-langkah Panduan tersusun |
| 4 | Alur POE + antarmuka lengkap + Lembar Hasil + isi Panduan Pengerjaan + halaman Konsep (rumus, ilustrasi, kalkulator mini) | Alur Siapkan → Jelaskan utuh; panduan dan materi konsep awal |
| 5 | Ekspor + penyimpanan + offline | CSV/PNG/ringkasan; PWA terpasang |
| 6 | Integrasi AI (satu fitur) + pengaman | Umpan balik dengan label, fallback rule-based |
| 7 | Uji kegunaan kecil (5–10 pengguna) + perbaikan | Catatan temuan, SUS awal |
| 8 | Validasi akurasi lintas perangkat + rilis uji | Laporan akurasi, rilis versi 0.1 |
| 9 | Backend dasar: akun guru, kelas, kode kelas | Guru membuat kelas; siswa bergabung via kode |
| 10 | Kirim hasil + pratinjau kirim + antrean offline + aturan akses per kelas | Data terkirim; uji isolasi data lulus |
| 11 | Dasbor guru: tabel kelas, detail siswa, unduh CSV | Dasbor v1 |
| 12 | Mode Kelompok: lobi, gabung data multi-HP, offset per perangkat | Analisis gabungan |
| 13 | Uji keamanan akses + privasi + uji kegunaan dengan guru | Temuan dan perbaikan |
| 14 | Uji coba kelas kecil (dengan persetujuan) + rilis 0.2 | Data uji coba |

Catatan: minggu 1-8 sudah termasuk pembuatan konten Konsep dan ilustrasi, yang memakan waktu lebih dari kelihatannya (penulisan, pembuatan SVG, pemeriksaan dosen). Estimasi Fase 2 (minggu 9-14) kasar dan sering meleset karena ada sisi server, keamanan, dan persetujuan data.

## 5. Rencana Pengujian

**Uji unit (otomatis)**
- Regresi: bandingkan dengan perhitungan referensi (Python/NumPy/Excel) pada data sintetis dan data publik.
- Perambatan ralat: kasus dengan hasil yang dihitung manual.
- Puncak: sinyal sintetis sinus + noise pada SNR berbeda; periksa galat frekuensi.

**Uji perangkat**
- Minimal 3 HP (rentang harga berbeda) × 2 browser. Catat apakah constraint AGC dihormati, respons speaker, galat frekuensi pada nada referensi.

**Uji eksperimen nyata**
- Tabung dengan panjang diketahui; bandingkan v hasil dengan v(T) dari termometer. Catat selisih dan ralat.

**Uji AI**
- Kumpulan kasus uji (prediksi benar/salah, penjelasan baik/buruk). Pakar (dosen) menilai apakah umpan balik akurat dan tidak membocorkan jawaban.
- Pantau kasus AI menyebut fakta yang salah.

**Uji pengguna**
- Skenario tugas, waktu selesai, kesalahan, SUS, wawancara singkat.
- **Uji Panduan:** 3-5 siswa mengerjakan hitungan hanya dengan Panduan; catat langkah yang membingungkan dan petunjuk yang paling sering dibuka.

## 6. Definisi Selesai (MVP)

- [ ] Alur penuh berjalan di ≥ 3 HP berbeda
- [ ] Panduan Pengerjaan lengkap, diperiksa dosen, dan dapat diikuti siswa tanpa bantuan
- [ ] Lembar Hasil menyimpan hitungan siswa; nilai acuan tidak terlihat siswa
- [ ] Hasil ekspor dapat dibuka dan dipakai di laporan
- [ ] Semua uji unit analisis lulus
- [ ] AI dapat dimatikan, dan alur tetap lengkap tanpanya
- [ ] Peringatan pendengaran dan batas volume aktif
- [ ] Dokumen uji akurasi lintas perangkat tersedia
- [ ] Halaman Konsep: semua rumus dan contoh soal sudah diperiksa dosen

**Tambahan Fase 2:**
- [ ] Guru hanya dapat melihat data kelasnya sendiri (diuji dengan akun guru kedua)
- [ ] Siswa dapat melihat pratinjau dan menahan pengiriman data
- [ ] Gabungan data kelompok memakai offset kalibrasi per perangkat
- [ ] Mekanisme persetujuan dan penghapusan data berfungsi

## 7. Backlog Pasca-MVP

1. Eksperimen: efek Doppler, layangan (beats), kecepatan bunyi lewat gema/time-of-flight.
2. Visualisasi partikel dari data mic.
3. Mode kelas **real-time/live**: streaming data banyak HP ke dasbor guru saat pengukuran (Fase 2 hanya menerima data saat siswa menekan Kirim).
4. Pengayaan konten: Bank miskonsepsi gelombang + pertanyaan POE per topik.
5. Ekspor langsung ke templat LKPD/laporan.
6. Dashboard analitik pembelajaran (dengan persetujuan).
7. Versi bahasa Inggris untuk publikasi/penyebaran.

## 7B. Sketsa Model Data (Fase 2)

```
guru(id, nama, email)
kelas(id, guru_id, nama, kode, eksperimen, tenggat, ai_aktif)
peserta(id, kelas_id, nama_panggilan)
kelompok(id, kelas_id, kode, nama)
anggota_kelompok(kelompok_id, peserta_id, peran)
percobaan(id, peserta_id, kelompok_id, perangkat, parameter, prediksi, status_langkah, dibuat)
puncak(id, percobaan_id, n, f_hz, ralat_hz, dipakai)
hasil_siswa(percobaan_id, gradien, dgradien, v, dv, v_teori, selisih_persen, diperbarui)
nilai_acuan(percobaan_id, gradien, v, dv, r2, jumlah_puncak)
penjelasan(percobaan_id, teks, umpan_balik_ai)
```

Aturan akses: guru hanya membaca baris yang kelasnya miliknya; peserta hanya menulis/membaca data miliknya dan kelompoknya. Rekaman audio mentah tidak disimpan di server.

## 8. Daftar Periksa Etika dan Keselamatan

- Persetujuan sebelum pengumpulan data penelitian (informed consent).
- Tidak mengunggah rekaman audio.
- Peringatan pendengaran dan batas amplitudo.
- Transparansi penggunaan AI kepada pengguna.
- Siswa diberi tahu data apa yang dilihat guru (pratinjau sebelum kirim).
- Persetujuan sekolah/orang tua untuk peserta di bawah 18 tahun; telaah UU Pelindungan Data Pribadi (UU No. 27 Tahun 2022) sebelum uji coba.
- Kebijakan retensi dan penghapusan data ditetapkan sebelum pengumpulan data.
