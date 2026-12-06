package de.urbalarm.ui.screens.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

// Untere Infokarte: aktueller Zustand, Hinweis, im Test- und Kalibriermodus auch die Messwerte.
@Composable
internal fun ScannerStatusPanel(state: ScannerUiState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            Text(phaseTitle(state.phase), style = MaterialTheme.typography.titleLarge)
            phaseHint(state.phase, state.mode)?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = UrbalarmTheme.extendedColors.mutedContent)
            }
            (state.phase as? ScanPhase.Feedback)?.feedback?.measurementOrNull()?.let {
                Text(measurementText(it), style = MaterialTheme.typography.bodyMedium, color = UrbalarmTheme.extendedColors.mutedContent)
            }
            if (state.mode == ScannerMode.Calibrate) {
                CalibrationChecklist(state.calibrationRows)
            }
        }
    }
}

@Composable
private fun CalibrationChecklist(rows: List<CalibrationRow>) {
    Text(stringResource(R.string.scanner_calibration_progress), style = MaterialTheme.typography.titleMedium)
    rows.forEach { row ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
            Icon(
                imageVector = if (row.isCalibrated) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (row.isCalibrated) UrbalarmTheme.extendedColors.success else UrbalarmTheme.extendedColors.mutedContent,
                modifier = Modifier.size(Dimens.iconS),
            )
            Text(targetLabel(row.target), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
