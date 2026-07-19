package com.brickly.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.local.entity.CycleEntity
import com.brickly.data.repository.UserPreferencesRepository
import com.brickly.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SetupStep {
    HABIT_CREATION,
    MODEL_SELECTION,
    CYCLE_CONFIRMATION
}

data class SetupUiState(
    val currentStep: SetupStep = SetupStep.HABIT_CREATION,
    val habitName: String = "",
    val habitNameError: String? = null,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val notificationDenied: Boolean = false,
    val showRationaleDialog: Boolean = false,
    val isSecondPermissionAttempt: Boolean = false,
    val isProcessing: Boolean = false,
    val permissionRequestTrigger: Int = 0,
    val advanceToModelSelection: Boolean = false,
    val selectedModelSlug: String? = null,
    val advanceToPreview: Boolean = false,
    val cycleLaunched: Boolean = false
)

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val cycleDao: CycleDao,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    val notificationDenied: StateFlow<Boolean> = preferencesRepository.notificationPermissionDenied
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val reminderHour: StateFlow<Int> = preferencesRepository.reminderHour
        .stateIn(viewModelScope, SharingStarted.Eagerly, 8)

    val reminderMinute: StateFlow<Int> = preferencesRepository.reminderMinute
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    init {
        viewModelScope.launch {
            preferencesRepository.notificationPermissionDenied.collect { denied ->
                _state.update { it.copy(notificationDenied = denied) }
            }
        }
    }

    fun onHabitNameChanged(name: String) {
        if (name.length > 99) {
            _state.update { it.copy(habitNameError = "habit_name_too_long") }
            return
        }
        _state.update {
            it.copy(habitName = name, habitNameError = null)
        }
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        _state.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    }

    fun onNextClicked() {
        val s = _state.value
        if (s.isProcessing || s.advanceToModelSelection) return
        val trimmed = s.habitName.trim()
        if (trimmed.isBlank()) {
            _state.update { it.copy(habitNameError = "habit_name_required") }
            return
        }
        _state.update { it.copy(habitName = trimmed, habitNameError = null) }
        if (s.notificationDenied) {
            advanceWithHabit(withoutReminder = true)
        } else {
            _state.update {
                it.copy(
                    isProcessing = true,
                    permissionRequestTrigger = it.permissionRequestTrigger + 1
                )
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(isProcessing = false) }
        if (granted) {
            advanceWithHabit(withoutReminder = false)
        } else if (_state.value.isSecondPermissionAttempt) {
            _state.update { it.copy(isSecondPermissionAttempt = false) }
            advanceWithHabit(withoutReminder = true)
        } else {
            _state.update { it.copy(showRationaleDialog = true) }
        }
    }

    fun onRationaleConfirmed() {
        _state.update {
            it.copy(
                showRationaleDialog = false,
                isSecondPermissionAttempt = true,
                permissionRequestTrigger = it.permissionRequestTrigger + 1
            )
        }
    }

    fun onRationaleDismissed() {
        _state.update { it.copy(showRationaleDialog = false, isProcessing = false) }
        advanceWithHabit(withoutReminder = true)
    }

    private fun advanceWithHabit(withoutReminder: Boolean) {
        viewModelScope.launch {
            if (withoutReminder) {
                preferencesRepository.setNotificationPermissionDenied(true)
            } else {
                preferencesRepository.setReminderTime(
                    _state.value.reminderHour,
                    _state.value.reminderMinute
                )
            }
            _state.update { it.copy(advanceToModelSelection = true, isProcessing = false) }
        }
    }

    fun onAdvancedToModelSelection() {
        _state.update {
            it.copy(
                advanceToModelSelection = false,
                currentStep = SetupStep.MODEL_SELECTION
            )
        }
    }

    fun onModelSelected(slug: String) {
        _state.update {
            it.copy(
                selectedModelSlug = slug,
                advanceToPreview = true
            )
        }
    }

    fun onAdvancedToPreview() {
        _state.update { it.copy(advanceToPreview = false) }
    }

    fun onModelChosen(slug: String) {
        _state.update {
            it.copy(
                selectedModelSlug = slug,
                currentStep = SetupStep.CYCLE_CONFIRMATION
            )
        }
    }

    fun launchCycle() {
        val s = _state.value
        val slug = s.selectedModelSlug ?: return
        viewModelScope.launch {
            cycleDao.failActiveCycles()
            val cycle = CycleEntity(
                habitName = s.habitName.trim(),
                modelSlug = slug,
                startedAt = System.currentTimeMillis(),
                dayCount = 0
            )
            cycleDao.insertCycle(cycle)

            if (!s.notificationDenied) {
                reminderScheduler.schedule(s.reminderHour, s.reminderMinute)
            }

            _state.update { it.copy(cycleLaunched = true) }
        }
    }

    fun onCycleLaunched() {
        _state.update { it.copy(cycleLaunched = false) }
    }
}
