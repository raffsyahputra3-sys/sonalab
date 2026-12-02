package id.sonalab

import java.util.Random
import kotlin.math.abs
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Simulasi banyak HP pemancar: HP 1 (slot 0) di tengah, HP 2..4 (slot 1..3) di jarak berbeda.
 * Tiap HP: jam rekam mulai berbeda (latensi Bluetooth), drift kristal berbeda, jarak speaker->mic
 * di dalam HP, derau, dan pantulan. v hanya dihitung dari data simulasi (tanpa nilai teori).
 */
class MultiHpTest {
    private val sr = Ranging.SR
    private val c = 346.2

    private class Hp(val x: Double, val y: Double, val mulai: Double, val eps: Double)

    /** Rekaman HP ke-i: semua HP berbunyi di slot masing-masing (menurut jamnya sendiri). */
    private fun rekaman(hp: List<Hp>, i: Int, b: Ranging.Bunyi, seed: Long, internal: Double = 0.1, pantulan: Boolean = true): DoubleArray {
        val n = (5.0 * sr).toInt()
        val rek = DoubleArray(n)
        val ch = Ranging.chirp(sr, 0.0, b)
        val amp = b.persen / 100.0
        val rnd = Random(seed)
        for (k in 0 until n) rek[k] += 0.02 * (rnd.nextDouble() - 0.5)
        fun taruh(tGlobal: Double, a: Double) {
            val awal = Math.round((tGlobal - hp[i].mulai) * sr * (1 + hp[i].eps)).toInt()
            for (k in ch.indices) if (awal + k in 0 until n) rek[awal + k] += a * ch[k]
        }
        hp.forEachIndexed { j, h ->
            // HP j berbunyi pada waktu slot-nya menurut jamnya sendiri
            val tBunyi = h.mulai + Ranging.waktuSlot(j) / (1 + h.eps)
            if (j == i) {
                taruh(tBunyi + internal / c, amp)
            } else {
                val d = hypot(h.x - hp[i].x, h.y - hp[i].y)
                val a = amp * 0.6 / maxOf(d, 0.5)
                taruh(tBunyi + d / c, a)
                if (pantulan) taruh(tBunyi + d / c + 0.004, a * 1.4) // pantulan lebih kuat dari bunyi langsung
            }
        }
        return rek
    }

    /** Jalankan satu putaran ukur: kembalikan dt (ms) pasangan HP 1 - HP k untuk k = 1..n-1. */
    private fun putaran(hp: List<Hp>, b: Ranging.Bunyi, seed: Long = 3): Map<Int, Double> {
        val slots = hp.indices.toList()
        val pusat = Ranging.ukurSelangBanyak(rekaman(hp, 0, b, seed), sr, 0, slots.drop(1), b)
        return slots.drop(1).associateWith { k ->
            val klien = Ranging.ukurSelangBanyak(rekaman(hp, k, b, seed + k), sr, k, listOf(0), b)[0]!!
            val a = pusat[k]!!
            assertTrue("HP ${k + 1}: ${a.alasan} ${klien.alasan}", a.ok && klien.ok)
            a.selangMs + klien.selangMs
        }
    }

    private fun tataLetak(skala: Double = 1.0) = listOf(
        Hp(0.0, 0.0, 0.000, 0.0),
        Hp(1.0 * skala, 0.0, 0.043, 25e-6),   // HP 2: 1 m, mulai rekam 43 ms lebih lambat
        Hp(0.0, 2.5 * skala, -0.061, -30e-6), // HP 3: 2,5 m
        Hp(-4.0 * skala, 0.0, 0.088, 15e-6),  // HP 4: 4 m
    )

    @Test
    fun empatHpSekaliUkurTigaTitik() {
        val hp = tataLetak()
        val dts = putaran(hp, Ranging.Bunyi.BAWAAN)
        val jarak = mapOf(1 to 1.0, 2 to 2.5, 3 to 4.0)
        // regresi dari satu putaran saja (3 titik): intersep menyerap jarak speaker-mic
        val reg = Ranging.regresi(jarak.values.toList(), jarak.keys.map { dts[it]!! })!!
        val (v, _) = Ranging.vDariGradien(reg.b, reg.db)
        println("4 HP, 1 putaran: v = %.1f m/s, R² = %.5f".format(v, reg.r2))
        assertTrue("v=$v", abs(v - c) / c < 0.01)
    }

    @Test
    fun semuaVariasiFrekuensiKenyaringanDurasi() {
        val hp = tataLetak()
        val jarak = listOf(1.0, 2.5, 4.0)
        for ((f0, f1) in Ranging.Bunyi.PILIHAN_FREK) for (p in Ranging.Bunyi.PILIHAN_PERSEN) for (d in Ranging.Bunyi.PILIHAN_DUR) {
            val b = Ranging.Bunyi(f0, f1, p, d)
            val dts = putaran(hp, b, seed = (f0 + p + d).toLong())
            val reg = Ranging.regresi(jarak, listOf(1, 2, 3).map { dts[it]!! })!!
            val (v, _) = Ranging.vDariGradien(reg.b, reg.db)
            println("%-28s v = %.1f m/s".format(b.label, v))
            assertTrue("${b.label}: v=$v", abs(v - c) / c < 0.015)
        }
    }

    @Test
    fun duaHpTetapJalan() {
        // kasus lama (1 pemancar) lewat jalur baru
        val hp = tataLetak().take(2)
        val dt = putaran(hp, Ranging.Bunyi.BAWAAN)[1]!!
        val vKasar = 2 * 1.0 / (dt / 1000) // titik tunggal: bias karena jarak speaker-mic, tetap dekat
        assertTrue("v=$vKasar", vKasar in 300.0..420.0)
    }

    @Test
    fun hpTidakBerbunyiTerdeteksiGagal() {
        val hp = tataLetak().take(3)
        val b = Ranging.Bunyi.BAWAAN
        // rekaman HP 1 tanpa bunyi HP 3: buat ulang dengan HP 3 di sangat jauh (sinyal ~0)
        val hpSunyi = listOf(hp[0], hp[1], Hp(4000.0, 0.0, 0.0, 0.0))
        val r = Ranging.ukurSelangBanyak(rekaman(hpSunyi, 0, b, 9, pantulan = false), sr, 0, listOf(1, 2), b)
        assertTrue(r[1]!!.ok)
        assertFalse(r[2]!!.ok)
        assertTrue(r[2]!!.alasan.contains("HP 3"))
    }

    @Test
    fun protokolBolakBalik() {
        val b = Ranging.Bunyi(4000.0, 8000.0, 90, 15.0)
        val m = Protokol.baca(Protokol.mulai(b, listOf(0, 1, 2)))
        assertEquals(Protokol.Pesan.Mulai(b, listOf(0, 1, 2)), m)
        assertEquals(Protokol.Pesan.Hasil(2, -351.25), Protokol.baca(Protokol.hasil(2, -351.25)))
        assertEquals(Protokol.Pesan.Halo(3, Protokol.VERSI), Protokol.baca(Protokol.halo(3)))
        assertEquals(Protokol.Pesan.Gagal(1, "Bunyi, tidak terdeteksi"), Protokol.baca(Protokol.gagal(1, "Bunyi; tidak terdeteksi")))
        assertEquals(Protokol.Pesan.Batal, Protokol.baca("BATAL"))
        assertEquals(Protokol.Pesan.Titik(2.5, 14.123456), Protokol.baca(Protokol.titik(2.5, 14.123456)))
        // pesan versi lama / rusak tidak membuat crash
        assertTrue(Protokol.baca("MULAI;2.0") is Protokol.Pesan.TidakDikenal)
        assertTrue(Protokol.baca("MULAI2;9000;1000;60;30;0,1") is Protokol.Pesan.TidakDikenal)
        assertTrue(Protokol.baca("HASIL2;x;y") is Protokol.Pesan.TidakDikenal)
    }

    @Test
    fun tahapPengirimPenerima() {
        assertEquals(
            listOf("Tahap 1: HP 1 mengirim → HP 2 menerima", "Tahap 2: HP 2 mengirim → HP 1 menerima"),
            Tahap.daftar(listOf(0, 1)),
        )
        val tiga = listOf(0, 1, 2)
        assertEquals("Tahap 2: HP 2 mengirim → HP 1, HP 3 menerima", Tahap.daftar(tiga)[1])
        assertEquals(-1, Tahap.indeksSaatIni(tiga, 0.5))
        assertEquals(0, Tahap.indeksSaatIni(tiga, Ranging.waktuSlot(0) + 0.1))
        assertEquals(1, Tahap.indeksSaatIni(tiga, Ranging.waktuSlot(1) + 0.1))
        assertEquals(2, Tahap.indeksSaatIni(tiga, Ranging.waktuSlot(2) + 0.1))
        assertEquals(3, Tahap.indeksSaatIni(tiga, 4.5))
        assertTrue(Tahap.statusSaatIni(tiga, 4.5).contains("selesai"))
    }

    @Test
    fun simpanDataLamaDanBaru() {
        val lama = Titik.dariTeks("1.0,5.5;2.0,11.3")
        assertEquals(2, lama.size)
        assertEquals(Ranging.Bunyi.BAWAAN, Titik.bunyi(lama[0]))
        val baru = listOf(Titik.buat(1.5, 8.25, Ranging.Bunyi(8000.0, 12000.0, 30, 60.0), 4))
        val bolak = Titik.dariTeks(Titik.keTeks(baru))
        assertEquals(1, bolak.size)
        assertEquals(8.25, bolak[0][1], 1e-9)
        assertEquals(Ranging.Bunyi(8000.0, 12000.0, 30, 60.0), Titik.bunyi(bolak[0]))
        assertEquals(4, Titik.hp(bolak[0]))
        assertTrue(Titik.dariTeks("").isEmpty())
    }

    @Test
    fun bandingkanVariasi() {
        val data = ArrayList<DoubleArray>()
        listOf(Ranging.Bunyi(1000.0, 3000.0), Ranging.Bunyi(8000.0, 12000.0)).forEach { b ->
            listOf(1.0, 2.0, 3.0).forEach { d -> data.add(Titik.buat(d, 2 * d / c * 1000 - 0.6, b, 2)) }
        }
        assertEquals(listOf(Variasi.Jenis.FREK), Variasi.yangBervariasi(data))
        val g = Variasi.kelompok(data, Variasi.Jenis.FREK)
        assertEquals(2, g.size)
        g.forEach { assertEquals(c, it.v!!, 0.1) }
        // laporan memuat kolom variasi dan tabel perbandingan
        val r = Laporan.ringkas(data, 27.0)
        assertTrue(Laporan.tabelData(r).contains("| HP 2 | 8–12 kHz | 60% | 30 ms |"))
        assertTrue(Laporan.analisis(r).contains("| Frekuensi | 1–3 kHz |"))
        assertEquals("", Laporan.perbandinganVariasi(Laporan.ringkas(data.take(3), 27.0)))
        // satu jarak saja -> v tidak bisa dihitung
        val satu = Variasi.kelompok(listOf(Titik.buat(1.0, 5.8, Ranging.Bunyi.BAWAAN, 3)), Variasi.Jenis.HP)
        assertEquals(null, satu[0].v)
    }
}
