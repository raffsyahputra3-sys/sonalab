package id.sonalab

import java.util.Locale

/**
 * Titik data percobaan, protokol pesan Bluetooth, dan perbandingan variasi. Logika murni (bisa diuji).
 *
 * Titik data = DoubleArray [jarak_m, dt_ms, f0_Hz, f1_Hz, kenyaringan_%, durasi_ms, hp, suhu_C]
 *   hp = nomor HP pemancar pasangan HP 1 (2..4). suhu = NaN bila tidak tercatat.
 *   Data lama (hanya jarak & dt, atau tanpa suhu) tetap terbaca.
 */
object Titik {
    fun buat(jarak: Double, dt: Double, b: Ranging.Bunyi, hp: Int, suhu: Double = Double.NaN) =
        doubleArrayOf(jarak, dt, b.f0, b.f1, b.persen.toDouble(), b.durMs, hp.toDouble(), suhu)

    fun bunyi(p: DoubleArray): Ranging.Bunyi =
        if (p.size >= 6) Ranging.Bunyi(p[2], p[3], p[4].toInt(), p[5]) else Ranging.Bunyi.BAWAAN

    fun hp(p: DoubleArray) = if (p.size >= 7) p[6].toInt() else 2

    /** Suhu saat titik diukur, atau null bila tidak tercatat. */
    fun suhu(p: DoubleArray): Double? = if (p.size >= 8 && !p[7].isNaN()) p[7] else null

    /** "jarak,dt,f0,f1,persen,dur,hp,suhu;..." (titik desimal, tanpa locale; suhu kosong bila tidak ada). */
    fun keTeks(data: List<DoubleArray>) = data.joinToString(";") { p ->
        val b = bunyi(p)
        listOf(p[0], p[1], b.f0, b.f1, b.persen.toDouble(), b.durMs, hp(p).toDouble()).joinToString(",") { angka(it) } +
            "," + (suhu(p)?.let { angka(it) } ?: "")
    }

    fun dariTeks(s: String): List<DoubleArray> = s.split(";").mapNotNull { bagian ->
        val a = bagian.split(",").map { it.trim().toDoubleOrNull() }
        val d = a.getOrNull(0)
        val t = a.getOrNull(1)
        if (d == null || t == null) null
        else if (a.size >= 7 && a.take(7).all { it != null }) {
            val b = Ranging.Bunyi(a[2]!!, a[3]!!, a[4]!!.toInt(), a[5]!!)
            buat(d, t, b, a[6]!!.toInt(), a.getOrNull(7) ?: Double.NaN)
        } else buat(d, t, Ranging.Bunyi.BAWAAN, 2)
    }

    private fun angka(x: Double) = if (x == Math.rint(x)) x.toLong().toString() else String.format(Locale.US, "%.4f", x)
}

/** Pesan satu baris antar-HP. HP 1 = pusat (slot 0), HP pemancar = slot 1..3. */
object Protokol {
    const val VERSI = 2

    fun halo(slot: Int) = "HALO;$slot;$VERSI"
    fun mulai(b: Ranging.Bunyi, slots: List<Int>) =
        "MULAI2;${b.f0.toInt()};${b.f1.toInt()};${b.persen};${b.durMs.toInt()};${slots.joinToString(",")}"
    /** rasio (opsional, sejak v1.8) = kualitas sinyal di HP pengirim pesan; pembaca lama mengabaikannya. */
    fun hasil(slot: Int, ms: Double, rasio: Double = 0.0) =
        "HASIL2;$slot;" + String.format(Locale.US, "%.6f", ms) + if (rasio > 0) String.format(Locale.US, ";%.1f", rasio) else ""
    fun gagal(slot: Int, alasan: String) = "GAGAL2;$slot;" + alasan.replace(";", ",").replace("\n", " ")
    /** HP 1 -> HP pemancar: titik data akhir pasangan mereka (+ suhu), agar tersimpan juga di HP pemancar. */
    fun titik(jarak: Double, dt: Double, suhu: Double? = null) =
        "TITIK2;" + String.format(Locale.US, "%.4f;%.6f", jarak, dt) + (suhu?.let { String.format(Locale.US, ";%.1f", it) } ?: "")
    const val BATAL = "BATAL"

    sealed class Pesan {
        data class Halo(val slot: Int, val versi: Int) : Pesan()
        data class Mulai(val bunyi: Ranging.Bunyi, val slots: List<Int>) : Pesan()
        data class Hasil(val slot: Int, val ms: Double, val rasio: Double = 0.0) : Pesan()
        data class Gagal(val slot: Int, val alasan: String) : Pesan()
        data class Titik(val jarak: Double, val dt: Double, val suhu: Double? = null) : Pesan()
        object Batal : Pesan()
        data class TidakDikenal(val baris: String) : Pesan()
    }

    fun baca(baris: String): Pesan {
        val a = baris.trim().split(";")
        return try {
            when (a[0]) {
                "HALO" -> Pesan.Halo(a[1].toInt(), a.getOrNull(2)?.toIntOrNull() ?: 1)
                "MULAI2" -> {
                    val b = Ranging.Bunyi(a[1].toDouble(), a[2].toDouble(), a[3].toInt(), a[4].toDouble())
                    if (b.f0 <= 0 || b.f1 <= b.f0 || b.f1 > 20000 || b.persen !in 1..100 || b.durMs !in 5.0..200.0) {
                        Pesan.TidakDikenal(baris)
                    } else Pesan.Mulai(b, a[5].split(",").map { it.toInt() })
                }
                "HASIL2" -> Pesan.Hasil(a[1].toInt(), a[2].toDouble(), a.getOrNull(3)?.toDoubleOrNull() ?: 0.0)
                "GAGAL2" -> Pesan.Gagal(a[1].toInt(), a.drop(2).joinToString(";"))
                "TITIK2" -> Pesan.Titik(a[1].toDouble(), a[2].toDouble(), a.getOrNull(3)?.toDoubleOrNull())
                "BATAL" -> Pesan.Batal
                else -> Pesan.TidakDikenal(baris)
            }
        } catch (e: Exception) {
            Pesan.TidakDikenal(baris)
        }
    }
}

/**
 * Tahapan pengirim -> penerima untuk ditampilkan ke pengguna. Tiap HP bergiliran menjadi pengirim
 * (sesuai slot), sementara semua HP lain menjadi penerima.
 */
object Tahap {
    fun nama(slot: Int) = "HP ${slot + 1}"

    /** Contoh: "Tahap 2: HP 2 mengirim → HP 1, HP 3 menerima". */
    fun daftar(slots: List<Int>): List<String> = slots.sorted().mapIndexed { i, s ->
        val penerima = slots.sorted().filter { it != s }.joinToString(", ") { nama(it) }
        "Tahap ${i + 1}: ${nama(s)} mengirim → $penerima menerima"
    }

    /** Indeks tahap yang sedang berjalan pada detik ke-t rekaman; -1 = belum mulai, size = semua selesai. */
    fun indeksSaatIni(slots: List<Int>, t: Double): Int {
        val urut = slots.sorted()
        if (urut.isEmpty() || t < Ranging.waktuSlot(urut.first()) - 0.05) return -1
        val i = urut.indexOfLast { t >= Ranging.waktuSlot(it) - 0.05 }
        return if (t > Ranging.waktuSlot(urut.last()) + 0.3) urut.size else i
    }

    fun statusSaatIni(slots: List<Int>, t: Double): String {
        val d = daftar(slots)
        return when (val i = indeksSaatIni(slots, t)) {
            -1 -> "Merekam. Semua HP siap menerima..."
            d.size -> "Semua tahap selesai. Merekam sisa gema..."
            else -> d[i]
        }
    }
}

/** Pengolahan data praktikum: rencana jarak, ringkasan per jarak, dan titik yang menyimpang. */
object DataPraktikum {
    /** Jarak target bawaan untuk satu seri pengukuran (m). */
    val TARGET = listOf(1.0, 2.0, 3.0, 4.0, 5.0)
    /** Titik dianggap "di jarak target" bila selisihnya kurang dari ini (m). */
    const val TOL_TARGET = 0.25
    /** Titik dianggap satu kelompok jarak bila selisihnya kurang dari ini (m). */
    const val TOL_KELOMPOK = 0.02

    class GrupJarak(val jarak: Double, val indeks: List<Int>, val dtRata: Double, val dtSd: Double, val vKoreksi: Double?) {
        val n get() = indeks.size
    }

    /** Kelompokkan titik berjarak sama (ulangan), urut jarak. vKoreksi = 2D / (Δt rata-rata − intersep). */
    fun perJarak(data: List<DoubleArray>, intersep: Double? = null): List<GrupJarak> {
        val urut = data.indices.sortedBy { data[it][0] }
        val grup = ArrayList<MutableList<Int>>()
        for (i in urut) {
            val g = grup.lastOrNull()
            if (g != null && Math.abs(data[i][0] - g.map { data[it][0] }.average()) <= TOL_KELOMPOK) g.add(i) else grup.add(mutableListOf(i))
        }
        return grup.map { g ->
            val d = g.map { data[it][0] }.average()
            val t = g.map { data[it][1] }
            val rata = t.average()
            val sd = if (t.size > 1) Math.sqrt(t.sumOf { (it - rata) * (it - rata) } / (t.size - 1)) else 0.0
            val dtKor = rata - (intersep ?: 0.0)
            GrupJarak(d, g, rata, sd, if (dtKor > 0) 2 * d / (dtKor / 1000.0) else null)
        }
    }

    private fun median(x: List<Double>): Double {
        val s = x.sorted()
        return if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2
    }

    /**
     * Indeks titik yang kemungkinan salah ukur: sisa regresinya jauh dari sisa titik lain.
     * Memakai median & MAD (tahan terhadap satu titik yang sangat menyimpang). Butuh minimal 4 titik.
     */
    fun menyimpang(data: List<DoubleArray>): Set<Int> {
        if (data.size < 4) return emptySet()
        val reg = Ranging.regresi(data.map { it[0] }, data.map { it[1] }) ?: return emptySet()
        val sisa = data.map { it[1] - (reg.a + reg.b * it[0]) }
        val med = median(sisa)
        val mad = median(sisa.map { Math.abs(it - med) })
        val skala = maxOf(1.4826 * mad, 0.05) // ms; lantai agar data yang sangat rapi tidak dicurigai
        return sisa.indices.filter { Math.abs(sisa[it] - med) > 4 * skala && Math.abs(sisa[it]) > 0.15 }.toSet()
    }

    class Target(val jarak: Double, val n: Int)

    /** Berapa titik yang sudah diambil di tiap jarak target. */
    fun rencana(data: List<DoubleArray>, target: List<Double> = TARGET): List<Target> =
        target.map { t -> Target(t, data.count { Math.abs(it[0] - t) < TOL_TARGET }) }

    /** Jarak target berikutnya yang ulangannya belum cukup, atau null bila semua lengkap. */
    fun berikutnya(rencana: List<Target>, ulangan: Int): Double? = rencana.firstOrNull { it.n < ulangan }?.jarak
}

/** Bandingkan v antar-variasi (frekuensi, kenyaringan, durasi, HP). */
object Variasi {
    enum class Jenis(val judul: String) { FREK("Frekuensi"), KERAS("Kenyaringan"), DURASI("Durasi"), HP("HP pemancar") }

    class Grup(val label: String, val n: Int, val nJarak: Int, val v: Double?, val dv: Double?)

    private fun kunci(p: DoubleArray, j: Jenis): String {
        val b = Titik.bunyi(p)
        return when (j) {
            Jenis.FREK -> b.labelFrek
            Jenis.KERAS -> "${b.persen}%"
            Jenis.DURASI -> "%.0f ms".format(b.durMs)
            Jenis.HP -> "HP ${Titik.hp(p)}"
        }
    }

    /** Jenis variasi yang benar-benar dipakai (lebih dari satu nilai). */
    fun yangBervariasi(data: List<DoubleArray>) = Jenis.values().filter { j -> data.map { kunci(it, j) }.distinct().size > 1 }

    fun kelompok(data: List<DoubleArray>, j: Jenis): List<Grup> =
        data.groupBy { kunci(it, j) }.map { (label, isi) ->
            val reg = Ranging.regresi(isi.map { it[0] }, isi.map { it[1] })
            val nJarak = isi.map { it[0] }.distinct().size
            if (reg == null || reg.b <= 0 || nJarak < 2) Grup(label, isi.size, nJarak, null, null)
            else {
                val (v, dv) = Ranging.vDariGradien(reg.b, reg.db)
                Grup(label, isi.size, nJarak, v, dv)
            }
        }.sortedBy { it.label }
}
