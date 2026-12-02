package id.sonalab

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Token warna & dialog bertema SonaLab (gelap + aksen oranye), pengganti AlertDialog bawaan
 * yang warnanya ikut tema sistem (putih/biru) dan tidak serasi dengan aplikasi.
 */
object Gaya {
    const val AKSEN = 0xFFFF5A1F.toInt()
    const val AKSEN_LEMBUT = 0xFFFF875B.toInt()
    const val BG2 = 0xFF111216.toInt()
    const val PERMUKAAN = 0xFF1B1D22.toInt()
    const val TEKS = 0xFFF5F5F5.toInt()
    const val TEKS_REDUP = 0xFF85868C.toInt()
    const val TEKS_ISI = 0xFFC9CACF.toInt()
    const val HIJAU = 0xFF34C759.toInt()

    // lazy: dibuat saat dialog pertama tampil (tes JVM bisa memakai polos() tanpa Typeface Android)
    private val TEBAL: Typeface by lazy { Typeface.create("sans-serif-medium", Typeface.NORMAL) }
    private val BIASA: Typeface by lazy { Typeface.create("sans-serif", Typeface.NORMAL) }

    /** jenis: UTAMA (pil oranye), BIASA (pil kaca), TEKS (tanpa latar). */
    enum class Jenis { UTAMA, BIASA, TEKS }

    /** tutup = false: dialog tetap terbuka setelah tombol diketuk (mis. "Coba suara"). */
    class Tombol(val label: String, val jenis: Jenis = Jenis.BIASA, val tutup: Boolean = true, val aksi: () -> Unit = {})

    private fun dp(ctx: Context, v: Int) = (v * ctx.resources.displayMetrics.density).toInt()

    private fun tombolView(ctx: Context, t: Tombol, tutup: () -> Unit) = TextView(ctx).apply {
        text = t.label
        textSize = 15f
        typeface = TEBAL
        gravity = Gravity.CENTER
        setTextColor(if (t.jenis == Jenis.TEKS) TEKS_REDUP else TEKS)
        setPadding(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13))
        background = when (t.jenis) {
            Jenis.UTAMA -> GradientDrawable().apply { cornerRadius = dp(ctx, 22).toFloat(); setColor(AKSEN) }
            Jenis.BIASA -> GradientDrawable().apply { cornerRadius = dp(ctx, 22).toFloat(); setColor(0x12FFFFFF); setStroke(dp(ctx, 1), 0x26FFFFFF) }
            Jenis.TEKS -> null
        }
        isClickable = true
        setOnClickListener { if (t.tutup) tutup(); t.aksi() }
    }

    /**
     * Dialog bertema. label = teks kecil oranye di atas judul (mis. "PEMBARUAN").
     * isi = view tambahan di bawah pesan (mis. bilah progres).
     */
    fun dialog(
        ctx: Context, judul: String, pesan: CharSequence?, tombol: List<Tombol>,
        label: String? = null, isi: View? = null, bisaBatal: Boolean = true,
    ): Dialog {
        val d = Dialog(ctx)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val kartu = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(ctx, 28).toFloat(); setColor(PERMUKAAN); setStroke(dp(ctx, 1), 0x26FFFFFF)
            }
            setPadding(dp(ctx, 22), dp(ctx, 22), dp(ctx, 22), dp(ctx, 18))
        }
        if (label != null) kartu.addView(TextView(ctx).apply {
            text = label; textSize = 11.5f; typeface = TEBAL; letterSpacing = 0.1f; setTextColor(AKSEN_LEMBUT)
            setPadding(0, 0, 0, dp(ctx, 6))
        })
        kartu.addView(TextView(ctx).apply {
            text = judul; textSize = 20f; typeface = TEBAL; setTextColor(TEKS); setLineSpacing(0f, 1.1f)
        })
        if (!pesan.isNullOrBlank()) kartu.addView(TextView(ctx).apply {
            text = pesan; textSize = 14.5f; typeface = BIASA; setTextColor(TEKS_ISI); setLineSpacing(0f, 1.3f)
            maxLines = 14
            isVerticalScrollBarEnabled = true
            movementMethod = ScrollingMovementMethod()
            setPadding(0, dp(ctx, 10), 0, 0)
        })
        if (isi != null) kartu.addView(isi, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(ctx, 14) })
        if (tombol.isNotEmpty()) {
            val kol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(ctx, 18), 0, 0) }
            // urutan tampil: utama di atas, lalu biasa, lalu teks
            tombol.sortedBy { it.jenis.ordinal }.forEachIndexed { i, t ->
                kol.addView(tombolView(ctx, t) { d.dismiss() }, LinearLayout.LayoutParams(-1, -2).apply { if (i > 0) topMargin = dp(ctx, 8) })
            }
            kartu.addView(kol)
        }
        d.setContentView(kartu)
        d.setCancelable(bisaBatal)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lebar = (ctx.resources.displayMetrics.widthPixels * 0.88).toInt().coerceAtMost(dp(ctx, 420))
            setLayout(lebar, android.view.ViewGroup.LayoutParams.WRAP_CONTENT)
            setDimAmount(0.7f)
        }
        return d
    }

    /** Bilah progres sederhana sewarna aplikasi. */
    class Progres(ctx: Context) {
        private val isi = View(ctx).apply { background = GradientDrawable().apply { cornerRadius = dp(ctx, 3).toFloat(); setColor(AKSEN) } }
        private val sisa = View(ctx).apply { background = GradientDrawable().apply { cornerRadius = dp(ctx, 3).toFloat(); setColor(0x22FFFFFF) } }
        private val teks = TextView(ctx).apply { textSize = 13f; typeface = BIASA; setTextColor(TEKS_REDUP); setPadding(0, dp(ctx, 8), 0, 0) }
        val view: View = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(isi, LinearLayout.LayoutParams(0, dp(ctx, 6), 0.001f))
                addView(sisa, LinearLayout.LayoutParams(0, dp(ctx, 6), 1f))
            })
            addView(teks)
        }

        fun set(f: Float, keterangan: String) {
            (isi.layoutParams as LinearLayout.LayoutParams).weight = f.coerceIn(0.001f, 1f)
            (sisa.layoutParams as LinearLayout.LayoutParams).weight = (1f - f).coerceIn(0.001f, 1f)
            isi.requestLayout(); sisa.requestLayout()
            teks.text = keterangan
        }
    }

    /** Catatan rilis GitHub (Markdown) -> teks polos rapi untuk dialog. */
    fun polos(md: String): String = md.lines().joinToString("\n") { b ->
        b.replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            .replace(Regex("`(.+?)`"), "$1")
            .replace(Regex("^\\s*#+\\s*"), "")
            .replace(Regex("^(\\s*)[-*]\\s+"), "$1• ")
    }.replace(Regex("\n{3,}"), "\n\n").trim()
}
