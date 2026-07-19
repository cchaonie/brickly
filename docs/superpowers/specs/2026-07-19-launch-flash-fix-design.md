# Launch Flash Fix — Design Spec

## Problem

On cold launch, the app flashes through 3-4 transient UI states before settling on the correct screen:

1. Onboarding screen renders briefly while DataStore resolves
2. DayView shows `CircularProgressIndicator` (isLoading = true)
3. DayView flashes "Start a new cycle" NoCycleView (Room's `stateIn` emits `null`)
4. Real DayView content finally renders

Each transition is instant — no animations — making the launch feel stuttery and unpolished.

## Solution: SplashScreen API + re-routing

Hold the system splash screen until async data resolves, then navigate directly to the correct destination (DayView, Setup, or Onboarding) — skipping all transient states.

## Changes

### 1. SplashScreen API in MainActivity

- Call `installSplashScreen()` before `setContent`
- Use `setKeepOnScreenCondition { !ready }` to hold the system splash until:
  - DataStore onboarding preference resolves
  - Room active cycle query resolves
- Once both resolve, the splash animates out, revealing the fully-loaded correct screen

### 2. SplashViewModel (new)

Hilt ViewModel scoped to MainActivity that:
- Injects `UserPreferencesRepository` + `CycleDao` directly
- On init, reads both async sources and exposes:
  - `ready: StateFlow<Boolean>` — true when both queries resolve
  - `startDestination: StateFlow<String>` — one of Route.Onboarding/Setup/DayView paths

### 3. NavGraph accepts dynamic startDestination

Add a `startDestination: String` parameter to `NavGraph`. MainActivity passes the value from SplashViewModel. Remove the hardcoded `Route.Onboarding.path`.

### 4. OnboardingScreen cleanup

Remove the `LaunchedEffect` auto-redirect logic (lines 33-37) — it's no longer needed since the user arrives at the correct screen. Keep the screen itself for new users who need onboarding.

### 5. Fix DayViewViewModel null emission

The `stateIn(SharingStarted.Eagerly, null)` + `.collect` pattern emits `null` before Room responds. Fix by collecting the `combine` Flow directly rather than wrapping in `stateIn`:

```kotlin
combine(
    cycleRepository.observeActiveCycle(),
    preferencesRepository.reminderHour,
    preferencesRepository.reminderMinute
) { cycle, _, _ -> cycle }
    .collect { cycleEntity ->
        // ... handle cycle
    }
```

This eliminates the initial `null` emission. The collect's first emission is Room's actual query result.

### 6. Theme setup for splash

Ensure `Theme.Brickly` has a proper `windowBackground` that matches the app's theme color, so the system splash screen shows a branded color rather than white.

## Files changed

| File | Change |
|---|---|
| `MainActivity.kt` | Add `installSplashScreen`, hold condition, inject SplashViewModel |
| `NavGraph.kt` | Accept `startDestination` parameter, pass to NavHost |
| `SplashViewModel.kt` (new) | Determine start destination from DataStore + Room |
| `OnboardingScreen.kt` | Remove LaunchedEffect auto-redirect |
| `DayViewViewModel.kt` | Replace `stateIn` + `collect` with direct `collect` |
| `themes.xml` | Possibly set `windowBackground` for splash branding |

## Launcher flow comparison

**Before:**
System splash → Onboarding flash → DayView spinner → NoCycleView flash → DayView content

**After:**
System splash (held) → DayView content (already loaded)

## Edge cases

- **First launch (no onboarding, no cycle):** Splash → Onboarding (user sees it intentionally)
- **Onboarding done, no active cycle:** Splash → Setup
- **Onboarding done, active cycle exists:** Splash → DayView (fully loaded)
- **DataStore slow / DB slow:** Splash stays held, user sees branded system splash until ready
