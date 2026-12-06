package de.urbalarm.ui.screens.earlywake

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import de.urbalarm.R
import de.urbalarm.domain.wake.AwakeProof
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.ringing.NumberPad
import de.urbalarm.ui.theme.Dimens
import de.urbalarm.ui.theme.UrbalarmTheme

data class EarlyWakeActions(
    val onBack: () -> Unit = {},
    val onDigit: (Int) -> Unit = {},
    val onDeleteDigit: () -> Unit = {},
    val onTextChange: (String) -> Unit = {},
    val onSubmit: () -> Unit = {},
)

@Composable
fun EarlyWakeContent(state: EarlyWakeUiState, actions: EarlyWakeActions) {
    AppScreenScaffold(
        title = stringResource(R.string.early_wake_title),
        navigationIcon = {
            IconButton(onClick = actions.onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
        ) {
            when (state.step) {
                EarlyWakeStep.Math -> MathStep(state, actions)
                EarlyWakeStep.Characters -> TextStep(
                    instruction = stringResource(R.string.early_wake_characters),
                    target = state.proof?.grouped.orEmpty(),
                    state = state,
                    actions = actions,
                )
                EarlyWakeStep.Phrase -> TextStep(
                    instruction = stringResource(R.string.early_wake_phrase),
                    target = AwakeProof.PHRASE,
                    state = state,
                    actions = actions,
                )
                EarlyWakeStep.Done -> Message(stringResource(R.string.early_wake_done))
                EarlyWakeStep.NotAllowed -> Message(stringResource(R.string.early_wake_not_allowed))
            }
            if (state.showError) {
                Text(stringResource(R.string.early_wake_wrong), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun MathStep(state: EarlyWakeUiState, actions: EarlyWakeActions) {
    val task = state.task ?: return
    StepHeader(stringResource(R.string.early_wake_step, 1), stringResource(R.string.early_wake_math))
    Text(stringResource(R.string.wake_check_task, "${task.left} ${task.operator.symbol} ${task.right}"), style = UrbalarmTheme.extendedTypography.ringingTarget)
    Text(state.answerInput.ifEmpty { stringResource(R.string.wake_check_placeholder) }, style = UrbalarmTheme.extendedTypography.countdown)
    NumberPad(onDigit = actions.onDigit, onDelete = actions.onDeleteDigit, onSubmit = actions.onSubmit, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun TextStep(instruction: String, target: String, state: EarlyWakeUiState, actions: EarlyWakeActions) {
    val stepNumber = if (state.step == EarlyWakeStep.Characters) 2 else 3
    StepHeader(stringResource(R.string.early_wake_step, stepNumber), instruction)
    // Nur als Text angezeigt, nicht markierbar, damit niemand kopiert und einfügt
    Text(target, style = UrbalarmTheme.extendedTypography.proofCode, textAlign = TextAlign.Center)
    OutlinedTextField(
        value = state.textInput,
        onValueChange = actions.onTextChange,
        label = { Text(stringResource(R.string.early_wake_input_label)) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
    Button(onClick = actions.onSubmit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.early_wake_submit)) }
}

@Composable
private fun StepHeader(step: String, instruction: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.spaceS)) {
        Text(step, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(instruction, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Message(text: String) {
    Text(text, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
}
