package id.sonalab

/**
 * Basis pengetahuan Tutor SonaLab (offline).
 *
 * Cara menambah topik baru (cukup 2-4 variasi pertanyaan; pengguna juga bisa memilih dari
 * menu topik dan saran ketik, jadi variasi tidak perlu banyak):
 *   1) Tambah Entri(id, listOf(variasi...), jawaban) di `dasar`.
 *   2) Tambah baris di `META`: kategori, judul tampil, tombol aksi, topik terkait.
 *
 * Kode aksi:
 *   layar:siapkan | layar:ukur | layar:hasil | layar:laporan   buka layar app
 *   aksi:tur                                      mulai tur pengenalan
 *   pengaturan:bluetooth | pengaturan:izin        buka Pengaturan Android
 *   volume                                        tampilkan panel volume media
 *   bagikan                                       bagikan CSV
 *   aksi:hp1 | aksi:hp2                           jadi HP 1 / sambung sebagai HP 2
 *   tanya:<id>                                    tampilkan jawaban topik lain
 */
class Aksi(val label: String, val kode: String)

class Entri(
    val id: String,
    val tanya: List<String>,
    val jawab: String,
    val dinamis: Boolean = false,
) {
    var kategori: String = ""          // kosong = tidak tampil di menu topik
    var judul: String = tanya.first()   // teks yang tampil di menu/saran
    var aksi: List<Aksi> = emptyList()
    var terkait: List<String> = emptyList()
}

private class Meta(val kategori: String, val judul: String, val aksi: List<Aksi> = emptyList(), val terkait: List<String> = emptyList())

object KnowledgeBase {
    val KATEGORI = listOf("Memulai", "Bluetooth", "Mengukur", "Hasil & Galat", "Konsep", "Laporan", "Lainnya")

    private val SIAPKAN = Aksi("Buka Praktikum", "layar:praktikum")
    private val UKUR = Aksi("Buka Ukur", "layar:ukur")
    private val HASIL = Aksi("Buka Hasil", "layar:hasil")
    private val LAPORAN = Aksi("Buka Laporan", "layar:laporan")
    private val SET_BT = Aksi("Pengaturan Bluetooth", "pengaturan:bluetooth")
    private val SET_IZIN = Aksi("Buka izin aplikasi", "pengaturan:izin")
    private val VOLUME = Aksi("Atur volume", "volume")

    private val META = mapOf(
        "apa_ini" to Meta("Memulai", "Aplikasi ini untuk apa?", terkait = listOf("cara_kerja", "langkah_umum")),
        "cara_kerja" to Meta("Memulai", "Bagaimana cara kerjanya?", terkait = listOf("chirp", "dt")),
        "langkah_umum" to Meta("Memulai", "Langkah-langkah percobaan", listOf(Aksi("Pandu aku", "tanya:pandu"), SIAPKAN), listOf("alat", "pair")),
        "alat" to Meta("Memulai", "Alat apa yang dibutuhkan?", terkait = listOf("langkah_umum", "ruangan")),
        "pandu" to Meta("Memulai", "Pandu aku: apa langkah berikutnya?"),

        "pair" to Meta("Bluetooth", "Cara pairing dua HP", listOf(SET_BT, SIAPKAN), listOf("hp1_hp2", "gagal_sambung")),
        "hp1_hp2" to Meta("Bluetooth", "Apa bedanya Pengirim dan Penerima?", listOf(Aksi("Jadi Pengirim", "aksi:hp1"), Aksi("Jadi Penerima", "aksi:hp2")), listOf("pair", "pengirim_penerima")),
        "gagal_sambung" to Meta("Bluetooth", "Gagal menyambung / terputus", listOf(SET_BT, SIAPKAN), listOf("pair", "izin", "bt_jarak")),
        "hp2_tidak_mulai" to Meta("Bluetooth", "HP 2 tidak ikut mulai", listOf(SIAPKAN), listOf("gagal_sambung", "izin")),
        "bt_jarak" to Meta("Bluetooth", "Jangkauan Bluetooth berapa?"),
        "izin" to Meta("Bluetooth", "Izin mikrofon & Bluetooth", listOf(SET_IZIN), listOf("offline_privasi")),

        "tidak_terdeteksi" to Meta("Mengukur", "Bunyi tidak terdeteksi", listOf(VOLUME, UKUR), listOf("volume", "posisi_hp", "ruangan")),
        "volume" to Meta("Mengukur", "Volume harus berapa?", listOf(VOLUME), listOf("keselamatan")),
        "jarak_ukur" to Meta("Mengukur", "Jarak diukur dari mana?", listOf(UKUR), listOf("berapa_jarak", "posisi_hp")),
        "berapa_jarak" to Meta("Mengukur", "Berapa jarak & berapa data?", listOf(UKUR), listOf("kenapa_banyak_jarak")),
        "posisi_hp" to Meta("Mengukur", "Bagaimana posisi HP?", listOf(UKUR), listOf("jarak_ukur", "ruangan")),
        "ruangan" to Meta("Mengukur", "Tempat terbaik untuk percobaan", terkait = listOf("posisi_hp", "tidak_terdeteksi")),
        "diam" to Meta("Mengukur", "Berapa lama harus diam?", listOf(UKUR)),
        "layar_mati" to Meta("Mengukur", "Layar mati saat mengukur"),
        "keselamatan" to Meta("Mengukur", "Apakah aman untuk telinga?", listOf(VOLUME)),

        "status" to Meta("Hasil & Galat", "Periksa hasil saya", listOf(HASIL)),
        "selisih_besar" to Meta("Hasil & Galat", "Hasil jauh dari teori", listOf(HASIL), listOf("sumber_galat", "r2", "koreksi_geometri")),
        "sumber_galat" to Meta("Hasil & Galat", "Sumber galat apa saja?", terkait = listOf("selisih_besar", "akurat")),
        "akurat" to Meta("Hasil & Galat", "Seberapa akurat aplikasi ini?", terkait = listOf("sumber_galat")),
        "berubah_ubah" to Meta("Hasil & Galat", "Hasil berubah-ubah tiap diulang", listOf(UKUR), listOf("ruangan", "posisi_hp")),
        "r2" to Meta("Hasil & Galat", "Apa itu R²?", listOf(HASIL), listOf("hapus_data")),
        "koreksi_geometri" to Meta("Hasil & Galat", "Apa itu koreksi geometri?", listOf(HASIL), listOf("jarak_ukur", "v_terkoreksi")),
        "v_terkoreksi" to Meta("Hasil & Galat", "Apa itu v terkoreksi?", listOf(HASIL)),
        "hapus_data" to Meta("Hasil & Galat", "Menghapus data yang salah", listOf(HASIL)),
        "simpan" to Meta("Hasil & Galat", "Menyimpan & membagikan data", listOf(Aksi("Bagikan CSV", "bagikan"), HASIL)),

        "kecepatan_bunyi" to Meta("Konsep", "Apa itu kecepatan bunyi?", terkait = listOf("v_teori", "suhu")),
        "chirp" to Meta("Konsep", "Apa itu chirp?", terkait = listOf("cara_kerja")),
        "dt" to Meta("Konsep", "Apa arti selang & dt?", terkait = listOf("gradien", "rumus_v")),
        "gradien" to Meta("Konsep", "Apa itu gradien?", terkait = listOf("rumus_v")),
        "rumus_v" to Meta("Konsep", "Rumus menghitung v", listOf(HASIL), listOf("gradien", "v_teori")),
        "v_teori" to Meta("Konsep", "Dari mana v teori?", terkait = listOf("suhu")),
        "suhu" to Meta("Konsep", "Kenapa suhu harus diisi?", listOf(Aksi("Isi suhu", "layar:siapkan")), listOf("v_teori")),
        "kenapa_banyak_jarak" to Meta("Konsep", "Kenapa perlu banyak jarak?", terkait = listOf("koreksi_geometri", "berapa_jarak")),

        "laporan" to Meta("Laporan", "Cara menyusun laporan praktikum", listOf(LAPORAN), listOf("lap_pembahasan", "lap_kesimpulan", "lap_word")),
        "lap_pembahasan" to Meta("Laporan", "Cara menulis pembahasan", listOf(LAPORAN), listOf("sumber_galat", "lap_kesimpulan")),
        "lap_kesimpulan" to Meta("Laporan", "Cara menulis kesimpulan", listOf(LAPORAN), listOf("lap_pembahasan")),
        "lap_word" to Meta("Laporan", "Memindahkan laporan ke Word", listOf(LAPORAN), listOf("lap_premium")),
        "lap_premium" to Meta("Laporan", "Ekspor Word dengan AI (premium)", listOf(LAPORAN), listOf("lap_word")),
        "tur" to Meta("Memulai", "Ulangi tur pengenalan aplikasi", listOf(Aksi("Mulai tur", "aksi:tur"))),
        "desibel" to Meta("Konsep", "Mengukur desibel (dB)", listOf(Aksi("Buka Pengukur desibel", "layar:desibel")), listOf("variasi", "keselamatan")),
        "suara_gelo" to Meta("Lainnya", "Mengubah suara Kak Gelo", listOf(Aksi("Buka Kak Gelo", "layar:tutor"))),
        "materi" to Meta("Konsep", "Belajar materi gelombang bunyi", listOf(Aksi("Buka Materi", "layar:materi")), listOf("kecepatan_bunyi", "rumus_v")),
        "pengirim_penerima" to Meta("Konsep", "Mana pengirim dan penerimanya?", listOf(UKUR), listOf("cara_kerja", "banyak_hp")),
        "banyak_hp" to Meta("Bluetooth", "Memakai lebih dari dua HP", listOf(SIAPKAN, UKUR), listOf("pair", "hp1_hp2")),
        "variasi" to Meta("Konsep", "Variasi frekuensi & kenyaringan", listOf(UKUR, HASIL), listOf("kecepatan_bunyi", "chirp")),

        "offline_privasi" to Meta("Lainnya", "Perlu internet? Rekaman disimpan?"),
        "ios" to Meta("Lainnya", "HP apa saja yang didukung?"),
    )

    private val dasar: List<Entri> = listOf(
        Entri(
            "apa_ini",
            listOf(
                "ini aplikasi apa", "sonalab itu apa", "apa fungsi aplikasi ini", "kegunaan app ini apa",
                "aplikasi ini buat apa", "tentang aplikasi", "app ini ngapain",
            ),
            "SonaLab mengukur kecepatan bunyi di udara hanya dengan dua HP Android. HP saling memancarkan bunyi pendek (chirp), " +
                "merekamnya, lalu menghitung kecepatan bunyi dari waktu tempuh dan jarak yang kamu ukur. Tanpa tabung, tanpa internet."
        ),

        Entri(
            "cara_kerja",
            listOf(
                "bagaimana cara kerja pengukuran", "gimana hp bisa ukur kecepatan bunyi", "prinsip kerja aplikasi",
                "kok bisa ngukur pakai hp", "cara kerja metode dua hp", "dasar perhitungannya apa", "metodenya gimana",
                "kenapa jam kedua hp tidak perlu sama", "kenapa hasil tetap benar walau hp beda",
            ),
            "Prinsipnya:\n" +
                "1) Tiap HP membunyikan satu chirp pendek dan merekam.\n" +
                "2) Tiap HP mengukur selang waktu antara chirp-nya sendiri dan chirp HP lain, pada jamnya sendiri.\n" +
                "3) Jumlah kedua selang = 2 x jarak / kecepatan bunyi. Selisih jam kedua HP dan jeda speaker saling meniadakan, jadi jam tidak perlu sama.\n" +
                "4) Diulang di beberapa jarak, lalu garis dt terhadap jarak memberi kecepatan bunyi."
        ),

        Entri(
            "langkah_umum",
            listOf(
                "langkah langkah percobaan", "cara pakai aplikasi", "mulai dari mana", "tutorial penggunaan",
                "panduan percobaan", "aku harus ngapain dulu", "urutan percobaan", "cara melakukan percobaan",
                "step by step", "cara pakainya bagaimana", "cara menggunakan",
            ),
            "Langkah percobaan:\n" +
                "1) Buka tab Praktikum. Satu HP pilih Pengirim, HP lain pilih Penerima.\n" +
                "2) Ikuti langkah bernomor di tiap HP: Bluetooth & izin, pasangkan HP (sekali saja), lalu Penerima memilih nama HP Pengirim.\n" +
                "3) Hadapkan kedua HP, ukur jarak speaker ke speaker dengan meteran, isi di HP Pengirim.\n" +
                "4) Tekan Mulai di HP Pengirim, lalu diam sampai selesai.\n" +
                "5) Ulangi di 4-6 jarak berbeda (ketuk saran jarak yang muncul).\n" +
                "6) Hasil: lihat kecepatan bunyi, grafik, dan bandingkan dengan teori.\n" +
                "Ketik \"pandu aku\" kalau mau kutunjukkan langkah berikutnya sesuai kondisi app."
        ),

        Entri(
            "alat",
            listOf(
                "alat apa yang dibutuhkan", "butuh apa saja", "perlu bawa apa", "bahan percobaan",
                "perlengkapan apa", "yang harus disiapkan", "apakah perlu meteran",
            ),
            "Yang dibutuhkan: dua HP Android dengan app ini, meteran atau penggaris panjang untuk mengukur jarak, dan ruang lapang yang tenang. " +
                "Tidak perlu tabung, laptop, atau internet."
        ),

        Entri(
            "pair",
            listOf(
                "cara pairing bluetooth", "cara memasangkan hp", "hp tidak muncul di daftar", "daftar hp kosong",
                "belum ada hp terpasang", "bagaimana pair dua hp", "hp lain tidak ketemu", "pasangkan bluetooth dulu",
                "nama hp tidak ada di daftar sambung", "hp teman tidak muncul",
            ),
            "Pairing dilakukan sekali di luar app:\n" +
                "1) Buka Pengaturan > Bluetooth di kedua HP, nyalakan.\n" +
                "2) Di salah satu HP, cari nama HP satunya, ketuk, lalu setujui kode pairing di kedua HP.\n" +
                "3) Setelah berstatus \"Terpasang\", kembali ke SonaLab. Di HP Penerima, ketuk \"Cari HP SonaLab\" \u2014 hanya HP yang sedang menjalankan SonaLab yang muncul di daftar.\n" +
                "Pastikan HP Pengirim sudah di langkah \"Tunggu Penerima\" lebih dulu. Kalau nama HP tidak muncul saat mencari di Pengaturan, ketuk \"Buat HP ini terlihat\" di langkah 2 pada HP yang dicari."
        ),

        Entri(
            "hp1_hp2",
            listOf(
                "apa bedanya hp 1 dan hp 2", "hp 1 hp 2 maksudnya apa", "siapa yang jadi hp 1", "pilih peran yang mana",
                "peran hp itu apa", "mana yang duluan", "yang tekan mulai hp yang mana",
            ),
            "Pengirim (HP 1) adalah HP utama: menunggu sambungan, mengisi suhu dan jarak, lalu menekan Mulai. " +
                "Penerima (HP 2 sampai 4) menyambung ke Pengirim dan otomatis ikut mengukur saat Pengirim menekan Mulai. " +
                "Siapa pun boleh jadi Pengirim, asal hanya satu HP. Saat mengukur, keduanya tetap bergantian berbunyi."
        ),

        Entri(
            "gagal_sambung",
            listOf(
                "gagal menyambung", "tidak bisa connect", "bluetooth tidak nyambung", "koneksi gagal",
                "sambungan terputus", "kenapa tidak tersambung", "tidak mau konek", "bluetooth putus sendiri",
            ),
            "Coba berurutan:\n" +
                "1) HP Pengirim harus sudah berada di langkah \"Tunggu Penerima\" LEBIH DULU, baru Penerima mengetuk Sambung.\n" +
                "2) Pastikan Bluetooth kedua HP menyala dan sudah di-pair (langkah 2 tercentang).\n" +
                "3) Pastikan izin Bluetooth diberikan (Pengaturan > Aplikasi > SonaLab > Izin).\n" +
                "4) Tutup SonaLab di kedua HP, buka lagi, ulangi dari HP Pengirim.\n" +
                "5) Jarak Bluetooth sekitar 10 m, aman untuk percobaan 1-5 m."
        ),

        Entri(
            "izin",
            listOf(
                "kenapa minta izin mikrofon", "izin bluetooth buat apa", "izin ditolak", "izin mic tidak aktif",
                "cara mengaktifkan izin", "aplikasi minta izin apa saja", "salah tekan tolak izin",
            ),
            "Mikrofon dipakai untuk merekam bunyi chirp, Bluetooth untuk menyambung dua HP. Rekaman tidak disimpan dan tidak dikirim ke mana pun. " +
                "Kalau tidak sengaja menolak: Pengaturan > Aplikasi > SonaLab > Izin, aktifkan Mikrofon dan Perangkat di sekitar (Bluetooth)."
        ),

        Entri(
            "tidak_terdeteksi",
            listOf(
                "bunyi tidak terdeteksi", "chirp tidak terdeteksi", "kenapa gagal mendeteksi", "hp lain tidak terdeteksi",
                "hasil tidak muncul", "pengukuran gagal terus", "tidak terdeteksi bunyi dari hp lain", "deteksi gagal",
            ),
            "Bunyi tidak tertangkap. Coba:\n" +
                "1) Naikkan volume MEDIA (bukan volume dering) di kedua HP sampai sedang-cukup keras.\n" +
                "2) Hadapkan speaker dan mic kedua HP satu sama lain, jarak jangan lebih dari sekitar 5-6 m.\n" +
                "3) Lepas casing yang menutup speaker atau mic.\n" +
                "4) Cari tempat tenang dan lapang, jauhkan dari kipas/AC dan dinding.\n" +
                "5) Jangan menyentuh atau menggerakkan HP selama merekam."
        ),

        Entri(
            "volume",
            listOf(
                "volume harus berapa", "seberapa keras volumenya", "suara tidak kedengaran", "naikkan volume berapa",
                "volume media atau dering", "speaker pelan", "suaranya kecil banget",
                "bunyi chirp pelan", "chirp kurang keras", "bunyinya kurang kencang",
            ),
            "Pakai volume media sedang sampai cukup keras. Chirp hanya 30 milidetik, jadi tidak menyakitkan telinga, tapi tetap jangan dekatkan speaker ke telinga. " +
                "Kalau di jarak jauh tidak terdeteksi, naikkan sedikit demi sedikit."
        ),

        Entri(
            "jarak_ukur",
            listOf(
                "cara mengukur jarak", "jarak diukur dari mana", "ukur dari tepi hp atau speaker", "pakai meteran bagaimana",
                "jarak antar hp itu yang mana", "titik awal pengukuran jarak", "ukur jarak dari speaker",
            ),
            "Ukur jarak antara posisi speaker/mic kedua HP (umumnya di tepi bawah HP), bukan antar-tengah layar. " +
                "Dua HP harus sama tinggi. Ketelitian meteran sekitar 0,5 cm sudah cukup. Kalau tidak yakin letak mic, " +
                "yang penting konsisten: ukur dari titik yang sama di tiap pengukuran."
        ),

        Entri(
            "berapa_jarak",
            listOf(
                "jarak berapa saja", "minimal jarak berapa", "maksimal jarak berapa", "berapa banyak data",
                "berapa kali pengukuran", "perlu berapa titik", "data berapa cukup", "harus berapa jarak",
            ),
            "Ambil 4-6 jarak berbeda yang tersebar, misalnya 1, 2, 3, 4, dan 5 m. Minimal 2 jarak agar garis bisa dihitung, " +
                "tapi 4 ke atas jauh lebih andal. Jarak terlalu dekat (< 0,5 m) atau terlalu jauh (> 6 m) kurang bagus."
        ),

        Entri(
            "kenapa_banyak_jarak",
            listOf(
                "kenapa harus banyak jarak", "kenapa tidak satu jarak saja", "kenapa pakai grafik", "kenapa perlu regresi",
                "apa gunanya banyak titik", "kenapa tidak langsung hitung saja",
            ),
            "Dengan satu jarak, hasil dipengaruhi jarak speaker-ke-mic di dalam HP (sekitar 10-15 cm per HP) sehingga v meleset beberapa persen. " +
                "Dengan banyak jarak, kemiringan garis dt terhadap jarak tidak terpengaruh offset itu, dan titik yang menyimpang kelihatan di grafik."
        ),

        Entri(
            "dt",
            listOf(
                "dt itu apa", "apa arti dt", "selang waktu maksudnya apa", "kenapa selang ada tanda plus minus",
                "kenapa hasil selang negatif", "selang hp ini artinya", "apa itu selang waktu",
            ),
            "Selang adalah beda waktu antara chirp HP lain dan chirp HP ini pada rekaman HP ini. Tandanya bisa + atau - tergantung HP mana memancar lebih dulu, " +
                "itu normal. Yang dipakai adalah jumlah kedua selang (dt) = 2 x jarak / v. Aplikasi menjumlahkannya otomatis lewat Bluetooth."
        ),

        Entri(
            "gradien",
            listOf(
                "apa itu gradien", "gradien ms per m artinya", "arti gradien", "kemiringan garis maksudnya",
                "gradien itu apa", "kenapa pakai gradien",
            ),
            "Gradien adalah kemiringan garis dt (ms) terhadap jarak (m). Karena dt = 2D/v, gradien = 2/v dalam detik per meter, " +
                "atau dalam ms per meter: v = 2000 / gradien."
        ),

        Entri(
            "rumus_v",
            listOf(
                "rumus kecepatan bunyi", "bagaimana v dihitung", "rumus yang dipakai", "cara menghitung kecepatan",
                "hitungan manual kecepatan bunyi", "rumus dt dan v",
            ),
            "dt = 2D / v. Dari grafik dt (ms) terhadap D (m) diperoleh gradien b (ms/m), lalu v = 2000 / b (m/s). " +
                "Ralat v: dv = v x (db / b), dengan db ralat gradien dari regresi."
        ),

        Entri(
            "r2",
            listOf(
                "apa itu r2", "r kuadrat artinya", "kualitas garis", "seberapa bagus data saya",
                "nilai r2 harus berapa", "r2 rendah kenapa", "titik tidak lurus",
            ),
            "R² menunjukkan seberapa lurus titik-titikmu. Mendekati 1 (misalnya 0,999) berarti bagus. Kalau jauh di bawah 0,99, " +
                "kemungkinan ada titik yang salah ukur jarak atau pengukuran yang meleset: hapus titik yang menyimpang (tombol ×) dan ulangi."
        ),

        Entri(
            "koreksi_geometri",
            listOf(
                "apa itu koreksi geometri", "intersep itu apa", "kenapa ada koreksi cm", "koreksi tidak wajar",
                "arti koreksi geometri", "offset speaker mic", "kenapa ada intersep",
            ),
            "Koreksi geometri adalah jarak speaker-ke-mic di dalam kedua HP yang ikut terhitung, dibaca dari titik potong garis. " +
                "Nilai wajar sekitar 0-40 cm. Kalau jauh di luar itu, biasanya jarak salah ukur (bukan dari speaker/mic) atau ada titik yang menyimpang."
        ),

        Entri(
            "v_terkoreksi",
            listOf(
                "v terkoreksi maksudnya", "bedanya v kasar dan terkoreksi", "kenapa v tiap titik beda", "v per titik",
                "kenapa v di tiap baris tidak sama",
            ),
            "v terkoreksi per titik dihitung setelah membuang koreksi geometri dari dt. Nilai tiap titik boleh sedikit berbeda karena derau; " +
                "hasil utama yang dipercaya adalah v dari gradien semua titik di bagian atas layar Hasil."
        ),

        Entri(
            "v_teori",
            listOf(
                "v teori dari mana", "rumus teori kecepatan bunyi", "kenapa dibandingkan dengan teori", "apa itu 331",
                "rumus kecepatan bunyi suhu", "teori kecepatan bunyi di udara",
            ),
            "v teori = 331,3 x akar(1 + T/273,15) m/s dengan T suhu udara dalam Celsius (udara kering). Pada 27 °C sekitar 347 m/s. " +
                "Teori hanya pembanding: hasil ukurmu tidak diubah agar cocok dengan teori."
        ),

        Entri(
            "suhu",
            listOf(
                "kenapa harus isi suhu", "pengaruh suhu", "suhu berapa diisi", "cara mengukur suhu",
                "suhu ruangan berapa", "apakah suhu mempengaruhi", "salah isi suhu",
            ),
            "Kecepatan bunyi naik sekitar 0,6 m/s tiap kenaikan 1 °C. Suhu hanya dipakai untuk menghitung v teori pembanding, bukan hasil ukurmu. " +
                "Pakai termometer ruangan atau perkiraan suhu cuaca; salah 3 °C menggeser v teori sekitar 1%."
        ),

        Entri(
            "selisih_besar",
            listOf(
                "hasil jauh dari teori", "kenapa selisih besar", "hasilku tidak sama dengan teori", "galat besar",
                "hasil tidak akurat", "cara memperbaiki hasil", "kenapa meleset", "hasil kurang tepat", "hasil melenceng",
            ),
            "Periksa berurutan:\n" +
                "1) Jarak diukur dari speaker/mic, bukan tepi HP, dan kedua HP sama tinggi.\n" +
                "2) Pakai 4-6 jarak yang bervariasi (1-5 m), bukan satu jarak.\n" +
                "3) Lihat R² dan koreksi geometri di Hasil; hapus titik yang menyimpang lalu ulangi.\n" +
                "4) Suhu diisi sesuai ruangan (itu hanya mempengaruhi pembanding teori).\n" +
                "5) Hindari dinding dekat, kipas/AC, dan HP yang bergerak saat merekam.\n" +
                "Selisih 1-3% pada percobaan sekolah wajar."
        ),

        Entri(
            "sumber_galat",
            listOf(
                "sumber kesalahan percobaan", "faktor yang mempengaruhi hasil", "apa saja galat", "error apa saja",
                "penyebab ketidaktelitian", "kesalahan pengukuran apa saja",
            ),
            "Sumber galat utama: (1) pengukuran jarak, (2) posisi speaker/mic di dalam HP, (3) pantulan ruangan, (4) derau, " +
                "(5) selisih kecepatan jam kristal kedua HP (diperkecil dengan jeda chirp pendek), (6) suhu/kelembapan udara. " +
                "Aplikasi sudah mengurangi (2), (3), dan (5); (1) dan (4) bergantung pada caramu mengukur."
        ),

        Entri(
            "akurat",
            listOf(
                "seberapa akurat", "berapa ketelitian aplikasi", "galat berapa persen", "seberapa teliti hasilnya",
                "akurasi berapa", "bisa dipercaya tidak",
            ),
            "Dalam simulasi, galat sistematis metode ini di bawah 1%. Di dunia nyata, dengan jarak diukur teliti dan 4-6 titik, hasil sekitar 1-3% dari teori itu wajar. " +
                "Akurasi sebenarnya bergantung HP, ruangan, dan cara mengukur jarak."
        ),

        Entri(
            "berubah_ubah",
            listOf(
                "hasil berbeda tiap pengukuran", "tidak konsisten", "hasil acak", "kenapa tidak stabil",
                "angka berubah ubah", "tiap ulang beda hasil",
            ),
            "Variasi kecil (beberapa persepuluh ms) normal karena derau dan pantulan. Kalau variasi besar: pastikan HP tidak bergerak, ruangan tenang, volume cukup, " +
                "dan ulangi titik yang menyimpang. Regresi dari banyak titik meredam variasi itu."
        ),

        Entri(
            "hapus_data",
            listOf(
                "cara menghapus data", "hapus titik yang salah", "data salah bagaimana", "ulang pengukuran",
                "mau hapus satu data", "reset data", "kosongkan data",
            ),
            "Di layar Hasil, ketuk tanda × di baris data untuk menghapus satu titik, atau \"Kosongkan\" untuk menghapus semua. Setelah itu ulangi pengukuran di jarak tersebut."
        ),

        Entri(
            "simpan",
            listOf(
                "cara menyimpan data", "ekspor data", "bagikan csv", "simpan hasil percobaan",
                "data hilang saat ditutup", "kirim data ke laptop", "cara dapat file data",
                "ekspor hasil", "cara mengeluarkan hasil", "download data",
            ),
            "Data tersimpan otomatis di HP ini dan masih ada saat app dibuka lagi. Untuk mengirim ke laptop/teman, buka layar Hasil lalu ketuk \"Bagikan CSV\" " +
                "dan pilih WhatsApp, email, atau Drive."
        ),

        Entri(
            "keselamatan",
            listOf(
                "apakah aman untuk telinga", "bahaya suara", "speaker dekat telinga", "apakah membahayakan",
                "aman tidak percobaannya", "suaranya merusak telinga",
            ),
            "Aman dipakai: chirp hanya 30 milidetik dan volumenya dibatasi. Tetap jangan dekatkan speaker ke telinga dan mulai dari volume sedang."
        ),

        Entri(
            "offline_privasi",
            listOf(
                "perlu internet", "apakah rekaman disimpan", "privasi data", "apakah suara dikirim",
                "pakai kuota tidak", "jalan tanpa internet", "data dikirim ke server",
            ),
            "Aplikasi sepenuhnya offline: tidak butuh internet, tidak memakai kuota, tidak ada server. Rekaman suara hanya dianalisis di HP lalu dibuang, " +
                "dan satu-satunya data yang dikirim lewat Bluetooth adalah angka hasil ukur ke HP pasangan."
        ),

        Entri(
            "ruangan",
            listOf(
                "tempat terbaik untuk percobaan", "ruangan apa yang bagus", "pantulan dinding", "lokasi percobaan",
                "boleh di dalam kelas", "di luar ruangan boleh", "tempat yang cocok",
            ),
            "Pilih tempat lapang dan tenang: lapangan kecil, lorong lebar, atau ruangan besar dengan HP jauh dari dinding dan benda keras. " +
                "Hindari kipas, AC, dan keramaian. Pantulan dinding bisa mengganggu, tapi aplikasi memilih bunyi langsung yang tiba paling awal."
        ),

        Entri(
            "posisi_hp",
            listOf(
                "bagaimana posisi hp", "speaker menghadap kemana", "hp diletakkan bagaimana", "tinggi hp berapa",
                "cara menaruh hp", "hp dipegang atau ditaruh", "arah hp",
            ),
            "Letakkan kedua HP di permukaan (meja, tumpukan buku, atau penyangga) pada tinggi yang sama, bagian speaker/mic saling berhadapan. " +
                "Jangan dipegang dan jangan digeser selama merekam."
        ),

        Entri(
            "diam",
            listOf(
                "boleh bergerak", "berapa lama merekam", "kenapa harus diam", "hitung mundur untuk apa",
                "berapa lama satu pengukuran", "durasi pengukuran", "apa yang terjadi setelah mulai",
            ),
            "Setelah Mulai ada hitung mundur 3 detik, lalu rekaman sekitar 5 detik. Dalam rekaman itu kedua HP membunyikan chirp bergantian. " +
                "Diam dan tenang selama sekitar 8 detik; gerakan atau bicara keras bisa menggagalkan deteksi."
        ),

        Entri(
            "hp2_tidak_mulai",
            listOf(
                "hp 2 tidak ikut mulai", "hp lain tidak merekam", "hanya satu hp yang jalan", "hp kedua tidak bereaksi",
                "hp 2 diam saja", "kenapa hp satunya tidak mulai",
            ),
            "Pastikan status di kedua HP \"Tersambung\" dan Mulai ditekan di HP Pengirim saja. Penerima harus sudah memberi izin mikrofon " +
                "(langkah 1 tercentang). Kalau masih tidak ikut, sambungkan ulang mulai dari HP Pengirim."
        ),

        Entri(
            "ios",
            listOf(
                "apakah bisa di iphone", "ios bisa tidak", "hp apa saja yang bisa", "versi android minimal",
                "android berapa yang didukung", "bisa di samsung xiaomi",
            ),
            "Aplikasi ini untuk Android 8.0 ke atas dan berjalan di semua merek (Samsung, Xiaomi, Oppo, dll). iPhone tidak didukung karena memakai Bluetooth Classic."
        ),

        Entri(
            "bt_jarak",
            listOf(
                "jarak bluetooth maksimal", "bluetooth putus saat jauh", "bluetooth jangkauan berapa meter",
                "kalau jauh apakah tetap nyambung",
            ),
            "Bluetooth bertahan sekitar 10 m di ruang terbuka, cukup untuk jarak percobaan 1-5 m. Kalau sering putus, kurangi halangan di antara HP."
        ),

        Entri(
            "layar_mati",
            listOf(
                "layar mati saat ukur", "layar redup sendiri", "hp terkunci saat pengukuran", "kenapa layar menyala terus",
            ),
            "Aplikasi menjaga layar tetap menyala selama dipakai. Jangan menekan tombol daya atau mengunci layar selama pengukuran, karena Android bisa menghentikan mikrofon."
        ),

        Entri(
            "kecepatan_bunyi",
            listOf(
                "apa itu kecepatan bunyi", "bunyi merambat bagaimana", "kenapa bunyi punya kecepatan",
                "berapa kecepatan bunyi di udara", "bunyi bergerak secepat apa",
            ),
            "Bunyi adalah getaran yang merambat lewat molekul udara. Di udara sekitar 343 m/s pada 20 °C dan naik seiring suhu. " +
                "Itu jauh lebih lambat dari cahaya, makanya guntur terdengar setelah kilat."
        ),

        Entri(
            "chirp",
            listOf(
                "apa itu chirp", "bunyi apa yang dipancarkan", "kenapa nada 2 sampai 6 khz", "kenapa bukan beep biasa",
                "suara yang dikeluarkan hp apa", "chirp artinya",
            ),
            "Chirp adalah nada singkat (30 ms) yang frekuensinya menyapu dari 2 ke 6 kHz. Bentuk khusus ini memudahkan aplikasi menemukan saat tibanya bunyi " +
                "dengan ketelitian puluhan mikrodetik lewat korelasi dengan template, jauh lebih tepat dari beep biasa."
        ),

        Entri(
            "laporan",
            listOf(
                "cara membuat laporan praktikum", "bagaimana menyusun laporan", "format laporan praktikum",
                "bikin laporan gimana", "isi laporan apa saja", "struktur laporan", "laporan praktikum",
            ),
            "Buka menu Laporan. Aku membimbingmu bagian demi bagian: identitas, judul, tujuan, dasar teori, alat, langkah kerja, " +
                "data, analisis, pembahasan, kesimpulan, dan daftar pustaka. Tabel data dan hitungan analisis terisi otomatis dari " +
                "pengukuranmu. Ketuk Periksa di tiap bagian untuk mendapat saran, lalu buka pratinjau dan salin ke Word."
        ),

        Entri(
            "lap_pembahasan",
            listOf("cara menulis pembahasan", "pembahasan isinya apa", "pembahasan laporan", "apa yang dibahas di pembahasan"),
            "Pembahasan menjelaskan arti hasilmu, bukan mengulang angka. Jawab lima hal: (1) apakah grafik linear, lihat R²; " +
                "(2) berapa selisih v dengan teori dan apakah wajar; (3) sumber galatnya; (4) arti intersep atau koreksi geometri; " +
                "(5) saran agar lebih teliti. Di menu Laporan ada tombol \"Beri kerangka\" berisi angka-angkamu."
        ),

        Entri(
            "lap_kesimpulan",
            listOf("cara menulis kesimpulan", "kesimpulan isinya apa", "kesimpulan laporan", "contoh kesimpulan"),
            "Kesimpulan menjawab setiap tujuan, satu poin per tujuan, lengkap dengan angkanya. Contoh: \"Cepat rambat bunyi di udara " +
                "pada 27 °C adalah (346,0 ± 0,3) m/s, berbeda 0,4% dari teori.\" Jangan menambah hal baru yang belum dibahas."
        ),

        Entri(
            "lap_word",
            listOf("cara memindahkan laporan ke word", "salin laporan ke word", "laporan ke word", "export ke word", "copy laporan", "simpan laporan"),
            "Di menu Laporan, ketuk \"Pratinjau & salin laporan\", lalu \"Salin laporan\". Tempel (paste) di Word atau Google Docs. " +
                "Laporan juga bisa dibagikan atau disimpan sebagai file .md."
        ),

        Entri(
            "lap_premium",
            listOf("laporan pakai ai", "premium itu apa", "ekspor word ai", "laporan otomatis ai", "bayar laporan", "file docx"),
            "Ekspor Word dengan AI (premium, Rp5.000 per laporan) sedang disiapkan. Nanti AI merapikan bahasa laporan dari data dan " +
                "tulisanmu, lalu menyusunnya menjadi file Word. Sementara itu, laporan lengkap bisa disalin gratis dari menu Laporan."
        ),

        Entri(
            "desibel",
            listOf("berapa desibel", "ukur desibel", "amplitudo dalam db", "seberapa keras bunyinya", "taraf intensitas", "alat ukur kebisingan"),
            "Buka Materi → Alat → Pengukur desibel. Angka dB bergerak langsung dari mikrofon, lengkap dengan min, rata-rata, maks, dan " +
                "pembanding (bisikan sekitar 30 dB, percakapan 60 dB). Rumusnya β = 10 log(I/I₀). Mikrofon HP belum dikalibrasi, jadi angkanya " +
                "perkiraan; ada pengaturan kalibrasi bila kamu punya sound level meter. Kenyaringan chirp juga ditulis dalam dB: 30% ≈ −10 dB, " +
                "60% ≈ −4 dB, 90% ≈ −1 dB dari skala penuh."
        ),

        Entri(
            "suara_gelo",
            listOf("ganti suara kak gelo", "ubah suara tutor", "suaranya terlalu cepat", "suara kak gelo aneh", "atur suara"),
            "Suara Kak Gelo sudah ditetapkan (suara bahasa Indonesia ke-6 di HP) supaya selalu sama, jadi tidak bisa diubah. " +
                "Kalau suaranya mengganggu, ketuk tombol \"Suara nyala\" di layar Kak Gelo untuk mematikannya; Kak Gelo tetap bergerak tanpa suara. " +
                "Kalau HP belum punya suara bahasa Indonesia, pasang lewat Pengaturan > Bahasa > Text-to-speech."
        ),

        Entri(
            "materi",
            listOf("mau belajar materi", "materi gelombang bunyi", "modul pembelajaran", "ada materinya", "latihan soal", "kuis",
                "rumus gelombang bunyi", "materi sma bunyi"),
            "Buka menu Materi. Ada tujuh bab materi gelombang bunyi SMA kelas XI: hakikat bunyi, cepat rambat, sifat bunyi (pemantulan, " +
                "pembiasan, difraksi, interferensi, pelayangan), dawai dan pipa organa, intensitas dan taraf intensitas, efek Doppler, serta " +
                "penerapan. Ditambah dua bab praktikum SonaLab. Tiap bab punya rumus, contoh soal berpembahasan, dan latihan soal yang langsung " +
                "dikoreksi. Ada juga Kumpulan rumus dan kuis 15 soal."
        ),

        Entri(
            "pengirim_penerima",
            listOf("mana pengirim dan penerima", "hp mana yang mengirim", "hp mana yang menerima", "pengirim penerima bunyi",
                "kenapa dua hp sama sama bunyi", "kenapa tidak satu pengirim satu penerima"),
            "Ada pengirim dan penerima, tetapi perannya bergantian. Tahap 1: HP 1 mengirim, HP 2 menerima. Tahap 2: HP 2 mengirim, " +
                "HP 1 menerima. Kalau hanya satu arah, penerima tidak tahu kapan bunyi dikirim karena jam kedua HP tidak sama. Dengan " +
                "bertukar peran, selisih jam muncul sekali plus dan sekali minus, sehingga hilang saat dijumlahkan: selang A + selang B = 2D/v. " +
                "Sonar dan radar juga bekerja sebagai pengirim sekaligus penerima (transceiver)."
        ),

        Entri(
            "banyak_hp",
            listOf("bisa pakai lebih dari dua hp", "pakai tiga hp", "hp pemancar lebih dari satu", "banyak hp sekaligus", "empat hp"),
            "Bisa, sampai empat HP: satu Pengirim dan tiga Penerima. Satu HP pilih Pengirim, tiap HP lain pilih Penerima lalu " +
                "menyambung ke Pengirim. Letakkan tiap Penerima di jarak berbeda dan isi jaraknya di HP Pengirim (langkah Suhu & jarak). " +
                "Satu kali Mulai menghasilkan satu titik data per Penerima. Semua HP harus memakai versi SonaLab yang sama."
        ),

        Entri(
            "variasi",
            listOf("variasi frekuensi", "ubah frekuensi bunyi", "kenyaringan bunyi", "apakah frekuensi mempengaruhi kecepatan",
                "bunyi keras lebih cepat", "durasi chirp"),
            "Di \"Variasi bunyi\" pada langkah Ukur di HP Pengirim, kamu bisa memilih frekuensi chirp, kenyaringan, dan durasi. Ubah satu hal " +
                "tiap seri pengukuran di beberapa jarak, lalu lihat Perbandingan variasi di layar Hasil. Menurut teori, kecepatan " +
                "bunyi di udara tidak bergantung pada frekuensi maupun kenyaringan, hanya pada suhu udara. Percobaan ini menguji hal itu."
        ),

        Entri(
            "tur",
            listOf("ulangi tur", "tur aplikasi", "tutorial aplikasi", "perkenalan fitur", "tunjukkan fitur aplikasi"),
            "Tentu! Aku akan mengajakmu berkeliling lagi: Materi, Praktikum (Pengirim dan Penerima), Hasil, Laporan, dan cara bertanya padaku."
        ),

        Entri(
            "sapaan",
            listOf("halo", "hai", "hi tutor", "selamat pagi", "hallo", "permisi"),
            "Halo! Aku Kak Gelo, tutor SonaLab. Tanyakan apa saja tentang percobaan ini, atau ketik \"pandu aku\" untuk langkah berikutnya."
        ),

        Entri(
            "terima_kasih",
            listOf("terima kasih", "makasih", "thanks", "mantap", "oke paham", "sip"),
            "Sama-sama! Kalau ada yang masih bingung, tanya saja."
        ),

        Entri(
            "pandu",
            listOf(
                "pandu aku", "langkah selanjutnya", "aku harus apa sekarang", "bantu aku", "lanjut",
                "sekarang ngapain", "apa yang harus dilakukan berikutnya", "tuntun aku", "bimbing aku",
                "habis ini ngapain", "terus selanjutnya apa", "next step apa",
            ),
            "", dinamis = true
        ),

        Entri(
            "status",
            listOf(
                "bagaimana hasil saya", "cek data saya", "apakah data saya sudah bagus", "evaluasi hasil saya",
                "nilai percobaan saya", "periksa hasil", "data ku sudah benar belum",
            ),
            "", dinamis = true
        ),
    )

    val daftar: List<Entri> = dasar.onEach { e ->
        META[e.id]?.let { m ->
            e.kategori = m.kategori
            e.judul = m.judul
            e.aksi = m.aksi
            e.terkait = m.terkait
        }
    }

    fun cari(id: String): Entri? = daftar.firstOrNull { it.id == id }
}
