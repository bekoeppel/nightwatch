package ch.benediktkoeppel.nightwatch

import android.content.Context
import android.graphics.Color
import androidx.core.content.edit

class Prefs(context: Context) {
    private val store = context.getSharedPreferences("nightwatch", Context.MODE_PRIVATE)

    var textColor: Int
        get() = store.getInt("textColor", Color.RED)
        set(value) = store.edit { putInt("textColor", value) }

    var backgroundColor: Int
        get() = store.getInt("backgroundColor", Color.BLACK)
        set(value) = store.edit { putInt("backgroundColor", value) }

    /** Overall brightness preference, from 0 (dimmest) to 1 (brightest). */
    var brightness: Float
        get() = store.getFloat("brightness", 0.3f)
        set(value) = store.edit { putFloat("brightness", value) }
}
