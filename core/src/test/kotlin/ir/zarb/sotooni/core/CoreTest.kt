package ir.zarb.sotooni.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class CoreTest {
    private fun values(a: Int, b: Int) = solve(Question(a, b)).partials.map { it.value }

    private fun perfect(s: Solution): Map<String, Int> = buildMap {
        s.lines.forEach { l ->
            l.digits.forEachIndexed { c, d -> put(l.digitKey(c), d) }
        }
    }

    @Test fun specExamples() {
        assertEquals(listOf(128L, 1920L), values(64, 32))
        assertEquals(2048L, solve(Question(64, 32)).total!!.value)
        assertEquals(listOf(506L, 2530L), values(253, 12))
        assertEquals(3036L, solve(Question(253, 12)).total!!.value)
        assertEquals(listOf(9872L, 86380L, 740400L, 6170000L), values(1234, 5678))
        assertEquals(7006652L, solve(Question(1234, 5678)).total!!.value)
    }

    @Test fun carries() {
        val s = solve(Question(64, 32))
        assertEquals(emptyMap<Int, Int>(), s.partials[0].carries)   // ۴×۲=۸
        assertEquals(mapOf(2 to 1), s.partials[1].carries)          // ۴×۳=۱۲، جابه‌جا شده
        assertEquals(mapOf(3 to 1), s.total!!.carries)
        assertEquals(emptyMap<Int, Int>(), solve(Question(12, 3)).partials[0].carries)
        assertEquals(emptyMap<Int, Int>(), solve(Question(9, 9)).partials[0].carries)
    }

    @Test fun singleDigitAndZero() {
        assertNull(solve(Question(7, 8)).total)
        assertEquals(listOf(0, 2, 9, 1), solve(Question(64, 30)).partials[0].digits)
        assertEquals(listOf(0, 0, 5), solve(Question(5, 100)).partials[0].digits)
        assertEquals(listOf(0), solve(Question(5, 0)).partials[0].digits)
        assertEquals(0L, solve(Question(0, 1234)).total!!.value)
    }

    @Test fun zerosInMultiplierSkipRows() {
        assertEquals(listOf(1356L, 90400L), values(452, 203))
        assertEquals(91756L, solve(Question(452, 203)).total!!.value)
        assertEquals(listOf(3L * 632, 20L * 632, 600L * 632).size, values(632, 623).size)
        assertEquals(listOf(3L, 90L * 1, 800L, 4000L), values(1, 4893))
        assertEquals(listOf(2L * 632, 30L * 632, 600L * 632), values(632, 632))
        assertEquals(1, values(452, 200).size)
        assertNull(solve(Question(452, 200)).total)
        assertEquals(listOf(5L, 7000L), values(1, 7005))
    }

    @Test fun grading() {
        val s = solve(Question(64, 32))
        val good = perfect(s)
        assertEquals(Status.CORRECT, gradeQuestion(s, good))
        assertEquals(Status.INCOMPLETE, gradeQuestion(s, emptyMap()))
        assertEquals(Status.INCOMPLETE, gradeQuestion(s, good - "p1:d:2"))
        // ردیف غلط با وجود جواب نهایی درست
        val badRow = good + ("p0:d:0" to 1)
        assertEquals(Status.WRONG, gradeQuestion(s, badRow))
        assertEquals(Mark.WRONG, markLine(s.partials[0], badRow))
        assertEquals(Mark.CORRECT, markLine(s.total!!, badRow))
        // ۱۹۲ به‌جای ۱۹۲۰ پذیرفته نمی‌شود
        val shifted = good - "p1:d:3" + ("p1:d:0" to 2) + ("p1:d:1" to 9) + ("p1:d:2" to 1)
        assertEquals(Status.WRONG, gradeQuestion(s, shifted))
        assertEquals(Mark.EMPTY, markLine(s.partials[1], shifted))
    }

    @Test fun sessionEditRestoreAndReport() {
        val qs = List(MAX_QUESTIONS) { Question(64, 32) }
        var s = Session(qs)
        perfect(solve(qs[0])).forEach { (k, v) -> s = s.withCell(k, v) }
        s = s.next().withCell("p0:d:0", 3).withCell("p0:d:0", null).withCell("p0:d:0", 1)
        assertEquals(s, Codec.decodeSession(Codec.encodeSession(s)))
        s = s.withStroke(listOf(Point(-1.234f, 0.5f), Point(2f, 3f))).withStroke(listOf(Point(1f, 1f)))
        assertEquals(Point(-1.23f, 0.5f), s.scratch[1][0][0])
        assertEquals(s, Codec.decodeSession(Codec.encodeSession(s)))
        s = s.withTime(1500).withTime(500)
        assertEquals(listOf(0L, 2000L), s.durations.take(2))
        assertEquals(s, Codec.decodeSession(Codec.encodeSession(s)))
        assertEquals(1, s.undoStroke().scratch[1].size)
        assertEquals(0, s.clearScratch().scratch[1].size)
        while (!s.finished) s = s.next()
        val r = report(s)
        assertEquals(listOf(1, 1, 18, 5), listOf(r.correct, r.wrong, r.incomplete, r.percent))
        assertEquals(0, r.stars)
        assertEquals(60, r.linesCorrect + r.linesWrong + r.linesEmpty)
        assertEquals(s, s.withCell("p0:d:0", 5))   // پس از پایان تغییر نمی‌کند
        assertNull(Codec.decodeSession("خراب"))
    }

    @Test fun randomAgainstArithmetic() {
        val rnd = Random(1)
        repeat(20000) {
            val q = Question(rnd.nextInt(10000), rnd.nextInt(10000))
            val s = solve(q)
            assertEquals(s.product, s.partials.sumOf { it.value })
            s.lines.forEach { l ->
                assertEquals(l.value, l.digits.joinToString("").reversed().toLong())
            }
            assertEquals(Status.CORRECT, gradeQuestion(s, perfect(s)))
        }
    }
}
