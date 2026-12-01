# KETERBARUAN-AI.md — Keterbaruan (Novelty) dan Integrasi AI untuk SonaLab

> Catatan jujur: bagian keterbaruan di bawah didasarkan pada **pencarian literatur singkat**, bukan tinjauan sistematis. Ketiadaan hasil di pencarian ini **bukan bukti** bahwa sesuatu belum ada. Sebelum dipakai di proposal/artikel, lakukan studi literatur menyeluruh (Google Scholar, Scopus, ERIC, DOAJ, Garuda/Sinta untuk konteks Indonesia).

---

## 1. Yang Sudah Ada (jangan diklaim sebagai baru)

| Komponen | Status di literatur | Rujukan (terverifikasi ada) |
|---|---|---|
| Ukur kecepatan bunyi dengan **satu HP + tabung karton** (resonansi, regresi f vs n, koreksi ujung 0,61r) | Sudah dipublikasikan | Hellesund, arXiv:1812.06732 |
| Kecepatan bunyi dengan **dua HP** (time-of-flight) memakai app phyphox | Sudah dipublikasikan | Staacks dkk., arXiv:1804.06243 |
| Resonansi dan kecepatan bunyi dengan **pipa penyedot debu + HP**, regresi f vs 1/L, hasil dengan ralat | Sudah dipublikasikan | Monteiro, Stari, Martí, arXiv:2208.02671 |
| Pengajaran **ralat dan ketidakpastian** dengan sensor HP | Sudah dipublikasikan | arXiv:2212.00590; arXiv:2005.13617; materi DigiPhysLab (Univ. Jyväskylä) |
| Anjuran metode **POE** (predict-observe-explain) untuk eksperimen berbasis HP | Sudah dianjurkan | arXiv:2008.07441 |
| **LLM** untuk menilai/memberi umpan balik laporan praktikum fisika | Sudah dieksplorasi | Abreu dkk., arXiv:2603.20412 |
| Umpan balik **ChatGPT** terintegrasi dalam eksperimen lab (AR kriptografi kuantum) | Sudah dieksplorasi | Coban dkk., arXiv:2411.00849 |
| Analisis data fisika **dengan dukungan AI** vs Excel (motivasi, stres) | Sudah dieksplorasi | Henze, Bresges, Becker-Genschow, arXiv:2412.20951 |
| Sistem umpan balik LLM berbasis ECD untuk pemecahan masalah fisika | Sudah dieksplorasi | arXiv:2512.10785 |
| App sensor/praktikum dengan alat analisis (Phyphox, Physics Toolbox, dsb.) | Sudah ada | Panduan lab Andrews Univ. (contoh pemakaian Phyphox) |

Kesimpulan: **tiap komponen sudah ada sendiri-sendiri.** Klaim "kami pertama yang mengukur bunyi dengan HP" atau "pertama yang memakai AI di lab fisika" tidak benar dan tidak boleh dipakai.

## 2. Celah yang Mungkin Menjadi Keterbaruan

Keterbaruan SonaLab bersifat **integratif dan pedagogis**, bukan teknis-sensor:

1. **Integrasi satu alur terpandu dalam satu aplikasi** untuk eksperimen bunyi: prediksi terkunci → kalibrasi mic → pengukuran → panduan analisis ralat (dihitung siswa sendiri) → penjelasan dengan umpan balik AI. Dari pencarian ini, komponen-komponen itu ditemukan terpisah (panduan kertas, app sensor, studi AI untuk laporan), belum terlihat sebagai satu produk yang terpadu untuk akustik.
2. **Panduan Pengerjaan analisis ralat bertahap** (contoh terkerjakan + petunjuk bertahap) yang terhubung ke data rekaman siswa sendiri, sementara hitungannya **dikerjakan siswa**. Ini membuat keterampilan analisis ralat lebih langsung terukur sebagai luaran riset.
3. **Pemisahan peran yang tegas**: siswa menghitung sendiri; nilai acuan (untuk pemeriksaan opsional dan guru) dari kode deterministik; AI hanya memberi petunjuk bertahap dan menilai penalaran. Ini menjawab risiko kesalahan fakta LLM (studi ECD pada pemecahan soal fisika melaporkan kesalahan faktual pada sekitar 20% umpan balik, arXiv:2512.10785).
4. **Konteks lokal**: berbahasa Indonesia, offline-first, selaras dengan CP Kurikulum Merdeka, dan dirancang untuk HP kelas menengah ke bawah. (Perlu diverifikasi lewat pencarian di basis data Indonesia seperti Garuda/Sinta.)
5. **Edukasi keterbatasan sensor** (AGC, respons mic) sebagai bagian dari konten belajar, bukan catatan kaki.

**Rumusan klaim yang aman:**
> "Pengembangan media praktikum gelombang bunyi berbasis satu smartphone yang mengintegrasikan alur POE, panduan pengerjaan analisis ralat, dan umpan balik AI terbatas, serta pengujian efektivitasnya terhadap keterampilan analisis ralat dan pemahaman konsep."

Kata kuncinya: **integrasi + pengujian efektivitas**. Bukti empiris efektivitas itulah yang menjadi kontribusi riset, bukan kemampuan teknisnya semata.

## 3. Apakah AI Bisa Diintegrasikan? Bisa, dengan batasan

AI relevan di pendidikan fisika, tetapi **harus dirancang agar tidak merusak tujuan belajar**. Rekomendasi:

| Fitur AI | Nilai | Risiko | Cara menekan risiko |
|---|---|---|---|
| **Pelatih POE (Socratic)**: bertanya balik atas prediksi vs hasil | Mendorong penalaran | AI "membocorkan" jawaban | Instruksi sistem: hanya bertanya/memberi petunjuk bertahap |
| **Pembaca anomali**: menduga penyebab data aneh | Bantu troubleshooting | Dugaan keliru | Sajikan sebagai hipotesis; arahkan ke uji ulang |
| **Umpan balik penjelasan siswa** berdasarkan rubrik | Umpan balik cepat dan konsisten | Kesalahan fakta; ketergantungan | Rubrik tetap; label "dapat keliru"; dosen sebagai penentu akhir |
| **Petunjuk pengerjaan** per langkah Panduan | Bantu siswa yang macet tanpa memberi jawaban | Jawaban bocor; ketergantungan | Pertanyaan pemandu saja; maksimal 1 petunjuk per permintaan; fallback petunjuk statis |
| **Ringkasan miskonsepsi kelas** (pasca-MVP) | Bantu guru | Privasi | Data dianonimkan; hanya dengan persetujuan |

**Yang tidak disarankan:** AI yang menghitung hasil, menulis laporan, atau menjawab soal praktikum untuk siswa. Itu menggeser pekerjaan kognitif dari siswa ke AI.

Bukti dari literatur yang ditemukan menunjukkan dua hal sekaligus: potensi (umpan balik cepat, konsistensi) dan kehati-hatian (variasi antar model/prompt, perlunya pengawasan guru; lihat Abreu dkk., arXiv:2603.20412). Artinya desain "AI sebagai pendukung, guru sebagai penentu" selaras dengan arah riset.

## 4. Rancangan Riset (usulan, untuk skripsi/penelitian pengembangan)

**Pendekatan:** R&D (misal ADDIE atau 4D) + uji efektivitas kuasi-eksperimen.

**Contoh rumusan masalah**
1. Bagaimana kelayakan (validitas ahli, kepraktisan) media SonaLab?
2. Seberapa akurat pengukuran kecepatan bunyi lintas perangkat?
3. Bagaimana pengaruh penggunaan SonaLab terhadap keterampilan analisis ralat dan pemahaman konsep gelombang bunyi dibanding praktikum konvensional?
4. Bagaimana persepsi pengguna terhadap umpan balik AI?

**Desain uji (contoh):** kelompok eksperimen (SonaLab dengan AI) vs kelompok pembanding (SonaLab tanpa AI, atau praktikum konvensional) — pra-tes dan pasca-tes.

**Instrumen (contoh):** tes konsep gelombang bunyi, rubrik keterampilan ralat, angket kegunaan (SUS), angket persepsi AI, lembar validasi ahli. Instrumen harus divalidasi dan diuji reliabilitasnya.

**Analisis:** N-gain, uji beda (sesuai asumsi normalitas), ukuran efek; analisis kualitatif log interaksi AI.

## 5. Isu Etika dan Praktis

- Persetujuan partisipan; data anonim.
- Transparansi kepada siswa bahwa umpan balik berasal dari AI.
- Biaya dan ketergantungan API: sediakan mode tanpa AI.
- Kunci API di sisi server; jangan di klien.
- Jangan mengklaim hasil efektivitas sebelum data terkumpul.

## 6. Daftar Rujukan (hanya yang benar-benar ditemukan; verifikasi ulang sebelum dikutip)

> Setiap entri di bawah muncul di hasil pencarian. **Cek sendiri** judul, penulis lengkap, tahun, dan DOI di sumber asli (arXiv/jurnal) sebelum dimasukkan ke daftar pustaka, karena aku hanya melihat cuplikan halaman.

1. Hellesund, S. *Measuring the Speed of Sound in Air Using a Smartphone and a Cardboard Tube.* arXiv:1812.06732.
2. Staacks, S., Hütz, S., Heinke, H., Stampfer, C. *Simple time-of-flight measurement of the speed of sound using smartphones.* arXiv:1804.06243.
3. Monteiro, M., Stari, C., Martí, A. C. *A home-lab experiment: resonance and sound speed using telescopic vacuum cleaner pipes.* arXiv:2208.02671.
4. Monteiro, M., Stari, C., Martí, A. C. *A home-lab to study uncertainties using smartphone sensors and determine the optimal number of measurements.* arXiv:2212.00590.
5. *A student experiment on error analysis and uncertainties based on mobile-device sensors.* arXiv:2005.13617.
6. *Feynman, Lewin, and Einstein Download Zoom: A Guide for Incorporating E-Teaching of Physics in a Post-COVID World.* arXiv:2008.07441.
7. Abreu, M., Suárez, Á., Stari, C., Martí, A. C. *Exploring the potential of ChatGPT for feedback and evaluation in experimental physics.* arXiv:2603.20412.
8. Coban, A., Dzsotjan, D., Küchemann, S., Durst, J., Kuhn, J., Hoyer, C. *AI Support Meets AR Visualization for Alice and Bob: Personalized Learning Based on Individual ChatGPT Feedback in an AR Quantum Cryptography Experiment for Physics Lab Courses.* arXiv:2411.00849.
9. Henze, J., Bresges, A., Becker-Genschow, S. *AI-Supported Data Analysis Boosts Student Motivation and Reduces Stress in Physics Education.* arXiv:2412.20951.
10. *Developing and Evaluating a Large Language Model-Based Automated Feedback System Grounded in Evidence-Centered Design for Supporting Physics Problem Solving.* arXiv:2512.10785.
11. DigiPhysLab (Erasmus+), Univ. Jyväskylä. *Uncertainty analysis, Student/Instructor version.* jyu.fi/digiphyslab.

## 7. Langkah Berikutnya

1. Lakukan pencarian sistematis (kata kunci: smartphone, acoustics, resonance, uncertainty, predict-observe-explain, LLM feedback, physics laboratory) dan buat tabel matriks perbandingan fitur (SonaLab vs Phyphox vs Physics Toolbox vs lainnya) berdasarkan **cek langsung ke app**, bukan ingatan.
2. Cari penelitian sejenis di Garuda/Sinta/Google Scholar berbahasa Indonesia.
3. Tentukan target pengguna (mahasiswa vs SMA) agar rumusan masalah dan instrumen terkunci.
