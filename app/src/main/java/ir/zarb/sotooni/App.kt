package ir.zarb.sotooni

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.zarb.sotooni.core.Session

private val backgrounds = listOf(
    "سفید" to Color(0xFFFFFFFF),
    "صورتی" to Color(0xFFFFF0F5),
    "آبی" to Color(0xFFEFF7FF),
    "سبز" to Color(0xFFF0FAF0),
    "هلویی" to Color(0xFFFFF3EA),
    "بنفش" to Color(0xFFF6F0FF)
)

@Composable
fun App(store: Store, active: Boolean) {
    var color by remember { mutableIntStateOf(store.color) }
    var padColor by remember { mutableIntStateOf(store.keypadColor) }
    var questions by remember { mutableStateOf(store.questions) }
    var session by remember { mutableStateOf(store.session) }
    // پس از خروج ناخواسته، امتحان یا نتیجه دوباره نمایش داده می‌شود
    var screen by rememberSaveable { mutableStateOf(if (session != null) "exam" else "home") }

    fun update(s: Session?) {
        session = s
        store.session = s
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFF3F6FB5)),
        typography = vazirTypography
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val background = backgrounds.getOrElse(color) { backgrounds[0] }.second
            Box(Modifier.fillMaxSize().background(background).safeDrawingPadding()) {
                val current = session
                when {
                    screen == "create" -> CreateScreen(
                        initial = questions,
                        onBack = { screen = "home" },
                        onSave = {
                            // تغییر سؤال‌ها امتحان نیمه‌تمام قبلی را باطل می‌کند
                            if (it != questions) update(null)
                            questions = it
                            store.questions = it
                            screen = "home"
                        }
                    )
                    screen == "exam" && current != null && !current.finished -> {
                        BackHandler { screen = "home" }
                        ExamScreen(current, active, keypadThemes.getOrElse(padColor) { keypadThemes[0] }.second) { update(it) }
                    }
                    screen == "exam" && current != null -> {
                        val goHome = { update(null); screen = "home" }
                        ResultScreen(current, goHome)
                    }
                    else -> HomeScreen(
                        canStart = questions.isNotEmpty(),
                        keypadColor = padColor,
                        onColor = { color = it; store.color = it },
                        onKeypadColor = { padColor = it; store.keypadColor = it },
                        onCreate = { screen = "create" },
                        onStart = {
                            if (session?.finished != false) update(Session(questions))
                            screen = "exam"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    canStart: Boolean, keypadColor: Int,
    onColor: (Int) -> Unit, onKeypadColor: (Int) -> Unit, onCreate: () -> Unit, onStart: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("") }   // "": منوی اصلی، bg: رنگ پس‌زمینه، pad: رنگ صفحه‌کلید
    Box(Modifier.fillMaxSize().padding(16.dp)) {
        Box(Modifier.align(Alignment.TopStart)) {
            TextButton({ menu = true; page = "" }) { Text("☰", fontSize = 36.sp) }
            DropdownMenu(menu, { menu = false }) {
                when (page) {
                    "" -> {
                        MenuItem("انتخاب رنگ پس‌زمینه") { page = "bg" }
                        MenuItem("رنگ صفحه‌کلید") { page = "pad" }
                        MenuItem("ایجاد امتحان") { menu = false; onCreate() }
                        MenuItem("شروع امتحان", canStart) { menu = false; onStart() }
                    }
                    "bg" -> {
                        backgrounds.forEachIndexed { i, (name, value) -> Swatch(name, value) { onColor(i) } }
                        MenuItem("بازگشت") { page = "" }
                    }
                    else -> {
                        keypadThemes.forEachIndexed { i, (name, value) ->
                            Swatch(if (i == keypadColor) "$name ✓" else name, value) { onKeypadColor(i) }
                        }
                        MenuItem("بازگشت") { page = "" }
                    }
                }
            }
        }
    }
}

@Composable
private fun Swatch(name: String, value: Color, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(name, fontSize = 22.sp) },
        leadingIcon = {
            Box(Modifier.size(32.dp).background(Color.Gray, CircleShape).padding(1.dp).background(value, CircleShape))
        },
        onClick = onClick
    )
}

@Composable
private fun MenuItem(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text, fontSize = 22.sp) }, onClick = onClick, enabled = enabled)
}
