package id.sonalab

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesibelTest {
    @Test fun sinusSkalaPenuhMinus3dBFS() {
        // sinus amplitudo penuh: RMS = 1/√2 -> −3,01 dBFS
        val x = ShortArray(48000) { (32767 * sin(2 * PI * 1000 * it / 48000)).toInt().toShort() }
        assertEquals(-3.01, Desibel.dbfs(Desibel.rms(x)), 0.05)
        // setengah amplitudo -> turun ~6 dB
        val y = ShortArray(48000) { (16383 * sin(2 * PI * 1000 * it / 48000)).toInt().toShort() }
        assertEquals(-9.03, Desibel.dbfs(Desibel.rms(y)), 0.05)
        // hening tidak menghasilkan -tak hingga
        assertEquals(-120.0, Desibel.dbfs(Desibel.rms(ShortArray(100))), 1e-9)
    }

    @Test fun kenyaringanChirpDalamDb() {
        assertEquals(-10.46, Desibel.persenKeDb(30), 0.01)
        assertEquals(-4.44, Desibel.persenKeDb(60), 0.01)
        assertEquals(-0.92, Desibel.persenKeDb(90), 0.01)
        assertEquals(0.0, Desibel.persenKeDb(100), 1e-9)
    }

    @Test fun tarafIntensitas() {
        assertEquals(1e-12, Desibel.intensitas(0.0), 1e-24)
        assertEquals(1e-6, Desibel.intensitas(60.0), 1e-12)   // percakapan
        assertEquals(1.0, Desibel.intensitas(120.0), 1e-9)     // ambang nyeri
        assertEquals(0.0, Desibel.spl(-130.0), 1e-9)          // tidak negatif
        assertEquals(45.0, Desibel.spl(-60.0), 1e-9)          // kalibrasi bawaan 105
    }

    @Test fun rujukanDanTingkat() {
        assertEquals("Percakapan biasa", Desibel.RUJUKAN[Desibel.indeksRujukan(62.0)].contoh)
        assertEquals("Ambang pendengaran", Desibel.RUJUKAN[Desibel.indeksRujukan(3.0)].contoh)
        assertEquals(0, Desibel.tingkat(50.0))
        assertEquals(1, Desibel.tingkat(80.0))
        assertEquals(2, Desibel.tingkat(95.0))
        // penghalus: naik cepat, turun pelan
        assertTrue(Desibel.halus(40.0, 80.0) - 40.0 > 80.0 - Desibel.halus(80.0, 40.0))
    }
}
