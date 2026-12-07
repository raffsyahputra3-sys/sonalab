package id.sonalab

import id.sonalab.Rumus.Akar
import id.sonalab.Rumus.Baris
import id.sonalab.Rumus.Indeks
import id.sonalab.Rumus.Kata
import id.sonalab.Rumus.Pecahan
import id.sonalab.Rumus.Simbol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RumusTest {
    @Test fun pecahanDanVariabel() {
        assertEquals(Baris(listOf(Kata("v", true), Simbol("="), Pecahan(Kata("s", true), Kata("t", true)))), Rumus.urai("v = \\frac{s}{t}"))
        assertEquals("v = s / t", Rumus.polos(Rumus.urai("v = \\frac{s}{t}")))
    }

    @Test fun indeksDanKataTegak() {
        val n = Rumus.urai("Δt_A = T_0 + \\frac{D}{v}") as Baris
        assertEquals(Indeks(Kata("Δt", true), Kata("A", true), null), n.isi[0])
        assertEquals(Indeks(Kata("T", true), Simbol("0"), null), n.isi[2])
        // log & kata panjang tegak; indeks bergrup
        val ti = Rumus.urai("TI = 10 \\log \\frac{I}{I_0}") as Baris
        assertEquals(Kata("log", false), ti.isi[3])
        val g = Rumus.urai("v_{teori}")
        assertEquals(Indeks(Kata("v", true), Kata("teori", false), null), g)
        // indeks bawah & atas sekaligus
        assertEquals(Indeks(Kata("x", true), Simbol("1"), Simbol("2")), Rumus.urai("x_1^2"))
    }

    @Test fun akarBersarangDanAngkaDesimal() {
        val n = Rumus.urai("v = 331,3 \\cdot \\sqrt{1 + \\frac{T}{273,15}}") as Baris
        assertEquals(Simbol("331,3"), n.isi[2])
        assertEquals(Simbol("·"), n.isi[3])
        val akar = n.isi[4] as Akar
        assertTrue((akar.isi as Baris).isi.last() is Pecahan)
        assertEquals("v = 331,3 · √(1 + T / 273,15)", Rumus.polos(n))
        assertEquals(Akar(Pecahan(Kata("E", true), Kata("ρ", true))), (Rumus.urai("v = \\sqrt{\\frac{E}{ρ}}") as Baris).isi[2])
    }

    @Test fun simbolKhususDanMasukanRusakTidakCrash() {
        val n = Rumus.urai("galat = \\frac{|v − v_{teori}|}{v_{teori}} \\times 100\\%") as Baris
        assertEquals(Kata("galat", false), n.isi[0])
        assertEquals(Simbol("×"), n.isi[3]); assertEquals(Simbol("%"), n.isi.last())
        assertEquals(Indeks(Kata("r", true), null, Simbol("2")), (Rumus.urai("4π r^2") as Baris).isi.last())
        // kurung kurawal tidak seimbang / kosong tetap terurai
        Rumus.urai("\\frac{a}{"); Rumus.urai("x_"); Rumus.urai("}}{"); Rumus.urai("")
    }

    @Test fun semuaRumusMateriTerurai() {
        val semua = Materi.BAB.flatMap { it.rumus }
        assertTrue(semua.size >= 30)
        semua.forEach { r ->
            val t = Rumus.polos(Rumus.urai(r.rumus))
            assertTrue("${r.rumus} -> $t", t.isNotBlank() && !t.contains("\\") && !t.contains("{") && !t.contains("}"))
        }
    }
}
