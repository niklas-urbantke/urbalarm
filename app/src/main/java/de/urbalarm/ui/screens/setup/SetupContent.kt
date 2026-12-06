package de.urbalarm.ui.screens.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.urbalarm.R
import de.urbalarm.setup.SetupItem
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.ChecklistRow
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.components.InfoTone
import de.urbalarm.ui.theme.Dimens

data class SetupActions(
    val onItem: (SetupItem) -> Unit = {},
    val onOpenAppDetails: () -> Unit = {},
    val onTrialNow: () -> Unit = {},
    val onTrialDelayed: () -> Unit = {},
    val onFinish: () -> Unit = {},
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupContent(
    state: SetupUiState,
    actions: SetupActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    AppScreenScaffold(title = stringResource(R.string.setup_title), snackbarHostState = snackbarHostState) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.listItemSpacing),
        ) {
            item { Text(stringResource(R.string.setup_intro), style = MaterialTheme.typography.bodyLarge) }
            item { Text(stringResource(R.string.setup_required), style = MaterialTheme.typography.titleMedium) }
            items(SetupItem.entries.filterNot { it.isOptional }) { item -> SetupRow(item, state, actions) }
            item { Text(stringResource(R.string.setup_optional), style = MaterialTheme.typography.titleMedium) }
            items(SetupItem.entries.filter { it.isOptional }) { item -> SetupRow(item, state, actions) }
            if (state.status[SetupItem.Accessibility] == false) {
                item {
                    InfoCard(
                        icon = Icons.Outlined.Info,
                        text = stringResource(R.string.protection_restricted_hint),
                        actionLabel = stringResource(R.string.protection_open_app_details),
                        onAction = actions.onOpenAppDetails,
                    )
                }
            }
            item { Text(stringResource(R.string.setup_trial_title), style = MaterialTheme.typography.titleMedium) }
            item {
                Text(stringResource(R.string.alarm_trial_message), style = MaterialTheme.typography.bodyMedium)
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
                    OutlinedButton(onClick = actions.onTrialNow) { Text(stringResource(R.string.alarm_trial_now)) }
                    OutlinedButton(onClick = actions.onTrialDelayed) { Text(stringResource(R.string.alarm_trial_delayed)) }
                }
            }
            if (!state.requiredDone) {
                item { InfoCard(icon = Icons.Outlined.Warning, text = stringResource(R.string.setup_incomplete), tone = InfoTone.Warning) }
            }
            item {
                Button(onClick = actions.onFinish, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.setup_finish)) }
            }
        }
    }
}

@Composable
private fun SetupRow(item: SetupItem, state: SetupUiState, actions: SetupActions) {
    ChecklistRow(
        title = stringResource(item.titleRes()),
        description = stringResource(item.descriptionRes()),
        isDone = state.status[item] == true,
        actionLabel = stringResource(item.actionRes()),
        onAction = { actions.onItem(item) },
        isOptional = item.isOptional,
    )
}
