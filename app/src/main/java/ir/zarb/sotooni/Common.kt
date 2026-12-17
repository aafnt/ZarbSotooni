package ir.zarb.sotooni

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.material3.Typography
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun fa(value: Any): String = value.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

@Composable
fun BigButton(
    text: String, modifier: Modifier = Modifier, enabled: Boolean = true,
    color: Color = ButtonBlue, onClick: () -> Unit
) {
    Button(
        onClick, modifier, enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))
    }
}

val ButtonBlue = Color(0xFF3F6FB5)
val GreenButton = Color(0xFF43A047)
val OrangeButton = Color(0xFFFB8C00)

/** تم‌های رنگی صفحه‌کلید مجازی */
val keypadThemes = listOf(
    "آبی" to Color(0xFF3F6FB5),
    "سبز" to Color(0xFF43A047),
    "نارنجی" to Color(0xFFFB8C00),
    "بنفش" to Color(0xFF8E24AA),
    "صورتی" to Color(0xFFEC407A),
    "فیروزه‌ای" to Color(0xFF00ACC1)
)

fun fmtTime(ms: Long): String {
    val s = (ms + 500) / 1000
    val m = s / 60
    val r = s % 60
    return when {
        m == 0L -> "${fa(r)} ثانیه"
        r == 0L -> "${fa(m)} دقیقه"
        else -> "${fa(m)} دقیقه و ${fa(r)} ثانیه"
    }
}

val vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val vazirTypography = Typography().run {
    copy(
        bodyLarge = bodyLarge.copy(fontFamily = vazir),
        bodyMedium = bodyMedium.copy(fontFamily = vazir),
        bodySmall = bodySmall.copy(fontFamily = vazir),
        labelLarge = labelLarge.copy(fontFamily = vazir),
        labelMedium = labelMedium.copy(fontFamily = vazir),
        titleMedium = titleMedium.copy(fontFamily = vazir)
    )
}

/** صفحه‌کلید عددی شناور: با نوار بالا جابه‌جا و با ✕ بسته می‌شود. */
@Composable
fun FloatingKeypad(
    modifier: Modifier, color: Color, onDrag: (Offset) -> Unit, onClose: () -> Unit, onDigit: (Int) -> Unit
) {
    val drag by rememberUpdatedState(onDrag)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(modifier.width(180.dp), RoundedCornerShape(18.dp), shadowElevation = 8.dp, border = BorderStroke(3.dp, color)) {
            Column(
                Modifier.padding(6.dp), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.weight(1f).height(36.dp).pointerInput(Unit) {
                            detectDragGestures { change, amount -> change.consume(); drag(amount) }
                        },
                        Alignment.Center
                    ) { Text("☰", fontSize = 20.sp, color = color) }
                    TextButton(onClose, Modifier.size(44.dp, 36.dp), contentPadding = PaddingValues(0.dp)) {
                        Text("✕", fontSize = 20.sp)
                    }
                }
                listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(0)).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { d ->
                            Button(
                                { onDigit(d) }, Modifier.size(52.dp, 44.dp),
                                shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = color)
                            ) { Text(fa(d), fontSize = 24.sp) }
                        }
                    }
                }
            }
        }
    }
}
