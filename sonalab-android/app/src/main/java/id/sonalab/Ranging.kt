package id.sonalab

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pengukuran waktu tempuh bunyi antar-dua HP (prinsip BeepBeep).
 * Tiap HP mengukur selang bertanda (chirp HP lain - chirp sendiri) pada jamnya sendiri.
 *   i_A + i_B = 2 D / v   -> jam dan latensi speaker/mic saling meniadakan.
 * Port dari src/audio/ranging.js versi web (sudah diuji simulasi).
 */
object Ranging {
    const val SR = 48000
    private const val F0 = 2000.0
    private const val F1 = 6000.0
    private const val DUR_MS = 30.0

    fun chirp(sr: Int, fase: Double = 0.0): DoubleArray {
        val n = Math.round(sr * DUR_MS / 1000.0).toInt()
        val t = n.toDouble() / sr
        val k = (F1 - F0) / t
        return DoubleArray(n) { i ->
            val ti = i.toDouble() / sr
            val w = 0.5 - 0.5 * cos(2 * PI * i / (n - 1))
            w * cos(2 * PI * (F0 * ti + 0.5 * k * ti * ti) + fase)
        }
    }

    fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val ang = -2 * PI / len
            val wr = cos(ang)
            val wi = sin(ang)
            val half = len shr 1
            var i = 0
            while (i < n) {
                var cr = 1.0
                var ci = 0.0
                for (k in 0 until half) {
                    val a = i + k
                    val b = a + half
                    val vr = re[b] * cr - im[b] * ci
                    val vi = re[b] * ci + im[b] * cr
                    re[b] = re[a] - vr
                    im[b] = im[a] - vi
                    re[a] += vr
                    im[a] += vi
                    val ncr = cr * wr - ci * wi
                    ci = cr * wi + ci * wr
                    cr = ncr
                }
                i += len
            }
            len = len shl 1
        }
    }

    private fun selubung(rek: DoubleArray, sr: Int): DoubleArray {
        val tc = chirp(sr, 0.0)
        val ts = chirp(sr, PI / 2)
        var n = 1
        while (n < rek.size + tc.size) n = n shl 1

        val rr = DoubleArray(n)
        val ri = DoubleArray(n)
        System.arraycopy(rek, 0, rr, 0, rek.size)
        fft(rr, ri)

        fun korelasi(tmpl: DoubleArray): DoubleArray {
            val tr = DoubleArray(n)
            val ti = DoubleArray(n)
            System.arraycopy(tmpl, 0, tr, 0, tmpl.size)
            fft(tr, ti)
            val xr = DoubleArray(n)
            val xi = DoubleArray(n)
            for (i in 0 until n) {
                xr[i] = rr[i] * tr[i] + ri[i] * ti[i]
                xi[i] = -(ri[i] * tr[i] - rr[i] * ti[i])
            }
            fft(xr, xi)
            return DoubleArray(rek.size) { xr[it] / n }
        }

        val a = korelasi(tc)
        val b = korelasi(ts)
        return DoubleArray(rek.size) { hypot(a[it], b[it]) }
    }

    private fun medianKasar(env: DoubleArray): Double {
        val langkah = max(1, env.size / 4000)
        val s = ArrayList<Double>()
        var i = 0
        while (i < env.size) {
            s.add(env[i]); i += langkah
        }
        s.sort()
        val m = s[s.size / 2]
        return if (m > 0) m else 1e-12
    }

    private class Puncak(val idx: Int, val maks: Double)

    private fun puncakDi(env: DoubleArray, mulai: Int, akhir: Int): Puncak {
        var idx = -1
        var maks = -1.0
        var i = max(1, mulai)
        val batas = min(env.size - 1, akhir)
        while (i < batas) {
            if (env[i] > maks) {
                maks = env[i]; idx = i
            }
            i++
        }
        return Puncak(idx, maks)
    }

    private fun halusi(env: DoubleArray, i: Int): Double {
        val y0 = env[i - 1]
        val y1 = env[i]
        val y2 = env[i + 1]
        val d = y0 - 2 * y1 + y2
        return if (d == 0.0) i.toDouble() else i + 0.5 * (y0 - y2) / d
    }

    class Hasil(val ok: Boolean, val selangMs: Double = 0.0, val alasan: String = "")

    /**
     * Tepi depan: pantulan bisa lebih kuat dari bunyi langsung. Ambil puncak lokal paling awal
     * (<= 40 ms sebelum puncak terkuat) yang masih >= 40% dari puncak terkuat.
     */
    private fun tepiDepan(env: DoubleArray, idx: Int, sr: Int): Int {
        val ambang = 0.4 * env[idx]
        var i = max(1, idx - (0.04 * sr).toInt())
        while (i < idx) {
            if (env[i] >= ambang && env[i] >= env[i - 1] && env[i] >= env[i + 1]) return i
            i++
        }
        return idx
    }

    /**
     * Selang bertanda (chirp lain - chirp sendiri) dalam ms. Urutan chirp tidak penting:
     * jumlah dua selang tetap 2D/v. Jeda antar-chirp sengaja pendek (~0,35 s) agar galat drift
     * jam kristal (T x selisih ppm) kecil.
     */
    fun ukurSelang(rek: DoubleArray, sr: Int, jedaMinS: Double = 0.15, rasioMin: Double = 8.0): Hasil {
        if (rek.size < sr) return Hasil(false, alasan = "Rekaman terlalu pendek.")
        val env = selubung(rek, sr)
        val lantai = medianKasar(env)

        val s = puncakDi(env, 0, env.size)
        if (s.idx < 0 || s.maks / lantai < rasioMin) {
            return Hasil(false, alasan = "Bunyi dari HP ini tidak terdeteksi. Naikkan volume media.")
        }
        val jeda = Math.round(jedaMinS * sr).toInt()
        val kiri = puncakDi(env, 0, s.idx - jeda)
        val kanan = puncakDi(env, s.idx + jeda, env.size)
        val l = if (kiri.maks >= kanan.maks) kiri else kanan
        if (l.idx < 0 || l.maks / lantai < rasioMin || l.maks < 0.02 * s.maks) {
            return Hasil(
                false,
                alasan = "Bunyi dari HP lain tidak terdeteksi. Naikkan volume, arahkan speaker ke HP lain, atau dekatkan."
            )
        }
        val ts = halusi(env, tepiDepan(env, s.idx, sr)) / sr
        val tl = halusi(env, tepiDepan(env, l.idx, sr)) / sr
        return Hasil(true, selangMs = (tl - ts) * 1000.0)
    }

    // ---------- fisika & regresi ----------

    fun vTeori(suhuC: Double) = 331.3 * sqrt(1 + suhuC / 273.15)

    class Reg(val a: Double, val b: Double, val db: Double, val r2: Double, val n: Int)

    /** y = a + b x (OLS). */
    fun regresi(xs: List<Double>, ys: List<Double>): Reg? {
        val n = min(xs.size, ys.size)
        if (n < 2) return null
        val xb = xs.take(n).average()
        val yb = ys.take(n).average()
        var sxx = 0.0
        var sxy = 0.0
        var syy = 0.0
        for (i in 0 until n) {
            val dx = xs[i] - xb
            val dy = ys[i] - yb
            sxx += dx * dx; sxy += dx * dy; syy += dy * dy
        }
        if (sxx == 0.0) return null
        val b = sxy / sxx
        val a = yb - b * xb
        val sse = max(syy - b * sxy, 0.0)
        val s2 = if (n > 2) sse / (n - 2) else 0.0
        val r2 = if (syy > 0) 1 - sse / syy else 1.0
        return Reg(a, b, sqrt(s2 / sxx), r2, n)
    }

    fun vDariGradien(bMsPerM: Double, dbMsPerM: Double): Pair<Double, Double> {
        val v = 2000.0 / bMsPerM
        return Pair(v, abs(v) * abs(dbMsPerM / bMsPerM))
    }
}
