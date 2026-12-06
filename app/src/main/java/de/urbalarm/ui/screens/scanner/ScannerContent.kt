package de.urbalarm.ui.screens.scanner

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.theme.Dimens

// Zustandslose Scanner-Oberfläche. Die Kamera kommt als Slot herein, damit Screenshots ohne
// echte Kamera möglich sind.
@Composable
fun ScannerContent(
    state: ScannerUiState,
    onBack: () -> Unit,
    cameraContent: @Composable () -> Unit,
    importActions: ImportActions = ImportActions(),
) {
    val title = when (state.mode) {
        ScannerMode.Test -> R.string.scanner_title_test
        ScannerMode.Calibrate -> R.string.scanner_title_calibrate
        ScannerMode.Import -> R.string.import_title
    }
    ImportDialogs(state.pendingImport, importActions)
    AppScreenScaffold(
        title = stringResource(title),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
    ) { padding ->
        // Kamerabild oben mit mittigem Rahmen, Infokarte darunter, damit nichts den Rahmen verdeckt
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                cameraContent()
                ScannerOverlay(frame = state.phase.toFrame())
            }
            ScannerStatusPanel(state = state, modifier = Modifier.padding(Dimens.screenPadding))
        }
    }
}
