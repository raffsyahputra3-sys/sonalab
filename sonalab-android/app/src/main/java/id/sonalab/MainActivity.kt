package id.sonalab

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.os.SystemClock
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.TypefaceSpan
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.util.Locale
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

/**
 * SonaLab (Android asli): ukur kecepatan bunyi dengan dua HP.
 * Layar: Materi · Praktikum (pilih peran Pengirim/Penerima, lalu langkah bernomor) · Hasil · Laporan · Kak Gelo.
 */
class MainActivity : Activity() {

    // ---------- konstanta pengukuran ----------
    private val HITUNG_MUNDUR_S = 3
    private val DURASI_REKAM_S = 5
    // Jeda antar-chirp sengaja pendek (~0,35 s): galat drift jam kristal = jeda x selisih ppm.
    // Waktu bunyi tiap HP: Ranging.waktuSlot(slot) = 1,5 s + 0,35 s x slot (HP 1 = slot 0, HP 2..4 = slot 1..3)

    // ---------- warna ----------
    // Token warna: gelap premium + aksen oranye (70% latar, 20% permukaan, 10% aksen)
    private val AKSEN = 0xFFFF5A1F.toInt()
    private val AKSEN_LEMBUT = 0xFFFF875B.toInt()
    private val BG = 0xFF090A0C.toInt()
    private val BG2 = 0xFF111216.toInt()
    private val PERMUKAAN = 0xFF1B1D22.toInt()
    private val PERMUKAAN_NAIK = 0xFF292B32.toInt()
    private val TEKS = 0xFFF5F5F5.toInt()
    private val TEKS_REDUP = 0xFF85868C.toInt()
    private val HIJAU = 0xFF34C759.toInt()

    private val FONT_TIPIS: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    private val FONT_BIASA: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    private val FONT_TEBAL: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    private val main = Handler(Looper.getMainLooper())
    private lateinit var lapisan: FrameLayout
    private lateinit var konten: FrameLayout
    private lateinit var nav: LinearLayout

    // ---------- state ----------
    private var layar = "siapkan"
    private var suhu = 27.0
    private var peran = 0 // 0 belum, 1 = HP 1 (menunggu), 2 = HP 2 (menyambung)
    private var statusBt = "Belum tersambung."
    private var statusUkur = "Siap."
    private var statusTv: TextView? = null
    private var jarakTeks = ""
    private val data = ArrayList<DoubleArray>() // [jarak_m, dt_ms]

    private var sedangUkur = false
    /** Slot HP ini: 0 = HP 1 (pusat), 1..3 = HP pemancar (HP 2..4). Untuk HP pemancar diberi lewat pesan HALO. */
    private var slotSaya = 0
    /** Variasi bunyi yang dipilih di HP 1. */
    private var bunyi = Ranging.Bunyi.BAWAAN
    /** Teks jarak per slot pemancar (diisi di HP 1). */
    private val jarakPer = HashMap<Int, String>()
    // putaran ukur yang sedang berjalan
    private var slotsAktif: List<Int> = emptyList()
    private var bunyiAktif = Ranging.Bunyi.BAWAAN
    private var jarakAktif: Map<Int, Double> = emptyMap()
    private var hasilSaya: Map<Int, Ranging.Hasil>? = null
    private val hasilMitra = HashMap<Int, Double>()
    private val gagalMitra = HashMap<Int, String>()
    private var batasWaktu: Runnable? = null

    private var bt: BtLink? = null
    private var adapter: BluetoothAdapter? = null
    private var tugasIzin: (() -> Unit)? = null
    // HP yang benar-benar menjalankan SonaLab (dari kueri SDP): hanya ini yang boleh muncul di daftar sambung.
    private val uuidSonalab = ParcelUuid(BtLink.UUID_SONALAB)
    private val hpSonalab = LinkedHashSet<String>() // alamat perangkat
    private var sonalabDicari = false
    private val pembaru by lazy { Pembaru(this) }

    // ---------- tutor offline ----------
    private val tutor by lazy { Tutor() }
    /** Satu pesan chat. pilihan = daftar id topik (atau "__kat:Nama") yang bisa diketuk di dalam gelembung. */
    private class Pesan(
        val dariPengguna: Boolean,
        val teks: String,
        val aksi: List<Aksi> = emptyList(),
        val pilihan: List<String> = emptyList(),
        val judulPilihan: String = "",
    )
    private val chat = ArrayList<Pesan>()
    private val CHIP_TETAP = listOf("__topik", "pandu", "status", "tidak_terdeteksi", "pair")
    private var idTertunda: String? = null
    private var tutorTanya: ((String) -> Unit)? = null

    // ---------- avatar Kak Gelo + suara (TextToSpeech Android, offline bila suara id-ID terpasang) ----------
    private var tts: TextToSpeech? = null
    private var ttsSiap = false
    private var ttsDicek = false
    private var suaraTutor = true
    private var avatarWeb: WebView? = null
    private var avatarSiap = false
    private val antreanJs = ArrayList<String>()

    // ---------- util tampilan ----------
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    /** Kartu kaca: rgba(255,255,255,0.06) + garis 0.08. */
    private fun kaca(alpha: Int = 0x10, radius: Int = 24): GradientDrawable = GradientDrawable().apply {
        setColor(Color.argb(alpha, 255, 255, 255))
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), 0x14FFFFFF)
    }

    private fun tv(teks: String, ukuran: Float = 15f, tebal: Boolean = false, warna: Int = TEKS, tipis: Boolean = false) =
        TextView(this).apply {
            text = teks
            textSize = ukuran
            setTextColor(warna)
            typeface = when {
                tebal -> FONT_TEBAL
                tipis -> FONT_TIPIS
                else -> FONT_BIASA
            }
        }

    private fun kartu(vararg isi: View): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = kaca()
        setPadding(dp(18), dp(16), dp(18), dp(18))
        isi.forEach { addView(it) }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
    }

    private fun tombol(teks: String, utama: Boolean = false, aksi: () -> Unit) = TextView(this).apply {
        text = teks
        textSize = 15f
        gravity = Gravity.CENTER
        setTextColor(TEKS)
        typeface = FONT_TEBAL
        setPadding(dp(18), dp(14), dp(18), dp(14))
        background = GradientDrawable().apply {
            cornerRadius = dp(22).toFloat()
            if (utama) setColor(AKSEN) else {
                setColor(0x12FFFFFF); setStroke(dp(1), 0x1FFFFFFF)
            }
        }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) }
        isClickable = true
        setOnClickListener { aksi() }
    }

    private fun judul(teks: String) = tv(teks, 16f, true).apply { setPadding(0, 0, 0, dp(10)) }

    private fun masukan(nilai: String, hint: String): EditText = EditText(this).apply {
        setText(nilai)
        this.hint = hint
        setTextColor(TEKS)
        setHintTextColor(TEKS_REDUP)
        typeface = FONT_BIASA
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        background = GradientDrawable().apply {
            cornerRadius = dp(14).toFloat()
            setColor(0x0DFFFFFF); setStroke(dp(1), 0x1FFFFFFF)
        }
        setPadding(dp(14), dp(12), dp(14), dp(12))
    }

    /** Angka besar tanpa kotak (untuk kartu kontrol). */
    private fun masukanBesar(nilai: String, hint: String): EditText = masukan(nilai, hint).apply {
        background = null
        setPadding(0, 0, 0, 0)
        textSize = 24f
        typeface = FONT_TIPIS
    }

    private fun ikon(res: Int, warna: Int = TEKS, ukuran: Int = 22) = ImageView(this).apply {
        setImageResource(res)
        setColorFilter(warna)
        layoutParams = LinearLayout.LayoutParams(dp(ukuran), dp(ukuran))
    }

    /** Tombol lingkaran: putih (aksi utama, seperti tombol mic) atau kaca. */
    private fun tombolBulat(res: Int, putih: Boolean, ukuran: Int = 48, deskripsi: String, klik: () -> Unit) = ImageView(this).apply {
        setImageResource(res)
        setColorFilter(if (putih) BG2 else TEKS)
        val pad = (ukuran * 0.28f).toInt()
        setPadding(dp(pad), dp(pad), dp(pad), dp(pad))
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            if (putih) setColor(TEKS) else { setColor(0x14FFFFFF); setStroke(dp(1), 0x14FFFFFF) }
        }
        contentDescription = deskripsi
        isClickable = true
        setOnClickListener { klik() }
        layoutParams = LinearLayout.LayoutParams(dp(ukuran), dp(ukuran))
    }

    /** Ikon dalam kotak bulat (seperti ikon Settings pada referensi). */
    private fun kotakIkon(res: Int, warna: Int = TEKS) = FrameLayout(this).apply {
        background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(0x14FFFFFF) }
        addView(ikon(res, warna, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
    }

    /** Sakelar kecil (tampilan saja; seluruh kartu yang bisa diketuk). */
    private fun sakelar(nyala: Boolean) = FrameLayout(this).apply {
        background = GradientDrawable().apply { cornerRadius = dp(12).toFloat(); setColor(if (nyala) AKSEN else 0x33FFFFFF) }
        val kenop = View(this@MainActivity).apply {
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(TEKS) }
        }
        addView(kenop, FrameLayout.LayoutParams(dp(14), dp(14), Gravity.CENTER_VERTICAL or if (nyala) Gravity.END else Gravity.START).apply {
            setMargins(dp(3), 0, dp(3), 0)
        })
        layoutParams = LinearLayout.LayoutParams(dp(36), dp(20))
    }

    private fun spasi(lebar: Int = 0, tinggi: Int = 0, berat: Float = 0f) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(if (berat > 0) 0 else dp(lebar), dp(tinggi), berat)
    }

    private fun baris(vararg isi: View, tengah: Boolean = true) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        if (tengah) gravity = Gravity.CENTER_VERTICAL
        isi.forEach { addView(it) }
    }

    private fun kolom(vararg isi: View) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isi.forEach { addView(it) }
    }

    /** Teks status sambungan + titik warna (hijau tersambung, oranye menunggu, abu belum). */
    private fun teksStatus(): Pair<String, Int> {
        val nyambung = bt?.tersambung == true
        val namaPeran = when (peran) { 1 -> "HP 1"; 2 -> if (slotSaya > 0) "HP ${slotSaya + 1}" else "pemancar"; else -> "" }
        return when {
            nyambung && peran == 1 -> "Tersambung \u00B7 HP 1 + ${bt?.jumlah ?: 0} pemancar" to HIJAU
            nyambung -> "Tersambung \u00B7 $namaPeran" to HIJAU
            peran != 0 -> "Menyambungkan \u00B7 $namaPeran" to AKSEN
            else -> "Belum tersambung" to TEKS_REDUP
        }
    }

    private fun barisStatus(tengah: Boolean): LinearLayout {
        val (teks, warna) = teksStatus()
        val titik = View(this).apply {
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(warna) }
            layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply { rightMargin = dp(8) }
        }
        return baris(titik, tv(teks, 14f, warna = TEKS)).apply { if (tengah) gravity = Gravity.CENTER }
    }

    // ---------- siklus hidup ----------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        adapter = (getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

        val akar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF17181D.toInt(), BG2, BG)
            )
        }
        konten = FrameLayout(this)
        akar.addView(konten, LinearLayout.LayoutParams(-1, 0, 1f))
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(PERMUKAAN); cornerRadius = dp(32).toFloat(); setStroke(dp(1), 0x14FFFFFF)
            }
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        akar.addView(nav, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(16), dp(4), dp(16), dp(14))
        })
        // lapisan: isi app di bawah, lapisan tur terpandu (bila aktif) di atasnya
        lapisan = FrameLayout(this).apply { addView(akar, FrameLayout.LayoutParams(-1, -1)) }
        setContentView(lapisan)
        window.statusBarColor = 0xFF17181D.toInt()
        window.navigationBarColor = BG
        lapisan.setOnApplyWindowInsetsListener { v, ins ->
            v.setPadding(0, ins.systemWindowInsetTop, 0, ins.systemWindowInsetBottom)
            ins
        }
        muatData()
        val sp = getSharedPreferences("sonalab", Context.MODE_PRIVATE)
        val sudahSambutan = sp.getBoolean("sambutan_selesai", false)
        tampil(if (sudahSambutan) "siapkan" else "sambutan")
        // pengguna lama yang sudah lewat sambutan tapi belum pernah ikut tur: tawarkan tur sekali
        if (sudahSambutan && !sp.getBoolean("tur_selesai", false)) main.postDelayed({ mulaiTur() }, 600)
        else main.postDelayed({ if (!sedangUkur) pembaru.cekOtomatis() }, 2000)
    }

    override fun onResume() {
        super.onResume()
        try { registerReceiver(penerimaSonalab, IntentFilter(BluetoothDevice.ACTION_UUID)) } catch (_: Exception) {}
        pembaru.lanjutkanSetelahIzin()
        // kembali dari Pengaturan Bluetooth / pairing: segarkan centang langkah
        if (::konten.isInitialized && layar == "praktikum" && !sedangUkur && turIdx < 0) { simpanMasukan(); tampil("praktikum") }
        if (::konten.isInitialized && layar == "desibel") tampil("desibel") // meter berhenti saat app ditinggal
    }

    override fun onPause() {
        super.onPause()
        try { unregisterReceiver(penerimaSonalab) } catch (_: Exception) {}
        meterJalan = false // jangan biarkan mikrofon menyala di latar belakang
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (turIdx >= 0) { selesaiTur(); return }
        if (layar == "pratinjau") { tampil("laporan"); return }
        if (layar == "bab" || layar == "kuis" || layar == "desibel" || layar == "rumus") { tampil("materi"); return }
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        turWeb?.destroy()
        pembaru.lepas()
        bt?.batal()
        tts?.shutdown()
        avatarWeb?.destroy()
    }

    // ---------- avatar ----------
    private fun js(perintah: String) {
        val w = avatarWeb ?: return
        if (avatarSiap) w.evaluateJavascript(perintah, null) else antreanJs.add(perintah)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun buatAvatar(untukTur: Boolean = false): WebView = WebView(this).apply {
        setBackgroundColor(Color.TRANSPARENT)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        settings.javaScriptEnabled = true
        settings.allowFileAccess = true // hanya aset lokal di dalam APK
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val w = view ?: return
                if (untukTur) {
                    if (w !== turWeb) return
                    turWebSiap = true
                    antreanTur.forEach { w.evaluateJavascript(it, null) }
                    antreanTur.clear()
                    return
                }
                if (w !== avatarWeb) return
                avatarSiap = true
                antreanJs.forEach { w.evaluateJavascript(it, null) }
                antreanJs.clear()
            }
        }
        loadUrl("file:///android_asset/gelo.html")
    }

    // ---------- tur terpandu ----------
    private class LangkahTur(val layar: String, val sorot: String?, val judul: String, val teks: String, val gestur: String)

    private fun g(pose: String, ekspresi: String = "happy", gerak: String? = null, detik: Double = 3.5) =
        "Avatar.gesture('$pose','$ekspresi'," + (if (gerak == null) "null" else "'$gerak'") + ",$detik)"

    private val TUR by lazy {
        listOf(
            LangkahTur("materi", null, "Halo, aku Kak Gelo!",
                "Aku akan menemanimu dari belajar materi, praktikum dengan HP, sampai laporan selesai. Ikuti aku sebentar ya.",
                "Avatar.enter(1);" + g("wave", "happy", "hop", 3.5)),
            LangkahTur("materi", "materi_modul", "Belajar dulu di Materi",
                "Ada materi gelombang bunyi SMA lengkap dengan rumus, contoh soal, latihan yang langsung dikoreksi, dan kuis. Baca dulu supaya praktikummu lebih bermakna.",
                g("pointUp", "happy", "nod")),
            LangkahTur("praktikum", "peran_pengirim", "Satu HP jadi Pengirim",
                "Di tab Praktikum, pilih peran tiap HP. Pengirim adalah HP utama: menunggu sambungan, mengisi suhu dan jarak, lalu menekan Mulai.",
                g("pointUp")),
            LangkahTur("praktikum", "peran_penerima", "HP lain jadi Penerima",
                "Penerima cukup menyambung ke Pengirim lalu diletakkan berhadapan. Boleh sampai tiga Penerima sekaligus, masing-masing di jarak berbeda.",
                g("explain")),
            LangkahTur("praktikum", "peran_info", "Ikuti langkah bernomor",
                "Setelah memilih peran, kamu dipandu langkah demi langkah: Bluetooth, memasangkan HP, menyambung, mengisi jarak, lalu mengukur. Langkah yang selesai tercentang hijau sendiri.",
                g("thumbs", "happy", "nod")),
            LangkahTur("hasil", "v", "Kecepatan bunyi dari grafik",
                "Ulangi pengukuran di empat sampai enam jarak. SonaLab menghitung kecepatan bunyi dari kemiringan grafik, jadi lebih teliti daripada sekali ukur.",
                g("explain")),
            LangkahTur("hasil", "grafik", "Titik harus segaris",
                "Titik yang baik membentuk garis lurus, dengan R² mendekati 1. Kalau ada titik melenceng, hapus lalu ukur ulang jarak itu.",
                g("pointUp", "thinking")),
            LangkahTur("laporan", "lap_bagian", "Susun laporan praktikum",
                "Di menu Laporan aku membimbingmu bagian demi bagian, dari tujuan sampai kesimpulan. Tabel data dan hitungannya terisi otomatis.",
                g("clap", "happy", "hop")),
            LangkahTur("laporan", "lap_pratinjau", "Salin ke Word",
                "Kalau semua bagian sudah lengkap, buka pratinjau lalu ketuk Salin, dan tempel di Word atau Google Docs.",
                g("pointUp")),
            LangkahTur("tutor", "tanya", "Tanya aku kapan saja",
                "Bingung di langkah mana pun? Ketuk tombol oranye di pojok kanan bawah untuk memanggilku, lalu ketik pertanyaanmu. Selamat praktikum!",
                g("cheer", "happy", "hop", 3.0)),
        )
    }
    private var turIdx = -1
    private var turView: TurView? = null
    private var turKartu: LinearLayout? = null
    private var turWeb: WebView? = null
    private var turWebSiap = false
    private val antreanTur = ArrayList<String>()

    private fun jsTur(perintah: String) {
        val w = turWeb ?: return
        if (turWebSiap) w.evaluateJavascript(perintah, null) else antreanTur.add(perintah)
    }

    private fun mulaiTur() {
        if (sedangUkur) return
        simpanMasukan()
        siapkanTts()
        if (turView == null) {
            val v = TurView(this)
            val web = buatAvatar(untukTur = true)
            turWeb = web
            turWebSiap = false
            antreanTur.clear()
            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.BOTTOM
                background = GradientDrawable().apply {
                    setColor(PERMUKAAN); cornerRadius = dp(26).toFloat(); setStroke(dp(1), 0x26FFFFFF)
                }
                setPadding(dp(6), dp(10), dp(14), dp(12))
                isClickable = true
            }
            kartu.addView(web, LinearLayout.LayoutParams(dp(96), dp(124)))
            v.addView(kartu, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(12), dp(12), dp(12), dp(14)) })
            lapisan.addView(v, FrameLayout.LayoutParams(-1, -1))
            turView = v
            turKartu = kartu
        }
        turIdx = 0
        tampilkanLangkahTur()
    }

    private fun tampilkanLangkahTur() {
        val L = TUR.getOrNull(turIdx) ?: return selesaiTur()
        if (layar != L.layar) tampil(L.layar)
        val kartu = turKartu ?: return
        while (kartu.childCount > 1) kartu.removeViewAt(1)
        val akhir = turIdx == TUR.size - 1
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), 0, 0, 0)
            addView(baris(
                tv("KAK GELO", 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.1f },
                spasi(berat = 1f),
                tv("${turIdx + 1} / ${TUR.size}", 11.5f, warna = TEKS_REDUP),
            ))
            addView(tv(L.judul, 17f, true).apply { setPadding(0, dp(4), 0, dp(4)) })
            addView(tv(L.teks, 14f, warna = 0xFFD5D6DA.toInt()).apply { setLineSpacing(0f, 1.15f) })
            // titik kemajuan
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(10), 0, dp(10))
                TUR.indices.forEach { k ->
                    addView(View(this@MainActivity).apply {
                        background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(if (k <= turIdx) AKSEN else 0x33FFFFFF) }
                    }, LinearLayout.LayoutParams(0, dp(4), 1f).apply { rightMargin = dp(3) })
                }
            })
            addView(baris(
                tv(if (akhir) "" else "Lewati", 13.5f, warna = TEKS_REDUP).apply {
                    setPadding(0, dp(8), dp(12), dp(8)); isClickable = true; setOnClickListener { selesaiTur() }
                },
                spasi(berat = 1f),
                pil("Kembali", false) { if (turIdx > 0) { turIdx--; tampilkanLangkahTur() } }.apply {
                    alpha = if (turIdx > 0) 1f else 0.35f
                },
                spasi(8),
                pil(if (akhir) "Mulai praktikum" else "Lanjut  ›", true) {
                    if (akhir) selesaiTur() else { turIdx++; tampilkanLangkahTur() }
                },
            ))
        }
        kartu.addView(kol, LinearLayout.LayoutParams(0, -2, 1f))
        jsTur("Avatar.setPose('idle');" + L.gestur)
        ucapkan(L.judul + ". " + L.teks)
        posisikanTur()
    }

    /** Cari bagian yang disorot (tag "sorot:<id>"), gulir agar terlihat, lalu pindahkan lubang & kartu. */
    private fun posisikanTur() {
        val v = turView ?: return
        val L = TUR.getOrNull(turIdx) ?: return
        v.post {
            val target: View? = L.sorot?.let { lapisan.findViewWithTag<View>("sorot:$it") }
            if (target == null || target.width == 0) {
                v.sorot = null
                aturKartuTur(atas = false)
                return@post
            }
            target.requestRectangleOnScreen(android.graphics.Rect(0, 0, target.width, target.height), true)
            v.postDelayed({
                val a = IntArray(2); val b = IntArray(2)
                target.getLocationInWindow(a); v.getLocationInWindow(b)
                val pad = dp(6).toFloat()
                val r = android.graphics.RectF(
                    a[0] - b[0] - pad, a[1] - b[1] - pad,
                    a[0] - b[0] + target.width + pad, a[1] - b[1] + target.height + pad,
                )
                v.sorot = r
                aturKartuTur(atas = r.centerY() > v.height * 0.55f)
            }, 60)
        }
    }

    private fun aturKartuTur(atas: Boolean) {
        val k = turKartu ?: return
        val lp = k.layoutParams as FrameLayout.LayoutParams
        lp.gravity = if (atas) Gravity.TOP else Gravity.BOTTOM
        k.layoutParams = lp
    }

    private fun selesaiTur() {
        if (turIdx < 0) return
        turIdx = -1
        hentikanSuara()
        turView?.let { lapisan.removeView(it) }
        turWeb?.destroy()
        turView = null; turKartu = null; turWeb = null; turWebSiap = false
        antreanTur.clear()
        getSharedPreferences("sonalab", Context.MODE_PRIVATE).edit().putBoolean("tur_selesai", true).apply()
        tampil("siapkan")
        Toast.makeText(this, "Tur selesai. Kak Gelo siap membantu di menu Kak Gelo.", Toast.LENGTH_LONG).show()
        main.postDelayed({ if (!sedangUkur) pembaru.cekOtomatis() }, 1500)
    }

    private fun siapkanTts() {
        if (tts != null) return
        tts = TextToSpeech(this) { st ->
            ttsDicek = true
            if (st == TextToSpeech.SUCCESS) {
                val r = tts?.setLanguage(Locale("id", "ID")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                ttsSiap = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                pasangSuaraKak() // suara tetap Kak Gelo (Suara 6)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    // jeda antar-kalimat ("jeda_*") tidak menggerakkan mulut: avatar ikut diam sejenak
                    override fun onStart(id: String?) { if (id?.startsWith("jeda") != true) main.post { jsBicara("Avatar.talkStart()") } }
                    override fun onDone(id: String?) { if (id?.startsWith("jeda") != true) main.post { jsBicara("Avatar.talkStop()") } }
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) { main.post { jsBicara("Avatar.talkStop()") } }
                })
            }
            if (!ttsSiap) main.post {
                Toast.makeText(this, "Suara bahasa Indonesia belum terpasang di HP ini. Kak Gelo tetap bergerak tanpa suara.", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Kak Gelo membacakan teks (atau beranimasi tanpa suara). Diam saat pengukuran agar tidak mengganggu mikrofon. */
    private fun ucapkan(teks: String) {
        if (suaraTutor && ttsSiap && !sedangUkur) {
            // dibacakan per kalimat dengan intonasi & jeda alami (suara tetap Suara 6)
            val t = tts ?: return
            val segmen = Intonasi.segmen(teks)
            segmen.forEachIndexed { i, s ->
                t.setPitch(s.nada)
                t.setSpeechRate(s.laju)
                t.speak(s.teks, if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "gelo_$i")
                if (s.jedaMs > 0) t.playSilentUtterance(s.jedaMs, TextToSpeech.QUEUE_ADD, "jeda_$i")
            }
            t.setPitch(1.0f); t.setSpeechRate(1.0f)
        } else {
            val bersih = Intonasi.bersihkan(teks).replace(Regex("\\s+"), " ")
            jsBicara("Avatar.speakSilent(" + JSONObject.quote(bersih.take(220)) + ")")
        }
    }

    private fun hentikanSuara() {
        tts?.stop()
    }
    /** Gerak mulut dikirim ke avatar yang sedang berbicara: avatar tur bila tur aktif, selain itu avatar layar. */
    private fun jsBicara(perintah: String) {
        if (turIdx >= 0) jsTur(perintah) else js(perintah)
    }

    private val TOPIK_MASALAH = setOf("tidak_terdeteksi", "gagal_sambung", "selisih_besar", "hp2_tidak_mulai", "berubah_ubah")

    /** Ekspresi & pose sesuai jenis jawaban. */
    private fun reaksi(j: Jawaban?) {
        js(
            when {
                j == null -> "Avatar.setExpression('happy');Avatar.setPose('wave',2.8)"
                j.id == null -> "Avatar.setExpression('thinking');Avatar.setPose('idle')"
                j.id == "status" && (buatKonteks().selisihPersen ?: 99.0) <= 3.0 -> "Avatar.setExpression('happy');Avatar.setPose('cheer',2.5)"
                j.id in TOPIK_MASALAH -> "Avatar.setExpression('surprised');Avatar.setPose('explain',3)"
                j.aksi.isNotEmpty() -> "Avatar.setExpression('happy');Avatar.setPose('point',3)"
                else -> "Avatar.setExpression('happy');Avatar.setPose('explain',3)"
            }
        )
    }

    // ---------- navigasi ----------
    private fun tampil(idMinta: String) {
        // "siapkan" & "ukur" (nama lama, masih dipakai tombol aksi tutor/materi) -> layar Praktikum
        val id = if (idMinta == "siapkan" || idMinta == "ukur") "praktikum" else idMinta
        if (id != "desibel") meterJalan = false // mikrofon meter hanya hidup di layar Desibel
        if (id != "hasil") terhapus = null       // tombol "Batalkan hapus" hanya berlaku di layar Hasil
        layar = id
        statusTv = null
        tutorTanya = null
        hentikanSuara()
        val webLama = avatarWeb
        avatarWeb = null
        avatarSiap = false
        antreanJs.clear()
        konten.removeAllViews()
        webLama?.destroy()
        pratinjauWeb?.destroy()
        pratinjauWeb = null
        konten.addView(
            when (id) {
                "praktikum" -> layarPraktikum()
                "hasil" -> layarHasil()
                "tutor" -> layarTutor()
                "laporan" -> layarLaporan()
                "pratinjau" -> layarPratinjau()
                "materi" -> layarMateri()
                "bab" -> layarBab()
                "kuis" -> layarKuis()
                "desibel" -> layarDesibel()
                "rumus" -> layarRumus()
                "sambutan" -> layarSambutan()
                else -> layarMateri()
            }
        )
        // Kak Gelo: tombol melayang di semua layar kecuali layar tutor itu sendiri
        if (id != "tutor" && id != "sambutan" && id != "pratinjau") {
            konten.addView(FrameLayout(this).apply {
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(AKSEN) }
                elevation = dp(6).toFloat()
                contentDescription = "Tanya Kak Gelo"
                tag = "sorot:fab_gelo"
                isClickable = true
                setOnClickListener { simpanMasukan(); tampil("tutor") }
                addView(ikon(R.drawable.ic_chat, TEKS, 24), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
            }, FrameLayout.LayoutParams(dp(54), dp(54), Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, dp(18), dp(12)) })
        }
        nav.visibility = if (id == "sambutan") View.GONE else View.VISIBLE
        nav.removeAllViews()
        listOf(
            Triple("materi", "Materi", R.drawable.ic_book),
            Triple("praktikum", "Praktikum", R.drawable.ic_wave),
            Triple("hasil", "Hasil", R.drawable.ic_chart),
            Triple("laporan", "Laporan", R.drawable.ic_doc),
        ).forEach { (k, label, res) ->
            val aktif = k == id || (id == "pratinjau" && k == "laporan") || ((id == "bab" || id == "kuis" || id == "desibel" || id == "rumus") && k == "materi")
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                contentDescription = label
                tag = "sorot:nav_$k"
                isClickable = true
                setOnClickListener { simpanMasukan(); tampil(k) }
                if (aktif) {
                    // item aktif: lingkaran putih, ikon gelap (seperti referensi)
                    addView(FrameLayout(this@MainActivity).apply {
                        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(TEKS) }
                        addView(ikon(res, BG2, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
                    }, LinearLayout.LayoutParams(dp(50), dp(50)))
                } else {
                    addView(ikon(res, TEKS_REDUP, 22))
                    addView(tv(label, 10.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(3), 0, 0) })
                }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, dp(54), 1f))
        }
        if (turIdx >= 0) posisikanTur()
    }

    private var suhuEt: EditText? = null

    private val jarakEts = HashMap<Int, EditText>()

    private fun simpanMasukan() {
        suhuEt?.text?.toString()?.toDoubleOrNull()?.let { suhu = it }
        jarakEts.forEach { (slot, et) -> jarakPer[slot] = et.text.toString() }
        jarakTeks = jarakPer[1] ?: jarakTeks
        simpanData()
    }

    // ---------- penyimpanan lokal (data tetap ada saat app dibuka lagi) ----------
    private fun simpanData() {
        val e = getSharedPreferences("sonalab", Context.MODE_PRIVATE).edit()
            .putString("data", Titik.keTeks(data))
            .putString("suhu", suhu.toString())
            .putString("bunyi", "${bunyi.f0},${bunyi.f1},${bunyi.persen},${bunyi.durMs}")
        jarakPer.forEach { (k, v) -> e.putString("jarak_$k", v) }
        e.apply()
    }

    private fun muatData() {
        val sp = getSharedPreferences("sonalab", Context.MODE_PRIVATE)
        sp.getString("suhu", null)?.toDoubleOrNull()?.let { suhu = it }
        data.clear()
        data.addAll(Titik.dariTeks(sp.getString("data", "") ?: ""))
        sp.getString("bunyi", null)?.split(",")?.mapNotNull { it.toDoubleOrNull() }?.takeIf { it.size == 4 }?.let {
            bunyi = Ranging.Bunyi(it[0], it[1], it[2].toInt(), it[3])
        }
        for (k in 1..Ranging.MAKS_PEMANCAR) sp.getString("jarak_$k", null)?.let { jarakPer[k] = it }
        peranUI = sp.getString("peran_ui", null)
        jarakTeks = jarakPer[1] ?: ""
    }

    private fun halaman(judulTeks: String, vararg isi: View): ScrollView {
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(76))
        }
        kol.addView(tv("SONALAB", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f })
        kol.addView(tv(judulTeks, 30f, tipis = true).apply { setPadding(0, dp(2), 0, dp(16)) })
        isi.forEach { kol.addView(it) }
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    // ---------- layar Sambutan (onboarding) ----------
    private var slideSambutan = 0

    private fun layarSambutan(): View {
        val slide = listOf(
            Triple("Ukur kecepatan\nbunyi dengan\n", "dua HP", "Satu HP memancarkan, HP lain menangkap. Tanpa tabung, tanpa laptop, tanpa internet."),
            Triple("Cukup HP dan\n", "meteran", "Bluetooth menyatukan hasil kedua HP. Ulangi di beberapa jarak, grafiknya memberi kecepatan bunyi."),
            Triple("Belajar bareng\n", "Kak Gelo", "Tutor offline yang menjawab pertanyaan dan menunjukkan langkah berikutnya."),
        )
        val i = slideSambutan.coerceIn(0, slide.size - 1)
        val (tipis, tebal, ket) = slide[i]
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(20))
        }
        kol.addView(baris(tv("Smart Sound Lab", 14f, warna = TEKS), spasi(8), ikon(R.drawable.ic_wave, TEKS, 18)))
        val hero = SpannableStringBuilder(tipis).apply {
            val a = length
            append(tebal)
            setSpan(TypefaceSpan("sans-serif-medium"), a, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        kol.addView(tv("", 40f, tipis = true).apply {
            text = hero
            setLineSpacing(0f, 1.02f)
            setPadding(0, dp(28), 0, dp(12))
        })
        kol.addView(tv(ket, 15f, warna = TEKS_REDUP).apply { setLineSpacing(0f, 1.2f) })

        val visual: View = if (i == 2) buatAvatar().also {
            avatarWeb = it
            js("Avatar.setExpression('happy');Avatar.setPose('wave',3)")
        } else PerangkatView(this, PerangkatView.DUA_HP)
        kol.addView(visual, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(12); bottomMargin = dp(12) })

        val titik = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            slide.indices.forEach { k ->
                addView(View(this@MainActivity).apply {
                    background = GradientDrawable().apply { cornerRadius = dp(4).toFloat(); setColor(if (k == i) AKSEN else 0x55FFFFFF) }
                }, LinearLayout.LayoutParams(dp(if (k == i) 22 else 7), dp(7)).apply { rightMargin = dp(7) })
            }
        }
        fun selesai() {
            getSharedPreferences("sonalab", Context.MODE_PRIVATE).edit().putBoolean("sambutan_selesai", true).apply()
            slideSambutan = 0
            tampil("siapkan")
            // langsung lanjut ke tur terpandu (kecuali pengguna sudah pernah ikut)
            if (!getSharedPreferences("sonalab", Context.MODE_PRIVATE).getBoolean("tur_selesai", false)) {
                main.postDelayed({ mulaiTur() }, 350)
            }
        }
        val lewati = tv(if (i < slide.size - 1) "Lewati" else "", 14f, warna = TEKS_REDUP).apply {
            setPadding(dp(12), dp(12), dp(16), dp(12))
            isClickable = true
            setOnClickListener { selesai() }
        }
        val lanjut = tombolBulat(R.drawable.ic_arrow_right, putih = true, ukuran = 64, deskripsi = "Lanjut") {
            if (i < slide.size - 1) { slideSambutan = i + 1; tampil("sambutan") } else selesai()
        }
        kol.addView(baris(titik, spasi(berat = 1f), lewati, lanjut))
        return kol
    }

    // ---------- izin ----------
    private fun izinDiperlukan(): Array<String> {
        val l = arrayListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 31) {
            l.add(Manifest.permission.BLUETOOTH_CONNECT)
            l.add(Manifest.permission.BLUETOOTH_ADVERTISE) // untuk "Buat HP ini terlihat"
        }
        return l.toTypedArray()
    }

    private fun denganIzin(lanjut: () -> Unit) {
        val kurang = izinDiperlukan().filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (kurang.isEmpty()) {
            lanjut()
        } else {
            tugasIzin = lanjut
            requestPermissions(kurang.toTypedArray(), 7)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 7) return
        if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            tugasIzin?.invoke()
        } else {
            Toast.makeText(this, "Izin mikrofon dan Bluetooth dibutuhkan.", Toast.LENGTH_LONG).show()
        }
        tugasIzin = null
    }

    // ---------- Bluetooth ----------
    private fun siapkanLink(): BtLink {
        bt?.batal()
        val l = BtLink(
            onPesan = { slot, p -> main.post { terimaPesan(slot, p) } },
            onStatus = { s -> main.post { setStatusBt(s) } },
            onTerputus = { slot -> main.post { terputus(slot) } },
        )
        bt = l
        return l
    }

    private fun setStatusBt(s: String) {
        statusBt = s
        if (layar == "praktikum" && !sedangUkur) { simpanMasukan(); tampil("praktikum") }
    }

    private fun btSiap(): BluetoothAdapter? {
        val a = adapter
        if (a == null) {
            Toast.makeText(this, "HP ini tidak punya Bluetooth.", Toast.LENGTH_LONG).show()
            return null
        }
        if (!a.isEnabled) {
            Toast.makeText(this, "Nyalakan Bluetooth dulu.", Toast.LENGTH_LONG).show()
            return null
        }
        return a
    }

    /**
     * Hasil kueri SDP: tandai hanya HP yang mengiklankan layanan SonaLab (UUID_SONALAB).
     * Perangkat lain yang kebetulan ter-*pair* (earbud, jam, speaker, HP lain) tidak ikut terlihat.
     */
    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private val penerimaSonalab = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            if (i?.action != BluetoothDevice.ACTION_UUID) return
            val d = i.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
            val uuids = i.getParcelableArrayExtra(BluetoothDevice.EXTRA_UUID)
            val ada = uuids?.any { (it as? ParcelUuid) == uuidSonalab } == true
            if (ada) hpSonalab.add(d.address) else hpSonalab.remove(d.address)
            if (layar == "praktikum") { simpanMasukan(); tampil("praktikum") }
        }
    }

    /**
     * Cari HP SonaLab di antara perangkat yang sudah di-*pair*: cek cache SDP dulu, lalu paksa kueri
     * SDP baru. HP Pengirim harus sedang di langkah "Tunggu Penerima" agar layanannya terdaftar.
     */
    @SuppressLint("MissingPermission")
    private fun cariHpSonalab() = denganIzin {
        if (btSiap() == null) return@denganIzin
        val daftar = terpasang()
        daftar.forEach { d -> try { if (d.uuids?.contains(uuidSonalab) == true) hpSonalab.add(d.address) } catch (_: Exception) {} }
        daftar.forEach { d -> try { d.fetchUuidsWithSdp() } catch (_: Exception) {} }
        sonalabDicari = true
        simpanMasukan(); tampil("praktikum")
    }

    private fun jadiHp1() = denganIzin {
        val a = btSiap() ?: return@denganIzin
        peran = 1
        siapkanLink().tunggu(a)
        tampil("praktikum")
    }

    private fun terimaPesan(dari: Int, baris: String) {
        when (val p = Protokol.baca(baris)) {
            is Protokol.Pesan.Halo -> if (peran == 2) {
                slotSaya = p.slot
                statusBt = "Tersambung sebagai HP ${p.slot + 1}"
                setStatusBt(statusBt)
            }
            is Protokol.Pesan.Mulai -> if (peran == 2 && !sedangUkur && slotSaya in p.slots) {
                bunyi = p.bunyi
                mulaiUkur(p.slots, p.bunyi, emptyMap())
            }
            is Protokol.Pesan.Hasil -> if (peran == 1 && sedangUkur && dari in slotsAktif) {
                hasilMitra[dari] = p.ms
                rasioMitra[dari] = p.rasio
                cekSelesai()
            }
            is Protokol.Pesan.Gagal -> if (peran == 1 && sedangUkur && dari in slotsAktif) {
                gagalMitra[dari] = p.alasan
                cekSelesai()
            }
            is Protokol.Pesan.Titik -> if (peran == 2) {
                data.add(Titik.buat(p.jarak, p.dt, bunyiAktif, slotSaya + 1, p.suhu ?: Double.NaN))
                simpanData()
                setStatusUkur("Tercatat: D = %.3f m, dt = %.3f ms, v kasar = %.1f m/s. (%d titik tersimpan di HP ini)"
                    .format(p.jarak, p.dt, 2 * p.jarak / (p.dt / 1000.0), data.size))
            }
            is Protokol.Pesan.Batal -> if (sedangUkur) {
                if (peran == 1) bt?.kirim(Protokol.BATAL) // teruskan ke HP pemancar lain
                batalUkur(if (peran == 1) "HP ${dari + 1} membatalkan." else "HP 1 membatalkan.")
            }
            is Protokol.Pesan.TidakDikenal -> if (baris.startsWith("MULAI;") || baris.startsWith("HASIL;")) {
                setStatusUkur("HP lain memakai SonaLab versi lama. Perbarui semua HP ke versi yang sama.")
            }
        }
    }

    private fun terputus(slot: Int) {
        if (peran == 2) {
            slotSaya = 0
            if (sedangUkur) batalUkur("Sambungan ke HP 1 terputus.")
        } else if (sedangUkur && slot in slotsAktif && slot !in hasilMitra) {
            gagalMitra[slot] = "terputus"
            cekSelesai()
        }
        if (!sedangUkur && layar == "praktikum") { simpanMasukan(); tampil(layar) }
    }

    // ---------- layar Ukur ----------
    private var perangkatView: PerangkatView? = null
    private var ikonMulai: ImageView? = null
    private var progresIsi: View? = null
    private var progresSisa: View? = null
    private var mulaiUkurMs = 0L

    // ---------- layar Praktikum: pilih peran, lalu langkah bernomor per peran ----------
    /** "pengirim" | "penerima" | null (belum memilih). */
    private var peranUI: String? = null
    /** Langkah yang dibuka manual oleh pengguna (selain langkah aktif). */
    private var langkahDibuka: String? = null

    private fun izinLengkap() = izinDiperlukan().all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    @SuppressLint("MissingPermission")
    private fun terpasang(): List<android.bluetooth.BluetoothDevice> =
        try { if (izinLengkap()) adapter?.bondedDevices?.toList().orEmpty() else emptyList() } catch (_: Exception) { emptyList() }

    @SuppressLint("MissingPermission")
    private fun namaHpIni(): String = try { if (izinLengkap()) adapter?.name ?: "HP ini" else "HP ini" } catch (_: Exception) { "HP ini" }

    private fun keadaanAlur(): AlurPraktikum.Keadaan {
        val penerima = bt?.daftar()?.map { it.first }.orEmpty()
        return AlurPraktikum.Keadaan(
            btNyala = adapter?.isEnabled == true,
            izinOk = izinLengkap(),
            jumlahTerpasang = terpasang().size,
            peran = peran,
            tersambung = bt?.tersambung == true,
            jumlahPenerima = if (peran == 1) penerima.size else 0,
            jarakOk = penerima.isNotEmpty() && penerima.all { AlurPraktikum.bacaJarak(jarakPer[it]) != null },
            nData = DataPraktikum.perJarak(data).size,
        )
    }

    private fun pilihPeran(p: String?) {
        if (p != peranUI) {
            bt?.batal(); bt = null; peran = 0; slotSaya = 0
            statusBt = "Belum tersambung."
            hpSonalab.clear(); sonalabDicari = false
        }
        peranUI = p
        langkahDibuka = null
        spL().edit().putString("peran_ui", p).apply()
        tampil("praktikum")
    }

    private fun putuskan() {
        bt?.batal(); bt = null; peran = 0; slotSaya = 0
        statusBt = "Belum tersambung."
        hpSonalab.clear(); sonalabDicari = false
        tampil("praktikum")
    }

    private fun layarPraktikum(): View =
        if (peranUI == null || turIdx >= 0) layarPilihPeran() else layarLangkah(peranUI == "pengirim")

    private fun layarPilihPeran(): View {
        suhuEt = null; jarakEts.clear()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(14), dp(20), dp(76))
        }
        kol.addView(tv("SONALAB", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f })
        kol.addView(tv("Praktikum", 30f, tipis = true))
        kol.addView(tv("Siapkan dua HP (boleh sampai empat). Pilih peran HP ini:", 14f, warna = TEKS_REDUP)
            .apply { setPadding(0, dp(4), 0, dp(16)) })

        fun kartuPeran(judul: String, sub: String, poin: List<String>, ikonRes: Int, utama: Boolean, tagS: String, klik: () -> Unit) =
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = if (utama) GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(AKSEN_LEMBUT, AKSEN)).apply { cornerRadius = dp(28).toFloat() }
                else kaca(radius = 28)
                setPadding(dp(20), dp(18), dp(20), dp(18))
                addView(baris(
                    FrameLayout(this@MainActivity).apply {
                        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(if (utama) 0x33FFFFFF else 0x14FFFFFF) }
                        addView(ikon(ikonRes, TEKS, 26), FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
                        layoutParams = LinearLayout.LayoutParams(dp(54), dp(54))
                    },
                    spasi(14),
                    kolom(tv(judul, 22f, true), tv(sub, 13f, warna = if (utama) 0xE6FFFFFF.toInt() else TEKS_REDUP))
                        .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                    ikon(R.drawable.ic_arrow_right, TEKS, 24),
                ))
                addView(kolom().apply {
                    setPadding(0, dp(12), 0, 0)
                    poin.forEach { addView(tv("•  $it", 13.5f, warna = if (utama) TEKS else 0xFFD5D6DA.toInt()).apply { setPadding(0, dp(2), 0, dp(2)) }) }
                })
                isClickable = true
                setOnClickListener { klik() }
                tag = tagS
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
            }

        kol.addView(kartuPeran("Pengirim", "HP utama · cukup satu",
            listOf("Menunggu Penerima menyambung", "Mengisi suhu dan jarak", "Menekan Mulai dan menyimpan hasil"),
            R.drawable.ic_volume, true, "sorot:peran_pengirim") { pilihPeran("pengirim") })
        kol.addView(kartuPeran("Penerima", "HP pasangan · 1 sampai 3 HP",
            listOf("Menyambung ke Pengirim", "Diletakkan berhadapan dengan Pengirim", "Tidak perlu mengisi apa pun"),
            R.drawable.ic_mic, false, "sorot:peran_penerima") { pilihPeran("penerima") })

        kol.addView(kartu(
            baris(ikon(R.drawable.ic_help, AKSEN, 20), spasi(10), tv("Kenapa keduanya berbunyi?", 15f, true)),
            tv("Saat mengukur, Pengirim dan Penerima bergantian mengirim dan menerima bunyi supaya selisih jam kedua HP saling menghapus. " +
                "Nama peran menunjukkan HP mana yang memulai dan mengatur.", 13f, warna = TEKS_REDUP).apply { setPadding(0, dp(6), 0, 0); setLineSpacing(0f, 1.2f) },
        ).apply { tag = "sorot:peran_info" })
        if (data.isNotEmpty()) {
            kol.addView(tombol("Lihat hasil (${data.size} titik)") { tampil("hasil") })
        }
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun layarLangkah(pengirim: Boolean): View {
        suhuEt = null; jarakEts.clear()
        barisTahap.clear(); statusTv = null; progresIsi = null; progresSisa = null; ikonMulai = null; perangkatView = null
        val k = keadaanAlur()
        // Pengirim: begitu Bluetooth & izin siap, langsung mulai menunggu Penerima
        if (pengirim && peran != 1 && k.btNyala && k.izinOk) main.post { if (layar == "praktikum" && peranUI == "pengirim" && peran != 1) jadiHp1() }
        // Penerima: begitu masuk layar ini, cari HP SonaLab sekali otomatis (bisa diulang lewat tombol "Cari")
        if (!pengirim && !sonalabDicari && k.btNyala && k.izinOk) main.post { if (layar == "praktikum" && peranUI == "penerima" && !sonalabDicari) cariHpSonalab() }
        val langkah = if (pengirim) AlurPraktikum.pengirim(k) else AlurPraktikum.penerima(k)
        val aktif = AlurPraktikum.aktif(langkah)

        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(76))
        }
        kol.addView(baris(
            pil("‹ Ganti peran", false) {
                if (bt?.tersambung == true) {
                    Gaya.dialog(this, "Ganti peran?", "Sambungan Bluetooth dengan HP lain akan diputus.", listOf(
                        Gaya.Tombol("Ganti peran", Gaya.Jenis.UTAMA) { pilihPeran(null) },
                        Gaya.Tombol("Batal", Gaya.Jenis.TEKS),
                    ), label = "PRAKTIKUM").show()
                } else pilihPeran(null)
            },
            spasi(berat = 1f),
            tombolBulat(R.drawable.ic_volume, putih = false, ukuran = 42, deskripsi = "Atur volume") { jalankanAksi("volume") },
            spasi(8),
            tombolBulat(R.drawable.ic_help, putih = true, ukuran = 42, deskripsi = "Bantuan") { simpanMasukan(); bantuanCepat("pandu") },
        ))
        kol.addView(baris(
            FrameLayout(this).apply {
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(if (pengirim) AKSEN else 0x1FFFFFFF) }
                addView(ikon(if (pengirim) R.drawable.ic_volume else R.drawable.ic_mic, TEKS, 24), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
                layoutParams = LinearLayout.LayoutParams(dp(50), dp(50))
            },
            spasi(12),
            kolom(
                tv(if (pengirim) "Pengirim" else if (slotSaya > 0) "Penerima · HP ${slotSaya + 1}" else "Penerima", 28f, tipis = true),
                barisStatus(tengah = false),
            ),
        ).apply { setPadding(0, dp(14), 0, dp(14)) })

        // kemajuan langkah
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(14))
            langkah.forEachIndexed { i, l ->
                addView(View(this@MainActivity).apply {
                    background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(if (l.selesai) HIJAU else if (i == aktif) AKSEN else 0x26FFFFFF) }
                }, LinearLayout.LayoutParams(0, dp(5), 1f).apply { rightMargin = dp(4) })
            }
        })

        langkah.forEachIndexed { i, l ->
            val buka = i == aktif || l.id == langkahDibuka
            val lingkaran = tv(if (l.selesai) "✓" else "${i + 1}", 14f, true, if (l.selesai) BG2 else TEKS).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    when { l.selesai -> setColor(HIJAU); i == aktif -> { setColor(0x33FF5A1F); setStroke(dp(2), AKSEN) }; else -> setColor(0x14FFFFFF) }
                }
            }
            val kartuL = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = if (i == aktif) GradientDrawable().apply { cornerRadius = dp(24).toFloat(); setColor(0x0FFFFFFF); setStroke(dp(1), 0x66FF5A1F) } else kaca()
                setPadding(dp(16), dp(14), dp(16), dp(14))
                alpha = if (i > aktif && !l.selesai) 0.6f else 1f
                tag = "sorot:langkah_${l.id}"
            }
            kartuL.addView(baris(
                lingkaran.also { it.layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)) }, spasi(12),
                kolom(tv(l.judul, 15.5f, true), tv(l.ringkas, 12.5f, warna = if (l.selesai) HIJAU else TEKS_REDUP))
                    .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20).apply { rotation = if (buka) 90f else 0f },
            ).apply {
                isClickable = true
                setOnClickListener { simpanMasukan(); langkahDibuka = if (buka && i != aktif) null else l.id; tampil("praktikum") }
            })
            if (buka) {
                val badan = kolom().apply { setPadding(0, dp(12), 0, 0) }
                isiLangkah(l.id, pengirim, k, badan)
                kartuL.addView(badan)
            }
            kol.addView(kartuL, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
        setProgres(if (sedangUkur) progresSekarang() else if (statusUkur.startsWith("Tercatat")) 1f else 0f)
        sorotTahap(-1)
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun teksLangkah(teks: String) = tv(teks, 14f, warna = 0xFFD5D6DA.toInt()).apply { setLineSpacing(0f, 1.25f); setPadding(0, 0, 0, dp(8)) }

    private fun barisCek(label: String, ok: Boolean, tombolLabel: String?, aksi: () -> Unit) = baris(
        tv(if (ok) "✓" else "!", 14f, true, if (ok) HIJAU else AKSEN).apply { gravity = Gravity.CENTER; minWidth = dp(24) },
        spasi(8),
        tv(label, 14f).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
        if (!ok && tombolLabel != null) pil(tombolLabel, true) { aksi() } else spasi(0),
    ).apply { setPadding(0, dp(6), 0, dp(6)) }

    /** Isi kartu tiap langkah. */
    @SuppressLint("MissingPermission")
    private fun isiLangkah(id: String, pengirim: Boolean, k: AlurPraktikum.Keadaan, badan: LinearLayout) {
        when (id) {
            "izin" -> {
                badan.addView(barisCek("Bluetooth " + if (k.btNyala) "menyala" else "mati", k.btNyala, "Nyalakan") {
                    denganIzin { bukaIntent(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
                })
                badan.addView(barisCek("Izin mikrofon & perangkat sekitar", k.izinOk, "Beri izin") {
                    denganIzin { tampil("praktikum") }
                })
                if (adapter == null) badan.addView(teksLangkah("HP ini tidak punya Bluetooth, jadi tidak bisa dipakai untuk praktikum ini."))
            }
            "pasang" -> {
                badan.addView(teksLangkah("Kedua HP harus dipasangkan (pair) sekali saja. Setelah itu langkah ini selalu tercentang."))
                badan.addView(kartuNamaHp())
                listOf(
                    "Di salah satu HP, buka Pengaturan Bluetooth.",
                    "Ketuk \"Pasangkan perangkat baru\", lalu pilih nama HP yang lain.",
                    "Pastikan kode angka di kedua HP sama, lalu ketuk Pasangkan di keduanya.",
                ).forEachIndexed { i, s -> badan.addView(tv("${i + 1}.  $s", 14f, warna = 0xFFD5D6DA.toInt()).apply { setPadding(0, dp(3), 0, dp(3)) }) }
                badan.addView(teksLangkah("Kalau nama HP tidak muncul di daftar, ketuk \"Buat HP ini terlihat\" di HP yang lain.").apply { setPadding(0, dp(8), 0, dp(4)) })
                badan.addView(baris(
                    pil("Buka Pengaturan Bluetooth", true) { bukaIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                    spasi(8),
                    pil("Buat HP ini terlihat", false) {
                        denganIzin { bukaIntent(Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)) }
                    },
                ))
                val daftar = terpasang()
                if (daftar.isNotEmpty()) {
                    badan.addView(tv("Sudah terpasang: " + daftar.joinToString(", ") { it.name ?: it.address }, 12.5f, warna = HIJAU)
                        .apply { setPadding(0, dp(10), 0, 0) })
                }
            }
            "tunggu" -> {
                badan.addView(kartuNamaHp())
                badan.addView(teksLangkah("HP ini sedang menunggu. Di setiap HP Penerima, buka Praktikum → Penerima → Sambungkan, lalu pilih nama di atas.")
                    .apply { setPadding(0, dp(10), 0, dp(8)) })
                val tersambung = bt?.daftar().orEmpty()
                if (tersambung.isEmpty()) {
                    badan.addView(PerangkatView(this, PerangkatView.DUA_HP).apply { aktif = true }, LinearLayout.LayoutParams(-1, dp(120)))
                    badan.addView(tv("Menunggu Penerima…", 14f, true, AKSEN_LEMBUT).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, -2))
                    if (peran != 1) badan.addView(pil("Mulai menunggu", true) { jadiHp1() })
                    else badan.addView(pil("Mulai ulang menunggu", false) { jadiHp1() })
                } else {
                    tersambung.forEach { (slot, nama) ->
                        badan.addView(barisCek("HP ${slot + 1} · $nama", true, null) {})
                    }
                    if (tersambung.size < Ranging.MAKS_PEMANCAR) {
                        badan.addView(tv("Boleh menambah Penerima lain (maks. ${Ranging.MAKS_PEMANCAR}).", 12.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(4), 0, 0) })
                    }
                    badan.addView(tombol("Lanjut isi jarak  ›", utama = true) { langkahDibuka = null; tampil("praktikum") })
                }
            }
            "jarak" -> {
                badan.addView(kartuSuhu())
                val penerima = bt?.daftar().orEmpty()
                if (penerima.isEmpty()) {
                    badan.addView(teksLangkah("Sambungkan minimal satu Penerima dulu (langkah 3)."))
                } else {
                    badan.addView(tv("JARAK SPEAKER KE SPEAKER", 11.5f, true, TEKS_REDUP).apply { letterSpacing = 0.08f; setPadding(0, dp(14), 0, dp(2)) })
                    badan.addView(tv("Letakkan HP berhadapan, sama tinggi. Ukur dengan meteran dari speaker Pengirim ke speaker tiap Penerima. Mulai dari sekitar 1 m.",
                        12.5f, warna = TEKS_REDUP).apply { setLineSpacing(0f, 1.2f); setPadding(0, 0, 0, dp(6)) })
                    penerima.forEach { (slot, nama) -> badan.addView(barisJarak(slot, nama)) }
                    badan.addView(tombol("Simpan & lanjut ke Ukur  ›", utama = true) {
                        simpanMasukan()
                        val kurang = penerima.filter { AlurPraktikum.bacaJarak(jarakPer[it.first]) == null }
                        if (kurang.isNotEmpty()) Toast.makeText(this, "Isi jarak HP ${kurang.first().first + 1} dulu.", Toast.LENGTH_SHORT).show()
                        else { langkahDibuka = null; tampil("praktikum") }
                    })
                }
            }
            "ukur" -> {
                val penerima = bt?.daftar().orEmpty()
                // ringkasan jarak + ubah cepat
                penerima.forEach { (slot, nama) -> badan.addView(barisJarak(slot, nama)) }
                if (penerima.isNotEmpty()) {
                    badan.addView(kartuRencana(penerima.first().first), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
                }
                badan.addView(panelUkur(pengirim = true), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10); bottomMargin = dp(8) })
                badan.addView(tv("Semua HP diam & hening selama ${DURASI_REKAM_S + HITUNG_MUNDUR_S} detik setelah Mulai.", 12f, warna = TEKS_REDUP)
                    .apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, -2))
                badan.addView(lipatan("Checklist sebelum menekan Mulai", kolom(
                    barisPoin("Jarak diukur dengan meteran dari speaker Pengirim ke speaker Penerima, lalu angkanya sudah diisi.", 13.5f),
                    barisPoin("Kedua HP berhadapan, sama tinggi, tidak dipegang (taruh di meja/kursi).", 13.5f),
                    barisPoin("Volume media kedua HP tinggi; speaker tidak tertutup casing atau jari.", 13.5f),
                    barisPoin("Tidak ada dinding/benda besar tepat di belakang atau di antara HP.", 13.5f),
                    barisPoin("Ruangan hening. Catat suhu ruangan bila berubah.", 13.5f),
                ).apply { setPadding(dp(4), 0, dp(4), dp(8)) }), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
                badan.addView(kartuAlur(), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
                badan.addView(lipatan("Variasi bunyi (opsional)", kartuVariasi()), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
                badan.addView(baris(
                    tv("${data.size} titik tercatat", 14f, true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                    pil("Lihat hasil  ›", false) { simpanMasukan(); tampil("hasil") },
                ).apply { setPadding(0, dp(12), 0, 0) })
            }
            "sambung" -> {
                if (peran == 2 && bt?.tersambung == true) {
                    badan.addView(barisCek("Tersambung" + if (slotSaya > 0) " sebagai HP ${slotSaya + 1}" else "", true, null) {})
                    badan.addView(pil("Putuskan", false) { putuskan() })
                } else {
                    badan.addView(teksLangkah("Hanya HP yang menjalankan SonaLab yang muncul di daftar ini. " +
                        "Pastikan HP Pengirim sudah membuka langkah \"Tunggu Penerima\", lalu ketuk Cari."))
                    badan.addView(baris(pil("Cari HP SonaLab", true) { cariHpSonalab() })
                        .apply { setPadding(0, dp(2), 0, dp(8)) })
                    val daftar = terpasang().filter { hpSonalab.contains(it.address) }
                    when {
                        daftar.isNotEmpty() -> daftar.forEach { dev ->
                            badan.addView(LinearLayout(this).apply {
                                orientation = LinearLayout.HORIZONTAL
                                gravity = Gravity.CENTER_VERTICAL
                                background = kaca(radius = 18)
                                setPadding(dp(14), dp(12), dp(14), dp(12))
                                addView(kotakIkon(R.drawable.ic_phone))
                                addView(kolom(tv(dev.name ?: "Tanpa nama", 15f, true),
                                    tv("SonaLab \u00B7 siap disambung", 11.5f, warna = HIJAU))
                                    .apply { setPadding(dp(12), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
                                addView(pil("Sambung", true) { sambungKe(dev) })
                                isClickable = true
                                setOnClickListener { sambungKe(dev) }
                            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
                        }
                        terpasang().isEmpty() -> badan.addView(teksLangkah("Belum ada HP terpasang. Selesaikan langkah 2 dulu."))
                        sonalabDicari -> badan.addView(teksLangkah("Belum ada HP SonaLab terlihat. Pastikan HP Pengirim sudah di langkah \"Tunggu Penerima\" dan Bluetooth-nya menyala, lalu ketuk Cari lagi."))
                        else -> badan.addView(teksLangkah("Ketuk \"Cari HP SonaLab\" untuk menemukan HP Pengirim."))
                    }
                    if (peran == 2) badan.addView(tv(statusBt, 13f, warna = AKSEN_LEMBUT).apply { setPadding(0, dp(6), 0, 0) })
                }
            }
            "siap" -> {
                listOf(
                    "Letakkan HP ini berhadapan dengan HP Pengirim, sama tinggi.",
                    "Jarak diukur dan diisi di HP Pengirim, bukan di sini.",
                    "Setelah Pengirim menekan Mulai: jangan sentuh HP dan jaga ruangan hening.",
                    "Hasil otomatis tersimpan juga di HP ini.",
                ).forEach { badan.addView(barisPoin(it, 14f)) }
                badan.addView(panelUkur(pengirim = false), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
                badan.addView(kartuAlur(), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
                badan.addView(baris(
                    tv("${data.size} titik tersimpan di HP ini", 14f, true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                    pil("Lihat hasil  ›", false) { tampil("hasil") },
                ).apply { setPadding(0, dp(12), 0, 0) })
            }
        }
    }

    /** Rencana pengambilan data: jarak target × jumlah ulangan, ketuk untuk memakai jarak itu. */
    private fun kartuRencana(slotPertama: Int): View {
        val ulangan = ulanganTarget()
        val rencana = DataPraktikum.rencana(data)
        val berikut = DataPraktikum.berikutnya(rencana, ulangan)
        val jarakKini = AlurPraktikum.bacaJarak(jarakPer[slotPertama])
        val k = kartu()
        k.tag = "sorot:rencana"
        k.addView(baris(
            tv("Rencana pengambilan data", 15f, true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            tv("Ulangan", 12f, warna = TEKS_REDUP),
        ))
        // pilihan ulangan per jarak
        k.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(4))
            listOf(1, 3, 5).forEach { u ->
                addView(pil("$u× per jarak", u == ulangan) {
                    if (!sedangUkur) { spL().edit().putInt("ulangan", u).apply(); seriUlangan = 0; simpanMasukan(); tampil("praktikum") }
                }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(6) })
            }
        })
        k.addView(tv(if (ulangan > 1) "Sekali tekan Mulai, SonaLab mengukur $ulangan× berturut-turut di jarak yang sama. Ulangan membuat hasil lebih teliti."
            else "Satu kali ukur per jarak. Pilih 3× agar hasil lebih teliti.", 12.5f, warna = TEKS_REDUP)
            .apply { setLineSpacing(0f, 1.2f); setPadding(0, dp(4), 0, dp(10)) })
        // target jarak
        k.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            rencana.forEach { t ->
                val lengkap = t.n >= ulangan
                val iniBerikut = t.jarak == berikut
                val dipakai = jarakKini != null && Math.abs(jarakKini - t.jarak) < 0.01
                addView(LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(0, dp(8), 0, dp(8))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(14).toFloat()
                        when {
                            lengkap -> setColor(0x2634C759)
                            dipakai -> { setColor(0x33FF5A1F); setStroke(dp(2), AKSEN) }
                            iniBerikut -> { setColor(0x14FF5A1F); setStroke(dp(1), 0x99FF5A1F.toInt()) }
                            else -> { setColor(0x0FFFFFFF); setStroke(dp(1), 0x1FFFFFFF) }
                        }
                    }
                    addView(tv("${Laporan.f(t.jarak, 0)} m", 15f, true, if (lengkap) HIJAU else TEKS).apply { gravity = Gravity.CENTER })
                    addView(tv(if (lengkap) "✓ ${t.n}" else "${t.n}/$ulangan", 12f, warna = if (lengkap) HIJAU else TEKS_REDUP).apply { gravity = Gravity.CENTER })
                    isClickable = true
                    setOnClickListener {
                        if (sedangUkur) return@setOnClickListener
                        jarakPer[slotPertama] = AlurPraktikum.tulisJarak(t.jarak); seriUlangan = 0; simpanData(); tampil("praktikum")
                    }
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = dp(5) })
            }
        })
        k.addView(tv(when {
            berikut == null -> "Semua jarak target lengkap. Buka Hasil untuk melihat kecepatan bunyi, atau tambah jarak lain."
            jarakKini != null && Math.abs(jarakKini - berikut) < 0.01 -> "Letakkan HP ${slotPertama + 1} tepat ${Laporan.f(berikut, 2)} m dari Pengirim (ukur dengan meteran), lalu tekan Mulai."
            else -> "Berikutnya: ketuk ${Laporan.f(berikut, 0)} m, geser HP ${slotPertama + 1} ke jarak itu, lalu Mulai. Jarak lain (mis. 1,5 m) juga boleh."
        }, 13f, warna = if (berikut == null) HIJAU else 0xFFD5D6DA.toInt()).apply { setLineSpacing(0f, 1.2f); setPadding(0, dp(10), 0, 0) })
        (k.layoutParams as LinearLayout.LayoutParams).bottomMargin = 0
        return k
    }

    /** Nama HP ini: yang harus dipilih di HP lain. */
    private fun kartuNamaHp() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply { cornerRadius = dp(18).toFloat(); setColor(0x14FF5A1F); setStroke(dp(1), 0x55FF5A1F) }
        setPadding(dp(14), dp(12), dp(14), dp(12))
        addView(tv("NAMA HP INI", 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.08f })
        addView(tv(namaHpIni(), 20f, true).apply { setPadding(0, dp(2), 0, 0) })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
    }

    private fun kartuSuhu(): View {
        val et = masukanBesar(Laporan.f(suhu, 1).replace(',', '.'), "27").apply { minEms = 2 }
        suhuEt = et
        fun ubah(dd: Double) { simpanMasukan(); suhu = Math.round((suhu + dd) * 10) / 10.0; et.setText(Laporan.f(suhu, 1).replace(',', '.')); simpanData() }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = kaca(radius = 18)
            setPadding(dp(16), dp(10), dp(10), dp(10))
            addView(kolom(tv("Suhu ruangan", 12f, warna = TEKS_REDUP), baris(et, tv(" °C", 18f, warna = TEKS_REDUP, tipis = true))),
                LinearLayout.LayoutParams(0, -2, 1f))
            addView(tombolGeser("−") { ubah(-1.0) })
            addView(spasi(6))
            addView(tombolGeser("+") { ubah(1.0) })
        }
    }

    private fun tombolGeser(label: String, klik: () -> Unit) = tv(label, 22f, true).apply {
        gravity = Gravity.CENTER
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0x1AFFFFFF); setStroke(dp(1), 0x26FFFFFF) }
        isClickable = true
        setOnClickListener { klik() }
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
    }

    /** Baris jarak satu Penerima: [−] [angka] m [+]. */
    private fun barisJarak(slot: Int, nama: String): View {
        val et = masukanBesar(jarakPer[slot] ?: "", "1.00")
        jarakEts[slot] = et
        fun ubah(arah: Int) {
            val baru = AlurPraktikum.geser(AlurPraktikum.bacaJarak(et.text.toString()), arah)
            et.setText(AlurPraktikum.tulisJarak(baru)); jarakPer[slot] = et.text.toString(); simpanData()
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = kaca(radius = 18)
            setPadding(dp(16), dp(10), dp(10), dp(10))
            addView(kolom(
                tv("Ke HP ${slot + 1}" + if (nama.isNotEmpty()) " · $nama" else "", 12f, warna = TEKS_REDUP).apply {
                    maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
                },
                baris(et, tv(" m", 18f, warna = TEKS_REDUP, tipis = true)),
            ), LinearLayout.LayoutParams(0, -2, 1f))
            addView(tombolGeser("−") { ubah(-1) })
            addView(spasi(6))
            addView(tombolGeser("+") { ubah(1) })
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
        }
    }

    /** Kartu yang bisa dibuka-tutup. */
    private fun lipatan(judul: String, isi: View): View {
        isi.visibility = View.GONE
        val chev = ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20)
        return kolom(
            baris(tv(judul, 14.5f, true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }, chev).apply {
                setPadding(dp(4), dp(8), dp(4), dp(8))
                isClickable = true
                setOnClickListener {
                    val buka = isi.visibility != View.VISIBLE
                    isi.visibility = if (buka) View.VISIBLE else View.GONE
                    chev.rotation = if (buka) 90f else 0f
                }
            },
            isi,
        )
    }

    /** Panel oranye pengukuran: status, progres, tombol Mulai (hanya Pengirim). */
    private fun panelUkur(pengirim: Boolean): View {
        val st = tv(if (!pengirim && !sedangUkur && !statusUkur.startsWith("Tercatat") && !statusUkur.startsWith("Selang"))
            "Menunggu Pengirim menekan Mulai…" else statusUkur, 15f, true, TEKS)
        statusTv = st
        val isi = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(2).toFloat(); setColor(TEKS) } }
        val sisa = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(2).toFloat(); setColor(0x55FFFFFF) } }
        progresIsi = isi; progresSisa = sisa
        val kenop = View(this).apply { background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(TEKS) } }
        val pv = PerangkatView(this, PerangkatView.DUA_HP).apply { aktif = sedangUkur }
        perangkatView = pv
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(AKSEN_LEMBUT, AKSEN)).apply { cornerRadius = dp(26).toFloat() }
            setPadding(dp(18), dp(14), dp(18), dp(16))
            tag = "sorot:panel"
            addView(baris(
                ikon(R.drawable.ic_wave, TEKS, 22), spasi(12),
                kolom(tv(if (pengirim) "PENGUKURAN" else "PENGUKURAN · DIMULAI DARI PENGIRIM", 11f, warna = 0xCCFFFFFF.toInt()).apply { letterSpacing = 0.08f }, st)
                    .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            ))
            addView(pv, LinearLayout.LayoutParams(-1, dp(96)).apply { topMargin = dp(6) })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(isi, LinearLayout.LayoutParams(0, dp(3), 0.001f))
                addView(kenop, LinearLayout.LayoutParams(dp(12), dp(12)))
                addView(sisa, LinearLayout.LayoutParams(0, dp(3), 1f))
            }, LinearLayout.LayoutParams(-1, dp(14)).apply { topMargin = dp(6) })
            if (pengirim) {
                val tengah = tombolBulat(if (sedangUkur) R.drawable.ic_stop else R.drawable.ic_play, putih = true, ukuran = 64,
                    deskripsi = "Mulai atau hentikan") { tekanMulai() }
                tengah.setColorFilter(AKSEN)
                tengah.tag = "sorot:mulai"
                ikonMulai = tengah
                addView(baris(spasi(berat = 1f), tengah, spasi(berat = 1f)).apply { setPadding(0, dp(10), 0, 0) })
                addView(tv(if (sedangUkur) "Ketuk untuk membatalkan" else "Ketuk untuk Mulai", 12f, warna = 0xDDFFFFFF.toInt())
                    .apply { gravity = Gravity.CENTER; setPadding(0, dp(6), 0, 0) }, LinearLayout.LayoutParams(-1, -2))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun sambungKe(dev: android.bluetooth.BluetoothDevice) = denganIzin {
        val a = btSiap() ?: return@denganIzin
        peran = 2
        statusBt = "Menyambung ke ${dev.name ?: dev.address}…"
        siapkanLink().sambung(a, dev)
        tampil("praktikum")
    }


    private val barisTahap = ArrayList<TextView>()

    /** Slot yang ikut putaran berikutnya (atau yang sedang berjalan). */
    private fun slotsUntukAlur(): List<Int> = when {
        sedangUkur -> slotsAktif
        peran == 1 -> listOf(0) + (bt?.daftar()?.map { it.first }?.takeIf { it.isNotEmpty() } ?: listOf(1))
        peran == 2 && slotSaya > 0 -> listOf(0, slotSaya)
        else -> listOf(0, 1)
    }

    /** Kartu "Alur pengukuran": tiap HP bergiliran menjadi pengirim, HP lain menjadi penerima. */
    private fun kartuAlur(): View {
        barisTahap.clear()
        val k = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca()
            setPadding(dp(16), dp(14), dp(16), dp(14))
            tag = "sorot:alur"
        }
        k.addView(tv("Alur pengukuran", 15f, true))
        k.addView(tv("Tiap HP bergantian menjadi pengirim; HP lain menjadi penerima. Waktu dari semua tahap dijumlahkan sehingga selisih jam antar-HP saling menghapus.",
            12.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(4), 0, dp(6)); setLineSpacing(0f, 1.15f) })
        Tahap.daftar(slotsUntukAlur()).forEach { teks ->
            val t = tv(teks, 13.5f).apply { setPadding(dp(10), dp(7), dp(10), dp(7)) }
            barisTahap.add(t)
            k.addView(t, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        }
        sorotTahap(-1)
        return k
    }

    private fun sorotTahap(aktif: Int) {
        barisTahap.forEachIndexed { i, t ->
            val nyala = i == aktif
            t.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(if (nyala) AKSEN else 0x0DFFFFFF)
            }
            t.setTextColor(if (nyala) TEKS else if (aktif > i) 0xFFB9BAC0.toInt() else TEKS)
            t.typeface = if (nyala) FONT_TEBAL else FONT_BIASA
        }
    }

    /** Kartu pilihan variasi bunyi (frekuensi, kenyaringan, durasi). Hanya bisa diubah di HP 1. */
    private fun kartuVariasi(): View {
        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca()
            setPadding(dp(16), dp(14), dp(16), dp(14))
            tag = "sorot:variasi"
        }
        val bisaUbah = peran != 2
        kartu.addView(baris(
            tv("Variasi bunyi", 15f, true), spasi(berat = 1f),
            pil("▶ Dengar", false) { if (!sedangUkur) bunyikanChirp(bunyi) },
        ))
        if (!bisaUbah) {
            kartu.addView(tv("Diatur di HP 1: ${bunyi.label}", 13f, warna = TEKS_REDUP).apply { setPadding(0, dp(6), 0, 0) })
            return kartu
        }
        kartu.addView(tv("Ubah satu hal saja tiap seri pengukuran, lalu bandingkan v di layar Hasil.", 12.5f, warna = TEKS_REDUP)
            .apply { setPadding(0, dp(4), 0, dp(4)) })
        fun barisPilihan(judul: String, opsi: List<Pair<String, Ranging.Bunyi>>) {
            kartu.addView(tv(judul, 12f, warna = TEKS_REDUP).apply { setPadding(0, dp(10), 0, dp(6)) })
            val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val tombolList = ArrayList<Pair<TextView, Ranging.Bunyi>>()
            fun segarkan() = tombolList.forEach { (t, b) ->
                val pilih = when (judul) {
                    "Frekuensi" -> b.f0 == bunyi.f0 && b.f1 == bunyi.f1
                    "Kenyaringan" -> b.persen == bunyi.persen
                    else -> b.durMs == bunyi.durMs
                }
                (t.background as GradientDrawable).apply {
                    if (pilih) { setColor(AKSEN); setStroke(dp(1), AKSEN) } else { setColor(0x14FFFFFF); setStroke(dp(1), 0x1FFFFFFF) }
                }
            }
            opsi.forEach { (label, b) ->
                val t = pil(label, false) {}
                t.setOnClickListener {
                    if (sedangUkur) return@setOnClickListener
                    // ubah hanya parameter baris ini; pilihan baris lain tetap
                    bunyi = when (judul) {
                        "Frekuensi" -> bunyi.copy(f0 = b.f0, f1 = b.f1)
                        "Kenyaringan" -> bunyi.copy(persen = b.persen)
                        else -> bunyi.copy(durMs = b.durMs)
                    }
                    simpanData(); segarkan()
                }
                tombolList.add(t to b)
                r.addView(t, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(6) })
            }
            segarkan()
            kartu.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(r) })
        }
        barisPilihan("Frekuensi", Ranging.Bunyi.PILIHAN_FREK.map { (a, b) ->
            val x = bunyi.copy(f0 = a, f1 = b); x.labelFrek to x
        })
        barisPilihan("Kenyaringan", Ranging.Bunyi.PILIHAN_PERSEN.map { p ->
            "$p% · ${Laporan.f(Desibel.persenKeDb(p), 1)} dB" to bunyi.copy(persen = p)
        })
        barisPilihan("Durasi", Ranging.Bunyi.PILIHAN_DUR.map { d -> "%.0f ms".format(d) to bunyi.copy(durMs = d) })
        return kartu
    }

    private fun tekanMulai() {
        simpanMasukan()
        when {
            sedangUkur -> { bt?.kirim("BATAL"); batalUkur("Dibatalkan.") }
            ulangBerikut != null -> batalUkur("Ulangan otomatis dihentikan. Data yang sudah tercatat tetap tersimpan.")
            peran != 1 -> Toast.makeText(this, "Mulai ditekan di HP Pengirim.", Toast.LENGTH_SHORT).show()
            else -> { seriUlangan = 0; mintaMulai() }
        }
    }

    private fun progresSekarang(): Float {
        val total = (HITUNG_MUNDUR_S + DURASI_REKAM_S) * 1000f
        return ((SystemClock.uptimeMillis() - mulaiUkurMs) / total).coerceIn(0f, 0.97f)
    }

    private fun setProgres(f: Float) {
        val a = progresIsi ?: return
        val b = progresSisa ?: return
        (a.layoutParams as LinearLayout.LayoutParams).weight = f.coerceIn(0.001f, 1f)
        (b.layoutParams as LinearLayout.LayoutParams).weight = (1f - f).coerceIn(0.001f, 1f)
        a.requestLayout(); b.requestLayout()
    }

    /** Ikon tombol tengah, animasi perangkat, dan progres mengikuti status pengukuran. */
    private fun segarkanKontrol() {
        perangkatView?.aktif = sedangUkur
        if (!sedangUkur) sorotTahap(-1)
        ikonMulai?.setImageResource(if (sedangUkur || ulangBerikut != null) R.drawable.ic_stop else R.drawable.ic_play)
        if (!sedangUkur) setProgres(if (statusUkur.startsWith("Tercatat")) 1f else 0f)
    }

    private fun jalankanTickerProgres() {
        val tik = object : Runnable {
            override fun run() {
                if (!sedangUkur) return
                if (layar == "praktikum") setProgres(progresSekarang())
                main.postDelayed(this, 100)
            }
        }
        main.post(tik)
    }

    private fun setStatusUkur(s: String) {
        statusUkur = s
        if (layar == "praktikum") statusTv?.text = s
    }

    private fun mintaMulai() {
        if (bt?.tersambung != true) {
            Toast.makeText(this, "Bluetooth belum tersambung.", Toast.LENGTH_SHORT).show(); return
        }
        if (sedangUkur) return
        val pemancar = bt?.daftar()?.map { it.first } ?: emptyList()
        val jarak = HashMap<Int, Double>()
        for (k in pemancar) {
            val d = jarakPer[k]?.replace(',', '.')?.toDoubleOrNull()
            if (d == null || d <= 0) {
                Toast.makeText(this, "Isi jarak HP 1 ↔ HP ${k + 1} (m) dulu.", Toast.LENGTH_SHORT).show(); return
            }
            jarak[k] = d
        }
        val slots = listOf(0) + pemancar
        denganIzin {
            bt?.kirim(Protokol.mulai(bunyi, slots))
            mulaiUkur(slots, bunyi, jarak)
        }
    }

    // ---------- inti pengukuran ----------
    private fun mulaiUkur(slots: List<Int>, b: Ranging.Bunyi, jarak: Map<Int, Double>) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            setStatusUkur("Izin mikrofon belum diberikan.")
            if (peran == 2) bt?.kirim(Protokol.gagal(slotSaya, "Izin mikrofon HP ${slotSaya + 1} belum diberikan."))
            return
        }
        sedangUkur = true
        mulaiUkurMs = SystemClock.uptimeMillis()
        segarkanKontrol()
        jalankanTickerProgres()
        slotsAktif = slots
        bunyiAktif = b
        jarakAktif = jarak
        hasilSaya = null
        hasilMitra.clear(); gagalMitra.clear(); rasioMitra.clear()
        langkahDibuka = null
        tampil("praktikum") // bangun ulang agar kartu Alur memuat semua HP yang ikut putaran ini

        for (i in 0 until HITUNG_MUNDUR_S) {
            main.postDelayed({ if (sedangUkur) setStatusUkur("Bersiap... ${HITUNG_MUNDUR_S - i}") }, i * 1000L)
        }
        main.postDelayed({ if (sedangUkur) rekam(slotSaya) }, HITUNG_MUNDUR_S * 1000L)
        // HP 1: jangan menunggu selamanya bila ada HP pemancar yang diam (mis. versi app berbeda)
        if (peran == 1) {
            batasWaktu?.let { main.removeCallbacks(it) }
            val r = Runnable {
                if (!sedangUkur) return@Runnable
                slots.drop(1).filter { it !in hasilMitra && it !in gagalMitra }.forEach {
                    gagalMitra[it] = "tidak menjawab (pastikan versi SonaLab sama)"
                }
                cekSelesai()
            }
            batasWaktu = r
            main.postDelayed(r, (HITUNG_MUNDUR_S + DURASI_REKAM_S + 8) * 1000L)
        }
    }

    @SuppressLint("MissingPermission")
    private fun rekam(slot: Int) {
        val sr = Ranging.SR
        val total = sr * DURASI_REKAM_S
        val minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        var rec = AudioRecord(
            MediaRecorder.AudioSource.UNPROCESSED, sr, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf * 4, 16384)
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            rec = AudioRecord(
                MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf * 4, 16384)
            )
        }
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            val lain = if (slot == 0) slotsAktif.drop(1) else listOf(0)
            selesaiSaya(lain.associateWith { Ranging.Hasil(false, alasan = "Mikrofon HP ${slot + 1} tidak bisa dibuka.") }); return
        }

        val mulaiMs = System.currentTimeMillis()
        rec.startRecording()
        val buf = ShortArray(total)

        // chirp dibunyikan pada waktu slot HP ini
        val b = bunyiAktif
        val slots = slotsAktif
        main.postDelayed({ if (sedangUkur) bunyikanChirp(b) }, (Ranging.waktuSlot(slot) * 1000).toLong())
        val tik = object : Runnable {
            override fun run() {
                if (!sedangUkur) return
                val t = (System.currentTimeMillis() - mulaiMs) / 1000.0
                val sisa = DURASI_REKAM_S - t
                setStatusUkur(Tahap.statusSaatIni(slots, t) + " · %.0f dtk".format(maxOf(sisa, 0.0)))
                sorotTahap(Tahap.indeksSaatIni(slots, t))
                main.postDelayed(this, 250)
            }
        }
        main.post(tik)

        Thread {
            var n = 0
            while (n < total && sedangUkur) {
                val r = rec.read(buf, n, minOf(4096, total - n))
                if (r <= 0) break
                n += r
            }
            try { rec.stop() } catch (_: Exception) {}
            rec.release()
            if (!sedangUkur) return@Thread
            main.post { setStatusUkur("Menghitung...") }
            val x = DoubleArray(n) { buf[it] / 32768.0 }
            val lain = if (slot == 0) slots.drop(1) else listOf(0)
            val h = Ranging.ukurSelangBanyak(x, sr, slot, lain, b)
            main.post {
                if (!sedangUkur) return@post
                selesaiSaya(h)
            }
        }.start()
    }

    private fun bunyikanChirp(b: Ranging.Bunyi) {
        val sr = Ranging.SR
        val c = Ranging.chirp(sr, 0.0, b)
        val amp = b.persen / 100.0
        val pcm = ShortArray(c.size) { (c[it] * amp * Short.MAX_VALUE).toInt().toShort() }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        main.postDelayed({ try { track.release() } catch (_: Exception) {} }, 500)
    }

    private fun selesaiSaya(h: Map<Int, Ranging.Hasil>) {
        if (peran == 2) {
            // HP pemancar: kirim selangnya ke HP 1; titik data dikirim balik oleh HP 1 (TITIK2)
            val r = h[0]
            if (r == null || !r.ok) {
                val alasan = r?.alasan ?: "Gagal mengukur."
                bt?.kirim(Protokol.gagal(slotSaya, alasan))
                setStatusUkur(alasan)
            } else {
                bt?.kirim(Protokol.hasil(slotSaya, r.selangMs, r.rasio))
                setStatusUkur("Selang HP ini: %+.3f ms. Terkirim ke HP 1, menunggu hasil...".format(r.selangMs))
            }
            sedangUkur = false
            segarkanKontrol()
            return
        }
        hasilSaya = h
        setStatusUkur("Menunggu hasil dari HP pemancar...")
        cekSelesai()
    }

    /** HP 1: gabungkan bila hasil sendiri dan semua HP pemancar (berhasil/gagal) sudah masuk. */
    private fun cekSelesai() {
        if (!sedangUkur || peran != 1) return
        val saya = hasilSaya
        val pemancar = slotsAktif.drop(1)
        val belum = pemancar.filter { it !in hasilMitra && it !in gagalMitra }
        if (saya == null || belum.isNotEmpty()) return
        sedangUkur = false
        batasWaktu?.let { main.removeCallbacks(it) }
        segarkanKontrol()
        val laporan = ArrayList<String>()
        val saran = ArrayList<String>()
        var tercatat = 0
        for (k in pemancar) {
            val hp = "HP ${k + 1}"
            val a = saya[k]
            val b = hasilMitra[k]
            when {
                gagalMitra[k] != null -> laporan.add("$hp: ${gagalMitra[k]}")
                a == null || !a.ok -> laporan.add("$hp: ${a?.alasan ?: "gagal"}")
                b == null -> laporan.add("$hp: tidak ada hasil")
                else -> {
                    val dt = a.selangMs + b
                    val d = jarakAktif[k] ?: 0.0
                    // kualitas sinyal = yang terlemah dari kedua arah (versi lama tidak mengirim rasio -> pakai milik HP ini)
                    val rm = rasioMitra[k] ?: 0.0
                    val rasio = if (rm > 0) minOf(a.rasio, rm) else a.rasio
                    val mutu = Ranging.kualitas(rasio)
                    if (dt <= 0) laporan.add("$hp: hasil tidak masuk akal (dt = %.3f ms)".format(dt))
                    else {
                        data.add(Titik.buat(d, dt, bunyiAktif, k + 1, suhu))
                        bt?.kirimKe(k, Protokol.titik(d, dt, suhu))
                        tercatat++
                        laporan.add("$hp: D = %.3f m, dt = %.3f ms, v kasar = %.1f m/s, sinyal %s".format(d, dt, 2 * d / (dt / 1000.0), mutu))
                        if (mutu == "lemah") saran.add("Sinyal $hp lemah: naikkan kenyaringan/volume atau arahkan speaker saling berhadapan.")
                    }
                }
            }
        }
        simpanData()
        val judul = when {
            tercatat == pemancar.size -> "Tercatat $tercatat titik."
            tercatat > 0 -> "Tercatat $tercatat dari ${pemancar.size} titik."
            else -> "Belum ada titik tercatat. Naikkan kenyaringan atau dekatkan HP, lalu ulangi."
        }
        // ulangan otomatis: lanjut ke ulangan berikutnya di jarak yang sama bila semua berhasil
        val target = ulanganTarget()
        var ekor = ""
        if (tercatat == pemancar.size && tercatat > 0) {
            seriUlangan++
            if (seriUlangan < target) {
                ekor = "\nUlangan ${seriUlangan + 1} dari $target dimulai dalam 3 detik. Tetap diam. (ketuk ■ untuk berhenti)"
                val r = Runnable {
                    ulangBerikut = null
                    if (!sedangUkur && peran == 1 && bt?.tersambung == true) mintaMulai() else segarkanKontrol()
                }
                ulangBerikut = r
                main.postDelayed(r, 3000)
            } else {
                ekor = if (target > 1) "\nSelesai $target ulangan di jarak ini. Geser HP ke jarak berikutnya, lalu Mulai lagi." else ""
                seriUlangan = 0
            }
        } else {
            seriUlangan = 0
        }
        setStatusUkur(judul + "\n" + laporan.joinToString("\n") + (if (saran.isEmpty()) "" else "\n" + saran.joinToString("\n")) + ekor)
        segarkanKontrol()
        // segarkan rencana pengambilan data & jumlah titik
        if (layar == "praktikum" && ulangBerikut == null) { simpanMasukan(); tampil("praktikum") }
    }

    private fun batalUkur(alasan: String) {
        sedangUkur = false
        batasWaktu?.let { main.removeCallbacks(it) }
        ulangBerikut?.let { main.removeCallbacks(it) }
        ulangBerikut = null
        seriUlangan = 0
        segarkanKontrol()
        setStatusUkur(alasan)
    }

    // ---------- ulangan otomatis per jarak ----------
    private var seriUlangan = 0
    private var ulangBerikut: Runnable? = null
    private val rasioMitra = HashMap<Int, Double>()
    private fun ulanganTarget() = spL().getInt("ulangan", 3)

    // ---------- layar Tutor ----------
    private fun buatKonteks(): Konteks {
        val reg = Ranging.regresi(data.map { it[0] }, data.map { it[1] })
        val ok = reg != null && reg.b > 0
        val v = if (ok) Ranging.vDariGradien(reg!!.b, reg.db).first else null
        val vt = Ranging.vTeori(suhu)
        return Konteks(
            btNyala = adapter?.isEnabled == true,
            peran = peran,
            tersambung = bt?.tersambung == true,
            jarakTerisi = jarakPer.values.any { (it.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0 },
            sedangUkur = sedangUkur,
            jarakData = data.map { it[0] },
            r2 = if (ok && data.size > 2) reg!!.r2 else null,
            offsetCm = if (ok && v != null) -reg!!.a / 1000.0 * v * 100 else null,
            selisihPersen = v?.let { abs(it - vt) / vt * 100 },
            vFit = v,
        )
    }

    private fun bukaTutorId(id: String?) {
        idTertunda = id
        tampil("tutor")
    }

    /** Jalankan tombol solusi dari jawaban tutor. */
    private fun jalankanAksi(kode: String) {
        when {
            kode.startsWith("layar:") -> { simpanMasukan(); tampil(kode.removePrefix("layar:")) }
            kode == "pengaturan:bluetooth" -> bukaIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            kode == "pengaturan:izin" -> bukaIntent(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            )
            kode == "volume" -> (getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                .adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            kode == "bagikan" -> if (data.isEmpty()) {
                Toast.makeText(this, "Belum ada data untuk dibagikan.", Toast.LENGTH_SHORT).show()
            } else bagikan()
            kode == "aksi:tur" -> mulaiTur()
            kode == "aksi:hp1" -> pilihPeran("pengirim")
            kode == "aksi:hp2" -> pilihPeran("penerima")
            kode.startsWith("tanya:") -> {
                val id = kode.removePrefix("tanya:")
                val f = tutorTanya
                if (layar == "tutor" && f != null) f(id) else bukaTutorId(id)
            }
        }
    }

    private fun bukaIntent(i: Intent) {
        try {
            startActivity(i)
        } catch (_: Exception) {
            Toast.makeText(this, "Tidak bisa membuka pengaturan itu di HP ini.", Toast.LENGTH_SHORT).show()
        }
    }

    /** Pop-up bantuan cepat tanpa meninggalkan layar. */
    private fun bantuanCepat(id: String) {
        val j = tutor.jawabId(id, buatKonteks())
        val tombol = ArrayList<Gaya.Tombol>()
        j.aksi.firstOrNull { !it.kode.startsWith("tanya:") && it.kode != "layar:$layar" }?.let { a ->
            tombol.add(Gaya.Tombol(a.label, Gaya.Jenis.UTAMA) { jalankanAksi(a.kode) })
        }
        tombol.add(Gaya.Tombol("Tanya Kak Gelo", if (tombol.isEmpty()) Gaya.Jenis.UTAMA else Gaya.Jenis.BIASA) { bukaTutorId(id) })
        tombol.add(Gaya.Tombol("Tutup", Gaya.Jenis.TEKS))
        Gaya.dialog(this, tutor.judul(id), j.teks, tombol, label = "BANTUAN KAK GELO").show()
    }

    private fun labelPilihan(kode: String) = when {
        kode == "__topik" -> "\u2630 Jelajahi topik"
        kode.startsWith("__kat:") -> kode.removePrefix("__kat:")
        else -> tutor.judul(kode)
    }

    private fun pil(teks: String, utama: Boolean, klik: () -> Unit) = tv(teks, 13.5f, utama).apply {
        setPadding(dp(12), dp(8), dp(12), dp(8))
        background = GradientDrawable().apply {
            cornerRadius = dp(18).toFloat()
            if (utama) setColor(AKSEN) else { setColor(0x14FFFFFF); setStroke(dp(1), 0x1FFFFFFF) }
        }
        isClickable = true
        setOnClickListener { klik() }
    }

    private fun gelembung(p: Pesan, pilih: (String) -> Unit): View {
        val lebarMaks = (resources.displayMetrics.widthPixels * 0.82).toInt()
        val wadah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                if (p.dariPengguna) setColor(AKSEN) else { setColor(PERMUKAAN); setStroke(dp(1), 0x14FFFFFF) }
            }
        }
        wadah.addView(tv(p.teks, 15f).apply {
            maxWidth = lebarMaks - dp(28)
            setLineSpacing(0f, 1.15f)
            setTextIsSelectable(true)
        })
        // tombol solusi
        p.aksi.forEachIndexed { i, a ->
            wadah.addView(pil("\u2192 " + a.label, i == 0) { jalankanAksi(a.kode) },
                LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
        }
        // pilihan topik yang bisa diketuk
        if (p.pilihan.isNotEmpty()) {
            if (p.judulPilihan.isNotEmpty()) {
                wadah.addView(tv(p.judulPilihan, 12.5f, true, TEKS_REDUP).apply { setPadding(0, dp(10), 0, dp(2)) })
            }
            p.pilihan.forEach { k ->
                wadah.addView(tv("\u203A  " + labelPilihan(k), 14.5f).apply {
                    maxWidth = lebarMaks - dp(28)
                    setPadding(0, dp(7), 0, dp(7))
                    isClickable = true
                    setOnClickListener { pilih(k) }
                })
            }
        }
        return LinearLayout(this).apply {
            gravity = if (p.dariPengguna) Gravity.END else Gravity.START
            setPadding(0, dp(4), 0, dp(4))
            addView(wadah, LinearLayout.LayoutParams(-2, -2))
        }
    }

    private fun layarTutor(): View {
        suhuEt = null; jarakEts.clear()
        val ctx0 = buatKonteks()
        siapkanTts()
        val sapaBaru = chat.isEmpty()
        if (sapaBaru) {
            chat.add(
                Pesan(
                    false,
                    "Halo! Aku Kak Gelo, tutor SonaLab. Aku bekerja offline di HP ini. Ketuk topik di bawah, atau ketik pertanyaanmu " +
                        "(saran muncul saat kamu mengetik).\n\n" + tutor.langkahBerikut(ctx0),
                    tutor.aksiPandu(ctx0),
                )
            )
        }

        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(4))
        }
        val web = buatAvatar()
        avatarWeb = web
        val tombolSuara = pil(if (suaraTutor) "\uD83D\uDD0A Suara nyala" else "\uD83D\uDD07 Suara mati", false) {}
        tombolSuara.setOnClickListener {
            suaraTutor = !suaraTutor
            if (!suaraTutor) { hentikanSuara(); js("Avatar.talkStop()") }
            tombolSuara.text = if (suaraTutor) "\uD83D\uDD0A Suara nyala" else "\uD83D\uDD07 Suara mati"
        }
        val kepala = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(web, LinearLayout.LayoutParams(dp(112), dp(140)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, 0, 0)
                addView(tv("SONALAB \u00B7 TUTOR", 12f, true, TEKS_REDUP))
                addView(tv("Kak Gelo", 30f, true))
                addView(tv("Asisten gelombang bunyi, offline", 13f, warna = TEKS_REDUP).apply { setPadding(0, 0, 0, dp(8)) })
                addView(HorizontalScrollView(this@MainActivity).apply {
                    isHorizontalScrollBarEnabled = false
                    addView(baris(
                        tombolSuara, spasi(8),
                        pil("▶ Ulangi tur", false) { mulaiTur() },
                    ))
                })
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        kol.addView(kepala, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })

        val daftar = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val gulir = ScrollView(this).apply { addView(daftar) }
        kol.addView(gulir, LinearLayout.LayoutParams(-1, 0, 1f))

        // saran saat mengetik (autocomplete)
        val kotakSaran = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca(0x1A, 18)
            setPadding(dp(12), dp(4), dp(12), dp(4))
            visibility = View.GONE
        }
        kol.addView(kotakSaran, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        val barisChip = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        kol.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(barisChip)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        val input = masukan("", "Ketik pertanyaanmu...").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            imeOptions = EditorInfo.IME_ACTION_SEND
            isSingleLine = true
        }
        val barisInput = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        barisInput.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        barisInput.tag = "sorot:tanya"
        kol.addView(barisInput, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        fun turun() = gulir.post { gulir.fullScroll(View.FOCUS_DOWN) }

        lateinit var pilih: (String) -> Unit
        fun tambah(p: Pesan) {
            chat.add(p)
            daftar.addView(gelembung(p, pilih))
            turun()
        }
        fun balas(j: Jawaban) {
            if (j.id == null) {
                tambah(Pesan(false, j.teks, pilihan = j.saran))
            } else {
                tambah(Pesan(false, j.teks, j.aksi, j.saran, if (j.saran.isEmpty()) "" else "Topik terkait"))
            }
            reaksi(j)
            ucapkan(j.teks)
        }
        pilih = { k ->
            when {
                k == "__topik" -> tambah(
                    Pesan(false, "Mau belajar tentang apa?", pilihan = tutor.perKategori().map { "__kat:" + it.first })
                )
                k.startsWith("__kat:") -> {
                    val nama = k.removePrefix("__kat:")
                    val isi = tutor.perKategori().firstOrNull { it.first == nama }?.second ?: emptyList()
                    tambah(Pesan(true, nama))
                    tambah(Pesan(false, "Pertanyaan seputar $nama:", pilihan = isi.map { it.id }))
                }
                else -> {
                    tambah(Pesan(true, tutor.judul(k)))
                    balas(tutor.jawabId(k, buatKonteks()))
                }
            }
        }
        tutorTanya = { id -> pilih(id) }

        fun kirimTeks(q: String) {
            val t = q.trim()
            if (t.isEmpty()) return
            tambah(Pesan(true, t))
            balas(tutor.jawab(t, buatKonteks()))
        }

        CHIP_TETAP.forEach { k ->
            barisChip.addView(pil(labelPilihan(k), k == "__topik") { pilih(k) },
                LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(e: Editable?) {
                val hasil = tutor.saranKetik(e?.toString() ?: "")
                kotakSaran.removeAllViews()
                kotakSaran.visibility = if (hasil.isEmpty()) View.GONE else View.VISIBLE
                hasil.forEach { en ->
                    kotakSaran.addView(tv("\u2315  " + en.judul, 14.5f).apply {
                        setPadding(0, dp(8), 0, dp(8))
                        isClickable = true
                        setOnClickListener {
                            input.setText("")
                            pilih(en.id)
                        }
                    })
                }
            }
        })

        barisInput.addView(tombol("Kirim", true) {
            kirimTeks(input.text.toString()); input.setText("")
        }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
        input.setOnEditorActionListener { _, aksi, _ ->
            if (aksi == EditorInfo.IME_ACTION_SEND) {
                kirimTeks(input.text.toString()); input.setText(""); true
            } else false
        }

        chat.forEach { daftar.addView(gelembung(it, pilih)) }
        if (sapaBaru) {
            reaksi(null)
            // TTS butuh waktu siap; sapaan diucapkan setelah mesin suara selesai inisialisasi
            main.postDelayed({
                if (layar == "tutor" && idTertunda == null && turIdx < 0) {
                    // rekaman sapaan (bila ada) menggantikan TTS untuk sapaan pembuka
                    ucapkan(chat.first().teks)
                }
            }, 900)
        } else {
            js("Avatar.setExpression('happy');Avatar.setPose('wave',1.8)")
        }
        idTertunda?.let { idTertunda = null; pilih(it) }
        turun()
        return kol
    }

    // ---------- Alat: Pengukur desibel ----------
    @Volatile private var meterJalan = false
    private var meterView: MeterView? = null
    private var dbHalus = 0.0
    private var dbMin = Double.MAX_VALUE
    private var dbMaks = 0.0
    private var dbJumlah = 0.0
    private var dbN = 0
    private var teksMinMaks: TextView? = null
    private var teksIntensitas: TextView? = null
    private val barisRujukan = ArrayList<TextView>()

    private fun kalibrasiDb() = spL().getFloat("db_kalibrasi", Desibel.KALIBRASI_BAWAAN.toFloat()).toDouble()

    private fun layarDesibel(): View {
        suhuEt = null; jarakEts.clear(); barisRujukan.clear()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(80))
        }
        kol.addView(baris(pil("‹ Materi", false) { tampil("materi") }, spasi(berat = 1f), tv("ALAT", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f }))
        kol.addView(tv("Desibel", 30f, tipis = true).apply { setPadding(0, dp(10), 0, 0) })
        kol.addView(tv("Taraf intensitas bunyi di sekitarmu, diukur dengan mikrofon HP.", 13.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(2), 0, dp(12)) })

        val mv = MeterView(this).apply {
            db = dbHalus; maks = dbMaks; aktif = meterJalan
            keterangan = if (meterJalan) Desibel.RUJUKAN[Desibel.indeksRujukan(dbHalus)].contoh else "Ketuk Mulai untuk mengukur"
        }
        meterView = mv
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca(radius = 28)
            setPadding(dp(12), dp(16), dp(12), dp(16))
            addView(mv, LinearLayout.LayoutParams(-1, dp(250)))
            val mm = tv("", 13.5f, warna = TEKS_REDUP).apply { gravity = Gravity.CENTER }
            teksMinMaks = mm
            addView(mm, LinearLayout.LayoutParams(-1, -2))
            addView(baris(
                spasi(berat = 1f),
                pil(if (meterJalan) "❚❚  Jeda" else "▶  Mulai", true) { if (meterJalan) hentikanMeter() else mulaiMeter() },
                spasi(10),
                pil("Ulang", false) { dbMin = Double.MAX_VALUE; dbMaks = 0.0; dbJumlah = 0.0; dbN = 0; perbaruiMeter() },
                spasi(berat = 1f),
            ).apply { setPadding(0, dp(14), 0, 0) })
            tag = "sorot:meter_db"
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        // rumus + intensitas saat ini
        kol.addView(blokView(Materi.Blok.Persamaan("β = 10 \\log \\frac{I}{I_0}", "Taraf intensitas bunyi",
            listOf("β" to "taraf intensitas (dB)", "I" to "intensitas bunyi (W/m²)", "I_0" to "10⁻¹² W/m², ambang pendengaran"))))
        val ti = tv("", 13.5f, warna = TEKS_REDUP).apply { setPadding(dp(4), 0, dp(4), dp(14)); setLineSpacing(0f, 1.2f) }
        teksIntensitas = ti
        kol.addView(ti)

        // tabel rujukan
        val tabel = kartu(tv("Pembanding", 15f, true))
        Desibel.RUJUKAN.forEach { r ->
            val t = tv("${r.db} dB   ·   ${r.contoh}", 14f).apply { setPadding(dp(10), dp(7), dp(10), dp(7)) }
            barisRujukan.add(t)
            tabel.addView(t, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
        }
        tabel.addView(tv("Di atas 85 dB dalam waktu lama bisa merusak pendengaran.", 12.5f, warna = AKSEN_LEMBUT).apply { setPadding(0, dp(8), 0, 0) })
        kol.addView(tabel)

        // uji kenyaringan chirp
        val uji = kartu(
            tv("Uji kenyaringan chirp", 15f, true),
            tv("Bunyikan chirp SonaLab lalu lihat lonjakan di meter. Kenyaringan dihitung dari amplitudo: dB = 20 · log(A / A_penuh).",
                12.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(4), 0, dp(10)); setLineSpacing(0f, 1.2f) },
        )
        uji.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            Ranging.Bunyi.PILIHAN_PERSEN.forEach { p ->
                addView(pil("$p% · ${Laporan.f(Desibel.persenKeDb(p), 1)} dB", false) {
                    if (!meterJalan) mulaiMeter()
                    main.postDelayed({ if (!sedangUkur) bunyikanChirp(bunyi.copy(persen = p)) }, 300)
                }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(6) })
            }
        }.let { r -> HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(r) } })
        kol.addView(uji)

        // kalibrasi
        val nilaiKal = tv("", 15f, true)
        fun tulisKal() { nilaiKal.text = "Koreksi: +%.0f dB".format(kalibrasiDb()) }
        tulisKal()
        fun ubahKal(dd: Double) { spL().edit().putFloat("db_kalibrasi", (kalibrasiDb() + dd).toFloat()).apply(); tulisKal(); perbaruiMeter() }
        kol.addView(lipatan("Kalibrasi (opsional)", kolom(
            tv("Mikrofon tiap HP berbeda, jadi angka di atas adalah perkiraan. Bila punya sound level meter atau aplikasi yang sudah dikalibrasi, " +
                "ukur bunyi yang sama lalu geser koreksi sampai angkanya sama.", 13f, warna = TEKS_REDUP).apply { setLineSpacing(0f, 1.2f) },
            baris(nilaiKal.also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                tombolGeser("−") { ubahKal(-1.0) }, spasi(6), tombolGeser("+") { ubahKal(1.0) }).apply { setPadding(0, dp(10), 0, 0) },
            pil("Kembalikan bawaan", false) { spL().edit().remove("db_kalibrasi").apply(); tulisKal(); perbaruiMeter() }
                .also { it.layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(10) } },
        ).apply { setPadding(dp(4), 0, dp(4), dp(8)) }))

        perbaruiMeter()
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun perbaruiMeter() {
        val mv = meterView ?: return
        mv.aktif = meterJalan || dbN > 0
        mv.db = dbHalus
        mv.maks = dbMaks
        mv.keterangan = if (mv.aktif) Desibel.RUJUKAN[Desibel.indeksRujukan(dbHalus)].contoh else "Ketuk Mulai untuk mengukur"
        teksMinMaks?.text = if (dbN > 0) "min %.0f  ·  rata-rata %.0f  ·  maks %.0f dB".format(dbMin, dbJumlah / dbN, dbMaks) else "Pastikan mikrofon tidak tertutup jari."
        teksIntensitas?.text = if (dbN > 0) "Saat ini ≈ %.0f dB, artinya I ≈ %s W/m² (%s kali ambang pendengaran).".format(
            dbHalus, String.format(Locale.US, "%.1e", Desibel.intensitas(dbHalus)).replace("e", " × 10^"),
            String.format(Locale("id", "ID"), "%,.0f", Desibel.intensitas(dbHalus) / Desibel.I0),
        ) else "Contoh: percakapan 60 dB berarti I = 10⁻⁶ W/m², sejuta kali ambang pendengaran."
        val aktifIdx = if (dbN > 0) Desibel.indeksRujukan(dbHalus) else -1
        barisRujukan.forEachIndexed { i, t ->
            t.background = GradientDrawable().apply { cornerRadius = dp(12).toFloat(); setColor(if (i == aktifIdx) 0x33FF5A1F else 0x00000000) }
            t.setTextColor(if (i == aktifIdx) TEKS else 0xFFC9CACF.toInt())
            t.typeface = if (i == aktifIdx) FONT_TEBAL else FONT_BIASA
        }
    }

    @SuppressLint("MissingPermission")
    private fun mulaiMeter() {
        if (sedangUkur) { Toast.makeText(this, "Tunggu pengukuran selesai dulu.", Toast.LENGTH_SHORT).show(); return }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            tugasIzin = { mulaiMeter() }
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
            return
        }
        if (meterJalan) return
        meterJalan = true
        tampil("desibel")
        val sr = 48000
        val blok = sr / 10 // 100 ms
        Thread {
            val minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            var rec = AudioRecord(MediaRecorder.AudioSource.UNPROCESSED, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf * 2, blok * 4))
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                rec = AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf * 2, blok * 4))
            }
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release(); meterJalan = false
                main.post { Toast.makeText(this, "Mikrofon tidak bisa dibuka.", Toast.LENGTH_LONG).show(); if (layar == "desibel") tampil("desibel") }
                return@Thread
            }
            val buf = ShortArray(blok)
            rec.startRecording()
            var lewati = 3 // buang blok awal (lonjakan saat mikrofon menyala)
            while (meterJalan && !sedangUkur) {
                val n = rec.read(buf, 0, blok)
                if (n <= 0) break
                if (lewati-- > 0) continue
                val db = Desibel.spl(Desibel.dbfs(Desibel.rms(buf, n)), kalibrasiDb())
                main.post {
                    if (!meterJalan) return@post
                    dbHalus = if (dbN == 0) db else Desibel.halus(dbHalus, db)
                    dbMin = minOf(dbMin, db); dbMaks = maxOf(dbMaks, db); dbJumlah += db; dbN++
                    if (layar == "desibel") perbaruiMeter()
                }
            }
            try { rec.stop() } catch (_: Exception) {}
            rec.release()
            meterJalan = false
        }.start()
    }

    private fun hentikanMeter() {
        meterJalan = false
        if (layar == "desibel") main.postDelayed({ if (layar == "desibel") tampil("desibel") }, 150)
    }

    // ---------- Suara Kak Gelo: tetap "Suara 6" (tidak bisa diubah) ----------
    /**
     * Suara Kak Gelo dikunci ke suara bahasa Indonesia ke-6 yang terpasang di HP (urut nama), sama dengan
     * "Suara 6" pada pengaturan versi 1.6–1.7. Nada & kecepatan normal. Bila HP tidak punya suara ke-6,
     * dipakai suara bahasa Indonesia bawaan HP.
     */
    private fun pasangSuaraKak() {
        val t = tts ?: return
        t.setPitch(1.0f)
        t.setSpeechRate(1.0f)
        val daftar = try {
            t.voices?.filter { it.locale.language == "in" || it.locale.language == "id" }?.sortedBy { it.name }.orEmpty()
        } catch (_: Exception) { emptyList() }
        daftar.getOrNull(5)?.let { v -> try { t.voice = v } catch (_: Exception) {} }
    }
    // ---------- Modul pembelajaran (Materi, Bab, Kuis) ----------
    private var babAktif = 0
    private var kuisIdx = 0
    private var kuisSkor = 0
    private var kuisPilihan = -1

    private fun babSelesai(id: String) = spL().getBoolean("bab_$id", false)
    private fun skorTerbaik() = spL().getInt("kuis_terbaik", -1)

    private fun layarMateri(): View {
        suhuEt = null; jarakEts.clear()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(80))
        }
        val web = buatAvatar()
        avatarWeb = web
        kol.addView(baris(
            kolom(
                tv("SONALAB", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f },
                tv("Materi", 30f, tipis = true),
                tv("Belajar dulu, lalu buktikan sendiri", 13f, warna = TEKS_REDUP),
            ).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            web.also { it.layoutParams = LinearLayout.LayoutParams(dp(84), dp(104)) },
        ))

        // kartu modul (gradien oranye) + kemajuan
        val selesai = Materi.BAB.count { babSelesai(it.id) }
        val terbaik = skorTerbaik()
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(AKSEN_LEMBUT, AKSEN)).apply { cornerRadius = dp(26).toFloat() }
            setPadding(dp(20), dp(18), dp(20), dp(18))
            addView(tv("MODUL FISIKA · GELOMBANG", 11f, true, 0xCCFFFFFF.toInt()).apply { letterSpacing = 0.1f })
            addView(tv("Gelombang Bunyi dan Cepat Rambatnya", 21f, true).apply { setPadding(0, dp(6), 0, dp(12)) })
            val isi = View(this@MainActivity).apply { background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(TEKS) } }
            val sisa = View(this@MainActivity).apply { background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(0x55FFFFFF) } }
            val fr = selesai.toFloat() / Materi.BAB.size
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(isi, LinearLayout.LayoutParams(0, dp(6), fr.coerceAtLeast(0.001f)))
                addView(sisa, LinearLayout.LayoutParams(0, dp(6), (1 - fr).coerceAtLeast(0.001f)))
            })
            addView(baris(
                tv("$selesai dari ${Materi.BAB.size} bab selesai", 13f, warna = TEKS),
                spasi(berat = 1f),
                tv(if (terbaik >= 0) "Kuis terbaik $terbaik/${Materi.KUIS.size}" else "Kuis belum dicoba", 13f, true),
            ).apply { setPadding(0, dp(10), 0, 0) })
            tag = "sorot:materi_modul"
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10); bottomMargin = dp(14) })

        // tujuan pembelajaran
        val daftarTujuan = kolom().apply { visibility = View.GONE; setPadding(0, dp(8), 0, 0) }
        Materi.TUJUAN.forEach { daftarTujuan.addView(barisPoin(it, 14f)) }
        val chev = ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20)
        kol.addView(kartu(
            baris(kotakIkon(R.drawable.ic_check, AKSEN), spasi(12),
                kolom(tv("Tujuan pembelajaran", 15f, true), tv("${Materi.TUJUAN.size} kemampuan yang akan kamu kuasai", 12.5f, warna = TEKS_REDUP))
                    .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                chev,
            ).apply {
                isClickable = true
                setOnClickListener {
                    val buka = daftarTujuan.visibility != View.VISIBLE
                    daftarTujuan.visibility = if (buka) View.VISIBLE else View.GONE
                    chev.rotation = if (buka) 90f else 0f
                }
            },
            daftarTujuan,
        ))

        // kumpulan rumus
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = kaca()
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(tv("Σ", 22f, true, AKSEN).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(0x14FFFFFF) }
            }, LinearLayout.LayoutParams(dp(44), dp(44)))
            addView(kolom(
                tv("Kumpulan rumus", 15.5f, true),
                tv("${Materi.BAB.sumOf { it.rumus.size }} persamaan dari semua bab", 12.5f, warna = TEKS_REDUP),
            ).apply { setPadding(dp(12), 0, dp(8), 0) }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20))
            isClickable = true
            setOnClickListener { tampil("rumus") }
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // daftar bab: materi SMA, lalu bab praktikum
        var judulBagian = ""
        Materi.BAB.forEachIndexed { i, b ->
            val bagian = if (b.praktikum) "PRAKTIKUM SONALAB" else "MATERI SMA KELAS XI"
            if (bagian != judulBagian) {
                judulBagian = bagian
                kol.addView(tv(bagian, 12f, true, TEKS_REDUP).apply { letterSpacing = 0.1f; setPadding(dp(4), dp(10), 0, dp(8)) })
            }
            val sudah = babSelesai(b.id)
            val nomor = tv(if (sudah) "✓" else "${b.nomor}", 15f, true, if (sudah) BG2 else TEKS).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(if (sudah) HIJAU else 0x1AFFFFFF) }
            }
            kol.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = kaca()
                setPadding(dp(14), dp(14), dp(14), dp(14))
                addView(nomor, LinearLayout.LayoutParams(dp(40), dp(40)))
                addView(kolom(
                    tv(b.judul, 15.5f, true),
                    tv(b.ringkas, 12.5f, warna = TEKS_REDUP),
                    tv("${b.menit} mnt · ${b.rumus.size} rumus · ${b.latihan.size} latihan", 11.5f, warna = AKSEN_LEMBUT).apply { setPadding(0, dp(3), 0, 0) },
                ).apply { setPadding(dp(12), 0, dp(8), 0) }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20))
                isClickable = true
                setOnClickListener { babAktif = i; tampil("bab") }
                if (i == 0) tag = "sorot:materi_bab"
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }

        // alat: pengukur desibel
        kol.addView(tv("ALAT", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.1f; setPadding(dp(4), dp(8), 0, dp(8)) })
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = kaca()
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(kotakIkon(R.drawable.ic_volume, AKSEN))
            addView(kolom(
                tv("Pengukur desibel", 15.5f, true),
                tv("Ukur taraf intensitas bunyi di sekitarmu (dB)", 12.5f, warna = TEKS_REDUP),
            ).apply { setPadding(dp(12), 0, dp(8), 0) }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20))
            isClickable = true
            setOnClickListener { tampil("desibel") }
            tag = "sorot:alat_db"
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // kuis
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply { cornerRadius = dp(24).toFloat(); setColor(0x14FF5A1F); setStroke(dp(1), 0x66FF5A1F) }
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(kotakIkon(R.drawable.ic_help, AKSEN))
            addView(kolom(
                tv("Uji pemahaman", 16f, true),
                tv("${Materi.KUIS.size} soal pilihan ganda dengan pembahasan", 12.5f, warna = TEKS_REDUP),
            ).apply { setPadding(dp(12), 0, dp(8), 0) }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(pil("Mulai", true) { kuisIdx = 0; kuisSkor = 0; kuisPilihan = -1; tampil("kuis") })
            tag = "sorot:materi_kuis"
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6); bottomMargin = dp(12) })

        // versi aplikasi + periksa pembaruan manual
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = kaca(radius = 20)
            setPadding(dp(16), dp(12), dp(12), dp(12))
            addView(kolom(
                tv("SonaLab ${pembaru.versiTerpasang}", 14.5f, true),
                tv("Pembaruan dicek otomatis saat ada internet", 12f, warna = TEKS_REDUP),
            ), LinearLayout.LayoutParams(0, -2, 1f))
            addView(pil("Periksa pembaruan", false) { pembaru.cekManual() })
            tag = "sorot:versi"
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        js("Avatar.gesture('explain','happy',null,3)")
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun barisPoin(teks: String, ukuran: Float = 14.5f) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(4), 0, dp(4))
        addView(View(this@MainActivity).apply {
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(AKSEN) }
        }, LinearLayout.LayoutParams(dp(7), dp(7)).apply { topMargin = dp(8); rightMargin = dp(12) })
        addView(tv(teks, ukuran, warna = 0xFFDADBDF.toInt()).apply { setLineSpacing(0f, 1.25f) }, LinearLayout.LayoutParams(0, -2, 1f))
    }

    private fun blokView(bl: Materi.Blok): View = when (bl) {
        is Materi.Blok.Paragraf -> tv(bl.teks, 15f, warna = 0xFFE4E5E8.toInt()).apply {
            setLineSpacing(0f, 1.35f); setPadding(0, 0, 0, dp(14))
        }
        is Materi.Blok.Poin -> kolom().apply {
            setPadding(0, 0, 0, dp(12))
            bl.isi.forEach { addView(barisPoin(it)) }
        }
        is Materi.Blok.Persamaan -> LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(0x12FF5A1F); setStroke(dp(1), 0x55FF5A1F) }
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(tv(bl.nama.uppercase(), 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.06f })
            // rumus ditata seperti buku (pecahan bertumpuk, akar, indeks); otomatis mengecil bila terlalu lebar
            addView(RumusView(this@MainActivity, bl.rumus, 24f), LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(10); bottomMargin = if (bl.keterangan.isEmpty()) dp(4) else dp(10)
            })
            if (bl.keterangan.isNotEmpty()) {
                addView(View(this@MainActivity).apply { setBackgroundColor(0x26FF5A1F) }, LinearLayout.LayoutParams(-1, dp(1)).apply { bottomMargin = dp(6) })
            }
            bl.keterangan.forEach { (s, a) ->
                addView(baris(
                    RumusView(this@MainActivity, s, 15f, tengah = false).apply { minimumWidth = dp(58) }
                        .also { it.layoutParams = LinearLayout.LayoutParams(-2, -2) },
                    tv(a, 13f, warna = TEKS_REDUP).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                ).apply { setPadding(0, dp(1), 0, dp(1)) })
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        is Materi.Blok.Ilustrasi -> LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca(radius = 20)
            setPadding(dp(8), dp(10), dp(8), dp(12))
            addView(IlustrasiView(this@MainActivity, bl.jenis), LinearLayout.LayoutParams(-1, dp(if (bl.jenis == "tahap") 220 else 180)))
            addView(tv(bl.keterangan, 12.5f, warna = TEKS_REDUP).apply { gravity = Gravity.CENTER; setPadding(dp(8), dp(6), dp(8), 0) })
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        is Materi.Blok.Contoh -> LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca(radius = 20)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(tv("CONTOH SOAL", 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.08f })
            addView(tv(bl.soal, 14.5f).apply { setLineSpacing(0f, 1.3f); setPadding(0, dp(6), 0, dp(10)) })
            val jawab = tv(bl.pembahasan, 14f, warna = 0xFFDADBDF.toInt()).apply {
                setLineSpacing(0f, 1.3f)
                visibility = View.GONE
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(0x1434C759) }
            }
            val t = pil("Lihat pembahasan", false) {}
            t.setOnClickListener {
                val buka = jawab.visibility != View.VISIBLE
                jawab.visibility = if (buka) View.VISIBLE else View.GONE
                t.text = if (buka) "Sembunyikan pembahasan" else "Lihat pembahasan"
                if (buka) js("Avatar.gesture('thumbs','happy','nod',2.5)")
            }
            addView(t, LinearLayout.LayoutParams(-2, -2))
            addView(jawab, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        is Materi.Blok.Info -> LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(0x0FFFFFFF); setStroke(dp(1), 0x26FFFFFF) }
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(baris(ikon(R.drawable.ic_help, AKSEN, 20), spasi(10), tv(bl.judul, 15f, true)))
            addView(tv(bl.teks, 14f, warna = 0xFFDADBDF.toInt()).apply { setLineSpacing(0f, 1.3f); setPadding(0, dp(8), 0, 0) })
            if (bl.aksiLabel != null && bl.aksiKode != null) {
                addView(pil("${bl.aksiLabel}  ›", true) { jalankanAksi(bl.aksiKode) },
                    LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(12) })
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        is Materi.Blok.Tabel -> LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca(radius = 18)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            val berat = when {
                bl.kepala.firstOrNull() == "Kode" -> listOf(0.6f, 2f, 1.4f)
                bl.kepala.size == 3 -> listOf(1f, 1f, 1.4f)
                bl.kepala.size == 2 -> listOf(1f, 1.3f)
                else -> List(bl.kepala.size) { 1f }
            }
            fun barisTabel(sel: List<String>, kepala: Boolean) = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(8), 0, dp(8))
                sel.forEachIndexed { i, s ->
                    addView(tv(s, if (kepala) 12f else 13.5f, kepala, if (kepala) TEKS_REDUP else TEKS).apply {
                        setPadding(dp(4), 0, dp(6), 0); setLineSpacing(0f, 1.15f)
                    }, LinearLayout.LayoutParams(0, -2, berat.getOrElse(i) { 1f }))
                }
            }
            addView(barisTabel(bl.kepala, true))
            bl.baris.forEach { r ->
                addView(View(this@MainActivity).apply { setBackgroundColor(0x14FFFFFF) }, LinearLayout.LayoutParams(-1, dp(1)))
                addView(barisTabel(r, false))
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        is Materi.Blok.Sub -> tv(bl.judul, 18f, true).apply {
            setPadding(0, dp(10), 0, dp(8))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        is Materi.Blok.Latihan -> latihanView(bl)
    }

    /** Latihan pilihan ganda di dalam bab: ketuk jawaban, langsung diwarnai dan dibahas. */
    private fun latihanView(s: Materi.Blok.Latihan): View {
        val k = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(0x0FFFFFFF); setStroke(dp(1), 0x40FF5A1F) }
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        k.addView(tv("LATIHAN SOAL", 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.08f })
        k.addView(tv(s.soal, 15f, true).apply { setLineSpacing(0f, 1.25f); setPadding(0, dp(6), 0, dp(10)) })
        val bahas = tv("", 13.5f, warna = 0xFFDADBDF.toInt()).apply {
            setLineSpacing(0f, 1.3f); visibility = View.GONE; setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val opsiView = ArrayList<TextView>()
        var dipilih = -1
        fun warnai() = opsiView.forEachIndexed { i, t ->
            val (isi, garis) = when {
                dipilih < 0 -> 0x0FFFFFFF to 0x26FFFFFF
                i == s.benar -> 0x3334C759 to HIJAU
                i == dipilih -> 0x33FF5A1F to AKSEN
                else -> 0x08FFFFFF to 0x14FFFFFF
            }
            t.background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(isi); setStroke(dp(1), garis) }
        }
        s.opsi.forEachIndexed { i, o ->
            val t = tv("${'A' + i}.  $o", 14.5f).apply {
                setPadding(dp(14), dp(11), dp(14), dp(11))
                isClickable = true
                setOnClickListener {
                    if (dipilih >= 0) return@setOnClickListener
                    dipilih = i
                    val benar = i == s.benar
                    warnai()
                    bahas.visibility = View.VISIBLE
                    bahas.text = (if (benar) "✓ Benar! " else "✗ Belum tepat, jawabannya ${'A' + s.benar}. ") + s.pembahasan
                    bahas.background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(if (benar) 0x1A34C759 else 0x1AFF5A1F) }
                    js(if (benar) "Avatar.gesture('thumbs','happy','hop',2.5)" else "Avatar.gesture('think','thinking','nod',3)")
                }
            }
            opsiView.add(t)
            k.addView(t, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
        warnai()
        k.addView(bahas, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
        return k
    }

    /** Kumpulan semua rumus dari tiap bab, untuk dihafal/dicontek saat latihan. */
    private fun layarRumus(): View {
        suhuEt = null; jarakEts.clear()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(80))
        }
        kol.addView(baris(pil("‹ Materi", false) { tampil("materi") }, spasi(berat = 1f), tv("RANGKUMAN", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f }))
        kol.addView(tv("Kumpulan rumus", 28f, tipis = true).apply { setPadding(0, dp(10), 0, 0) })
        kol.addView(tv("Semua persamaan gelombang bunyi dalam satu halaman. Ketuk judul bab untuk membaca penjelasannya.", 13.5f, warna = TEKS_REDUP)
            .apply { setPadding(0, dp(2), 0, dp(14)); setLineSpacing(0f, 1.2f) })
        Materi.BAB.forEachIndexed { i, b ->
            if (b.rumus.isEmpty()) return@forEachIndexed
            kol.addView(baris(
                tv("BAB ${b.nomor} · ${b.judul.uppercase()}", 12f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.06f }
                    .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                ikon(R.drawable.ic_chevron_right, AKSEN_LEMBUT, 18),
            ).apply {
                setPadding(dp(4), dp(12), 0, dp(8))
                isClickable = true
                setOnClickListener { babAktif = i; tampil("bab") }
            })
            val k = kartu()
            b.rumus.forEachIndexed { j, r ->
                if (j > 0) k.addView(View(this).apply { setBackgroundColor(0x14FFFFFF) }, LinearLayout.LayoutParams(-1, dp(1)))
                k.addView(kolom(
                    RumusView(this, r.rumus, 20f, tengah = false).also { it.layoutParams = LinearLayout.LayoutParams(-1, -2) },
                    tv(r.nama, 12.5f, warna = TEKS_REDUP),
                ).apply { setPadding(0, dp(8), 0, dp(8)) })
            }
            kol.addView(k)
        }
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun layarBab(): View {
        suhuEt = null; jarakEts.clear()
        val b = Materi.BAB.getOrNull(babAktif) ?: Materi.BAB.first()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(80))
        }
        kol.addView(baris(
            pil("‹ Materi", false) { tampil("materi") },
            spasi(berat = 1f),
            tv("Bab ${b.nomor} dari ${Materi.BAB.size} · ${b.menit} mnt", 12.5f, warna = TEKS_REDUP),
        ))
        val web = buatAvatar()
        avatarWeb = web
        kol.addView(baris(
            kolom(
                tv("BAB ${b.nomor}", 12f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.12f },
                tv(b.judul, 26f, tipis = true).apply { setLineSpacing(0f, 1.05f) },
                tv(b.ringkas, 13.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(4), 0, 0) },
            ).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            web.also { it.layoutParams = LinearLayout.LayoutParams(dp(80), dp(100)) },
        ).apply { setPadding(0, dp(12), 0, dp(6)) })
        val bacaan = b.blok.filterIsInstance<Materi.Blok.Paragraf>().joinToString(" ") { it.teks }
        kol.addView(pil("🔊  Bacakan oleh Kak Gelo", false) {
            siapkanTts()
            js("Avatar.gesture('explain','happy',null,6)")
            ucapkan(bacaan)
        }, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = dp(16) })

        b.blok.forEach { kol.addView(blokView(it)) }

        val berikut = Materi.BAB.getOrNull(babAktif + 1)
        kol.addView(tombol(if (berikut != null) "Selesai, lanjut ke Bab ${berikut.nomor}  ›" else "Selesai, coba kuis  ›", utama = true) {
            spL().edit().putBoolean("bab_${b.id}", true).apply()
            if (berikut != null) { babAktif++; tampil("bab") } else { kuisIdx = 0; kuisSkor = 0; kuisPilihan = -1; tampil("kuis") }
        })
        if (babAktif > 0) {
            kol.addView(tombol("‹  Bab sebelumnya") { babAktif--; tampil("bab") })
        }
        js("Avatar.enter(1);Avatar.gesture('wave','happy',null,2.5)")
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    private fun layarKuis(): View {
        suhuEt = null; jarakEts.clear()
        siapkanTts()
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(80))
        }
        val web = buatAvatar()
        avatarWeb = web
        val total = Materi.KUIS.size
        kol.addView(baris(
            pil("‹ Materi", false) { tampil("materi") },
            spasi(berat = 1f),
            tv("Skor $kuisSkor", 13f, true, AKSEN_LEMBUT),
        ))

        if (kuisIdx >= total) {
            // hasil akhir
            val terbaik = maxOf(skorTerbaik(), kuisSkor)
            spL().edit().putInt("kuis_terbaik", terbaik).apply()
            val bagus = kuisSkor >= total * 0.8
            kol.addView(web, LinearLayout.LayoutParams(dp(150), dp(185)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(10) })
            kol.addView(tv("$kuisSkor / $total", 52f, tipis = true).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, -2))
            kol.addView(tv(
                when {
                    kuisSkor == total -> "Sempurna! Kamu siap praktikum."
                    bagus -> "Bagus sekali! Tinggal sedikit lagi."
                    kuisSkor >= total / 2 -> "Lumayan. Baca lagi bab yang masih membingungkan, lalu coba lagi."
                    else -> "Belum apa-apa, ayo baca materinya dulu lalu coba lagi."
                }, 15f,
            ).apply { gravity = Gravity.CENTER; setPadding(0, dp(6), 0, dp(4)) }, LinearLayout.LayoutParams(-1, -2))
            kol.addView(tv("Skor terbaik: $terbaik / $total", 13f, warna = TEKS_REDUP).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, -2))
            kol.addView(tombol("Mulai praktikum", utama = true) { tampil("siapkan") }.apply { (layoutParams as LinearLayout.LayoutParams).topMargin = dp(22) })
            kol.addView(tombol("Ulangi kuis") { kuisIdx = 0; kuisSkor = 0; kuisPilihan = -1; tampil("kuis") })
            js(if (bagus) "Avatar.gesture('cheer','happy','hop',3.5)" else "Avatar.gesture('shrug','thinking','shake',3)")
            main.postDelayed({ if (layar == "kuis") ucapkan("Skormu $kuisSkor dari $total.") }, 700)
            return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
        }

        val s = Materi.KUIS[kuisIdx]
        // kemajuan
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(14), 0, dp(6))
            for (k in 0 until total) addView(View(this@MainActivity).apply {
                background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(if (k <= kuisIdx) AKSEN else 0x26FFFFFF) }
            }, LinearLayout.LayoutParams(0, dp(5), 1f).apply { rightMargin = dp(3) })
        })
        kol.addView(baris(
            kolom(
                tv("SOAL ${kuisIdx + 1} DARI $total", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.1f },
                tv(s.tanya, 19f, true).apply { setLineSpacing(0f, 1.2f); setPadding(0, dp(6), 0, 0) },
            ).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            web.also { it.layoutParams = LinearLayout.LayoutParams(dp(76), dp(96)) },
        ).apply { setPadding(0, dp(8), 0, dp(14)) })

        val penjelas = tv("", 14f, warna = 0xFFDADBDF.toInt()).apply {
            setLineSpacing(0f, 1.3f); visibility = View.GONE
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        val lanjut = tombol(if (kuisIdx == total - 1) "Lihat hasil  ›" else "Soal berikutnya  ›", utama = true) {
            kuisIdx++; kuisPilihan = -1; tampil("kuis")
        }.apply { visibility = View.GONE }
        val opsiViews = ArrayList<TextView>()
        fun warnai() {
            opsiViews.forEachIndexed { i, t ->
                val (isi, garis) = when {
                    kuisPilihan < 0 -> 0x0FFFFFFF to 0x26FFFFFF
                    i == s.benar -> 0x3334C759 to HIJAU
                    i == kuisPilihan -> 0x33FF5A1F to AKSEN
                    else -> 0x08FFFFFF to 0x14FFFFFF
                }
                t.background = GradientDrawable().apply { cornerRadius = dp(18).toFloat(); setColor(isi); setStroke(dp(1), garis) }
            }
        }
        s.opsi.forEachIndexed { i, o ->
            val t = tv("${'A' + i}.   $o", 15f).apply {
                setPadding(dp(16), dp(15), dp(16), dp(15))
                isClickable = true
                setOnClickListener {
                    if (kuisPilihan >= 0) return@setOnClickListener
                    kuisPilihan = i
                    val benar = i == s.benar
                    if (benar) kuisSkor++
                    warnai()
                    penjelas.visibility = View.VISIBLE
                    penjelas.text = (if (benar) "✓ Benar! " else "✗ Kurang tepat. Jawabannya ${'A' + s.benar}. ") + s.alasan
                    penjelas.background = GradientDrawable().apply {
                        cornerRadius = dp(16).toFloat(); setColor(if (benar) 0x1A34C759 else 0x1AFF5A1F)
                    }
                    lanjut.visibility = View.VISIBLE
                    js(if (benar) "Avatar.gesture('thumbs','happy','hop',2.5)" else "Avatar.gesture('think','thinking','shake',3)")
                    ucapkan(if (benar) "Benar! " + s.alasan else "Kurang tepat. " + s.alasan)
                }
            }
            opsiViews.add(t)
            kol.addView(t, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
        warnai()
        kol.addView(penjelas, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        kol.addView(lanjut)
        js("Avatar.gesture('think','thinking',null,2.5)")
        return ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }
    }

    // ---------- layar Laporan (bimbingan menyusun laporan praktikum) ----------
    private var bagianBuka = "identitas"
    private class KartuLap(val badan: View, val lingkaran: TextView, val status: TextView)
    private val kartuLap = HashMap<String, KartuLap>()
    private var lapProgresTeks: TextView? = null
    private var lapProgresIsi: View? = null
    private var lapProgresSisa: View? = null
    private var pratinjauWeb: WebView? = null
    private var pratinjauMd = false
    private var mdTertunda: String? = null

    private fun spL() = getSharedPreferences("sonalab", Context.MODE_PRIVATE)
    private fun lapIdentitas(): Map<String, String> = Laporan.IDENTITAS.associate { (k, _) -> k to (spL().getString("lapid_$k", "") ?: "") }
    private fun lapIsi(id: String) = spL().getString("lap_$id", "") ?: ""
    private fun lapIsiSemua(): Map<String, String> = Laporan.BAGIAN.associate { it.id to lapIsi(it.id) }

    /** 0 = belum diisi, 1 = perlu dilengkapi, 2 = lengkap. */
    private fun statusLap(id: String, r: Laporan.Ringkasan): Pair<Int, List<String>> {
        val saran = Laporan.periksa(id, lapIsi(id), r, lapIdentitas())
        val kosong = when (id) {
            "identitas" -> lapIdentitas().values.all { it.isBlank() }
            "data", "analisis" -> r.n == 0
            else -> lapIsi(id).isBlank()
        }
        return (if (saran.isEmpty()) 2 else if (kosong) 0 else 1) to saran
    }

    private fun warnaStatus(s: Int) = when (s) { 2 -> HIJAU; 1 -> AKSEN; else -> 0x33FFFFFF }

    private fun segarkanStatusLap(id: String, r: Laporan.Ringkasan) {
        val k = kartuLap[id] ?: return
        val (s, _) = statusLap(id, r)
        (k.lingkaran.background as? GradientDrawable)?.setColor(warnaStatus(s))
        k.status.text = when (s) { 2 -> "Lengkap"; 1 -> "Perlu dilengkapi"; else -> "Belum diisi" }
        k.status.setTextColor(if (s == 1) AKSEN_LEMBUT else TEKS_REDUP)
        val lengkap = Laporan.BAGIAN.count { statusLap(it.id, r).first == 2 }
        lapProgresTeks?.text = "$lengkap dari ${Laporan.BAGIAN.size} bagian lengkap"
        val f = lengkap.toFloat() / Laporan.BAGIAN.size
        (lapProgresIsi?.layoutParams as? LinearLayout.LayoutParams)?.weight = f.coerceAtLeast(0.001f)
        (lapProgresSisa?.layoutParams as? LinearLayout.LayoutParams)?.weight = (1f - f).coerceAtLeast(0.001f)
        lapProgresIsi?.requestLayout()
    }

    private fun simpanSaatKetik(et: EditText, kunci: String, sesudah: () -> Unit = {}) {
        et.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(e: Editable?) { spL().edit().putString(kunci, e?.toString() ?: "").apply(); sesudah() }
        })
    }

    private fun masukanTeks(nilai: String, hint: String, baris: Int) = masukan(nilai, hint).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        isSingleLine = false
        minLines = baris
        gravity = Gravity.TOP or Gravity.START
        textSize = 14.5f
        setLineSpacing(0f, 1.15f)
    }

    private fun layarLaporan(): View {
        suhuEt = null; jarakEts.clear()
        kartuLap.clear()
        val r = Laporan.ringkas(data, suhu)
        // tanggal praktikum otomatis bila belum diisi
        if (spL().getString("lapid_tanggal", "").isNullOrBlank()) {
            spL().edit().putString("lapid_tanggal", java.text.SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(java.util.Date())).apply()
        }
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(76))
        }
        val gulir = ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(kol) }

        // kepala: judul + Kak Gelo kecil
        val web = buatAvatar()
        avatarWeb = web
        kol.addView(baris(
            kolom(
                tv("SONALAB", 12f, true, TEKS_REDUP).apply { letterSpacing = 0.12f },
                tv("Laporan", 30f, tipis = true),
                tv("Disusun bersama Kak Gelo", 13f, warna = TEKS_REDUP),
            ).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
            web.also { it.layoutParams = LinearLayout.LayoutParams(dp(84), dp(104)) },
        ))

        // kemajuan
        val isiP = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(AKSEN) } }
        val sisaP = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(0x22FFFFFF) } }
        lapProgresIsi = isiP; lapProgresSisa = sisaP
        val teksP = tv("", 15f, true)
        lapProgresTeks = teksP
        kol.addView(kartu(
            teksP,
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(10), 0, dp(8))
                addView(isiP, LinearLayout.LayoutParams(0, dp(6), 0.001f))
                addView(sisaP, LinearLayout.LayoutParams(0, dp(6), 1f))
            },
            tv("Isi bagian demi bagian. Ketuk Periksa, Kak Gelo akan memberi saran. Semua tersimpan otomatis di HP ini.", 12.5f, warna = TEKS_REDUP),
        ).apply { tag = "sorot:lap_progres"; (layoutParams as LinearLayout.LayoutParams).topMargin = dp(8) })

        val kartuView = HashMap<String, View>()
        Laporan.BAGIAN.forEachIndexed { i, b ->
            val buka = b.id == bagianBuka
            val lingkaran = tv("${i + 1}", 13f, true).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0x33FFFFFF) }
            }
            val statusTv = tv("", 12f, warna = TEKS_REDUP)
            val chevron = ikon(R.drawable.ic_chevron_right, TEKS_REDUP, 20).apply { rotation = if (buka) 90f else 0f }
            val badan = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(12), 0, 0)
                visibility = if (buka) View.VISIBLE else View.GONE
            }
            val kepala = baris(
                lingkaran.also { it.layoutParams = LinearLayout.LayoutParams(dp(30), dp(30)) }, spasi(12),
                kolom(tv(b.judul, 15.5f, true), statusTv).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                chevron,
            )
            val kartuB = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = kaca()
                setPadding(dp(16), dp(14), dp(16), dp(14))
                addView(kepala)
                addView(badan)
                if (i == 0) tag = "sorot:lap_bagian"
            }
            kartuView[b.id] = kartuB
            kartuLap[b.id] = KartuLap(badan, lingkaran, statusTv)
            kol.addView(kartuB, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

            // --- isi kartu ---
            badan.addView(baris(
                ikon(R.drawable.ic_chat, AKSEN, 18).also { (it.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.TOP },
                spasi(10),
                tv(b.panduan, 13.5f, warna = 0xFFC9CACF.toInt()).apply { setLineSpacing(0f, 1.15f) }
                    .also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                tengah = false,
            ).apply { setPadding(0, 0, 0, dp(10)) })

            val umpan = tv("", 13f, warna = AKSEN_LEMBUT).apply { setLineSpacing(0f, 1.15f); visibility = View.GONE }
            var editor: EditText? = null
            if (b.id == "identitas") {
                Laporan.IDENTITAS.forEach { (k, label) ->
                    badan.addView(tv(label, 12f, warna = TEKS_REDUP).apply { setPadding(0, dp(6), 0, dp(4)) })
                    val et = masukan(spL().getString("lapid_$k", "") ?: "", label).apply {
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
                        textSize = 14.5f
                    }
                    simpanSaatKetik(et, "lapid_$k") { segarkanStatusLap("identitas", r) }
                    badan.addView(et, LinearLayout.LayoutParams(-1, -2))
                }
            } else {
                val otomatis = b.id == "data" || b.id == "analisis"
                val awal = lapIsi(b.id).ifEmpty { if (otomatis && r.n > 0) Laporan.isiOtomatis(b.id, r) else "" }
                val hint = if (b.id == "judul") Laporan.JUDUL_BAWAAN else "Tulis di sini..."
                val et = masukanTeks(awal, hint, if (otomatis || b.id == "teori" || b.id == "pembahasan") 6 else 3)
                if (otomatis) et.typeface = Typeface.MONOSPACE
                simpanSaatKetik(et, "lap_${b.id}") { segarkanStatusLap(b.id, r) }
                badan.addView(et, LinearLayout.LayoutParams(-1, -2))
                editor = et
            }
            badan.addView(umpan, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

            fun periksaIni(bicara: Boolean) {
                segarkanStatusLap(b.id, r)
                val (s, saran) = statusLap(b.id, r)
                umpan.visibility = View.VISIBLE
                if (s == 2) {
                    umpan.setTextColor(HIJAU)
                    umpan.text = "✓ Bagian ini sudah lengkap."
                    js("Avatar.gesture('thumbs','happy','hop',2.5)")
                    if (bicara) ucapkan("Bagus! Bagian ${b.judul} sudah lengkap.")
                } else {
                    umpan.setTextColor(AKSEN_LEMBUT)
                    umpan.text = saran.joinToString("\n") { "• $it" }
                    js("Avatar.gesture('think','thinking','nod',3)")
                    if (bicara) ucapkan(saran.first())
                }
            }

            val tombolBaris = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(10), 0, 0) }
            b.tombolIsi?.let { label ->
                tombolBaris.addView(pil(label, false) {
                    val et = editor ?: return@pil
                    val baru = Laporan.isiOtomatis(b.id, r)
                    fun pasang() {
                        et.setText(baru)
                        js("Avatar.gesture('pointUp','happy',null,2.5)")
                        if (baru.contains("...") || baru.contains("[")) {
                            ucapkan("Ini kerangkanya. Ganti bagian titik-titik dan pilihan dalam kurung dengan kalimatmu sendiri.")
                        }
                    }
                    if (et.text.isNotBlank() && et.text.toString() != baru) {
                        Gaya.dialog(this, "Ganti isi bagian ini?", "Tulisanmu di bagian ${b.judul} akan diganti.", listOf(
                            Gaya.Tombol("Ganti", Gaya.Jenis.UTAMA) { pasang() },
                            Gaya.Tombol("Batal", Gaya.Jenis.TEKS),
                        ), label = "LAPORAN").show()
                    } else pasang()
                }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
            }
            tombolBaris.addView(pil("Periksa", false) { periksaIni(true) })
            badan.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(tombolBaris) })

            val berikut = Laporan.BAGIAN.getOrNull(i + 1)
            badan.addView(tombol(if (berikut == null) "Selesai, lihat pratinjau" else "Simpan & lanjut  ›", utama = true) {
                periksaIni(false)
                if (berikut == null) { tampil("pratinjau"); return@tombol }
                badan.visibility = View.GONE
                chevron.rotation = 0f
                bukaBagian(berikut.id, kartuView, gulir)
            })

            kepala.isClickable = true
            kepala.setOnClickListener {
                if (badan.visibility == View.VISIBLE) {
                    badan.visibility = View.GONE; chevron.rotation = 0f
                } else {
                    kartuLap[bagianBuka]?.badan?.visibility = View.GONE
                    (kartuView[bagianBuka] as? LinearLayout)?.let { kv ->
                        ((kv.getChildAt(0) as? LinearLayout)?.let { it.getChildAt(it.childCount - 1) })?.rotation = 0f
                    }
                    bukaBagian(b.id, kartuView, gulir)
                }
            }
            segarkanStatusLap(b.id, r)
        }

        kol.addView(tombol("Pratinjau & salin laporan", utama = true) { tampil("pratinjau") }.apply {
            tag = "sorot:lap_pratinjau"
            (layoutParams as LinearLayout.LayoutParams).topMargin = dp(6)
        })

        // premium (tahap berikutnya)
        kol.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat(); setColor(0x14FF5A1F); setStroke(dp(1), 0x66FF5A1F)
            }
            setPadding(dp(18), dp(16), dp(18), dp(16))
            addView(baris(
                tv("PREMIUM", 11f, true, AKSEN_LEMBUT).apply { letterSpacing = 0.1f }, spasi(berat = 1f),
                tv("Rp5.000 / laporan", 12.5f, true),
            ))
            addView(tv("Ekspor Word dengan AI", 17f, true).apply { setPadding(0, dp(6), 0, dp(4)) })
            addView(tv("AI merapikan bahasa laporanmu dari data dan tulisanmu sendiri, lalu menyusunnya jadi file Word (.docx) siap kumpul.",
                13f, warna = TEKS_REDUP).apply { setLineSpacing(0f, 1.15f) })
            addView(tombol("Segera hadir") {
                Gaya.dialog(this@MainActivity, "Ekspor Word dengan AI",
                    "Fitur ini sedang disiapkan: pembayaran QRIS otomatis dan server AI yang aman. " +
                        "Sementara itu, laporan lengkap tetap bisa disalin gratis lewat tombol Pratinjau & salin laporan.",
                    listOf(Gaya.Tombol("Oke", Gaya.Jenis.UTAMA)), label = "PREMIUM").show()
            })
            tag = "sorot:lap_premium"
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14); bottomMargin = dp(16) })

        js("Avatar.setExpression('happy');Avatar.setPose('wave',2)")
        if (gulirKeBagian) {
            gulirKeBagian = false
            gulir.post { kartuView[bagianBuka]?.let { gulir.smoothScrollTo(0, it.top - dp(8)) } }
        }
        return gulir
    }

    private var gulirKeBagian = false

    private fun bukaBagian(id: String, kartuView: Map<String, View>, gulir: ScrollView) {
        bagianBuka = id
        val k = kartuLap[id] ?: return
        k.badan.visibility = View.VISIBLE
        (kartuView[id] as? LinearLayout)?.let { kv ->
            ((kv.getChildAt(0) as? LinearLayout)?.let { it.getChildAt(it.childCount - 1) })?.rotation = 90f
        }
        gulir.post { kartuView[id]?.let { gulir.smoothScrollTo(0, it.top - dp(8)) } }
        val b = Laporan.bagian(id)
        js("Avatar.gesture('explain','happy',null,3)")
        if (turIdx < 0) ucapkan(b.ucap)
    }

    private fun mdLaporan() = Laporan.susun(lapIdentitas(), lapIsiSemua(), Laporan.ringkas(data, suhu))

    private fun layarPratinjau(): View {
        suhuEt = null; jarakEts.clear()
        val r = Laporan.ringkas(data, suhu)
        val md = mdLaporan()
        val html = Laporan.halamanHtml(md)
        val kol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(6))
        }
        kol.addView(baris(
            pil("‹ Laporan", false) { tampil("laporan") },
            spasi(berat = 1f),
            pil("Word", !pratinjauMd) { pratinjauMd = false; tampil("pratinjau") },
            spasi(6),
            pil("Markdown", pratinjauMd) { pratinjauMd = true; tampil("pratinjau") },
        ))
        val kurang = Laporan.BAGIAN.filter { statusLap(it.id, r).first != 2 }
        if (kurang.isNotEmpty()) {
            kol.addView(tv("Belum lengkap: " + kurang.joinToString(", ") { it.judul }, 12.5f, warna = AKSEN_LEMBUT).apply {
                setPadding(dp(4), dp(10), dp(4), 0)
                isClickable = true
                setOnClickListener { bagianBuka = kurang.first().id; gulirKeBagian = true; tampil("laporan") }
            })
        }
        val isi: View = if (pratinjauMd) {
            ScrollView(this).apply {
                background = kaca(radius = 18)
                addView(tv(md, 12.5f).apply {
                    typeface = Typeface.MONOSPACE
                    setTextIsSelectable(true)
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                })
            }
        } else {
            WebView(this).apply {
                setBackgroundColor(0xFF2A2B30.toInt())
                settings.javaScriptEnabled = false
                loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                pratinjauWeb = this
            }
        }
        kol.addView(isi, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(10) })
        kol.addView(tombol("Salin laporan", utama = true) {
            val cb = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            // HTML untuk Word / Google Docs (judul & tabel terformat), Markdown untuk aplikasi teks biasa
            cb.setPrimaryClip(android.content.ClipData.newHtmlText("Laporan SonaLab", md, Laporan.keHtml(md)))
            Toast.makeText(this, "Tersalin. Tempel (paste) di Word atau Google Docs.", Toast.LENGTH_LONG).show()
        })
        kol.addView(baris(
            tombol("Bagikan") {
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Laporan Praktikum SonaLab")
                    putExtra(Intent.EXTRA_TEXT, md)
                }, "Bagikan laporan"))
            }.apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { topMargin = dp(8) } },
            spasi(10),
            tombol("Simpan .md") {
                mdTertunda = md
                @Suppress("DEPRECATION")
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "text/markdown"
                    putExtra(Intent.EXTRA_TITLE, "Laporan-SonaLab.md")
                }, 21)
            }.apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { topMargin = dp(8) } },
        ).apply { setPadding(0, 0, 0, dp(6)) })
        return kol
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, hasil: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, hasil)
        if (requestCode != 21) return
        val md = mdTertunda ?: return
        mdTertunda = null
        val uri = hasil?.data ?: return
        if (resultCode != RESULT_OK) return
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(md.toByteArray(Charsets.UTF_8)) }
            Toast.makeText(this, "Laporan tersimpan.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // ---------- layar Hasil ----------
    private fun chip(teks: String, peringatan: Boolean = false) = tv(teks, 13f, true, if (peringatan) AKSEN_LEMBUT else TEKS).apply {
        setPadding(dp(14), dp(9), dp(14), dp(9))
        background = kaca(radius = 18)
    }

    private fun layarHasil(): View {
        suhuEt = null; jarakEts.clear()
        val reg = Ranging.regresi(data.map { it[0] }, data.map { it[1] })
        val vt = Ranging.vTeori(suhu)

        // kartu utama: angka besar
        val utama = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = kaca()
            setPadding(dp(20), dp(18), dp(20), dp(20))
            addView(tv("KECEPATAN BUNYI", 11.5f, true, TEKS_REDUP).apply { letterSpacing = 0.1f })
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
            tag = "sorot:v"
        }
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        if (reg != null && reg.b > 0) {
            val (v, dv) = Ranging.vDariGradien(reg.b, reg.db)
            val selisih = abs(v - vt) / vt * 100
            // dt = (2D - offset)/v  ->  offset = -intersep x v  (jarak speaker-mic kedua HP, wajar 0-40 cm)
            val offsetCm = -reg.a / 1000.0 * v * 100
            utama.addView(baris(
                tv("%.1f".format(v), 52f, tipis = true),
                tv("  m/s", 18f, warna = TEKS_REDUP, tipis = true),
            ).apply { gravity = Gravity.BOTTOM })
            utama.addView(tv("\u00B1 %.1f m/s  \u00B7  teori %.1f m/s (%.1f \u00B0C)".format(dv, vt, suhu), 13.5f, warna = TEKS_REDUP))
            utama.addView(tv("gradien %.3f ms/m \u00B7 %d titik".format(reg.b, reg.n), 12.5f, warna = TEKS_REDUP).apply {
                setPadding(0, dp(4), 0, 0)
            })
            if (data.size > 2) chips.addView(chip("R\u00B2 %.4f".format(reg.r2), reg.r2 < 0.99))
            chips.addView(chip("Selisih %.1f %%".format(selisih), selisih > 3), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
            val aneh = offsetCm < -10 || offsetCm > 60
            chips.addView(chip("Koreksi %.0f cm".format(offsetCm), aneh), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
            if (aneh) utama.addView(tv("Koreksi geometri tidak wajar: periksa cara mengukur jarak (dari speaker/mic) atau hapus titik yang menyimpang.",
                12.5f, warna = AKSEN_LEMBUT).apply { setPadding(0, dp(10), 0, 0) })
        } else {
            utama.addView(tv("\u2014", 52f, tipis = true))
            utama.addView(tv("Perlu minimal 2 jarak berbeda untuk menghitung v.", 13.5f, warna = TEKS_REDUP))
        }

        // daftar data (ketuk untuk ubah jarak / hapus; titik yang menyimpang ditandai)
        val curiga = DataPraktikum.menyimpang(data)
        val daftar = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        terhapus?.let { (_, p) ->
            daftar.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(0x14FFFFFF) }
                setPadding(dp(12), dp(8), dp(8), dp(8))
                addView(tv("Titik %.3f m dihapus.".format(p[0]), 13.5f), LinearLayout.LayoutParams(0, -2, 1f))
                addView(pil("Batalkan", true) { batalHapus() })
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
        if (data.isEmpty()) {
            daftar.addView(tv("Belum ada data. Ukur di beberapa jarak (mis. 1 m sampai 5 m).", 14f, warna = TEKS_REDUP))
        } else {
            daftar.addView(tv("Ketuk titik untuk memperbaiki jarak atau menghapusnya.", 12f, warna = TEKS_REDUP).apply { setPadding(0, 0, 0, dp(4)) })
        }
        data.forEachIndexed { i, p ->
            // v per titik setelah membuang koreksi geometri (intersep) dari dt
            val dtKor = if (reg != null) p[1] - reg.a else p[1]
            val v = if (dtKor > 0) 2 * p[0] / (dtKor / 1000.0) else Double.NaN
            val aneh = i in curiga
            daftar.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, dp(8))
                addView(tv("${i + 1}", 13f, true, if (aneh) BG2 else TEKS).apply {
                    gravity = Gravity.CENTER
                    background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(if (aneh) AKSEN_LEMBUT else 0x14FFFFFF) }
                }, LinearLayout.LayoutParams(dp(32), dp(32)))
                addView(kolom(
                    tv("%.3f m  \u00B7  %.3f ms".format(p[0], p[1]), 15f),
                    tv("v terkoreksi %.1f m/s".format(v) + (Titik.suhu(p)?.let { "  \u00B7  %.1f \u00B0C".format(it) } ?: ""), 12.5f, warna = TEKS_REDUP),
                    tv("HP ${Titik.hp(p)} \u00B7 ${Titik.bunyi(p).label}", 11.5f, warna = TEKS_REDUP),
                    if (aneh) tv("Menyimpang dari garis. Cek jarak atau ukur ulang titik ini.", 12f, warna = AKSEN_LEMBUT) else spasi(0),
                ).apply { setPadding(dp(12), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(ImageView(this@MainActivity).apply {
                    setImageResource(R.drawable.ic_trash); setColorFilter(TEKS_REDUP)
                    contentDescription = "Hapus titik ${i + 1}"
                    setPadding(dp(10), dp(10), dp(10), dp(10))
                    isClickable = true
                    setOnClickListener { hapusTitik(i) }
                }, LinearLayout.LayoutParams(dp(42), dp(42)))
                isClickable = true
                setOnClickListener { ubahTitik(i) }
            })
        }

        val kartuData = kartu(
            baris(tv("Semua titik", 16f, true), spasi(berat = 1f), tv("${data.size} titik", 13f, warna = TEKS_REDUP)),
            spasi(tinggi = 6), daftar,
        )
        val aksiBawah = kolom(
            tombol("Periksa hasil saya", utama = true) { bantuanCepat("status") },
            baris(
                tombol("Bagikan CSV") { bagikan() }.apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { topMargin = dp(10) } },
                spasi(10),
                tombol("Kosongkan") {
                    if (data.isEmpty()) return@tombol
                    Gaya.dialog(this, "Kosongkan semua data?", "${data.size} titik pengukuran akan dihapus dari HP ini. Bagikan CSV dulu bila ingin menyimpannya.",
                        listOf(
                            Gaya.Tombol("Hapus semua", Gaya.Jenis.UTAMA) { data.clear(); terhapus = null; simpanData(); tampil("hasil") },
                            Gaya.Tombol("Bagikan CSV dulu", Gaya.Jenis.BIASA) { bagikan() },
                            Gaya.Tombol("Batal", Gaya.Jenis.TEKS),
                        ), label = "DATA").show()
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { topMargin = dp(10) }
                },
            ),
        ).apply { setPadding(0, 0, 0, dp(14)) }

        return halaman(
            "Hasil", utama,
            HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(chips) }
                .also { it.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) } },
            GrafikView(this, data).apply { tag = "sorot:grafik" }, kartuPerJarak(reg?.a), kartuPerbandingan(), kartuData, aksiBawah,
        )
    }

    /** Tabel ringkasan per jarak: banyak ulangan, \u0394t rata-rata \u00B1 simpangan baku, v terkoreksi. */
    private fun kartuPerJarak(intersep: Double?): View {
        if (data.isEmpty()) return spasi(tinggi = 0)
        val grup = DataPraktikum.perJarak(data, intersep)
        val k = kartu(baris(tv("Ringkasan per jarak", 16f, true), spasi(berat = 1f), tv("${grup.size} jarak", 13f, warna = TEKS_REDUP)))
        k.tag = "sorot:per_jarak"
        fun barisTabel(a: String, b: String, c: String, d: String, kepala: Boolean) = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(7), 0, dp(7))
            listOf(a to 1.0f, b to 0.55f, c to 1.7f, d to 1.1f).forEach { (s, w) ->
                addView(tv(s, if (kepala) 11.5f else 13.5f, kepala, if (kepala) TEKS_REDUP else TEKS).apply {
                    typeface = if (kepala) FONT_TEBAL else Typeface.MONOSPACE
                }, LinearLayout.LayoutParams(0, -2, w))
            }
        }
        k.addView(barisTabel("Jarak", "n", "\u0394t rata-rata (ms)", "v (m/s)", true))
        grup.forEach { g ->
            k.addView(View(this).apply { setBackgroundColor(0x14FFFFFF) }, LinearLayout.LayoutParams(-1, dp(1)))
            k.addView(barisTabel(
                "%.2f m".format(g.jarak), "${g.n}",
                if (g.n > 1) "%.3f \u00B1 %.3f".format(g.dtRata, g.dtSd) else "%.3f".format(g.dtRata),
                g.vKoreksi?.let { "%.1f".format(it) } ?: "-", false,
            ))
        }
        val sdBesar = grup.filter { it.n > 1 && it.dtSd > 0.1 }
        k.addView(tv(when {
            grup.all { it.n == 1 } -> "Ambil 3 ulangan di tiap jarak agar ketelitian (\u00B1) bisa dihitung."
            sdBesar.isNotEmpty() -> "Ulangan di ${sdBesar.joinToString(", ") { "%.1f m".format(it.jarak) }} masih berbeda-beda (\u00B1 > 0,1 ms). Pastikan HP tidak bergeser dan ruangan hening."
            else -> "Ulangan konsisten (\u00B1 kecil): pengambilan data sudah rapi."
        }, 12.5f, warna = if (sdBesar.isNotEmpty()) AKSEN_LEMBUT else TEKS_REDUP).apply { setPadding(0, dp(8), 0, 0); setLineSpacing(0f, 1.2f) })
        return k
    }

    // ---------- ubah / hapus titik dengan pembatalan ----------
    private var terhapus: Pair<Int, DoubleArray>? = null

    private fun hapusTitik(i: Int) {
        if (i !in data.indices) return
        terhapus = i to data.removeAt(i)
        simpanData(); tampil("hasil")
    }

    private fun batalHapus() {
        terhapus?.let { (i, p) -> data.add(i.coerceIn(0, data.size), p) }
        terhapus = null
        simpanData(); tampil("hasil")
    }

    private fun ubahTitik(i: Int) {
        val p = data.getOrNull(i) ?: return
        val et = masukan(AlurPraktikum.tulisJarak(p[0]), "jarak (m)").apply { textSize = 18f }
        Gaya.dialog(this, "Titik ${i + 1}",
            "\u0394t = %.3f ms \u00B7 HP %d \u00B7 %s\n\nSalah ketik jarak? Perbaiki di bawah. Waktu tempuh (\u0394t) hasil ukur tidak bisa diubah.".format(p[1], Titik.hp(p), Titik.bunyi(p).label),
            listOf(
                Gaya.Tombol("Simpan jarak", Gaya.Jenis.UTAMA) {
                    val d = AlurPraktikum.bacaJarak(et.text.toString())
                    if (d == null) Toast.makeText(this, "Jarak tidak valid.", Toast.LENGTH_SHORT).show()
                    else { p[0] = d; simpanData(); tampil("hasil") }
                },
                Gaya.Tombol("Hapus titik ini", Gaya.Jenis.BIASA) { hapusTitik(i) },
                Gaya.Tombol("Batal", Gaya.Jenis.TEKS),
            ), label = "DATA", isi = kolom(tv("Jarak (m)", 12f, warna = TEKS_REDUP), et)).show()
    }

    /** v per variasi (frekuensi, kenyaringan, durasi, HP). Kosong bila semua data memakai bunyi yang sama. */
    private fun kartuPerbandingan(): View {
        val jenis = Variasi.yangBervariasi(data)
        if (jenis.isEmpty()) return spasi(tinggi = 0)
        val k = kartu(tv("Perbandingan variasi", 16f, true))
        k.tag = "sorot:perbandingan"
        jenis.forEach { j ->
            k.addView(tv(j.judul.uppercase(), 11.5f, true, TEKS_REDUP).apply { letterSpacing = 0.08f; setPadding(0, dp(12), 0, dp(4)) })
            Variasi.kelompok(data, j).forEach { g ->
                k.addView(baris(
                    tv(g.label, 14f).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) },
                    tv(if (g.v != null) "%.1f ± %.1f m/s".format(g.v, g.dv) else "perlu ≥ 2 jarak", 14f, g.v != null,
                        if (g.v != null) TEKS else TEKS_REDUP),
                    tv("  ${g.n} titik", 12f, warna = TEKS_REDUP),
                ).apply { setPadding(0, dp(4), 0, dp(4)) })
            }
        }
        k.addView(tv("Bila nilai v tiap kelompok sama dalam batas ralat (±), kecepatan bunyi tidak bergantung pada variasi itu.",
            12.5f, warna = TEKS_REDUP).apply { setPadding(0, dp(10), 0, 0); setLineSpacing(0f, 1.15f) })
        return k
    }

    private fun bagikan() {
        val sb = StringBuilder("jarak_m;dt_ms;f0_hz;f1_hz;kenyaringan_persen;durasi_ms;hp;suhu_c\n")
        data.forEach {
            val b = Titik.bunyi(it)
            sb.append(String.format(Locale.US, "%.3f;%.3f;%.0f;%.0f;%d;%.0f;%d;%s\n", it[0], it[1], b.f0, b.f1, b.persen, b.durMs, Titik.hp(it),
                Titik.suhu(it)?.let { s -> String.format(Locale.US, "%.1f", s) } ?: ""))
        }
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Data SonaLab")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        startActivity(Intent.createChooser(i, "Bagikan data"))
    }
}
