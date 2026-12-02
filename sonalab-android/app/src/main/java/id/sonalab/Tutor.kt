package id.sonalab

import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

/** Kondisi app yang dibaca tutor untuk memberi panduan sesuai situasi. */
class Konteks(
    val btNyala: Boolean,
    val peran: Int,            // 0 belum, 1 = HP 1, 2 = HP 2
    val tersambung: Boolean,
    val jarakTerisi: Boolean,
    val sedangUkur: Boolean,
    val jarakData: List<Double>,
    val r2: Double?,           // null bila belum bisa dihitung
    val offsetCm: Double?,
    val selisihPersen: Double?,
    val vFit: Double?,
)

/** saran = id entri yang bisa diketuk; aksi = tombol solusi. */
class Jawaban(val id: String?, val teks: String, val saran: List<String>, val skor: Double, val aksi: List<Aksi> = emptyList())

/**
 * Tutor offline: pencarian jawaban berbasis kemiripan (TF-IDF kata + trigram huruf) atas
 * daftar variasi pertanyaan di KnowledgeBase. Tanpa API, tanpa internet, tanpa model.
 */
class Tutor(private val kb: List<Entri> = KnowledgeBase.daftar) {

    companion object {
        const val AMBANG = 0.30
        const val AMBANG_SARAN = 0.15

        private val SINONIM = mapOf(
            "hp" to "hp", "handphone" to "hp", "ponsel" to "hp", "telepon" to "hp", "smartphone" to "hp", "gawai" to "hp",
            "android" to "android", "gak" to "tidak", "ga" to "tidak", "nggak" to "tidak", "gk" to "tidak", "enggak" to "tidak",
            "tak" to "tidak", "tdk" to "tidak", "gmn" to "bagaimana", "gimana" to "bagaimana", "gmana" to "bagaimana",
            "bgmn" to "bagaimana", "kenapa" to "mengapa", "knp" to "mengapa", "kok" to "mengapa", "napa" to "mengapa",
            "bluetoth" to "bluetooth", "blutut" to "bluetooth", "bt" to "bluetooth", "koneksi" to "sambung",
            "connect" to "sambung", "konek" to "sambung", "nyambung" to "sambung", "menyambung" to "sambung", "tersambung" to "sambung",
            "pairing" to "pair", "memasangkan" to "pair", "pasangkan" to "pair", "terpasang" to "pair",
            "mic" to "mikrofon", "microphone" to "mikrofon", "mik" to "mikrofon",
            "suara" to "bunyi", "audio" to "bunyi", "sound" to "bunyi", "nada" to "bunyi",
            "speed" to "kecepatan", "cepat" to "kecepatan", "rambat" to "kecepatan",
            "ngukur" to "ukur", "mengukur" to "ukur", "pengukuran" to "ukur", "diukur" to "ukur", "ngetes" to "ukur",
            "error" to "galat", "kesalahan" to "galat", "ralat" to "galat", "meleset" to "galat", "melenceng" to "galat",
            "csv" to "csv", "ekspor" to "bagikan", "export" to "bagikan", "kirim" to "bagikan", "share" to "bagikan",
            "terdetaksi" to "terdeteksi", "ngedeteksi" to "terdeteksi", "mendeteksi" to "terdeteksi", "kedeteksi" to "terdeteksi",
            "mulai" to "mulai", "start" to "mulai", "volume" to "volume", "keras" to "volume",
            "ruang" to "ruangan", "room" to "ruangan", "tempat" to "ruangan", "lokasi" to "ruangan",
            "udah" to "sudah", "dah" to "sudah", "blm" to "belum", "yg" to "yang", "dgn" to "dengan", "utk" to "untuk",
            "iphone" to "ios", "apple" to "ios", "ihpone" to "ios",
            "kecil" to "rendah", "jelek" to "rendah", "buruk" to "rendah",
            "diem" to "diam", "dieman" to "diam", "bentar" to "lama", "ngerekam" to "rekam", "merekam" to "rekam",
        )

        private val STOPWORD = setOf(
            "yang", "di", "ke", "dari", "dan", "itu", "ini", "apa", "kah", "sih", "dong", "deh", "nih", "tuh", "ya",
            "aja", "saja", "lah", "untuk", "buat", "dengan", "atau", "pada", "adalah", "akan", "bisa", "boleh",
            "mau", "ingin", "sudah", "belum", "kah", "nya", "si", "pun", "mah", "kan", "tolong", "dong", "min", "kak", "cara",
        )

        private val PREFIKS = listOf("meng", "meny", "men", "mem", "me", "peng", "peny", "pen", "pem", "pe", "ber", "ter", "per", "di", "ke", "se")
        private val SUFIKS = listOf("kan", "nya", "lah", "kah", "an", "i")

        fun stem(k: String): String {
            var w = k
            for (s in SUFIKS) if (w.length - s.length >= 4 && w.endsWith(s)) { w = w.dropLast(s.length); break }
            for (p in PREFIKS) if (w.length - p.length >= 4 && w.startsWith(p)) { w = w.drop(p.length); break }
            return w
        }

        fun token(q: String): List<String> {
            val bersih = q.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
            if (bersih.isEmpty()) return emptyList()
            return bersih.split(" ")
                .map { SINONIM[it] ?: it }
                .filter { it !in STOPWORD && it.isNotEmpty() }
                .map { stem(it) }
        }

        fun fitur(q: String): List<String> {
            val out = ArrayList<String>()
            for (t in token(q)) {
                out.add("w:$t")
                if (t.length >= 4) {
                    val p = "#$t#"
                    for (i in 0..p.length - 3) out.add("c:" + p.substring(i, i + 3))
                }
            }
            return out
        }
    }

    private class Vektor(val bobot: Map<String, Double>, val norma: Double)

    private val idf: Map<String, Double>
    private val varian: List<List<Vektor>>
    private val dokumen: List<Vektor>

    init {
        // variasi pertanyaan + judul menu; dokumen juga memuat isi jawaban, jadi variasi tidak perlu banyak
        val dokFitur = kb.map { e -> (e.tanya + e.judul).map { fitur(it) } }
        val jawabFitur = kb.map { e -> fitur(e.jawab) }
        val semua = dokFitur.flatten() + jawabFitur
        val df = HashMap<String, Int>()
        for (f in semua) for (t in f.toSet()) df[t] = (df[t] ?: 0) + 1
        val n = semua.size.toDouble()
        idf = df.mapValues { ln((n + 1) / (it.value + 1)) + 1 }
        varian = dokFitur.map { vs -> vs.map { vektor(it) } }
        dokumen = kb.indices.map { i -> vektor(dokFitur[i].flatten() + jawabFitur[i]) }
    }

    private fun vektor(f: List<String>): Vektor {
        val tf = HashMap<String, Int>()
        for (t in f) tf[t] = (tf[t] ?: 0) + 1
        val b = HashMap<String, Double>()
        var kuad = 0.0
        for ((t, c) in tf) {
            val w = (1 + ln(c.toDouble())) * (idf[t] ?: (ln(kb.size * 6.0 + 1) + 1))
            b[t] = w
            kuad += w * w
        }
        return Vektor(b, sqrt(kuad))
    }

    private fun kosinus(a: Vektor, b: Vektor): Double {
        if (a.norma == 0.0 || b.norma == 0.0) return 0.0
        val (kecil, besar) = if (a.bobot.size <= b.bobot.size) a to b else b to a
        var dot = 0.0
        for ((t, w) in kecil.bobot) besar.bobot[t]?.let { dot += w * it }
        return dot / (a.norma * b.norma)
    }

    /** Skor tiap entri terhadap pertanyaan, menurun. */
    fun peringkat(pertanyaan: String): List<Pair<Entri, Double>> {
        val f = fitur(pertanyaan)
        if (f.isEmpty()) return emptyList()
        val q = vektor(f)
        return kb.indices.map { i ->
            val terbaikVarian = varian[i].maxOf { kosinus(q, it) }
            val skor = max(terbaikVarian, 0.7 * kosinus(q, dokumen[i]))
            kb[i] to skor
        }.sortedByDescending { it.second }
    }

    private val SARAN_DEFAULT = listOf("pandu", "langkah_umum", "tidak_terdeteksi")

    fun jawab(pertanyaan: String, ctx: Konteks): Jawaban {
        val rank = peringkat(pertanyaan)
        if (rank.isEmpty() || rank[0].second < AMBANG) {
            val saran = rank.filter { it.second >= AMBANG_SARAN && it.first.kategori.isNotEmpty() }.take(3).map { it.first.id }
            val teks = if (saran.isEmpty())
                "Maaf, aku belum paham pertanyaan itu. Aku hanya tahu seputar percobaan SonaLab. Ketuk \"Jelajahi topik\" atau salah satu saran di bawah."
            else
                "Aku belum yakin maksudmu. Mungkin salah satu ini?"
            return Jawaban(null, teks, saran.ifEmpty { SARAN_DEFAULT }, rank.firstOrNull()?.second ?: 0.0)
        }
        val (e, skor) = rank[0]
        val dekat = rank.drop(1).filter { it.second >= 0.35 && it.second >= skor * 0.7 }.map { it.first.id }
        val saran = (dekat + e.terkait).distinct().filter { it != e.id }.take(3)
        return Jawaban(e.id, teksUntuk(e, ctx), saran, skor, aksiUntuk(e, ctx))
    }

    /** Jawaban langsung untuk topik yang diketuk (tanpa pencocokan kalimat). */
    fun jawabId(id: String, ctx: Konteks): Jawaban {
        val e = kb.firstOrNull { it.id == id } ?: return jawab(id, ctx)
        return Jawaban(e.id, teksUntuk(e, ctx), e.terkait, 1.0, aksiUntuk(e, ctx))
    }

    fun judul(id: String): String = kb.firstOrNull { it.id == id }?.judul ?: id

    fun perKategori(): List<Pair<String, List<Entri>>> =
        KnowledgeBase.KATEGORI.map { k -> k to kb.filter { it.kategori == k } }.filter { it.second.isNotEmpty() }

    /** Saran saat mengetik: cocok sebagian kata ("blu") maupun makna. */
    fun saranKetik(q: String, maks: Int = 4): List<Entri> {
        val t = q.trim()
        if (t.length < 2) return emptyList()
        val kecil = t.lowercase()
        val skor = peringkat(t).associate { it.first.id to it.second }
        return kb.filter { it.kategori.isNotEmpty() }
            .map { e ->
                val cocokTeks = e.judul.lowercase().contains(kecil) || e.tanya.any { it.contains(kecil) }
                e to (skor[e.id] ?: 0.0) + if (cocokTeks) 0.5 else 0.0
            }
            .filter { it.second >= 0.15 }
            .sortedByDescending { it.second }
            .take(maks)
            .map { it.first }
    }

    private fun teksUntuk(e: Entri, ctx: Konteks) = when {
        !e.dinamis -> e.jawab
        e.id == "status" -> evaluasi(ctx)
        else -> langkahBerikut(ctx)
    }

    private fun aksiUntuk(e: Entri, ctx: Konteks) = if (e.id == "pandu") aksiPandu(ctx) else e.aksi

    /** Tombol solusi yang sesuai dengan langkah berikutnya. */
    fun aksiPandu(c: Konteks): List<Aksi> {
        val n = c.jarakData.size
        return when {
            c.sedangUkur -> emptyList()
            !c.btNyala -> listOf(Aksi("Pengaturan Bluetooth", "pengaturan:bluetooth"))
            c.peran == 0 -> listOf(Aksi("Jadi Pengirim", "aksi:hp1"), Aksi("Jadi Penerima", "aksi:hp2"), Aksi("Cara pairing", "tanya:pair"))
            !c.tersambung -> listOf(Aksi("Buka Praktikum", "layar:praktikum"), Aksi("Gagal menyambung?", "tanya:gagal_sambung"))
            c.peran == 2 -> if (n >= 4) listOf(Aksi("Buka Hasil", "layar:hasil")) else listOf(Aksi("Posisi HP", "tanya:posisi_hp"))
            n == 0 && !c.jarakTerisi -> listOf(Aksi("Buka Praktikum", "layar:praktikum"), Aksi("Cara ukur jarak", "tanya:jarak_ukur"))
            n < 4 -> listOf(Aksi("Buka Praktikum", "layar:praktikum"))
            else -> listOf(Aksi("Buka Hasil", "layar:hasil"), Aksi("Periksa hasil saya", "tanya:status"))
        }
    }

    // ---------- jawaban dinamis dari kondisi app ----------

    fun langkahBerikut(c: Konteks): String {
        if (c.sedangUkur) return "Pengukuran sedang berjalan. Diam dan jangan sentuh HP sampai status berubah jadi \"Tercatat\"."
        if (!c.btNyala) return "Langkah sekarang: nyalakan Bluetooth di HP ini (Pengaturan > Bluetooth), lalu pair dengan HP satunya."
        if (c.peran == 0) return "Langkah sekarang: buka tab Praktikum. Satu HP pilih Pengirim, HP lain pilih Penerima, lalu ikuti langkah bernomor di masing-masing HP."
        if (!c.tersambung) {
            return if (c.peran == 1) "Kamu Pengirim dan sedang menunggu. Sekarang di HP Penerima buka langkah \"Sambungkan ke Pengirim\" lalu ketuk nama HP ini. Kalau lama tidak tersambung, ketik \"gagal menyambung\"."
            else "Kamu Penerima tapi belum tersambung. Pastikan HP Pengirim sudah di langkah \"Tunggu Penerima\", lalu ketuk Sambung lagi."
        }
        if (c.peran == 2) {
            val n = c.jarakData.size
            return if (n < 4) "Tersambung. Sebagai Penerima, cukup letakkan HP menghadap Pengirim dan tunggu; Pengirim yang mengisi jarak dan menekan Mulai. Data baru: $n titik, targetkan 4-6."
            else "Data sudah $n titik. Buka layar Hasil untuk melihat kecepatan bunyi dan grafik."
        }
        if (!c.jarakTerisi && c.jarakData.isEmpty()) return "Tersambung. Langkah sekarang: letakkan HP berhadapan (sama tinggi), ukur jarak speaker-ke-speaker dengan meteran, isi di langkah Suhu & jarak, lalu tekan Mulai. Mulai dari jarak dekat, mis. 1 m."
        val n = c.jarakData.size
        if (n < 4) {
            val berikut = if (c.jarakData.isEmpty()) 1.0 else (c.jarakData.max() + 1.0)
            return "Data baru $n titik; targetkan 4-6 jarak berbeda. Jarak berikutnya yang disarankan: sekitar %.1f m (geser HP, ukur ulang jaraknya, lalu Mulai).".format(berikut)
        }
        return "Data sudah cukup ($n titik). Buka layar Hasil: cek v, R², dan koreksi geometri. Ketik \"bagaimana hasil saya\" untuk kuperiksa kualitasnya."
    }

    fun evaluasi(c: Konteks): String {
        val n = c.jarakData.size
        if (n == 0) return "Belum ada data. Ketik \"pandu aku\" untuk memulai."
        if (n < 2 || c.vFit == null) return "Baru $n titik. Perlu minimal 2 jarak berbeda (idealnya 4-6) untuk menghitung kecepatan bunyi."
        val sb = StringBuilder("Data: $n titik. v dari gradien = %.1f m/s".format(c.vFit))
        c.selisihPersen?.let { sb.append(", selisih %.1f %% dari teori".format(it)) }
        sb.append(".\n")
        val rentang = (c.jarakData.max() - c.jarakData.min())
        if (n < 4) sb.append("- Tambah titik: 4-6 jarak lebih andal.\n")
        if (rentang < 1.5) sb.append("- Sebar jarak lebih lebar (rentang sekarang %.1f m, idealnya 3-4 m).\n".format(rentang))
        c.r2?.let { r ->
            if (r >= 0.999) sb.append("- R² %.4f: garis sangat lurus, bagus.\n".format(r))
            else if (r >= 0.99) sb.append("- R² %.4f: cukup baik; cek titik yang agak menyimpang.\n".format(r))
            else sb.append("- R² %.4f rendah: ada titik salah ukur. Hapus yang menyimpang (×) dan ulangi.\n".format(r))
        }
        c.offsetCm?.let { o ->
            if (o < -10 || o > 60) sb.append("- Koreksi geometri %.0f cm tidak wajar: periksa cara mengukur jarak (dari speaker/mic).\n".format(o))
            else sb.append("- Koreksi geometri %.0f cm: wajar.\n".format(o))
        }
        c.selisihPersen?.let { s ->
            if (s <= 3) sb.append("- Selisih terhadap teori kecil. Hasil bagus untuk percobaan sekolah.")
            else sb.append("- Selisih %.1f %% agak besar: ketik \"hasil jauh dari teori\" untuk daftar pemeriksaan.".format(s))
        }
        return sb.toString().trim()
    }
}
