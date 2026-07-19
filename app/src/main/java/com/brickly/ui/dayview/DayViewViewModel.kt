package com.brickly.ui.dayview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.repository.CycleRepository
import com.brickly.data.repository.ModelRegistry
import com.brickly.data.repository.UserPreferencesRepository
import com.brickly.model.ModelData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DayViewState(
    val cycle: CycleInfo? = null,
    val model: ModelData? = null,
    val isTodayCompleted: Boolean = false,
    val completedCount: Int = 0,
    val showCelebration: Boolean = false,
    val showLossModal: Boolean = false,
    val showNewCycleConfirmation: Boolean = false,
    val isLoading: Boolean = true
)

data class CycleInfo(
    val id: Long,
    val habitName: String,
    val modelSlug: String,
    val dayCount: Int,
    val isActive: Boolean
)

@HiltViewModel
class DayViewViewModel @Inject constructor(
    private val cycleRepository: CycleRepository,
    private val modelRegistry: ModelRegistry,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DayViewState())
    val state: StateFlow<DayViewState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                cycleRepository.observeActiveCycle(),
                preferencesRepository.reminderHour,
                preferencesRepository.reminderMinute
            ) { cycle, _, _ -> cycle }
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)
                .collect { cycle ->
                    if (cycle == null) {
                        _state.value = DayViewState(isLoading = false)
                        return@collect
                    }

                    val completedDates = cycleRepository.getCompletedDates(cycle.id)
                    val todayDone = cycleRepository.isTodayCompleted(completedDates)
                    val missed = cycleRepository.hasMissedDay(completedDates)

                    if (missed && cycle.status.name == "ACTIVE") {
                        cycleRepository.failCycle(cycle.id)
                        _state.value = _state.value.copy(showLossModal = true)
                    }

                    val model = modelRegistry.getModel(cycle.modelSlug)
                    _state.value = DayViewState(
                        cycle = CycleInfo(
                            id = cycle.id,
                            habitName = cycle.habitName,
                            modelSlug = cycle.modelSlug,
                            dayCount = cycle.dayCount,
                            isActive = cycle.status.name == "ACTIVE"
                        ),
                        model = model,
                        isTodayCompleted = todayDone,
                        completedCount = completedDates.size,
                        isLoading = false
                    )
                }
        }
    }

    fun onCompleteToday() {
        val cycle = _state.value.cycle ?: return
        viewModelScope.launch {
            cycleRepository.completeToday(cycle.id, cycle.dayCount)

            val completedDates = cycleRepository.getCompletedDates(cycle.id)
            _state.value = _state.value.copy(
                isTodayCompleted = true,
                completedCount = completedDates.size
            )
            if (completedDates.size >= 30) {
                cycleRepository.completeCycle(cycle.id)
                _state.value = _state.value.copy(showCelebration = true)
            }
        }
    }

    fun onRequestNewCycle() {
        _state.value = _state.value.copy(showNewCycleConfirmation = true)
    }

    fun onConfirmNewCycle() {
        _state.value = _state.value.copy(showNewCycleConfirmation = false)
    }

    fun onDismissNewCycleConfirmation() {
        _state.value = _state.value.copy(showNewCycleConfirmation = false)
    }

    fun onDismissCelebration() {
        _state.value = _state.value.copy(showCelebration = false)
    }

    fun onDismissLossModal() {
        _state.value = _state.value.copy(showLossModal = false)
    }

    fun onStartNewCycle() {
        _state.value = _state.value.copy(showLossModal = false, showCelebration = false, showNewCycleConfirmation = false)
    }
}
