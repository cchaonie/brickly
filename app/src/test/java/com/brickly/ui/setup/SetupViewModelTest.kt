package com.brickly.ui.setup

import app.cash.turbine.test
import com.brickly.data.local.dao.CycleDao
import com.brickly.data.repository.UserPreferencesRepository
import com.brickly.notification.ReminderScheduler
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetupViewModelTest {

    private val mockPrefsRepo = mockk<UserPreferencesRepository>(relaxed = true)
    private val mockCycleDao = mockk<CycleDao>(relaxed = true)
    private val mockReminderScheduler = mockk<ReminderScheduler>(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: SetupViewModel

    @BeforeEach
    fun setUp() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        every { mockPrefsRepo.notificationPermissionDenied } returns MutableStateFlow(false)
        every { mockPrefsRepo.reminderHour } returns MutableStateFlow(8)
        every { mockPrefsRepo.reminderMinute } returns MutableStateFlow(0)
        coEvery { mockPrefsRepo.setReminderTime(any(), any()) } returns Unit
        coEvery { mockPrefsRepo.setNotificationPermissionDenied(any()) } returns Unit

        viewModel = SetupViewModel(mockPrefsRepo, mockCycleDao, mockReminderScheduler)
        advanceUntilIdle()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `habit name longer than 99 chars shows error`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Short name")
        viewModel.onHabitNameChanged("A".repeat(100))

        viewModel.state.test {
            val state = awaitItem()
            assert(state.habitName == "Short name")
            assert(state.habitNameError == "habit_name_too_long")
        }
    }

    @Test
    fun `empty habit name shows error on next`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("   ")
        viewModel.onNextClicked()

        viewModel.state.test {
            val state = awaitItem()
            assert(state.habitNameError == "habit_name_required")
        }
    }

    @Test
    fun `valid habit name triggers permission request when notification not denied`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()

        viewModel.state.test {
            val state = awaitItem()
            assert(state.permissionRequestTrigger == 1)
        }
    }

    @Test
    fun `permission granted advances to model selection`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(true)
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assert(state.advanceToModelSelection)
        }
    }

    @Test
    fun `permission denied shows rationale dialog`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(false)

        viewModel.state.test {
            val state = awaitItem()
            assert(state.showRationaleDialog)
        }
    }

    @Test
    fun `rationale dismissed advances without reminder`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(false)
        viewModel.onRationaleDismissed()
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assert(state.advanceToModelSelection)
        }
    }

    @Test
    fun `rationale confirmed triggers second permission request`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(false)
        viewModel.onRationaleConfirmed()

        viewModel.state.test {
            val state = awaitItem()
            assert(!state.showRationaleDialog)
            assert(state.permissionRequestTrigger == 2)
        }
    }

    @Test
    fun `second permission denial advances without reminder`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(false)
        viewModel.onRationaleConfirmed()
        viewModel.onPermissionResult(false)
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assert(state.advanceToModelSelection)
            assert(!state.showRationaleDialog)
        }
    }

    @Test
    fun `when notification already denied next advances directly`() = runTest(testDispatcher) {
        val prefsRepo = mockk<UserPreferencesRepository>(relaxed = true)
        every { prefsRepo.notificationPermissionDenied } returns MutableStateFlow(true)
        every { prefsRepo.reminderHour } returns MutableStateFlow(8)
        every { prefsRepo.reminderMinute } returns MutableStateFlow(0)
        coEvery { prefsRepo.setNotificationPermissionDenied(any()) } returns Unit

        val vm = SetupViewModel(prefsRepo, mockCycleDao, mockReminderScheduler)
        advanceUntilIdle()

        vm.onHabitNameChanged("Exercise")
        vm.onNextClicked()
        advanceUntilIdle()

        vm.state.test {
            val state = awaitItem()
            assert(state.advanceToModelSelection)
        }
    }

    @Test
    fun `time selected updates state`() = runTest(testDispatcher) {
        viewModel.onTimeSelected(14, 30)

        viewModel.state.test {
            val state = awaitItem()
            assert(state.reminderHour == 14)
            assert(state.reminderMinute == 30)
        }
    }

    @Test
    fun `onAdvancedToModelSelection resets flag`() = runTest(testDispatcher) {
        viewModel.onHabitNameChanged("Exercise")
        viewModel.onNextClicked()
        viewModel.onPermissionResult(true)
        viewModel.onAdvancedToModelSelection()

        viewModel.state.test {
            val state = awaitItem()
            assert(!state.advanceToModelSelection)
        }
    }
}
