package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LaporanTest {
    // data sintetis: v = 346 m/s, intersep -0,8 ms
    private val data = listOf(1.0, 2.0, 3.0, 4.0, 5.0).map { d -> doubleArrayOf(d, 2 * d / 346.0 * 1000 - 0.8) }
    private val r = Laporan.ringkas(data, 27.0)

    @Test fun ringkasanBenar() {
        assertNotNull(r.v)
        assertEquals(346.0, r.v!!, 0.05)
        assertEquals(347.3, r.vTeori, 0.1)
        assertTrue(r.selisihPersen!! < 0.5)
        assertEquals(27.7, r.koreksiCm!!, 0.5) // -a x v = 0,8 ms x 346 m/s
    }

    @Test fun tanpaDataTidakCrash() {
        val kosong = Laporan.ringkas(emptyList(), 25.0)
        assertTrue(Laporan.tabelData(kosong).contains("Belum ada data"))
        assertTrue(Laporan.analisis(kosong).contains("minimal 2"))
        assertTrue(Laporan.susun(emptyMap(), emptyMap(), kosong).contains("# LAPORAN PRAKTIKUM"))
    }

    @Test fun tabelDanAnalisisMemakaiKomaDesimal() {
        val t = Laporan.tabelData(r)
        assertTrue(t.contains("| 1 | 1,000 |"))
        val a = Laporan.analisis(r)
        assertTrue(a.contains("346,0"))
        assertTrue(a.contains("R²"))
    }

    @Test fun periksaMemberiSaran() {
        assertEquals(listOf("Bagian ini belum diisi."), Laporan.periksa("tujuan", "", r))
        assertTrue(Laporan.periksa("tujuan", "agar tahu bunyi", r).isNotEmpty())
        assertTrue(Laporan.periksa("tujuan", Laporan.bagian("tujuan").contoh, r).isEmpty())
        // kerangka belum diisi -> ditandai
        assertTrue(Laporan.periksa("kesimpulan", Laporan.kerangkaKesimpulan(r), r).any { it.contains("...") })
        // kesimpulan lengkap
        val k = "1. Cepat rambat bunyi di udara adalah (346,0 ± 0,3) m/s.\n2. Berbeda 0,4% dari teori 347,3 m/s, sehingga sesuai.\n3. Linear."
        assertTrue(Laporan.periksa("kesimpulan", k, r).isEmpty())
        // kesimpulan tanpa angka v
        assertTrue(Laporan.periksa("kesimpulan", "Bunyi merambat sesuai teori.", r).any { it.contains("nilai v") })
        // identitas
        assertTrue(Laporan.periksa("identitas", "", r, mapOf("nama" to "Raffa")).isNotEmpty())
        assertTrue(Laporan.periksa("identitas", "", r, mapOf("nama" to "Raffa", "kelas" to "XI IPA 2", "tanggal" to "2 Desember 2026")).isEmpty())
        // contoh bawaan lolos pemeriksaan
        listOf("judul", "teori", "alat", "langkah", "pustaka").forEach { id ->
            assertTrue("contoh $id seharusnya lolos", Laporan.periksa(id, Laporan.bagian(id).contoh, r).isEmpty())
        }
    }

    @Test fun susunLengkapDanUrut() {
        val md = Laporan.susun(mapOf("nama" to "Raffa", "kelas" to "XI"), mapOf("tujuan" to "1. Menentukan v."), r)
        val urut = listOf("A. Tujuan", "B. Dasar Teori", "C. Alat", "D. Langkah", "E. Data", "F. Analisis", "G. Pembahasan", "H. Kesimpulan", "Daftar Pustaka")
        var pos = -1
        urut.forEach { h -> val p = md.indexOf("## $h"); assertTrue("$h hilang", p > pos); pos = p }
        assertTrue(md.contains("| Nama | Raffa |"))
        assertTrue(md.contains("346,0")) // data & analisis otomatis walau belum diisi
        assertTrue(md.contains("_(belum diisi)_"))
    }

    @Test fun markdownKeHtml() {
        val md = Laporan.susun(mapOf("nama" to "A <b>"), mapOf("tujuan" to "1. Menentukan v.\n2. Membandingkan."), r)
        val h = Laporan.keHtml(md)
        assertTrue(h.contains("<h1>LAPORAN PRAKTIKUM FISIKA</h1>"))
        assertTrue(h.contains("<table"))
        assertTrue(h.contains("<th>Keterangan</th>"))
        assertFalse("baris pemisah tabel tidak boleh jadi sel", h.contains("<td>---</td>"))
        assertTrue(h.contains("<ol>") && h.contains("<li>Menentukan v.</li>"))
        assertTrue("HTML harus di-escape", h.contains("A &lt;b&gt;"))
        assertTrue(h.contains("<i>Data diukur dengan aplikasi SonaLab.</i>"))
    }
}
