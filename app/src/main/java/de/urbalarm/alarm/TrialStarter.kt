package de.urbalarm.alarm

import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.AlarmEditor
import javax.inject.Inject

// Probealarm sofort oder zeitversetzt über den AlarmManager, z. B. um den Sperrbildschirm zu testen.
class TrialStarter @Inject constructor(
    private val controller: RingingController,
    private val scheduler: AlarmScheduler,
    private val stations: StationRepository,
    private val time: TimeSource,
) {

    enum class Result { Started, Scheduled, NotEnoughStations, AlreadyRunning }

    suspend fun startNow(): Result = when {
        !hasEnoughStations() -> Result.NotEnoughStations
        controller.startRun(RingingController.TRIAL_ALARM_ID, isTrial = true) -> Result.Started
        else -> Result.AlreadyRunning
    }

    suspend fun scheduleDelayed(): Result {
        if (!hasEnoughStations()) return Result.NotEnoughStations
        scheduler.scheduleTrial(time.now().plusSeconds(DELAY_SECONDS).toInstant().toEpochMilli())
        return Result.Scheduled
    }

    private suspend fun hasEnoughStations() = stations.getStations().size >= AlarmEditor.MIN_STATIONS

    private companion object {
        const val DELAY_SECONDS = 30L
    }
}
