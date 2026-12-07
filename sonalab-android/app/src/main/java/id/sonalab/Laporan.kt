package id.sonalab

import java.util.Locale
import kotlin.math.abs

/**
 * Penyusun laporan praktikum (offline). Logika murni, tanpa tampilan, supaya bisa diuji.
 *
 *  - BAGIAN       : urutan bagian laporan + panduan menulis + contoh
 *  - ringkas()    : hitungan dari data (regresi, v, galat, koreksi geometri)
 *  - isiOtomatis(): teks bawaan (alat, langkah, data, analisis) atau kerangka kalimat
 *  - periksa()    : umpan balik per bagian ("bimbingan")
 *  - susun()      : laporan utuh dalam Markdown
 *  - keHtml()     : Markdown -> HTML, supaya saat ditempel ke Word judul & tabel ikut terformat
 */
object Laporan {

    class Bagian(
        val id: String,
        val judul: String,
        /** Panduan yang tampil di kartu. */
        val panduan: String,
        /** Kalimat pendek yang diucapkan Kak Gelo saat bagian dibuka. */
        val ucap: String,
        /** Label tombol bantu isi, atau null bila tidak ada. */
        val tombolIsi: String? = null,
        val contoh: String = "",
    )

    val IDENTITAS = listOf(
        "nama" to "Nama",
        "nomor" to "NIS / NIM",
        "kelas" to "Kelas",
        "kelompok" to "Kelompok",
        "instansi" to "Sekolah / Kampus",
        "pembimbing" to "Guru / Asisten",
        "tanggal" to "Tanggal praktikum",
    )

    const val JUDUL_BAWAAN = "Penentuan Cepat Rambat Bunyi di Udara Menggunakan Dua Ponsel Pintar"

    val BAGIAN = listOf(
        Bagian(
            "identitas", "Identitas",
            "Isi data dirimu. Nama dan kelas wajib; sisanya isi sesuai format dari guru atau asisten.",
            "Kita mulai dari identitas. Isi nama dan kelasmu dulu ya.",
        ),
        Bagian(
            "judul", "Judul Percobaan",
            "Judul menyebut apa yang diukur dan dengan cara apa. Hindari judul yang terlalu umum seperti \"Bunyi\".",
            "Judul yang baik menyebut besaran yang diukur dan metodenya.",
            "Pakai judul bawaan",
            JUDUL_BAWAAN,
        ),
        Bagian(
            "tujuan", "Tujuan",
            "Tulis 2 sampai 3 tujuan yang diawali kata kerja yang bisa diukur: menentukan, membandingkan, menguji, menganalisis. " +
                "Ingat: kesimpulan nanti harus menjawab setiap tujuan ini.",
            "Tujuan diawali kata kerja seperti menentukan atau membandingkan. Kesimpulanmu nanti harus menjawab semuanya.",
            "Pakai contoh",
            "1. Menentukan cepat rambat bunyi di udara dari gradien grafik waktu tempuh terhadap jarak.\n" +
                "2. Membandingkan cepat rambat bunyi hasil pengukuran dengan nilai teori pada suhu ruang.\n" +
                "3. Menguji hubungan linear antara waktu tempuh bunyi dan jarak.",
        ),
        Bagian(
            "teori", "Dasar Teori",
            "Jelaskan dengan kalimatmu sendiri: (1) bunyi sebagai gelombang mekanik longitudinal, (2) rumus cepat rambat bunyi, " +
                "(3) pengaruh suhu, (4) prinsip metode dua HP. Cantumkan rumus dan sumbernya. Contoh di bawah boleh dipakai sebagai " +
                "kerangka, tapi sebaiknya ditulis ulang.",
            "Di dasar teori, jelaskan rumus dan prinsip pengukurannya. Contohnya boleh kamu tulis ulang dengan bahasamu.",
            "Pakai kerangka",
            "Bunyi adalah gelombang mekanik longitudinal yang merambat melalui medium, misalnya udara, berupa rapatan dan regangan " +
                "partikel. Cepat rambat bunyi adalah jarak yang ditempuh bunyi per satuan waktu:\n\n" +
                "v = s / t\n\n" +
                "Di udara, cepat rambat bunyi bergantung pada suhu. Untuk udara kering berlaku pendekatan:\n\n" +
                "v = 331,3 × √(1 + T / 273,15) m/s, dengan T suhu dalam °C.\n\n" +
                "Percobaan ini memakai metode waktu tempuh dua arah (BeepBeep) dengan pengirim dan penerima yang bergantian. " +
                "Pada tahap 1, HP A menjadi pengirim dan HP B menjadi penerima; pada tahap 2 perannya ditukar. Masing-masing HP " +
                "mengukur, dengan jamnya sendiri, selang antara bunyi yang ia kirim dan bunyi yang ia terima:\n\n" +
                "Δt_A = T + D/v  dan  Δt_B = D/v − T\n\n" +
                "dengan T selisih waktu pengiriman kedua HP yang tidak diketahui (termasuk perbedaan jam). Jumlah keduanya:\n\n" +
                "Δt = Δt_A + Δt_B = 2D / v\n\n" +
                "sehingga perbedaan jam dan jeda internal kedua HP saling meniadakan. Prinsip pengirim sekaligus penerima " +
                "(transceiver) ini juga dipakai pada sonar dan radar. Bila Δt diukur pada beberapa jarak D, grafik " +
                "Δt terhadap D berupa garis lurus Δt = a + bD dengan gradien b = 2/v. Jadi v = 2/b, atau v = 2000/b bila b dalam ms/m. " +
                "Intersep a menampung selisih jarak antara speaker dan mikrofon pada kedua HP.",
        ),
        Bagian(
            "alat", "Alat dan Bahan",
            "Daftar semua alat beserta jumlah dan, bila perlu, ketelitiannya.",
            "Tuliskan semua alat yang kamu pakai, termasuk ketelitian meteran.",
            "Pakai daftar bawaan",
            "1. Dua ponsel Android dengan aplikasi SonaLab\n" +
                "2. Meteran atau pita ukur (ketelitian 1 mm)\n" +
                "3. Termometer ruangan (bila ada)\n" +
                "4. Ruangan yang tenang dan cukup lapang",
        ),
        Bagian(
            "langkah", "Langkah Kerja",
            "Tulis langkah secara berurutan dan cukup rinci agar orang lain bisa mengulang percobaanmu.",
            "Langkah kerja harus berurutan, supaya orang lain bisa mengulang percobaanmu.",
            "Pakai langkah bawaan",
            "1. Memasang SonaLab di kedua ponsel, menyalakan Bluetooth, lalu memasangkan (pair) kedua ponsel.\n" +
                "2. Memilih satu ponsel sebagai Pengirim dan ponsel lain sebagai Penerima, lalu menyambungkan Penerima ke Pengirim.\n" +
                "3. Mengisi suhu udara ruangan pada ponsel Pengirim.\n" +
                "4. Meletakkan kedua ponsel berhadapan pada ketinggian yang sama.\n" +
                "5. Mengukur jarak antara speaker kedua ponsel dengan meteran, lalu mengisinya di ponsel Pengirim.\n" +
                "6. Menekan Mulai di ponsel Pengirim dan menjaga ruangan tetap hening. Pengirim berbunyi lebih dulu sementara HP lain " +
                "menerima, lalu peran bertukar secara otomatis sampai setiap HP pernah menjadi pengirim.\n" +
                "7. Mengulangi langkah 5 dan 6 pada 4 sampai 6 jarak berbeda (bila memakai lebih dari satu HP pemancar, " +
                "tiap HP diletakkan pada jarak berbeda sehingga satu kali ukur menghasilkan beberapa titik).\n" +
                "8. Mencatat data dan hasil analisis dari layar Hasil.",
        ),
        Bagian(
            "data", "Data Hasil Pengamatan",
            "Bagian ini terisi otomatis dari pengukuranmu. Tambahkan keterangan bila ada kondisi khusus, misalnya ruangan atau gangguan.",
            "Data terisi otomatis dari pengukuranmu. Kamu cukup menambahkan keterangan kondisi percobaan.",
            "Isi otomatis",
        ),
        Bagian(
            "analisis", "Analisis Data",
            "Terisi otomatis: regresi linear, gradien, cepat rambat bunyi beserta ketidakpastiannya, dan perbandingan dengan teori. " +
                "Pahami tiap langkah hitungnya, karena biasanya ditanyakan saat presentasi.",
            "Analisis juga terisi otomatis. Pahami tiap langkahnya, karena biasanya ditanyakan guru.",
            "Isi otomatis",
        ),
        Bagian(
            "pembahasan", "Pembahasan",
            "Jawab pertanyaan ini dengan kalimatmu sendiri:\n" +
                "1. Apakah grafik Δt terhadap D linear? Lihat nilai R².\n" +
                "2. Berapa selisih v hasil ukur dengan v teori, dan apakah wajar?\n" +
                "3. Apa saja sumber galatnya (posisi speaker dan mikrofon, pantulan, kebisingan, ketelitian meteran, suhu)?\n" +
                "4. Apa arti intersep atau koreksi geometri?\n" +
                "5. Apa saranmu agar hasil lebih teliti?",
            "Pembahasan adalah bagian terpenting. Jawab lima pertanyaan panduan dengan kalimatmu sendiri.",
            "Beri kerangka",
        ),
        Bagian(
            "kesimpulan", "Kesimpulan",
            "Jawab setiap tujuan secara singkat, satu poin per tujuan, lengkap dengan angkanya. Jangan menambah hal baru yang " +
                "tidak dibahas sebelumnya.",
            "Kesimpulan menjawab tujuan satu per satu, lengkap dengan angkanya.",
            "Beri kerangka",
        ),
        Bagian(
            "pustaka", "Daftar Pustaka",
            "Tulis sumber yang benar-benar kamu baca, dengan format yang diminta guru atau asisten (misalnya APA).",
            "Terakhir, daftar pustaka. Tulis sumber yang benar-benar kamu baca.",
            "Pakai contoh",
            "Giancoli, D. C. (2014). Physics: Principles with Applications (7th ed.). Pearson.\n" +
                "Halliday, D., Resnick, R., & Walker, J. (2014). Fundamentals of Physics (10th ed.). Wiley.\n" +
                "Peng, C., Shen, G., Zhang, Y., Li, Y., & Tan, K. (2007). BeepBeep: A high accuracy acoustic ranging system using " +
                "COTS mobile devices. Proceedings of ACM SenSys 2007, 1–14.",
        ),
    )

    fun bagian(id: String) = BAGIAN.first { it.id == id }

    // ---------- hitungan ----------
    class Ringkasan(
        val data: List<DoubleArray>,
        val suhu: Double,
        val vTeori: Double,
        val reg: Ranging.Reg?,
        val v: Double?,
        val dv: Double?,
        val selisihPersen: Double?,
        val koreksiCm: Double?,
    ) {
        val n get() = data.size
    }

    fun ringkas(data: List<DoubleArray>, suhu: Double): Ringkasan {
        val vt = Ranging.vTeori(suhu)
        val reg = Ranging.regresi(data.map { it[0] }, data.map { it[1] })
        if (reg == null || reg.b <= 0) return Ringkasan(data, suhu, vt, reg, null, null, null, null)
        val (v, dv) = Ranging.vDariGradien(reg.b, reg.db)
        return Ringkasan(data, suhu, vt, reg, v, dv, abs(v - vt) / vt * 100, -reg.a / 1000.0 * v * 100)
    }

    private val ID = Locale("id", "ID")
    /** Angka gaya Indonesia: koma desimal. */
    fun f(x: Double, d: Int) = String.format(ID, "%.${d}f", x)

    // ---------- isi otomatis / kerangka ----------
    fun isiOtomatis(id: String, r: Ringkasan): String = when (id) {
        "data" -> tabelData(r)
        "analisis" -> analisis(r)
        "pembahasan" -> kerangkaPembahasan(r)
        "kesimpulan" -> kerangkaKesimpulan(r)
        else -> bagian(id).contoh
    }

    fun tabelData(r: Ringkasan): String {
        if (r.n == 0) return "Belum ada data. Lakukan pengukuran di tab Praktikum terlebih dahulu."
        val sb = StringBuilder()
        sb.append("Suhu udara saat percobaan: ${f(r.suhu, 1)} °C\n\n")
        val variasi = Variasi.yangBervariasi(r.data).isNotEmpty()
        if (!variasi && r.n > 0) {
            val b = Titik.bunyi(r.data[0])
            sb.append("Bunyi chirp: ${b.labelFrek}, kenyaringan ${b.persen}%, durasi ${f(b.durMs, 0)} ms.\n\n")
        }
        sb.append("| No | Jarak D (m) | Waktu tempuh Δt (ms) | v terkoreksi (m/s) |" + (if (variasi) " HP | Frekuensi | Kenyaringan | Durasi |" else "") + "\n")
        sb.append("|---|---|---|---|" + (if (variasi) "---|---|---|---|" else "") + "\n")
        r.data.forEachIndexed { i, p ->
            val dtKor = if (r.reg != null) p[1] - r.reg.a else p[1]
            val v = if (dtKor > 0) 2 * p[0] / (dtKor / 1000.0) else Double.NaN
            sb.append("| ${i + 1} | ${f(p[0], 3)} | ${f(p[1], 3)} | ${if (v.isNaN()) "-" else f(v, 1)} |")
            if (variasi) {
                val b = Titik.bunyi(p)
                sb.append(" HP ${Titik.hp(p)} | ${b.labelFrek} | ${b.persen}% | ${f(b.durMs, 0)} ms |")
            }
            sb.append("\n")
        }
        sb.append("\nΔt adalah jumlah selang waktu yang diukur HP 1 dan HP pasangannya (waktu tempuh dua arah).")
        // rata-rata tiap jarak bila ada ulangan
        val grup = DataPraktikum.perJarak(r.data, r.reg?.a)
        if (grup.any { it.n > 1 }) {
            sb.append("\n\nRata-rata tiap jarak (ulangan):\n\n")
            sb.append("| Jarak D (m) | Ulangan | Δt rata-rata ± SD (ms) | v terkoreksi (m/s) |\n|---|---|---|---|\n")
            grup.forEach { g ->
                sb.append("| ${f(g.jarak, 3)} | ${g.n} | ${f(g.dtRata, 3)} ± ${f(g.dtSd, 3)} | ${g.vKoreksi?.let { f(it, 1) } ?: "-"} |\n")
            }
            sb.setLength(sb.length - 1)
        }
        return sb.toString()
    }

    fun analisis(r: Ringkasan): String {
        val reg = r.reg
        if (reg == null || r.v == null) {
            return "Analisis membutuhkan minimal 2 jarak berbeda (idealnya 4 sampai 6). Data saat ini: ${r.n} titik."
        }
        return "Data Δt terhadap D dianalisis dengan regresi linear Δt = a + bD (metode kuadrat terkecil, n = ${reg.n}).\n\n" +
            "| Besaran | Nilai |\n|---|---|\n" +
            "| Gradien b | ${f(reg.b, 4)} ± ${f(reg.db, 4)} ms/m |\n" +
            "| Intersep a | ${f(reg.a, 3)} ms |\n" +
            "| Koefisien determinasi R² | ${f(reg.r2, 4)} |\n\n" +
            "Cepat rambat bunyi dari gradien:\n\n" +
            "v = 2000 / b = 2000 / ${f(reg.b, 4)} = ${f(r.v, 1)} m/s\n\n" +
            "Ketidakpastian: Δv = v × (Δb / b) = ${f(r.dv ?: 0.0, 1)} m/s, sehingga v = (${f(r.v, 1)} ± ${f(r.dv ?: 0.0, 1)}) m/s.\n\n" +
            "Nilai teori pada ${f(r.suhu, 1)} °C:\n\n" +
            "v teori = 331,3 × √(1 + ${f(r.suhu, 1)} / 273,15) = ${f(r.vTeori, 1)} m/s\n\n" +
            "Selisih relatif = |v − v teori| / v teori × 100% = ${f(r.selisihPersen ?: 0.0, 2)}%\n\n" +
            "Koreksi geometri dari intersep: −a × v = ${f(r.koreksiCm ?: 0.0, 1)} cm." +
            perbandinganVariasi(r)
    }

    /** Tabel v per kelompok variasi (kosong bila tidak ada variasi). */
    fun perbandinganVariasi(r: Ringkasan): String {
        val jenis = Variasi.yangBervariasi(r.data)
        if (jenis.isEmpty()) return ""
        val sb = StringBuilder("\n\nPerbandingan cepat rambat bunyi antar-variasi (regresi terpisah tiap kelompok):\n\n")
        sb.append("| Variasi | Kelompok | v (m/s) | Jumlah titik |\n|---|---|---|---|\n")
        jenis.forEach { j ->
            Variasi.kelompok(r.data, j).forEach { g ->
                val v = if (g.v != null) "${f(g.v, 1)} ± ${f(g.dv ?: 0.0, 1)}" else "perlu ≥ 2 jarak"
                sb.append("| ${j.judul} | ${g.label} | $v | ${g.n} |\n")
            }
        }
        return sb.toString().trimEnd()
    }

    fun kerangkaPembahasan(r: Ringkasan): String {
        val r2 = r.reg?.r2?.let { f(it, 4) } ?: "..."
        val v = r.v?.let { f(it, 1) } ?: "..."
        val sel = r.selisihPersen?.let { f(it, 1) } ?: "..."
        val kor = r.koreksiCm?.let { f(it, 0) } ?: "..."
        return "Grafik Δt terhadap D menunjukkan hubungan yang [linear/kurang linear] dengan R² = $r2. Hal ini berarti ...\n\n" +
            "Cepat rambat bunyi hasil pengukuran adalah $v m/s, berbeda $sel% dari nilai teori ${f(r.vTeori, 1)} m/s. " +
            "Selisih ini [wajar/cukup besar] karena ...\n\n" +
            "Sumber galat dalam percobaan ini antara lain ...\n\n" +
            "Intersep grafik memberi koreksi geometri sekitar $kor cm, yang menunjukkan ...\n\n" +
            "Agar hasil lebih teliti, sebaiknya ..."
    }

    fun kerangkaKesimpulan(r: Ringkasan): String {
        val v = r.v?.let { f(it, 1) } ?: "..."
        val dv = r.dv?.let { f(it, 1) } ?: "..."
        val sel = r.selisihPersen?.let { f(it, 1) } ?: "..."
        val r2 = r.reg?.r2?.let { f(it, 4) } ?: "..."
        return "1. Cepat rambat bunyi di udara pada suhu ${f(r.suhu, 1)} °C adalah ($v ± $dv) m/s.\n" +
            "2. Hasil tersebut berbeda $sel% dari nilai teori ${f(r.vTeori, 1)} m/s, sehingga ...\n" +
            "3. Waktu tempuh bunyi berbanding lurus dengan jarak (R² = $r2)."
    }

    // ---------- bimbingan: periksa isi tiap bagian ----------
    /** Daftar saran; kosong = bagian sudah baik. */
    fun periksa(id: String, teks: String, r: Ringkasan, identitas: Map<String, String> = emptyMap()): List<String> {
        val t = teks.trim()
        val k = t.lowercase()
        val s = ArrayList<String>()
        fun placeholder() = t.contains("...") || t.contains("[")
        when (id) {
            "identitas" -> {
                if (identitas["nama"].isNullOrBlank()) s.add("Nama belum diisi.")
                if (identitas["kelas"].isNullOrBlank() && identitas["nomor"].isNullOrBlank()) s.add("Isi kelas atau NIS/NIM.")
                if (identitas["tanggal"].isNullOrBlank()) s.add("Tanggal praktikum belum diisi.")
                return s
            }
            "data" -> {
                if (r.n == 0) return listOf("Belum ada data pengukuran. Ukur dulu di tab Praktikum.")
                if (r.n < 4) s.add("Baru ${r.n} titik data. Idealnya 4 sampai 6 jarak berbeda.")
                return s
            }
            "analisis" -> {
                if (r.v == null) return listOf("Perlu minimal 2 jarak berbeda untuk dianalisis.")
                r.reg?.let { if (it.r2 < 0.99) s.add("R² ${f(it.r2, 4)} masih rendah. Cek titik yang menyimpang di layar Hasil.") }
                return s
            }
        }
        if (t.isEmpty()) return listOf("Bagian ini belum diisi.")
        if (placeholder()) s.add("Masih ada bagian \"...\" atau [pilihan] yang belum kamu lengkapi.")
        when (id) {
            "judul" -> if (t.split(Regex("\\s+")).size < 4) s.add("Judul terlalu singkat. Sebut besaran yang diukur dan metodenya.")
            "tujuan" -> {
                val kataKerja = listOf("menentukan", "mengukur", "membandingkan", "menguji", "menganalisis", "mengetahui", "menghitung", "menyelidiki")
                if (kataKerja.none { k.contains(it) }) s.add("Awali tujuan dengan kata kerja, misalnya \"Menentukan ...\".")
            }
            "teori" -> {
                if (t.length < 250) s.add("Dasar teori masih terlalu singkat. Jelaskan konsep, rumus, dan pengaruh suhu.")
                if (!t.contains("=")) s.add("Cantumkan rumus cepat rambat bunyi.")
                if (!k.contains("suhu")) s.add("Jelaskan pengaruh suhu terhadap cepat rambat bunyi.")
            }
            "alat" -> if (!k.contains("meteran") && !k.contains("pita ukur") && !k.contains("mistar")) s.add("Alat ukur jarak (meteran) belum disebut.")
            "langkah" -> if (t.lines().count { it.isNotBlank() } < 4) s.add("Langkah kerja terlalu sedikit. Tulis secara berurutan dan rinci.")
            "pembahasan" -> {
                if (t.length < 300) s.add("Pembahasan masih singkat. Jawab kelima pertanyaan panduan.")
                if (!k.contains("r²") && !k.contains("r2") && !k.contains("linear")) s.add("Bahas kelinearan grafik (nilai R²).")
                if (!k.contains("teori")) s.add("Bandingkan hasilmu dengan nilai teori.")
                if (!k.contains("galat") && !k.contains("kesalahan") && !k.contains("ketidakpastian")) s.add("Sebutkan sumber galat.")
            }
            "kesimpulan" -> {
                val v = r.v
                if (v != null && !t.contains(f(v, 1)) && !t.contains("%.1f".format(Locale.US, v)) && !t.contains(f(v, 0))) {
                    s.add("Kesimpulan belum menyebut nilai v hasil ukurmu (${f(v, 1)} m/s).")
                }
                if (!k.contains("teori")) s.add("Sebutkan perbandingan dengan nilai teori.")
            }
            "pustaka" -> if (t.lines().count { it.isNotBlank() } < 2) s.add("Cantumkan minimal 2 sumber.")
        }
        return s
    }

    // ---------- penyusun ----------
    fun susun(identitas: Map<String, String>, isi: Map<String, String>, r: Ringkasan): String {
        val sb = StringBuilder()
        val judul = isi["judul"]?.trim().orEmpty().ifEmpty { JUDUL_BAWAAN }
        sb.append("# LAPORAN PRAKTIKUM FISIKA\n\n")
        sb.append("## ${judul.uppercase(ID)}\n\n")
        val baris = IDENTITAS.mapNotNull { (k, label) -> identitas[k]?.trim()?.takeIf { it.isNotEmpty() }?.let { label to it } }
        if (baris.isNotEmpty()) {
            sb.append("| Keterangan | Isi |\n|---|---|\n")
            baris.forEach { (l, v) -> sb.append("| $l | ${v.replace("|", "/")} |\n") }
            sb.append("\n")
        }
        val bab = listOf("tujuan" to "A. Tujuan", "teori" to "B. Dasar Teori", "alat" to "C. Alat dan Bahan",
            "langkah" to "D. Langkah Kerja", "data" to "E. Data Hasil Pengamatan", "analisis" to "F. Analisis Data",
            "pembahasan" to "G. Pembahasan", "kesimpulan" to "H. Kesimpulan", "pustaka" to "Daftar Pustaka")
        bab.forEach { (id, h) ->
            var teks = isi[id]?.trim().orEmpty()
            if (teks.isEmpty() && (id == "data" || id == "analisis")) teks = isiOtomatis(id, r)
            sb.append("## $h\n\n")
            sb.append(if (teks.isEmpty()) "_(belum diisi)_" else teks)
            sb.append("\n\n")
        }
        sb.append("---\n\n_Data diukur dengan aplikasi SonaLab._\n")
        return sb.toString()
    }

    // ---------- Markdown -> HTML (subset yang dihasilkan susun()) ----------
    fun keHtml(md: String): String {
        val out = StringBuilder()
        val baris = md.replace("\r\n", "\n").split("\n")
        var i = 0
        val para = ArrayList<String>()
        fun tutupPara() {
            if (para.isNotEmpty()) { out.append("<p>").append(para.joinToString("<br>") { inline(it) }).append("</p>\n"); para.clear() }
        }
        while (i < baris.size) {
            val l = baris[i]
            val tr = l.trim()
            when {
                tr.isEmpty() -> { tutupPara(); i++ }
                tr.startsWith("### ") -> { tutupPara(); out.append("<h3>").append(inline(tr.drop(4))).append("</h3>\n"); i++ }
                tr.startsWith("## ") -> { tutupPara(); out.append("<h2>").append(inline(tr.drop(3))).append("</h2>\n"); i++ }
                tr.startsWith("# ") -> { tutupPara(); out.append("<h1>").append(inline(tr.drop(2))).append("</h1>\n"); i++ }
                tr == "---" -> { tutupPara(); out.append("<hr>\n"); i++ }
                tr.startsWith("|") -> {
                    tutupPara()
                    val tabel = ArrayList<List<String>>()
                    while (i < baris.size && baris[i].trim().startsWith("|")) {
                        val sel = baris[i].trim().trim('|').split("|").map { it.trim() }
                        if (!sel.all { it.matches(Regex(":?-{2,}:?")) }) tabel.add(sel)
                        i++
                    }
                    out.append("<table border=\"1\" cellspacing=\"0\" cellpadding=\"5\" style=\"border-collapse:collapse\">\n")
                    tabel.forEachIndexed { r, sel ->
                        val tag = if (r == 0) "th" else "td"
                        out.append("<tr>")
                        sel.forEach { out.append("<$tag>").append(inline(it)).append("</$tag>") }
                        out.append("</tr>\n")
                    }
                    out.append("</table>\n")
                }
                Regex("^\\d+\\.\\s+.*").matches(tr) -> {
                    tutupPara()
                    out.append("<ol>\n")
                    while (i < baris.size && Regex("^\\d+\\.\\s+.*").matches(baris[i].trim())) {
                        out.append("<li>").append(inline(baris[i].trim().replaceFirst(Regex("^\\d+\\.\\s+"), ""))).append("</li>\n")
                        i++
                    }
                    out.append("</ol>\n")
                }
                tr.startsWith("- ") -> {
                    tutupPara()
                    out.append("<ul>\n")
                    while (i < baris.size && baris[i].trim().startsWith("- ")) {
                        out.append("<li>").append(inline(baris[i].trim().drop(2))).append("</li>\n")
                        i++
                    }
                    out.append("</ul>\n")
                }
                else -> { para.add(tr); i++ }
            }
        }
        tutupPara()
        return out.toString()
    }

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun inline(s: String): String = esc(s)
        .replace(Regex("\\*\\*(.+?)\\*\\*"), "<b>$1</b>")
        .replace(Regex("(?<![A-Za-z0-9])_(.+?)_(?![A-Za-z0-9])"), "<i>$1</i>")

    /** Halaman HTML lengkap untuk pratinjau bergaya kertas. */
    fun halamanHtml(md: String) =
        "<!doctype html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">" +
            "<style>body{margin:0;background:#2a2b30;font-family:'Times New Roman',serif;color:#111}" +
            ".kertas{background:#fff;margin:12px;padding:22px 20px;border-radius:6px;font-size:15px;line-height:1.5}" +
            "h1{font-size:18px;text-align:center;margin:0 0 4px}h2{font-size:16px;margin:18px 0 6px}" +
            ".kertas>h2:first-of-type{text-align:center;margin-top:0}" +
            "table{border-collapse:collapse;margin:6px 0;font-size:14px}th,td{border:1px solid #444;padding:4px 7px;text-align:left}" +
            "th{background:#eee}p{margin:6px 0;text-align:justify}ol,ul{margin:4px 0;padding-left:22px}hr{border:0;border-top:1px solid #bbb}" +
            "</style></head><body><div class=\"kertas\">" + keHtml(md) + "</div></body></html>"
}
