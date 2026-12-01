# DESIGN.md — SonaLab (nama kerja)

Spesifikasi desain UI/UX untuk MVP. Mobile-first (360×800), satu kolom, ringan untuk HP low-end.

---

## 1. Prinsip Desain

1. **Proses di depan, angka di belakang.** Urutan layar memaksa alur ilmiah: Prediksi → Ukur → Data → Hitung → Jelaskan.
2. **Siswa yang menghitung.** Aplikasi menyediakan data dan panduan; hitungan inti (gradien, ralat, v) dikerjakan siswa sendiri. Panduan Pengerjaan selalu mudah dijangkau.
3. **Jujur soal ketidakpastian.** Hasil selalu ditulis dengan ralat; keterbatasan sensor ditampilkan, bukan disembunyikan.
4. **Ringan.** Tanpa framework berat; animasi opsional; bekerja offline.
5. **Aman untuk telinga.** Volume terkontrol, peringatan jelas.

## 2. Token Desain

### Warna (terang)
| Token | Hex | Pemakaian |
|---|---|---|
| `--bg` | `#F7F8FA` | latar |
| `--surface` | `#FFFFFF` | kartu |
| `--ink` | `#14202B` | teks utama |
| `--ink-muted` | `#5B6B7A` | teks sekunder |
| `--primary` | `#0E7C86` | aksi utama, spektrum |
| `--primary-ink` | `#FFFFFF` | teks di atas primary |
| `--accent` | `#F2A100` | puncak terdeteksi, penanda |
| `--ok` | `#2E8B57` | valid / dalam rentang |
| `--warn` | `#C77700` | peringatan |
| `--danger` | `#C0392B` | galat, volume bahaya |
| `--grid` | `#E1E6EB` | garis grafik |

### Warna (gelap)
`--bg #0F161C`, `--surface #17212A`, `--ink #E8EEF3`, `--ink-muted #9AA9B6`, `--primary #3CC4CF`, `--accent #FFC24D` (kontras diperiksa ke WCAG AA sebelum rilis).

### Tipografi
- Teks: sistem (`system-ui`) agar tanpa unduhan font.
- Angka/rumus: `ui-monospace` untuk tabel dan hasil.
- Skala: 14 / 16 / 20 / 28 px. Teks isi minimal 16 px.

### Spasi dan bentuk
- Skala spasi 4 / 8 / 12 / 16 / 24 px. Sudut kartu 12 px. Target sentuh ≥ 44 px.

## 3. Komponen

| Komponen | Perilaku |
|---|---|
| **StepBar** | 6 langkah (Siapkan · Prediksi · Ukur · Data · Hitung · Jelaskan); langkah yang belum dibuka tampak redup |
| **Kartu Parameter** | Input angka + satuan + ralat alat; validasi inline |
| **Kunci Prediksi** | Tombol "Kunci prediksi" menonaktifkan edit; stempel waktu lokal |
| **Spektrum Live** | Kanvas FFT, sumbu Hz log/linear, penanda puncak (`--accent`), rentang yang bisa dipilih |
| **Kontrol Nada** | Slider frekuensi, tombol Putar/Henti, mode Sweep (awal, akhir, durasi), **batas volume** |
| **Indikator Mic** | Lencana: "AGC mati / AGC aktif / tidak diketahui" |
| **Tabel Puncak** | n, f (Hz), ± ralat, centang sertakan/keluarkan |
| **Grafik Data** | Titik data + error bar; label sumbu + satuan; **tanpa garis fit otomatis** (siswa menentukan garis/gradien sendiri) |
| **Panduan Pengerjaan** | Daftar langkah (akordeon): rumus, simbol/satuan, contoh terkerjakan dengan **data contoh**, tombol "Beri petunjuk" bertahap, tombol langkah sebelum/sesudah |
| **Lembar Hasil** | Isian siswa: gradien, Δgradien, v, Δv, v teori, selisih %; tombol Simpan; tombol "Buka Panduan"; opsional "Periksa jawabanku" |
| **Kartu Umpan Balik AI** | Bernuansa netral, label "AI dapat keliru", tombol buang/tutup, dapat dimatikan |
| **Peringatan Pendengaran** | Modal singkat sebelum nada pertama |
| **Bar Navigasi** | Siswa: Beranda · Konsep · Panduan · Praktikum · Kelas. Guru: Beranda · Konsep · Dasbor |
| **Kartu Rumus** | Rumus besar (monospace), daftar simbol + satuan, ringkasan 1-2 kalimat, tombol "Contoh soal", ilustrasi terkait |
| **Kalkulator Mini** | Slider L/T → hasil f₁ dan λ; ilustrasi ikut bergerak |
| **Pemilih Mode** | Dua kartu besar: Mandiri / Kelompok, deskripsi satu baris |
| **Lobi Kelompok** | Kode kelompok, daftar anggota + peran, status HP tiap anggota (sudah/belum kalibrasi) |
| **Pratinjau Kirim** | Daftar data yang akan dikirim ke guru + tombol Kirim / Tahan |
| **Tabel Kelas (guru)** | Baris per siswa/kelompok: progres, hasil hitungan siswa, nilai acuan, selisih keduanya, indikator kualitas data; dapat diurutkan dan disaring |
| **Detail Siswa (guru)** | Prediksi, penjelasan, log AI, data puncak |

## 4. Alur Layar

```
[Beranda] → [Panduan Eksperimen] → [Siapkan: parameter + kalibrasi]
   → [Prediksi (kunci)] → [Ukur: nada + spektrum + rekam]
   → [Data: tabel puncak + grafik] → [Hitung: Lembar Hasil, dibantu Panduan Pengerjaan]
   → [Jelaskan (+ AI opsional)]
   → [Ekspor]
```

### Wireframe (teks)

**Beranda**
```
┌──────────────────────────┐
│ SonaLab                  │
│ Praktikum bunyi, 1 HP    │
│ ┌──────────────────────┐ │
│ │ Resonansi Tabung   ▶ │ │
│ │ ~45 menit · 1 HP     │ │
│ └──────────────────────┘ │
│ ┌──────────────────────┐ │
│ │ Segera hadir…        │ │
│ └──────────────────────┘ │
│ [Riwayat percobaan]      │
└──────────────────────────┘
```

**Ukur**
```
┌──────────────────────────┐
│ ●─●─◉─○─○  Ukur          │
│ Mic: AGC mati ✓          │
│ ┌──────────────────────┐ │
│ │   spektrum live      │ │
│ │      ▲ 512 Hz        │ │
│ └──────────────────────┘ │
│ Nada: [──●────] 500 Hz   │
│ [▶ Putar]  [≋ Sweep]     │
│ Volume: ▮▮▯▯▯ (aman)     │
│ [● Rekam puncak]         │
└──────────────────────────┘
```

**Data**
```
┌──────────────────────────┐
│ ○─○─○─◉─○─○  Data        │
│ Puncak: ☑ n=1 512±3 Hz   │
│         ☑ n=3 1536±4 Hz  │
│ ┌──────────────────────┐ │
│ │ grafik f vs n (titik)│ │
│ └──────────────────────┘ │
│ L = 47,6 cm  T = 27 °C   │
│ [Salin tabel] [Lanjut ▸] │
└──────────────────────────┘
```

**Hitung (Lembar Hasil)**
```
┌──────────────────────────┐
│ ○─○─○─○─◉─○  Hitung      │
│ Gradien a : [____] Hz    │
│ ± Δa      : [____]       │
│ v         : [____] m/s   │
│ ± Δv      : [____]       │
│ v teori   : [____] m/s   │
│ Selisih   : [____] %     │
│ [Buka Panduan] [Simpan]  │
│ [Periksa jawabanku]      │
└──────────────────────────┘
```

**Panduan Pengerjaan (fitur terpisah)**
```
┌──────────────────────────┐
│ Panduan Pengerjaan       │
│ Langkah 2 dari 6         │
│ ▸ Menghitung gradien     │
│   Rumus: a = Δf / Δn     │
│   Simbol & satuan        │
│   [Contoh terkerjakan]   │
│   [Beri petunjuk ▾]      │
│ [◂ Sebelum]  [Sesudah ▸] │
└──────────────────────────┘
```

Contoh terkerjakan di Panduan memakai **data contoh**, bukan data milik siswa, supaya siswa tetap menghitung sendiri. Panduan dapat dibuka dari bar navigasi maupun dari tombol di Lembar Hasil, dan keadaan langkah terakhir diingat.

### Navigasi dan Layar Tambahan

Bar navigasi bawah: **Beranda · Konsep · Panduan · Praktikum · Kelas** (guru melihat **Dasbor** sebagai ganti Kelas).

**Konsep (rumus dasar + ilustrasi)**
```
┌──────────────────────────┐
│ Konsep Dasar             │
│ [Gelombang][Tabung][Ralat]│
│ ┌──────────────────────┐ │
│ │ ilustrasi SVG:       │ │
│ │ rapatan & renggangan │ │
│ └──────────────────────┘ │
│   v = λ · f              │
│   v: m/s  λ: m  f: Hz    │
│ [Contoh soal] [Coba ▸]   │
└──────────────────────────┘
```

**Pilih mode belajar**
```
┌──────────────────────────┐
│ Mulai praktikum          │
│ ┌──────────────────────┐ │
│ │ ◉ Mandiri            │ │
│ │ Kerjakan sendiri     │ │
│ └──────────────────────┘ │
│ ┌──────────────────────┐ │
│ │ ○ Kelompok           │ │
│ │ Gabung data 2-5 HP   │ │
│ └──────────────────────┘ │
└──────────────────────────┘
```

**Lobi kelompok**
```
┌──────────────────────────┐
│ Kelompok 3   Kode: K7QX  │
│ Rani   Operator   HP ✓   │
│ Dimas  Pencatat   HP ✗   │
│ Sari   Analis     HP ✓   │
│ [Mulai ukur bersama]     │
└──────────────────────────┘
```

**Pratinjau kirim ke guru**
```
┌──────────────────────────┐
│ Data yang dikirim:       │
│ ☑ Parameter tabung       │
│ ☑ Prediksi & penjelasan  │
│ ☑ Data puncak & hasilku  │
│ ✗ Rekaman audio (tidak   │
│   pernah dikirim)        │
│ [Kirim]   [Tahan dulu]   │
└──────────────────────────┘
```

**Dasbor guru**
```
┌──────────────────────────┐
│ Kelas XI-2 · 28 siswa    │
│ Selesai 14 · Berjalan 9  │
│ ┌──────────────────────┐ │
│ │ Nama   Langkah Hasil │ │
│ │ Rani   Jelaskan  ✓   │ │
│ │ Dimas  Ukur     -    │ │
│ │ Sari   Hitung   draf │ │
│ └──────────────────────┘ │
│ Sebaran hasil kelas ▂▅█▃ │
│ [Unduh CSV]              │
└──────────────────────────┘
```

Aturan tampilan guru: tampilkan **proses** (prediksi vs hasil, kualitas data), bukan hanya nilai akhir. Siswa dapat melihat daftar data apa saja yang tampak oleh guru di layar Pratinjau Kirim.

## 5. Status Layar dan Penanganan Galat

| Situasi | Tampilan |
|---|---|
| Izin mic ditolak | Penjelasan langkah mengaktifkan izin + tombol coba lagi |
| Tidak ada puncak jelas | Saran: perdekat HP, kurangi bising, ulang ketuk; tombol "tambah puncak manual" |
| Data < 3 puncak | Peringatan di layar Data: "titik terlalu sedikit untuk regresi yang andal"; siswa tetap boleh lanjut |
| Offline + fitur AI | Banner "AI butuh internet" + petunjuk rule-based tetap tampil |
| Volume tinggi | Slider terkunci pada batas; teks peringatan |

## 6. Visualisasi Partikel (P1, satu mode)

Baris titik-titik di dalam "tabung" bergerak mengikuti simulasi sederhana node/antinode untuk harmonik yang dipilih. Pada MVP ini adalah ilustrasi konseptual (bukan data mic mentah), dan diberi label "ilustrasi". Hubungan ke data mic asli menjadi pekerjaan pasca-MVP.

## 6A. Pustaka Ilustrasi

Semua ilustrasi dibuat sebagai **SVG original** (bukan gambar berhak cipta dari internet), memakai token warna §2, label berbahasa Indonesia, garis 2 px, dan teks alternatif. Animasi dimatikan bila `prefers-reduced-motion`; tersedia versi statis.

| ID | Judul | Isi | Interaksi |
|---|---|---|---|
| I1 | Gelombang longitudinal | Partikel udara, daerah rapatan dan renggangan, λ ditandai | Putar/jeda animasi |
| I2 | Rapatan ↔ grafik | Hubungan rapatan/renggangan dengan puncak/lembah grafik simpangan-tekanan | Geser posisi |
| I3 | f, T, λ, v | Pengubahan f mengubah λ pada v tetap | Slider f |
| I4 | Tabung tertutup | Harmonik ke-1, 3, 5 (simpul/perut), L = λ/4, 3λ/4, 5λ/4 | Pilih harmonik |
| I5 | Tabung terbuka | Harmonik ke-1, 2, 3 | Pilih harmonik |
| I6 | Koreksi ujung | Perut sedikit di luar mulut tabung; 0,61·r | Slider r |
| I7 | Susunan percobaan | Posisi HP, tabung, jarak; ikon keselamatan pendengaran | Statis |
| I8 | Ralat dan regresi | Titik data, garis fit, error bar, gradien ± ralat | Tombol tambah/hapus titik |

Konten Konsep (rumus, contoh soal, kuis) disimpan sebagai file statis terpisah dari kode agar dosen/guru dapat merevisinya dan agar tersedia offline. Seluruh rumus dan contoh soal wajib diperiksa dosen pengampu sebelum rilis.

## 7. Aksesibilitas dan Performa

- Kontras teks ≥ 4,5:1; jangan hanya mengandalkan warna (gunakan ikon/teks status).
- Semua kontrol dapat diakses dengan pembaca layar; grafik punya ringkasan teks alternatif.
- Hormati `prefers-reduced-motion`.
- Kanvas FFT dibatasi ≤ 15 fps pada perangkat lambat.

## 8. Teks Antarmuka (contoh, Bahasa Indonesia)

- Prediksi: "Sebelum mengukur: menurutmu berapa frekuensi resonansi dasar tabung ini? Jelaskan alasanmu."
- Hitung: "Datamu sudah siap. Ikuti Panduan Pengerjaan, lalu isi hasil hitunganmu di Lembar Hasil."
- AI: "Ini umpan balik otomatis dan bisa keliru. Bandingkan dengan catatan dan dosenmu."
