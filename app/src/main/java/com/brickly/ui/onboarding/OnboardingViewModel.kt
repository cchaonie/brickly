package com.brickly.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val cycleDao: CycleDao
) : ViewModel() {

    private val _hasActiveCycle = MutableStateFlow(false)
    val hasActiveCycle: StateFlow<Boolean> = _hasActiveCycle.asStateFlow()

    val onboardingCompleted: StateFlow<Boolean> = preferencesRepository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        viewModelScope.launch {
            _hasActiveCycle.value = cycleDao.getActiveCycle() != null
        }
    }

    fun onStart() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted()
        }
    }
}
