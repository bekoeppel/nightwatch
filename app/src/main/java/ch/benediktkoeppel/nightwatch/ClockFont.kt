package ch.benediktkoeppel.nightwatch

import android.graphics.Typeface
import androidx.annotation.StringRes

/** Fonts that come with Android, so that none have to be bundled. */
enum class ClockFont(@StringRes val label: Int, family: String, style: Int = Typeface.NORMAL) {
    BOLD(R.string.font_bold, "sans-serif", Typeface.BOLD),
    REGULAR(R.string.font_regular, "sans-serif"),
    LIGHT(R.string.font_light, "sans-serif-light"),
    THIN(R.string.font_thin, "sans-serif-thin"),
    CONDENSED(R.string.font_condensed, "sans-serif-condensed", Typeface.BOLD),
    SERIF(R.string.font_serif, "serif", Typeface.BOLD),
    MONOSPACE(R.string.font_monospace, "monospace"),
    HANDWRITTEN(R.string.font_handwritten, "casual");

    val typeface: Typeface by lazy { Typeface.create(family, style) }
}
