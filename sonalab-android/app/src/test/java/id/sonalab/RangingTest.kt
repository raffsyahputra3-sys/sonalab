package id.sonalab

import java.util.Random
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Evaluasi galat perhitungan dua-HP secara simulasi (jam beda, drift kristal,
 * jarak speaker-mic di dalam HP, pantulan). Tidak ada nilai teori yang dimasukkan
 * ke perhitungan: v hanya berasal dari data.
 */
class RangingTest {
    private val sr = Ranging.SR
    private val c = 346.2

    /** Rekaman satu HP. eps = galat jam rekam (ppm/1e6). internal = jarak speaker->mic di HP sendiri. */
    private fun rekam(
        mulai: Double, panjang: Double, eps: Double, tSelf: Double, tOther: Double,
        D: Double, internal: Double, pantulanMs: Double = 0.0, ampPantulan: Double = 0.0,
    ): DoubleArray {
        val n = (panjang * sr).toInt()
        val rek = DoubleArray(n)
        val ch = Ranging.chirp(sr)
        val rnd = Random(7)
        fun taruh(tGlobal: Double, amp: Double) {
            val awal = Math.round((tGlobal - mulai) * sr * (1 + eps)).toInt()
            for (i in ch.indices) if (awal + i in 0 until n) rek[awal + i] += amp * ch[i]
        }
        for (i in 0 until n) rek[i] += 0.02 * (rnd.nextDouble() - 0.5)
        taruh(tSelf + internal / c, 1.0)
        taruh(tOther + D / c, 0.15)
        if (ampPantulan > 0) taruh(tOther + D / c + pantulanMs / 1000, ampPantulan)
        return rek
    }

    /** Kembalikan v hasil satu pengukuran (jumlah dua selang). */
    private fun ukurV(
        D: Double, gap: Double, epsA: Double, epsB: Double, internal: Double,
        pantulanMs: Double = 0.0, ampPantulan: Double = 0.0,
    ): Double {
        val tA = 1.5
        val tB = 1.5 + gap
        val a = Ranging.ukurSelang(rekam(0.0, 6.0, epsA, tA, tB, D, internal, pantulanMs, ampPantulan), sr)
        val b = Ranging.ukurSelang(rekam(0.21, 6.0, epsB, tB, tA, D, internal, pantulanMs, ampPantulan), sr)
        assertTrue(a.alasan + b.alasan, a.ok && b.ok)
        val dt = (a.selangMs + b.selangMs) / 1000.0
        return 2 * D / dt
    }

    @Test
    fun jedaPendekMengurangiGalatDrift() {
        val D = 2.0
        val epsA = 40e-6
        val epsB = -40e-6
        val galatLama = abs(ukurV(D, 3.0, epsA, epsB, 0.0) - c) / c // jeda 3 detik (versi awal)
        val galatBaru = abs(ukurV(D, 0.35, epsA, epsB, 0.0) - c) / c // jeda 0,35 detik
        println("galat drift: jeda 3 s = %.2f %%, jeda 0,35 s = %.2f %%".format(galatLama * 100, galatBaru * 100))
        assertTrue(galatBaru < 0.01)
        assertTrue(galatBaru < galatLama)
    }

    @Test
    fun gradienRegresiKebalDenganJarakSpeakerMic() {
        // jarak speaker-mic 0,12 m di tiap HP: titik tunggal v = 2D/dt bias, gradien tidak.
        val ds = listOf(1.0, 2.0, 3.0, 4.0, 5.0)
        val dts = ds.map { ukurV(it, 0.35, 20e-6, -20e-6, 0.12) } // v titik tunggal
        // ubah ke dt (ms) = 2D/v * 1000
        val dtMs = ds.indices.map { 2 * ds[it] / dts[it] * 1000.0 }
        val reg = Ranging.regresi(ds, dtMs)!!
        val (v, _) = Ranging.vDariGradien(reg.b, reg.db)
        val vTitikDekat = dts[0]
        println("v gradien = %.1f, v titik D=1 m = %.1f (bias), intersep = %.3f ms".format(v, vTitikDekat, reg.a))
        assertTrue(abs(v - c) / c < 0.01)
        assertTrue(vTitikDekat > c * 1.05) // bias titik tunggal > 5%
    }

    @Test
    fun pantulanLebihKuatTidakMenggeser() {
        // pantulan 4 ms setelah bunyi langsung, amplitudo 2x lebih kuat dari langsung
        val v = ukurV(3.0, 0.35, 0.0, 0.0, 0.0, pantulanMs = 4.0, ampPantulan = 0.30)
        println("v dengan pantulan kuat = %.1f".format(v))
        assertTrue(abs(v - c) / c < 0.02)
    }
}
