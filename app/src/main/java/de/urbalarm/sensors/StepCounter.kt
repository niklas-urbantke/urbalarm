package de.urbalarm.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

// Zählt Schritte, solange ein Weckvorgang läuft. Der Schrittdetektor meldet jeden Schritt
// einzeln und mit wenig Verzögerung, deshalb wird er dem kumulativen Zähler vorgezogen.
@Singleton
class StepCounter @Inject constructor(@ApplicationContext private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val detector: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val steps = AtomicLong(0)
    private var running = false

    val hasSensor: Boolean get() = detector != null

    val hasPermission: Boolean
        get() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    // null, wenn nicht gezählt werden kann. Die Schrittregel entfällt dann.
    fun totalSteps(): Long? = if (running) steps.get() else null

    @Synchronized
    fun start() {
        if (running || detector == null || !hasPermission) return
        steps.set(0)
        running = sensorManager.registerListener(this, detector, SensorManager.SENSOR_DELAY_FASTEST)
    }

    @Synchronized
    fun stop() {
        if (!running) return
        sensorManager.unregisterListener(this)
        running = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        steps.addAndGet(event.values.size.toLong().coerceAtLeast(1))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
