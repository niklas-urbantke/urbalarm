package de.urbalarm.ui.ringing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import de.urbalarm.R
import de.urbalarm.alarm.ScanAttemptResult
import de.urbalarm.ui.screens.scanner.ScannerFrame
import de.urbalarm.ui.screens.scanner.ScannerOverlay
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

// Zustandsloser Klingel-Bildschirm. Rot beim Klingeln, grün im Cooldown. Die Kamera kommt als
// Slot herein, damit Screenshots ohne echte Kamera möglich sind.
@Composable
fun RingingContent(
    state: RingingUiState,
    actions: RingingActions,
    cameraContent: @Composable () -> Unit,
) {
    val (background, content) = colorsFor(state.stage)
    CompositionLocalProvider(LocalContentColor provides content) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .safeDrawingPadding()
                .padding(Dimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceM),
        ) {
            when (val stage = state.stage) {
                RingingStage.Loading -> Unit
                is RingingStage.Finished -> FinishedPanel(stage.endedByMaster)
                is RingingStage.WakeCheckPending -> WakeCheckPendingPanel(stage)
                is RingingStage.WakeCheck -> WakeCheckPanel(
                    stage = stage,
                    input = state.answerInput,
                    wasWrong = state.answerWasWrong,
                    onDigit = actions.onDigit,
                    onDelete = actions.onDeleteDigit,
                    onSubmit = actions.onSubmitAnswer,
                )
                is RingingStage.Ringing -> {
                    Header(state)
                    TargetPanel(stringResource(R.string.ringing_go_to), stage.targetName)
                    CameraArea(state, cameraContent, Modifier.weight(1f))
                }
                is RingingStage.Cooldown -> {
                    Header(state)
                    TargetPanel(stringResource(R.string.ringing_next), stage.targetName)
                    Text(formatSeconds(stage.secondsLeft), style = UrbalarmTheme.extendedTypography.countdown)
                    Text(
                        stringResource(R.string.ringing_cooldown_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    CameraArea(state, cameraContent, Modifier.weight(1f))
                }
            }
            if (state.isTrial && state.stage !is RingingStage.Finished) {
                // Auf Rot und Grün in der Vordergrundfarbe, sonst wäre der Knopf kaum lesbar
                OutlinedButton(
                    onClick = actions.onCancelTrial,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = content),
                    border = BorderStroke(Dimens.borderThin, content),
                ) {
                    Text(stringResource(R.string.ringing_cancel_trial))
                }
            }
        }
    }
}

data class RingingActions(
    val onCancelTrial: () -> Unit = {},
    val onDigit: (Int) -> Unit = {},
    val onDeleteDigit: () -> Unit = {},
    val onSubmitAnswer: () -> Unit = {},
)

@Composable
private fun Header(state: RingingUiState) {
    val progress = stringResource(R.string.ringing_progress, state.scanned + 1, state.total)
    val text = if (state.isTrial) stringResource(R.string.ringing_trial_prefix, progress) else progress
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun TargetPanel(label: String, targetName: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.titleLarge)
        Text(targetName, style = UrbalarmTheme.extendedTypography.ringingTarget, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CameraArea(state: RingingUiState, cameraContent: @Composable () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large),
    ) {
        cameraContent()
        ScannerOverlay(frame = frameFor(state))
    }
    val message = when {
        state.isChecking -> stringResource(R.string.scanner_checking_hint)
        state.feedback != null -> feedbackText(state.feedback)
        else -> stringResource(R.string.ringing_scan_hint)
    }
    Text(message, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
}

@Composable
private fun FinishedPanel(endedByMaster: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceL, Alignment.CenterVertically),
    ) {
        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(Dimens.iconXl))
        Text(
            stringResource(if (endedByMaster) R.string.ringing_finished_master else R.string.ringing_finished),
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun colorsFor(stage: RingingStage): Pair<Color, Color> {
    val colors = UrbalarmTheme.extendedColors
    return when (stage) {
        is RingingStage.Ringing -> colors.ringingBackground to colors.ringingContent
        is RingingStage.Cooldown -> colors.cooldownBackground to colors.cooldownContent
        else -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
    }
}

private fun frameFor(state: RingingUiState): ScannerFrame = when {
    state.isChecking -> ScannerFrame.Checking
    state.feedback is ScanAttemptResult.Accepted -> ScannerFrame.Success
    state.feedback is ScanAttemptResult.TooFar -> ScannerFrame.Hint
    state.feedback != null -> ScannerFrame.Error
    else -> ScannerFrame.Idle
}
