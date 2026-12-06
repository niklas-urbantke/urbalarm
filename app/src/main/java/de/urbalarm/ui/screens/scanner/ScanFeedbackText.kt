package de.urbalarm.ui.screens.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.scanner.liveness.LivenessMeasurement

// Übersetzt Zustände in Anzeigetexte. Alle Texte kommen aus strings.xml.

@Composable
internal fun targetLabel(target: ScanTarget): String = when (target) {
    is ScanTarget.Station -> target.name
    ScanTarget.Master -> stringResource(R.string.codes_master_title)
}

@Composable
internal fun phaseTitle(phase: ScanPhase): String = when (phase) {
    ScanPhase.Searching -> stringResource(R.string.scanner_searching)
    is ScanPhase.Checking -> stringResource(R.string.scanner_checking, targetLabel(phase.target))
    is ScanPhase.Feedback -> feedbackTitle(phase.feedback)
}

@Composable
internal fun phaseHint(phase: ScanPhase, mode: ScannerMode): String? = when (phase) {
    ScanPhase.Searching -> stringResource(if (mode == ScannerMode.Import) R.string.import_hint else R.string.scanner_searching_hint)
    is ScanPhase.Checking -> stringResource(R.string.scanner_checking_hint)
    is ScanPhase.Feedback -> feedbackHint(phase.feedback)
}

@Composable
private fun feedbackTitle(feedback: ScanFeedback): String = when (feedback) {
    is ScanFeedback.Accepted -> stringResource(R.string.scanner_accepted, targetLabel(feedback.target))
    is ScanFeedback.ScreenRejected -> stringResource(R.string.scanner_screen_rejected)
    is ScanFeedback.TooFar -> stringResource(R.string.scanner_too_far)
    is ScanFeedback.Calibrated -> stringResource(R.string.scanner_calibrated, targetLabel(feedback.target))
    is ScanFeedback.CalibrationRejected -> stringResource(R.string.scanner_calibration_rejected)
    is ScanFeedback.NoTorch -> stringResource(R.string.scanner_no_torch, targetLabel(feedback.target))
    is ScanFeedback.Outdated -> stringResource(R.string.scanner_outdated, feedback.stationName)
    ScanFeedback.Unknown -> stringResource(R.string.scanner_unknown)
    ScanFeedback.Foreign -> stringResource(R.string.scanner_foreign)
    is ScanFeedback.Imported -> feedback.name?.let { stringResource(R.string.import_done_station, it) } ?: stringResource(R.string.import_done_master)
    ScanFeedback.ImportLocked -> stringResource(R.string.import_locked)
    is ScanFeedback.AlreadyActive -> feedback.name?.let { stringResource(R.string.import_already_station, it) } ?: stringResource(R.string.import_already_master)
}

@Composable
private fun feedbackHint(feedback: ScanFeedback): String? = when (feedback) {
    is ScanFeedback.ScreenRejected -> stringResource(R.string.scanner_screen_rejected_hint)
    is ScanFeedback.TooFar -> stringResource(R.string.scanner_too_far_hint)
    is ScanFeedback.CalibrationRejected -> stringResource(R.string.scanner_calibration_rejected_hint)
    is ScanFeedback.Outdated -> stringResource(R.string.scanner_outdated_hint)
    is ScanFeedback.NoTorch -> stringResource(R.string.scanner_no_torch_hint)
    else -> null
}

internal fun ScanFeedback.measurementOrNull(): LivenessMeasurement? = when (this) {
    is ScanFeedback.Accepted -> measurement
    is ScanFeedback.ScreenRejected -> measurement
    is ScanFeedback.TooFar -> measurement
    is ScanFeedback.Calibrated -> measurement
    is ScanFeedback.CalibrationRejected -> measurement
    else -> null
}

@Composable
internal fun measurementText(measurement: LivenessMeasurement): String = stringResource(
    R.string.scanner_diagnostics,
    measurement.lightGain,
    measurement.darkGain,
    measurement.contrastRatio,
    measurement.texture,
)
