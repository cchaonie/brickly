package com.brickly.ui.gallery

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.brickly.data.local.entity.CycleEntity
import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import com.brickly.render.ProgressiveModelView

@Composable
fun GalleryDetailScreen(
    cycle: CycleEntity,
    modelRegistry: ModelRegistry
) {
    val model = remember(cycle.modelSlug) { modelRegistry.getModel(cycle.modelSlug) }
    val completedCount = cycle.dayCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = cycle.habitName,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${cycle.dayCount}/30 days",
            style = MaterialTheme.typography.bodyLarge
        )

        val statusText = when (cycle.status.name) {
            "COMPLETED" -> "Complete"
            "FAILED" -> "Failed"
            else -> cycle.status.name
        }
        Text(
            text = "Status: $statusText",
            style = MaterialTheme.typography.bodyMedium,
            color = if (cycle.status.name == "FAILED")
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.primary
        )

        if (model != null) {
            AndroidView(
                factory = { context ->
                    ProgressiveModelView(
                        context = context,
                        model = model,
                        completedCount = if (cycle.status.name == "FAILED") 0 else completedCount
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }
    }
}
