// src/guide/guide.js
// Panduan Pengerjaan: langkah, contoh terkerjakan, petunjuk bertingkat.
// Cakupan: gradien, ralat, v, bandingkan teori (ROADMAP-MVP §1).

export const CONTOH = {
  L_m: 0.5,
  dL_m: 0.001,
  suhu: 27,
  puncak: [
    { n: 1, x: 1, f_hz: 172.5 },
    { n: 2, x: 3, f_hz: 517.2 },
    { n: 3, x: 5, f_hz: 862.1 },
    { n: 4, x: 7, f_hz: 1206.8 },
  ],
  gradien: 172.4,
  dgradien: 0.6,
  v: 344.8,
  dv: 1.5,
  vTeori: 347.3,
};

export const LANGKAH = [
  {
    id: 'tujuan',
    judul: '1. Tujuan dan besaran',
    isi: [
      'Menentukan kecepatan bunyi di udara (v) dari pola resonansi tabung.',
      'Besaran yang diukur: panjang tabung L dan frekuensi resonansi f untuk beberapa harmonik ke-n.',
      'Besaran yang dihitung: gradien grafik f terhadap x, lalu v.',
    ],
    petunjuk: [
      'Resonansi terjadi saat ujung tabung membentuk simpul/ perut gelombang, sehingga panjang tabung cocok dengan kelipatan panjang gelombang.',
      'Karena panjang gelombang tidak diketahui, frekuensi resonansi dicari dengan mengubah nada sampai terdengar paling keras.',
    ],
  },
  {
    id: 'data',
    judul: '2. Mengumpulkan data',
    isi: [
      'Untuk setiap harmonik n = 1, 2, 3 ... catat frekuensi f saat amplitudo puncak terbesar.',
      'Catat ralat tiap pengukuran; ralat frekuensi diperkirakan aplikasi dari lebar puncak spektrum.',
      'Ukur panjang tabung L dengan penggaris; ralat L biasanya setengah skala terkecil.',
    ],
    petunjuk: [
      'Di layar Ukur: nyalakan nada, geser frekuensi perlahan, berhenti saat grafik puncak paling tinggi dan paling stabil.',
      'Ulangi pencatatan 2-3 kali pada frekuensi yang sama; ambil nilai yang paling stabil.',
      'Buang data yang jelas menyimpang (mis. tertangkap harmonik alat lain).',
    ],
  },
  {
    id: 'gradien',
    judul: '3. Menghitung gradien',
    isi: [
      'Buat grafik f (sumbu tegak) terhadap x (sumbu datar).',
      'x bergantung jenis tabung: tertutup x = 2n-1, terbuka x = n.',
      'Tarik garis lurus paling cocok dengan titik data, lalu hitung gradiennya:',
      'gradien = (selisih f) / (selisih x) - pakai dua titik yang berjauhan di garis, bukan dua titik data mentah.',
    ],
    petunjuk: [
      'Rumus gradien dua titik: m = (f2 - f1) / (x2 - x1).',
      'Bila titik belum pas garis lurus, periksa apakah ada harmonik yang tertukar atau salah n.',
      'Tanda gradien harus positif karena f naik saat x naik.',
    ],
  },
  {
    id: 'ralat',
    judul: '4. Menghitung ralat',
    isi: [
      'Ralat gradien dapat diperkirakan dari sebaran titik terhadap garis (metode grafik):',
      'Karena v = k * L * m, ralat v dihitung dengan perambatan ralat relatif:',
      '(dv / v) = akar dari (dL/L)^2 + (dm/m)^2, dengan k = 4 untuk tabung tertutup dan k = 2 untuk tabung terbuka.',
    ],
    petunjuk: [
      'Tulis hasil sebagai v +/- dv dengan satuan yang sama.',
      'Ralat relatif biasanya dinyatakan dalam persen: (dv/v) x 100%.',
      'Ralat L sering jadi penyumbang terbesar; ukur L lebih teliti bila ingin ralat kecil.',
    ],
  },
  {
    id: 'v',
    judul: '5. Menghitung kecepatan bunyi',
    isi: [
      'Tabung satu ujung tertutup: v = 4 * L * gradien.',
      'Tabung dua ujung terbuka: v = 2 * L * gradien.',
      'Tulis v beserta ralatnya, lalu bulatkan sesuai ralat (biasanya 1-2 angka penting).',
    ],
    petunjuk: [
      'Pastikan L dalam meter sebelum dikalikan.',
      'Kalikan ralat relatif dengan v untuk mendapat dv dalam m/s.',
    ],
  },
  {
    id: 'banding',
    judul: '6. Membandingkan dengan teori',
    isi: [
      'Kecepatan bunyi di udara bergantung suhu: v_teori = 331,3 * akar(1 + T/273,15) dengan T dalam Celsius.',
      'Hitung selisih persen: selisih = |v - v_teori| / v_teori * 100%.',
      'Simpulkan: apakah v hasil pengukuran cocok dengan teori, dan sebutkan sumber ralat utama.',
    ],
    petunjuk: [
      'Selisih di bawah 5% biasanya dianggap cocok untuk percobaan sekolah.',
      'Sumber ralat umum: ujung tabung tidak benar-benar tertutup, efek suhu ruang, resonansi ruangan, dan pembacaan frekuensi.',
    ],
  },
];

export function langkahSelesai(id) {
  return LANGKAH.find((l) => l.id === id) || null;
}

export const LANGKAH_DUA_HP = [
  {
    id: 'tujuan',
    judul: '1. Tujuan dan besaran',
    isi: [
      'Menentukan kecepatan bunyi di udara (v) hanya dengan dua HP: saling memancarkan dan menangkap bunyi.',
      'Besaran yang diukur: jarak antar-HP D (penggaris/meteran) dan jumlah selang waktu dt = 2D/v dari kedua HP.',
      'Besaran yang dihitung: gradien grafik dt terhadap D, lalu v.',
    ],
    petunjuk: [
      'Tiap HP mencatat selang antara bunyi miliknya sendiri dan bunyi HP lain. Jam kedua HP tidak perlu sama, karena selisihnya hilang saat kedua selang dijumlahkan.',
    ],
  },
  {
    id: 'data',
    judul: '2. Mengumpulkan data',
    isi: [
      'Letakkan dua HP berhadapan, speaker dan mic menghadap satu sama lain, setinggi sama.',
      'Ukur jarak D antara kedua HP. Ulangi untuk 4-6 jarak berbeda (mis. 1 m sampai 5 m).',
      'Di tiap jarak: kedua HP menekan Mulai bersamaan, catat selang waktu masing-masing, jumlahkan.',
    ],
    petunjuk: [
      'Kalau chirp tidak terdeteksi: naikkan volume HP secukupnya, kurangi derau, atau dekatkan HP.',
      'Jauhkan dari dinding dan benda keras agar pantulan tidak mengganggu.',
      'Ulangi pengukuran bila hasil tampak menyimpang jauh dari titik lain.',
    ],
  },
  {
    id: 'gradien',
    judul: '3. Menghitung gradien',
    isi: [
      'Buat grafik dt (ms, sumbu tegak) terhadap D (m, sumbu datar).',
      'Titik-titik harus membentuk garis lurus. Hitung gradiennya: m = (dt2 - dt1) / (D2 - D1) memakai dua titik berjauhan pada garis.',
      'Titik potong sumbu tegak boleh tidak nol: itu menyerap ralat tetap (mis. jarak speaker ke mic).',
    ],
    petunjuk: ['Satuan gradien: ms per meter. Gradien harus positif.'],
  },
  {
    id: 'v',
    judul: '4. Menghitung kecepatan bunyi',
    isi: [
      'dt = 2D / v, jadi gradien m = 2/v dalam s per m. Dengan m dalam ms per m: v = 2000 / m (m/s).',
      'Ralat relatif v sama dengan ralat relatif gradien: dv = v x (dm / m).',
    ],
    petunjuk: ['Contoh: m = 5,78 ms/m maka v = 2000 / 5,78 = 346 m/s.'],
  },
  {
    id: 'banding',
    judul: '5. Membandingkan dengan teori',
    isi: [
      'v_teori = 331,3 * akar(1 + T/273,15) dengan T suhu udara dalam Celsius.',
      'Selisih = |v - v_teori| / v_teori x 100%. Sebutkan sumber ralat utama.',
    ],
    petunjuk: [
      'Sumber ralat umum: pengukuran jarak, posisi speaker dan mic di dalam HP, pantulan ruangan, suhu ruang.',
    ],
  },
];
