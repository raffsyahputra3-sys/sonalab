package id.sonalab

import java.util.Locale
import kotlin.math.abs

/**
 * Langkah praktikum per peran (logika murni, bisa diuji).
 *  - Pengirim : HP utama. Menunggu sambungan, mengisi suhu & jarak, menekan Mulai.
 *  - Penerima : HP pasangan. Menyambung ke Pengirim lalu diletakkan dan ditunggu.
 * Secara fisika keduanya tetap bergantian mengirim dan menerima bunyi (lihat Materi bab 3);
 * nama peran mengikuti siapa yang memulai pengukuran.
 */
object AlurPraktikum {
    class Keadaan(
        val btNyala: Boolean,
        val izinOk: Boolean,
        val jumlahTerpasang: Int,
        val peran: Int,          // 0 belum, 1 Pengirim (menunggu), 2 Penerima (menyambung)
        val tersambung: Boolean,
        val jumlahPenerima: Int, // di Pengirim
        val jarakOk: Boolean,    // semua Penerima punya jarak valid
        /** Banyak jarak berbeda yang sudah punya data (ulangan di jarak sama dihitung satu). */
        val nData: Int,
    )

    class Langkah(val id: String, val judul: String, val selesai: Boolean, val ringkas: String)

    fun pengirim(k: Keadaan): List<Langkah> {
        val siap = k.btNyala && k.izinOk
        val adaPenerima = k.peran == 1 && k.jumlahPenerima > 0
        return listOf(
            Langkah("izin", "Bluetooth & izin", siap,
                if (siap) "Bluetooth menyala, izin diberikan" else "Nyalakan Bluetooth dan beri izin"),
            Langkah("pasang", "Pasangkan HP", k.jumlahTerpasang > 0 || adaPenerima,
                if (k.jumlahTerpasang > 0) "${k.jumlahTerpasang} perangkat terpasang" else "Sekali saja di Pengaturan Bluetooth"),
            Langkah("tunggu", "Tunggu Penerima", adaPenerima,
                if (adaPenerima) "${k.jumlahPenerima} Penerima tersambung" else "Penerima memilih nama HP ini"),
            Langkah("jarak", "Suhu & jarak", adaPenerima && k.jarakOk,
                if (adaPenerima && k.jarakOk) "Jarak sudah diisi" else "Ukur dengan meteran, isi dalam meter"),
            Langkah("ukur", "Ukur", k.nData >= 4, "${k.nData} jarak tercatat · target 4–6 jarak"),
        )
    }

    fun penerima(k: Keadaan): List<Langkah> {
        val siap = k.btNyala && k.izinOk
        val nyambung = k.peran == 2 && k.tersambung
        return listOf(
            Langkah("izin", "Bluetooth & izin", siap,
                if (siap) "Bluetooth menyala, izin diberikan" else "Nyalakan Bluetooth dan beri izin"),
            Langkah("pasang", "Pasangkan HP", k.jumlahTerpasang > 0 || nyambung,
                if (k.jumlahTerpasang > 0) "${k.jumlahTerpasang} perangkat terpasang" else "Sekali saja di Pengaturan Bluetooth"),
            Langkah("sambung", "Sambungkan ke Pengirim", nyambung,
                if (nyambung) "Tersambung" else "Pilih nama HP Pengirim"),
            Langkah("siap", "Siap diukur", false, "Letakkan HP, lalu tunggu Pengirim"),
        )
    }

    /** Langkah yang sedang dikerjakan: yang pertama belum selesai (atau yang terakhir). */
    fun aktif(l: List<Langkah>): Int = l.indexOfFirst { !it.selesai }.let { if (it < 0) l.size - 1 else it }

    /** Terima "1,5" maupun "1.5". */
    fun bacaJarak(s: String?): Double? = s?.trim()?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it > 0 && it < 100 }

    fun tulisJarak(d: Double): String = String.format(Locale.US, "%.2f", d)

    /** Jarak berikutnya yang disarankan: 1, 2, 3, 4, 5 m yang belum dipakai, lalu lebih jauh. */
    fun saranJarak(dipakai: List<Double>): Double {
        for (d in listOf(1.0, 2.0, 3.0, 4.0, 5.0)) if (dipakai.none { abs(it - d) < 0.25 }) return d
        return (dipakai.maxOrNull() ?: 0.0).let { Math.floor(it) + 1.0 }
    }

    /** Tombol − / + jarak: langkah 0,5 m, minimum 0,5 m. */
    fun geser(d: Double?, arah: Int): Double = maxOf(0.5, Math.round(((d ?: 1.0) + 0.5 * arah) * 2) / 2.0)
}
