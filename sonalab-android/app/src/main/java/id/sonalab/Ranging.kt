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

    /** Jarak waktu antar-slot pemancar (s). Slot 0 = HP 1 (pusat), slot k = HP pemancar ke-k. */
    const val SLOT_S = 0.35
    /** Waktu bunyi slot 0 setelah perekaman dimulai (s). */
    const val JEDA_AWAL_S = 1.5
    /** Toleransi selisih waktu mulai rekam antar-HP (latensi Bluetooth), s. Harus < SLOT_S / 2. */
    const val TOLERANSI_S = 0.15
    const val MAKS_PEMANCAR = 3

    /**
     * Parameter bunyi yang bisa divariasikan dalam percobaan.
     * persen = kenyaringan (amplitudo % skala penuh), durMs = panjang chirp.
     */
    data class Bunyi(val f0: Double = 2000.0, val f1: Double = 6000.0, val persen: Int = 60, val durMs: Double = 30.0) {
        val label get() = "%s–%s kHz · %d%% · %.0f ms".format(khz(f0), khz(f1), persen, durMs)
        val labelFrek get() = "${khz(f0)}–${khz(f1)} kHz"
        companion object {
            val BAWAAN = Bunyi()
            private fun khz(f: Double) = if (f % 1000.0 == 0.0) "%.0f".format(f / 1000) else "%.1f".format(f / 1000)
            val PILIHAN_FREK = listOf(1000.0 to 3000.0, 2000.0 to 6000.0, 4000.0 to 8000.0, 8000.0 to 12000.0)
            val PILIHAN_PERSEN = listOf(30, 60, 90)
            val PILIHAN_DUR = listOf(15.0, 30.0, 60.0)
        }
    }

    fun chirp(sr: Int, fase: Double = 0.0, b: Bunyi = Bunyi.BAWAAN): DoubleArray {
        val n = Math.round(sr * b.durMs / 1000.0).toInt()
        val t = n.toDouble() / sr
        val k = (b.f1 - b.f0) / t
        return DoubleArray(n) { i ->
            val ti = i.toDouble() / sr
            val w = 0.5 - 0.5 * cos(2 * PI * i / (n - 1))
            w * cos(2 * PI * (b.f0 * ti + 0.5 * k * ti * ti) + fase)
        }
    }

    /** Waktu bunyi slot ke-k sejak rekaman dimulai (s). */
    fun waktuSlot(k: Int) = JEDA_AWAL_S + SLOT_S * k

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

    private fun selubung(rek: DoubleArray, sr: Int, bunyi: Bunyi = Bunyi.BAWAAN): DoubleArray {
        val tc = chirp(sr, 0.0, bunyi)
        val ts = chirp(sr, PI / 2, bunyi)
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

    /** rasio = kuat puncak bunyi HP lain dibanding derau latar (makin besar makin jelas). */
    class Hasil(val ok: Boolean, val selangMs: Double = 0.0, val alasan: String = "", val rasio: Double = 0.0)

    /** Label kualitas sinyal dari rasio puncak/derau. */
    fun kualitas(rasio: Double) = when {
        rasio >= 30 -> "kuat"
        rasio >= 14 -> "cukup"
        else -> "lemah"
    }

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
    fun ukurSelang(rek: DoubleArray, sr: Int, jedaMinS: Double = 0.15, rasioMin: Double = 8.0, bunyi: Bunyi = Bunyi.BAWAAN): Hasil {
        if (rek.size < sr) return Hasil(false, alasan = "Rekaman terlalu pendek.")
        val env = selubung(rek, sr, bunyi)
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
        return Hasil(true, selangMs = (tl - ts) * 1000.0, rasio = l.maks / lantai)
    }

    /**
     * Versi banyak pemancar. Semua HP berbunyi bergiliran per slot (jarak SLOT_S). Di rekaman HP ini,
     * bunyi sendiri = puncak terkuat; bunyi slot j dicari di jendela
     *   t_sendiri + (j - slotSaya) x SLOT_S  ± TOLERANSI_S
     * Hasil: selang bertanda (bunyi slot j - bunyi sendiri) untuk tiap slot j.
     * Untuk pasangan (i, j): selang_i(j) + selang_j(i) = 2 D_ij / v, seperti versi dua HP.
     */
    fun ukurSelangBanyak(
        rek: DoubleArray, sr: Int, slotSaya: Int, slotLain: List<Int>,
        bunyi: Bunyi = Bunyi.BAWAAN, rasioMin: Double = 8.0,
    ): Map<Int, Hasil> {
        if (rek.size < sr) return slotLain.associateWith { Hasil(false, alasan = "Rekaman terlalu pendek.") }
        val env = selubung(rek, sr, bunyi)
        val lantai = medianKasar(env)
        val s = puncakDi(env, 0, env.size)
        if (s.idx < 0 || s.maks / lantai < rasioMin) {
            return slotLain.associateWith { Hasil(false, alasan = "Bunyi dari HP ini tidak terdeteksi. Naikkan kenyaringan atau volume media.") }
        }
        val ts = halusi(env, tepiDepan(env, s.idx, sr)) / sr
        val tol = (TOLERANSI_S * sr).toInt()
        return slotLain.associateWith { j ->
            val harap = s.idx + Math.round((j - slotSaya) * SLOT_S * sr).toInt()
            val p = puncakDi(env, harap - tol, harap + tol)
            if (p.idx < 0 || p.maks / lantai < rasioMin || p.maks < 0.02 * s.maks) {
                Hasil(false, alasan = "Bunyi HP ${j + 1} tidak terdeteksi. Naikkan kenyaringan, arahkan speaker, atau dekatkan.")
            } else {
                val tl = halusi(env, tepiDepan(env, p.idx, sr)) / sr
                Hasil(true, selangMs = (tl - ts) * 1000.0, rasio = p.maks / lantai)
            }
        }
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
