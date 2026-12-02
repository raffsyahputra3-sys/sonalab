package id.sonalab

import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Taraf intensitas bunyi (desibel). Logika murni, bisa diuji.
 *
 *  - dBFS  : level relatif terhadap skala penuh rekaman (0 dBFS = paling keras yang bisa direkam).
 *  - dB SPL: taraf intensitas sesungguhnya. Mikrofon HP tidak dikalibrasi pabrik untuk ini, jadi
 *            dB SPL ≈ dBFS + kalibrasi, dengan kalibrasi bawaan perkiraan dan bisa disetel pengguna.
 *  - β = 10 log(I / I0), I0 = 1e-12 W/m²  (sama dengan 20 log(p / p0) untuk tekanan).
 */
object Desibel {
    /** Perkiraan selisih dBFS -> dB SPL untuk mikrofon HP umum (bisa disetel di layar Desibel). */
    const val KALIBRASI_BAWAAN = 105.0
    const val I0 = 1e-12

    fun rms(x: ShortArray, n: Int = x.size): Double {
        if (n <= 0) return 0.0
        var s = 0.0
        for (i in 0 until n) { val v = x[i] / 32768.0; s += v * v }
        return sqrt(s / n)
    }

    fun dbfs(rms: Double): Double = if (rms <= 1e-6) -120.0 else 20 * log10(rms)

    fun spl(dbfs: Double, kalibrasi: Double = KALIBRASI_BAWAAN) = (dbfs + kalibrasi).coerceAtLeast(0.0)

    /** Kenyaringan chirp (persen amplitudo skala penuh) dalam dBFS: 60% -> −4,4 dB. */
    fun persenKeDb(persen: Int): Double = 20 * log10(persen / 100.0)

    /** Intensitas (W/m²) dari taraf intensitas β (dB). */
    fun intensitas(db: Double): Double = I0 * 10.0.pow(db / 10)

    class Rujukan(val db: Int, val contoh: String)

    val RUJUKAN = listOf(
        Rujukan(0, "Ambang pendengaran"),
        Rujukan(30, "Bisikan"),
        Rujukan(40, "Perpustakaan sunyi"),
        Rujukan(60, "Percakapan biasa"),
        Rujukan(70, "Kelas yang ramai"),
        Rujukan(85, "Lalu lintas padat (batas aman 8 jam)"),
        Rujukan(100, "Konser, klakson dari dekat"),
        Rujukan(120, "Ambang rasa nyeri"),
    )

    /** Indeks rujukan terdekat di bawah/sama dengan nilai dB. */
    fun indeksRujukan(db: Double): Int = RUJUKAN.indexOfLast { db >= it.db - 5 }.coerceAtLeast(0)

    /** 0 = aman, 1 = keras, 2 = berbahaya bila lama. */
    fun tingkat(db: Double): Int = when { db < 70 -> 0; db < 85 -> 1; else -> 2 }

    /** Penghalus tampilan (eksponensial): naik cepat, turun pelan, seperti sound level meter. */
    fun halus(lama: Double, baru: Double): Double = if (baru > lama) lama + (baru - lama) * 0.6 else lama + (baru - lama) * 0.2
}
