package com.brickly.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.repository.UserPreferencesRepository
import com.brickly.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val cycleDao: CycleDao
) : ViewModel() {

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val _startDestination = MutableStateFlow(Route.Onboarding.path)
    val startDestination: StateFlow<String> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val onboardingDone = preferencesRepository.onboardingCompleted.first()
            val activeCycle = withContext(Dispatchers.IO) { cycleDao.getActiveCycle() }

            _startDestination.value = when {
                !onboardingDone -> Route.Onboarding.path
                activeCycle == null -> Route.Setup.path
                else -> Route.DayView.path
            }
            _ready.value = true
        }
    }
}
