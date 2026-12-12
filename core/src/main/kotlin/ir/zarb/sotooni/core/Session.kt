package ir.zarb.sotooni.core

data class Session(
    val questions: List<Question>,
    val answers: List<Answers> = questions.map { emptyMap() },
    val index: Int = 0,
    val finished: Boolean = false
) {
    fun withCell(key: String, digit: Int?): Session {
        if (finished) return this
        val old = answers[index]
        val new = if (digit == null) old - key else old + (key to digit)
        return copy(answers = answers.mapIndexed { i, a -> if (i == index) new else a })
    }

    fun next(): Session =
        if (index < questions.lastIndex) copy(index = index + 1) else copy(finished = true)
}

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
        s.answers.joinToString("|") { a -> a.entries.joinToString(",") { "${it.key}=${it.value}" } }
    ).joinToString("\n")

    fun decodeSession(text: String): Session? {
        val parts = text.split("\n")
        if (parts.size != 4) return null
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
        return Session(questions, answers, index, parts[2] == "1")
    }
}
