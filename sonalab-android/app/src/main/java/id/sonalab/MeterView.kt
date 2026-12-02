package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/**
 * Meter desibel setengah lingkaran: busur 0–120 dB, isi berwarna sesuai tingkat
 * (hijau aman, oranye keras, merah berbahaya), angka besar di tengah, penanda maksimum.
 */
class MeterView(ctx: Context) : View(ctx) {
    private val d = ctx.resources.displayMetrics.density
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()
    private val tipis = Typeface.create("sans-serif-light", Typeface.NORMAL)
    private val tebal = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    var db = 0.0
        set(v) { field = v; invalidate() }
    var maks = 0.0
        set(v) { field = v; invalidate() }
    var keterangan = ""
        set(v) { field = v; invalidate() }
    var aktif = false
        set(v) { field = v; invalidate() }

    private val MULAI = 150f
    private val SAPU = 240f
    private fun sudut(x: Double) = MULAI + SAPU * (x / 120.0).coerceIn(0.0, 1.0).toFloat()

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        val tebalBusur = 16 * d
        val rad = minOf(w / 2, h * 0.62f) - tebalBusur
        val cx = w / 2
        val cy = rad + tebalBusur + 4 * d
        r.set(cx - rad, cy - rad, cx + rad, cy + rad)

        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = tebalBusur
        p.color = 0x1FFFFFFF
        c.drawArc(r, MULAI, SAPU, false, p)

        val warna = when (Desibel.tingkat(db)) { 0 -> 0xFF34C759.toInt(); 1 -> 0xFFFF875B.toInt(); else -> 0xFFFF453A.toInt() }
        if (aktif && db > 0.5) {
            p.color = warna
            c.drawArc(r, MULAI, sudut(db) - MULAI, false, p)
        }
        // penanda maksimum
        if (maks > 0.5) {
            p.color = 0xFFF5F5F5.toInt()
            p.strokeWidth = 3 * d
            val a = Math.toRadians(sudut(maks).toDouble())
            val r1 = rad - tebalBusur / 2 - 2 * d
            val r2 = rad + tebalBusur / 2 + 2 * d
            c.drawLine(cx + (r1 * Math.cos(a)).toFloat(), cy + (r1 * Math.sin(a)).toFloat(),
                cx + (r2 * Math.cos(a)).toFloat(), cy + (r2 * Math.sin(a)).toFloat(), p)
        }
        // skala 0 / 60 / 120
        p.style = Paint.Style.FILL
        p.textSize = 11 * d
        p.typeface = tebal
        p.color = 0xFF85868C.toInt()
        p.textAlign = Paint.Align.CENTER
        for (v in listOf(0, 30, 60, 90, 120)) {
            val a = Math.toRadians(sudut(v.toDouble()).toDouble())
            val rr = rad - tebalBusur - 10 * d
            c.drawText("$v", cx + (rr * Math.cos(a)).toFloat(), cy + (rr * Math.sin(a)).toFloat() + 4 * d, p)
        }
        // angka besar
        p.color = 0xFFF5F5F5.toInt()
        p.typeface = tipis
        p.textSize = 64 * d
        c.drawText(if (aktif) "%.0f".format(db) else "—", cx, cy + 14 * d, p)
        p.typeface = tebal
        p.textSize = 14 * d
        p.color = 0xFF85868C.toInt()
        c.drawText("dB (perkiraan)", cx, cy + 38 * d, p)
        p.color = if (aktif) warna else 0xFF85868C.toInt()
        p.textSize = 13.5f * d
        c.drawText(keterangan, cx, cy + 60 * d, p)
    }
}
