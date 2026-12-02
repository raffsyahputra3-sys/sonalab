package id.sonalab

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Pembaruan lewat GitHub Releases (tanpa Play Store, tanpa library tambahan).
 *
 *  1. Ambil rilis terbaru dari api.github.com  (tag "v1.2" -> versi 1.2, aset *.apk)
 *  2. Bila lebih baru dari versi terpasang -> tawarkan ke pengguna
 *  3. Unduh APK langsung ke sesi PackageInstaller -> Android menampilkan dialog "Pasang"
 *
 * Android tidak mengizinkan pemasangan diam-diam, jadi pengguna tetap mengetuk Pasang sekali.
 * Tanpa internet / gagal -> diam saja (mode otomatis) atau pesan singkat (mode manual).
 */
class Pembaru(private val act: Activity) {
    companion object {
        const val REPO = "raffsyahputra3-sys/sonalab"
        private const val AKSI_STATUS = "id.sonalab.STATUS_PASANG"
        private const val SP_TERAKHIR = "cek_update_terakhir"
        private const val SP_LEWATI = "update_dilewati"
        private const val JEDA_OTOMATIS_MS = 12 * 60 * 60 * 1000L

        /** "v1.10.2" -> [1,10,2]; perbandingan per bagian angka. */
        fun lebihBaru(baru: String, lama: String): Boolean {
            fun bagian(s: String) = s.trim().removePrefix("v").removePrefix("V")
                .split('.', '-', ' ').mapNotNull { it.toIntOrNull() }
            val a = bagian(baru)
            val b = bagian(lama)
            for (i in 0 until maxOf(a.size, b.size)) {
                val x = a.getOrElse(i) { 0 }
                val y = b.getOrElse(i) { 0 }
                if (x != y) return x > y
            }
            return false
        }
    }

    data class Rilis(val versi: String, val catatan: String, val urlApk: String, val ukuran: Long)

    private val main = Handler(Looper.getMainLooper())
    private val sp = act.getSharedPreferences("sonalab", Context.MODE_PRIVATE)
    private var penerima: BroadcastReceiver? = null
    private var tertunda: Rilis? = null

    val versiTerpasang: String = try {
        act.packageManager.getPackageInfo(act.packageName, 0).versionName ?: "0"
    } catch (e: Exception) { "0" }

    /** Dipanggil saat app dibuka: paling sering 2x sehari, diam bila tidak ada apa-apa. */
    fun cekOtomatis() {
        val sekarang = System.currentTimeMillis()
        if (sekarang - sp.getLong(SP_TERAKHIR, 0) < JEDA_OTOMATIS_MS) return
        cek(manual = false)
    }

    /** Dipanggil dari tombol "Periksa pembaruan". */
    fun cekManual() {
        Toast.makeText(act, "Memeriksa pembaruan…", Toast.LENGTH_SHORT).show()
        cek(manual = true)
    }

    private fun cek(manual: Boolean) {
        Thread {
            val r = try { ambilRilis() } catch (e: Exception) { null }
            main.post {
                if (act.isFinishing) return@post
                if (r == null) {
                    if (manual) info("Tidak bisa memeriksa", "Pastikan HP tersambung ke internet, lalu coba lagi. Pengukuran tetap bisa dipakai tanpa internet.")
                    return@post
                }
                sp.edit().putLong(SP_TERAKHIR, System.currentTimeMillis()).apply()
                when {
                    !lebihBaru(r.versi, versiTerpasang) ->
                        if (manual) info("Sudah versi terbaru", "SonaLab $versiTerpasang adalah versi terbaru.")
                    !manual && sp.getString(SP_LEWATI, "") == r.versi -> Unit
                    else -> tawarkan(r)
                }
            }
        }.start()
    }

    private fun ambilRilis(): Rilis? {
        val k = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        k.connectTimeout = 8000
        k.readTimeout = 8000
        k.setRequestProperty("Accept", "application/vnd.github+json")
        k.setRequestProperty("User-Agent", "SonaLab-Android")
        try {
            if (k.responseCode != 200) return null
            val j = JSONObject(k.inputStream.bufferedReader().readText())
            val aset = j.optJSONArray("assets") ?: return null
            for (i in 0 until aset.length()) {
                val a = aset.getJSONObject(i)
                if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                    return Rilis(
                        versi = j.optString("tag_name").removePrefix("v").removePrefix("V"),
                        catatan = j.optString("body").trim(),
                        urlApk = a.optString("browser_download_url"),
                        ukuran = a.optLong("size"),
                    )
                }
            }
            return null
        } finally {
            k.disconnect()
        }
    }

    private fun tawarkan(r: Rilis) {
        val mb = if (r.ukuran > 0) " · %.1f MB".format(r.ukuran / 1048576.0) else ""
        val catatan = Gaya.polos(r.catatan).take(700).ifBlank { "Perbaikan dan peningkatan." }
        Gaya.dialog(
            act, "SonaLab ${r.versi} tersedia",
            "Versi terpasang $versiTerpasang$mb\n\n$catatan\n\nData pengukuranmu tetap tersimpan.",
            listOf(
                Gaya.Tombol("Perbarui sekarang", Gaya.Jenis.UTAMA) { mulaiPasang(r) },
                Gaya.Tombol("Nanti", Gaya.Jenis.BIASA),
                Gaya.Tombol("Lewati versi ini", Gaya.Jenis.TEKS) { sp.edit().putString(SP_LEWATI, r.versi).apply() },
            ),
            label = "PEMBARUAN",
        ).show()
    }

    private var dialogUnduh: android.app.Dialog? = null
    private var progresUnduh: Gaya.Progres? = null

    private fun tampilkanUnduhan(r: Rilis) {
        val p = Gaya.Progres(act)
        p.set(0f, "Menyiapkan unduhan…")
        progresUnduh = p
        dialogUnduh = Gaya.dialog(
            act, "Mengunduh SonaLab ${r.versi}",
            "Setelah selesai, Android akan meminta konfirmasi. Ketuk Pasang.",
            emptyList(), label = "PEMBARUAN", isi = p.view, bisaBatal = false,
        ).also { it.show() }
    }

    private fun tutupUnduhan() {
        try { dialogUnduh?.dismiss() } catch (_: Exception) {}
        dialogUnduh = null; progresUnduh = null
    }

    /** Pesan singkat bertema (pengganti Toast untuk hasil pemeriksaan manual). */
    private fun info(judul: String, pesan: String) {
        Gaya.dialog(act, judul, pesan, listOf(Gaya.Tombol("Oke", Gaya.Jenis.UTAMA)), label = "PEMBARUAN").show()
    }

    /** Dipanggil dari onResume: lanjutkan bila pengguna baru saja memberi izin "pasang aplikasi". */
    fun lanjutkanSetelahIzin() {
        val r = tertunda ?: return
        if (Build.VERSION.SDK_INT >= 26 && act.packageManager.canRequestPackageInstalls()) {
            tertunda = null
            mulaiPasang(r)
        }
    }

    private fun mulaiPasang(r: Rilis) {
        if (Build.VERSION.SDK_INT >= 26 && !act.packageManager.canRequestPackageInstalls()) {
            Gaya.dialog(
                act, "Izinkan pemasangan",
                "Android perlu izinmu agar SonaLab boleh memasang versi barunya. Di layar berikutnya, aktifkan " +
                    "\"Izinkan dari sumber ini\", lalu tekan Kembali. Pembaruan akan berlanjut otomatis.",
                listOf(
                    Gaya.Tombol("Buka pengaturan", Gaya.Jenis.UTAMA) {
                        tertunda = r
                        try {
                            act.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${act.packageName}")))
                        } catch (e: Exception) {
                            tertunda = null
                        }
                    },
                    Gaya.Tombol("Batal", Gaya.Jenis.TEKS),
                ),
                label = "PEMBARUAN",
            ).show()
            return
        }
        tampilkanUnduhan(r)
        daftarkanPenerima()
        Thread {
            val galat = try { unduhKeInstaller(r); null } catch (e: Exception) { e.message ?: "unduhan gagal" }
            main.post {
                tutupUnduhan()
                if (galat != null) info("Pembaruan gagal", "Unduhan terhenti ($galat). Periksa internet lalu coba lagi.")
            }
        }.start()
    }

    private fun unduhKeInstaller(r: Rilis) {
        val pi = act.packageManager.packageInstaller
        val param = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(act.packageName)
            if (r.ukuran > 0) setSize(r.ukuran)
        }
        val id = pi.createSession(param)
        val sesi = pi.openSession(id)
        try {
            // browser_download_url mengalihkan ke CDN GitHub; HttpURLConnection mengikuti pengalihan https->https.
            val k = URL(r.urlApk).openConnection() as HttpURLConnection
            k.connectTimeout = 10000
            k.readTimeout = 20000
            k.setRequestProperty("User-Agent", "SonaLab-Android")
            k.instanceFollowRedirects = true
            if (k.responseCode != 200) throw IllegalStateException("server menjawab ${k.responseCode}")
            val total = if (r.ukuran > 0) r.ukuran else k.contentLengthLong
            k.inputStream.use { masuk ->
                sesi.openWrite("sonalab.apk", 0, if (total > 0) total else -1).use { keluar ->
                    val buf = ByteArray(64 * 1024)
                    var n = 0L
                    var terakhir = 0L
                    while (true) {
                        val r0 = masuk.read(buf)
                        if (r0 < 0) break
                        keluar.write(buf, 0, r0)
                        n += r0
                        val kini = System.currentTimeMillis()
                        if (kini - terakhir > 150) {
                            terakhir = kini
                            val f = if (total > 0) n.toFloat() / total else 0f
                            val ket = if (total > 0) "%.1f dari %.1f MB".format(n / 1048576.0, total / 1048576.0) else "%.1f MB".format(n / 1048576.0)
                            main.post { progresUnduh?.set(f, ket) }
                        }
                    }
                    sesi.fsync(keluar)
                }
            }
            main.post { progresUnduh?.set(1f, "Selesai, membuka pemasang…") }
            k.disconnect()
            val niat = Intent(AKSI_STATUS).setPackage(act.packageName)
            val bendera = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            sesi.commit(PendingIntent.getBroadcast(act, id, niat, bendera).intentSender)
        } catch (e: Exception) {
            sesi.abandon()
            throw e
        } finally {
            sesi.close()
        }
    }

    private fun daftarkanPenerima() {
        if (penerima != null) return
        val p = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                when (i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                        @Suppress("DEPRECATION")
                        val konfirmasi = i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                        act.startActivity(konfirmasi.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                    PackageInstaller.STATUS_SUCCESS -> Unit // app diganti versi baru
                    else -> {
                        val pesan = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: ""
                        tutupUnduhan()
                        if (!act.isFinishing) info("Pembaruan dibatalkan", "Versi lama tetap terpasang dan datamu aman. $pesan".trim())
                    }
                }
            }
        }
        val f = IntentFilter(AKSI_STATUS)
        if (Build.VERSION.SDK_INT >= 33) act.registerReceiver(p, f, Context.RECEIVER_NOT_EXPORTED)
        else act.registerReceiver(p, f)
        penerima = p
    }

    fun lepas() {
        penerima?.let { try { act.unregisterReceiver(it) } catch (_: Exception) {} }
        penerima = null
    }
}
