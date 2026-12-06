package de.urbalarm.alarm

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.di.ApplicationScope
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.repository.ActiveRunStore
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.RunPreferences
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.AlarmStateMachine
import de.urbalarm.domain.run.AlarmStateMachine.Outcome
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.domain.scan.ScanResult
import de.urbalarm.domain.scan.ScanValidator
import de.urbalarm.domain.time.TimeSource
import de.urbalarm.domain.usecase.MorningRecorder
import de.urbalarm.scanner.liveness.CalibrationStore
import de.urbalarm.scanner.liveness.LivenessEvaluator
import de.urbalarm.scanner.liveness.LivenessMeasurement
import de.urbalarm.scanner.liveness.LivenessSample
import de.urbalarm.scanner.liveness.LivenessThresholds
import de.urbalarm.scanner.liveness.LivenessVerdict
import de.urbalarm.sensors.StepCounter
import de.urbalarm.widget.WidgetUpdater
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
    private val snapshotLoader: RunSnapshotLoader,
    private val alarms: AlarmRepository,
    private val calibrations: CalibrationStore,
    private val runPreferences: RunPreferences,
    private val stepCounter: StepCounter,
    private val time: TimeSource,
    private val machine: AlarmStateMachine,
    private val recorder: MorningRecorder,
    private val widgetUpdater: WidgetUpdater,
) {

    val activeRun: StateFlow<ActiveRun?> = runStore.activeRun

    private val mutex = Mutex()
    private var phaseJob: Job? = null
    private var resumedInThisProcess = false

    suspend fun startRun(alarmId: Long, isTrial: Boolean = false): Boolean = mutex.withLock {
        if (runStore.activeRun.value?.isFinished == false) return false
        val snapshot = snapshotLoader.load(alarmId) ?: return false
        if (snapshot.stations.isEmpty()) return false

        val run = machine.start(
            alarmId = alarmId,
            stationIds = snapshot.stations.map { it.id },
            previousFirst = runPreferences.lastFirstStation(),
            now = now(),
            isTrial = isTrial,
            neverFirst = snapshot.stations.filter { it.neverFirst }.map { it.id }.toSet(),
        ).copy(snapshot = snapshot)

        run.currentTarget?.let(runPreferences::setLastFirstStation)
        if (!isTrial) runPreferences.setLastAlarmHandledAtMillis(now().toEpochMilli())
        runStore.save(run)
        resumedInThisProcess = true
        stepCounter.start()
        startService()
        true
    }

    // Setzt einen gespeicherten Weckvorgang fort, z. B. nach einem Neustart oder Absturz.
    // Pro Prozess nur einmal, sonst ginge der Schrittstand verloren.
    suspend fun resumeIfActive(startService: Boolean) = mutex.withLock {
        val run = runStore.activeRun.value?.takeUnless { it.isFinished } ?: return@withLock
        if (!resumedInThisProcess) {
            resumedInThisProcess = true
            // Der Schrittzähler beginnt nach einem Neustart wieder bei null
            val resumed = run.copy(stepsAtLastScan = run.stepsAtLastScan?.let { 0L })
            runStore.save(resumed)
            stepCounter.start()
            schedulePhaseTimer(resumed)
            Log.i(LOG_TAG, "Weckvorgang für Alarm ${run.alarmId} fortgesetzt")
        }
        if (startService) startService()
    }

    suspend fun handleScan(raw: String, sample: LivenessSample?): ScanAttemptResult = mutex.withLock {
        val run = runStore.activeRun.value?.takeUnless { it.isFinished } ?: return ScanAttemptResult.NoActiveRun
        val snapshot = run.snapshot
        val master = snapshot.masterSecret?.let(::MasterCode)

        when (val result = ScanValidator.validate(raw, snapshot.stations, master)) {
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
                    is Outcome.WrongStation -> ScanAttemptResult.WrongStation(snapshot.stationName(outcome.expected) ?: outcome.expected)
                    is Outcome.NotEnoughSteps -> ScanAttemptResult.NotEnoughSteps(outcome.required, outcome.counted)
                    else -> ScanAttemptResult.Unknown
                }
            }
        }
    }

    // Antwort auf die Rechenaufgabe des Wach-Checks. null bei leerer Eingabe.
    suspend fun answerWakeCheck(answer: Int?): Boolean = mutex.withLock {
        val run = runStore.activeRun.value ?: return false
        val transition = machine.onWakeCheckAnswered(run, answer, now())
        if (transition.outcome == Outcome.Ignored) return false
        apply(transition)
        transition.outcome == Outcome.WakeCheckPassed
    }

    // Notausgang über ADB: beendet jeden laufenden Vorgang, zählt wie der Master-Code
    suspend fun stopActive(): Boolean = mutex.withLock {
        val run = runStore.activeRun.value?.takeUnless { it.isFinished } ?: return false
        finish(run.copy(phase = RunPhase.Finished(now()), endedByMaster = true))
        true
    }

    // Nur für Probealarme. Echte Alarme lassen sich nicht abbrechen.
    suspend fun cancelTrial() {
        mutex.withLock {
            val run = runStore.activeRun.value ?: return
            if (run.isTrial) finish(run.copy(phase = RunPhase.Finished(now())))
        }
    }

    // Prüft, ob ein abfotografierter Code vorliegt. Ohne Lampe am Gerät gibt es keine Messung,
    // dann wird der Scan ohne diese Prüfung akzeptiert. Vor dem ersten Entsperren sind die
    // Kalibrierwerte nicht lesbar, dann gelten die Standardgrenzen.
    private suspend fun livenessProblem(key: String, sample: LivenessSample?): ScanAttemptResult? {
        sample ?: return null
        val stored = runCatching { calibrations.observeAll().first() }.getOrDefault(emptyMap())
        val measurement = LivenessMeasurement.from(sample)
        val verdict = LivenessEvaluator.evaluate(measurement, LivenessThresholds.resolve(stored, key))
        // Rohwerte im Log helfen beim Einstellen der Grenzwerte auf einem neuen Gerät
        Log.i(SCAN_LOG_TAG, "alarm key=$key $measurement drop=${measurement.contrastDrop} -> ${verdict::class.simpleName}")
        return when (verdict) {
            is LivenessVerdict.Genuine -> null
            is LivenessVerdict.ScreenSuspected -> ScanAttemptResult.ScreenSuspected
            is LivenessVerdict.Inconclusive -> ScanAttemptResult.TooFar
        }
    }

    private suspend fun apply(transition: AlarmStateMachine.Transition) {
        val run = transition.run
        if (run.isFinished) return finish(run)
        runStore.save(run)
        schedulePhaseTimer(run)
    }

    // Ein Timer pro Phase: Ende des Cooldowns, Beginn des Wach-Checks, Frist des Wach-Checks
    private fun schedulePhaseTimer(run: ActiveRun) {
        phaseJob?.cancel()
        val (dueAt, onDue) = when (val phase = run.phase) {
            is RunPhase.Cooldown -> phase.endsAt to machine::onCooldownExpired
            is RunPhase.WakeCheckPending -> phase.at to machine::onWakeCheckDue
            is RunPhase.WakeCheck -> phase.deadline to machine::onWakeCheckExpired
            RunPhase.Ringing, is RunPhase.Finished -> return
        }
        phaseJob = scope.launch {
            delay(Duration.between(now(), dueAt).toMillis().coerceAtLeast(0))
            mutex.withLock {
                val current = runStore.activeRun.value ?: return@withLock
                val transition = onDue(current, now())
                if (transition.outcome != Outcome.Ignored) apply(transition)
            }
        }
    }

    private suspend fun finish(run: ActiveRun) {
        phaseJob?.cancel()
        stepCounter.stop()
        runStore.save(run)
        recorder.recordRun(run, now())
        widgetUpdater.update()
        disableIfOneShot(run)
        // Kurz stehen lassen, damit der Bildschirm "Geschafft" zeigen kann
        scope.launch {
            delay(FINISHED_DISPLAY_MS)
            runStore.clear()
        }
    }

    private suspend fun disableIfOneShot(run: ActiveRun) {
        if (run.isTrial) return
        // Vor dem ersten Entsperren ist die Datenbank nicht erreichbar, dann bleibt es beim Spiegel
        runCatching {
            val alarm = alarms.getAlarm(run.alarmId) ?: return
            // Direkt über das Repository: Der Alarm hat geklingelt, die Sperrfrist ist vorbei
            if (!alarm.isRepeating) alarms.save(alarm.copy(isEnabled = false))
        }.onFailure { Log.w(LOG_TAG, "Einmal-Alarm konnte nicht deaktiviert werden", it) }
    }

    private fun startService() {
        runCatching { ContextCompat.startForegroundService(context, Intent(context, AlarmService::class.java)) }
            .onFailure { Log.w(LOG_TAG, "AlarmService konnte nicht gestartet werden", it) }
    }

    private fun now() = time.now().toInstant()

    companion object {
        const val TRIAL_ALARM_ID = -1L
        private const val FINISHED_DISPLAY_MS = 4_000L
        private const val LOG_TAG = "urbalarm.run"
        private const val SCAN_LOG_TAG = "urbalarm.scan"
    }
}
