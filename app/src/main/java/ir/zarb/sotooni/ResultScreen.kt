package ir.zarb.sotooni

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.zarb.sotooni.core.Session
import ir.zarb.sotooni.core.Status
import ir.zarb.sotooni.core.gradeQuestion
import ir.zarb.sotooni.core.report
import ir.zarb.sotooni.core.solve

private fun label(status: Status) = when (status) {
    Status.CORRECT -> "صحیح"
    Status.WRONG -> "دارای اشتباه"
    Status.INCOMPLETE -> "ناقص"
}

/** فقط خواندنی است و هیچ پاسخی را تغییر نمی‌دهد. */
@Composable
fun ResultScreen(session: Session, onHome: () -> Unit) {
    // -2: خلاصه نتیجه، -1: فهرست سؤال‌ها، ۰ به بعد: تصحیح یک سؤال
    var page by rememberSaveable { mutableIntStateOf(-2) }
    fun back() {
        when (page) {
            -2 -> onHome()
            -1 -> page = -2
            else -> page = -1
        }
    }
    BackHandler { back() }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when {
            page == -2 -> Summary(session, onList = { page = -1 }, onHome = onHome)
            page == -1 -> {
                LazyColumn(Modifier.weight(1f).widthIn(max = 600.dp)) {
                    items(session.questions.size) { i ->
                        val q = session.questions[i]
                        Row(Modifier.fillMaxWidth().clickable { page = i }.padding(16.dp)) {
                            Text("${fa(i + 1)}.  ⁦${fa(q.a)} × ${fa(q.b)}⁩", fontSize = 26.sp,
                                modifier = Modifier.weight(1f))
                            Text(fmtTime(session.durations[i]), fontSize = 20.sp,
                                color = androidx.compose.ui.graphics.Color.Gray,
                                modifier = Modifier.padding(horizontal = 16.dp))
                            Text(label(gradeQuestion(solve(q), session.answers[i])), fontSize = 22.sp)
                        }
                        HorizontalDivider()
                    }
                }
                BigButton("بازگشت") { page = -2 }
            }
            else -> key(page) {
                val i = page
                val solution = solve(session.questions[i])
                var showSolution by remember { mutableStateOf(false) }
                Text(
                    "سؤال ${fa(i + 1)}:  \u2066${fa(solution.question.a)} × ${fa(solution.question.b)}\u2069" +
                        "  —  " + label(gradeQuestion(solution, session.answers[i])) +
                        "  —  " + fmtTime(session.durations[i]),
                    fontSize = 24.sp
                )
                WorkArea(
                    solution, session.answers[i],
                    if (showSolution) GridMode.SOLUTION else GridMode.REVIEW,
                    session.scratch[i], Modifier.weight(1f).fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    BigButton("قبلی", enabled = i > 0) { page = i - 1 }
                    TextButton({ page = -1 }) { Text("فهرست", fontSize = 20.sp) }
                    TextButton({ showSolution = !showSolution }) {
                        Text(if (showSolution) "پاسخ من" else "پاسخ صحیح", fontSize = 20.sp)
                    }
                    BigButton("بعدی", enabled = i < session.questions.lastIndex) { page = i + 1 }
                }
            }
        }
    }
}

@Composable
private fun Summary(session: Session, onList: () -> Unit, onHome: () -> Unit) {
    val r = remember(session) { report(session) }
    Column(
        Modifier.fillMaxSize(),
        Arrangement.spacedBy(10.dp, Alignment.CenterVertically), Alignment.CenterHorizontally
    ) {
        Text("نتیجه امتحان", fontSize = 30.sp)
        Text(
            "★".repeat(r.stars) + "☆".repeat(3 - r.stars), fontSize = 40.sp,
            color = androidx.compose.ui.graphics.Color(0xFFFFB300)
        )
        Text(
            when (r.stars) {
                3 -> "آفرین! عالی بود!"
                2 -> "خیلی خوب بود، ادامه بده!"
                1 -> "تلاش خوبی بود، دوباره امتحان کن!"
                else -> "اشکالی نداره، با تمرین بهتر می‌شی!"
            },
            fontSize = 24.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            Stats(
                "سؤالات درست" to fa(r.correct),
                "سؤالات غلط" to fa(r.wrong),
                "سؤالات انجام‌نشده" to fa(r.incomplete),
                "درصد موفقیت" to "${fa(r.percent)}٪"
            )
            Stats(
                "ردیف‌های صحیح" to fa(r.linesCorrect),
                "ردیف‌های غلط" to fa(r.linesWrong),
                "ردیف‌های انجام‌نشده" to fa(r.linesEmpty),
                "زمان کل" to fmtTime(session.durations.sum())
            )
        }
        BigButton("مشاهده پاسخ‌ها", color = GreenButton, onClick = onList)
        BigButton("بازگشت به صفحه اصلی", onClick = onHome)
    }
}

@Composable
private fun Stats(vararg items: Pair<String, String>) {
    Column(Modifier.width(260.dp)) {
        items.forEach { (name, value) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontSize = 20.sp, modifier = Modifier.weight(1f))
                Text(value, fontSize = 24.sp)
            }
        }
    }
}
