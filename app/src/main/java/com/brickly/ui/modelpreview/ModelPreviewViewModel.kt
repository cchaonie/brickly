package com.brickly.ui.modelpreview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ModelPreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val modelRegistry: ModelRegistry
) : ViewModel() {

    val model: ModelData? = run {
        val slug = savedStateHandle.get<String>("modelSlug") ?: return@run null
        modelRegistry.getModel(slug)
    }
}
