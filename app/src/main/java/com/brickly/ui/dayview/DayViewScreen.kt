package com.brickly.ui.dayview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.brickly.R
import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import com.brickly.render.ProgressiveModelView

@Composable
fun DayViewScreen(
    viewModel: DayViewViewModel,
    onNavigateToSetup: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToPreferences: () -> Unit = {},
    onNavigateToModelBrowser: () -> Unit = {},
    onStartNewCycle: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(state.showCelebration) {
        if (state.showCelebration) {
            // celebration overlay will display declaratively below
        }
    }

    var previousCompletedCount by remember { mutableStateOf(state.completedCount) }
    var triggerBrickPop by remember { mutableStateOf(false) }

    LaunchedEffect(state.isTodayCompleted) {
        if (state.isTodayCompleted && state.completedCount > previousCompletedCount) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            triggerBrickPop = true
            previousCompletedCount = state.completedCount
        }
    }

    val brickPopScale by animateFloatAsState(
        targetValue = if (triggerBrickPop) 1.08f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "brickPopScale"
    )

    LaunchedEffect(brickPopScale) {
        if (brickPopScale >= 1.07f) {
            kotlinx.coroutines.delay(150)
            triggerBrickPop = false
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

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.showNewCycleConfirmation) {
            AlertDialog(
                onDismissRequest = { viewModel.onDismissNewCycleConfirmation() },
                title = { Text("Start a new cycle?") },
                text = {
                    Text("This will end your current cycle and you'll lose any incomplete days.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.onConfirmNewCycle()
                        onNavigateToSetup()
                    }) {
                        Text("Start New")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.onDismissNewCycleConfirmation() }) {
                        Text("Cancel")
                    }
                }
            )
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

        if (state.showCelebration && cycle != null) {
            CelebrationOverlay(
                model = state.model,
                habitName = cycle.habitName,
                completedCount = state.completedCount,
                onViewGallery = {
                    viewModel.onDismissCelebration()
                    onNavigateToGallery()
                },
                onStartNewCycle = {
                    viewModel.onDismissCelebration()
                    viewModel.onStartNewCycle()
                    onStartNewCycle()
                },
                onDismiss = { viewModel.onDismissCelebration() }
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                TextButton(
                    onClick = onNavigateToGallery,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "Gallery")
                }
                TextButton(
                    onClick = onNavigateToPreferences,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "Settings")
                }
                TextButton(
                    onClick = onNavigateToModelBrowser,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "Models")
                }
            }

            TextButton(
                onClick = { viewModel.onRequestNewCycle() },
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "New",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.day_prefix),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${state.completedCount} / 30",
            style = MaterialTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = cycle.habitName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        state.model?.name?.let { modelName ->
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = modelName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer(scaleX = brickPopScale, scaleY = brickPopScale)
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

            CompletedCheckmarkOverlay(
                visible = state.isTodayCompleted,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = !state.isTodayCompleted,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(300)
            ),
            exit = fadeOut(animationSpec = tween(200)) + scaleOut(
                targetScale = 0.8f,
                animationSpec = tween(200)
            )
        ) {
            Button(
                onClick = { viewModel.onCompleteToday() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.complete_today))
            }
        }

        AnimatedVisibility(
            visible = state.isTodayCompleted,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Text(
                text = stringResource(R.string.complete_today),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CompletedCheckmarkOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(300)) + scaleIn(
            initialScale = 0.6f,
            animationSpec = tween(300)
        ),
        exit = fadeOut(animationSpec = tween(200)) + scaleOut(
            targetScale = 0.6f,
            animationSpec = tween(200)
        ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(50)
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.complete_today),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CelebrationOverlay(
    model: ModelData?,
    habitName: String,
    completedCount: Int,
    onViewGallery: () -> Unit,
    onStartNewCycle: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Congratulations!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You completed all 30 days of",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = habitName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (model != null) {
                    Box(
                        modifier = Modifier
                            .height(200.dp)
                            .fillMaxWidth()
                    ) {
                        AndroidView(
                            factory = { context ->
                                ProgressiveModelView(
                                    context = context,
                                    model = model,
                                    completedCount = completedCount
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onViewGallery,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "View in Gallery")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onStartNewCycle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Start New Cycle")
                }
            }
        }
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
