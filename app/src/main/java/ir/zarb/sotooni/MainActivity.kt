package ir.zarb.sotooni

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    // زمان‌سنج فقط وقتی برنامه روی صفحه است کار می‌کند
    private var active by mutableStateOf(false)

    override fun onResume() { super.onResume(); active = true }
    override fun onPause() { active = false; super.onPause() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent { App(store, active) }
    }
}
