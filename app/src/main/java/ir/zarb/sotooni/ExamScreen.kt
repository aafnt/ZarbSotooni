package ir.zarb.sotooni

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.zarb.sotooni.core.Session
import ir.zarb.sotooni.core.solve
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private const val DOUBLE_TAP_MS = 350L

@Composable
fun ExamScreen(session: Session, active: Boolean, keypadColor: Color, onChange: (Session) -> Unit) {
    val latest by rememberUpdatedState(session)
    // از نمایش سؤال تا زدن «بعدی»؛ با خروج از برنامه متوقف می‌شود
    LaunchedEffect(session.index, active) {
        if (active) {
            var last = SystemClock.elapsedRealtime()
            while (true) {
                delay(1000)
                val now = SystemClock.elapsedRealtime()
                onChange(latest.withTime(now - last))
                last = now
            }
        }
    }
    var selected by remember { mutableStateOf<String?>(null) }
    var lastTap by remember { mutableLongStateOf(0L) }
    // جای صفحه‌کلید (پیکسل)؛ منفی یعنی جای پیش‌فرض: پایین چپ
    var padX by rememberSaveable { mutableFloatStateOf(-1f) }
    var padY by rememberSaveable { mutableFloatStateOf(-1f) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxX = with(density) { (maxWidth - 180.dp).toPx() }.coerceAtLeast(0f)
        val maxY = with(density) { (maxHeight - 250.dp).toPx() }.coerceAtLeast(0f)
        val x = if (padX < 0) 0f else padX.coerceAtMost(maxX)
        val y = if (padY < 0) maxY else padY.coerceAtMost(maxY)

        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { (session.index + 1f) / session.questions.size },
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(50)),
                    color = GreenButton, trackColor = Color(0x22000000)
                )
                Text("${fa(session.index + 1)} از ${fa(session.questions.size)}", fontSize = 18.sp)
            }
            val area = Modifier.weight(1f).fillMaxWidth()
            key(session.index) {
                val solution = remember { solve(session.questions[session.index]) }
                WorkArea(
                    solution, session.answers[session.index], GridMode.EXAM,
                    session.scratch[session.index], area, selected,
                    onTap = { cell ->
                        val now = SystemClock.elapsedRealtime()
                        if (cell == selected && now - lastTap < DOUBLE_TAP_MS) {
                            onChange(latest.withCell(cell, null))
                        }
                        selected = cell
                        lastTap = now
                    },
                    onStroke = { onChange(latest.withStroke(it)) }
                )
            }
            Row(
                Modifier.padding(8.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically
            ) {
                val hasInk = session.scratch[session.index].isNotEmpty()
                TextButton({ onChange(latest.undoStroke()) }, enabled = hasInk) {
                    Text("برگشت خط", fontSize = 20.sp)
                }
                TextButton({ onChange(latest.clearScratch()) }, enabled = hasInk) {
                    Text("پاک کردن دست‌نوشته", fontSize = 20.sp)
                }
                val last = session.index == session.questions.lastIndex
                BigButton(
                    if (last) "اتمام امتحان" else "بعدی",
                    color = if (last) OrangeButton else GreenButton
                ) {
                    selected = null
                    onChange(latest.next())
                }
            }
        }

        if (selected != null) FloatingKeypad(
            Modifier.align(AbsoluteAlignment.TopLeft)
                .absoluteOffset { IntOffset(x.roundToInt(), y.roundToInt()) },
            color = keypadColor,
            onDrag = {
                val fromX = if (padX < 0) 0f else padX.coerceAtMost(maxX)
                val fromY = if (padY < 0) maxY else padY.coerceAtMost(maxY)
                padX = (fromX + it.x).coerceIn(0f, maxX)
                padY = (fromY + it.y).coerceIn(0f, maxY)
            },
            onClose = { selected = null },
            onDigit = { d ->
                selected?.let { onChange(latest.withCell(it, d)) }
                lastTap = 0L
            }
        )
    }
}
