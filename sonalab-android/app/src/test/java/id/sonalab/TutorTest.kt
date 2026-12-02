package id.sonalab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorTest {
    private val tutor = Tutor()
    private val ctx = Konteks(
        btNyala = true, peran = 1, tersambung = true, jarakTerisi = false, sedangUkur = false,
        jarakData = emptyList(), r2 = null, offsetCm = null, selisihPersen = null, vFit = null,
    )

    private fun cek(set: List<Pair<String, String>>, nama: String): Double {
        var benar = 0
        val salah = ArrayList<String>()
        for ((q, harap) in set) {
            val j = tutor.jawab(q, ctx)
            if (j.id == harap) benar++ else salah.add("\"$q\" -> ${j.id} (%.2f), harap $harap".format(j.skor))
        }
        val akurasi = benar.toDouble() / set.size
        println("== $nama: %d/%d = %.1f %%".format(benar, set.size, akurasi * 100))
        salah.forEach { println("   SALAH $it") }
        return akurasi
    }

    // Set pengembangan: dipakai untuk menyetel sinonim/variasi.
    private val dev = listOf(
        "app ini tuh gunanya apa sih" to "apa_ini",
        "gmn caranya hp bisa tau kecepatan suara" to "cara_kerja",
        "tolong jelasin langkah langkahnya dari awal" to "langkah_umum",
        "emang butuh alat tambahan nggak" to "alat",
        "hp ku ga kebaca pas pairing" to "pair",
        "bedanya hp satu sama hp dua apa ya" to "hp1_hp2",
        "bluetooth gak mau konek nih" to "gagal_sambung",
        "kenapa aplikasinya minta akses mikrofon" to "izin",
        "kok bunyinya gak kedeteksi terus" to "tidak_terdeteksi",
        "volume hp nya harus seberapa" to "volume",
        "jaraknya diukur dari bagian hp yang mana" to "jarak_ukur",
        "minimal berapa jarak yang perlu diambil" to "berapa_jarak",
        "kenapa gak cukup satu jarak aja" to "kenapa_banyak_jarak",
        "kok selangnya bisa minus" to "dt",
        "gradien itu maksudnya apa" to "gradien",
        "rumus buat dapetin v apa" to "rumus_v",
        "r2 aku kecil kenapa ya" to "r2",
        "koreksi geometri cm itu apaan" to "koreksi_geometri",
        "suhu kenapa harus diisi" to "suhu",
        "hasilku beda jauh sama teori kenapa" to "selisih_besar",
        "faktor apa aja yang bikin hasil salah" to "sumber_galat",
        "sebenernya seberapa teliti sih aplikasi ini" to "akurat",
        "angkanya beda terus tiap diulang" to "berubah_ubah",
        "gimana hapus satu data yang salah" to "hapus_data",
        "cara kirim datanya ke laptop" to "simpan",
        "apakah suara ini bahaya buat kuping" to "keselamatan",
        "aplikasi ini butuh kuota internet gak" to "offline_privasi",
        "tempat yang paling cocok buat percobaan dimana" to "ruangan",
        "hp nya ditaro gimana posisinya" to "posisi_hp",
        "pas mulai harus diem berapa lama" to "diam",
        "hp kedua nya ga ikut ngerekam" to "hp2_tidak_mulai",
        "bisa dipakai di iphone ga" to "ios",
        "layar hp mati sendiri pas ukur" to "layar_mati",
        "chirp tuh bunyi apa" to "chirp",
        "terima kasih ya" to "terima_kasih",
        "aku harus ngapain sekarang" to "pandu",
        "tolong cek data aku udah bener belum" to "status",
    )

    @Test
    fun akurasiSetPengembangan() {
        val a = cek(dev, "set pengembangan")
        assertTrue(a >= 0.9)
    }


    // Set uji terpisah: ditulis SETELAH penyetelan, tidak dipakai untuk menyetel apa pun.
    private val uji = listOf(
        "sebenernya aplikasi sonalab ini buat ngapain" to "apa_ini",
        "kok bisa jam kedua hp beda tapi hasilnya tetap benar" to "cara_kerja",
        "step by step cara pakainya gimana" to "langkah_umum",
        "aku perlu nyiapin barang apa aja" to "alat",
        "nama hp temenku gak ada di daftar sambung" to "pair",
        "yang jadi hp 1 siapa" to "hp1_hp2",
        "udah pencet sambung tapi gagal terus" to "gagal_sambung",
        "tadi aku tolak izin mikrofonnya gimana" to "izin",
        "selalu muncul tidak terdeteksi padahal deket" to "tidak_terdeteksi",
        "suara chirpnya pelan banget" to "volume",
        "ngukur jaraknya dari ujung hp atau speakernya" to "jarak_ukur",
        "perlu berapa titik data biar bagus" to "berapa_jarak",
        "kenapa harus dibikin grafik segala" to "kenapa_banyak_jarak",
        "selang hp ku minus itu salah gak" to "dt",
        "maksudnya kemiringan garis tuh apa" to "gradien",
        "cara ngitung kecepatan bunyi manual" to "rumus_v",
        "nilai r2 ku jelek" to "r2",
        "kenapa ada intersep di grafik" to "koreksi_geometri",
        "v teori itu dihitung pake rumus apa" to "v_teori",
        "kalau suhu ruangan beda ngaruh gak" to "suhu",
        "kenapa hasil aku meleset banget dari teori" to "selisih_besar",
        "akurasinya kira kira berapa persen" to "akurat",
        "data yang ngaco mau aku hapus" to "hapus_data",
        "gimana cara export hasilnya" to "simpan",
        "rekaman suaraku disimpan ga" to "offline_privasi",
        "boleh ga percobaannya di dalam kelas" to "ruangan",
        "hp nya harus dipegang atau ditaruh" to "posisi_hp",
        "hp temen ga ikutan mulai" to "hp2_tidak_mulai",
        "ini jalan di hp xiaomi ga" to "ios",
        "terus habis ini aku ngapain" to "pandu",
    )

    @Test
    fun akurasiSetUjiTerpisah() {
        val a = cek(uji, "set uji terpisah")
        assertTrue(a >= 0.8)
    }

    @Test
    fun diLuarTopikDitolakDenganSopan() {
        val luar = listOf("resep nasi goreng enak", "siapa presiden amerika", "harga bitcoin hari ini", "cara menanam cabai", "lirik lagu terbaru")
        for (q in luar) {
            val j = tutor.jawab(q, ctx)
            assertNull("\"$q\" seharusnya tidak dijawab, malah ${j.id} (%.2f)".format(j.skor), j.id)
            assertTrue(j.saran.isNotEmpty())
        }
    }

    @Test
    fun panduDinamisMengikutiKondisi() {
        val belumPair = Konteks(true, 0, false, false, false, emptyList(), null, null, null, null)
        val awal = tutor.langkahBerikut(belumPair)
        assertTrue(awal.contains("Praktikum") && awal.contains("Pengirim") && awal.contains("Penerima"))
        val mati = Konteks(false, 0, false, false, false, emptyList(), null, null, null, null)
        assertTrue(tutor.langkahBerikut(mati).contains("Bluetooth"))
        val dataTiga = Konteks(true, 1, true, true, false, listOf(1.0, 2.0, 3.0), null, null, null, null)
        assertTrue(tutor.langkahBerikut(dataTiga).contains("4.0"))
        val bagus = Konteks(true, 1, true, true, false, listOf(1.0, 2.0, 3.0, 4.0, 5.0), 0.9995, 14.0, 1.2, 342.0)
        val e = tutor.evaluasi(bagus)
        assertTrue(e.contains("bagus"))
    }

    @Test
    fun metaLengkapDanKonsisten() {
        val ids = KnowledgeBase.daftar.map { it.id }.toSet()
        for (e in KnowledgeBase.daftar) {
            if (e.id != "sapaan" && e.id != "terima_kasih") {
                assertTrue("${e.id} tanpa kategori", e.kategori in KnowledgeBase.KATEGORI)
            }
            e.terkait.forEach { assertTrue("${e.id} -> terkait $it tidak ada", it in ids) }
            e.aksi.filter { it.kode.startsWith("tanya:") }.forEach { assertTrue(it.kode.removePrefix("tanya:") in ids) }
        }
    }

    @Test
    fun saranKetikMenangkapPotonganKata() {
        val s = tutor.saranKetik("blu").map { it.id }
        println("saran 'blu' -> $s")
        assertTrue(s.any { it in setOf("pair", "gagal_sambung", "bt_jarak", "izin") })
        val v = tutor.saranKetik("volum").map { it.id }
        assertTrue("volume" in v)
        assertTrue(tutor.saranKetik("x").isEmpty())
    }

    @Test
    fun jawabanMembawaAksiSolusi() {
        val j = tutor.jawab("bunyi gak kedeteksi", ctx)
        assertTrue(j.aksi.any { it.kode == "volume" })
        val awal = Konteks(true, 0, false, false, false, emptyList(), null, null, null, null)
        assertTrue(tutor.jawabId("pandu", awal).aksi.any { it.kode == "aksi:hp1" })
        assertTrue(tutor.jawabId("simpan", ctx).aksi.any { it.kode == "bagikan" })
    }

    @Test
    fun pertanyaanKosongAmanDanSaranTersedia() {
        val j = tutor.jawab("   ", ctx)
        assertEquals(null, j.id)
        assertTrue(j.saran.isNotEmpty())
    }
}
