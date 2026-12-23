package ch.benediktkoeppel.nightwatch

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.OrientationEventListener
import android.view.View
import android.view.Window
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Draws the time as large as fits, always along the longer side of the view.
 *
 * With a [hostWindow] it also adapts to the room light and controls that window's brightness.
 * Without one it is a plain preview at full brightness.
 */
class ClockView(context: Context, private val hostWindow: Window? = null) :
    View(context), SensorEventListener {

    private val prefs = Prefs(context)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val digitBounds = Rect()
    private val format = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val lightSensor = sensors.getDefaultSensor(Sensor.TYPE_LIGHT)

    private var time = LocalTime.now()
    private var running = false
    private var level = 1f
    private var targetLevel = 1f
    private var hasReading = false

    /** How far the phone is turned from its natural position, in degrees, or null if unknown. */
    private var deviceOrientation: Int? = null
    private var portraitRotation = 90f

    private val orientationListener = object : OrientationEventListener(context) {
        override fun onOrientationChanged(orientation: Int) {
            if (orientation == ORIENTATION_UNKNOWN) return
            deviceOrientation = orientation
            val previous = portraitRotation
            if (updatePortraitRotation() != previous) invalidate()
        }
    }

    /**
     * Finds the upright direction when the system keeps the view in portrait, as it may do for
     * screensavers. Also called when drawing, since the display can rotate while the phone is still.
     */
    private fun updatePortraitRotation(): Float {
        val orientation = deviceOrientation ?: return portraitRotation
        when ((orientation + (display?.rotation ?: 0) * 90) % 360) {
            in 45..135 -> portraitRotation = -90f
            in 225..315 -> portraitRotation = 90f
        }
        return portraitRotation
    }

    private val tick = object : Runnable {
        override fun run() {
            time = LocalTime.now()
            contentDescription = time.format(format)
            invalidate()
            val msIntoMinute = time.second * 1000L + time.nano / 1_000_000
            postDelayed(this, 60_000 - msIntoMinute + 5)
        }
    }

    private val fade = object : Runnable {
        override fun run() {
            val difference = targetLevel - level
            if (abs(difference) < 0.005f) {
                applyLevel(targetLevel)
            } else {
                applyLevel(level + difference * 0.08f)
                postDelayed(this, 50)
            }
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) start() else stop()
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    private fun start() {
        if (running) return
        running = true
        tick.run()
        if (hostWindow == null) return
        orientationListener.enable()
        // Start dark, so that the first frame never lights up the room.
        hasReading = false
        applyLevel(Brightness.level(0f, prefs.brightness))
        targetLevel = level
        if (lightSensor != null) {
            sensors.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun stop() {
        if (!running) return
        running = false
        removeCallbacks(tick)
        removeCallbacks(fade)
        orientationListener.disable()
        sensors.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val new = Brightness.level(event.values[0], prefs.brightness)
        // Ignore small changes, so that sensor noise doesn't make the clock flicker.
        if (hasReading && abs(new - targetLevel) < 0.03f) return
        hasReading = true
        targetLevel = new
        removeCallbacks(fade)
        post(fade)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun applyLevel(new: Float) {
        level = new
        val window = hostWindow ?: return
        val brightness = Brightness.window(new)
        val attributes = window.attributes
        if (attributes.screenBrightness != brightness) {
            attributes.screenBrightness = brightness
            window.attributes = attributes
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val scale = if (hostWindow == null) 1f else Brightness.colorScale(level)
        canvas.drawColor(scaleColor(prefs.backgroundColor, scale))
        paint.color = scaleColor(prefs.textColor, scale)

        val portrait = height > width
        val long = max(width, height).toFloat()
        val short = min(width, height).toFloat()

        canvas.translate(width / 2f, height / 2f)
        if (portrait) canvas.rotate(updatePortraitRotation())

        // Leave room for the burn-in shift, and keep clear of a camera cutout.
        val shiftX = long * 0.012f
        val shiftY = short * 0.04f
        val availableWidth = long - 2 * (cutoutInset(portrait) + shiftX + long * 0.01f)
        val availableHeight = short - 2 * (shiftY + short * 0.02f)

        // Size for the widest digit, so that the time never changes size or gets cut off.
        paint.typeface = prefs.font.typeface
        paint.textSize = 100f
        paint.getTextBounds(DIGITS, 0, DIGITS.length, digitBounds)
        val widestTime = 4 * DIGITS.maxOf { paint.measureText(it.toString()) } + paint.measureText(":")
        paint.textSize = 100f * min(
            availableWidth / widestTime,
            availableHeight / digitBounds.height(),
        )
        paint.getTextBounds(DIGITS, 0, DIGITS.length, digitBounds)

        // Drift slowly around the center; the periods differ so that the path keeps changing.
        val minute = time.hour * 60 + time.minute
        val x = shiftX * sin(2 * PI * minute / 37).toFloat()
        val y = shiftY * sin(2 * PI * minute / 53).toFloat()
        canvas.drawText(time.format(format), x, y - digitBounds.exactCenterY(), paint)
    }

    private fun cutoutInset(portrait: Boolean): Int {
        if (hostWindow == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return 0
        val cutout = rootWindowInsets?.displayCutout ?: return 0
        return if (portrait) max(cutout.safeInsetTop, cutout.safeInsetBottom)
        else max(cutout.safeInsetLeft, cutout.safeInsetRight)
    }

    private fun scaleColor(color: Int, scale: Float) = Color.rgb(
        (Color.red(color) * scale).roundToInt(),
        (Color.green(color) * scale).roundToInt(),
        (Color.blue(color) * scale).roundToInt(),
    )

    private companion object {
        const val DIGITS = "0123456789"
    }
}
