package de.urbalarm.guard

import android.content.Context
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.R
import javax.inject.Inject
import javax.inject.Singleton

// Ein 1-Pixel-Fenster über allen Apps. Seit Android 15 darf eine App mit der Erlaubnis
// "Über anderen Apps einblenden" nur dann Activities aus dem Hintergrund starten, wenn sie
// gerade ein sichtbares Overlay-Fenster hat. Das Fenster ist nicht anklickbar und stört nicht.
@Singleton
class OverlayAnchor @Inject constructor(@ApplicationContext private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: View? = null

    val isPermitted: Boolean get() = Settings.canDrawOverlays(context)

    // Muss auf dem Main-Thread aufgerufen werden
    fun show() {
        if (view != null || !isPermitted) return
        val anchor = View(context).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.guard_anchor)) }
        val params = WindowManager.LayoutParams(
            ANCHOR_SIZE_PX,
            ANCHOR_SIZE_PX,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE,
        ).apply { gravity = Gravity.TOP or Gravity.START }
        runCatching { windowManager.addView(anchor, params) }.onSuccess { view = anchor }
    }

    fun hide() {
        view?.let { runCatching { windowManager.removeView(it) } }
        view = null
    }

    private companion object {
        const val ANCHOR_SIZE_PX = 1
    }
}
