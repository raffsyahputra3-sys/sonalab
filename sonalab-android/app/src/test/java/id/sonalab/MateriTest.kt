package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MateriTest {
    @Test
    fun strukturModulLengkap() {
        assertEquals(6, Materi.BAB.size)
        assertEquals((1..6).toList(), Materi.BAB.map { it.nomor })
        assertEquals(Materi.BAB.size, Materi.BAB.map { it.id }.distinct().size)
        Materi.BAB.forEach { b ->
            assertTrue("${b.id} kosong", b.blok.size >= 3)
            assertTrue("${b.id} tanpa persamaan/contoh", b.blok.any { it is Materi.Blok.Persamaan || it is Materi.Blok.Tabel })
        }
        // ilustrasi yang dipakai harus dikenal IlustrasiView
        val jenis = Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Ilustrasi>().map { it.jenis }.toSet()
        assertEquals(setOf("gelombang", "tahap"), jenis)
        // aksi info menuju layar yang ada
        Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Info>().mapNotNull { it.aksiKode }.forEach {
            assertTrue(it, it in setOf("layar:ukur", "layar:hasil", "layar:siapkan", "layar:laporan", "layar:materi", "layar:desibel", "layar:praktikum"))
        }
    }

    @Test
    fun kuisValid() {
        assertEquals(10, Materi.KUIS.size)
        Materi.KUIS.forEach { s ->
            assertEquals(s.tanya, 4, s.opsi.size)
            assertTrue(s.tanya, s.benar in 0..3)
            assertEquals("opsi kembar: ${s.tanya}", 4, s.opsi.distinct().size)
            assertTrue(s.alasan.isNotBlank())
        }
        // jawaban hitungan diperiksa ulang dengan rumus
        fun kunci(i: Int) = Materi.KUIS[i].opsi[Materi.KUIS[i].benar]
        assertEquals("0,1 m", kunci(3)) // λ = 340 / 3400
        val v6 = 2 * 2.0 / ((352.0 - 340.4) / 1000)
        assertEquals("${Laporan.f(v6, 1)} m/s", kunci(5))
        assertEquals("${Laporan.f(2000.0 / 5.75, 1)} m/s", kunci(6))
        // sebaran kunci tidak menumpuk di satu huruf saja
        assertTrue(Materi.KUIS.map { it.benar }.distinct().size >= 3)
    }

    @Test
    fun contohSoalMemakaiAngkaHitungan() {
        val semua = Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Contoh>()
        assertTrue(semua.size >= 5)
        val teks = semua.joinToString("\n") { it.soal + "\n" + it.pembahasan }
        assertTrue(teks.contains(Laporan.f(Ranging.vTeori(27.0), 1)))   // 347,3
        assertTrue(teks.contains("344,8"))                               // contoh metode
        assertTrue(teks.contains("600 m"))                               // sonar
    }
}
