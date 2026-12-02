package id.sonalab

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PembaruTest {
    @Test fun bandingkanVersi() {
        assertTrue(Pembaru.lebihBaru("1.1", "1.0"))
        assertTrue(Pembaru.lebihBaru("v1.10", "1.9"))
        assertTrue(Pembaru.lebihBaru("2.0", "1.9.9"))
        assertTrue(Pembaru.lebihBaru("1.0.1", "1.0"))
        assertFalse(Pembaru.lebihBaru("1.0", "1.0"))
        assertFalse(Pembaru.lebihBaru("v1.0", "1.0.0"))
        assertFalse(Pembaru.lebihBaru("0.9", "1.0"))
        assertTrue(Pembaru.lebihBaru("1.4.1", "1.4"))
    }

    @Test fun catatanRilisJadiTeksPolos() {
        val md = "Yang baru:\n\n- **Pilih peran** di tab Praktikum\n  - Pengirim: `HP 1`\n\n\n\n## Catatan\nData aman."
        val t = Gaya.polos(md)
        assertTrue(t.contains("• Pilih peran di tab Praktikum"))
        assertTrue(t.contains("  • Pengirim: HP 1"))
        assertFalse(t.contains("**"))
        assertFalse(t.contains("##"))
        assertFalse(t.contains("\n\n\n"))
    }
}
