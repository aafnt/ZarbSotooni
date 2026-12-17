package ir.zarb.sotooni.core

const val MAX_QUESTIONS = 20
const val MAX_NUMBER = 9999

data class Question(val a: Int, val b: Int) {
    init { require(a in 0..MAX_NUMBER && b in 0..MAX_NUMBER) }
}

/** digits[0] یکان است. کلید carries شماره ستون (ارزش مکانی) است. */
data class Line(val id: String, val value: Long, val digits: List<Int>, val carries: Map<Int, Int>) {
    fun digitKey(col: Int) = "$id:d:$col"
}

data class Solution(val question: Question, val partials: List<Line>, val total: Line?) {
    /** در ضرب‌کننده یک‌رقمی، همان تنها ردیف، جواب نهایی است. */
    val lines: List<Line> get() = partials + listOfNotNull(total)
    val product: Long get() = question.a.toLong() * question.b
    val columns: Int get() = maxOf(
        lines.maxOf { it.digits.size },
        question.a.toString().length,
        question.b.toString().length
    )
}

private fun digitsOf(n: Long): List<Int> = n.toString().reversed().map { it - '0' }

fun solve(q: Question): Solution {
    val top = digitsOf(q.a.toLong())
    val bDigits = digitsOf(q.b.toLong())
    // برای رقم صفر ضرب‌کننده ردیف ساخته نمی‌شود (مگر خود عدد صفر باشد)
    val shifts = bDigits.indices.filter { bDigits[it] != 0 }.ifEmpty { listOf(0) }
    val partials = shifts.map { shift ->
        val d = bDigits[shift]
        val value = q.a.toLong() * d * pow10(shift)
        // ضرب در صفر: صفرهای مکانی به‌اضافه یک صفر
        val digits = if (value == 0L) List(shift + 1) { 0 } else digitsOf(value)
        val carries = sortedMapOf<Int, Int>()
        var carry = 0
        for (j in top.indices) {
            carry = (top[j] * d + carry) / 10
            // نقلیِ آخرین رقم مستقیم در حاصل نوشته می‌شود و خانه نقلی ندارد
            if (carry > 0 && j + 1 < top.size) carries[j + 1 + shift] = carry
        }
        Line("p$shift", value, digits, carries)
    }
    if (partials.size == 1) return Solution(q, partials, null)

    val width = partials.maxOf { it.digits.size }
    val carries = sortedMapOf<Int, Int>()
    var carry = 0
    for (col in 0 until width) {
        carry = (partials.sumOf { it.digits.getOrElse(col) { 0 } } + carry) / 10
        if (carry > 0 && col + 1 < width) carries[col + 1] = carry
    }
    val sum = partials.sumOf { it.value }
    return Solution(q, partials, Line("s", sum, digitsOf(sum), carries))
}

private fun pow10(n: Int): Long = (1..n).fold(1L) { acc, _ -> acc * 10 }
