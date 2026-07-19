package com.brickly.ui.dayview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.brickly.R
import com.brickly.data.repository.ModelRegistry
import com.brickly.render.ProgressiveModelView

@Composable
fun DayViewScreen(
    viewModel: DayViewViewModel,
    onNavigateToSetup: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToPreferences: () -> Unit = {},
    onStartNewCycle: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.showCelebration) {
        if (state.showCelebration) {
            // will trigger celebration view
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val cycle = state.cycle
    if (cycle == null) {
        NoCycleView(onNavigateToSetup = onNavigateToSetup)
        return
    }

    if (state.showLossModal) {
        LossModalView(
            onDismiss = { viewModel.onDismissLossModal() },
            onStartNewCycle = {
                viewModel.onStartNewCycle()
                onStartNewCycle()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onNavigateToGallery) {
                Text(text = "Gallery")
            }
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(onClick = onNavigateToPreferences) {
                Text(text = "Settings")
            }
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(onClick = onNavigateToSetup) {
                Text(text = "New")
            }
        }

        Text(
            text = stringResource(R.string.day_prefix),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${cycle.dayCount + 1} / 30",
            style = MaterialTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = cycle.habitName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (state.isTodayCompleted) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.complete_today),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val modelData = state.model
            if (modelData != null) {
                AndroidView(
                    factory = { context ->
                        ProgressiveModelView(
                            context = context,
                            model = modelData,
                            completedCount = state.completedCount
                        )
                    },
                    update = { view ->
                        view.updateProgress(state.completedCount)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!state.isTodayCompleted) {
            Button(
                onClick = { viewModel.onCompleteToday() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.complete_today))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun NoCycleView(onNavigateToSetup: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.start_cycle_prompt),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onNavigateToSetup) {
            Text(text = stringResource(R.string.start_new_cycle))
        }
    }
}

@Composable
private fun LossModalView(
    onDismiss: () -> Unit,
    onStartNewCycle: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cycle Lost",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "You missed a day. Your cycle has ended.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.i_understand))
                }
                Button(onClick = onStartNewCycle) {
                    Text(text = stringResource(R.string.start_new_cycle))
                }
            }
        }
    }
}
