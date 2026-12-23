package ch.benediktkoeppel.nightwatch

import android.content.Context
import android.graphics.Color
import androidx.core.content.edit

class Prefs(context: Context) {
    private val store = context.getSharedPreferences("nightwatch", Context.MODE_PRIVATE)

    var textColor: Int
        get() = store.getInt("textColor", DEFAULT_TEXT_COLOR)
        set(value) = store.edit { putInt("textColor", value) }

    var backgroundColor: Int
        get() = store.getInt("backgroundColor", Color.BLACK)
        set(value) = store.edit { putInt("backgroundColor", value) }

    var font: ClockFont
        get() = store.getString("font", null)
            ?.let { name -> ClockFont.entries.find { it.name == name } }
            ?: ClockFont.BOLD
        set(value) = store.edit { putString("font", value.name) }

    /** Overall brightness preference, from 0 (dimmest) to 1 (brightest). */
    var brightness: Float
        get() = store.getFloat("brightness", 0.3f)
        set(value) = store.edit { putFloat("brightness", value) }

    private companion object {
        const val DEFAULT_TEXT_COLOR = 0xFFB71C1C.toInt()
    }
}
