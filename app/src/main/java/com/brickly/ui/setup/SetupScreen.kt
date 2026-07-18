package com.brickly.ui.setup

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.brickly.FilamentHolder
import com.brickly.R
import com.brickly.ui.modelselection.ModelSelectionScreen
import com.brickly.ui.modelselection.ModelSelectionViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    viewModel: SetupViewModel,
    filamentHolder: FilamentHolder? = null,
    onNavigateToPreview: (String) -> Unit = {},
    onNavigateToCycleConfirmation: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var showTimePicker by remember { mutableStateOf(false) }

    when (state.currentStep) {
        SetupStep.HABIT_CREATION -> HabitCreationStep(
            state = state,
            viewModel = viewModel,
            showTimePicker = showTimePicker,
            onShowTimePicker = { showTimePicker = true },
            onDismissTimePicker = { showTimePicker = false }
        )
        SetupStep.MODEL_SELECTION -> ModelSelectionStep(
            viewModel = viewModel,
            onNavigateToPreview = onNavigateToPreview,
            onNavigateToCycleConfirmation = onNavigateToCycleConfirmation
        )
        SetupStep.CYCLE_CONFIRMATION -> CycleConfirmationStep(
            state = state,
            viewModel = viewModel,
            onNavigateToDayView = onNavigateToCycleConfirmation
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitCreationStep(
    state: SetupUiState,
    viewModel: SetupViewModel,
    showTimePicker: Boolean,
    onShowTimePicker: () -> Unit,
    onDismissTimePicker: () -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    LaunchedEffect(state.permissionRequestTrigger) {
        if (state.permissionRequestTrigger > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onPermissionResult(true)
            }
        }
    }

    LaunchedEffect(state.advanceToModelSelection) {
        if (state.advanceToModelSelection) {
            viewModel.onAdvancedToModelSelection()
        }
    }

    if (state.showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onRationaleDismissed() },
            title = { Text(stringResource(R.string.notification_rationale_title)) },
            text = { Text(stringResource(R.string.notification_rationale_message)) },
            confirmButton = {
                TextButton(onClick = { viewModel.onRationaleConfirmed() }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onRationaleDismissed() }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = remember(state.reminderHour, state.reminderMinute) {
            TimePickerState(
                initialHour = state.reminderHour,
                initialMinute = state.reminderMinute,
                is24Hour = true
            )
        }
        AlertDialog(
            onDismissRequest = onDismissTimePicker,
            title = { Text(stringResource(R.string.setup_reminder_time_label)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onTimeSelected(timePickerState.hour, timePickerState.minute)
                    onDismissTimePicker()
                }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissTimePicker) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = state.habitName,
            onValueChange = { viewModel.onHabitNameChanged(it) },
            label = { Text(stringResource(R.string.habit_input_hint)) },
            isError = state.habitNameError != null,
            supportingText = state.habitNameError?.let { error ->
                {
                    Text(
                        when (error) {
                            "habit_name_required" -> stringResource(R.string.setup_habit_name_required)
                            "habit_name_too_long" -> stringResource(R.string.setup_habit_name_too_long)
                            else -> error
                        }
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!state.notificationDenied) {
            Text(
                text = stringResource(R.string.setup_reminder_time_label),
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            val formatter = remember {
                DateTimeFormatter.ofPattern("HH:mm")
            }
            val safeHour = state.reminderHour.coerceIn(0, 23)
            val safeMinute = state.reminderMinute.coerceIn(0, 59)
            val timeFormatted = remember(safeHour, safeMinute) {
                java.time.LocalTime.of(safeHour, safeMinute)
                    .format(formatter)
            }

            TextButton(onClick = onShowTimePicker) {
                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        } else {
            Text(
                text = stringResource(R.string.setup_reminders_off_badge),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { viewModel.onNextClicked() },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.habitName.isNotBlank()
        ) {
            Text(text = stringResource(R.string.setup_next))
        }
    }
}

@Composable
private fun ModelSelectionStep(
    viewModel: SetupViewModel,
    onNavigateToPreview: (String) -> Unit,
    onNavigateToCycleConfirmation: () -> Unit
) {
    val modelSelectionVm: ModelSelectionViewModel = androidx.hilt.navigation.compose.hiltViewModel()

    LaunchedEffect(Unit) {
        val s = viewModel.state.value
        if (s.advanceToPreview && s.selectedModelSlug != null) {
            val slug = s.selectedModelSlug!!
            viewModel.onAdvancedToPreview()
            onNavigateToPreview(slug)
        }
    }
    val modelSelected = viewModel.state.value.selectedModelSlug
    val currentStep = viewModel.state.value.currentStep
    LaunchedEffect(modelSelected, currentStep) {
        if (modelSelected != null && !viewModel.state.value.advanceToPreview && currentStep == SetupStep.MODEL_SELECTION) {
            viewModel.onModelChosen(modelSelected)
        }
    }

    ModelSelectionScreen(
        viewModel = modelSelectionVm,
        onModelSelected = { model ->
            viewModel.onModelSelected(model.slug)
        }
    )
}

@Composable
private fun CycleConfirmationStep(
    state: SetupUiState,
    viewModel: SetupViewModel,
    onNavigateToDayView: () -> Unit
) {
    LaunchedEffect(state.cycleLaunched) {
        if (state.cycleLaunched) {
            viewModel.onCycleLaunched()
            onNavigateToDayView()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ready to start?",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = state.habitName,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Day 1 of 30",
            style = MaterialTheme.typography.bodyLarge
        )

        if (state.selectedModelSlug != null) {
            Text(
                text = "Model: ${state.selectedModelSlug}",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (!state.notificationDenied) {
            val formatted = java.time.LocalTime.of(
                state.reminderHour.coerceIn(0, 23),
                state.reminderMinute.coerceIn(0, 59)
            ).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
            Text(
                text = "Daily reminder at $formatted",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Text(
                text = stringResource(R.string.reminders_off),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { viewModel.launchCycle() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Start 30 Days")
        }
    }
}
