package ir.zarb.sotooni

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.zarb.sotooni.core.Answers
import ir.zarb.sotooni.core.Line
import ir.zarb.sotooni.core.Mark
import ir.zarb.sotooni.core.Solution
import ir.zarb.sotooni.core.markCell
import ir.zarb.sotooni.core.markLine

enum class GridMode { EXAM, REVIEW, SOLUTION }

private val Green = Color(0xFFC8E6C9)
private val Red = Color(0xFFFFCDD2)
private val Gray = Color(0xFFDDDDDD)
private val Ink = Color(0xFF222222)
private val Blue = Color(0xFF1565C0)

/**
 * جدول ضرب ستونی. ستون‌ها همیشه چپ‌به‌راست‌اند (یکان در سمت راست).
 * در حالت REVIEW و SOLUTION خانه‌ها قابل تغییر نیستند.
 */
@Composable
fun MultiplicationGrid(
    solution: Solution,
    answers: Answers,
    mode: GridMode,
    selected: String? = null,
    onTap: (String) -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = solution.columns
            val cell = minOf(68.dp, maxOf(36.dp, (maxWidth - 16.dp) / (columns + 1)))
            val width = cell * (columns + 1)
            Column(
                Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {
                NumberRow(solution.question.a, "", columns, cell)
                NumberRow(solution.question.b, "×", columns, cell)
                Rule(width)
                solution.partials.forEachIndexed { i, line ->
                    val sign = if (i > 0 && i == solution.partials.lastIndex) "+" else ""
                    LineRows(line, sign, columns, cell, answers, mode, selected, onTap)
                }
                solution.total?.let {
                    Rule(width)
                    LineRows(it, "", columns, cell, answers, mode, selected, onTap)
                }
            }
        }
    }
}

@Composable
private fun Rule(width: Dp) {
    Box(Modifier.padding(vertical = 4.dp).width(width).height(3.dp).background(Ink))
}

@Composable
private fun NumberRow(number: Int, sign: String, columns: Int, cell: Dp) {
    val digits = number.toString().reversed()
    Row {
        Label(sign, cell, cell, 0.7f)
        for (col in columns - 1 downTo 0) {
            Label(digits.getOrNull(col)?.let { fa(it) } ?: "", cell, cell, 0.7f)
        }
    }
}

@Composable
private fun Label(text: String, width: Dp, height: Dp, scale: Float, color: Color = Ink) {
    val size = with(LocalDensity.current) { (minOf(width, height) * scale).toSp() }
    Box(Modifier.size(width, height), Alignment.Center) {
        Text(text, fontSize = size, lineHeight = size, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun LineRows(
    line: Line, sign: String, columns: Int, cell: Dp, answers: Answers,
    mode: GridMode, selected: String?, onTap: (String) -> Unit
) {
    val small = cell * 0.6f
    if (line.carries.isNotEmpty()) Row {
        Label("نقلی", cell, small, 0.45f, Color.Gray)
        for (col in columns - 1 downTo 0) {
            Box(Modifier.size(cell, small), Alignment.Center) {
                line.carries[col]?.let {
                    val key = line.carryKey(col)
                    Cell(answers[key], it, small - 2.dp, mode, key == selected) { onTap(key) }
                }
            }
        }
    }
    Row {
        Label(sign, cell, cell, 0.7f)
        for (col in columns - 1 downTo 0) {
            Box(Modifier.size(cell), Alignment.Center) {
                line.digits.getOrNull(col)?.let {
                    val key = line.digitKey(col)
                    Cell(answers[key], it, cell - 6.dp, mode, key == selected) { onTap(key) }
                }
            }
        }
    }
    // پاسخ درست زیر ردیف غلط یا ناقص
    if (mode == GridMode.REVIEW && markLine(line, answers) != Mark.CORRECT) Row {
        Label("✓", cell, small, 0.6f, Blue)
        for (col in columns - 1 downTo 0) {
            Label(line.digits.getOrNull(col)?.let { fa(it) } ?: "", cell, small, 0.75f, Blue)
        }
    }
}

@Composable
private fun Cell(
    entered: Int?, expected: Int, size: Dp, mode: GridMode, selected: Boolean, onClick: () -> Unit
) {
    val mark = markCell(entered, expected)
    val fill = when (mode) {
        GridMode.EXAM -> Color.White
        GridMode.SOLUTION -> Green
        GridMode.REVIEW -> when (mark) {
            Mark.CORRECT -> Green
            Mark.WRONG -> Red
            Mark.EMPTY -> Gray
        }
    }
    val shape = RoundedCornerShape(6.dp)
    var modifier = Modifier.size(size)
        .background(fill, shape)
        .border(if (selected) 4.dp else 1.5.dp, if (selected) Blue else Color(0xFF777777), shape)
    if (mode == GridMode.EXAM) modifier = modifier.clickable(onClick = onClick)

    val shown = if (mode == GridMode.SOLUTION) expected else entered
    val font = with(LocalDensity.current) { (size * 0.65f).toSp() }
    Box(modifier, Alignment.Center) {
        if (shown != null) {
            Text(fa(shown), fontSize = font, lineHeight = font, color = Ink, fontWeight = FontWeight.Bold)
        }
        // تصحیح رقم نقلی: مقدار درست در گوشه خانه
        if (mode == GridMode.REVIEW && mark != Mark.CORRECT) {
            val tiny = with(LocalDensity.current) { (size * 0.3f).toSp() }
            Text(fa(expected), fontSize = tiny, lineHeight = tiny, color = Blue,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 2.dp))
        }
    }
}
