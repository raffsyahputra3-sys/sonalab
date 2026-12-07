package id.sonalab

/**
 * Pembaca rumus mini (mirip LaTeX) untuk ditata seperti di buku oleh [RumusView].
 *
 * Sintaks yang didukung:
 *   \frac{atas}{bawah}   pecahan bertumpuk
 *   \sqrt{isi}           akar dengan garis atas
 *   x_a  x_{abc}         indeks bawah;  x^2  x^{n+1}  indeks atas
 *   \cdot \times \pm \approx \log \%   simbol
 *   huruf Yunani & simbol Unicode boleh ditulis langsung (λ, ρ, Δ, −, ≈, |)
 * Logika murni (bisa diuji).
 */
object Rumus {
    sealed class Node
    /** Variabel/kata. miring = gaya variabel (italic); kata panjang seperti "log", "galat" tegak. */
    data class Kata(val s: String, val miring: Boolean) : Node()
    /** Angka, operator, kurung: selalu tegak. */
    data class Simbol(val s: String) : Node() {
        val operator get() = s in OPERATOR
    }
    data class Baris(val isi: List<Node>) : Node()
    data class Pecahan(val atas: Node, val bawah: Node) : Node()
    data class Akar(val isi: Node) : Node()
    data class Indeks(val basis: Node, val bawah: Node?, val atas: Node?) : Node()

    val OPERATOR = setOf("=", "+", "−", "-", "≈", "×", "·", "±", "≥", "≤", "→")

    private val PERINTAH = mapOf(
        "cdot" to "·", "times" to "×", "pm" to "±", "approx" to "≈", "%" to "%", "geq" to "≥", "leq" to "≤",
    )

    fun urai(sumber: String): Node {
        val p = Pengurai(sumber)
        val isi = p.urutan()
        return if (isi.size == 1) isi[0] else Baris(isi)
    }

    private class Pengurai(val s: String) {
        var i = 0

        fun urutan(): List<Node> {
            val hasil = ArrayList<Node>()
            while (i < s.length) {
                val c = s[i]
                when {
                    c == '}' -> return hasil
                    c == ' ' -> i++
                    c == '_' || c == '^' -> {
                        i++
                        val arg = argumen()
                        val dasar = hasil.removeLastOrNull() ?: Simbol("")
                        hasil.add(
                            if (dasar is Indeks && ((c == '_' && dasar.bawah == null) || (c == '^' && dasar.atas == null))) {
                                if (c == '_') dasar.copy(bawah = arg) else dasar.copy(atas = arg)
                            } else if (c == '_') Indeks(dasar, arg, null) else Indeks(dasar, null, arg)
                        )
                    }
                    else -> atom()?.let { hasil.add(it) }
                }
            }
            return hasil
        }

        /** Argumen indeks/pecahan: {grup} atau satu token. */
        fun argumen(): Node {
            while (i < s.length && s[i] == ' ') i++
            if (i >= s.length) return Simbol("")
            if (s[i] == '{') return grup()
            return atom(satuHuruf = true) ?: Simbol("")
        }

        fun grup(): Node {
            i++ // '{'
            val isi = urutan()
            if (i < s.length && s[i] == '}') i++
            return if (isi.size == 1) isi[0] else Baris(isi)
        }

        fun atom(satuHuruf: Boolean = false): Node? {
            if (i >= s.length) return null
            val c = s[i]
            return when {
                c == '{' -> grup()
                c == '\\' -> {
                    i++
                    if (i < s.length && !s[i].isLetter()) { val k = s[i].toString(); i++; return Simbol(PERINTAH[k] ?: k) }
                    val awal = i
                    while (i < s.length && s[i].isLetter()) i++
                    when (val nama = s.substring(awal, i)) {
                        "frac" -> { val a = argumen(); val b = argumen(); Pecahan(a, b) }
                        "sqrt" -> Akar(argumen())
                        "log", "sin", "cos" -> Kata(nama, false)
                        else -> PERINTAH[nama]?.let { Simbol(it) } ?: Kata(nama, true)
                    }
                }
                c.isLetter() -> {
                    val awal = i
                    if (satuHuruf && c != 'Δ') i++ else {
                        i++
                        while (i < s.length && s[i].isLetter()) i++
                    }
                    val kata = s.substring(awal, i)
                    // kata panjang huruf kecil (log, galat, teori, res, tot) ditulis tegak; variabel miring
                    val tegak = kata.length >= 3 && kata.all { it in 'a'..'z' }
                    Kata(kata, !tegak)
                }
                c.isDigit() -> {
                    val awal = i
                    if (satuHuruf) i++ else {
                        while (i < s.length && (s[i].isDigit() || ((s[i] == ',' || s[i] == '.') && i + 1 < s.length && s[i + 1].isDigit()))) i++
                    }
                    Simbol(s.substring(awal, i))
                }
                else -> { i++; Simbol(c.toString()) }
            }
        }
    }

    /** Bentuk teks polos (untuk pembaca layar & pencarian): "v = s / t", "Δt_A". */
    fun polos(n: Node): String = when (n) {
        is Kata -> n.s
        is Simbol -> if (n.operator) " ${n.s} " else n.s
        is Baris -> n.isi.joinToString("") { polos(it) }.replace(Regex(" +"), " ").trim()
        is Pecahan -> "${kurung(n.atas)} / ${kurung(n.bawah)}"
        is Akar -> "√(${polos(n.isi)})"
        is Indeks -> polos(n.basis) + (n.bawah?.let { "_" + kurung(it) } ?: "") + (n.atas?.let { "^" + kurung(it) } ?: "")
    }

    private fun kurung(n: Node): String {
        val t = polos(n)
        return if (n is Baris && n.isi.size > 1 && t.contains(' ')) "($t)" else t
    }
}
