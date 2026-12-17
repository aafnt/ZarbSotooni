package ir.zarb.sotooni

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.zarb.sotooni.core.Answers
import ir.zarb.sotooni.core.Line
import ir.zarb.sotooni.core.Mark
import ir.zarb.sotooni.core.Point
import ir.zarb.sotooni.core.Solution
import ir.zarb.sotooni.core.Stroke
import ir.zarb.sotooni.core.markCell
import ir.zarb.sotooni.core.markLine
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.drawscope.Stroke as Pen

enum class GridMode { EXAM, REVIEW, SOLUTION }

private val Green = Color(0xFFC8E6C9)
private val Red = Color(0xFFFFCDD2)
private val Gray = Color(0xFFDDDDDD)
private val Ink = Color(0xFF222222)
private val Blue = Color(0xFF1565C0)
private val rowTints = listOf(Color(0xFFBBDEFB), Color(0xFFFFE0B2), Color(0xFFE1BEE7), Color(0xFFB2EBF2))
private val totalTint = Color(0xFFFFF59D)
private val PenColor = Color(0xFF0A2A9C)   // آبی پررنگ خودکار
private val Hint = Color(0xFF2E7D32)       // پاسخ صحیح نمایشی

// ارتفاع‌ها بر حسب اندازه خانه
private const val GAP = 0.5f      // فضای خالی برای نوشتن دستی نقلی‌ها
private const val NUMBER = 0.85f
private const val RULE = 0.12f
private const val SIDE = 3.8f     // ستون پاسخ درست در حالت تصحیح

private fun gridHeight(s: Solution): Float =
    GAP + 2 * NUMBER + RULE + s.partials.size * (GAP + 1f) + if (s.total != null) RULE + GAP + 1f else 0f

/**
 * جدول ضرب و لایه چرک‌نویس. اندازه خانه‌ها با فضای موجود تنظیم می‌شود و صفحه اسکرول ندارد.
 * نوشتن دستی از هر جایی بیرون از خانه‌ها آغاز می‌شود؛ لمس خانه برای تایپ است.
 */
@Composable
fun WorkArea(
    solution: Solution,
    answers: Answers,
    mode: GridMode,
    strokes: List<Stroke>,
    modifier: Modifier = Modifier,
    selected: String? = null,
    onTap: (String) -> Unit = {},
    onStroke: ((Stroke) -> Unit)? = null
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.clipToBounds()) {
            val columns = solution.columns + 1
            var left = 0f
            var top = 0f
            var right = columns + if (mode == GridMode.EXAM) 0f else SIDE
            var bottom = gridHeight(solution)
            // در مرور، نوشته‌های بیرون از جدول هم باید دیده شوند
            if (mode != GridMode.EXAM) strokes.flatten().forEach {
                left = minOf(left, it.x - 0.1f); top = minOf(top, it.y - 0.1f)
                right = maxOf(right, it.x + 0.1f); bottom = maxOf(bottom, it.y + 0.1f)
            }
            val cell = minOf(maxWidth / (right - left + 0.3f), maxHeight / (bottom - top + 0.1f), 96.dp)
            val originX: Dp = (maxWidth - cell * (right - left)) / 2 - cell * left
            val originY: Dp = (maxHeight - cell * (bottom - top)) / 2 - cell * top
            val density = LocalDensity.current
            val cellPx = with(density) { cell.toPx() }
            val origin = with(density) { Offset(originX.toPx(), originY.toPx()) }

            var current by remember { mutableStateOf<Stroke>(emptyList()) }
            val save by rememberUpdatedState(onStroke)
            var touch = Modifier.fillMaxSize()
            if (onStroke != null) touch = touch.pointerInput(cellPx, origin) {
                fun unit(p: Offset) = Point((p.x - origin.x) / cellPx, (p.y - origin.y) / cellPx)
                awaitEachGesture {
                    // لمس خانه‌ها پیش‌تر مصرف شده و اینجا نمی‌رسد
                    val down = awaitFirstDown()
                    down.consume()
                    var points = listOf(unit(down.position))
                    current = points
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        points = points + unit(change.position)
                        current = points
                        change.consume()
                    }
                    save?.invoke(points)
                    current = emptyList()
                }
            }

            Box(touch) {
                Box(
                    Modifier.align(AbsoluteAlignment.TopLeft)
                        .absoluteOffset { IntOffset(origin.x.roundToInt(), origin.y.roundToInt()) }
                        .wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true)
                ) {
                    Grid(solution, cell, answers, mode, selected, onTap)
                }
                Canvas(Modifier.fillMaxSize()) {
                    if (mode != GridMode.SOLUTION) {
                        strokes.forEach { ink(it, origin, cellPx) }
                        ink(current, origin, cellPx)
                    }
                }
            }
        }
    }
}

private fun DrawScope.ink(stroke: Stroke, origin: Offset, cell: Float) {
    if (stroke.isEmpty()) return
    val points = stroke.map { Offset(origin.x + it.x * cell, origin.y + it.y * cell) }
    val width = cell * 0.055f
    if (points.size == 1) {
        drawCircle(PenColor, width, points[0])
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(path, PenColor, style = Pen(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun Grid(
    solution: Solution, cell: Dp, answers: Answers, mode: GridMode,
    selected: String?, onTap: (String) -> Unit
) {
    val columns = solution.columns
    val width = cell * (columns + 1)
    Column {
        Box(Modifier.height(cell * GAP))
        NumberRow(solution.question.a, "", columns, cell)
        NumberRow(solution.question.b, "×", columns, cell)
        Rule(width, cell)
        solution.partials.forEachIndexed { i, line ->
            val sign = if (i > 0 && i == solution.partials.lastIndex) "+" else ""
            LineRows(line, sign, columns, cell, answers, mode, selected, rowTints[i % rowTints.size], onTap)
        }
        solution.total?.let {
            Rule(width, cell)
            LineRows(it, "", columns, cell, answers, mode, selected, totalTint, onTap)
        }
    }
}

@Composable
private fun Rule(width: Dp, cell: Dp) {
    Box(Modifier.size(width, cell * RULE), Alignment.Center) {
        Box(Modifier.width(width).height(3.dp).background(Ink))
    }
}

@Composable
private fun NumberRow(number: Int, sign: String, columns: Int, cell: Dp) {
    val digits = number.toString().reversed()
    Row {
        Label(sign, cell, cell * NUMBER, 0.7f)
        for (col in columns - 1 downTo 0) {
            Label(digits.getOrNull(col)?.let { fa(it) } ?: "", cell, cell * NUMBER, 0.7f)
        }
    }
}

@Composable
private fun Label(text: String, width: Dp, height: Dp, scale: Float, color: Color = Ink) {
    val size = with(LocalDensity.current) { (minOf(width, height) * scale).toSp() }
    Box(Modifier.size(width, height), Alignment.Center) {
        Text(
            text, fontSize = size, lineHeight = size, fontFamily = vazir,
            fontWeight = FontWeight.Bold, color = color, maxLines = 1, softWrap = false
        )
    }
}

@Composable
private fun LineRows(
    line: Line, sign: String, columns: Int, cell: Dp, answers: Answers,
    mode: GridMode, selected: String?, tint: Color, onTap: (String) -> Unit
) {
    // فاصله خالی؛ فقط در «پاسخ صحیح» نقلی‌ها در آن نشان داده می‌شوند
    Row(Modifier.height(cell * GAP)) {
        Box(Modifier.width(cell))
        if (mode == GridMode.SOLUTION) for (col in columns - 1 downTo 0) {
            Label(line.carries[col]?.let { fa(it) } ?: "", cell, cell * GAP, 0.8f, Hint)
        }
    }
    Row {
        Label(sign, cell, cell, 0.65f)
        for (col in columns - 1 downTo 0) {
            Box(Modifier.size(cell), Alignment.Center) {
                line.digits.getOrNull(col)?.let {
                    val key = line.digitKey(col)
                    Cell(answers[key], it, cell * 0.9f, mode, key == selected, tint) { onTap(key) }
                }
            }
        }
        // پاسخ درست کنار ردیف غلط یا ناقص
        if (mode == GridMode.REVIEW && markLine(line, answers) != Mark.CORRECT) {
            Box(Modifier.size(cell * SIDE, cell), Alignment.Center) {
                val size = with(LocalDensity.current) { (cell * 0.5f).toSp() }
                Text("✓ ${fa(line.value)}", fontSize = size, lineHeight = size, color = Hint,
                    fontFamily = vazir, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun Cell(
    entered: Int?, expected: Int, size: Dp, mode: GridMode, selected: Boolean, tint: Color, onClick: () -> Unit
) {
    val fill = when (mode) {
        GridMode.EXAM -> tint
        GridMode.SOLUTION -> Green
        GridMode.REVIEW -> when (markCell(entered, expected)) {
            Mark.CORRECT -> Green
            Mark.WRONG -> Red
            Mark.EMPTY -> Gray
        }
    }
    val shape = RoundedCornerShape(size * 0.25f)
    var modifier = Modifier.size(size)
        .background(fill, shape)
        .border(if (selected) 4.dp else 1.5.dp, if (selected) Blue else Color(0xFF777777), shape)
    if (mode == GridMode.EXAM) modifier = modifier.clickable(onClick = onClick)

    val shown = if (mode == GridMode.SOLUTION) expected else entered
    val font = with(LocalDensity.current) { (size * 0.6f).toSp() }
    Box(modifier, Alignment.Center) {
        if (shown != null) {
            Text(fa(shown), fontSize = font, lineHeight = font,
                color = if (mode == GridMode.SOLUTION) Ink else PenColor,
                fontFamily = vazir, fontWeight = FontWeight.Bold)
        }
    }
}
