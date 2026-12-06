package de.urbalarm.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// Aktualisiert alle platzierten Widgets, z. B. nach geänderten Alarmen oder einem neuen Morgen.
class WidgetUpdater @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun update() {
        runCatching { NextAlarmWidget().updateAll(context) }
    }
}
