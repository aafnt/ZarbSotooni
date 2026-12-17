package ir.zarb.sotooni.core

enum class Mark { CORRECT, WRONG, EMPTY }
enum class Status { CORRECT, WRONG, INCOMPLETE }

/** پاسخ‌های یک سؤال: کلید خانه به رقم واردشده */
typealias Answers = Map<String, Int>

fun markCell(entered: Int?, expected: Int): Mark = when (entered) {
    null -> Mark.EMPTY
    expected -> Mark.CORRECT
    else -> Mark.WRONG
}

/** وضعیت ارقام یک ردیف: ردیف ناقص، انجام‌نشده است. */
fun markLine(line: Line, answers: Answers): Mark {
    val marks = line.digits.indices.map { markCell(answers[line.digitKey(it)], line.digits[it]) }
    return when {
        Mark.EMPTY in marks -> Mark.EMPTY
        Mark.WRONG in marks -> Mark.WRONG
        else -> Mark.CORRECT
    }
}

fun gradeQuestion(solution: Solution, answers: Answers): Status {
    // نقلی‌ها در چرک‌نویس نوشته می‌شوند و نمره ندارند
    val marks = solution.lines.flatMap { line ->
        line.digits.indices.map { markCell(answers[line.digitKey(it)], line.digits[it]) }
    }
    return when {
        Mark.WRONG in marks -> Status.WRONG
        Mark.EMPTY in marks -> Status.INCOMPLETE
        else -> Status.CORRECT
    }
}

data class Report(
    val correct: Int, val wrong: Int, val incomplete: Int,
    val linesCorrect: Int, val linesWrong: Int, val linesEmpty: Int
) {
    val total: Int get() = correct + wrong + incomplete
    val percent: Int get() = if (total == 0) 0 else (correct * 100 + total / 2) / total
    /** ۰ تا ۳ ستاره بر اساس درصد موفقیت */
    val stars: Int get() = when {
        percent >= 90 -> 3
        percent >= 60 -> 2
        percent >= 30 -> 1
        else -> 0
    }
}

fun report(session: Session): Report {
    val solutions = session.questions.map(::solve)
    val statuses = solutions.mapIndexed { i, s -> gradeQuestion(s, session.answers[i]) }
    val lines = solutions.flatMapIndexed { i, s -> s.lines.map { markLine(it, session.answers[i]) } }
    return Report(
        statuses.count { it == Status.CORRECT },
        statuses.count { it == Status.WRONG },
        statuses.count { it == Status.INCOMPLETE },
        lines.count { it == Mark.CORRECT },
        lines.count { it == Mark.WRONG },
        lines.count { it == Mark.EMPTY }
    )
}
