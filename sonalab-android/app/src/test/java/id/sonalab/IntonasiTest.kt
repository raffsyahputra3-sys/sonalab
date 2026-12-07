package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntonasiTest {
    @Test fun simbolDibacaSepertiGuru() {
        val t = Intonasi.bersihkan("v = 346,0 m/s pada 27 °C, Δt = 11,6 ms → λ = 0,5 m, f = 2 kHz, 60 dB, R² ≥ 0,99")
        assertTrue(t, t.contains("meter per sekon"))
        assertTrue(t, t.contains("derajat Celsius"))
        assertTrue(t, t.contains("delta t"))
        assertTrue(t, t.contains("milidetik"))
        assertTrue(t, t.contains("lamda"))
        assertTrue(t, t.contains("kilohertz"))
        assertTrue(t, t.contains("desibel"))
        assertTrue(t, t.contains("R kuadrat"))
        assertTrue(t, t.contains("sama dengan"))
        assertFalse(t, t.contains("→") || t.contains("m/s"))
        // kata biasa yang mengandung huruf "ms" atau "dB" tidak ikut diganti
        assertEquals("Kamsah, adb", Intonasi.bersihkan("Kamsah, adb"))
    }

    @Test fun dipecahPerKalimatDenganIntonasi() {
        val s = Intonasi.segmen("Halo! Aku Kak Gelo. Sudah siap mengukur? Jarak pertama 1 m.\nAyo mulai.")
        assertEquals(listOf("Halo!", "Aku Kak Gelo.", "Sudah siap mengukur?", "Jarak pertama 1 m.", "Ayo mulai."), s.map { it.teks.replace(" meter", " m") })
        assertTrue(s[0].nada > 1.05f)                 // seruan pembuka lebih ceria
        assertTrue(s[2].nada > 1.0f)                  // tanya naik
        assertTrue(s[3].laju < 1.0f)                  // kalimat berangka lebih pelan
        assertEquals(450L, s[3].jedaMs)               // jeda antar-paragraf lebih panjang
        assertEquals(0L, s.last().jedaMs)
        // angka desimal tidak memecah kalimat
        assertEquals(1, Intonasi.segmen("Hasilnya 346,0 m/s dan 1.000 Hz.").size)
        // tidak semua kalimat bernada sama (tidak monoton)
        assertTrue(Intonasi.segmen("Satu. Dua. Tiga. Empat.").map { it.nada }.distinct().size > 1)
        assertTrue(Intonasi.segmen("").isEmpty())
    }
}
