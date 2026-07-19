# Brickly — AGENTS.md

## Project

Native Android (Kotlin 2.1.0) gamified habit tracker. 30-day cycles: each daily completion adds bricks to a 3D model; missed days permanently gray it out. Compose Material 3 UI, Google Filament 3D (local AAR), Room + DataStore persistence, Hilt DI.

## Developer commands

| Command | Purpose |
|---|---|
| `./gradlew test` | Unit tests (JUnit 5 Platform) |
| `./gradlew assembleDebug` | Debug APK |
| `./gradlew assembleRelease` | Release APK (ProGuard minified) |
| `./gradlew lint` | Android lint |
| `./gradlew kspKotlin` | Run KSP annotation processing |

No typecheck-only command — Kotlin compilation is the typechecker.

## Testing quirks

- **JUnit 5**, not JUnit 4. `testOptions { unitTests.all { it.useJUnitPlatform() } }` is configured.
- **MockK** for mocking (not Mockito). Use `mockk()`, `every`/`coEvery`, relaxed mocks.
- **Turbine** for `StateFlow` testing (`awaitItem()`).
- Coroutine tests use `runTest` with `StandardTestDispatcher` + `Dispatchers.setMain`/`resetMain` in `@BeforeEach`/`@AfterEach`.
- Test naming convention: Given/When/Then style (e.g. `habit name longer than 99 chars shows error`).

## Architecture notes

- Single module (`:app`), namespace `com.brickly`. Single-activity, `NavController` + sealed `Route` class.
- Hilt: `@HiltAndroidApp` → `BricklyApp.kt`, `@AndroidEntryPoint` → `MainActivity.kt`.
- Room: 2 entities (`CycleEntity`, `CompletedDateEntity`), version **1** (no migrations yet), `exportSchema = true`. KSP-processed.
- `CycleRepository` is the central data access layer. `dayCount` on `CycleEntity` is stored but **never incremented** — count derived from `completed_dates` size.
- **Brick state is derived, never stored.** Only `completed_dates` timestamps are persisted.
- 3D rendering: currently uses Canvas-based software renderers (`ModelPreviewView`, `ProgressiveModelView`). Filament GPU rendering is the planned future path.
- Filament is bundled as `app/libs/filament-v1.74.0-android.aar` (local AAR, not Maven).
- Model data: read-only JSON in `app/src/main/assets/models/` (3 sample models: cabin, eiffel-tower, race-car).
- **Zero-network runtime.** Only `POST_NOTIFICATIONS` permission declared.
- i18n: English (`values/`) + Simplified Chinese (`values-zh/`).

## Build config

| Setting | Value |
|---|---|
| compileSdk / targetSdk | 35 |
| minSdk | 26 |
| Kotlin | 2.1.0 |
| AGP | 8.8.0 |
| Gradle | 8.12 (wrapper) |
| Compose BOM | 2026.05.00 |
| Java target | 17 |

Compose compiler plugin is built into Kotlin 2.1.0+ (`org.jetbrains.kotlin.plugin.compose`).

## BMAD tooling

`.agents/skills/`, `_bmad/`, `.opencode/commands/` contain the BMAD development methodology system (agent personas, workflows, skills). Not part of the app runtime. Planning artifacts (PRD, architecture, epics) live in `_bmad-output/`.
