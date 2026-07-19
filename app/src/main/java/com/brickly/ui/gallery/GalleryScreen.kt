package com.brickly.ui.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.brickly.R

@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel,
    onCycleTapped: (Long) -> Unit,
    onNavigateToSetup: () -> Unit
) {
    val cyclesWithCount by viewModel.observeCyclesWithCounts().collectAsState(initial = emptyList())

    if (cyclesWithCount.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.no_cycles),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedButton(onClick = onNavigateToSetup) {
                    Text(stringResource(R.string.start_new_cycle))
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cyclesWithCount, key = { it.cycle.id }) { cwc ->
                CycleCard(
                    cycleWithCount = cwc,
                    onClick = { onCycleTapped(cwc.cycle.id) }
                )
            }
        }
    }
}

@Composable
private fun CycleCard(cycleWithCount: CycleWithCount, onClick: () -> Unit) {
    val cycle = cycleWithCount.cycle
    Card(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cycle.habitName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Model: ${cycle.modelSlug}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${cycleWithCount.completedCount}/30 days",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val statusText = when (cycle.status.name) {
                "COMPLETED" -> stringResource(R.string.complete)
                "FAILED" -> stringResource(R.string.failed)
                else -> cycle.status.name
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelLarge,
                color = when (cycle.status.name) {
                    "COMPLETED" -> MaterialTheme.colorScheme.primary
                    "FAILED" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
