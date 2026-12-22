package ch.benediktkoeppel.nightwatch

import kotlin.math.log10

/**
 * Turns room light into a display level from 0 to 1. The lower part of that range keeps the
 * screen at its minimum and darkens the drawn colors instead, to go dimmer than Android allows.
 */
object Brightness {
    private const val BRIGHT_ROOM_LUX = 1000f
    private const val EXTRA_DIM_BELOW = 0.3f
    private const val DARKEST_COLOR_SCALE = 0.2f

    fun level(lux: Float, setting: Float): Float {
        // Perceived brightness is roughly logarithmic.
        val room = log10(1 + lux.coerceAtLeast(0f)) / log10(1 + BRIGHT_ROOM_LUX)
        return (0.4f * setting + room * (0.6f + 0.8f * setting)).coerceIn(0f, 1f)
    }

    /** Value for WindowManager.LayoutParams.screenBrightness. */
    fun window(level: Float): Float {
        val x = ((level - EXTRA_DIM_BELOW) / (1 - EXTRA_DIM_BELOW)).coerceIn(0f, 1f)
        return x * x
    }

    /** Factor to multiply the drawn colors with. */
    fun colorScale(level: Float): Float {
        val x = (level / EXTRA_DIM_BELOW).coerceIn(0f, 1f)
        return DARKEST_COLOR_SCALE + (1 - DARKEST_COLOR_SCALE) * x
    }
}
