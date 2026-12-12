package ir.zarb.sotooni

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.zarb.sotooni.core.Session
import ir.zarb.sotooni.core.solve

private const val DOUBLE_TAP_MS = 350L

@Composable
fun ExamScreen(session: Session, onChange: (Session) -> Unit) {
    // با تغییر سؤال، خانه انتخاب‌شده و صفحه‌کلید پاک می‌شوند
    key(session.index) {
        val solution = remember { solve(session.questions[session.index]) }
        var selected by remember { mutableStateOf<String?>(null) }
        var lastTap by remember { mutableLongStateOf(0L) }
        val latest by rememberUpdatedState(session)

        fun tap(cell: String) {
            val now = SystemClock.elapsedRealtime()
            if (cell == selected && now - lastTap < DOUBLE_TAP_MS) onChange(latest.withCell(cell, null))
            selected = cell
            lastTap = now
        }
        val type: (Int) -> Unit = { d ->
            selected?.let { onChange(latest.withCell(it, d)) }
            lastTap = 0L
        }

        val problem: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp)) {
                    MultiplicationGrid(solution, session.answers[session.index], GridMode.EXAM, selected, ::tap)
                }
                BigButton(
                    if (session.index == session.questions.lastIndex) "اتمام امتحان" else "بعدی",
                    Modifier.padding(12.dp)
                ) { onChange(latest.next()) }
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterVertically) {
                    problem(Modifier.weight(1f))
                    Box(Modifier.width(280.dp)) { if (selected != null) Keypad(onDigit = type) }
                }
            } else {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    problem(Modifier.weight(1f).fillMaxWidth())
                    Box(Modifier.height(300.dp)) { if (selected != null) Keypad(onDigit = type) }
                }
            }
        }
    }
}
