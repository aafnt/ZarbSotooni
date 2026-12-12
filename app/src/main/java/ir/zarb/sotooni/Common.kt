package ir.zarb.sotooni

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

/** صفحه‌کلید عددی؛ فقط ارقام ۰ تا ۹ */
@Composable
fun Keypad(modifier: Modifier = Modifier, onDigit: (Int) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.padding(8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(0)).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { d ->
                        Button({ onDigit(d) }, Modifier.size(80.dp, 64.dp)) { Text(fa(d), fontSize = 32.sp) }
                    }
                }
            }
        }
    }
}
