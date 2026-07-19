# Launch Flash Fix Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Eliminate the multi-flash launch sequence (Onboarding → spinner → NoCycleView → content) by holding the system splash screen until routing data resolves.

**Architecture:** Use Android 12+ `installSplashScreen()` API to hold the system splash while a new `SplashViewModel` queries DataStore (onboarding status) + Room (active cycle). Once resolved, the splash animates out revealing the correct screen (DayView, Setup, or Onboarding) with data already loaded.

**Tech Stack:** Kotlin, Compose, Hilt, SplashScreen API, Room, DataStore

## Global Constraints

- minSdk 26 (SplashScreen API via `androidx.core:core-splashscreen` compat library — works back to API 23, well below our minSdk)
- Hilt injection for all ViewModels
- No new runtime dependencies; `core-splashscreen` is already available via `activity-compose` BOM
- All new files follow existing package structure (`com.brickly.ui.splash`)

---

### Task 1: Create SplashViewModel

**Files:**
- Create: `app/src/main/java/com/brickly/ui/splash/SplashViewModel.kt`

**Interfaces:**
- Produces: `ready: StateFlow<Boolean>` (false until DataStore + Room resolve), `startDestination: StateFlow<String>` (Route.Onboarding/Setup/DayView path)

- [ ] **Create SplashViewModel**

```kotlin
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
```

- [ ] **Commit**

```bash
git add app/src/main/java/com/brickly/ui/splash/SplashViewModel.kt
git commit -m "feat: add SplashViewModel for launch routing decision"
```

---

### Task 2: Update NavGraph to accept dynamic startDestination

**Files:**
- Modify: `app/src/main/java/com/brickly/navigation/NavGraph.kt:37`

**Interfaces:**
- Consumes: `startDestination: String` parameter
- Produces: NavHost uses the passed startDestination instead of hardcoded `Route.Onboarding.path`

- [ ] **Add startDestination parameter to NavGraph**

Replace:
```kotlin
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    filamentHolder: FilamentHolder? = null
) {
    NavHost(
        navController = navController,
        startDestination = Route.Onboarding.path
    ) {
```

With:
```kotlin
fun NavGraph(
    startDestination: String = Route.Onboarding.path,
    navController: NavHostController = rememberNavController(),
    filamentHolder: FilamentHolder? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
```

- [ ] **Commit**

```bash
git add app/src/main/java/com/brickly/navigation/NavGraph.kt
git commit -m "refactor: NavGraph accepts dynamic startDestination"
```

---

### Task 3: Integrate SplashScreen API + SplashViewModel in MainActivity

**Files:**
- Modify: `app/src/main/java/com/brickly/MainActivity.kt`

- [ ] **Update MainActivity**

```kotlin
package com.brickly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.brickly.navigation.NavGraph
import com.brickly.ui.splash.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var filamentHolder: FilamentHolder? = null
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        filamentHolder = FilamentHolder()

        splashScreen.setKeepOnScreenCondition { !splashViewModel.ready.value }

        setContent {
            val startDestination by splashViewModel.startDestination.collectAsState()
            val holder = remember { filamentHolder!! }
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        startDestination = startDestination,
                        filamentHolder = holder
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        filamentHolder?.destroy()
        super.onDestroy()
    }
}
```

Note: `installSplashScreen()` must be called *before* `super.onCreate()` for the API to intercept the splash surface correctly.

- [ ] **Commit**

```bash
git add app/src/main/java/com/brickly/MainActivity.kt
git commit -m "feat: hold system splash until SplashViewModel resolves routing"
```

---

### Task 4: Fix DayViewViewModel null emission

**Files:**
- Modify: `app/src/main/java/com/brickly/ui/dayview/DayViewViewModel.kt`

**Problem:** `stateIn(SharingStarted.Eagerly, null)` emits `null` immediately before Room responds, causing a "Start a new cycle" flash.

- [ ] **Replace stateIn with direct collect**

Replace the `combine(...).stateIn(...).collect { ... }` block with direct `.collect { ... }` on the combine:

```kotlin
init {
    viewModelScope.launch {
        combine(
            cycleRepository.observeActiveCycle(),
            preferencesRepository.reminderHour,
            preferencesRepository.reminderMinute
        ) { cycle, _, _ -> cycle }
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
```

And remove unused imports: `SharingStarted` and `stateIn` (check if still used elsewhere; `stateIn` was only used in this block). The unused imports can be cleaned up by the IDE, but explicitly remove them:

Remove:
```kotlin
import kotlinx.coroutines.flow.SharingStarted
```
```kotlin
import kotlinx.coroutines.flow.stateIn
```

- [ ] **Commit**

```bash
git add app/src/main/java/com/brickly/ui/dayview/DayViewViewModel.kt
git commit -m "fix: remove stateIn null emission in DayViewViewModel"
```

---

### Task 5: Remove auto-redirect from OnboardingScreen

**Files:**
- Modify: `app/src/main/java/com/brickly/ui/onboarding/OnboardingScreen.kt`
- Modify: `app/src/main/java/com/brickly/navigation/NavGraph.kt:47-51`

**Context:** OnboardingScreen had a `LaunchedEffect` that auto-redirected users who had already completed onboarding. With the splash-based routing, users only arrive at Onboarding if they haven't completed it — the auto-redirect is dead code.

- [ ] **Remove LaunchedEffect and onNavigateToDayView from OnboardingScreen**

```kotlin
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToSetup: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.onboarding_description),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                viewModel.onStart()
                onNavigateToSetup()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.onboarding_start))
        }
    }
}
```

Also clean up now-unused imports: `LaunchedEffect`, `collectAsState`, `getValue`.

- [ ] **Remove onNavigateToDayView from NavGraph Onboarding composable**

In `NavGraph.kt`, change the OnboardingScreen call from:
```kotlin
OnboardingScreen(
    viewModel = hiltViewModel(),
    onNavigateToSetup = { ... },
    onNavigateToDayView = { ... }
)
```
To:
```kotlin
OnboardingScreen(
    viewModel = hiltViewModel(),
    onNavigateToSetup = {
        navController.navigate(Route.Setup.createPath()) {
            popUpTo(Route.Onboarding.path) { inclusive = true }
        }
    }
)
```

- [ ] **Clean up unused imports in OnboardingViewModel**

Remove `SharingStarted` and `stateIn` imports from `OnboardingViewModel.kt` if they're no longer used (verify — `onboardingCompleted` still uses `stateIn` for the flow, so these imports stay).

Actually, check: `OnboardingViewModel.kt` line 26 uses `stateIn` and `SharingStarted`:
```kotlin
val onboardingCompleted: StateFlow<Boolean> = preferencesRepository.onboardingCompleted
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)
```
These imports are still needed. Only OnboardingScreen.kt imports need cleanup.

- [ ] **Commit**

```bash
git add app/src/main/java/com/brickly/ui/onboarding/OnboardingScreen.kt app/src/main/java/com/brickly/navigation/NavGraph.kt
git commit -m "refactor: remove onboarding auto-redirect (handled by splash routing)"
```

---

### Task 6: Verify build compiles

- [ ] **Run KSP + assembleDebug**

```bash
./gradlew kspKotlin assembleDebug
```

Expected: BUILD SUCCESSFUL

If any compile errors occur (e.g. unused import warnings treated as errors, missing import for `installSplashScreen`), fix them inline.

- [ ] **Run lint**

```bash
./gradlew lint
```

Expected: No new errors

---

### Task 7: Verify tests still pass

- [ ] **Run unit tests**

```bash
./gradlew test
```

Expected: All tests pass

If any tests fail due to the DayViewViewModel changes (tests might mock `stateIn` behavior), fix the test to work with direct `collect`.
