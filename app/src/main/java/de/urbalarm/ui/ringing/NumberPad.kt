package de.urbalarm.ui.ringing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.theme.Dimens

// Eigenes Ziffernfeld statt Systemtastatur: funktioniert auch über dem Sperrbildschirm und ist
// mit großen Tasten im Halbschlaf zu treffen.
@Composable
internal fun NumberPad(onDigit: (Int) -> Unit, onDelete: () -> Unit, onSubmit: () -> Unit, modifier: Modifier = Modifier) {
    val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                row.forEach { digit -> PadKey(onClick = { onDigit(digit) }) { Text(digit.toString(), style = MaterialTheme.typography.headlineMedium) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
            PadKey(onClick = onDelete) {
                Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = stringResource(R.string.wake_check_delete))
            }
            PadKey(onClick = { onDigit(0) }) { Text("0", style = MaterialTheme.typography.headlineMedium) }
            PadKey(onClick = onSubmit) {
                Icon(Icons.Outlined.Check, contentDescription = stringResource(R.string.wake_check_submit))
            }
        }
    }
}

@Composable
private fun RowScope.PadKey(onClick: () -> Unit, content: @Composable () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(Dimens.numberPadKeyHeight),
        shape = MaterialTheme.shapes.medium,
    ) { content() }
}
