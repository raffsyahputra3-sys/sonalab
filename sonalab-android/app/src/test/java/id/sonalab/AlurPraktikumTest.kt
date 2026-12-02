package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlurPraktikumTest {
    private fun k(bt: Boolean = true, izin: Boolean = true, pasang: Int = 1, peran: Int = 0, nyambung: Boolean = false,
                  penerima: Int = 0, jarak: Boolean = false, n: Int = 0) =
        AlurPraktikum.Keadaan(bt, izin, pasang, peran, nyambung, penerima, jarak, n)

    @Test
    fun pengirimMajuLangkahDemiLangkah() {
        fun aktifId(x: AlurPraktikum.Keadaan) = AlurPraktikum.pengirim(x).let { it[AlurPraktikum.aktif(it)].id }
        assertEquals("izin", aktifId(k(bt = false)))
        assertEquals("pasang", aktifId(k(pasang = 0)))
        assertEquals("tunggu", aktifId(k(peran = 1)))
        assertEquals("jarak", aktifId(k(peran = 1, nyambung = true, penerima = 1)))
        assertEquals("ukur", aktifId(k(peran = 1, nyambung = true, penerima = 2, jarak = true, n = 1)))
        // semua selesai -> tetap di langkah terakhir
        assertEquals("ukur", aktifId(k(peran = 1, nyambung = true, penerima = 1, jarak = true, n = 5)))
        // jarak terisi tapi belum ada Penerima: belum dianggap selesai
        assertFalse(AlurPraktikum.pengirim(k(peran = 1, jarak = true))[3].selesai)
    }

    @Test
    fun penerimaMajuLangkahDemiLangkah() {
        fun aktifId(x: AlurPraktikum.Keadaan) = AlurPraktikum.penerima(x).let { it[AlurPraktikum.aktif(it)].id }
        assertEquals("izin", aktifId(k(izin = false)))
        assertEquals("sambung", aktifId(k()))
        assertEquals("sambung", aktifId(k(peran = 2))) // sedang menyambung
        assertEquals("siap", aktifId(k(peran = 2, nyambung = true)))
        // sudah tersambung walau daftar terpasang tidak terbaca -> langkah pasang dianggap selesai
        assertTrue(AlurPraktikum.penerima(k(pasang = 0, peran = 2, nyambung = true))[1].selesai)
    }

    @Test
    fun jarak() {
        assertEquals(1.5, AlurPraktikum.bacaJarak("1,5")!!, 1e-9)
        assertEquals(2.25, AlurPraktikum.bacaJarak(" 2.25 ")!!, 1e-9)
        assertNull(AlurPraktikum.bacaJarak("0"))
        assertNull(AlurPraktikum.bacaJarak("abc"))
        assertNull(AlurPraktikum.bacaJarak(null))
        assertEquals("1.50", AlurPraktikum.tulisJarak(1.5))
        assertEquals(1.0, AlurPraktikum.saranJarak(emptyList()), 1e-9)
        assertEquals(3.0, AlurPraktikum.saranJarak(listOf(1.0, 2.02)), 1e-9)
        assertEquals(6.0, AlurPraktikum.saranJarak(listOf(1.0, 2.0, 3.0, 4.0, 5.0)), 1e-9)
        assertEquals(2.0, AlurPraktikum.geser(1.5, 1), 1e-9)
        assertEquals(0.5, AlurPraktikum.geser(0.5, -1), 1e-9)
        assertEquals(1.5, AlurPraktikum.geser(1.2, 1), 1e-9) // dibulatkan ke kelipatan 0,5
        assertEquals(1.5, AlurPraktikum.geser(null, 1), 1e-9)
    }
}
