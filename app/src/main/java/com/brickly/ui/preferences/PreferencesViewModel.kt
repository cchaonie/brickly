package com.brickly.ui.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.repository.UserPreferencesRepository
import com.brickly.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val cycleDao: CycleDao,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val reminderHour: StateFlow<Int> = preferencesRepository.reminderHour
        .stateIn(viewModelScope, SharingStarted.Eagerly, 8)

    val reminderMinute: StateFlow<Int> = preferencesRepository.reminderMinute
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val activeCycle = cycleDao.observeActiveCycle()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun updateReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setReminderTime(hour, minute)
            reminderScheduler.cancel()
            reminderScheduler.schedule(hour, minute)
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            cycleDao.deleteAllCycles()
            cycleDao.deleteAllCompletedDates()
            preferencesRepository.setOnboardingCompleted()
            reminderScheduler.cancel()
        }
    }
}
