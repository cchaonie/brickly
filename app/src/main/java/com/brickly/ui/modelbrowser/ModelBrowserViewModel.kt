package com.brickly.ui.modelbrowser

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CycleEntity
import com.brickly.data.repository.ModelRegistry
import com.brickly.model.ModelData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ModelBrowserViewModel @Inject constructor(
    private val modelRegistry: ModelRegistry,
    private val cycleDao: CycleDao
) : ViewModel() {

    val activeCycle: StateFlow<CycleEntity?> = cycleDao.observeActiveCycle()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun loadModels(): List<ModelData> = modelRegistry.loadModels()
}
