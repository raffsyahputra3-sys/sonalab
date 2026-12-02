package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import kotlin.math.PI
import kotlin.math.sin

/**
 * Ilustrasi materi (Canvas, tanpa gambar):
 *  - "gelombang": partikel udara bergetar maju-mundur membentuk rapatan & regangan yang merambat ke kanan
 *  - "tahap"    : diagram waktu dua HP, tahap 1 A->B dan tahap 2 B->A (garis miring = rambatan bunyi)
 */
class IlustrasiView(ctx: Context, private val jenis: String) : View(ctx) {
    private val d = ctx.resources.displayMetrics.density
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val AKSEN = 0xFFFF5A1F.toInt()
    private val TEKS = 0xFFF5F5F5.toInt()
    private val REDUP = 0xFF85868C.toInt()

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        if (jenis == "tahap") tahap(c) else gelombang(c)
    }

    private fun gelombang(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = SystemClock.uptimeMillis() / 1000f
        val kolom = 34
        val baris = 7
        val lebar = w - 24 * d
        val jarakX = lebar / kolom
        val atas = 26 * d
        val tinggi = h - atas - 30 * d
        val lambda = lebar / 2.2f // dua rapatan terlihat
        // partikel: geser x = A sin(kx - wt)
        for (i in 0 until kolom) {
            val x0 = 12 * d + i * jarakX + jarakX / 2
            val geser = 0.42f * jarakX * sin((2 * PI * (x0 / lambda) - 2 * PI * 0.7 * t)).toFloat()
            for (j in 0 until baris) {
                val y = atas + tinggi * (j + 0.5f) / baris + ((i * 7 + j * 3) % 5 - 2) * d * 0.8f
                p.style = Paint.Style.FILL
                p.color = if (i == kolom / 2 && j == baris / 2) AKSEN else 0xCCF5F5F5.toInt()
                c.drawCircle(x0 + geser, y, if (i == kolom / 2 && j == baris / 2) 3.6f * d else 2.4f * d, p)
            }
        }
        // label rapatan / regangan mengikuti posisinya
        p.textSize = 11 * d
        p.textAlign = Paint.Align.CENTER
        val fase = (0.7 * t) % 1.0
        for (n in -2..3) {
            // kerapatan ∝ -∂s/∂x = -Ak cos(kx - ωt): maksimum saat kx - ωt = π  ->  x = λ (n + 0,5 + f t)
            val xr = (lambda * (fase + n + 0.5)).toFloat()
            val xg = xr + lambda / 2
            if (xr in 20 * d..w - 20 * d) { p.color = AKSEN; c.drawText("rapatan", xr, atas - 8 * d, p) }
            if (xg in 20 * d..w - 20 * d) { p.color = REDUP; c.drawText("regangan", xg, atas - 8 * d, p) }
        }
        // panah arah rambat
        p.color = TEKS
        p.strokeWidth = 1.6f * d
        val yp = h - 12 * d
        c.drawLine(w * 0.3f, yp, w * 0.7f, yp, p)
        val pa = Path().apply { moveTo(w * 0.7f, yp); lineTo(w * 0.7f - 7 * d, yp - 4 * d); lineTo(w * 0.7f - 7 * d, yp + 4 * d); close() }
        c.drawPath(pa, p)
        p.color = REDUP
        p.textAlign = Paint.Align.LEFT
        c.drawText("arah rambat", w * 0.72f, yp + 4 * d, p)
        postInvalidateOnAnimation()
    }

    private fun tahap(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val xa = w * 0.22f
        val xb = w * 0.78f
        val atas = 46 * d
        val bawah = h - 26 * d
        p.textAlign = Paint.Align.CENTER
        p.textSize = 13 * d
        p.style = Paint.Style.FILL
        p.color = TEKS
        p.isFakeBoldText = true
        c.drawText("HP A", xa, 20 * d, p)
        c.drawText("HP B", xb, 20 * d, p)
        p.isFakeBoldText = false
        // garis waktu (jam masing-masing)
        p.strokeWidth = 2 * d
        p.color = 0x55FFFFFF
        c.drawLine(xa, atas, xa, bawah, p)
        c.drawLine(xb, atas, xb, bawah, p)
        // animasi: bunyi merambat
        val siklus = (SystemClock.uptimeMillis() % 4000) / 4000f
        val tinggi = bawah - atas
        val y1a = atas + tinggi * 0.12f
        val y1b = atas + tinggi * 0.34f
        val y2b = atas + tinggi * 0.56f
        val y2a = atas + tinggi * 0.78f
        /** labelY: posisi teks di luar garis (di atas panah 1, di bawah panah 2) agar tidak menimpa. */
        fun panah(x0: Float, y0: Float, x1: Float, y1: Float, warna: Int, kemajuan: Float, label: String, labelY: Float) {
            val k = kemajuan.coerceIn(0f, 1f)
            p.color = warna
            p.strokeWidth = 2.6f * d
            val xe = x0 + (x1 - x0) * k
            val ye = y0 + (y1 - y0) * k
            c.drawLine(x0, y0, xe, ye, p)
            if (k > 0.05f) c.drawCircle(xe, ye, 4 * d, p)
            p.textSize = 11 * d
            p.textAlign = Paint.Align.CENTER
            c.drawText(label, (xa + xb) / 2, labelY, p)
        }
        panah(xa, y1a, xb, y1b, AKSEN, siklus / 0.4f, "Tahap 1: A mengirim → B menerima", y1a - 9 * d)
        panah(xb, y2b, xa, y2a, TEKS, (siklus - 0.45f) / 0.4f, "Tahap 2: B mengirim → A menerima", y2a + 18 * d)
        // selang yang diukur tiap HP (kurung kurawal sederhana)
        p.color = AKSEN
        p.strokeWidth = 1.6f * d
        c.drawLine(xa - 10 * d, y1a, xa - 10 * d, y2a, p)
        p.textSize = 11 * d
        p.textAlign = Paint.Align.RIGHT
        c.drawText("Δt_A", xa - 14 * d, (y1a + y2a) / 2, p)
        p.color = TEKS
        c.drawLine(xb + 10 * d, y1b, xb + 10 * d, y2b, p)
        p.textAlign = Paint.Align.LEFT
        c.drawText("Δt_B", xb + 14 * d, (y1b + y2b) / 2, p)
        postInvalidateOnAnimation()
    }
}
