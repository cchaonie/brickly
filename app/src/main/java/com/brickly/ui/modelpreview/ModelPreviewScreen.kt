package com.brickly.ui.modelpreview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.brickly.R
import com.brickly.model.ModelData
import com.brickly.render.ModelPreviewView

@Composable
fun ModelPreviewScreen(
    model: ModelData,
    onChooseModel: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                ModelPreviewView(context, model)
            },
            modifier = Modifier.fillMaxSize()
        )

        Button(
            onClick = onChooseModel,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        ) {
            Text(text = stringResource(R.string.model_choose_this))
        }
    }
}
