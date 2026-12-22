package ch.benediktkoeppel.nightwatch

import android.service.dreams.DreamService
import android.view.WindowManager

/** Shows the clock as Android's screensaver. Any touch ends it. */
class ClockDreamService : DreamService() {
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        window.useCutoutArea()
        setContentView(ClockView(this, window))
    }

    /** Unlike Activity, DreamService drops these changes, so brightness would have no effect. */
    override fun onWindowAttributesChanged(attributes: WindowManager.LayoutParams) {
        val decor = window?.peekDecorView() ?: return
        if (decor.parent != null) windowManager.updateViewLayout(decor, attributes)
    }
}
