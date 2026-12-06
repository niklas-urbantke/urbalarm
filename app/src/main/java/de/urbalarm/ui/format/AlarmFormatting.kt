package de.urbalarm.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Anzeigeformate rund um Alarme. Wochentagsnamen kommen aus den Locale-Daten des Systems.

private const val MINUTES_PER_DAY = 24 * 60

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun formatTime(time: LocalTime): String = time.format(timeFormatter)

// Sprache der App-Ressourcen, nicht die Java-Standardsprache
@Composable
private fun appLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

@Composable
fun dayShortName(day: DayOfWeek): String = day.getDisplayName(TextStyle.SHORT, appLocale())

private val WORKDAYS = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
private val WEEKEND = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

@Composable
fun daysSummary(days: Set<DayOfWeek>): String = when (days) {
    emptySet<DayOfWeek>() -> stringResource(R.string.alarm_days_once)
    DayOfWeek.entries.toSet() -> stringResource(R.string.alarm_days_daily)
    WORKDAYS -> stringResource(R.string.alarm_days_workdays)
    WEEKEND -> stringResource(R.string.alarm_days_weekend)
    else -> {
        val locale = appLocale()
        days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.SHORT, locale) }
    }
}

// "in 2 Tagen 3 Std.", "in 7 Std. 12 Min." bzw. "in 12 Minuten"
@Composable
fun formatCountdown(duration: Duration): String {
    val totalMinutes = (duration.toMinutes() + 1).coerceAtLeast(1)
    val days = (totalMinutes / MINUTES_PER_DAY).toInt()
    val hours = ((totalMinutes % MINUTES_PER_DAY) / 60).toInt()
    val minutes = (totalMinutes % 60).toInt()
    return if (days > 0) {
        pluralStringResource(R.plurals.alarm_countdown_days, days, days, hours)
    } else if (hours > 0) {
        stringResource(R.string.alarm_countdown_hours_minutes, hours, minutes)
    } else {
        pluralStringResource(R.plurals.alarm_countdown_minutes, minutes, minutes)
    }
}

@Composable
fun lockWindowLabel(hours: Int): String =
    if (hours == 0) stringResource(R.string.alarm_lock_none) else pluralStringResource(R.plurals.alarm_lock_hours, hours, hours)
