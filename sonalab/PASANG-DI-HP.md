# Memasang SonaLab di HP (jalan offline, tanpa laptop)

Browser HP hanya mengizinkan mikrofon pada alamat **https**. Jadi app perlu
ditaruh sekali di hosting statis gratis. Setelah dipasang, SonaLab jalan
**penuh offline**: tidak butuh internet, server, atau laptop lagi.

## 1. Taruh folder `sonalab` di hosting (pilih satu)

- **Netlify Drop** (paling cepat, tanpa akun untuk uji): buka app.netlify.com/drop,
  seret folder `sonalab` ke halaman itu. Salin alamat https yang diberikan.
- **GitHub Pages**: buat repositori, unggah isi folder `sonalab`, lalu
  Settings > Pages > Deploy from branch.

Tidak ada langkah build. Semua file sudah siap pakai.

## 2. Di tiap HP (dua HP)

1. Buka alamat https tadi di **Chrome (Android)** atau **Safari (iPhone)**.
2. Menu browser > **Tambahkan ke layar utama / Instal aplikasi**.
3. Buka sekali saat ada internet agar semua file tersimpan. Setelah itu mode
   pesawat pun bisa.
4. Saat tombol mic ditekan, pilih **Izinkan**.

## 3. Percobaan Dua HP

1. Di Siapkan pilih **Dua HP (tanpa alat)**, isi suhu dan ralat jarak.
2. Hadapkan speaker dan mic kedua HP, ukur jarak D dengan meteran.
3. Di Ukur: satu HP pilih **HP 1**, satunya **HP 2**. Isi jarak, hitung
   "3, 2, 1" lalu tekan **Mulai** di kedua HP. Diam 7 detik.
4. Tiap HP menampilkan selang waktu bertanda (mis. +1523.412 ms dan -1517.7 ms).
   Ketik angka HP lain ke kolom "Selang HP lain", lalu **Catat data**.
5. Ulangi di 4-6 jarak berbeda (1 m sampai 5 m). Lalu lihat Grafik dan Hasil.

Tips: ruang lapang, jauh dari dinding, volume HP sedang sampai cukup keras
(chirp sangat singkat), jangan bergerak selama merekam.
