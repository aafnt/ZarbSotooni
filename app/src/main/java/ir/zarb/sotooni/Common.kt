package ir.zarb.sotooni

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
fun BigButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick, modifier, enabled) {
        Text(text, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))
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
    modifier: Modifier, onDrag: (Offset) -> Unit, onClose: () -> Unit, onDigit: (Int) -> Unit
) {
    val drag by rememberUpdatedState(onDrag)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(modifier.width(180.dp), RoundedCornerShape(14.dp), shadowElevation = 8.dp) {
            Column(
                Modifier.padding(6.dp), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.weight(1f).height(36.dp).pointerInput(Unit) {
                            detectDragGestures { change, amount -> change.consume(); drag(amount) }
                        },
                        Alignment.Center
                    ) { Text("☰", fontSize = 20.sp, color = Color.Gray) }
                    TextButton(onClose, Modifier.size(44.dp, 36.dp), contentPadding = PaddingValues(0.dp)) {
                        Text("✕", fontSize = 20.sp)
                    }
                }
                listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(0)).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { d ->
                            Button(
                                { onDigit(d) }, Modifier.size(52.dp, 44.dp),
                                shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(0.dp)
                            ) { Text(fa(d), fontSize = 24.sp) }
                        }
                    }
                }
            }
        }
    }
}
