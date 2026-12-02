package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.widget.FrameLayout
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lapisan tur terpandu: meredupkan seluruh layar, membuat "lubang" di sekitar bagian yang sedang
 * dijelaskan, dan menggambar cincin oranye yang berdenyut. Kartu Kak Gelo ditambahkan sebagai anak.
 * Semua sentuhan ditahan di lapisan ini, jadi pengguna maju lewat tombol di kartu.
 */
class TurView(ctx: Context) : FrameLayout(ctx) {
    private val d = ctx.resources.displayMetrics.density
    private val redup = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xC8050506.toInt() }
    private val cincin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * d
    }
    private val jalur = Path().apply { fillType = Path.FillType.EVEN_ODD }

    /** Kotak sorotan dalam koordinat view ini; null = tanpa sorotan. */
    var sorot: RectF? = null
        set(v) { field = v; invalidate() }

    init {
        setWillNotDraw(false)
        isClickable = true
        isFocusable = true
    }

    override fun dispatchDraw(c: Canvas) {
        val s = sorot
        jalur.reset()
        jalur.addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
        val rad = 22 * d
        if (s != null) jalur.addRoundRect(s, rad, rad, Path.Direction.CW)
        c.drawPath(jalur, redup)
        if (s != null) {
            val t = (SystemClock.uptimeMillis() % 1400) / 1400f
            val tebar = sin(t * PI).toFloat() * 6 * d
            cincin.color = 0xFFFF5A1F.toInt()
            cincin.alpha = 255
            c.drawRoundRect(s, rad, rad, cincin)
            cincin.alpha = (150 * (1 - t)).toInt()
            val r2 = RectF(s.left - tebar, s.top - tebar, s.right + tebar, s.bottom + tebar)
            c.drawRoundRect(r2, rad + tebar, rad + tebar, cincin)
            postInvalidateOnAnimation()
        }
        super.dispatchDraw(c)
    }
}
