package com.brickly.ui.modelselection

import androidx.lifecycle.ViewModel
import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ModelSelectionViewModel @Inject constructor(
    private val modelRegistry: ModelRegistry
) : ViewModel() {

    fun loadModels(): List<ModelData> {
        return modelRegistry.loadModels()
    }
}
