package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.LinearLayout

/** Grafik titik dt (ms) terhadap D (m) + garis regresi. */
class GrafikView(ctx: Context, private val data: List<DoubleArray>) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dens = ctx.resources.displayMetrics.density

    init {
        val h = (250 * dens).toInt()
        layoutParams = LinearLayout.LayoutParams(-1, h).apply { bottomMargin = (12 * dens).toInt() }
        background = GradientDrawable().apply {
            cornerRadius = 24 * dens
            setStroke((1 * dens).toInt(), 0x14FFFFFF)
            setColor(0x10FFFFFF.toInt())
        }
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        val kiri = 52 * dens
        val kanan = 14 * dens
        val atas = 22 * dens
        val bawah = 34 * dens
        p.textSize = 11 * dens

        p.color = 0xFF85868C.toInt()
        if (data.isEmpty()) {
            p.textAlign = Paint.Align.CENTER
            c.drawText("Belum ada data", w / 2, h / 2, p)
            return
        }
        var xMin = data.minOf { it[0] }
        var xMax = data.maxOf { it[0] }
        var yMax = data.maxOf { it[1] }
        if (xMin == xMax) { xMin -= 1; xMax += 1 }
        val xp = (xMax - xMin) * 0.08
        xMin -= xp; xMax += xp
        yMax *= 1.1
        val yMin = 0.0

        fun X(x: Double) = (kiri + (x - xMin) / (xMax - xMin) * (w - kiri - kanan)).toFloat()
        fun Y(y: Double) = (h - bawah - (y - yMin) / (yMax - yMin) * (h - atas - bawah)).toFloat()

        // grid + label
        p.strokeWidth = 1f
        for (i in 0..4) {
            val gx = kiri + (w - kiri - kanan) * i / 4
            val gy = atas + (h - atas - bawah) * i / 4
            p.color = 0xFF24262C.toInt()
            c.drawLine(gx, atas, gx, h - bawah, p)
            c.drawLine(kiri, gy, w - kanan, gy, p)
            p.color = 0xFF85868C.toInt()
            p.textAlign = Paint.Align.CENTER
            c.drawText("%.1f".format(xMin + (xMax - xMin) * i / 4), gx, h - bawah + 14 * dens, p)
            p.textAlign = Paint.Align.RIGHT
            c.drawText("%.1f".format(yMax - (yMax - yMin) * i / 4), kiri - 5 * dens, gy + 4 * dens, p)
        }
        p.color = 0xFFB9BAC0.toInt()
        p.textAlign = Paint.Align.LEFT
        c.drawText("dt (ms)", kiri + 2 * dens, 13 * dens, p)
        p.textAlign = Paint.Align.CENTER
        c.drawText("jarak D (m)", (w + kiri) / 2, h - 6 * dens, p)

        // garis regresi
        val reg = Ranging.regresi(data.map { it[0] }, data.map { it[1] })
        if (reg != null) {
            p.color = 0xFFFF5A1F.toInt()
            p.strokeWidth = 2 * dens
            c.drawLine(X(xMin), Y(reg.a + reg.b * xMin), X(xMax), Y(reg.a + reg.b * xMax), p)
        }
        // titik
        p.color = 0xFFF5F5F5.toInt()
        for (d in data) c.drawCircle(X(d[0]), Y(d[1]), 4.5f * dens, p)
    }
}
