package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MateriTest {
    private fun f(x: Double, d: Int) = Laporan.f(x, d)

    @Test
    fun strukturModulLengkap() {
        assertEquals(9, Materi.BAB.size)
        assertEquals((1..9).toList(), Materi.BAB.map { it.nomor })
        assertEquals(Materi.BAB.size, Materi.BAB.map { it.id }.distinct().size)
        // tujuh bab materi SMA dulu, lalu dua bab praktikum
        assertEquals(listOf(false, false, false, false, false, false, false, true, true), Materi.BAB.map { it.praktikum })
        Materi.BAB.forEach { b ->
            assertTrue("${b.id}: minimal 1 rumus", b.rumus.isNotEmpty())
            assertTrue("${b.id}: minimal 2 latihan", b.latihan.size >= 2)
            assertTrue("${b.id}: perlu penjelasan", b.blok.any { it is Materi.Blok.Paragraf || it is Materi.Blok.Poin })
        }
        // bab materi SMA punya contoh soal berpembahasan
        Materi.BAB.filter { !it.praktikum }.forEach { b ->
            assertTrue("${b.id}: perlu contoh soal", b.blok.any { it is Materi.Blok.Contoh })
        }
        val jenis = Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Ilustrasi>().map { it.jenis }.toSet()
        assertEquals(setOf("gelombang", "tahap"), jenis)
        Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Info>().mapNotNull { it.aksiKode }.forEach {
            assertTrue(it, it in setOf("layar:hasil", "layar:laporan", "layar:materi", "layar:desibel", "layar:praktikum"))
        }
    }

    private fun cekSoal(tanya: String, opsi: List<String>, benar: Int) {
        assertEquals(tanya, 4, opsi.size)
        assertTrue(tanya, benar in 0..3)
        assertEquals("opsi kembar: $tanya", 4, opsi.distinct().size)
    }

    @Test
    fun latihanDanKuisValid() {
        val latihan = Materi.BAB.flatMap { it.latihan }
        assertTrue(latihan.size >= 20)
        latihan.forEach { cekSoal(it.soal, it.opsi, it.benar); assertTrue(it.pembahasan.isNotBlank()) }
        assertEquals(15, Materi.KUIS.size)
        Materi.KUIS.forEach { cekSoal(it.tanya, it.opsi, it.benar); assertTrue(it.alasan.isNotBlank()) }
        // kunci tidak menumpuk di satu huruf
        assertTrue((latihan.map { it.benar } + Materi.KUIS.map { it.benar }).distinct().size >= 3)
    }

    /** Jawaban yang berupa angka harus sama dengan hitungan rumus. */
    @Test
    fun kunciHitunganBenar() {
        fun kunciLatihan(awalSoal: String) = Materi.BAB.flatMap { it.latihan }.first { it.soal.startsWith(awalSoal) }.let { it.opsi[it.benar] }
        fun kunciKuis(awalSoal: String) = Materi.KUIS.first { it.tanya.startsWith(awalSoal) }.let { it.opsi[it.benar] }
        val K = Materi.Kunci

        assertEquals("${f(K.periode500ms, 0)} ms", kunciLatihan("Periode bunyi"))
        assertEquals("${f(K.f170, 0)} Hz", kunciLatihan("Bunyi dengan panjang gelombang 2 m"))
        assertEquals("1.020 m", kunciLatihan("Kilat terlihat")); assertEquals(1020.0, K.petir3s, 1e-9)
        assertEquals("${f(K.v15, 0)} m/s", kunciLatihan("Cepat rambat bunyi di udara bersuhu 15"))
        assertEquals("${f(K.gemaTebing, 0)} m", kunciLatihan("Seseorang berteriak"))
        assertEquals("20", kunciLatihan("Garpu tala 256"))
        assertEquals("${f(K.pipaTerbukaF0, 0)} Hz", kunciLatihan("Pipa organa terbuka"))
        assertEquals("600 Hz", kunciLatihan("Nada dasar sebuah dawai 200 Hz"))
        assertEquals("1 : 3 : 5", kunciLatihan("Perbandingan frekuensi nada dasar"))
        assertEquals("${f(K.ti100Sumber, 0)} dB", kunciLatihan("Satu sumber bunyi bertaraf intensitas 40"))
        assertEquals("${f(K.tiJarak20, 0)} dB", kunciLatihan("Taraf intensitas di jarak 2 m"))
        assertEquals("1.050 Hz", kunciLatihan("Pendengar bergerak 17 m/s")); assertEquals(1050.0, K.dopplerPendengar, 1e-9)
        assertEquals("${f(K.dopplerKereta, 1)} Hz", kunciLatihan("Kereta membunyikan"))
        assertEquals("${f(K.sonar06, 0)} m", kunciLatihan("Pulsa sonar"))
        assertEquals("${f(K.vMetode, 1)} m/s", kunciLatihan("Δt_A = 352,0 ms"))
        assertEquals("${f(K.vGradien, 1)} m/s", kunciLatihan("Gradien grafik"))

        // nilai contoh soal
        assertEquals(0.5, K.lambda680, 1e-12)
        assertEquals(5000.0, K.vBaja, 1e-6)
        assertEquals(1500.0, K.vAir, 1e-6)
        assertEquals(347.0, K.vGas27, 0.1)
        assertEquals(50.0, K.dawaiF0, 1e-9)
        assertEquals(250.0, K.pipaTertutupF0, 1e-9)
        assertEquals(343.0, K.tabungV, 0.1)
        assertEquals(100.0, K.speakerTI, 1e-9)
        assertEquals(722.5, K.dopplerMendekat, 1e-9)
        assertEquals(642.2, K.dopplerMenjauh, 0.05)
        // Doppler: mendekat menaikkan, menjauh menurunkan frekuensi
        assertTrue(K.dopplerMendekat > 680 && K.dopplerMenjauh < 680)

        // kuis
        assertEquals("0,1 m", kunciKuis("Bunyi 3.400 Hz"))
        assertEquals("340 m", kunciKuis("Gema dari dinding"))
        assertEquals("6 Hz", kunciKuis("Dua garpu tala 440"))
        assertEquals("${f(100.0 / (2 * 0.5), 0)} Hz", kunciKuis("Gelombang pada dawai"))
        assertEquals("${f(70 + 10 * Math.log10(10.0), 0)} dB", kunciKuis("Satu sumber bertaraf intensitas 70"))
        assertEquals("${f(2000.0 / 5.75, 1)} m/s", kunciKuis("Gradien grafik"))
    }

    @Test
    fun contohSoalMemakaiAngkaHitungan() {
        val teks = Materi.BAB.flatMap { it.blok }.filterIsInstance<Materi.Blok.Contoh>().joinToString("\n") { it.soal + "\n" + it.pembahasan }
        assertTrue(teks.contains(Laporan.f(Ranging.vTeori(27.0), 1)))  // 347,3
        assertTrue(teks.contains("344,8"))                                // metode SonaLab
        assertTrue(teks.contains("600 m"))                                // sonar
        assertTrue(teks.contains("722,5 Hz"))                             // Doppler
        assertTrue(teks.contains("343,0 m/s"))                            // tabung resonansi
    }
}
