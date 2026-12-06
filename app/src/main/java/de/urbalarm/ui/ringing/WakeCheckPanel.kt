package de.urbalarm.ui.ringing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

@Composable
internal fun WakeCheckPanel(
    stage: RingingStage.WakeCheck,
    input: String,
    wasWrong: Boolean,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceM),
    ) {
        Text(stringResource(R.string.wake_check_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.wake_check_hint, formatSeconds(stage.secondsLeft)),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Text(stringResource(R.string.wake_check_task, stage.task), style = UrbalarmTheme.extendedTypography.ringingTarget)
        Text(input.ifEmpty { stringResource(R.string.wake_check_placeholder) }, style = UrbalarmTheme.extendedTypography.countdown)
        if (wasWrong) {
            Text(stringResource(R.string.wake_check_wrong), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        }
        NumberPad(onDigit = onDigit, onDelete = onDelete, onSubmit = onSubmit, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
internal fun WakeCheckPendingPanel(stage: RingingStage.WakeCheckPending) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceL, Alignment.CenterVertically),
    ) {
        Text(stringResource(R.string.ringing_finished), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.wake_check_pending, formatSeconds(stage.secondsLeft)),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}
