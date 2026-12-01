package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.view.View
import kotlin.math.PI
import kotlin.math.sin

/**
 * Ilustrasi perangkat (pengganti foto speaker pada referensi desain), digambar dengan Canvas:
 *  - DUA_HP : dua HP berhadapan, gelombang bunyi merambat di antaranya
 *  - SATU_HP: satu HP tegak dengan kisi speaker, untuk kartu besar di dashboard
 * Gelombang bergerak pelan saat diam dan cepat + terang saat [aktif] (sedang mengukur).
 */
class PerangkatView(ctx: Context, private val gaya: Int) : View(ctx) {
    companion object {
        const val DUA_HP = 0
        const val SATU_HP = 1
        private const val AKSEN = 0xFFFF5A1F.toInt()
    }

    var aktif = false
        set(v) { field = v; invalidate() }

    private val d = ctx.resources.displayMetrics.density
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    private fun hp(c: Canvas, cx: Float, cy: Float, w: Float, h: Float) {
        val rad = w * 0.16f
        r.set(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
        // badan
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(r.left, r.top, r.right, r.bottom, 0xFF2C2E34.toInt(), 0xFF111216.toInt(), Shader.TileMode.CLAMP)
        c.drawRoundRect(r, rad, rad, p)
        // bingkai logam
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f * d
        p.shader = LinearGradient(r.left, r.top, r.right, r.bottom,
            intArrayOf(0xFFE9EAEE.toInt(), 0xFF55575E.toInt(), 0xFFCACBD0.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRoundRect(r, rad, rad, p)
        p.shader = null
        // kisi speaker (titik halus)
        p.style = Paint.Style.FILL
        p.color = 0x22FFFFFF
        val jarak = 5.5f * d
        var y = r.top + rad
        while (y < r.bottom - rad * 1.6f) {
            var x = r.left + w * 0.14f
            while (x < r.right - w * 0.12f) { c.drawCircle(x, y, 0.9f * d, p); x += jarak }
            y += jarak
        }
        // indikator kecil di bawah
        p.color = 0xCCFFFFFF.toInt()
        c.drawRoundRect(cx - 1.4f * d, r.bottom - rad * 0.95f, cx + 1.4f * d, r.bottom - rad * 0.95f + 9 * d, 2 * d, 2 * d, p)
    }

    private fun gelombang(c: Canvas, x0: Float, cy: Float, arah: Float, warna: Int, fase: Float, kuat: Float, jumlah: Int, lebar: Float) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 2.6f * d
        for (i in 0 until jumlah) {
            val ph = ((fase - i * 0.22f) % 1f + 1f) % 1f
            val alpha = (sin(ph * PI).toFloat() * 255 * kuat).toInt().coerceIn(0, 255)
            p.color = (warna and 0x00FFFFFF) or (alpha shl 24)
            val rad = 10 * d + ph * lebar
            r.set(x0 - rad, cy - rad, x0 + rad, cy + rad)
            val mulai = if (arah > 0) -38f else 142f
            c.drawArc(r, mulai, 76f, false, p)
        }
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        val t = SystemClock.uptimeMillis() / 1000f
        val laju = if (aktif) 1.4f else 0.45f
        val fase = (t * laju) % 1f

        if (gaya == SATU_HP) {
            val hw = minOf(w * 0.78f, h * 0.52f)
            val hh = hw / 0.52f * 0.96f
            hp(c, w / 2, h / 2, hw, minOf(hh, h * 0.94f))
        } else {
            val hw = minOf(w * 0.24f, h * 0.42f)
            val hh = hw * 1.95f
            val kiri = w * 0.2f
            val kanan = w * 0.8f
            val cy = h / 2
            hp(c, kiri, cy, hw, hh)
            hp(c, kanan, cy, hw, hh)
            val lebar = (kanan - kiri) * 0.62f
            gelombang(c, kiri + hw / 2, cy, 1f, AKSEN, fase, if (aktif) 1f else 0.75f, 3, lebar)
            gelombang(c, kanan - hw / 2, cy, -1f, 0xFFF5F5F5.toInt(), (fase + 0.5f) % 1f, if (aktif) 0.8f else 0.35f, 3, lebar)
        }
        if (gaya == DUA_HP) postInvalidateOnAnimation()
    }
}
