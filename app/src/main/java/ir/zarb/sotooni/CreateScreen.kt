package ir.zarb.sotooni

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.zarb.sotooni.core.Codec
import ir.zarb.sotooni.core.MAX_QUESTIONS
import ir.zarb.sotooni.core.Question

/** ارقام فارسی، عربی و انگلیسی پذیرفته و استاندارد می‌شوند؛ حداکثر ۴ رقم */
private fun clean(text: String): String =
    text.mapNotNull { c -> Character.digit(c, 10).takeIf { it >= 0 } }.take(4).joinToString("")

@Composable
fun CreateScreen(initial: List<Question>, onBack: () -> Unit, onSave: (List<Question>) -> Unit) {
    var draft by rememberSaveable { mutableStateOf(Codec.encodeQuestions(initial)) }
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableIntStateOf(-1) }
    val list = Codec.decodeQuestions(draft)

    fun setList(new: List<Question>) { draft = Codec.encodeQuestions(new) }
    fun reset() { a = ""; b = ""; editing = -1 }

    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxSize().imePadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.widthIn(max = 700.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            NumberField("عدد اول", a, Modifier.weight(1f)) { a = it }
            Text("×", fontSize = 32.sp)
            NumberField("عدد دوم", b, Modifier.weight(1f)) { b = it }
            BigButton(
                if (editing >= 0) "ثبت" else "افزودن",
                enabled = a.isNotEmpty() && b.isNotEmpty() && (editing >= 0 || list.size < MAX_QUESTIONS)
            ) {
                val q = Question(clean(a).toInt(), clean(b).toInt())
                setList(if (editing >= 0) list.mapIndexed { i, old -> if (i == editing) q else old } else list + q)
                reset()
            }
        }
        Text("${fa(list.size)} از ${fa(MAX_QUESTIONS)} سؤال", fontSize = 18.sp, modifier = Modifier.padding(8.dp))
        LazyColumn(Modifier.weight(1f).widthIn(max = 700.dp)) {
            itemsIndexed(list) { i, q ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("${fa(i + 1)}.", fontSize = 22.sp)
                    // عبارت ضرب چپ‌به‌راست نمایش داده می‌شود
                    Text("⁦${fa(q.a)} × ${fa(q.b)}⁩", fontSize = 28.sp,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp))
                    TextButton({ editing = i; a = q.a.toString(); b = q.b.toString() }) { Text("ویرایش", fontSize = 18.sp) }
                    TextButton({ setList(list.filterIndexed { j, _ -> j != i }); reset() }) { Text("حذف", fontSize = 18.sp) }
                }
                HorizontalDivider()
            }
        }
        BigButton("ذخیره", Modifier.padding(top = 8.dp)) { onSave(list) }
    }
}

@Composable
private fun NumberField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = fa(value),
        onValueChange = { onChange(clean(it)) },
        label = { Text(label) },
        textStyle = LocalTextStyle.current.copy(fontSize = 28.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}
