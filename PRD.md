# PRD — SonaLab (nama kerja): Media Praktikum Gelombang Bunyi Berbasis Satu HP

Versi: 0.1 (draf) | Status: MVP scoping | Bahasa produk: Indonesia

---

## 1. Ringkasan

SonaLab adalah aplikasi web (PWA) yang mengubah satu smartphone menjadi **function generator + perekam/analisis spektrum + pemandu analisis ralat** untuk praktikum gelombang bunyi. Fokus pembeda bukan pada pengukurannya (sudah ada app seperti Phyphox), melainkan pada **alur belajar praktikum**: Prediksi → Ukur → Analisis ralat → Jelaskan → Laporan, dengan dukungan AI opsional untuk umpan balik penalaran.

## 2. Masalah

1. Praktikum gelombang bunyi konvensional butuh alat mahal (function generator, osiloskop, tabung resonansi) yang terbatas jumlahnya.
2. App pengukur yang ada kuat di sensor, tetapi tidak memandu siswa/mahasiswa lewat prosedur ilmiah (prediksi, ralat, interpretasi).
3. Analisis ralat (regresi linear, perambatan ralat) adalah bagian yang paling sulit di laporan praktikum dan biasanya dikerjakan manual di Excel tanpa pemahaman.
4. Perbedaan mic antar HP (AGC, filter) jarang dijelaskan sehingga hasil sulit dipercaya dan siswa tidak belajar tentang akurasi vs presisi.

## 3. Tujuan dan Non-Tujuan

**Tujuan MVP**
- G1. Pengguna dapat menyelesaikan 1 eksperimen lengkap (resonansi kolom udara) hanya dengan 1 HP + tabung sederhana.
- G2. Aplikasi menghasilkan **data praktikum siap olah** (parameter + tabel puncak frekuensi + grafik titik data). **Siswa menghitung sendiri** gradien, ralat, v bunyi ± Δv, dan perbandingan ke nilai teori, dengan bantuan fitur **Panduan Pengerjaan** (fitur terpisah dari alur ukur).
- G3. Alur POE terintegrasi (prediksi tercatat sebelum data muncul).
- G4. Ekspor data + grafik + ringkasan analisis siap ditempel ke laporan.
- G5. Pengguna dapat membuka **materi konsep** (rumus dasar + ilustrasi) di dalam aplikasi sebelum dan selama praktikum.
- G6. Tersedia dua mode belajar: **mandiri** dan **kelompok** (data pengukuran anggota digabung).
- G7. Guru dapat membuat kelas, memantau progres, dan menerima data hasil siswa/kelompok.

**Pentahapan (disarankan).** G5-G7 menambah cakupan secara signifikan karena membutuhkan server, akun guru, dan pengelolaan data siswa. Agar MVP tetap selesai, dibagi dua fase:
- **Fase 1 (MVP-1):** G1-G5 + mode mandiri. Murni sisi klien (kecuali fungsi AI opsional).
- **Fase 2 (MVP-2):** G6-G7: kelompok, kelas, dasbor guru, pengiriman data. Butuh backend.

**Non-tujuan (MVP)**
- Dasbor guru **real-time/live** (streaming data saat siswa mengukur). Fase 2 hanya menerima data saat siswa menekan Kirim.
- Eksperimen selain resonansi tabung (Doppler, layangan, dll. → pasca-MVP).
- Akun lengkap untuk siswa (email/password). Siswa masuk dengan kode kelas + nama panggilan; hanya guru yang punya akun.
- Aplikasi native.
- AI yang menghitung atau "membuatkan" laporan.

## 4. Pengguna

| Persona | Kebutuhan utama |
|---|---|
| **Mahasiswa pendidikan fisika / fisika dasar** (utama) | Alat ukur pengganti, analisis ralat benar, laporan cepat |
| **Siswa SMA Fase F (sekunder)** | Alur terpandu, bahasa sederhana, visual partikel |
| **Dosen / guru pengampu praktikum** | Eksperimen murah dan replikabel, bukti proses belajar |

## 5. User Story (MVP)

- U1. Sebagai mahasiswa, saya memilih eksperimen "Resonansi Tabung" dan melihat tujuan, alat, dan prosedur singkat.
- U2. Sebagai mahasiswa, saya diminta **memprediksi** frekuensi resonansi dasar dari panjang tabung sebelum mengukur.
- U3. Sebagai mahasiswa, saya menjalankan kalibrasi mic (nada referensi) agar tahu galat frekuensi alat saya.
- U4. Sebagai mahasiswa, saya merekam bunyi dari tabung (mode ketuk atau sweep) dan melihat spektrum langsung.
- U5. Sebagai mahasiswa, saya melihat puncak resonansi terdeteksi otomatis dan bisa mengoreksinya manual.
- U6. Sebagai mahasiswa, saya mendapat tabel data dan grafik titik f vs n (atau f vs 1/L); gradien, ralat, dan v saya hitung sendiri.
- U7. Sebagai mahasiswa, saya menulis penjelasan singkat membandingkan prediksi dan hasil, lalu (opsional) mendapat umpan balik AI.
- U8. Sebagai mahasiswa, saya mengekspor data (CSV), grafik (PNG), dan ringkasan analisis (Markdown/teks).
- U9. Sebagai siswa, saya membuka halaman **Konsep** untuk melihat rumus dasar (v = λf, f_n tabung, v(T), ralat) beserta simbol, satuan, penjelasan, contoh soal, dan ilustrasi.
- U10. Sebagai siswa, saya mengubah panjang tabung di kalkulator mini dan melihat f₁ prediksi serta ilustrasi gelombang berdiri ikut berubah.
- U11. Sebagai siswa, saya memilih mode **Mandiri** atau **Kelompok** sebelum memulai praktikum.
- U12. Sebagai anggota kelompok, saya bergabung dengan kode kelompok, dan pengukuran dari HP semua anggota digabung menjadi satu set data yang dianalisis bersama.
- U13. Sebagai guru, saya membuat kelas, memilih eksperimen/tugas, dan membagikan kode kelas.
- U14. Sebagai guru, saya melihat progres tiap siswa/kelompok (langkah yang sudah dicapai), hasil hitungan siswa, prediksi vs hasil, dan kualitas data.
- U15. Sebagai guru, saya mengunduh rekap seluruh kelas (CSV) dan melihat ringkasan sebaran hasil kelas.
- U16. Sebagai siswa, saya tahu persis data apa yang dikirim ke guru dan dapat melihatnya sebelum mengirim.
- U17. Sebagai siswa, saya membuka **Panduan Pengerjaan** kapan saja untuk melihat langkah menghitung gradien, ralat, v, dan selisih ke teori, lengkap dengan contoh terkerjakan.
- U18. Sebagai siswa, saya mengisi **Lembar Hasil** dengan hitunganku sendiri dan menyimpannya.
- U19. Sebagai siswa yang macet di suatu langkah, saya meminta petunjuk bertahap tanpa langsung diberi jawaban akhir.
- U20. Sebagai siswa, saya (opsional) memeriksa jawabanku terhadap nilai acuan setelah mengisi hasilku sendiri.

## 6. Kebutuhan Fungsional

Prioritas: **P0** wajib MVP, **P1** sebaiknya ada, **P2** pasca-MVP.

| ID | Kebutuhan | Prioritas |
|---|---|---|
| F1 | Pemilihan eksperimen + halaman panduan (tujuan, alat, prosedur, keselamatan pendengaran) | P0 |
| F2 | Input parameter: panjang tabung L, diameter dalam d, suhu ruang T, jenis tabung (tertutup/terbuka), beserta ketidakpastian pembacaan alat ukur | P0 |
| F3 | Langkah **Prediksi**: input prediksi f₁ dan alasan; dikunci sebelum pengukuran | P0 |
| F4 | Pembangkit nada (Web Audio OscillatorNode): frekuensi tetap dan sweep terkontrol, dengan batas volume dan peringatan | P0 |
| F5 | Perekaman mic dengan AGC, noise suppression, echo cancellation **dimatikan** bila didukung browser; tampilkan status apa yang aktif | P0 |
| F6 | Spektrum FFT real-time + deteksi puncak dengan interpolasi parabolik | P0 |
| F7 | Mode kalibrasi: bandingkan frekuensi terdeteksi vs nada referensi (mis. 440 Hz, 1000 Hz) → hitung offset | P1 |
| F8 | Koreksi ujung (end correction) 0,61·r dijelaskan di Panduan Pengerjaan; siswa menerapkannya sendiri | P0 |
| F9 | **Panduan Pengerjaan** (fitur terpisah, dapat dibuka dari menu dan dari Lembar Hasil): langkah demi langkah menghitung gradien regresi linear dan ralatnya, dengan contoh terkerjakan memakai **data contoh** (bukan data siswa) | P0 |
| F10 | Panduan perambatan ralat ke v dan format pelaporan (angka penting); petunjuk bertahap yang dibuka siswa bila macet | P0 |
| F11 | Panduan menghitung v teori pada suhu ruang dan selisih persen; **Lembar Hasil** isian siswa (gradien, Δgradien, v, Δv, v teori, selisih %) | P0 |
| F12 | Visualisasi partikel/rapatan-renggangan sinkron dengan sinyal (sederhana, 1 mode) | P1 |
| F13 | Langkah **Jelaskan**: teks bebas pembanding prediksi vs hasil | P0 |
| F14 | Umpan balik AI atas penjelasan (lihat §8), dapat dimatikan | P1 |
| F15 | Ekspor data mentah (CSV), PNG grafik titik data, dan lembar data + Lembar Hasil siswa | P0 |
| F16 | Penyimpanan lokal (IndexedDB/localStorage) agar data tidak hilang | P0 |
| F17 | Offline-first (service worker) setelah muat pertama | P1 |
| F18 | Mode gelap/terang, ukuran teks bisa diubah | P2 |
| F19 | Halaman **Konsep**: rumus dasar (v=λf, T=1/f, f_n tabung tertutup/terbuka, koreksi ujung, v(T), regresi dan ralat) dengan simbol, satuan, penjelasan, dan contoh soal terkerjakan | P0 (Fase 1) |
| F20 | Pustaka **ilustrasi** (SVG original): gelombang longitudinal (rapatan-renggangan), simpul/perut tabung tertutup dan terbuka, hubungan f-λ, koreksi ujung, ralat regresi; teks alternatif tiap gambar | P0 (Fase 1) |
| F21 | Kalkulator mini interaktif di halaman Konsep (ubah L, T → f₁, λ; ilustrasi ikut berubah) | P1 (Fase 1) |
| F22 | Kuis cek konsep 3-5 soal (pra-lab) berbasis miskonsepsi umum; hasil tersimpan | P1 (Fase 1) |
| F23 | Pemilih mode: **Mandiri** / **Kelompok** | P0 (Fase 1: mandiri saja) |
| F24 | Mode Mandiri: alur penuh, data lokal; opsi kirim hasil ke guru bila sudah bergabung kelas | P0 |
| F25 | Mode Kelompok: buat/gabung kelompok via kode, maks. 5 anggota, peran (operator, pencatat, analis, penyaji), pengukuran dari beberapa HP digabung dengan offset kalibrasi per perangkat, jejak kontribusi per anggota | P0 (Fase 2) |
| F26 | Gabung kelas via kode kelas + nama panggilan (tanpa email siswa) | P0 (Fase 2) |
| F27 | Akun guru (login), buat kelas, pilih eksperimen/tugas, tenggat, aktif/nonaktifkan AI | P0 (Fase 2) |
| F28 | Dasbor guru: daftar siswa/kelompok, status langkah, hasil hitungan siswa (v, Δv), nilai acuan dari data, selisih keduanya, prediksi vs hasil, indikator kualitas data (jumlah puncak, R², offset kalibrasi) | P0 (Fase 2) |
| F29 | Detail per siswa/kelompok: prediksi, penjelasan, log umpan balik AI, data puncak | P1 (Fase 2) |
| F30 | Ringkasan kelas: sebaran hasil v, tanda miskonsepsi dari prediksi (berbasis aturan) | P1 (Fase 2) |
| F31 | Unduh rekap kelas (CSV) | P0 (Fase 2) |
| F32 | Antrean kirim offline: hasil terkirim otomatis saat online | P1 (Fase 2) |
| F33 | Persetujuan dan transparansi: layar "data yang dikirim", pratinjau sebelum kirim, hapus data milik sendiri | P0 (Fase 2) |
| F34 | Isolasi data: guru hanya dapat melihat kelasnya sendiri (aturan akses di server) | P0 (Fase 2) |
| F35 | **Nilai acuan** (tersembunyi dari siswa): dihitung kode dari data siswa (regresi, ralat, v); dipakai untuk contoh di Panduan (data contoh), pemeriksaan opsional, dan dasbor guru | P0 |
| F36 | Tombol **Periksa jawabanku** (opsional, dapat dinonaktifkan guru): membandingkan hasil siswa dengan nilai acuan dan memberi petunjuk selisih (mis. "gradienmu jauh dari pola data"), bukan jawaban langsung | P1 |
| F37 | Petunjuk bertahap AI per langkah Panduan (pertanyaan pemandu); fallback petunjuk statis tanpa AI | P1 |

## 7. Spesifikasi Perhitungan (isi Panduan Pengerjaan dan nilai acuan)

> **Peran bagian ini berubah:** rumus di bawah ini adalah (a) isi **Panduan Pengerjaan** yang dibaca siswa, dan (b) dasar perhitungan **nilai acuan** tersembunyi (F35). Aplikasi **tidak** menampilkan hasil akhir kepada siswa sebelum mereka mengisi hitungan sendiri.

**Kolom udara tertutup satu ujung** (frekuensi resonansi, n = 1, 3, 5, …):

f_n = n · v / (4 (L + 0,61 r))

Regresi f_n terhadap n menghasilkan gradien a = v / (4 (L + 0,61 r)), sehingga:

v = 4 · a · (L + 0,61 r)

**Tabung terbuka dua ujung** (n = 1, 2, 3, …): f_n = n · v / (2 (L + 1,22 r)), sehingga v = 2 · a · (L + 1,22 r).

**Ralat gradien** dari regresi OLS: s_a dihitung dari residual (n − 2 derajat kebebasan).

**Perambatan ralat** (L, r independen dari a):

(Δv / v)² = (Δa / a)² + (Δ(L + 0,61 r) / (L + 0,61 r))²

**Nilai teori:** v(T) = 331,3 · √(1 + T/273,15) m/s (T dalam °C).

**Pelaporan:** v ± Δv dengan angka penting yang konsisten; selisih persen dan apakah nilai teori masuk dalam rentang ±Δv (atau ±2Δv).

> Semua rumus harus diverifikasi dosen pengampu dan diuji dengan data publik sebelum rilis. Rujukan eksperimen: lihat KETERBARUAN-AI.md §6.

## 8. Spesifikasi AI (opsional, dapat dimatikan)

**Prinsip:** AI memberi *umpan balik penalaran*, tidak menghasilkan angka.

| Fitur | Masukan ke AI | Keluaran | Batasan |
|---|---|---|---|
| Pelatih POE | prediksi + alasan + hasil (angka dari mesin hitung) | pertanyaan Socratic, bukan jawaban langsung | Dilarang menyebut nilai "benar" yang tidak ada di konteks |
| Pembaca anomali | spektrum ringkas (puncak, SNR), parameter | dugaan penyebab (mis. noise, panjang tabung salah ukur) + saran ulang ukur | Disajikan sebagai hipotesis |
| Umpan balik penjelasan | teks siswa + rubrik (prediksi, bukti data, ralat, kesimpulan) | skor kualitatif per kriteria + 1–2 saran | Tidak menulis ulang teks siswa |
| Petunjuk pengerjaan | langkah Panduan yang sedang dibuka + isian siswa di langkah itu | pertanyaan pemandu ("sudah kamu cari selisih tiap titik terhadap garis?") | Tidak memberi angka jawaban akhir; maksimal 1 petunjuk per permintaan |

**Pengaman (wajib):**
1. Nilai acuan dihitung oleh kode; AI hanya menerima angka itu sebagai konteks dan tidak menghitung sendiri. Nilai acuan tidak pernah ditampilkan ke siswa lewat AI.
2. Label permanen: "Umpan balik AI dapat keliru. Cek dengan dosen/teman."
3. Fallback tanpa AI: petunjuk berbasis aturan (rule-based) tetap tersedia offline.
4. Kunci API tidak boleh ada di sisi klien; gunakan fungsi serverless sebagai perantara.
5. Tidak mengirim data pribadi; hanya data eksperimen dan teks penjelasan.
6. Log interaksi AI disimpan lokal dan dapat diekspor (untuk keperluan penelitian dengan persetujuan).

## 9. Kebutuhan Non-Fungsional

- **Kompatibilitas:** Chrome Android 9+ (utama), Safari iOS (diuji; pembatasan mic mungkin berbeda).
- **Performa:** berjalan lancar di HP RAM 3 GB; FFT ≥ 10 pembaruan/detik.
- **Ukuran:** muat awal < 1 MB tanpa AI.
- **Aksesibilitas:** kontras WCAG AA, target sentuh ≥ 44 px.
- **Keamanan pendengaran:** volume awal rendah, peringatan sebelum nada > 1 kHz berdurasi lama.
- **Privasi:** rekaman audio diproses di perangkat dan tidak pernah diunggah. Yang dikirim ke guru hanya hasil terolah (parameter, puncak, hasil, teks penjelasan), dengan pratinjau sebelum kirim.
- **Data siswa (Fase 2):** nama panggilan/pseudonim, bukan identitas lengkap; akses dibatasi per kelas; dapat dihapus atas permintaan. Jika pengguna berusia di bawah 18 tahun (siswa SMA), perlu persetujuan sekolah/orang tua dan penelaahan ketentuan UU Pelindungan Data Pribadi (UU No. 27 Tahun 2022) sebelum uji coba.

## 10. Metrik Keberhasilan

| Metrik | Target MVP (uji coba kecil) |
|---|---|
| Waktu menyelesaikan eksperimen penuh | ≤ 45 menit |
| Selisih v (dihitung dari data aplikasi) vs teori, kondisi baik | ≤ 5% pada mayoritas percobaan |
| Skor kegunaan (SUS) | ≥ 68 |
| Pemahaman ralat (tes singkat pra-pasca) | ada peningkatan pada kelompok uji |
| Tingkat selesai alur (mulai → ekspor) | ≥ 80% |

Target ini adalah titik awal untuk dikoreksi setelah uji coba, bukan hasil yang sudah terbukti.

## 11. Risiko

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Browser mengabaikan pengaturan matikan AGC | hasil amplitudo tidak andal | Fokus pada **frekuensi** (tahan AGC); tampilkan status; uji lintas perangkat |
| Respons frekuensi speaker/mic HP tidak rata | puncak palsu | Mode kalibrasi + tampilkan keterbatasan |
| AI memberi umpan balik keliru | miskonsepsi | Pengaman §8; evaluasi pakar sebelum dipakai ke siswa |
| Ketergantungan pada AI | belajar dangkal | AI hanya bertanya/memberi petunjuk; opsi dimatikan |
| Cakupan melebar | MVP tidak selesai | Patuhi pentahapan dan non-tujuan §3 |
| Data siswa terlihat pihak yang tidak berhak | pelanggaran privasi | Pseudonim, aturan akses per kelas, tanpa audio, hapus data |
| Dasbor terasa seperti pengawasan berlebihan | siswa tertekan | Transparansi apa yang dilihat guru; fokus pada proses belajar |
| Menggabung data antar HP dengan mic berbeda | data tidak homogen | Offset kalibrasi per perangkat; tandai perangkat; guru bisa melihat per perangkat |

## 12. Pertanyaan Terbuka

1. Target utama: mahasiswa pendidikan fisika (praktikum gelombang) atau siswa SMA Fase F?
2. Eksperimen MVP: tabung tertutup, terbuka, atau keduanya?
3. Apakah nama "SonaLab" dipakai atau diganti?
4. Ada kebutuhan format laporan mengikuti template praktikum kampus tertentu?
5. Anggaran/akses API AI untuk uji coba (atau mulai dari mode tanpa AI)?
6. Fase 2 (kelas + guru) dikerjakan setelah Fase 1 selesai, atau paralel?
7. Siapa yang menyediakan server/hosting, dan siapa pemilik data (kampus, sekolah, atau pengembang)?
8. Apakah uji coba melibatkan siswa SMA (di bawah 18 tahun)? Jika ya, mekanisme persetujuan apa yang tersedia?
