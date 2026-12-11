# SonaLab: Mengukur Kecepatan Bunyi dengan Dua HP

SonaLab adalah aplikasi Android untuk praktikum fisika tentang gelombang bunyi. Caranya gampang: **dua HP saling mengirim dan mendengar bunyi pendek**, lalu aplikasi menghitung **kecepatan bunyi di udara** dari jarak dan waktu yang dibutuhkan bunyi untuk lewat.

Tidak perlu tabung resonansi, function generator, osiloskop, laptop, atau internet. Cukup HP.

Aplikasi ini juga memandu kamu mengikuti cara kerja ilmuwan (siapkan → ukur → hitung → bandingkan dengan teori) dan menyediakan tutor offline bernama **Kak Gelo** yang menjawab pertanyaanmu dan menunjukkan langkah berikutnya.

> **Status:** masih prototipe. Aplikasi sudah dibuat dan diuji lewat simulasi komputer, tetapi **belum dicoba di HP sungguhan**. Lihat [Status validasi](#status-validasi).

**[⬇ Unduh APK terbaru](https://github.com/raffsyahputra3-sys/sonalab/releases/latest)** · Android 8.0 ke atas · sekitar 0,7 MB

---

## Tampilan

**Praktikum: pilih peran, lalu ikuti langkah bernomor**

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/2-pilih-peran.png" width="180" alt="Pilih peran"><br><sub><b>Pilih peran</b><br>Pengirim atau Penerima</sub></td>
    <td align="center"><img src="docs/screenshots/3-pengirim.png" width="180" alt="Langkah Pengirim"><br><sub><b>Pengirim</b><br>langkah tercentang, suhu & jarak pakai − / +</sub></td>
    <td align="center"><img src="docs/screenshots/3b-penerima.png" width="180" alt="Langkah Penerima"><br><sub><b>Penerima</b><br>ketuk nama HP Pengirim untuk menyambung</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/4-hasil.png" width="180" alt="Layar Hasil"><br><sub><b>Hasil</b><br>kecepatan bunyi, R², grafik garis</sub></td>
    <td align="center"><img src="docs/screenshots/5-kak-gelo.png" width="180" alt="Layar Kak Gelo"><br><sub><b>Kak Gelo</b><br>tutor offline yang bisa bicara</sub></td>
    <td align="center"><img src="docs/screenshots/1-sambutan.png" width="180" alt="Layar sambutan"><br><sub><b>Sambutan</b><br>saat pertama dibuka</sub></td>
  </tr>
</table>

**Modul belajar (menu Materi)**

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/6-materi.png" width="180" alt="Layar Materi"><br><sub><b>Materi</b><br>modul, kemajuan, tujuan, daftar bab</sub></td>
    <td align="center"><img src="docs/screenshots/8-bab-gelombang.png" width="180" alt="Bab Gelombang Bunyi"><br><sub><b>Bab 1</b><br>ilustrasi rapatan–regangan, kartu rumus</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/7-bab-metode.png" width="180" alt="Bab Pengirim dan Penerima"><br><sub><b>Bab 3</b><br>diagram pengirim–penerima bergantian</sub></td>
    <td align="center"><img src="docs/screenshots/9-kuis.png" width="180" alt="Kuis"><br><sub><b>Kuis</b><br>langsung tahu benar/salah + pembahasan</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/10-desibel.png" width="180" alt="Pengukur desibel"><br><sub><b>Pengukur desibel</b><br>dB langsung dari mikrofon, min/rata-rata/maks</sub></td>
    <td></td>
  </tr>
</table>

> Gambar di atas hanyalah **gambaran tampilan** yang dibuat dari desain aplikasi (warna, ukuran, dan tulisannya sama dengan aslinya), **bukan** foto layar HP. Angka di layar Ukur dan Hasil hanyalah **contoh**, bukan hasil pengukuran sungguhan. Di HP, besar huruf bisa beda-beda sesuai setelan HP-mu.

---

## Daftar isi

1. [Tampilan](#tampilan)
1. [Masalah yang diselesaikan](#masalah-yang-diselesaikan)
2. [Hipotesis yang diuji](#hipotesis-yang-diuji)
3. [Prinsip fisika dan metode](#prinsip-fisika-dan-metode)
4. [Alat dan prosedur percobaan](#alat-dan-prosedur-percobaan)
5. [Analisis data](#analisis-data)
6. [Sumber galat dan cara aplikasi menanganinya](#sumber-galat-dan-cara-aplikasi-menanganinya)
7. [Tutor Kak Gelo](#tutor-kak-gelo)
8. [Memasang dan membangun aplikasi](#memasang-dan-membangun-aplikasi)
9. [Struktur proyek](#struktur-proyek)
10. [Status validasi](#status-validasi)
11. [Privasi dan keselamatan](#privasi-dan-keselamatan)
12. [Pengembangan selanjutnya](#pengembangan-selanjutnya)

---

## Masalah yang diselesaikan

- Praktikum kecepatan bunyi biasanya butuh alat mahal dan jumlahnya sedikit (tabung resonansi, function generator, osiloskop). Jadi tidak semua sekolah bisa.
- Aplikasi pengukur yang sudah ada memang pintar mengukur, tapi **tidak mengajakmu berpikir seperti ilmuwan**: menebak dulu, mengolah data, menghitung ralat, dan menjelaskan hasilnya.
- Hampir semua siswa punya HP. Dua HP sudah cukup untuk mengirim dan mendengar bunyi.

---

## Hipotesis yang diuji

Percobaan ini dibuat untuk menguji dugaan-dugaan (hipotesis) berikut. Aplikasi menyediakan data dan hitungannya. Diterima atau ditolaknya dugaan tergantung **data yang kamu peroleh sendiri**.

> Catatan: **H0** artinya "dugaan yang berlawanan". Kita berusaha membuktikan H1–H5 benar, dan H0 salah.

### H1: Waktu tempuh bunyi sebanding dengan jarak

> Bunyi bergerak dengan kecepatan tetap, jadi makin jauh jaraknya, makin lama pula waktu bolak-baliknya `dt` (dan pertambahannya teratur/lurus):
>
> `dt = 2D / v + c`  (c = angka kecil karena speaker dan mikrofon ada di dalam HP, bukan di permukaannya)

- **H0:** `dt` tidak membentuk garis lurus terhadap jarak `D`.
- **Bukti yang dicari:** titik-titik pada grafik `dt` lawan `D` membentuk garis lurus. Nilai **R² ≥ 0,99** (mendekati 1) dan titik-titiknya tidak menyimpang beraturan.

### H2: Kecepatan bunyi tidak bergantung pada jarak

> Kecepatan bunyi itu sifat udara, bukan sifat jarak. Jadi sejauh apa pun, kecepatannya sama.

- **H0:** nilai kecepatan berubah beraturan seiring bertambahnya jarak.
- **Bukti yang dicari:** nilai *kecepatan terkoreksi* tiap titik (di layar Hasil) tersebar acak di sekitar satu angka, tidak naik atau turun terus.

### H3: Kecepatan bunyi hasil ukur cocok dengan teori

> Kecepatan bunyi di udara kering bergantung pada suhu:
>
> `v_teori = 331,3 · √(1 + T / 273,15)` m/s, dengan T dalam °C

- **H0:** hasil ukurmu jauh berbeda dari teori.
- **Bukti yang dicari:** selisih `|v_ukur − v_teori|` masih masuk akal, yaitu di dalam batas ralat (≈ 2·Δv). Untuk praktikum sekolah, selisih **≤ 3 %** sudah dianggap cocok.
- Aplikasi **tidak pernah mengubah hasil supaya mirip teori**. Teori hanya untuk pembanding; kecepatan dihitung murni dari datamu.

### H4 (lanjutan, tidak wajib): Kecepatan bunyi naik saat suhu naik

> Kecepatan bunyi naik sekitar 0,6 m/s setiap suhu naik 1 °C.

- **Cara menguji:** ulangi seluruh percobaan di suhu berbeda (misalnya pagi di ruang ber-AC, siang di luar), lalu bandingkan hasilnya.
- Aplikasi menyimpan satu sesi data. Perbandingan antar-sesi dilakukan sendiri lewat file CSV.

### H5 (lanjutan, tidak wajib): Kecepatan bunyi tidak bergantung pada frekuensi, kenyaringan, dan durasi bunyi

> Di udara, bunyi 1–3 kHz, 2–6 kHz, 4–8 kHz, dan 8–12 kHz merambat sama cepat. Bunyi yang lebih keras atau lebih panjang juga tidak jadi lebih cepat.

- **Cara menguji:** di kartu *Variasi bunyi* (layar Ukur, HP 1), ubah **satu hal saja**, lalu ukur di beberapa jarak. Ulangi untuk pilihan lain.
- **Analisis:** layar Hasil menghitung kecepatan untuk tiap kelompok (*Perbandingan variasi*). Dugaan diterima kalau kecepatan antar-kelompok sama dalam batas ralatnya.
- **Catatan:** speaker HP lemah di nada rendah, dan sebagian HP menyaring nada tinggi. Kalau satu pilihan sering "tidak terdeteksi", itu keterbatasan HP, bukan sifat bunyi.

### Hipotesis rekayasa (sisi teknis)

> Dua HP yang jamnya tidak sama tetap bisa mengukur waktu tempuh bunyi dengan galat kurang dari 1 %, karena selisih jam dan keterlambatan speaker/mikrofon saling menghapus.

Hipotesis ini **sudah diuji lewat simulasi** (lihat [Status validasi](#status-validasi)) dan masih perlu dibuktikan di HP sungguhan.

---

## Prinsip fisika dan metode

### Kenapa dua HP tidak perlu jam yang sama

Dua HP tidak memakai jam yang sama, jadi kita tidak bisa sekadar menghitung "waktu bunyi tiba dikurangi waktu bunyi dikirim". SonaLab memakai cara **ukur dua arah** (disebut prinsip *BeepBeep*):

1. HP A membunyikan chirp. Lalu kira-kira 0,35 detik kemudian, HP B juga membunyikan chirp.
2. **Kedua HP merekam kedua bunyi itu**, masing-masing dengan jamnya sendiri.
3. Tiap HP mengukur **selisih waktu** antara bunyi HP lain dan bunyinya sendiri:

   ```
   selang A = (tB + D/v) − tA = T + D/v
   selang B = (tA + D/v) − tB = D/v − T
   ```

   dengan `T` = jeda membunyikan kedua HP (kita tidak tahu pasti, dan berubah tiap kali).

4. Jumlahkan kedua selang:

   ```
   dt = selang A + selang B = 2D / v
   ```

Intinya, **ada pengirim dan penerima, tapi perannya bergantian**. Di tahap 1, HP A mengirim dan HP B menerima. Di tahap 2, HP B yang mengirim dan HP A menerima. Cara "satu alat mengirim sekaligus menerima" (*transceiver*) ini juga dipakai sonar dan radar. Layar Ukur menampilkan tiap tahap dan menyorot yang sedang berjalan.

Hebatnya, `T`, selisih jam, dan keterlambatan speaker/mikrofon **saling menghapus**. Bluetooth hanya dipakai untuk memulai pengukuran bersamaan dan bertukar angka, **bukan** untuk mengukur waktu.

### Kalau pemancarnya lebih dari satu HP

HP 1 jadi **pusat** dan bisa disambungkan sampai **tiga HP pemancar** (HP 2, HP 3, HP 4) sekaligus. Semua HP berbunyi bergiliran di "giliran" masing-masing: 1,5 detik + 0,35 detik × nomor giliran sejak rekaman dimulai.

- Di rekaman tiap HP, bunyinya sendiri paling keras. Bunyi HP lain dicari di sekitar waktu gilirannya (±0,15 detik), jadi tiap bunyi jelas asalnya.
- Untuk tiap pasangan HP 1 dan HP k berlaku rumus dua arah yang sama: `dt = selang HP 1(k) + selang HP k(1) = 2 D_k / v`.
- Kalau tiap HP pemancar diletakkan di jarak berbeda, **satu kali tekan Mulai bisa menghasilkan sampai tiga titik data**.
- Syaratnya, selisih waktu mulai merekam antar-HP (keterlambatan Bluetooth) kurang dari sekitar 0,12 detik. Semua HP juga harus memakai SonaLab versi yang sama.

### Bagaimana aplikasi tahu kapan bunyi tiba

- Bunyi yang dipancarkan berupa **chirp**: nada pendek yang nadanya menyapu naik. Bawaannya 30 milidetik, dari 2 kHz ke 6 kHz, dengan kenyaringan 60%.
- Frekuensi (1–3, 2–6, 4–8, atau 8–12 kHz), kenyaringan (30, 60, atau 90%), dan durasi (15, 30, atau 60 ms) bisa diubah di HP 1. Pilihan itu dikirim ke semua HP, dan pendeteksinya ikut menyesuaikan.
- Rekaman (48.000 sampel per detik) dicocokkan dengan pola chirp memakai **FFT** (*matched filter*). Puncak kecocokan menandai saat bunyi tiba.
- Ketelitiannya lebih halus dari satu sampel (di bawah 21 mikrodetik) berkat interpolasi parabola.
- Kalau pantulan dinding lebih kuat dari bunyi langsung, aplikasi memilih **bunyi paling awal yang cukup kuat** (deteksi tepi depan), bukan yang paling besar.

---

## Alat dan prosedur percobaan

### Apa yang perlu disiapkan

- **2 sampai 4 HP Android** (versi 8.0 ke atas), semuanya pakai SonaLab versi yang sama
- **Meteran** atau penggaris panjang
- **Ruang lapang dan tidak ramai** (lapangan, lorong lebar, atau aula)
- **Termometer** ruangan (kalau ada)

### Cara melakukannya

1. **Bagi tugas.** Buka tab *Praktikum*. Satu HP jadi **Pengirim** (yang mengatur), HP lain jadi **Penerima**.
2. **Sambungkan HP.** Nyalakan Bluetooth dan beri izin di semua HP — cukup sekali saja. Di HP Pengirim, tampilkan nama HP ini, lalu dari HP Penerima ketuk nama HP Pengirim itu.
3. **Susun HP.** Taruh HP saling berhadapan, sama tinggi, bagian speaker dan mikrofon saling menunjuk. Ukur jaraknya pakai meteran: **dari speaker ke speaker**.
4. **Isi lalu mulai.** Di HP Pengirim, isi suhu ruangan dan jarak (pakai tombol − / +). Tekan **Mulai**. Semua HP menghitung 3 detik, lalu merekam 5 detik sambil bergiliran berbunyi. Hasilnya bertukar sendiri lewat Bluetooth. Tiap Penerima menambah satu titik data.
5. **Ulangi.** Ambil data di 4–6 jarak berbeda (disarankan 1, 2, 3, 4, 5 m), masing-masing 3 kali. Layar *Rencana pengambilan data* menandai mana yang sudah cukup; ulangan bisa jalan otomatis setelah Mulai ditekan.
6. **Lihat hasil.** Buka layar Hasil: baca kecepatan bunyi, ralat, R², dan bedanya dengan teori. Kalau ada titik yang aneh, hapus lalu ukur ulang jarak itu.
7. **Simpan.** Bagikan CSV sebagai bahan laporan.

---

## Analisis data

Layar Hasil membuat **garis lurus paling cocok** (regresi linear) `dt = a + b·D` dari semua titik:

| Yang dicari | Rumus | Artinya |
|---|---|---|
| Gradien (kemiringan) | `b` (ms/m) | kemiringan garis |
| Kecepatan bunyi | `v = 2000 / b` (m/s) | karena `dt = 2D/v` |
| Ralat kecepatan | `Δv = v · (Δb / b)` | seberapa tidak pastinya nilaimu |
| Kesesuaian garis | `R²` | makin dekat 1 = makin lurus (uji H1) |
| Koreksi geometri | `−a · v` (cm) | jarak speaker–mikrofon di dalam kedua HP; wajar 0–40 cm |
| Kecepatan terkoreksi tiap titik | `2D / (dt − a)` | untuk uji H2 |
| Selisih dari teori | `|v − v_teori| / v_teori × 100 %` | untuk uji H3 |

**Kenapa pakai gradien, bukan satu titik saja:** speaker dan mikrofon di dalam HP berjarak sekitar 10–15 cm dari permukaan. Jarak tambahan itu masuk ke intersep `a`, bukan ke kemiringan garis. Dalam simulasi, kecepatan yang dihitung dari satu titik di jarak 1 m meleset sekitar 14 %, sedangkan dari kemiringan garis hanya meleset 0,06 %.

---

## Sumber galat dan cara aplikasi menanganinya

Angka di bawah ini berasal dari **uji simulasi** (`RangingTest.kt`) dengan kecepatan bunyi sebenarnya 346,2 m/s.

| Sumber galat | Kalau tidak ditangani | Cara aplikasi menangani | Hasil simulasi |
|---|---|---|---|
| Jam kedua HP sedikit berbeda (±40 ppm) | galat ≈ jeda × selisih ppm; 2,02 % pada jeda 3 detik | jeda antar-chirp dipersingkat jadi 0,35 detik | 0,25 % |
| Jarak speaker–mikrofon di dalam HP (≈ 12 cm per HP) | kecepatan dari satu titik meleset +14 % di jarak 1 m | dihitung dari kemiringan garis; intersep jadi "koreksi geometri" | v = 346,0 m/s |
| Pantulan lebih kuat dari bunyi langsung | waktu tiba jadi terlambat | pakai deteksi tepi depan | v = 346,2 m/s |
| Jam dan keterlambatan tiap HP beda | tidak bisa diukur langsung | pakai ukur dua arah (BeepBeep) | dihapus |

Galat yang **tidak bisa** dibereskan aplikasi dan tergantung caramu mengukur:

- ketelitian saat mengukur jarak `D` (sumber galat terbesar di lapangan)
- suara bising ruangan (kipas, AC, obrolan)
- HP bergerak saat merekam
- suhu yang diisi tidak sesuai (hanya memengaruhi pembanding teori)
- kelembapan udara (menaikkan kecepatan sampai ≈ 0,3 %, tidak diperhitungkan)

---

## Tutor Kak Gelo

Kak Gelo adalah asisten belajar yang **jalan sepenuhnya offline** — tanpa API, tanpa internet, dan tanpa AI generatif.

- **Avatar bergerak:** dari `gelo-avatar.html` (SVG dan JavaScript murni), ditampilkan lewat WebView. Wajah dan geraknya menyesuaikan jawaban: melambai saat menyapa, berpikir saat tidak paham, menunjuk saat ada tombol solusi, kaget pada topik masalah, dan bersorak kalau hasil bagus.
- **Suara:** memakai Text-to-Speech bawaan Android. Kalau suara bahasa Indonesia belum terpasang, Kak Gelo tetap bergerak tanpa suara. Kak Gelo **otomatis diam saat pengukuran** agar tidak mengganggu mikrofon.
- **Gerakan:** selain melambai, menunjuk, dan bersorak, Kak Gelo bisa berpikir (tangan di dagu), mengacungkan jempol, bertepuk tangan, menunjuk ke atas, mengangkat bahu, melompat, mengangguk, menggeleng, dan masuk dari samping.
- **Mencari jawaban:** mencocokkan kemiripan teks (TF-IDF kata dan trigram huruf) atas 47 topik, mengenali bahasa gaul dan salah ketik. Pertanyaan di luar topik ditolak dengan sopan.
- **Gampang dijelajahi:** daftar topik per kategori, saran saat mengetik, tombol cepat, dan topik terkait.
- **Berujung solusi:** jawabannya membawa tombol aksi (buka layar Siapkan/Ukur/Hasil, Pengaturan Bluetooth, izin aplikasi, panel volume, Bagikan CSV, Jadi HP 1/HP 2).
- **Paham situasi:** "Pandu aku" melihat kondisi aplikasi (Bluetooth, peran, jumlah data). "Periksa hasil saya" menilai R², sebaran jarak, koreksi geometri, dan selisih teori.
- **Bantuan cepat** berupa pop-up di layar Siapkan, Ukur, dan Hasil.

Hasil uji pencocokan: set uji terpisah (pertanyaan yang tidak dipakai untuk melatih) mendapat **80 %** pada percobaan pertama. Setelah basis pengetahuan ditambah, angkanya 29/30, tapi set itu sudah ikut dipakai melatih sehingga bukan lagi ukuran yang netral.

### Modul belajar (menu Materi)

Modul **Gelombang Bunyi** mengikuti materi Fisika SMA kelas XI (KD 3.10 Kurikulum 2013 / Kurikulum Merdeka fase F), lalu ditutup dua bab praktikum SonaLab. Isinya 7 tujuan belajar dan 9 bab:

| Bab | Isi | Rumus utama |
|---|---|---|
| 1. Hakikat Gelombang Bunyi | gelombang mekanik longitudinal, rapatan–regangan (ilustrasi bergerak), tinggi nada / kuat bunyi / timbre, infrasonik–audiosonik–ultrasonik | v = λf, T = 1/f |
| 2. Cepat Rambat Bunyi | pengaruh medium dan suhu, hal yang tidak berpengaruh | v = s/t, v = √(E/ρ), v = √(B/ρ), v = √(γRT/M), v ≈ 331 + 0,6T |
| 3. Sifat-sifat Bunyi | pemantulan (gema, gaung), pembiasan, difraksi, interferensi, pelayangan | d = vt/2, Δs = nλ, Δs = (n + ½)λ, f_L = \|f₁ − f₂\| |
| 4. Dawai dan Pipa Organa | nada dasar dan nada atas, resonansi, tabung resonansi | v = √(F/μ), f_n = (n+1)v/2L, f_n = (2n+1)v/4L |
| 5. Intensitas dan Taraf Intensitas | desibel, banyak sumber, pengaruh jarak | I = P/4πr², TI = 10 log(I/I₀), TI_n = TI₁ + 10 log n, TI₂ = TI₁ − 20 log(r₂/r₁) |
| 6. Efek Doppler | sirene ambulans, aturan tanda | f_p = (v + v_p)/(v − v_s) · f_s |
| 7. Penerapan | sonar, USG, ekolokasi, sensor parkir, uji retak logam, batas HP | d = vt/2 |
| 8. Praktikum: Pengirim dan Penerima | metode dua arah, tips mengambil data | Δt_A + Δt_B = 2D/v |
| 9. Praktikum: Analisis Data | regresi, ralat, R², galat, hipotesis H1–H5, variabel | v = 2000/b, Δv = v·Δb/b |

- Penjelasannya pakai bahasa sehari-hari dan contoh dekat siswa (petir dan guntur, sirene ambulans, gitar, seruling, studio musik).
- **Kartu rumus** dengan keterangan tiap simbol, plus **Kumpulan rumus** yang menggabungkan 32 persamaan dari semua bab dalam satu halaman.
- **Contoh soal** dengan pembahasan langkah demi langkah yang bisa dibuka (17 contoh).
- **Latihan soal** pilihan ganda di tiap bab (25 soal) yang langsung diwarnai benar/salah, dengan pembahasan dan reaksi Kak Gelo.
- **Kuis akhir 15 soal** yang mencakup semua bab, dengan skor terbaik tersimpan.
- Angka di contoh, latihan, dan kuis dihitung dengan rumus yang sama seperti di aplikasi, dan kuncinya diperiksa ulang oleh tes otomatis (`MateriTest`).

Menu bawah mengikuti alur belajar: **Materi → Praktikum → Hasil → Laporan**. Kak Gelo bisa dipanggil dari layar mana pun lewat tombol oranye melayang.
### Pengukur desibel (Materi → Alat)

- Meter setengah lingkaran 0–120 dB yang bergerak langsung dari mikrofon (per 100 ms, RMS → dBFS → perkiraan dB SPL). Warnanya hijau di bawah 70 dB, oranye untuk 70–85 dB, dan merah di atas 85 dB. Ada penanda nilai maksimum, serta angka min, rata-rata, dan maks.
- Rumus **β = 10 log(I/I₀)** disertai intensitas saat itu dalam W/m², dan tabel pembanding (bisikan, percakapan, lalu lintas, ambang nyeri) yang menyorot baris terdekat.
- **Uji kenyaringan chirp**: bunyikan chirp 30/60/90% dan lihat lonjakannya di meter. Kenyaringan chirp juga ditulis dalam dB (−10,5 / −4,4 / −0,9 dB dari skala penuh), termasuk di pilihan Variasi bunyi.
- **Kalibrasi**: mikrofon HP tidak dikalibrasi pabrik, jadi angka dB-nya **perkiraan** (koreksi bawaan +105 dB terhadap dBFS). Kalau punya sound level meter, koreksinya bisa digeser ±1 dB sampai angkanya cocok.
- Mikrofon hanya menyala di layar ini dan otomatis berhenti saat pindah layar atau keluar dari aplikasi.

Taraf intensitas dibahas lengkap di Materi Bab 5, dengan tombol langsung ke alat ini.

### Suara Kak Gelo

Suara Kak Gelo **sudah ditetapkan** dan tidak bisa diubah: suara bahasa Indonesia ke-6 yang terpasang di HP (urut nama), dengan nada dan kecepatan normal. Ini sama dengan "Suara 6" di versi 1.6–1.7. Kalau HP tidak punya suara ke-6, Kak Gelo memakai suara bahasa Indonesia bawaan HP. Kamu hanya bisa menyalakan atau mematikan suara (tombol *Suara nyala/mati* di layar Kak Gelo).

Supaya tidak monoton, cara bicaranya diatur otomatis tanpa mengganti suara:
- **Per kalimat, dengan jeda alami.** Jeda lebih panjang antar-paragraf, dan mulut avatar ikut diam saat jeda.
- **Nada bicara menyesuaikan jenis kalimat.** Pertanyaan sedikit naik, seruan lebih ceria, kalimat pembuka lebih hangat, dan kalimat yang berisi angka atau rumus dibaca sedikit lebih pelan. Ada juga variasi nada halus antarkalimat.
- **Simbol dibaca seperti guru.** Misalnya "m/s" menjadi "meter per sekon", "Δt" menjadi "delta t", "°C" menjadi "derajat Celsius", lalu "×", "±", "≈", "λ", "dB", "Hz", dan seterusnya. Logikanya ada di `Intonasi.kt` dan diuji di `IntonasiTest`.
### Praktikum per peran

Di tab **Praktikum**, tiap HP memilih peran, lalu masuk ke halaman sendiri yang berisi langkah bernomor. Langkah yang sudah beres otomatis dicentang hijau, dan langkah berikutnya terbuka sendiri.

| Pengirim (HP utama, satu) | Penerima (HP pasangan, 1–3) |
|---|---|
| ① Bluetooth & izin: tombol Nyalakan dan Beri izin | ① Bluetooth & izin |
| ② Pasangkan HP: nama HP ini ditampilkan, panduan pairing 3 langkah, tombol *Buat HP ini terlihat* | ② Pasangkan HP |
| ③ Tunggu Penerima: mulai menunggu otomatis, daftar Penerima yang tersambung | ③ Sambungkan ke Pengirim: ketuk nama HP Pengirim dari daftar (HP di atas, earbuds dan sejenisnya diredupkan) |
| ④ Suhu & jarak: tombol − / + (0,5 m per ketuk), satu kolom jarak per Penerima | ④ Siap diukur: petunjuk posisi HP, status pengukuran, dan hasil yang ikut tersimpan |
| ⑤ Ukur: **rencana pengambilan data**, tombol Mulai dengan **ulangan otomatis**, checklist sebelum mengukur, alur tahap pengirim → penerima, variasi bunyi (tidak wajib) | |

Nama peran menunjukkan HP mana yang mulai dan mengatur. Saat mengukur, kedua HP tetap bergantian mengirim dan menerima bunyi (lihat Materi bab 8).

### Mengambil dan mengolah data

- **Rencana pengambilan data**: lima jarak target (1–5 m) tampil sebagai kotak dengan hitungan ulangan, misalnya "2/3", lalu berubah hijau ✓ kalau lengkap. Ketuk sebuah jarak untuk langsung memakainya. Jarak berikutnya yang perlu diambil ditandai.
- **Ulangan otomatis 1× / 3× / 5× per jarak**: sekali tekan Mulai, SonaLab mengukur beberapa kali berturut-turut di jarak yang sama dengan jeda 3 detik. Ketuk ■ untuk berhenti.
- **Kualitas sinyal** tiap titik (kuat / cukup / lemah), diambil dari perbandingan bunyi terhadap suara bising di kedua arah. Kalau lemah, muncul saran menaikkan kenyaringan atau mengarahkan speaker.
- **Suhu dicatat tiap titik**, lalu ikut masuk ke tabel, CSV, dan laporan.
- **Checklist sebelum Mulai**: jarak speaker ke speaker, posisi HP, volume, pantulan, dan kondisi hening.
- **Layar Hasil**:
  - *Ringkasan per jarak* menampilkan banyak ulangan, Δt rata-rata ± simpangan baku, dan kecepatan terkoreksi, plus catatan kalau ulangannya kurang konsisten.
  - **Titik yang menyimpang** dari garis lurus ditandai oranye. Caranya memakai median dan MAD, jadi tidak mudah tertipu satu titik yang salah.
  - Ketuk titik untuk **membetulkan jarak yang salah ketik** atau menghapusnya. Penghapusan bisa **dibatalkan**.
  - Tombol *Kosongkan* kini bertanya dulu dan menawarkan *Bagikan CSV dulu*.
- Laporan otomatis menambahkan tabel *rata-rata tiap jarak* kalau ada ulangan.
### Tur terpandu

Saat aplikasi pertama dibuka, setelah tiga slide sambutan, Kak Gelo mengajakmu berkeliling dalam 10 langkah: menu Materi, peran Pengirim dan Penerima, langkah bernomor, hasil dan grafik, laporan, dan cara bertanya. Langkah teknis di dalam praktikum (Bluetooth, jarak, Mulai) dipandu langsung oleh halaman tiap peran. Layarnya diredupkan, bagian yang dijelaskan disorot dengan cincin oranye, dan Kak Gelo memperagakan gerakan yang sesuai sambil membacakan penjelasannya. Tur bisa dilewati, diulang dari layar Kak Gelo, atau dipanggil dengan mengetik "ulangi tur".

### Menyusun laporan praktikum

Menu **Laporan** membimbingmu menulis laporan bagian demi bagian: identitas, judul, tujuan, dasar teori, alat dan bahan, langkah kerja, data, analisis, pembahasan, kesimpulan, dan daftar pustaka.

- Tiap bagian punya panduan menulis, dan Kak Gelo membacakan petunjuk singkat saat bagian dibuka.
- **Data dan analisis terisi otomatis** dari pengukuran: tabel data, regresi, v ± Δv, perbandingan teori, dan koreksi geometri.
- Tombol bantu isi: judul, tujuan, alat, langkah, dan pustaka bawaan; kerangka dasar teori; serta kerangka pembahasan dan kesimpulan yang sudah berisi angka hasil ukur, dengan bagian titik-titik yang harus diisi sendiri.
- Tombol **Periksa** memberi saran, misalnya "Kesimpulan belum menyebut nilai v hasil ukurmu" atau "Bahas kelinearan grafik (nilai R²)". Status tiap bagian (belum diisi, perlu dilengkapi, lengkap) dan kemajuan keseluruhan tampil di atas.
- **Pratinjau** bergaya kertas. Laporan bisa **disalin** (Markdown dan HTML sekaligus, jadi saat ditempel di Word atau Google Docs judul dan tabelnya ikut terformat), dibagikan, atau disimpan sebagai file `.md`.
- Semua isian tersimpan otomatis di HP dan bekerja offline.

**Ekspor Word dengan AI (premium, Rp5.000 per laporan)** sedang disiapkan: AI di server merapikan bahasa laporan dari data dan tulisanmu menjadi file `.docx`, dengan pembayaran QRIS otomatis. Kunci API disimpan di server, tidak di dalam APK.

**Menambah topik:** lihat petunjuk di bagian atas [`KnowledgeBase.kt`](sonalab-android/app/src/main/java/id/sonalab/KnowledgeBase.kt). Cukup 2–4 variasi pertanyaan, satu jawaban, dan satu baris keterangan (kategori, judul, tombol aksi, topik terkait).

---

## Memasang dan membangun aplikasi

### Memasang di HP

1. Unduh APK terbaru dari halaman [**Releases**](https://github.com/raffsyahputra3-sys/sonalab/releases/latest) ke kedua HP (atau salin lewat kabel, WhatsApp, Drive).
2. Buka file tersebut dan izinkan "pasang dari sumber tidak dikenal".
3. Berikan izin **Mikrofon** dan **Perangkat di sekitar (Bluetooth)** saat diminta.

APK berukuran sekitar 0,7 MB.

### Pembaruan otomatis

Saat dibuka dan ada internet (paling sering dua kali sehari), aplikasi memeriksa rilis terbaru di GitHub Releases. Kalau ada versi lebih baru, muncul tawaran **Perbarui**; APK diunduh di dalam aplikasi dan kamu cukup mengetuk **Pasang**. Pemeriksaan juga bisa dilakukan manual lewat tulisan *Versi … · Periksa pembaruan* di bawah layar Siapkan. Data pengukuran tetap tersimpan. Pengukuran sendiri tidak memakai internet.

Android tidak mengizinkan aplikasi di luar Play Store memasang dirinya diam-diam, jadi satu ketukan **Pasang** darimu tetap diperlukan.

### Merilis versi baru (untuk pengembang)

1. Naikkan `versionCode` (+1) dan `versionName` (mis. `1.1`) di `sonalab-android/app/build.gradle.kts`.
2. `gradle assembleRelease` (butuh `keystore.properties` dan kunci rilis, yang **tidak** ada di repo).
3. Buat rilis GitHub dengan tag `v` + versionName (mis. `v1.1`) dan lampirkan APK-nya. Isi catatan rilis akan tampil di dialog pembaruan.

Semua versi harus ditandatangani **kunci rilis yang sama**; tanpa kunci itu, versi baru tidak bisa menimpa versi yang sudah terpasang.

### Membangun dari kode sumber

Dibutuhkan JDK 17, Gradle 8.7, dan Android SDK (platform 34, build-tools 34.0.0).

```bash
cd sonalab-android
# local.properties berisi: sdk.dir=<lokasi Android SDK>
gradle assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
gradle assembleRelease        # APK rilis bertanda tangan (butuh keystore.properties)
gradle testDebugUnitTest      # uji simulasi pengukuran + uji tutor
```

---

## Struktur proyek

```
SONA LAB/
├── README.md                  dokumen ini
├── gelo-avatar.html           avatar Kak Gelo (sumber asli + panel demo)
├── docs/screenshots/          gambar pratinjau tampilan untuk README
├── PRD.md, DESIGN.md,         dokumen perencanaan awal (versi web, satu HP + tabung)
│   ROADMAP-MVP.md, KETERBARUAN-AI.md
├── sonalab-android/           APLIKASI UTAMA (Android, Kotlin)
│   └── app/src/
│       ├── main/java/id/sonalab/
│       │   ├── MainActivity.kt    layar Siapkan, Ukur, Hasil, Tutor + Bluetooth + audio
│       │   ├── Ranging.kt         chirp, FFT, korelasi, deteksi waktu tiba, regresi
│       │   ├── Bt.kt              tautan Bluetooth Classic (RFCOMM)
│       │   ├── GrafikView.kt      grafik dt terhadap D + garis regresi
│       │   ├── AlurPraktikum.kt   langkah bernomor per peran (Pengirim/Penerima), saran jarak
│       │   ├── Desibel.kt         RMS -> dBFS -> perkiraan dB SPL, taraf intensitas, rujukan
│       │   ├── MeterView.kt       meter desibel setengah lingkaran
│       │   ├── Gaya.kt            dialog & bilah progres bertema SonaLab
│       │   ├── Materi.kt          modul gelombang bunyi SMA: 9 bab, rumus, contoh soal, latihan, kuis
│       │   ├── IlustrasiView.kt   ilustrasi bergerak (rapatan-regangan, tahap pengirim-penerima)
│       │   ├── Percobaan.kt       titik data (+ variasi, suhu), protokol Bluetooth, ringkasan per jarak, titik menyimpang, rencana
│       │   ├── Laporan.kt         bagian laporan, panduan, pemeriksa isi, Markdown & HTML
│       │   ├── TurView.kt         lapisan tur terpandu (redup + sorotan)
│       │   ├── Pembaru.kt         cek & pasang pembaruan dari GitHub Releases
│       │   ├── PerangkatView.kt   ilustrasi HP & gelombang (Canvas)
│       │   ├── Tutor.kt           mesin pencocokan & panduan sesuai konteks
│       │   └── KnowledgeBase.kt   41 topik tanya-jawab + kategori + aksi
│       ├── main/assets/gelo.html  avatar versi aplikasi (tanpa panel demo)
│       └── test/java/id/sonalab/
│           ├── MultiHpTest.kt     simulasi 4 HP + 36 kombinasi variasi bunyi, protokol, penyimpanan
│           ├── MateriTest.kt      struktur modul, kunci latihan & kuis diperiksa ulang dengan rumus
│           ├── DataPraktikumTest.kt  ringkasan per jarak, titik menyimpang, rencana, suhu, protokol
│           ├── AlurPraktikumTest.kt  urutan langkah per peran, input jarak, saran jarak
│           ├── DesibelTest.kt     sinus skala penuh = −3 dBFS, kenyaringan chirp, β ↔ I
│           ├── LaporanTest.kt     hitungan, pemeriksa, penyusun Markdown/HTML laporan
│           ├── RangingTest.kt     simulasi galat (drift jam, offset, pantulan)
│           └── TutorTest.kt       akurasi pencocokan, penolakan di luar topik
└── sonalab/                   versi web (PWA) terdahulu: satu HP + tabung resonansi
```

### Riwayat arah proyek

Rencana awalnya (PRD) adalah aplikasi web satu HP untuk percobaan **resonansi tabung**. Proyek lalu beralih ke **aplikasi Android dua HP**, supaya percobaan bisa dilakukan tanpa alat apa pun selain HP dan kedua HP bisa tersambung lewat Bluetooth. Versi web tetap ada di folder `sonalab/` sebagai referensi.

---

## Status validasi

| Aspek | Status |
|---|---|
| Kompilasi APK | ✅ berhasil |
| Algoritme pengukuran (simulasi: jam berbeda, drift, offset, pantulan, derau) | ✅ galat < 1 % |
| 4 HP sekaligus + 36 kombinasi frekuensi × kenyaringan × durasi (simulasi) | ✅ v = 345,7–345,8 m/s (nilai benar simulasi 346,2), galat ≈ 0,15 % |
| Bluetooth banyak HP (1 pusat + 3 pemancar) | ⏳ belum diuji di HP |
| Tutor: pencocokan, penolakan di luar topik, panduan sesuai kondisi | ✅ lulus uji otomatis |
| **Uji di HP sungguhan** | ⏳ **belum dilakukan** |
| Akurasi nyata terhadap teori | ⏳ belum ada data |

Yang perlu diuji di lapangan:

- deteksi chirp di berbagai merek HP (pemrosesan audio bawaan Android berbeda-beda)
- jarak maksimum yang masih terdeteksi
- kestabilan Bluetooth selama pengukuran
- tampilan avatar dan suara TTS di berbagai HP

Rekomendasi rencana uji: minimal 3 pasang HP berbeda merek, 5 jarak (1–5 m), masing-masing diulang 3 kali, di dua lokasi (ruang tertutup dan terbuka), dengan suhu dicatat.

---

## Privasi dan keselamatan

- **Pengukuran offline penuh:** tidak ada server atau akun. Internet hanya dipakai untuk memeriksa dan mengunduh pembaruan dari GitHub (tanpa data pribadi yang dikirim).
- **Rekaman tidak disimpan:** audio hanya dianalisis di memori lalu dibuang. Satu-satunya data yang dikirim lewat Bluetooth adalah angka selisih waktu ke HP pasangan.
- **Data percobaan** (jarak, dt, suhu) tersimpan lokal di HP dan bisa dibagikan sebagai CSV kalau kamu mau.
- **Keselamatan pendengaran:** chirp hanya 30 milidetik dengan amplitudo dibatasi. Tetap jangan dekatkan speaker ke telinga.

---

## Pengembangan selanjutnya

- Uji lapangan dan kalibrasi berdasarkan data nyata
- Pengulangan otomatis tiap jarak (3×) dengan median, agar titik menyimpang berkurang
- Riwayat beberapa sesi untuk menguji H4 (pengaruh suhu) langsung di aplikasi
- Alur POE lengkap (Prediksi, Jelaskan) seperti versi web
- Ikon aplikasi dan APK rilis bertanda tangan
- Mode kelas untuk guru (sesuai PRD Fase 2)
