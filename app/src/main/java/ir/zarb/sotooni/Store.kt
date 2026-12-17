package ir.zarb.sotooni

import android.content.Context
import ir.zarb.sotooni.core.Codec
import ir.zarb.sotooni.core.Question
import ir.zarb.sotooni.core.Session

/** ذخیره‌سازی در حافظه داخلی برنامه */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("zarb", Context.MODE_PRIVATE)

    var color: Int
        get() = prefs.getInt("color", 0)
        set(v) = prefs.edit().putInt("color", v).apply()

    var keypadColor: Int
        get() = prefs.getInt("keypad", 0)
        set(v) = prefs.edit().putInt("keypad", v).apply()

    var questions: List<Question>
        get() = Codec.decodeQuestions(prefs.getString("questions", "").orEmpty())
        set(v) = prefs.edit().putString("questions", Codec.encodeQuestions(v)).apply()

    var session: Session?
        get() = prefs.getString("session", null)?.let(Codec::decodeSession)
        set(v) {
            val e = prefs.edit()
            if (v == null) e.remove("session") else e.putString("session", Codec.encodeSession(v))
            e.apply()
        }
}
