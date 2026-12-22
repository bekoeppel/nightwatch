package ch.benediktkoeppel.nightwatch

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageButton
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class ClockActivity : Activity() {
    private lateinit var settingsButton: ImageButton
    private val hideButton = Runnable { settingsButton.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.useCutoutArea()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val density = resources.displayMetrics.density
        settingsButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_settings)
            setColorFilter(Color.GRAY)
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = getString(R.string.settings)
            visibility = View.GONE
            setOnClickListener {
                startActivity(Intent(this@ClockActivity, SettingsActivity::class.java))
            }
        }
        val clock = ClockView(this, window).apply {
            setOnClickListener {
                settingsButton.visibility = View.VISIBLE
                settingsButton.removeCallbacks(hideButton)
                settingsButton.postDelayed(hideButton, 4000)
            }
        }
        val size = (56 * density).toInt()
        setContentView(FrameLayout(this).apply {
            addView(clock)
            addView(settingsButton, FrameLayout.LayoutParams(size, size, Gravity.TOP or Gravity.END).apply {
                val margin = (16 * density).toInt()
                setMargins(margin, margin, margin, margin)
            })
        })
    }

    override fun onStop() {
        super.onStop()
        settingsButton.removeCallbacks(hideButton)
        hideButton.run()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

/** Lets the window extend next to a camera cutout; ClockView keeps the digits clear of it. */
fun Window.useCutoutArea() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
    attributes = attributes.apply {
        layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    }
}
