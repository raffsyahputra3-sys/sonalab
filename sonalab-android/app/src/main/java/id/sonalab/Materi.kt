package id.sonalab

/**
 * Modul pembelajaran: Gelombang Bunyi dan Cepat Rambatnya (offline).
 * Isi murni data, ditampilkan oleh MainActivity. Angka contoh soal dihitung dari rumus yang sama
 * dengan aplikasi, supaya teks dan hitungan tidak pernah berbeda.
 */
object Materi {
    sealed class Blok {
        class Paragraf(val teks: String) : Blok()
        class Poin(val isi: List<String>) : Blok()
        class Persamaan(val rumus: String, val nama: String, val keterangan: List<Pair<String, String>> = emptyList()) : Blok()
        /** jenis: "gelombang" (partikel rapatan-regangan) | "tahap" (diagram pengirim-penerima) */
        class Ilustrasi(val jenis: String, val keterangan: String) : Blok()
        class Contoh(val soal: String, val pembahasan: String) : Blok()
        class Info(val judul: String, val teks: String, val aksiLabel: String? = null, val aksiKode: String? = null) : Blok()
        class Tabel(val kepala: List<String>, val baris: List<List<String>>) : Blok()
    }

    class Bab(val id: String, val nomor: Int, val judul: String, val ringkas: String, val menit: Int, val blok: List<Blok>)

    class Soal(val tanya: String, val opsi: List<String>, val benar: Int, val alasan: String)

    val TUJUAN = listOf(
        "Menjelaskan bunyi sebagai gelombang mekanik longitudinal.",
        "Menghitung cepat rambat bunyi dan menjelaskan pengaruh suhu.",
        "Menjelaskan metode pengirim–penerima bergantian untuk mengukur waktu tempuh.",
        "Menganalisis data dengan grafik, regresi linear, R², dan ralat.",
        "Merumuskan dan menguji hipotesis lewat percobaan dengan dua HP.",
    )

    private fun f(x: Double, d: Int) = Laporan.f(x, d)

    // angka contoh (dihitung, bukan diketik)
    private val v27 = Ranging.vTeori(27.0)
    private val v20 = Ranging.vTeori(20.0)
    private val dtA = 352.0
    private val dtB = -340.4
    private val dtContoh = dtA + dtB
    private val vContoh = 2 * 2.0 / (dtContoh / 1000.0)
    private const val B_CONTOH = 5.75
    private val vGradien = 2000.0 / B_CONTOH

    val BAB: List<Bab> = listOf(
        Bab(
            "gelombang", 1, "Gelombang Bunyi", "Rapatan, regangan, dan besaran gelombang", 5,
            listOf(
                Blok.Paragraf(
                    "Bunyi adalah gelombang mekanik longitudinal. Mekanik berarti bunyi membutuhkan medium (udara, air, atau zat padat) " +
                        "untuk merambat, sehingga bunyi tidak dapat merambat di ruang hampa. Longitudinal berarti partikel medium bergetar " +
                        "searah dengan arah rambatan gelombang."
                ),
                Blok.Ilustrasi("gelombang", "Partikel udara bergetar maju-mundur membentuk rapatan (padat) dan regangan (renggang) yang merambat."),
                Blok.Poin(
                    listOf(
                        "Rapatan: daerah tempat partikel berdesakan, tekanan lebih tinggi.",
                        "Regangan: daerah tempat partikel merenggang, tekanan lebih rendah.",
                        "Satu panjang gelombang (λ) = jarak satu rapatan ke rapatan berikutnya.",
                        "Frekuensi (f) = banyak getaran per detik. Telinga manusia mendengar sekitar 20 Hz sampai 20 kHz.",
                        "Amplitudo menentukan kenyaringan; frekuensi menentukan tinggi nada.",
                    )
                ),
                Blok.Persamaan(
                    "v = λ · f", "Hubungan cepat rambat, panjang gelombang, dan frekuensi",
                    listOf("v" to "cepat rambat (m/s)", "λ" to "panjang gelombang (m)", "f" to "frekuensi (Hz)"),
                ),
                Blok.Paragraf(
                    "Kenyaringan bunyi diukur dengan taraf intensitas dalam desibel (dB). Skalanya logaritmik: setiap naik 10 dB, " +
                        "intensitasnya 10 kali lipat. Bunyi 80 dB intensitasnya 100 kali bunyi 60 dB, bukan sekadar \"sedikit lebih keras\"."
                ),
                Blok.Persamaan(
                    "β = 10 · log(I / I₀)", "Taraf intensitas bunyi",
                    listOf("β" to "taraf intensitas (dB)", "I" to "intensitas bunyi (W/m²)", "I₀" to "10⁻¹² W/m² (ambang pendengaran)"),
                ),
                Blok.Tabel(
                    listOf("Sumber bunyi", "Taraf intensitas"),
                    Desibel.RUJUKAN.drop(1).map { listOf(it.contoh, "± ${it.db} dB") },
                ),
                Blok.Info(
                    "Ukur sendiri",
                    "Coba alat Pengukur desibel: ukur bisikan, percakapan, dan chirp SonaLab pada kenyaringan 30%, 60%, dan 90%. " +
                        "Mikrofon HP belum dikalibrasi, jadi angkanya perkiraan, tetapi perbedaannya tetap bisa dibandingkan.",
                    "Buka Pengukur desibel", "layar:desibel",
                ),
                Blok.Contoh(
                    "Percakapan biasa bertaraf intensitas 60 dB. Berapa intensitasnya?",
                    "60 = 10 · log(I / 10⁻¹²)  →  log(I / 10⁻¹²) = 6  →  I = 10⁶ × 10⁻¹² = 10⁻⁶ W/m².",
                ),
                Blok.Contoh(
                    "Chirp SonaLab dimulai dari nada 2 kHz. Jika cepat rambat bunyi ${f(v20, 1)} m/s, berapa panjang gelombangnya?",
                    "λ = v / f = ${f(v20, 1)} / 2000 = ${f(v20 / 2000, 3)} m ≈ ${f(v20 / 20, 1)} cm.",
                ),
            ),
        ),
        Bab(
            "cepat_rambat", 2, "Cepat Rambat Bunyi", "Medium, suhu, dan yang tidak berpengaruh", 6,
            listOf(
                Blok.Persamaan("v = s / t", "Definisi cepat rambat", listOf("s" to "jarak tempuh (m)", "t" to "waktu tempuh (s)")),
                Blok.Paragraf(
                    "Cepat rambat bunyi ditentukan oleh medium: makin rapat dan kaku mediumnya, umumnya makin cepat bunyi merambat."
                ),
                Blok.Tabel(
                    listOf("Medium (sekitar 20 °C)", "Cepat rambat"),
                    listOf(
                        listOf("Udara", "± ${f(v20, 0)} m/s"),
                        listOf("Air", "± 1.480 m/s"),
                        listOf("Baja", "± 5.900 m/s"),
                    ),
                ),
                Blok.Paragraf("Di udara, cepat rambat bunyi naik seiring suhu karena partikel udara bergerak lebih cepat:"),
                Blok.Persamaan(
                    "v = 331,3 · √(1 + T / 273,15)", "Cepat rambat bunyi di udara kering",
                    listOf("T" to "suhu udara (°C)", "331,3" to "cepat rambat pada 0 °C (m/s)"),
                ),
                Blok.Persamaan("v ≈ 331,3 + 0,606 · T", "Pendekatan linear (cukup teliti untuk 0–40 °C)"),
                Blok.Contoh(
                    "Berapa cepat rambat bunyi di udara pada suhu ruang 27 °C?",
                    "v = 331,3 × √(1 + 27 / 273,15) = 331,3 × √${f(1 + 27 / 273.15, 4)} = ${f(v27, 1)} m/s.\n" +
                        "Dengan pendekatan linear: 331,3 + 0,606 × 27 = ${f(331.3 + 0.606 * 27, 1)} m/s (hampir sama).",
                ),
                Blok.Info(
                    "Yang TIDAK memengaruhi cepat rambat",
                    "Frekuensi (tinggi nada), amplitudo (kenyaringan), dan durasi bunyi tidak mengubah cepat rambat di udara. " +
                        "Nada tinggi dan nada rendah dari satu lagu tiba di telingamu bersamaan. Ini bisa kamu uji dengan Variasi bunyi (hipotesis H5).",
                    "Coba variasi bunyi", "layar:ukur",
                ),
            ),
        ),
        Bab(
            "metode", 3, "Pengirim dan Penerima Bergantian", "Cara dua HP mengukur waktu tempuh", 7,
            listOf(
                Blok.Paragraf(
                    "Untuk menghitung v = s / t, kita perlu waktu tempuh bunyi. Masalahnya, jam di dua HP tidak pernah sama persis. " +
                        "Selisih jamnya bisa puluhan milidetik, padahal bunyi menempuh 1 m hanya dalam sekitar 3 milidetik. " +
                        "Jika satu HP hanya mengirim dan HP lain hanya menerima, penerima tidak tahu kapan bunyi dikirim."
                ),
                Blok.Paragraf("Solusinya: kedua HP bergantian menjadi pengirim dan penerima, dan masing-masing mengukur dengan jamnya sendiri."),
                Blok.Ilustrasi("tahap", "Tahap 1: HP A mengirim, HP B menerima. Tahap 2: HP B mengirim, HP A menerima."),
                Blok.Persamaan("Δt_A = T₀ + D / v", "Selang yang diukur HP A", listOf("T₀" to "selisih waktu kirim (termasuk selisih jam), tidak diketahui", "D" to "jarak kedua HP (m)")),
                Blok.Persamaan("Δt_B = D / v − T₀", "Selang yang diukur HP B"),
                Blok.Persamaan("Δt = Δt_A + Δt_B = 2D / v", "Dijumlahkan: T₀ hilang!"),
                Blok.Contoh(
                    "HP A mencatat Δt_A = +${f(dtA, 1)} ms dan HP B mencatat Δt_B = ${f(dtB, 1)} ms. Jarak kedua HP 2 m. Hitung v.",
                    "Δt = ${f(dtA, 1)} + (${f(dtB, 1)}) = ${f(dtContoh, 1)} ms = ${f(dtContoh / 1000, 4)} s.\n" +
                        "v = 2D / Δt = 2 × 2 / ${f(dtContoh / 1000, 4)} = ${f(vContoh, 1)} m/s.\n" +
                        "Perhatikan: angka 352 dan −340 sendiri tidak bermakna (mengandung selisih jam), tetapi jumlahnya bermakna.",
                ),
                Blok.Paragraf(
                    "Bunyi yang dipakai adalah chirp: nada pendek yang frekuensinya menyapu (misalnya 2 → 6 kHz). Aplikasi mencocokkan " +
                        "rekaman dengan pola chirp (korelasi) sehingga saat tibanya bisa ditentukan sampai puluhan mikrodetik."
                ),
                Blok.Info(
                    "Mirip sonar dan radar",
                    "Sonar dan radar juga bekerja sebagai pengirim sekaligus penerima (transceiver): memancarkan sinyal lalu menangkap " +
                        "pantulannya, dan jarak dihitung dari waktu bolak-balik. Lihat juga bab Penerapan.",
                ),
            ),
        ),
        Bab(
            "analisis", 4, "Analisis Data", "Grafik, gradien, R², dan ralat", 7,
            listOf(
                Blok.Paragraf(
                    "Satu pengukuran saja belum cukup: di dalam HP ada jarak kecil antara speaker dan mikrofon yang ikut terukur. " +
                        "Karena itu Δt diukur di beberapa jarak, lalu dibuat grafik Δt terhadap D."
                ),
                Blok.Persamaan(
                    "Δt = a + b · D", "Model garis lurus (regresi linear)",
                    listOf("b" to "gradien (ms/m)", "a" to "intersep (ms): koreksi geometri speaker–mikrofon"),
                ),
                Blok.Persamaan("v = 2000 / b", "Cepat rambat dari gradien (b dalam ms/m)"),
                Blok.Persamaan("Δv = v · (Δb / b)", "Ketidakpastian (ralat) v"),
                Blok.Persamaan("R² = 1 − SS_res / SS_tot", "Kelinearan grafik: makin mendekati 1, makin lurus"),
                Blok.Persamaan("galat = |v − v_teori| / v_teori × 100%", "Perbandingan dengan teori"),
                Blok.Contoh(
                    "Dari grafik diperoleh gradien b = ${f(B_CONTOH, 2)} ms/m. Suhu ruang 27 °C. Hitung v dan galatnya.",
                    "v = 2000 / ${f(B_CONTOH, 2)} = ${f(vGradien, 1)} m/s.\n" +
                        "v teori (27 °C) = ${f(v27, 1)} m/s.\n" +
                        "Galat = |${f(vGradien, 1)} − ${f(v27, 1)}| / ${f(v27, 1)} × 100% = ${f(kotak(vGradien, v27), 2)}%.",
                ),
                Blok.Info(
                    "Membaca R²",
                    "R² ≥ 0,99: titik hampir segaris, data baik. R² lebih kecil: ada titik yang salah ukur. Hapus titik yang menyimpang di layar Hasil lalu ukur ulang jarak itu.",
                    "Buka Hasil", "layar:hasil",
                ),
            ),
        ),
        Bab(
            "hipotesis", 5, "Hipotesis dan Variabel", "Apa yang diuji dalam praktikum ini", 4,
            listOf(
                Blok.Tabel(
                    listOf("Kode", "Hipotesis", "Diterima bila"),
                    listOf(
                        listOf("H1", "Δt berbanding lurus dengan D", "R² ≥ 0,99"),
                        listOf("H2", "v tidak bergantung pada jarak", "v tiap titik sama dalam ralat"),
                        listOf("H3", "v sesuai teori pada suhu ruang", "galat ≤ 3%"),
                        listOf("H4", "v naik ± 0,6 m/s per °C", "selisih antar-suhu sesuai"),
                        listOf("H5", "v tidak bergantung frekuensi, kenyaringan, durasi", "v antar-kelompok sama dalam ralat"),
                    ),
                ),
                Blok.Poin(
                    listOf(
                        "Variabel bebas: jarak D (H4: suhu, H5: frekuensi/kenyaringan/durasi).",
                        "Variabel terikat: waktu tempuh dua arah Δt, lalu v.",
                        "Variabel kontrol: suhu selama satu seri, tinggi dan arah HP, ruangan hening, volume media, satu variasi per seri.",
                    )
                ),
                Blok.Info(
                    "Siap mencoba?",
                    "Siapkan dua HP, sambungkan lewat Bluetooth, lalu ukur di 4–6 jarak berbeda. Hasilnya langsung bisa disusun jadi laporan.",
                    "Mulai praktikum", "layar:siapkan",
                ),
            ),
        ),
        Bab(
            "penerapan", 6, "Penerapan dalam Kehidupan", "Sonar, USG, kelelawar, dan batasnya", 4,
            listOf(
                Blok.Poin(
                    listOf(
                        "Sonar kapal: memancarkan bunyi ke dalam air lalu menangkap pantulan dari dasar laut atau ikan. Kedalaman = v × t / 2.",
                        "USG (ultrasonografi): gelombang ultrasonik berfrekuensi jutaan Hz untuk melihat organ dalam tubuh.",
                        "Kelelawar dan lumba-lumba: ekolokasi, menentukan jarak mangsa dari waktu gema.",
                        "Sensor parkir mobil: ultrasonik mengukur jarak ke penghalang.",
                        "Radar: prinsipnya sama (waktu bolak-balik), tetapi memakai gelombang elektromagnetik, bukan bunyi.",
                    )
                ),
                Blok.Persamaan("d = v · t / 2", "Jarak dari waktu gema (pergi-pulang dibagi dua)"),
                Blok.Contoh(
                    "Sonar kapal menerima gema 0,8 s setelah memancarkan bunyi. Cepat rambat bunyi di air laut 1.500 m/s. Berapa kedalaman laut?",
                    "d = v × t / 2 = 1.500 × 0,8 / 2 = 600 m.",
                ),
                Blok.Info(
                    "Bisakah HP mengukur kedalaman air?",
                    "Tidak. Sekitar 99,9% energi bunyi dari udara dipantulkan oleh permukaan air karena perbedaan impedansi akustik yang besar, " +
                        "jadi bunyi HP hampir tidak masuk ke air. Sonar sungguhan memakai transduser yang dicelupkan ke air. " +
                        "HP masih bisa mengukur jarak di udara, misalnya ke permukaan air sumur.",
                ),
            ),
        ),
    )

    private fun kotak(a: Double, b: Double) = kotlin.math.abs(a - b) / b * 100

    val KUIS: List<Soal> = listOf(
        Soal("Bunyi termasuk gelombang…", listOf("Transversal elektromagnetik", "Longitudinal mekanik", "Transversal mekanik", "Longitudinal elektromagnetik"), 1,
            "Bunyi butuh medium (mekanik) dan partikelnya bergetar searah rambatan (longitudinal)."),
        Soal("Bunyi tidak dapat merambat di…", listOf("Air", "Baja", "Ruang hampa", "Udara"), 2,
            "Tanpa partikel medium, tidak ada yang bisa bergetar meneruskan bunyi."),
        Soal("Jika suhu udara naik, cepat rambat bunyi…", listOf("Naik", "Turun", "Tetap", "Menjadi nol"), 0,
            "v = 331,3 √(1 + T/273,15): makin tinggi T, makin besar v (sekitar 0,6 m/s per °C)."),
        Soal("Bunyi 3.400 Hz merambat dengan kecepatan 340 m/s. Panjang gelombangnya…", listOf("0,01 m", "0,1 m", "1 m", "10 m"), 1,
            "λ = v / f = 340 / 3.400 = 0,1 m."),
        Soal("Mengapa kedua HP harus bergantian menjadi pengirim dan penerima?",
            listOf("Agar bunyinya lebih keras", "Agar selisih jam kedua HP saling menghapus", "Agar Bluetooth tidak terputus", "Agar frekuensinya berubah"), 1,
            "Δt_A = T₀ + D/v dan Δt_B = D/v − T₀. Saat dijumlahkan, T₀ (termasuk selisih jam) hilang."),
        Soal("Δt_A = 352,0 ms, Δt_B = −340,4 ms, jarak 2 m. Cepat rambat bunyi…", listOf("172,4 m/s", "344,8 m/s", "689,7 m/s", "3.448 m/s"), 1,
            "Δt = 11,6 ms = 0,0116 s, v = 2D/Δt = 4 / 0,0116 = 344,8 m/s."),
        Soal("Gradien grafik Δt terhadap D adalah 5,75 ms/m. Cepat rambat bunyi…", listOf("173,9 m/s", "347,8 m/s", "575,0 m/s", "695,7 m/s"), 1,
            "v = 2000 / b = 2000 / 5,75 = 347,8 m/s."),
        Soal("Nilai R² = 0,92 pada grafik menunjukkan…", listOf("Data sangat baik", "Ada titik yang menyimpang, grafik kurang lurus", "Cepat rambat bunyi 92%", "Suhu terlalu tinggi"), 1,
            "R² mengukur kelinearan. Di bawah 0,99 berarti ada titik yang perlu dicek atau diukur ulang."),
        Soal("Nada 8 kHz dan 2 kHz merambat di udara yang sama. Kecepatannya…", listOf("8 kHz lebih cepat", "2 kHz lebih cepat", "Sama", "Tergantung kenyaringan"), 2,
            "Cepat rambat bunyi di udara ditentukan medium dan suhu, bukan frekuensi (hipotesis H5)."),
        Soal("Intersep (a) pada grafik Δt = a + bD mewakili…", listOf("Cepat rambat bunyi", "Suhu ruangan", "Jarak speaker–mikrofon di dalam HP (koreksi geometri)", "Frekuensi chirp"), 2,
            "Intersep menampung jarak kecil speaker–mikrofon yang ikut terukur; karena itu v diambil dari gradien, bukan dari satu titik."),
    )
}
