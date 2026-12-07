package id.sonalab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.View
import id.sonalab.Rumus.Akar
import id.sonalab.Rumus.Baris
import id.sonalab.Rumus.Indeks
import id.sonalab.Rumus.Kata
import id.sonalab.Rumus.Node
import id.sonalab.Rumus.Pecahan
import id.sonalab.Rumus.Simbol

/**
 * Menata rumus seperti di buku: pecahan bertumpuk, akar dengan garis atas, indeks atas/bawah,
 * variabel miring (serif italic), angka & operator tegak. Ruas kiri (sebelum "=") diberi warna aksen.
 * Bila lebih lebar dari ruang yang ada, rumus diperkecil agar tetap satu baris.
 */
class RumusView(ctx: Context, sumber: String, private val ukuranSp: Float = 22f, private val tengah: Boolean = true) : View(ctx) {
    private val akar: Node = Rumus.urai(sumber)
    private val d = ctx.resources.displayMetrics.density
    private val sp = ctx.resources.displayMetrics.scaledDensity
    private val miring = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    private val tegak = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val garis = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val jalur = Path()

    var warna = 0xFFF5F5F5.toInt()
    var warnaKiri = 0xFFFF875B.toInt()
    private var skala = 1f
    private var kotakAkar = Kotak(0f, 0f, 0f)

    init { contentDescription = Rumus.polos(akar) }

    private class Kotak(val w: Float, val asc: Float, val desc: Float)

    // ---------------- ukur ----------------
    private fun ukurTeks(s: String, miringkan: Boolean, uk: Float): Float {
        p.typeface = if (miringkan) miring else tegak
        p.textSize = uk
        return p.measureText(s) + if (miringkan) uk * 0.04f else 0f
    }

    private fun jarakAntara(a: Node?, b: Node, uk: Float): Float {
        if (a == null) return 0f
        val opA = a is Simbol && a.operator
        val opB = b is Simbol && b.operator
        if (opA || opB) return uk * 0.24f
        val kataTegak = (a is Kata && !a.miring) || (b is Kata && !b.miring)
        if (kataTegak) return uk * 0.16f
        if (a is Simbol && a.s.firstOrNull()?.isDigit() == true && (b is Pecahan || b is Akar || b is Kata)) return uk * 0.06f
        return 0f
    }

    private fun ukur(n: Node, uk: Float): Kotak = when (n) {
        is Kata -> Kotak(ukurTeks(n.s, n.miring, uk), uk * 0.72f, uk * 0.22f)
        is Simbol -> Kotak(ukurTeks(n.s, false, uk), uk * 0.72f, uk * 0.22f)
        is Baris -> {
            var w = 0f; var a = uk * 0.72f; var de = uk * 0.22f
            var lalu: Node? = null
            n.isi.forEach { c -> val k = ukur(c, uk); w += jarakAntara(lalu, c, uk) + k.w; a = maxOf(a, k.asc); de = maxOf(de, k.desc); lalu = c }
            Kotak(w, a, de)
        }
        is Pecahan -> {
            val u2 = uk * 0.88f
            val at = ukur(n.atas, u2); val bw = ukur(n.bawah, u2)
            val sumbu = uk * 0.27f; val celah = uk * 0.14f
            Kotak(maxOf(at.w, bw.w) + uk * 0.3f, sumbu + celah + at.asc + at.desc, bw.asc + bw.desc + celah - sumbu)
        }
        is Akar -> {
            val k = ukur(n.isi, uk)
            Kotak(uk * 0.62f + k.w + uk * 0.12f, k.asc + uk * 0.2f, k.desc + uk * 0.06f)
        }
        is Indeks -> {
            val b = ukur(n.basis, uk)
            val u2 = uk * 0.66f
            val bawah = n.bawah?.let { ukur(it, u2) }
            val atas = n.atas?.let { ukur(it, u2) }
            val turun = uk * 0.24f; val naik = uk * 0.42f
            Kotak(
                b.w + maxOf(bawah?.w ?: 0f, atas?.w ?: 0f) + uk * 0.04f,
                maxOf(b.asc, (atas?.asc ?: 0f) + naik),
                maxOf(b.desc, (bawah?.desc ?: 0f) + turun),
            )
        }
    }

    // ---------------- gambar ----------------
    private fun gambar(c: Canvas, n: Node, x: Float, garisDasar: Float, uk: Float, wr: Int) {
        when (n) {
            is Kata -> teks(c, n.s, n.miring, x, garisDasar, uk, wr)
            is Simbol -> teks(c, n.s, false, x, garisDasar, uk, wr)
            is Baris -> {
                var xx = x
                var lalu: Node? = null
                var w = wr
                n.isi.forEach { ch ->
                    xx += jarakAntara(lalu, ch, uk)
                    gambar(c, ch, xx, garisDasar, uk, w)
                    xx += ukur(ch, uk).w
                    lalu = ch
                }
            }
            is Pecahan -> {
                val u2 = uk * 0.88f
                val k = ukur(n, uk)
                val at = ukur(n.atas, u2); val bw = ukur(n.bawah, u2)
                val sumbu = uk * 0.27f; val celah = uk * 0.14f
                val yGaris = garisDasar - sumbu
                garis.color = wr; garis.strokeWidth = maxOf(1.4f * d * 0.75f, uk * 0.055f)
                c.drawLine(x + uk * 0.06f, yGaris, x + k.w - uk * 0.06f, yGaris, garis)
                gambar(c, n.atas, x + (k.w - at.w) / 2, yGaris - celah - at.desc, u2, wr)
                gambar(c, n.bawah, x + (k.w - bw.w) / 2, yGaris + celah + bw.asc, u2, wr)
            }
            is Akar -> {
                val k = ukur(n.isi, uk)
                val sw = uk * 0.62f
                val atas = garisDasar - k.asc - uk * 0.14f
                val bawah = garisDasar + k.desc
                garis.color = wr; garis.strokeWidth = maxOf(1.4f * d * 0.75f, uk * 0.055f)
                jalur.reset()
                jalur.moveTo(x + sw * 0.05f, garisDasar - uk * 0.28f)
                jalur.lineTo(x + sw * 0.25f, garisDasar - uk * 0.36f)
                jalur.lineTo(x + sw * 0.52f, bawah)
                jalur.lineTo(x + sw * 0.92f, atas)
                jalur.lineTo(x + sw + k.w + uk * 0.08f, atas)
                c.drawPath(jalur, garis)
                gambar(c, n.isi, x + sw, garisDasar, uk, wr)
            }
            is Indeks -> {
                gambar(c, n.basis, x, garisDasar, uk, wr)
                val bw = ukur(n.basis, uk).w + uk * 0.02f
                val u2 = uk * 0.66f
                n.bawah?.let { gambar(c, it, x + bw, garisDasar + uk * 0.24f, u2, wr) }
                n.atas?.let { gambar(c, it, x + bw, garisDasar - uk * 0.42f, u2, wr) }
            }
        }
    }

    private fun teks(c: Canvas, s: String, miringkan: Boolean, x: Float, y: Float, uk: Float, wr: Int) {
        p.typeface = if (miringkan) miring else tegak
        p.textSize = uk
        p.color = wr
        c.drawText(s, x, y, p)
    }

    private fun ukuranPx() = ukuranSp * sp

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val uk = ukuranPx()
        kotakAkar = ukur(akar, uk)
        val pad = 4 * d
        val tersedia = MeasureSpec.getSize(wSpec).toFloat()
        val alami = kotakAkar.w + 2 * pad
        skala = if (MeasureSpec.getMode(wSpec) != MeasureSpec.UNSPECIFIED && alami > tersedia && tersedia > 0) maxOf(0.5f, tersedia / alami) else 1f
        val w = when (MeasureSpec.getMode(wSpec)) {
            MeasureSpec.EXACTLY -> tersedia
            MeasureSpec.AT_MOST -> minOf(alami * skala, tersedia).let { if (tengah) tersedia else it }
            else -> alami
        }
        val h = (kotakAkar.asc + kotakAkar.desc) * skala + 2 * pad
        setMeasuredDimension(w.toInt(), h.toInt())
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val uk = ukuranPx() * skala
        val k = ukur(akar, uk)
        val pad = 4 * d
        val x0 = if (tengah) (width - k.w) / 2 else pad
        val y0 = pad + k.asc
        // ruas kiri (sebelum "=" pertama) diberi warna aksen
        if (akar is Baris) {
            val idxSama = akar.isi.indexOfFirst { it is Simbol && it.s == "=" }
            var xx = x0
            var lalu: Node? = null
            akar.isi.forEachIndexed { i, ch ->
                xx += jarakAntara(lalu, ch, uk)
                gambar(c, ch, xx, y0, uk, if (idxSama > 0 && i < idxSama) warnaKiri else warna)
                xx += ukur(ch, uk).w
                lalu = ch
            }
        } else gambar(c, akar, x0, y0, uk, warna)
    }
}
