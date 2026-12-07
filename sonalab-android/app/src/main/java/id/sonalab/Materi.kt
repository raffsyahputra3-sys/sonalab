package id.sonalab

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Modul pembelajaran: Gelombang Bunyi (Fisika SMA kelas XI, KD 3.10 K13 / Kurikulum Merdeka fase F),
 * ditambah dua bab khusus praktikum SonaLab. Isi murni data, ditampilkan oleh MainActivity.
 * Angka di contoh soal & latihan dihitung dari rumus yang sama, supaya teks dan hitungan tidak pernah berbeda.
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
        /** Latihan pilihan ganda di dalam bab: langsung dikoreksi dan dibahas. */
        class Latihan(val soal: String, val opsi: List<String>, val benar: Int, val pembahasan: String) : Blok()
        /** Subjudul di dalam bab. */
        class Sub(val judul: String) : Blok()
    }

    class Bab(val id: String, val nomor: Int, val judul: String, val ringkas: String, val menit: Int, val blok: List<Blok>, val praktikum: Boolean = false) {
        val latihan get() = blok.filterIsInstance<Blok.Latihan>()
        val rumus get() = blok.filterIsInstance<Blok.Persamaan>()
    }

    class Soal(val tanya: String, val opsi: List<String>, val benar: Int, val alasan: String)

    val TUJUAN = listOf(
        "Menjelaskan bunyi sebagai gelombang mekanik longitudinal beserta besaran-besarannya.",
        "Menghitung cepat rambat bunyi di zat padat, cair, dan gas, termasuk pengaruh suhu.",
        "Menjelaskan sifat bunyi: pemantulan, pembiasan, difraksi, interferensi, dan pelayangan.",
        "Menghitung frekuensi nada pada dawai dan pipa organa.",
        "Menghitung intensitas dan taraf intensitas bunyi.",
        "Menganalisis perubahan frekuensi karena efek Doppler.",
        "Melakukan percobaan cepat rambat bunyi dengan dua HP dan menganalisis datanya.",
    )

    fun f(x: Double, d: Int) = Laporan.f(x, d)
    private fun log10(x: Double) = kotlin.math.log10(x)

    // ---------- angka contoh & latihan (dihitung, bukan diketik) ----------
    private val v20 = Ranging.vTeori(20.0)
    private val v27 = Ranging.vTeori(27.0)
    // gas: v = √(γRT/M), udara 27 °C
    private val vGas = sqrt(1.4 * 8.314 * 300.0 / 0.029)
    // dawai
    private val vDawai = sqrt(100.0 / 0.01)
    // metode SonaLab
    private const val DT_A = 352.0
    private const val DT_B = -340.4
    private val vMetode = 2 * 2.0 / ((DT_A + DT_B) / 1000.0)
    private const val B_CONTOH = 5.75
    private val vGradien = 2000.0 / B_CONTOH
    // Doppler
    private fun doppler(fs: Double, vp: Double, vs: Double, v: Double = 340.0) = (v + vp) / (v - vs) * fs
    // taraf intensitas
    private fun ti(i: Double) = 10 * log10(i / 1e-12)

    /** Nilai kunci yang diperiksa tes (jawaban latihan & kuis harus sama dengan hitungan ini). */
    object Kunci {
        val lambda680 = 340.0 / 680.0                     // 0,5 m
        val periode500ms = 1000.0 / 500.0                 // 2 ms
        val f170 = 340.0 / 2.0                            // 170 Hz
        val vBaja = sqrt(2e11 / 8000.0)                   // 5000 m/s
        val vAir = sqrt(2.25e9 / 1000.0)                  // 1500 m/s
        val vGas27 = sqrt(1.4 * 8.314 * 300.0 / 0.029)    // 347,0 m/s
        val v15 = 331.0 + 0.6 * 15                        // 340 m/s
        val petir3s = 340.0 * 3                           // 1020 m
        val gemaTebing = 340.0 * 1.5 / 2                  // 255 m
        val dawaiF0 = sqrt(100.0 / 0.01) / (2 * 1.0)      // 50 Hz
        val pipaTertutupF0 = 340.0 / (4 * 0.34)           // 250 Hz
        val pipaTerbukaF0 = 340.0 / (2 * 0.50)            // 340 Hz
        val tabungV = 512.0 * 2 * (0.500 - 0.165)         // 343,0 m/s
        val ti100Sumber = 40 + 10 * log10(100.0)          // 60 dB
        val tiJarak20 = 90 - 20 * log10(20.0 / 2.0)       // 70 dB
        val speakerTI = ti(4 * Math.PI / (4 * Math.PI * 10.0 * 10.0)) // 100 dB
        val dopplerMendekat = doppler(680.0, 0.0, 20.0)   // 722,5 Hz
        val dopplerMenjauh = doppler(680.0, 0.0, -20.0)   // 642,2 Hz
        val dopplerPendengar = doppler(1000.0, 17.0, 0.0) // 1050 Hz
        val dopplerKereta = doppler(400.0, 0.0, 40.0)     // 453,3 Hz
        val sonar06 = 1500.0 * 0.6 / 2                    // 450 m
        val vMetode = 2 * 2.0 / ((352.0 - 340.4) / 1000.0)// 344,8 m/s
        val vGradien = 2000.0 / 5.75                      // 347,8 m/s
    }

    val BAB: List<Bab> = listOf(
        // =====================================================================================
        Bab(
            "bunyi", 1, "Hakikat Gelombang Bunyi", "Rapatan, regangan, frekuensi, dan jenis bunyi", 6,
            listOf(
                Blok.Paragraf(
                    "Coba sentuh lehermu sambil bersuara \"aaa\". Terasa bergetar, kan? Semua bunyi berasal dari benda yang bergetar. " +
                        "Getaran itu mendorong partikel udara di sekitarnya, partikel itu mendorong tetangganya, begitu seterusnya sampai ke telinga."
                ),
                Blok.Paragraf(
                    "Karena butuh partikel sebagai perantara, bunyi disebut gelombang mekanik: bunyi tidak bisa merambat di ruang hampa " +
                        "(di luar angkasa tidak ada suara). Partikel udara bergetar maju-mundur searah rambatan, jadi bunyi juga disebut " +
                        "gelombang longitudinal, seperti slinki yang didorong-tarik."
                ),
                Blok.Ilustrasi("gelombang", "Partikel udara bergetar maju-mundur membentuk rapatan (padat) dan regangan (renggang) yang merambat."),
                Blok.Poin(
                    listOf(
                        "Rapatan: daerah partikel berdesakan, tekanan lebih tinggi.",
                        "Regangan: daerah partikel merenggang, tekanan lebih rendah.",
                        "Panjang gelombang (λ): jarak satu rapatan ke rapatan berikutnya (satu rapatan + satu regangan).",
                        "Frekuensi (f): banyak getaran tiap detik, satuannya hertz (Hz). Periode (T): waktu satu getaran.",
                    )
                ),
                Blok.Persamaan(
                    "v = λ \\cdot f", "Cepat rambat, panjang gelombang, frekuensi",
                    listOf("v" to "cepat rambat (m/s)", "λ" to "panjang gelombang (m)", "f" to "frekuensi (Hz)"),
                ),
                Blok.Persamaan("T = \\frac{1}{f}", "Periode", listOf("T" to "periode (s)")),
                Blok.Sub("Tiga ciri bunyi"),
                Blok.Tabel(
                    listOf("Yang kita dengar", "Ditentukan oleh"),
                    listOf(
                        listOf("Tinggi-rendah nada", "Frekuensi: makin besar f, nada makin tinggi"),
                        listOf("Kuat-lemah (keras-pelan)", "Amplitudo: makin besar simpangan, makin keras"),
                        listOf("Warna bunyi (timbre)", "Bentuk gelombang/harmonik: gitar dan piano bernada sama tetap terdengar beda"),
                    ),
                ),
                Blok.Sub("Jenis bunyi menurut frekuensi"),
                Blok.Tabel(
                    listOf("Jenis", "Frekuensi", "Contoh pendengar"),
                    listOf(
                        listOf("Infrasonik", "< 20 Hz", "Gajah, paus; getaran gempa"),
                        listOf("Audiosonik", "20 Hz – 20 kHz", "Manusia"),
                        listOf("Ultrasonik", "> 20 kHz", "Kelelawar, lumba-lumba, anjing"),
                    ),
                ),
                Blok.Contoh(
                    "Bunyi berfrekuensi 680 Hz merambat di udara dengan kecepatan 340 m/s. Berapa panjang gelombangnya?",
                    "Diketahui f = 680 Hz, v = 340 m/s.\nλ = v / f = 340 / 680 = ${f(Kunci.lambda680, 1)} m.",
                ),
                Blok.Contoh(
                    "Chirp SonaLab dimulai dari nada 2 kHz. Jika cepat rambat bunyi ${f(v20, 1)} m/s, berapa panjang gelombangnya?",
                    "λ = v / f = ${f(v20, 1)} / 2000 = ${f(v20 / 2000, 3)} m ≈ ${f(v20 / 20, 1)} cm. Kira-kira sepanjang pensil.",
                ),
                Blok.Info(
                    "Ingat!",
                    "Frekuensi ditentukan oleh sumber bunyi dan tidak berubah saat bunyi berpindah medium. Yang berubah adalah cepat rambat dan panjang gelombangnya.",
                ),
                Blok.Latihan("Periode bunyi berfrekuensi 500 Hz adalah…", listOf("0,2 ms", "2 ms", "20 ms", "500 ms"), 1,
                    "T = 1/f = 1/500 s = 0,002 s = ${f(Kunci.periode500ms, 0)} ms."),
                Blok.Latihan("Kelelawar memancarkan bunyi 50 kHz. Bunyi ini termasuk…", listOf("Infrasonik", "Audiosonik", "Ultrasonik", "Gelombang elektromagnetik"), 2,
                    "50 kHz = 50.000 Hz, di atas 20.000 Hz, jadi ultrasonik. Manusia tidak bisa mendengarnya."),
                Blok.Latihan("Bunyi dengan panjang gelombang 2 m merambat 340 m/s. Frekuensinya…", listOf("170 Hz", "340 Hz", "680 Hz", "0,006 Hz"), 0,
                    "f = v/λ = 340/2 = ${f(Kunci.f170, 0)} Hz."),
            ),
        ),
        // =====================================================================================
        Bab(
            "cepat_rambat", 2, "Cepat Rambat Bunyi", "Di zat padat, cair, gas, dan pengaruh suhu", 8,
            listOf(
                Blok.Paragraf(
                    "Pernah melihat kilat dulu baru mendengar gunturnya? Itu karena cahaya jauh lebih cepat daripada bunyi. " +
                        "Bunyi di udara \"hanya\" sekitar 340 m/s, kira-kira 1.200 km/jam."
                ),
                Blok.Persamaan("v = \\frac{s}{t}", "Cepat rambat", listOf("s" to "jarak tempuh (m)", "t" to "waktu tempuh (s)")),
                Blok.Paragraf(
                    "Cepat rambat bunyi bergantung pada mediumnya. Makin kaku (sulit dimampatkan) medium itu, makin cepat bunyi merambat. " +
                        "Itulah sebabnya bunyi paling cepat di zat padat, lalu cair, lalu gas."
                ),
                Blok.Tabel(
                    listOf("Medium (± 20 °C)", "Cepat rambat"),
                    listOf(listOf("Udara", "± ${f(v20, 0)} m/s"), listOf("Air", "± 1.480 m/s"), listOf("Baja", "± 5.900 m/s")),
                ),
                Blok.Persamaan("v = \\sqrt{\\frac{E}{ρ}}", "Zat padat", listOf("E" to "modulus Young (Pa)", "ρ" to "massa jenis (kg/m³)")),
                Blok.Persamaan("v = \\sqrt{\\frac{B}{ρ}}", "Zat cair", listOf("B" to "modulus Bulk (Pa)")),
                Blok.Persamaan("v = \\sqrt{\\frac{γ R T}{M}}", "Gas",
                    listOf("γ" to "konstanta Laplace (udara 1,4)", "R" to "8,314 J/(mol·K)", "T" to "suhu mutlak (K)", "M" to "massa molar (kg/mol), udara 0,029")),
                Blok.Paragraf("Untuk udara sehari-hari, cukup pakai rumus praktis berikut. Tiap naik 1 °C, bunyi lebih cepat sekitar 0,6 m/s:"),
                Blok.Persamaan("v ≈ 331 + 0,6 \\cdot T", "Udara pada suhu T (°C)"),
                Blok.Persamaan("v = 331,3 \\cdot \\sqrt{1 + \\frac{T}{273,15}}", "Rumus lebih teliti (dipakai SonaLab sebagai v teori)"),
                Blok.Contoh(
                    "Baja memiliki modulus Young 2 × 10¹¹ Pa dan massa jenis 8.000 kg/m³. Hitung cepat rambat bunyi di baja.",
                    "v = √(E/ρ) = √(2 × 10¹¹ / 8.000) = √(2,5 × 10⁷) = ${f(Kunci.vBaja, 0)} m/s.",
                ),
                Blok.Contoh(
                    "Modulus Bulk air 2,25 × 10⁹ Pa dan massa jenisnya 1.000 kg/m³. Berapa cepat rambat bunyi di air?",
                    "v = √(B/ρ) = √(2,25 × 10⁹ / 1.000) = √(2,25 × 10⁶) = ${f(Kunci.vAir, 0)} m/s.",
                ),
                Blok.Contoh(
                    "Hitung cepat rambat bunyi di udara bersuhu 27 °C (γ = 1,4; R = 8,314 J/mol·K; M = 0,029 kg/mol).",
                    "T = 27 + 273 = 300 K.\nv = √(γRT/M) = √(1,4 × 8,314 × 300 / 0,029) = √${f(1.4 * 8.314 * 300 / 0.029, 0)} = ${f(vGas, 1)} m/s.\n" +
                        "Bandingkan: 331,3 × √(1 + 27/273,15) = ${f(v27, 1)} m/s. Hasilnya hampir sama.",
                ),
                Blok.Info(
                    "Yang TIDAK memengaruhi cepat rambat",
                    "Frekuensi (tinggi nada), amplitudo (keras-pelan), dan durasi bunyi tidak mengubah cepat rambat di udara. " +
                        "Nada tinggi dan rendah dari satu lagu tiba di telingamu bersamaan. Kamu bisa membuktikannya dengan Variasi bunyi (hipotesis H5).",
                    "Coba di Praktikum", "layar:praktikum",
                ),
                Blok.Latihan("Kilat terlihat, lalu guntur terdengar 3 detik kemudian. Jika v bunyi 340 m/s, jarak petir sekitar…",
                    listOf("113 m", "340 m", "1.020 m", "2.040 m"), 2,
                    "Cahaya tiba hampir seketika, jadi t = 3 s adalah waktu tempuh bunyi. s = v · t = 340 × 3 = ${f(Kunci.petir3s, 0)} m."),
                Blok.Latihan("Cepat rambat bunyi di udara bersuhu 15 °C (rumus praktis) adalah…", listOf("331 m/s", "340 m/s", "346 m/s", "355 m/s"), 1,
                    "v ≈ 331 + 0,6 × 15 = 331 + 9 = ${f(Kunci.v15, 0)} m/s."),
                Blok.Latihan("Bunyi merambat paling cepat di…", listOf("Udara", "Air", "Baja", "Ruang hampa"), 2,
                    "Baja paling kaku sehingga getaran diteruskan paling cepat. Di ruang hampa bunyi justru tidak bisa merambat."),
            ),
        ),
        // =====================================================================================
        Bab(
            "sifat", 3, "Sifat-sifat Bunyi", "Pemantulan, pembiasan, difraksi, interferensi, pelayangan", 7,
            listOf(
                Blok.Sub("1. Pemantulan"),
                Blok.Paragraf(
                    "Bunyi memantul bila mengenai permukaan keras. Bila pantulan terdengar setelah bunyi asli selesai, namanya gema " +
                        "(misalnya berteriak di depan tebing). Bila pantulan datang hampir bersamaan sehingga bunyi asli jadi tidak jelas, " +
                        "namanya gaung atau kerdam. Itulah sebabnya dinding studio dan bioskop dilapisi bahan peredam."
                ),
                Blok.Persamaan("d = \\frac{v \\cdot t}{2}", "Jarak dinding pemantul", listOf("t" to "waktu dari bunyi dikirim sampai pantulan kembali (s)", "2" to "karena bunyi pergi lalu pulang")),
                Blok.Sub("2. Pembiasan"),
                Blok.Paragraf(
                    "Bunyi berbelok saat melewati udara yang suhunya berbeda. Pada malam hari udara dekat tanah lebih dingin daripada udara di atasnya, " +
                        "sehingga bunyi dibelokkan kembali ke bawah. Akibatnya suara dari jauh (misalnya kereta) terdengar lebih jelas di malam hari."
                ),
                Blok.Sub("3. Difraksi"),
                Blok.Paragraf(
                    "Bunyi bisa melentur melewati celah atau tepi penghalang. Karena panjang gelombang bunyi cukup besar (puluhan cm sampai meter), " +
                        "kamu tetap bisa mendengar orang berbicara di balik tembok atau dari ruangan sebelah meski tidak melihatnya."
                ),
                Blok.Sub("4. Interferensi"),
                Blok.Paragraf(
                    "Bila dua bunyi sefrekuensi bertemu, keduanya bisa saling menguatkan (konstruktif, terdengar keras) atau saling melemahkan " +
                        "(destruktif, terdengar pelan). Hasilnya bergantung pada selisih jarak tempuh Δs dari kedua sumber. Headphone peredam bising " +
                        "memanfaatkan interferensi destruktif."
                ),
                Blok.Persamaan("Δs = n \\cdot λ", "Interferensi konstruktif (menguat)", listOf("n" to "0, 1, 2, …")),
                Blok.Persamaan("Δs = (n + \\frac{1}{2}) \\cdot λ", "Interferensi destruktif (melemah)"),
                Blok.Sub("5. Pelayangan"),
                Blok.Paragraf(
                    "Dua bunyi yang frekuensinya sedikit berbeda menghasilkan bunyi yang keras-pelan bergantian, seperti \"wuuung-wuuung\". " +
                        "Satu kali keras-pelan disebut satu layangan. Pemain gitar memakai pelayangan untuk menyetem senar."
                ),
                Blok.Persamaan("f_L = |f_1 − f_2|", "Frekuensi pelayangan", listOf("f_L" to "banyak layangan tiap detik (Hz)")),
                Blok.Contoh(
                    "Dua garpu tala bergetar bersamaan dengan frekuensi 440 Hz dan 444 Hz. Berapa frekuensi pelayangannya?",
                    "f_L = |440 − 444| = 4 Hz. Artinya terdengar 4 kali keras-pelan setiap detik.",
                ),
                Blok.Contoh(
                    "Dua speaker sefase berbunyi 680 Hz (v = 340 m/s). Seorang pendengar berjarak 3,00 m dari speaker A dan 3,25 m dari speaker B. " +
                        "Bunyi terdengar menguat atau melemah?",
                    "λ = 340/680 = 0,5 m. Δs = 3,25 − 3,00 = 0,25 m = ½ λ.\nKarena Δs = (0 + ½)λ, terjadi interferensi destruktif: bunyi terdengar melemah.",
                ),
                Blok.Latihan("Garpu tala 256 Hz dan 260 Hz dibunyikan bersamaan. Banyak layangan yang terdengar dalam 5 detik adalah…",
                    listOf("4", "5", "20", "516"), 2,
                    "f_L = |256 − 260| = 4 layangan per detik. Dalam 5 detik: 4 × 5 = 20 layangan."),
                Blok.Latihan("Suara kereta dari jauh lebih jelas terdengar pada malam hari. Peristiwa ini disebabkan…",
                    listOf("Pemantulan bunyi", "Pembiasan bunyi", "Difraksi bunyi", "Pelayangan bunyi"), 1,
                    "Udara dekat tanah lebih dingin di malam hari, sehingga bunyi dibiaskan (dibelokkan) kembali ke arah tanah."),
                Blok.Latihan("Seseorang berteriak di depan tebing dan mendengar gema 1,5 s kemudian (v = 340 m/s). Jarak tebing adalah…",
                    listOf("127,5 m", "255 m", "340 m", "510 m"), 1,
                    "d = v · t / 2 = 340 × 1,5 / 2 = ${f(Kunci.gemaTebing, 0)} m. Ingat dibagi 2 karena bunyi pergi dan pulang."),
            ),
        ),
        // =====================================================================================
        Bab(
            "sumber", 4, "Dawai dan Pipa Organa", "Nada dasar, nada atas, dan resonansi", 9,
            listOf(
                Blok.Paragraf(
                    "Gitar, biola, seruling, dan pianika menghasilkan nada tertentu karena di dalamnya terbentuk gelombang stasioner (gelombang diam). " +
                        "Nada terendah disebut nada dasar (f₀), lalu nada atas ke-1 (f₁), nada atas ke-2 (f₂), dan seterusnya."
                ),
                Blok.Sub("Dawai (senar)"),
                Blok.Paragraf("Kedua ujung senar terikat. Makin tegang dan makin ringan senar, makin cepat gelombangnya, sehingga nadanya makin tinggi."),
                Blok.Persamaan("v = \\sqrt{\\frac{F}{μ}}", "Cepat rambat gelombang pada dawai",
                    listOf("F" to "tegangan dawai (N)", "μ" to "massa per panjang = m/L (kg/m)")),
                Blok.Persamaan("f_n = (n + 1) \\frac{v}{2L}", "Frekuensi dawai",
                    listOf("n" to "0 = nada dasar, 1 = nada atas ke-1, …", "L" to "panjang dawai (m)")),
                Blok.Paragraf("Perbandingan f₀ : f₁ : f₂ = 1 : 2 : 3."),
                Blok.Sub("Pipa organa terbuka"),
                Blok.Paragraf("Kedua ujung pipa terbuka (seperti seruling). Polanya sama dengan dawai:"),
                Blok.Persamaan("f_n = (n + 1) \\frac{v}{2L}", "Pipa organa terbuka", listOf("v" to "cepat rambat bunyi di udara (m/s)")),
                Blok.Paragraf("Perbandingan f₀ : f₁ : f₂ = 1 : 2 : 3."),
                Blok.Sub("Pipa organa tertutup"),
                Blok.Paragraf("Satu ujung tertutup (seperti botol yang ditiup). Hanya harmonik ganjil yang muncul:"),
                Blok.Persamaan("f_n = (2n + 1) \\frac{v}{4L}", "Pipa organa tertutup"),
                Blok.Paragraf("Perbandingan f₀ : f₁ : f₂ = 1 : 3 : 5."),
                Blok.Sub("Resonansi kolom udara"),
                Blok.Paragraf(
                    "Resonansi adalah ikut bergetarnya benda karena frekuensinya sama dengan sumber getar. Di sekolah, cepat rambat bunyi sering " +
                        "diukur dengan tabung resonansi: garpu tala didekatkan ke tabung berisi air, lalu panjang kolom udara diubah sampai bunyi terdengar paling keras."
                ),
                Blok.Persamaan("L_n = (2n + 1) \\frac{λ}{4}", "Panjang kolom udara saat resonansi", listOf("n" to "0 = resonansi pertama, 1 = kedua, …")),
                Blok.Persamaan("λ = 2 (L_1 − L_0)", "Panjang gelombang dari dua resonansi berurutan"),
                Blok.Contoh(
                    "Dawai sepanjang 1 m diberi tegangan 100 N. Massa per panjangnya 0,01 kg/m. Hitung frekuensi nada dasarnya.",
                    "v = √(F/μ) = √(100 / 0,01) = √10.000 = ${f(vDawai, 0)} m/s.\nf₀ = v / 2L = 100 / (2 × 1) = ${f(Kunci.dawaiF0, 0)} Hz.",
                ),
                Blok.Contoh(
                    "Pipa organa tertutup panjangnya 34 cm (v = 340 m/s). Tentukan nada dasar dan nada atas pertamanya.",
                    "f₀ = v / 4L = 340 / (4 × 0,34) = ${f(Kunci.pipaTertutupF0, 0)} Hz.\nf₁ = 3 × f₀ = ${f(3 * Kunci.pipaTertutupF0, 0)} Hz.",
                ),
                Blok.Contoh(
                    "Percobaan tabung resonansi memakai garpu tala 512 Hz. Resonansi pertama pada kolom udara 16,5 cm dan resonansi kedua pada 50,0 cm. " +
                        "Hitung cepat rambat bunyi.",
                    "λ = 2 × (50,0 − 16,5) cm = 67 cm = 0,67 m.\nv = f · λ = 512 × 0,67 = ${f(Kunci.tabungV, 1)} m/s.\n" +
                        "Cara ini mirip SonaLab: sama-sama mengandalkan selisih dua pengukuran, sehingga kesalahan di ujung tabung ikut hilang.",
                ),
                Blok.Latihan("Pipa organa terbuka sepanjang 50 cm, v = 340 m/s. Frekuensi nada dasarnya…",
                    listOf("170 Hz", "340 Hz", "680 Hz", "1.360 Hz"), 1,
                    "f₀ = v / 2L = 340 / (2 × 0,5) = ${f(Kunci.pipaTerbukaF0, 0)} Hz."),
                Blok.Latihan("Nada dasar sebuah dawai 200 Hz. Frekuensi nada atas keduanya adalah…",
                    listOf("400 Hz", "600 Hz", "800 Hz", "1.000 Hz"), 1,
                    "Pada dawai f₀ : f₁ : f₂ = 1 : 2 : 3, jadi f₂ = 3 × 200 = 600 Hz."),
                Blok.Latihan("Tegangan dawai dijadikan 4 kali semula (panjang & massa tetap). Frekuensinya menjadi…",
                    listOf("Tetap", "2 kali", "4 kali", "16 kali"), 1,
                    "f sebanding dengan v = √(F/μ). Jika F jadi 4×, v jadi √4 = 2×, sehingga f juga 2×."),
                Blok.Latihan("Perbandingan frekuensi nada dasar, nada atas ke-1, dan ke-2 pada pipa organa tertutup adalah…",
                    listOf("1 : 2 : 3", "1 : 3 : 5", "2 : 4 : 6", "1 : 4 : 9"), 1,
                    "Pipa tertutup hanya menghasilkan harmonik ganjil: f_n = (2n + 1) v/4L → 1 : 3 : 5."),
            ),
        ),
        // =====================================================================================
        Bab(
            "intensitas", 5, "Intensitas dan Taraf Intensitas", "Keras-pelan bunyi dalam desibel", 8,
            listOf(
                Blok.Paragraf(
                    "Makin jauh dari speaker, suara makin pelan. Itu karena energi bunyi menyebar ke permukaan bola yang makin luas. " +
                        "Energi bunyi per detik per satuan luas disebut intensitas."
                ),
                Blok.Persamaan("I = \\frac{P}{A} = \\frac{P}{4π r^2}", "Intensitas bunyi",
                    listOf("I" to "intensitas (W/m²)", "P" to "daya sumber (W)", "r" to "jarak dari sumber (m)")),
                Blok.Paragraf(
                    "Telinga manusia sangat peka: dari bisikan sampai suara yang menyakitkan, intensitasnya berbeda satu triliun kali. " +
                        "Supaya angkanya mudah dipakai, kita memakai skala logaritma bernama taraf intensitas dengan satuan desibel (dB). " +
                        "Tiap naik 10 dB, intensitasnya 10 kali lipat."
                ),
                Blok.Persamaan("TI = 10 \\log \\frac{I}{I_0}", "Taraf intensitas",
                    listOf("TI" to "taraf intensitas (dB)", "I_0" to "10⁻¹² W/m² (ambang pendengaran)")),
                Blok.Persamaan("TI_n = TI_1 + 10 \\log n", "n sumber bunyi identik dibunyikan bersamaan"),
                Blok.Persamaan("TI_2 = TI_1 − 20 \\log \\frac{r_2}{r_1}", "Taraf intensitas pada jarak berbeda"),
                Blok.Tabel(
                    listOf("Sumber bunyi", "Taraf intensitas"),
                    Desibel.RUJUKAN.drop(1).map { listOf(it.contoh, "± ${it.db} dB") },
                ),
                Blok.Contoh(
                    "Sebuah speaker berdaya 4π W (≈ 12,6 W) memancarkan bunyi ke segala arah. Hitung intensitas dan taraf intensitas pada jarak 10 m.",
                    "I = P / (4πr²) = 4π / (4π × 10²) = 0,01 W/m² = 10⁻² W/m².\nTI = 10 log(10⁻² / 10⁻¹²) = 10 log 10¹⁰ = ${f(Kunci.speakerTI, 0)} dB.",
                ),
                Blok.Contoh(
                    "Satu mesin menghasilkan taraf intensitas 60 dB. Berapa taraf intensitas 10 mesin identik yang menyala bersamaan?",
                    "TI₁₀ = 60 + 10 log 10 = 60 + 10 = 70 dB. Sepuluh mesin bukan 600 dB!",
                ),
                Blok.Contoh(
                    "Taraf intensitas di jarak 1 m dari sumber adalah 80 dB. Berapa taraf intensitas di jarak 10 m?",
                    "TI₂ = 80 − 20 log(10/1) = 80 − 20 = 60 dB.",
                ),
                Blok.Info(
                    "Ukur sendiri",
                    "Coba alat Pengukur desibel: ukur bisikan, percakapan, dan chirp SonaLab. Mikrofon HP belum dikalibrasi, jadi angkanya perkiraan, " +
                        "tetapi perbedaannya tetap bisa dibandingkan. Ingat: di atas 85 dB dalam waktu lama bisa merusak pendengaran.",
                    "Buka Pengukur desibel", "layar:desibel",
                ),
                Blok.Latihan("Taraf intensitas percakapan 60 dB. Intensitasnya adalah…",
                    listOf("10⁻¹² W/m²", "10⁻⁶ W/m²", "10⁻⁴ W/m²", "60 W/m²"), 1,
                    "60 = 10 log(I/10⁻¹²) → log(I/10⁻¹²) = 6 → I = 10⁶ × 10⁻¹² = 10⁻⁶ W/m²."),
                Blok.Latihan("Satu sumber bunyi bertaraf intensitas 40 dB. Taraf intensitas 100 sumber identik adalah…",
                    listOf("42 dB", "60 dB", "140 dB", "4.000 dB"), 1,
                    "TI = 40 + 10 log 100 = 40 + 20 = ${f(Kunci.ti100Sumber, 0)} dB."),
                Blok.Latihan("Taraf intensitas di jarak 2 m adalah 90 dB. Pada jarak 20 m, taraf intensitasnya…",
                    listOf("9 dB", "70 dB", "80 dB", "88 dB"), 1,
                    "TI₂ = 90 − 20 log(20/2) = 90 − 20 = ${f(Kunci.tiJarak20, 0)} dB."),
            ),
        ),
        // =====================================================================================
        Bab(
            "doppler", 6, "Efek Doppler", "Kenapa sirene terdengar berubah nada", 6,
            listOf(
                Blok.Paragraf(
                    "Saat ambulans mendekat, sirenenya terdengar makin tinggi; begitu lewat dan menjauh, nadanya turun. Padahal sirene itu sendiri " +
                        "tidak berubah. Ini disebut efek Doppler: frekuensi yang didengar berubah karena sumber atau pendengar bergerak."
                ),
                Blok.Paragraf(
                    "Saat sumber mendekat, gelombang bunyi di depannya \"dirapatkan\" sehingga panjang gelombang lebih pendek dan frekuensi lebih tinggi. " +
                        "Saat menjauh, gelombang \"direnggangkan\" sehingga frekuensi lebih rendah."
                ),
                Blok.Persamaan("f_p = \\frac{v + v_p}{v − v_s} \\cdot f_s", "Efek Doppler",
                    listOf(
                        "f_p" to "frekuensi yang didengar pendengar (Hz)",
                        "f_s" to "frekuensi sumber (Hz)",
                        "v" to "cepat rambat bunyi di udara (m/s)",
                        "v_p" to "kecepatan pendengar: + bila mendekati sumber, − bila menjauhi",
                        "v_s" to "kecepatan sumber: + bila mendekati pendengar, − bila menjauhi",
                    )),
                Blok.Info("Cara cepat mengingat", "Mendekat → frekuensi naik. Menjauh → frekuensi turun. Kalau hasil hitunganmu berlawanan, berarti tandanya terbalik."),
                Blok.Contoh(
                    "Ambulans membunyikan sirene 680 Hz dan bergerak mendekati pendengar yang diam dengan kecepatan 20 m/s (v = 340 m/s). " +
                        "Berapa frekuensi yang didengar? Bagaimana setelah ambulans lewat dan menjauh?",
                    "Mendekat: f_p = 340 / (340 − 20) × 680 = 340/320 × 680 = ${f(Kunci.dopplerMendekat, 1)} Hz.\n" +
                        "Menjauh (v_s = −20): f_p = 340 / (340 + 20) × 680 = ${f(Kunci.dopplerMenjauh, 1)} Hz.",
                ),
                Blok.Latihan("Pendengar bergerak 17 m/s mendekati sumber diam berfrekuensi 1.000 Hz (v = 340 m/s). Frekuensi yang didengar…",
                    listOf("950 Hz", "1.000 Hz", "1.050 Hz", "1.100 Hz"), 2,
                    "f_p = (340 + 17) / 340 × 1.000 = 357/340 × 1.000 = ${f(Kunci.dopplerPendengar, 0)} Hz."),
                Blok.Latihan("Kereta membunyikan peluit 400 Hz sambil mendekati stasiun dengan kecepatan 40 m/s (v = 340 m/s). Orang di stasiun mendengar…",
                    listOf("353,3 Hz", "400,0 Hz", "453,3 Hz", "460,0 Hz"), 2,
                    "f_p = 340 / (340 − 40) × 400 = 340/300 × 400 = ${f(Kunci.dopplerKereta, 1)} Hz."),
                Blok.Latihan("Sumber bunyi bergerak menjauhi pendengar yang diam. Frekuensi yang didengar…",
                    listOf("Lebih tinggi dari frekuensi sumber", "Sama dengan frekuensi sumber", "Lebih rendah dari frekuensi sumber", "Nol"), 2,
                    "Menjauh berarti gelombang direnggangkan, panjang gelombang yang sampai lebih besar, sehingga frekuensi terdengar lebih rendah."),
            ),
        ),
        // =====================================================================================
        Bab(
            "penerapan", 7, "Penerapan Gelombang Bunyi", "Sonar, USG, ekolokasi, dan batasnya", 5,
            listOf(
                Blok.Poin(
                    listOf(
                        "Sonar kapal: memancarkan bunyi ke dalam air lalu menangkap pantulan dari dasar laut atau kawanan ikan.",
                        "USG (ultrasonografi): ultrasonik berfrekuensi jutaan Hz untuk melihat janin dan organ tubuh tanpa operasi.",
                        "Kelelawar dan lumba-lumba: ekolokasi, menentukan jarak mangsa dari waktu gema.",
                        "Sensor parkir mobil: ultrasonik mengukur jarak ke penghalang.",
                        "Uji retak logam: pantulan ultrasonik dari celah di dalam rel atau pipa.",
                        "Radar: prinsipnya sama (waktu bolak-balik), tetapi memakai gelombang elektromagnetik, bukan bunyi.",
                    )
                ),
                Blok.Persamaan("d = \\frac{v \\cdot t}{2}", "Jarak dari waktu gema (pergi-pulang dibagi dua)"),
                Blok.Contoh(
                    "Sonar kapal menerima gema 0,8 s setelah memancarkan bunyi. Cepat rambat bunyi di air laut 1.500 m/s. Berapa kedalaman laut?",
                    "d = v × t / 2 = 1.500 × 0,8 / 2 = 600 m.",
                ),
                Blok.Info(
                    "Bisakah HP mengukur kedalaman air?",
                    "Tidak. Sekitar 99,9% energi bunyi dari udara dipantulkan permukaan air karena perbedaan impedansi akustik yang besar, " +
                        "jadi bunyi HP hampir tidak masuk ke air. Sonar sungguhan memakai transduser yang dicelupkan ke air. " +
                        "HP masih bisa mengukur jarak di udara, misalnya ke permukaan air sumur.",
                ),
                Blok.Latihan("Pulsa sonar kembali 0,6 s setelah dipancarkan. Jika v bunyi di air 1.500 m/s, kedalaman laut adalah…",
                    listOf("225 m", "450 m", "900 m", "2.500 m"), 1,
                    "d = v · t / 2 = 1.500 × 0,6 / 2 = ${f(Kunci.sonar06, 0)} m."),
                Blok.Latihan("Pemeriksaan janin dengan USG memanfaatkan…",
                    listOf("Bunyi infrasonik", "Bunyi audiosonik", "Gelombang ultrasonik", "Sinar-X"), 2,
                    "USG memakai ultrasonik (frekuensi sangat tinggi) yang aman dan bisa memantul dari batas jaringan tubuh."),
            ),
        ),
        // =====================================================================================
        Bab(
            "metode", 8, "Praktikum: Pengirim dan Penerima", "Cara dua HP mengukur waktu tempuh", 7, praktikum = true,
            blok = listOf(
                Blok.Paragraf(
                    "Untuk menghitung v = s / t, kita perlu waktu tempuh bunyi. Masalahnya, jam di dua HP tidak pernah sama persis. " +
                        "Selisih jamnya bisa puluhan milidetik, padahal bunyi menempuh 1 m hanya dalam sekitar 3 milidetik. " +
                        "Jika satu HP hanya mengirim dan HP lain hanya menerima, penerima tidak tahu kapan bunyi dikirim."
                ),
                Blok.Paragraf("Solusinya: kedua HP bergantian menjadi pengirim dan penerima, dan masing-masing mengukur dengan jamnya sendiri."),
                Blok.Ilustrasi("tahap", "Tahap 1: HP A mengirim, HP B menerima. Tahap 2: HP B mengirim, HP A menerima."),
                Blok.Persamaan("Δt_A = T_0 + \\frac{D}{v}", "Selang yang diukur HP A", listOf("T_0" to "selisih waktu kirim (termasuk selisih jam), tidak diketahui", "D" to "jarak kedua HP (m)")),
                Blok.Persamaan("Δt_B = \\frac{D}{v} − T_0", "Selang yang diukur HP B"),
                Blok.Persamaan("Δt = Δt_A + Δt_B = \\frac{2D}{v}", "Dijumlahkan: T₀ hilang!"),
                Blok.Contoh(
                    "HP A mencatat Δt_A = +${f(DT_A, 1)} ms dan HP B mencatat Δt_B = ${f(DT_B, 1)} ms. Jarak kedua HP 2 m. Hitung v.",
                    "Δt = ${f(DT_A, 1)} + (${f(DT_B, 1)}) = ${f(DT_A + DT_B, 1)} ms = ${f((DT_A + DT_B) / 1000, 4)} s.\n" +
                        "v = 2D / Δt = 2 × 2 / ${f((DT_A + DT_B) / 1000, 4)} = ${f(vMetode, 1)} m/s.\n" +
                        "Perhatikan: angka 352 dan −340 sendiri tidak bermakna (mengandung selisih jam), tetapi jumlahnya bermakna.",
                ),
                Blok.Paragraf(
                    "Bunyi yang dipakai adalah chirp: nada pendek yang frekuensinya menyapu (misalnya 2 → 6 kHz). Aplikasi mencocokkan " +
                        "rekaman dengan pola chirp (korelasi) sehingga saat tibanya bisa ditentukan sampai puluhan mikrodetik."
                ),
                Blok.Sub("Tips pengambilan data"),
                Blok.Poin(
                    listOf(
                        "Ukur jarak dengan meteran dari speaker ke speaker, bukan dari ujung HP.",
                        "Taruh HP di meja/kursi, jangan dipegang, dan sama tinggi.",
                        "Ambil 4–6 jarak berbeda (mis. 1–5 m) dengan 3 ulangan tiap jarak.",
                        "Jauhkan dari dinding dan benda besar agar pantulan tidak mengganggu.",
                    )
                ),
                Blok.Latihan("Mengapa kedua HP harus bergantian menjadi pengirim dan penerima?",
                    listOf("Agar bunyinya lebih keras", "Agar selisih jam kedua HP saling menghapus", "Agar Bluetooth tidak terputus", "Agar frekuensinya berubah"), 1,
                    "Δt_A = T₀ + D/v dan Δt_B = D/v − T₀. Saat dijumlahkan, T₀ (termasuk selisih jam) hilang."),
                Blok.Latihan("Δt_A = 352,0 ms dan Δt_B = −340,4 ms pada jarak 2 m. Cepat rambat bunyinya…",
                    listOf("172,4 m/s", "344,8 m/s", "689,7 m/s", "3.448 m/s"), 1,
                    "Δt = 11,6 ms = 0,0116 s, v = 2D/Δt = 4 / 0,0116 = ${f(Kunci.vMetode, 1)} m/s."),
            ),
        ),
        // =====================================================================================
        Bab(
            "analisis", 9, "Praktikum: Analisis Data", "Grafik, gradien, R², ralat, dan hipotesis", 8, praktikum = true,
            blok = listOf(
                Blok.Paragraf(
                    "Satu pengukuran saja belum cukup: di dalam HP ada jarak kecil antara speaker dan mikrofon yang ikut terukur. " +
                        "Karena itu Δt diukur di beberapa jarak, lalu dibuat grafik Δt terhadap D."
                ),
                Blok.Persamaan("Δt = a + b \\cdot D", "Model garis lurus (regresi linear)",
                    listOf("b" to "gradien (ms/m)", "a" to "intersep (ms): koreksi geometri speaker–mikrofon")),
                Blok.Persamaan("v = \\frac{2000}{b}", "Cepat rambat dari gradien (b dalam ms/m)"),
                Blok.Persamaan("Δv = v \\cdot \\frac{Δb}{b}", "Ketidakpastian (ralat) v"),
                Blok.Persamaan("R^2 = 1 − \\frac{SS_{res}}{SS_{tot}}", "Kelinearan grafik: makin mendekati 1, makin lurus"),
                Blok.Persamaan("galat = \\frac{|v − v_{teori}|}{v_{teori}} \\times 100\\%", "Perbandingan dengan teori"),
                Blok.Contoh(
                    "Dari grafik diperoleh gradien b = ${f(B_CONTOH, 2)} ms/m. Suhu ruang 27 °C. Hitung v dan galatnya.",
                    "v = 2000 / ${f(B_CONTOH, 2)} = ${f(vGradien, 1)} m/s.\n" +
                        "v teori (27 °C) = ${f(v27, 1)} m/s.\n" +
                        "Galat = |${f(vGradien, 1)} − ${f(v27, 1)}| / ${f(v27, 1)} × 100% = ${f(abs(vGradien - v27) / v27 * 100, 2)}%.",
                ),
                Blok.Info(
                    "Membaca R² dan ulangan",
                    "R² ≥ 0,99: titik hampir segaris, data baik. R² lebih kecil: ada titik yang salah ukur. SonaLab menandai titik yang menyimpang, " +
                        "dan tabel Ringkasan per jarak menunjukkan seberapa konsisten ulanganmu (±).",
                    "Buka Hasil", "layar:hasil",
                ),
                Blok.Sub("Hipotesis yang diuji"),
                Blok.Tabel(
                    listOf("Kode", "Hipotesis", "Diterima bila"),
                    listOf(
                        listOf("H1", "Δt berbanding lurus dengan D", "R² ≥ 0,99"),
                        listOf("H2", "v tidak bergantung pada jarak", "v tiap jarak sama dalam ralat"),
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
                Blok.Latihan("Gradien grafik Δt terhadap D adalah 5,75 ms/m. Cepat rambat bunyinya…",
                    listOf("173,9 m/s", "347,8 m/s", "575,0 m/s", "695,7 m/s"), 1,
                    "v = 2000 / b = 2000 / 5,75 = ${f(Kunci.vGradien, 1)} m/s."),
                Blok.Latihan("Intersep (a) pada grafik Δt = a + bD mewakili…",
                    listOf("Cepat rambat bunyi", "Suhu ruangan", "Jarak speaker–mikrofon di dalam HP (koreksi geometri)", "Frekuensi chirp"), 2,
                    "Intersep menampung jarak kecil speaker–mikrofon yang ikut terukur; karena itu v diambil dari gradien, bukan dari satu titik."),
                Blok.Info("Siap mencoba?", "Pilih peran di tab Praktikum, sambungkan HP, lalu ukur di 4–6 jarak dengan 3 ulangan.", "Mulai praktikum", "layar:praktikum"),
            ),
        ),
    )

    val KUIS: List<Soal> = listOf(
        Soal("Bunyi termasuk gelombang…", listOf("Transversal elektromagnetik", "Longitudinal mekanik", "Transversal mekanik", "Longitudinal elektromagnetik"), 1,
            "Bunyi butuh medium (mekanik) dan partikelnya bergetar searah rambatan (longitudinal)."),
        Soal("Bunyi tidak dapat merambat di…", listOf("Air", "Baja", "Ruang hampa", "Udara"), 2,
            "Tanpa partikel medium, tidak ada yang bisa bergetar meneruskan bunyi."),
        Soal("Bunyi berfrekuensi 25 kHz termasuk…", listOf("Infrasonik", "Audiosonik", "Ultrasonik", "Gelombang radio"), 2,
            "25 kHz = 25.000 Hz, di atas batas pendengaran manusia (20.000 Hz), jadi ultrasonik."),
        Soal("Bunyi 3.400 Hz merambat dengan kecepatan 340 m/s. Panjang gelombangnya…", listOf("0,01 m", "0,1 m", "1 m", "10 m"), 1,
            "λ = v / f = 340 / 3.400 = 0,1 m."),
        Soal("Jika suhu udara naik, cepat rambat bunyi…", listOf("Naik", "Turun", "Tetap", "Menjadi nol"), 0,
            "v ≈ 331 + 0,6T: makin tinggi suhu, makin besar v (sekitar 0,6 m/s per °C)."),
        Soal("Di antara medium berikut, bunyi merambat paling cepat di…", listOf("Udara", "Air", "Baja", "Ruang hampa"), 2,
            "Zat padat yang kaku seperti baja meneruskan getaran paling cepat (± 5.900 m/s)."),
        Soal("Gema dari dinding terdengar 2 s setelah berteriak (v = 340 m/s). Jarak dinding…", listOf("170 m", "340 m", "680 m", "1.360 m"), 1,
            "d = v · t / 2 = 340 × 2 / 2 = 340 m."),
        Soal("Dua garpu tala 440 Hz dan 446 Hz dibunyikan bersamaan. Frekuensi pelayangannya…", listOf("3 Hz", "6 Hz", "443 Hz", "886 Hz"), 1,
            "f_L = |440 − 446| = 6 Hz."),
        Soal("Perbandingan frekuensi f₀ : f₁ : f₂ pada pipa organa tertutup adalah…", listOf("1 : 2 : 3", "1 : 3 : 5", "2 : 3 : 4", "1 : 4 : 9"), 1,
            "Pipa tertutup hanya menghasilkan harmonik ganjil: (2n + 1) v/4L."),
        Soal("Gelombang pada dawai sepanjang 0,5 m merambat 100 m/s. Frekuensi nada dasarnya…", listOf("50 Hz", "100 Hz", "200 Hz", "400 Hz"), 1,
            "f₀ = v / 2L = 100 / (2 × 0,5) = 100 Hz."),
        Soal("Satu sumber bertaraf intensitas 70 dB. Taraf intensitas 10 sumber identik…", listOf("70 dB", "77 dB", "80 dB", "700 dB"), 2,
            "TI = 70 + 10 log 10 = 80 dB."),
        Soal("Sumber bunyi mendekati pendengar yang diam. Frekuensi yang didengar…", listOf("Lebih rendah", "Sama", "Lebih tinggi", "Nol"), 2,
            "Mendekat → gelombang dirapatkan → frekuensi terdengar lebih tinggi (efek Doppler)."),
        Soal("Mengapa di SonaLab kedua HP harus bergantian menjadi pengirim dan penerima?",
            listOf("Agar bunyinya lebih keras", "Agar selisih jam kedua HP saling menghapus", "Agar Bluetooth tidak terputus", "Agar frekuensinya berubah"), 1,
            "Δt_A = T₀ + D/v dan Δt_B = D/v − T₀. Saat dijumlahkan, T₀ (termasuk selisih jam) hilang."),
        Soal("Gradien grafik Δt terhadap D adalah 5,75 ms/m. Cepat rambat bunyi…", listOf("173,9 m/s", "347,8 m/s", "575,0 m/s", "695,7 m/s"), 1,
            "v = 2000 / b = 2000 / 5,75 = 347,8 m/s."),
        Soal("Nilai R² = 0,92 pada grafik praktikum menunjukkan…", listOf("Data sangat baik", "Ada titik yang menyimpang, grafik kurang lurus", "Cepat rambat bunyi 92%", "Suhu terlalu tinggi"), 1,
            "R² mengukur kelinearan. Di bawah 0,99 berarti ada titik yang perlu dicek atau diukur ulang."),
    )
}
