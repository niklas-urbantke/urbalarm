package de.urbalarm.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dagger.hilt.android.EntryPointAccessors
import de.urbalarm.MainActivity
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens
import kotlinx.coroutines.flow.first
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DayStyle

// Homescreen-Widget: nächster Alarm, Sperrfrist und aktuelle Serie.
class NextAlarmWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entry = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
        // Vor dem ersten Entsperren ist die Datenbank nicht lesbar, dann bleibt das Widget leer
        val data = runCatching {
            WidgetData.of(entry.alarms().getAlarms(), entry.mornings().observeAll().first(), entry.time().now())
        }.getOrNull()
        provideContent { WidgetContent(data) }
    }
}

class NextAlarmWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = NextAlarmWidget()
}

@Composable
private fun WidgetContent(data: WidgetData?) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.background)
            .cornerRadius(Dimens.widgetCornerRadius)
            .padding(Dimens.cardPadding)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Text(context.getString(R.string.widget_title), style = TextStyle(color = WidgetColors.title, fontSize = WidgetText.label))
        val next = data?.nextAlarm
        if (next == null) {
            Text(context.getString(R.string.widget_no_alarm), style = TextStyle(color = WidgetColors.time, fontSize = WidgetText.body))
        } else {
            val locale = context.resources.configuration.locales[0]
            val day = next.dayOfWeek.getDisplayName(DayStyle.SHORT, locale)
            Text("$day ${next.format(TIME_FORMAT)}", style = TextStyle(color = WidgetColors.time, fontSize = WidgetText.time, fontWeight = FontWeight.Bold))
            if (data.isLocked) {
                Text(context.getString(R.string.alarm_locked_badge), style = TextStyle(color = WidgetColors.accent, fontSize = WidgetText.body))
            }
        }
        if (data != null) {
            Text(context.getString(R.string.widget_streak, data.streak), style = TextStyle(color = WidgetColors.muted, fontSize = WidgetText.body))
        }
    }
}

private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
