package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataPraktikumTest {
    private val v = 346.0
    private val a = -0.8 // ms, koreksi geometri
    private fun dt(d: Double, galat: Double = 0.0) = 2 * d / v * 1000 + a + galat
    private fun titik(d: Double, galat: Double = 0.0) = Titik.buat(d, dt(d, galat), Ranging.Bunyi.BAWAAN, 2, 27.0)

    @Test fun ringkasanPerJarakDenganUlangan() {
        val data = listOf(titik(1.0, 0.02), titik(2.0), titik(1.0, -0.02), titik(1.01, 0.0), titik(3.0))
        val g = DataPraktikum.perJarak(data, intersep = a)
        assertEquals(listOf(3, 1, 1), g.map { it.n })
        assertEquals(1.0033, g[0].jarak, 1e-3)
        // simpangan baku 3 ulangan: Δt = x+0,02 ; x−0,02 ; x+0,058 (titik 1,01 m sedikit lebih jauh)
        assertEquals(0.0389, g[0].dtSd, 0.002)
        assertEquals(0.0, g[1].dtSd, 1e-12)           // satu titik -> SD 0
        assertEquals(v, g[2].vKoreksi!!, 0.5)         // v terkoreksi kembali ke 346
    }

    @Test fun titikSalahUkurDitandai() {
        val bersih = listOf(1.0, 2.0, 3.0, 4.0, 5.0, 2.0, 3.0).map { titik(it, 0.03 * Math.sin(it * 7)) }
        assertTrue(DataPraktikum.menyimpang(bersih).isEmpty())
        val kotor = bersih + titik(4.0, 1.5) // 1,5 ms terlalu lama (mis. jarak salah ketik / pantulan)
        assertEquals(setOf(kotor.size - 1), DataPraktikum.menyimpang(kotor))
        // terlalu sedikit titik -> tidak menilai
        assertTrue(DataPraktikum.menyimpang(kotor.take(3)).isEmpty())
    }

    @Test fun rencanaJarakDanUlangan() {
        val data = listOf(titik(1.0), titik(1.05), titik(0.98), titik(2.1), titik(4.0))
        val r = DataPraktikum.rencana(data)
        assertEquals(listOf(3, 1, 0, 1, 0), r.map { it.n })
        assertEquals(2.0, DataPraktikum.berikutnya(r, 3)!!, 1e-9)
        assertEquals(3.0, DataPraktikum.berikutnya(r, 1)!!, 1e-9)
        val lengkap = DataPraktikum.TARGET.flatMap { d -> List(3) { titik(d) } }
        assertNull(DataPraktikum.berikutnya(DataPraktikum.rencana(lengkap), 3))
    }

    @Test fun suhuPerTitikTersimpan() {
        val p = Titik.buat(2.0, 11.5, Ranging.Bunyi.BAWAAN, 3, 29.5)
        val b = Titik.dariTeks(Titik.keTeks(listOf(p, Titik.buat(1.0, 5.0, Ranging.Bunyi.BAWAAN, 2))))
        assertEquals(29.5, Titik.suhu(b[0])!!, 1e-9)
        assertNull(Titik.suhu(b[1]))
        assertEquals(3, Titik.hp(b[0]))
        // format v1.2–1.7 (7 kolom, tanpa suhu) tetap terbaca
        val lama = Titik.dariTeks("1.5,8.2,2000,6000,60,30,2")
        assertEquals(1, lama.size); assertNull(Titik.suhu(lama[0]))
    }

    @Test fun protokolMembawaKualitasDanSuhu() {
        assertEquals(Protokol.Pesan.Hasil(1, 352.5, 41.5), Protokol.baca(Protokol.hasil(1, 352.5, 41.5)))
        assertEquals(Protokol.Pesan.Hasil(1, 352.5, 0.0), Protokol.baca("HASIL2;1;352.5")) // versi lama
        assertEquals(Protokol.Pesan.Titik(2.0, 11.6, 28.0), Protokol.baca(Protokol.titik(2.0, 11.6, 28.0)))
        assertEquals("kuat", Ranging.kualitas(45.0))
        assertEquals("cukup", Ranging.kualitas(20.0))
        assertEquals("lemah", Ranging.kualitas(9.0))
    }
}
