package ir.zarb.sotooni.core

import kotlin.math.roundToInt

/** مختصات بر حسب «اندازه خانه» نسبت به گوشه بالا-چپ جدول؛ مستقل از اندازه صفحه */
data class Point(val x: Float, val y: Float)
typealias Stroke = List<Point>

data class Session(
    val questions: List<Question>,
    val answers: List<Answers> = questions.map { emptyMap() },
    val index: Int = 0,
    val finished: Boolean = false,
    val scratch: List<List<Stroke>> = questions.map { emptyList() },
    /** زمان صرف‌شده برای هر سؤال، به میلی‌ثانیه */
    val durations: List<Long> = questions.map { 0L }
) {
    fun withTime(ms: Long): Session =
        if (finished || ms <= 0) this
        else copy(durations = durations.mapIndexed { i, d -> if (i == index) d + ms else d })

    fun withStroke(stroke: Stroke): Session = editScratch {
        it + listOf(stroke.map { p -> Point(round2(p.x), round2(p.y)) })
    }
    fun undoStroke(): Session = editScratch { it.dropLast(1) }
    fun clearScratch(): Session = editScratch { emptyList() }

    private fun editScratch(change: (List<Stroke>) -> List<Stroke>): Session =
        if (finished) this
        else copy(scratch = scratch.mapIndexed { i, s -> if (i == index) change(s) else s })

    fun withCell(key: String, digit: Int?): Session {
        if (finished) return this
        val old = answers[index]
        val new = if (digit == null) old - key else old + (key to digit)
        return copy(answers = answers.mapIndexed { i, a -> if (i == index) new else a })
    }

    fun next(): Session =
        if (index < questions.lastIndex) copy(index = index + 1) else copy(finished = true)
}

private fun round2(v: Float): Float = (v * 100).roundToInt() / 100f

object Codec {
    fun encodeQuestions(list: List<Question>): String = list.joinToString(";") { "${it.a}x${it.b}" }

    fun decodeQuestions(text: String): List<Question> = text.split(";").mapNotNull { item ->
        val p = item.split("x")
        val a = p.getOrNull(0)?.toIntOrNull()
        val b = p.getOrNull(1)?.toIntOrNull()
        if (a != null && b != null && a in 0..MAX_NUMBER && b in 0..MAX_NUMBER) Question(a, b) else null
    }.take(MAX_QUESTIONS)

    fun encodeSession(s: Session): String = listOf(
        encodeQuestions(s.questions),
        s.index.toString(),
        if (s.finished) "1" else "0",
        s.answers.joinToString("|") { a -> a.entries.joinToString(",") { "${it.key}=${it.value}" } },
        s.scratch.joinToString("|") { strokes ->
            strokes.joinToString(";") { stroke -> stroke.joinToString(" ") { "${it.x},${it.y}" } }
        },
        s.durations.joinToString(",")
    ).joinToString("\n")

    fun decodeSession(text: String): Session? {
        val parts = text.split("\n")
        if (parts.size !in 4..6) return null
        val questions = decodeQuestions(parts[0])
        if (questions.isEmpty()) return null
        val groups = parts[3].split("|")
        val answers = questions.indices.map { i ->
            groups.getOrElse(i) { "" }.split(",").mapNotNull { pair ->
                val kv = pair.split("=")
                val v = kv.getOrNull(1)?.toIntOrNull()
                if (kv.size == 2 && v != null) kv[0] to v else null
            }.toMap()
        }
        val index = (parts[1].toIntOrNull() ?: 0).coerceIn(0, questions.lastIndex)
        val pages = parts.getOrElse(4) { "" }.split("|")
        val scratch = questions.indices.map { i ->
            pages.getOrElse(i) { "" }.split(";").mapNotNull { stroke ->
                stroke.split(" ").mapNotNull { point ->
                    val xy = point.split(",")
                    val x = xy.getOrNull(0)?.toFloatOrNull()
                    val y = xy.getOrNull(1)?.toFloatOrNull()
                    if (x != null && y != null) Point(x, y) else null
                }.ifEmpty { null }
            }
        }
        val durations = questions.indices.map { i ->
            parts.getOrElse(5) { "" }.split(",").getOrNull(i)?.toLongOrNull()?.coerceAtLeast(0) ?: 0L
        }
        return Session(questions, answers, index, parts[2] == "1", scratch, durations)
    }
}
