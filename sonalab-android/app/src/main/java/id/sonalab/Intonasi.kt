package id.sonalab

/**
 * Membuat ucapan Kak Gelo lebih hidup tanpa mengganti suaranya (tetap "Suara 6"):
 *  1. teks dibersihkan agar simbol dibaca seperti guru ("m/s" -> "meter per sekon", "Δt" -> "delta t", ...)
 *  2. dipecah per kalimat, tiap kalimat diberi nada & kecepatan sesuai jenisnya, lalu jeda alami di antaranya.
 * Logika murni (bisa diuji); MainActivity yang mengirim tiap segmen ke TextToSpeech.
 */
object Intonasi {
    class Segmen(val teks: String, val nada: Float, val laju: Float, val jedaMs: Long)

    /** Penggantian simbol -> kata yang enak didengar. Urutan penting (yang lebih panjang dulu). */
    private val GANTI: List<Pair<Regex, String>> = listOf(
        Regex("\\bkm/jam\\b") to " kilometer per jam",
        Regex("\\bm/s\\b") to " meter per sekon",
        Regex("\\bms/m\\b") to " milidetik per meter",
        Regex("\\bW/m²") to " watt per meter persegi",
        Regex("\\bkg/m³") to " kilogram per meter kubik",
        Regex("\\bkg/m\\b") to " kilogram per meter",
        Regex("°C") to " derajat Celsius",
        Regex("\\bkHz\\b") to " kilohertz",
        Regex("\\bHz\\b") to " hertz",
        Regex("\\bdB\\b") to " desibel",
        Regex("\\bms\\b") to " milidetik",
        Regex("\\bR²") to "R kuadrat",
        Regex("Δt") to "delta t",
        Regex("Δv") to "delta v",
        Regex("Δs") to "delta s",
        Regex("Δ") to "delta ",
        Regex("λ") to "lamda",
        Regex("β") to "beta",
        Regex("μ") to "mu",
        Regex("π") to "pi",
        Regex("ρ") to "rho",
        Regex("γ") to "gamma",
        Regex("√") to " akar ",
        Regex("²") to " kuadrat",
        Regex("³") to " pangkat tiga",
        Regex("×") to " kali ",
        Regex("÷") to " dibagi ",
        Regex("±") to " plus minus ",
        Regex("≈") to " kira-kira ",
        Regex("≥") to " paling sedikit ",
        Regex("≤") to " paling banyak ",
        Regex("\\s=\\s") to " sama dengan ",
        Regex("[→›‹•●■▶✓✗☐]") to " ",
        Regex("\\s[–—]\\s") to ", ",
        Regex("[\"“”]") to "",
    )

    fun bersihkan(teks: String): String {
        var t = teks
        for ((r, g) in GANTI) t = r.replace(t, g)
        return t.replace(Regex("[ \\t]+"), " ").replace(Regex(" +([,.!?])"), "$1").trim()
    }

    private fun adaAngka(s: String) = Regex("\\d").containsMatchIn(s) || s.contains("sama dengan")

    /**
     * Pecah per kalimat/baris. Nada & laju dasar 1,0 (suara bawaan); variasi kecil:
     *  - kalimat pertama sedikit lebih ceria (menyapa/menarik perhatian)
     *  - tanya (?) naik, seru (!) naik dan sedikit lebih cepat
     *  - kalimat berangka/rumus lebih pelan agar jelas
     *  - variasi halus bergantian agar tidak datar
     */
    fun segmen(teks: String): List<Segmen> {
        val bersih = bersihkan(teks)
        val hasil = ArrayList<Segmen>()
        val baris = bersih.split(Regex("\\n+")).map { it.trim() }.filter { it.isNotEmpty() }
        var i = 0
        baris.forEachIndexed { bi, b ->
            // pecah kalimat: titik/tanya/seru diikuti spasi (tidak memecah angka desimal "346,0" atau "1.000")
            val kalimat = b.split(Regex("(?<=[.!?])\\s+(?=[A-ZÀ-Ý0-9\"(])")).map { it.trim() }.filter { it.isNotEmpty() }
            kalimat.forEachIndexed { ki, k ->
                val akhir = k.last()
                var nada = 1.0f + if (i % 3 == 1) 0.04f else if (i % 3 == 2) -0.02f else 0f
                var laju = 1.0f
                when {
                    akhir == '?' -> { nada += 0.08f; laju = 0.98f }
                    akhir == '!' -> { nada += 0.10f; laju = 1.06f }
                }
                if (i == 0) nada += 0.05f
                if (adaAngka(k)) laju = minOf(laju, 0.9f)
                if (k.length > 140) laju = minOf(laju, 0.95f)
                val akhirBaris = ki == kalimat.size - 1
                val jeda = when {
                    akhirBaris && bi < baris.size - 1 -> 450L
                    akhir == '?' -> 380L
                    akhir == '!' -> 300L
                    akhir == '.' || akhir == ':' -> 260L
                    else -> 180L
                }
                hasil.add(Segmen(k, nada.coerceIn(0.85f, 1.25f), laju.coerceIn(0.8f, 1.15f), jeda))
                i++
            }
        }
        if (hasil.isNotEmpty()) {
            val t = hasil.last()
            hasil[hasil.size - 1] = Segmen(t.teks, t.nada, t.laju, 0L) // tidak perlu jeda di akhir
        }
        return hasil
    }
}
