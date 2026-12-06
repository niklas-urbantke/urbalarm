package de.urbalarm.guard

import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

// Aktueller Schutzbedarf für den Bedienungshilfe-Dienst: läuft ein Alarm, ist eine Sperrfrist aktiv?
@Singleton
class GuardState @Inject constructor(
    runStore: ActiveRunStore,
    alarms: AlarmRepository,
    time: TimeSource,
    @ApplicationScope scope: CoroutineScope,
) {

    // In der Wartezeit vor dem Wach-Check bleibt das Handy frei benutzbar
    val isRunActive: StateFlow<Boolean> = runStore.activeRun
        .map { it?.needsAttention == true }
        .stateIn(scope, SharingStarted.Eagerly, runStore.activeRun.value?.needsAttention == true)

    // Vor dem ersten Entsperren ist die Datenbank nicht lesbar, dann zählt nur der laufende Alarm
    val isLockWindow: StateFlow<Boolean> = combine(alarms.observeAlarms(), time.ticks()) { list, now ->
        LockWindowPolicy.anyLocked(list, now)
    }
        .catch { emit(false) }
        .stateIn(scope, SharingStarted.Eagerly, false)
}
