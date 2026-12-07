# SonaLab: Mengukur Kecepatan Bunyi dengan Dua HP

SonaLab adalah aplikasi Android untuk praktikum fisika gelombang bunyi. Dua HP saling memancarkan dan menangkap bunyi pendek, lalu aplikasi menghitung **kecepatan bunyi di udara** dari waktu tempuh dan jarak antar-HP. Tidak perlu tabung resonansi, function generator, osiloskop, laptop, atau internet.

Aplikasi ini juga memandu siswa lewat alur ilmiah (siapkan, ukur, analisis, bandingkan dengan teori) dan menyediakan tutor offline bernama **Kak Gelo** yang menjawab pertanyaan dan menunjukkan langkah berikutnya.

> **Status:** prototipe. Aplikasi sudah dibangun dan diuji secara simulasi, tetapi **belum diuji di HP sungguhan**. Lihat [Status validasi](#status-validasi).

**[⬇ Unduh APK terbaru](https://github.com/raffsyahputra3-sys/sonalab/releases/latest)** · Android 8.0 ke atas · sekitar 0,7 MB

---

## Tampilan

**Praktikum: pilih peran, lalu ikuti langkah bernomor**

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/2-pilih-peran.png" width="180" alt="Pilih peran"><br><sub><b>Pilih peran</b><br>Pengirim atau Penerima</sub></td>
    <td align="center"><img src="docs/screenshots/3-pengirim.png" width="180" alt="Langkah Pengirim"><br><sub><b>Pengirim</b><br>langkah tercentang, suhu & jarak dengan − / +</sub></td>
    <td align="center"><img src="docs/screenshots/3b-penerima.png" width="180" alt="Langkah Penerima"><br><sub><b>Penerima</b><br>ketuk nama HP Pengirim untuk menyambung</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/4-hasil.png" width="180" alt="Layar Hasil"><br><sub><b>Hasil</b><br>v dari gradien, R², grafik regresi</sub></td>
    <td align="center"><img src="docs/screenshots/5-kak-gelo.png" width="180" alt="Layar Kak Gelo"><br><sub><b>Kak Gelo</b><br>tutor offline dengan avatar</sub></td>
    <td align="center"><img src="docs/screenshots/1-sambutan.png" width="180" alt="Layar sambutan"><br><sub><b>Sambutan</b><br>saat pertama dibuka</sub></td>
  </tr>
</table>

**Modul pembelajaran (menu Materi)**

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/6-materi.png" width="180" alt="Layar Materi"><br><sub><b>Materi</b><br>modul, kemajuan, tujuan, daftar bab</sub></td>
    <td align="center"><img src="docs/screenshots/8-bab-gelombang.png" width="180" alt="Bab Gelombang Bunyi"><br><sub><b>Bab 1</b><br>ilustrasi rapatan–regangan, kartu persamaan</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/7-bab-metode.png" width="180" alt="Bab Pengirim dan Penerima"><br><sub><b>Bab 3</b><br>diagram pengirim–penerima bergantian</sub></td>
    <td align="center"><img src="docs/screenshots/9-kuis.png" width="180" alt="Kuis"><br><sub><b>Kuis</b><br>umpan balik langsung + pembahasan</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/10-desibel.png" width="180" alt="Pengukur desibel"><br><sub><b>Pengukur desibel</b><br>dB langsung dari mikrofon, min/rata-rata/maks</sub></td>
    <td></td>
  </tr>
</table>

> Gambar di atas adalah **pratinjau tampilan** yang dirender dari desain aplikasi (warna, ukuran, dan teks sama dengan kode), bukan tangkapan layar dari HP. Angka di layar Ukur dan Hasil adalah **contoh**, bukan hasil pengukuran. Di HP, ukuran huruf mengikuti setelan perangkat sehingga tata letak bisa sedikit berbeda.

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

- Praktikum kecepatan bunyi biasanya butuh alat yang mahal dan terbatas jumlahnya (tabung resonansi, function generator, osiloskop).
- Aplikasi pengukur yang ada kuat di sensor, tetapi tidak memandu siswa melakukan prosedur ilmiah: merumuskan hipotesis, mengolah data dengan regresi, menghitung ralat, dan menafsirkan selisih dengan teori.
- Hampir setiap siswa punya HP. Dua HP sudah cukup menjadi pemancar dan penerima bunyi.

---

## Hipotesis yang diuji

Percobaan ini dirancang untuk menguji hipotesis berikut. Aplikasi menyediakan data dan analisisnya. Apakah hipotesis diterima atau ditolak bergantung pada data yang diperoleh siswa.

### H1: Waktu tempuh bunyi berbanding lurus dengan jarak

> Bunyi merambat dengan kecepatan tetap, sehingga waktu tempuh bolak-balik `dt` bertambah secara linear terhadap jarak `D`:
>
> `dt = 2D / v + c`  (c = konstanta kecil akibat letak speaker/mic di dalam HP)

- **H0:** `dt` tidak berhubungan linear dengan `D`.
- **Bukti yang dicari:** titik-titik pada grafik `dt` terhadap `D` membentuk garis lurus. Koefisien determinasi **R² ≥ 0,99** dan tidak ada pola sistematis pada simpangan titik.

### H2: Kecepatan bunyi tidak bergantung pada jarak

> Kecepatan bunyi adalah sifat medium (udara), bukan sifat jarak tempuh.

- **H0:** nilai v per titik berubah sistematis seiring jarak.
- **Bukti yang dicari:** nilai *v terkoreksi* tiap titik (layar Hasil) tersebar acak di sekitar satu nilai, tanpa tren naik atau turun terhadap jarak.

### H3: Kecepatan bunyi hasil ukur sesuai teori

> Kecepatan bunyi di udara kering bergantung pada suhu:
>
> `v_teori = 331,3 · √(1 + T / 273,15)` m/s, dengan T dalam °C

- **H0:** `v_ukur` berbeda nyata dari `v_teori`.
- **Bukti yang dicari:** selisih `|v_ukur − v_teori|` berada dalam ralat pengukuran (≈ 2·Δv). Untuk percobaan sekolah, selisih **≤ 3 %** dianggap sesuai.
- Aplikasi **tidak pernah menyesuaikan hasil agar mendekati teori**. Teori hanya dipakai sebagai pembanding, dan v dihitung murni dari data.

### H4 (lanjutan, opsional): Kecepatan bunyi naik seiring suhu

> Kecepatan bunyi naik sekitar 0,6 m/s untuk setiap kenaikan suhu 1 °C.

- **Cara menguji:** ulangi seluruh percobaan pada suhu berbeda (misalnya pagi di ruang ber-AC dan siang di luar ruangan), lalu bandingkan v dari tiap sesi.
- Aplikasi saat ini menyimpan satu sesi data. Perbandingan antar-sesi dilakukan manual lewat ekspor CSV.

### H5 (lanjutan, opsional): Kecepatan bunyi tidak bergantung pada frekuensi, kenyaringan, dan durasi bunyi

> Di udara, bunyi 1–3 kHz, 2–6 kHz, 4–8 kHz, dan 8–12 kHz merambat dengan kecepatan yang sama. Bunyi yang lebih keras atau lebih panjang juga tidak merambat lebih cepat.

- **Cara menguji:** di kartu *Variasi bunyi* (layar Ukur, HP 1), ubah **satu** hal saja, lalu ukur satu seri di beberapa jarak. Ulangi untuk pilihan lain.
- **Analisis:** layar Hasil menghitung v dengan regresi terpisah untuk tiap kelompok (*Perbandingan variasi*). Hipotesis diterima bila nilai v antar-kelompok sama dalam batas ralatnya.
- **Catatan:** speaker HP lemah di frekuensi rendah, dan sebagian HP menyaring frekuensi tinggi. Kalau satu pilihan sering "tidak terdeteksi", itu keterbatasan perangkat, bukan sifat bunyi.

### Hipotesis rekayasa (teknis)

> Dua HP dengan jam yang tidak disinkronkan tetap dapat mengukur waktu tempuh bunyi dengan galat < 1 %, karena selisih jam dan latensi speaker/mic saling meniadakan.

Hipotesis ini **sudah diuji secara simulasi** (lihat [Status validasi](#status-validasi)) dan perlu dikonfirmasi di HP sungguhan.

---

## Prinsip fisika dan metode

### Mengapa dua HP tidak perlu jam yang sama

Kedua HP tidak berbagi jam, sehingga waktu tempuh tidak bisa diukur sebagai "waktu tiba dikurangi waktu kirim". SonaLab memakai teknik pengukuran dua arah (dikenal sebagai prinsip *BeepBeep*):

1. HP A memancarkan chirp. Kira-kira 0,35 detik kemudian HP B memancarkan chirp juga.
2. **Kedua HP merekam kedua chirp**, masing-masing dengan jamnya sendiri.
3. Tiap HP mengukur **selang bertanda** antara chirp HP lain dan chirp miliknya:

   ```
   selang A = (tB + D/v) − tA = T + D/v
   selang B = (tA + D/v) − tB = D/v − T
   ```

   dengan `T` = jeda pancaran kedua HP (tidak diketahui dan berubah tiap percobaan).

4. Jumlah kedua selang:

   ```
   dt = selang A + selang B = 2D / v
   ```

Dengan kata lain, **ada pengirim dan penerima, tetapi perannya bergantian**. Pada tahap 1, HP A mengirim dan HP B menerima. Pada tahap 2, HP B mengirim dan HP A menerima. Prinsip pengirim sekaligus penerima (*transceiver*) ini juga dipakai pada sonar dan radar. Layar Ukur menampilkan tahap-tahap ini dan menyorot tahap yang sedang berjalan.

`T`, selisih jam, dan latensi speaker/mic **saling meniadakan**. Bluetooth hanya dipakai untuk memulai pengukuran bersamaan dan bertukar angka selang, bukan untuk mengukur waktu.

### Lebih dari satu HP pemancar

HP 1 menjadi **pusat** dan bisa disambungi sampai **tiga HP pemancar** (HP 2, HP 3, HP 4) sekaligus. Semua HP berbunyi bergiliran di slot waktunya sendiri: 1,5 s + 0,35 s × nomor slot sejak rekaman dimulai.

- Di rekaman tiap HP, bunyi miliknya sendiri adalah yang paling kuat. Bunyi HP lain dicari di jendela waktu slotnya (±0,15 s), sehingga tiap bunyi dikenali asalnya.
- Untuk tiap pasangan HP 1 dan HP k berlaku rumus dua arah yang sama: `dt = selang HP 1(k) + selang HP k(1) = 2 D_k / v`.
- Bila tiap HP pemancar diletakkan di jarak berbeda, **satu kali Mulai menghasilkan sampai tiga titik data**.
- Syaratnya, selisih waktu mulai rekam antar-HP (latensi Bluetooth) di bawah sekitar 0,12 s. Semua HP juga harus memakai versi SonaLab yang sama.

### Mendeteksi saat tiba bunyi

- Bunyi yang dipancarkan berupa **chirp**: nada pendek yang menyapu frekuensi. Bawaannya 30 milidetik, dari 2 kHz ke 6 kHz, dengan kenyaringan 60%.
- Frekuensi (1–3, 2–6, 4–8, atau 8–12 kHz), kenyaringan (30, 60, atau 90%), dan durasi (15, 30, atau 60 ms) bisa divariasikan di HP 1. Pilihan itu dikirim ke semua HP, dan template pendeteksi ikut disesuaikan.
- Rekaman (48 000 sampel per detik) dikorelasikan dengan template chirp memakai **FFT** (*matched filter*). Puncak selubung korelasi menandai saat tiba bunyi.
- Interpolasi parabola memberi ketelitian di bawah satu sampel (lebih halus dari 21 mikrodetik).
- Bila pantulan dinding lebih kuat dari bunyi langsung, aplikasi memilih **puncak paling awal yang cukup kuat** (deteksi tepi depan), bukan puncak terbesar.

---

## Alat dan prosedur percobaan

### Alat

- 2 sampai 4 HP Android (8.0 ke atas) dengan SonaLab versi yang sama
- Meteran atau penggaris panjang
- Ruang lapang dan tenang (lapangan, lorong lebar, atau aula)
- Termometer ruangan (disarankan)

### Prosedur

1. **Pilih peran:** buka tab *Praktikum*. Satu HP memilih **Pengirim**, HP lain memilih **Penerima**.
2. **Ikuti langkah bernomor** di tiap HP: nyalakan Bluetooth dan beri izin, lalu pasangkan HP (sekali saja). Setelah itu, Penerima mengetuk nama HP Pengirim.
3. **Atur posisi:** letakkan HP berhadapan pada tinggi yang sama, bagian speaker/mic saling menghadap. Ukur jarak `D` dari speaker ke speaker.
4. **Ukur:** di HP Pengirim, isi suhu dan `D` (tombol − / +), lalu tekan **Mulai**. Semua HP menghitung mundur 3 detik, merekam sekitar 5 detik sambil bergantian berbunyi, lalu bertukar hasil lewat Bluetooth. Satu titik data `(D, dt)` per Penerima tercatat otomatis.
5. **Ulangi** di 4–6 jarak berbeda dengan 3 ulangan tiap jarak. Ikuti *Rencana pengambilan data* (1, 2, 3, 4, 5 m); ulangan berjalan otomatis setelah Mulai ditekan.
6. **Hasil:** baca v, ralat, R², koreksi geometri, dan selisih terhadap teori. Hapus titik yang menyimpang lalu ulangi bila perlu.
7. **Bagikan CSV** untuk laporan.

---

## Analisis data

Layar Hasil melakukan **regresi linear** `dt = a + b·D` atas semua titik:

| Besaran | Rumus | Keterangan |
|---|---|---|
| Gradien | `b` (ms/m) | kemiringan garis |
| Kecepatan bunyi | `v = 2000 / b` (m/s) | karena `dt = 2D/v` |
| Ralat v | `Δv = v · (Δb / b)` | Δb dari regresi |
| Kesesuaian garis | `R²` | mendekati 1 = linear (uji H1) |
| Koreksi geometri | `−a · v` (cm) | jarak speaker–mic di dalam kedua HP; wajar 0–40 cm |
| v terkoreksi per titik | `2D / (dt − a)` | untuk uji H2 |
| Selisih teori | `|v − v_teori| / v_teori × 100 %` | untuk uji H3 |

**Mengapa memakai gradien, bukan satu titik:** speaker dan mic di dalam HP berjarak sekitar 10–15 cm. Offset tetap itu masuk ke intersep `a`, bukan ke gradien. Dalam simulasi, v dari satu titik di jarak 1 m meleset sekitar 14 %, sedangkan v dari gradien hanya meleset 0,06 %.

---

## Sumber galat dan cara aplikasi menanganinya

Hasil di bawah ini diperoleh dari **uji simulasi** (`RangingTest.kt`) dengan kecepatan bunyi sebenarnya 346,2 m/s.

| Sumber galat | Dampak tanpa penanganan | Penanganan di aplikasi | Hasil simulasi |
|---|---|---|---|
| Selisih kecepatan jam kristal kedua HP (±40 ppm) | galat ≈ jeda × selisih ppm; 2,02 % pada jeda 3 detik | jeda antar-chirp dipersingkat jadi 0,35 detik | 0,25 % |
| Jarak speaker–mic di dalam HP (≈ 12 cm per HP) | v satu titik bias +14 % di jarak 1 m | v dari gradien regresi; intersep jadi "koreksi geometri" | v = 346,0 m/s |
| Pantulan lebih kuat dari bunyi langsung | waktu tiba terlambat | deteksi tepi depan | v = 346,2 m/s |
| Jam dan latensi tiap HP berbeda | tidak bisa mengukur langsung | pengukuran dua arah (BeepBeep) | ditiadakan |

Galat yang **tidak** bisa ditangani aplikasi dan bergantung pada cara mengukur:

- ketelitian pengukuran jarak `D` (sumber galat terbesar di lapangan)
- derau ruangan (kipas, AC, percakapan)
- HP bergerak selama merekam
- suhu yang diisi tidak sesuai (hanya memengaruhi pembanding teori)
- kelembapan udara (menaikkan v sampai ≈ 0,3 %, tidak dimodelkan)

---

## Tutor Kak Gelo

Kak Gelo adalah asisten belajar yang **berjalan sepenuhnya offline**, tanpa API, tanpa internet, dan tanpa model AI generatif.

- **Avatar animasi:** dari `gelo-avatar.html` (SVG dan JavaScript murni), ditampilkan lewat WebView. Ekspresi dan pose mengikuti jawaban: melambai saat menyapa, berpikir saat tidak paham, menunjuk saat ada tombol solusi, kaget pada topik masalah, dan bersorak bila hasil bagus.
- **Suara:** memakai Text-to-Speech bawaan Android. Bila suara bahasa Indonesia belum terpasang, Kak Gelo tetap beranimasi tanpa suara. Kak Gelo **otomatis diam selama pengukuran** agar tidak mengganggu mikrofon.
- **Gestur:** selain melambai, menunjuk, menjelaskan, dan bersorak, Kak Gelo bisa berpikir (tangan di dagu), mengacungkan jempol, bertepuk tangan, menunjuk ke atas, mengangkat bahu, melompat, mengangguk, menggeleng, dan berjalan masuk dari samping.
- **Mencari jawaban:** pencocokan kemiripan teks (TF-IDF kata dan trigram huruf) atas 47 topik, mengenali bahasa gaul dan salah ketik. Pertanyaan di luar topik ditolak dengan sopan.
- **Mudah dijelajahi:** menu topik per kategori, saran saat mengetik, tombol cepat, dan topik terkait.
- **Berujung solusi:** jawaban membawa tombol aksi (buka layar Siapkan/Ukur/Hasil, Pengaturan Bluetooth, izin aplikasi, panel volume, Bagikan CSV, Jadi HP 1/HP 2).
- **Paham konteks:** "Pandu aku" membaca kondisi aplikasi (Bluetooth, peran, jumlah data). "Periksa hasil saya" menilai R², sebaran jarak, koreksi geometri, dan selisih teori.
- **Pop-up bantuan cepat** di layar Siapkan, Ukur, dan Hasil.

Hasil uji pencocokan: set uji terpisah (pertanyaan yang tidak dipakai untuk menyetel) mendapat **80 %** pada percobaan pertama. Setelah basis pengetahuan diperkaya, angkanya 29/30, tetapi set itu sudah ikut dipakai menyetel sehingga bukan lagi ukuran independen.

### Modul pembelajaran (menu Materi)

Modul **Gelombang Bunyi** mengikuti cakupan Fisika SMA kelas XI (KD 3.10 Kurikulum 2013 / Kurikulum Merdeka fase F), lalu ditutup dua bab praktikum SonaLab. Isinya 7 tujuan pembelajaran dan 9 bab:

| Bab | Isi | Rumus utama |
|---|---|---|
| 1. Hakikat Gelombang Bunyi | gelombang mekanik longitudinal, rapatan–regangan (ilustrasi bergerak), tinggi nada / kuat bunyi / timbre, infrasonik–audiosonik–ultrasonik | v = λf, T = 1/f |
| 2. Cepat Rambat Bunyi | pengaruh medium dan suhu, hal yang tidak berpengaruh | v = s/t, v = √(E/ρ), v = √(B/ρ), v = √(γRT/M), v ≈ 331 + 0,6T |
| 3. Sifat-sifat Bunyi | pemantulan (gema, gaung), pembiasan, difraksi, interferensi, pelayangan | d = vt/2, Δs = nλ, Δs = (n + ½)λ, f_L = \|f₁ − f₂\| |
| 4. Dawai dan Pipa Organa | nada dasar dan nada atas, resonansi, tabung resonansi | v = √(F/μ), f_n = (n+1)v/2L, f_n = (2n+1)v/4L |
| 5. Intensitas dan Taraf Intensitas | desibel, banyak sumber, pengaruh jarak | I = P/4πr², TI = 10 log(I/I₀), TI_n = TI₁ + 10 log n, TI₂ = TI₁ − 20 log(r₂/r₁) |
| 6. Efek Doppler | sirene ambulans, aturan tanda | f_p = (v + v_p)/(v − v_s) · f_s |
| 7. Penerapan | sonar, USG, ekolokasi, sensor parkir, uji retak logam, batas HP | d = vt/2 |
| 8. Praktikum: Pengirim dan Penerima | metode dua arah, tips pengambilan data | Δt_A + Δt_B = 2D/v |
| 9. Praktikum: Analisis Data | regresi, ralat, R², galat, hipotesis H1–H5, variabel | v = 2000/b, Δv = v·Δb/b |

- Penjelasan memakai bahasa sehari-hari dan contoh dekat siswa (petir dan guntur, sirene ambulans, gitar, seruling, studio musik).
- **Kartu rumus** dengan keterangan tiap simbol, plus **Kumpulan rumus** yang mengumpulkan 32 persamaan dari semua bab dalam satu halaman.
- **Contoh soal** dengan pembahasan langkah demi langkah yang bisa dibuka (17 contoh).
- **Latihan soal** pilihan ganda di setiap bab (25 soal) yang langsung diberi warna benar/salah, pembahasan, dan reaksi Kak Gelo.
- **Kuis akhir 15 soal** yang mencakup semua bab, dengan skor terbaik tersimpan.
- Angka di contoh, latihan, dan kuis dihitung dengan rumus yang sama di kode, dan kunci jawabannya diperiksa ulang oleh tes otomatis (`MateriTest`).

Navigasi bawah mengikuti alur belajar: **Materi → Praktikum → Hasil → Laporan**. Kak Gelo bisa dipanggil dari layar mana pun lewat tombol oranye melayang.
### Pengukur desibel (Materi → Alat)

- Meter setengah lingkaran 0–120 dB yang bergerak langsung dari mikrofon (blok 100 ms, RMS → dBFS → perkiraan dB SPL). Warnanya hijau di bawah 70 dB, oranye untuk 70–85 dB, dan merah di atas 85 dB. Ada penanda nilai maksimum, serta angka min, rata-rata, dan maks.
- Rumus **β = 10 log(I/I₀)** disertai intensitas saat ini dalam W/m², dan tabel pembanding (bisikan, percakapan, lalu lintas, ambang nyeri) yang menyorot baris terdekat.
- **Uji kenyaringan chirp**: bunyikan chirp 30/60/90% dan lihat lonjakannya di meter. Kenyaringan chirp juga ditulis dalam dB (−10,5 / −4,4 / −0,9 dB dari skala penuh), termasuk di pilihan Variasi bunyi.
- **Kalibrasi**: mikrofon HP tidak dikalibrasi pabrik, jadi angka dB adalah **perkiraan** (koreksi bawaan +105 dB terhadap dBFS). Bila punya sound level meter, koreksi bisa digeser ±1 dB sampai angkanya cocok.
- Mikrofon hanya menyala di layar ini dan otomatis berhenti saat pindah layar atau app ditinggalkan.

Taraf intensitas dibahas lengkap di Materi Bab 5, dengan tombol langsung ke alat ini.

### Suara Kak Gelo

Suara Kak Gelo **ditetapkan** dan tidak bisa diubah: suara bahasa Indonesia ke-6 yang terpasang di HP (urut nama), dengan nada dan kecepatan normal. Ini sama dengan "Suara 6" di versi 1.6–1.7. Bila HP tidak punya suara ke-6, Kak Gelo memakai suara bahasa Indonesia bawaan HP. Pengguna hanya bisa menyalakan atau mematikan suara (tombol *Suara nyala/mati* di layar Kak Gelo).

Supaya tidak monoton, cara bicaranya diatur otomatis tanpa mengganti suara:
- **Per kalimat, dengan jeda alami.** Jeda lebih panjang antar-paragraf, dan mulut avatar ikut diam saat jeda.
- **Intonasi sesuai jenis kalimat.** Pertanyaan sedikit naik, seruan lebih ceria, kalimat pembuka lebih hangat, dan kalimat yang berisi angka atau rumus dibaca sedikit lebih pelan. Ada juga variasi nada halus antarkalimat.
- **Simbol dibaca seperti guru.** Misalnya "m/s" menjadi "meter per sekon", "Δt" menjadi "delta t", "°C" menjadi "derajat Celsius", lalu "×", "±", "≈", "λ", "dB", "Hz", dan seterusnya. Logikanya ada di `Intonasi.kt` dan diuji di `IntonasiTest`.
### Praktikum per peran

Di tab **Praktikum**, tiap HP memilih peran, lalu masuk ke halaman sendiri yang berisi langkah bernomor. Langkah yang sudah beres otomatis tercentang hijau, dan langkah berikutnya terbuka sendiri.

| Pengirim (HP utama, satu) | Penerima (HP pasangan, 1–3) |
|---|---|
| ① Bluetooth & izin: tombol Nyalakan dan Beri izin | ① Bluetooth & izin |
| ② Pasangkan HP: nama HP ini ditampilkan, panduan pairing 3 langkah, tombol *Buat HP ini terlihat* | ② Pasangkan HP |
| ③ Tunggu Penerima: mulai menunggu otomatis, daftar Penerima yang tersambung | ③ Sambungkan ke Pengirim: ketuk nama HP Pengirim dari daftar (HP di atas, earbuds dan sejenisnya diredupkan) |
| ④ Suhu & jarak: tombol − / + (0,5 m per ketuk), satu kolom jarak per Penerima | ④ Siap diukur: petunjuk posisi HP, status pengukuran, dan hasil yang ikut tersimpan |
| ⑤ Ukur: **rencana pengambilan data**, tombol Mulai dengan **ulangan otomatis**, checklist sebelum mengukur, alur tahap pengirim → penerima, variasi bunyi (opsional) | |

Nama peran menunjukkan HP mana yang memulai dan mengatur. Saat mengukur, kedua HP tetap bergantian mengirim dan menerima bunyi (lihat Materi bab 8).

### Pengambilan dan pengolahan data

- **Rencana pengambilan data**: lima jarak target (1–5 m) ditampilkan sebagai kotak dengan hitungan ulangan, misalnya "2/3", lalu berubah hijau ✓ bila lengkap. Ketuk sebuah jarak untuk langsung memakainya. Jarak berikutnya yang perlu diambil ditandai.
- **Ulangan otomatis 1× / 3× / 5× per jarak**: sekali tekan Mulai, SonaLab mengukur beberapa kali berturut-turut di jarak yang sama dengan jeda 3 detik. Ketuk ■ untuk berhenti.
- **Kualitas sinyal** tiap titik (kuat / cukup / lemah), diambil dari rasio puncak bunyi terhadap derau di kedua arah. Bila lemah, muncul saran untuk menaikkan kenyaringan atau mengarahkan speaker.
- **Suhu dicatat per titik**, lalu ikut ke tabel, CSV, dan laporan.
- **Checklist sebelum Mulai**: jarak speaker ke speaker, posisi HP, volume, pantulan, dan kondisi hening.
- **Layar Hasil**:
  - *Ringkasan per jarak* menampilkan banyak ulangan, Δt rata-rata ± simpangan baku, dan v terkoreksi, beserta catatan bila ulangan kurang konsisten.
  - **Titik yang menyimpang** dari garis regresi ditandai oranye. Deteksinya memakai median dan MAD sisa regresi, sehingga tidak mudah terkecoh oleh satu titik salah.
  - Ketuk titik untuk **memperbaiki jarak yang salah ketik** atau menghapusnya. Penghapusan bisa **dibatalkan**.
  - Tombol *Kosongkan* kini meminta konfirmasi dan menawarkan *Bagikan CSV dulu*.
- Laporan otomatis menambahkan tabel *rata-rata tiap jarak* bila ada ulangan.
### Tur terpandu

Saat aplikasi pertama dibuka, setelah tiga slide sambutan, Kak Gelo mengajak pengguna berkeliling dalam 10 langkah: menu Materi, peran Pengirim dan Penerima, langkah bernomor, hasil dan grafik, laporan, dan cara bertanya. Langkah teknis di dalam praktikum (Bluetooth, jarak, Mulai) dipandu langsung oleh halaman tiap peran. Layar diredupkan, bagian yang dijelaskan disorot dengan cincin oranye, dan Kak Gelo memperagakan gestur yang sesuai sambil membacakan penjelasannya. Tur bisa dilewati, diulang dari layar Kak Gelo, atau dipanggil dengan mengetik "ulangi tur".

### Menyusun laporan praktikum

Menu **Laporan** membimbing penulisan laporan bagian demi bagian: identitas, judul, tujuan, dasar teori, alat dan bahan, langkah kerja, data, analisis, pembahasan, kesimpulan, dan daftar pustaka.

- Tiap bagian punya panduan menulis, dan Kak Gelo membacakan petunjuk singkat saat bagian dibuka.
- **Data dan analisis terisi otomatis** dari pengukuran: tabel data, regresi, v ± Δv, perbandingan teori, dan koreksi geometri.
- Tombol bantu isi: judul, tujuan, alat, langkah, dan pustaka bawaan; kerangka dasar teori; serta kerangka pembahasan dan kesimpulan yang sudah berisi angka hasil ukur, dengan bagian titik-titik yang harus diisi sendiri.
- Tombol **Periksa** memberi saran, misalnya "Kesimpulan belum menyebut nilai v hasil ukurmu" atau "Bahas kelinearan grafik (nilai R²)". Status tiap bagian (belum diisi, perlu dilengkapi, lengkap) dan kemajuan keseluruhan tampil di atas.
- **Pratinjau** bergaya kertas. Laporan bisa **disalin** (Markdown dan HTML sekaligus, sehingga saat ditempel di Word atau Google Docs judul dan tabelnya ikut terformat), dibagikan, atau disimpan sebagai file `.md`.
- Semua isian tersimpan otomatis di HP dan bekerja offline.

**Ekspor Word dengan AI (premium, Rp5.000 per laporan)** sedang disiapkan: AI di server merapikan bahasa laporan dari data dan tulisan pengguna menjadi file `.docx`, dengan pembayaran QRIS otomatis. Kunci API disimpan di server, tidak di dalam APK.

**Menambah topik:** lihat petunjuk di bagian atas [`KnowledgeBase.kt`](sonalab-android/app/src/main/java/id/sonalab/KnowledgeBase.kt). Cukup 2–4 variasi pertanyaan, satu jawaban, dan satu baris metadata (kategori, judul, tombol aksi, topik terkait).

---

## Memasang dan membangun aplikasi

### Memasang di HP

1. Unduh APK terbaru dari halaman [**Releases**](https://github.com/raffsyahputra3-sys/sonalab/releases/latest) ke kedua HP (atau salin lewat kabel, WhatsApp, Drive).
2. Buka file tersebut dan izinkan "pasang dari sumber tidak dikenal".
3. Berikan izin **Mikrofon** dan **Perangkat di sekitar (Bluetooth)** saat diminta.

APK berukuran sekitar 0,7 MB.

### Pembaruan otomatis

Saat dibuka dan ada internet (paling sering dua kali sehari), aplikasi memeriksa rilis terbaru di GitHub Releases. Bila ada versi lebih baru, muncul tawaran **Perbarui**; APK diunduh di dalam aplikasi dan pengguna cukup mengetuk **Pasang**. Pemeriksaan juga bisa dilakukan manual lewat tulisan *Versi … · Periksa pembaruan* di bawah layar Siapkan. Data pengukuran tetap tersimpan. Pengukuran sendiri tidak memakai internet.

Android tidak mengizinkan aplikasi di luar Play Store memasang diri secara diam-diam, jadi satu ketukan **Pasang** dari pengguna tetap diperlukan.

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

Rencana awal (PRD) adalah aplikasi web satu HP untuk percobaan **resonansi tabung**. Proyek kemudian beralih ke **aplikasi Android dua HP**, agar percobaan bisa dilakukan tanpa alat apa pun selain HP dan agar kedua HP bisa terhubung lewat Bluetooth. Versi web tetap ada di folder `sonalab/` sebagai referensi.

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

- deteksi chirp pada berbagai merek HP (pemrosesan audio bawaan Android berbeda-beda)
- jarak maksimum yang masih terdeteksi
- kestabilan Bluetooth selama pengukuran
- tampilan avatar dan suara TTS di berbagai HP

Rekomendasi rencana uji: minimal 3 pasang HP berbeda merek, 5 jarak (1–5 m), masing-masing diulang 3 kali, di dua lokasi (ruang tertutup dan terbuka), dengan suhu dicatat.

---

## Privasi dan keselamatan

- **Pengukuran offline penuh:** tidak ada server atau akun. Internet hanya dipakai untuk memeriksa dan mengunduh pembaruan dari GitHub (tanpa data pribadi yang dikirim).
- **Rekaman tidak disimpan:** audio hanya dianalisis di memori lalu dibuang. Satu-satunya data yang dikirim lewat Bluetooth adalah angka selang waktu ke HP pasangan.
- **Data percobaan** (jarak, dt, suhu) tersimpan lokal di HP dan bisa dibagikan sebagai CSV atas kehendak pengguna.
- **Keselamatan pendengaran:** chirp hanya 30 milidetik dengan amplitudo dibatasi. Tetap jangan dekatkan speaker ke telinga.

---

## Pengembangan selanjutnya

- Uji lapangan dan kalibrasi berdasarkan data nyata
- Pengulangan otomatis tiap jarak (3×) dengan median, agar titik menyimpang berkurang
- Riwayat beberapa sesi untuk menguji H4 (pengaruh suhu) langsung di aplikasi
- Alur POE lengkap (Prediksi, Jelaskan) seperti versi web
- Ikon aplikasi dan APK rilis bertanda tangan
- Mode kelas untuk guru (sesuai PRD Fase 2)
