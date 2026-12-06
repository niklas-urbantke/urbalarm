package de.urbalarm.alarm

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.AlarmStateMachine
import de.urbalarm.domain.run.AlarmStateMachine.Outcome
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.domain.scan.ScanResult
import de.urbalarm.domain.scan.ScanValidator
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.scanner.liveness.CalibrationStore
import de.urbalarm.scanner.liveness.LivenessEvaluator
import de.urbalarm.scanner.liveness.LivenessSample
import de.urbalarm.scanner.liveness.LivenessThresholds
import de.urbalarm.scanner.liveness.LivenessVerdict
import de.urbalarm.sensors.StepCounter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

// Steuert einen Weckvorgang von Anfang bis Ende: Route würfeln, Scans prüfen, Cooldown-Timer,
// Strafcodes, Ende. Ton und Vibration übernimmt der AlarmService anhand des Zustands.
@Singleton
class RingingController @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val scope: CoroutineScope,
    private val runStore: ActiveRunStore,
    private val stations: StationRepository,
    private val masterCode: MasterCodeRepository,
    private val alarms: AlarmRepository,
    private val calibrations: CalibrationStore,
    private val runPreferences: RunPreferences,
    private val stepCounter: StepCounter,
    private val time: TimeSource,
    private val machine: AlarmStateMachine,
) {

    val activeRun: StateFlow<ActiveRun?> = runStore.activeRun

    private val mutex = Mutex()
    private var cooldownJob: Job? = null

    suspend fun startRun(alarmId: Long, isTrial: Boolean = false): Boolean = mutex.withLock {
        if (runStore.activeRun.value?.isFinished == false) return false
        val stationList = stations.getStations()
        if (stationList.isEmpty()) return false

        val run = machine.start(
            alarmId = alarmId,
            stationIds = stationList.map { it.id },
            previousFirst = runPreferences.lastFirstStation(),
            now = time.now().toInstant(),
            isTrial = isTrial,
            neverFirst = stationList.filter { it.neverFirst }.map { it.id }.toSet(),
        )
        run.currentTarget?.let { runPreferences.setLastFirstStation(it) }
        runStore.save(run)
        stepCounter.start()
        startService()
        true
    }

    suspend fun handleScan(raw: String, sample: LivenessSample?): ScanAttemptResult = mutex.withLock {
        val run = runStore.activeRun.value?.takeUnless { it.isFinished } ?: return ScanAttemptResult.NoActiveRun
        val stationList = stations.getStations()

        when (val result = ScanValidator.validate(raw, stationList, masterCode.getMasterCode())) {
            ScanResult.Foreign, ScanResult.Unknown -> ScanAttemptResult.Unknown
            is ScanResult.Outdated -> ScanAttemptResult.Outdated(result.station.name)
            ScanResult.Master -> {
                livenessProblem(CalibrationStore.MASTER_KEY, sample)?.let { return it }
                apply(machine.onMasterScanned(run, now()))
                ScanAttemptResult.EndedByMaster
            }
            is ScanResult.StationMatch -> {
                livenessProblem(result.station.id, sample)?.let { return it }
                val transition = machine.onStationScanned(run, result.station.id, stepCounter.totalSteps(), now())
                apply(transition)
                when (val outcome = transition.outcome) {
                    Outcome.Accepted -> ScanAttemptResult.Accepted(result.station.name)
                    Outcome.Completed -> ScanAttemptResult.Completed
                    is Outcome.WrongStation -> ScanAttemptResult.WrongStation(nameOf(outcome.expected, stationList))
                    is Outcome.NotEnoughSteps -> ScanAttemptResult.NotEnoughSteps(outcome.required, outcome.counted)
                    else -> ScanAttemptResult.Unknown
                }
            }
        }
    }

    // Nur für Probealarme. Echte Alarme lassen sich nicht abbrechen.
    suspend fun cancelTrial() {
        mutex.withLock {
            val run = runStore.activeRun.value ?: return
            if (run.isTrial) finish(run.copy(phase = RunPhase.Finished(now())))
        }
    }

    // Prüft, ob ein abfotografierter Code vorliegt. Ohne Lampe am Gerät gibt es keine Messung,
    // dann wird der Scan ohne diese Prüfung akzeptiert.
    private suspend fun livenessProblem(key: String, sample: LivenessSample?): ScanAttemptResult? {
        sample ?: return null
        val thresholds = LivenessThresholds.resolve(calibrations.observeAll().first(), key)
        return when (LivenessEvaluator.evaluate(sample, thresholds)) {
            is LivenessVerdict.Genuine -> null
            is LivenessVerdict.ScreenSuspected -> ScanAttemptResult.ScreenSuspected
            is LivenessVerdict.Inconclusive -> ScanAttemptResult.TooFar
        }
    }

    private suspend fun apply(transition: AlarmStateMachine.Transition) {
        val run = transition.run
        if (run.isFinished) return finish(run)
        runStore.save(run)
        scheduleCooldownExpiry(run)
    }

    private fun scheduleCooldownExpiry(run: ActiveRun) {
        cooldownJob?.cancel()
        val phase = run.phase as? RunPhase.Cooldown ?: return
        cooldownJob = scope.launch {
            delay(Duration.between(now(), phase.endsAt).toMillis().coerceAtLeast(0))
            mutex.withLock {
                val current = runStore.activeRun.value ?: return@withLock
                val transition = machine.onCooldownExpired(current, now())
                if (transition.outcome != Outcome.Ignored) runStore.save(transition.run)
            }
        }
    }

    private suspend fun finish(run: ActiveRun) {
        cooldownJob?.cancel()
        stepCounter.stop()
        runStore.save(run)
        disableIfOneShot(run)
        // Kurz stehen lassen, damit der Bildschirm "Geschafft" zeigen kann
        scope.launch {
            delay(FINISHED_DISPLAY_MS)
            runStore.clear()
        }
    }

    private suspend fun disableIfOneShot(run: ActiveRun) {
        if (run.isTrial) return
        val alarm = alarms.getAlarm(run.alarmId) ?: return
        // Direkt über das Repository: Der Alarm hat geklingelt, die Sperrfrist ist vorbei
        if (!alarm.isRepeating) alarms.save(alarm.copy(isEnabled = false))
    }

    private fun startService() {
        ContextCompat.startForegroundService(context, Intent(context, AlarmService::class.java))
    }

    private fun nameOf(stationId: String, list: List<Station>) =
        list.firstOrNull { it.id == stationId }?.name ?: stationId

    private fun now() = time.now().toInstant()

    companion object {
        const val TRIAL_ALARM_ID = -1L
        private const val FINISHED_DISPLAY_MS = 4_000L
    }
}
