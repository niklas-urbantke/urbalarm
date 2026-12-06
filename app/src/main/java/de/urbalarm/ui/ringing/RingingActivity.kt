package de.urbalarm.ui.ringing

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import de.urbalarm.alarm.AudioController
import de.urbalarm.guard.RingingScreenTracker
import de.urbalarm.ui.theme.UrbalarmTheme
import javax.inject.Inject

// Vollbild während des Klingelns: erscheint über dem Sperrbildschirm, schaltet das Display ein
// und lässt sich weder mit Zurück noch mit den Lautstärketasten beeinflussen.
@AndroidEntryPoint
class RingingActivity : ComponentActivity() {

    @Inject lateinit var audio: AudioController
    @Inject lateinit var tracker: RingingScreenTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        // Zurück tut einfach nichts
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })

        setContent {
            UrbalarmTheme {
                RingingScreen(onFinished = ::finish)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tracker.isInForeground = true
    }

    override fun onPause() {
        tracker.isInForeground = false
        super.onPause()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_MUTE) {
            audio.forceMaxVolume()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    companion object {
        fun intent(context: Context): Intent = Intent(context, RingingActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
