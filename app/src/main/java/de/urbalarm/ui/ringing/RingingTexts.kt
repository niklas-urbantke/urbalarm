package de.urbalarm.ui.ringing

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.alarm.ScanAttemptResult

@Composable
internal fun feedbackText(result: ScanAttemptResult): String = when (result) {
    is ScanAttemptResult.Accepted -> stringResource(R.string.ringing_feedback_accepted, result.stationName)
    ScanAttemptResult.Completed -> stringResource(R.string.ringing_finished)
    ScanAttemptResult.EndedByMaster -> stringResource(R.string.ringing_finished_master)
    is ScanAttemptResult.WrongStation -> stringResource(R.string.ringing_feedback_wrong, result.expectedName)
    is ScanAttemptResult.NotEnoughSteps -> pluralStringResource(
        R.plurals.ringing_feedback_steps,
        result.required,
        result.required,
        result.counted,
    )
    ScanAttemptResult.ScreenSuspected -> stringResource(R.string.ringing_feedback_screen)
    ScanAttemptResult.TooFar -> stringResource(R.string.scanner_too_far)
    is ScanAttemptResult.Outdated -> stringResource(R.string.scanner_outdated, result.stationName)
    ScanAttemptResult.Unknown -> stringResource(R.string.scanner_unknown)
    ScanAttemptResult.NoActiveRun -> stringResource(R.string.ringing_finished)
}

// 0:42
internal fun formatSeconds(seconds: Long): String = "%d:%02d".format(seconds / 60, seconds % 60)
