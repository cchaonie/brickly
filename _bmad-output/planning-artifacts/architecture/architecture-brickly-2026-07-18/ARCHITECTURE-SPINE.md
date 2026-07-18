---
name: Brickly
type: architecture-spine
purpose: build-substrate
altitude: feature
paradigm: MVVM + Repository
scope: Brickly v1 Android app
status: final
created: 2026-07-18
updated: 2026-07-18
binds: [FR-1 through FR-12, NFR-1 through NFR-5]
sources: [prd-brickly-2026-07-18]
companions: []
---

# Architecture Spine — Brickly

## Design Paradigm

**MVVM with Repository** — the standard Android Jetpack pattern. Data flows one direction; Views never mutate state directly.

```
┌────────────────────────────────────────────────┐
│  View Layer (Activity / Fragment / Compose)    │
│  observes StateFlow, dispatches user intents   │
│  owns Filament lifecycle (Engine, Scene, View) │
└──────────────┬─────────────────────────────────┘
               │ collect StateFlow (render state)
┌──────────────▼─────────────────────────────────┐
│  ViewModel Layer                                │
│  orchestrates use-case logic                    │
│  exposes state, accepts intents                 │
│  manages cycle state, completion logic          │
└──────────────┬─────────────────────────────────┘
               │ suspend / Flow
┌──────────────▼─────────────────────────────────┐
│  Repository Layer                               │
│  single source of truth for data access         │
└──────────────┬─────────────────────────────────┘
               │ DAO
┌──────────────▼─────────────────────────────────┐
│  Room / SQLite                                  │
│  cycle state only                               │
│  (no brick positions — see AD-3)               │
└─────────────────────────────────────────────────┘
┌────────────────────────────────────────────────┐
│  DataStore                                      │
│  preferences (reminder time, notification flag) │
└─────────────────────────────────────────────────┘

Scenes (Filament): a ModelRenderer owned by the View layer
reads brick grid + completion count + gray flag from ViewModel
and applies them to the Filament Scene each frame.
```

## Invariants & Rules

### AD-1 — MVVM with Repository

- **Binds:** all features (FR-1—FR-12)
- **Prevents:** business logic leaking into View layer; ViewModels accessing data sources directly
- **Rule:** Every screen has a ViewModel that extends `androidx.lifecycle.ViewModel`. ViewModels expose `StateFlow<T>` for observational state and accept intent functions. Repositories (injected via manual DI or Hilt) are the only layer that accesses Room DAOs. Views (Activity / Fragment / Compose) collect StateFlow and never hold write references to DAOs. RecyclerView/Adapter state is driven by Flow, never by manual notifyDataSetChanged.

### AD-2 — Filament lifecycle matches View lifecycle

- **Binds:** FR-6, FR-7, FR-9, FR-10; NFR-1, NFR-2
- **Prevents:** rendering when View is off-screen; memory leaks from orphaned Engine instances; lifecycle mismatches causing GL context loss
- **Rule:** `FilamentEngine` and `Scene` instances are created in `onResume` / destroyed in `onPause` of the owning Fragment or Activity. The `UiHelper` (SurfaceView integration) is bound in `onSurfaceCreated`. The ViewModel supplies render state via `StateFlow<RenderState>`; the View layer observes it and enqueues scene mutations on Filament's render thread. Never hold a reference to `Engine` or `Renderer` in a ViewModel.

**`RenderState` shape:**
```kotlin
data class RenderState(
    val modelSlug: String,
    val dayIndex: Int,           // 0..30 — number of completed days
    val totalBricks: Int,        // T from model definition
    val bricksVisible: Int,      // dayIndex * (T / 30)
    val isGrayed: Boolean,       // true if cycle failed
    val isComplete: Boolean      // true if dayIndex == 30 and !isGrayed
)
```

### AD-3 — Brick state is derived, never stored

- **Binds:** FR-7, FR-8, FR-9; NFR-3
- **Prevents:** persisting per-brick position data; divergence between completion data and displayed state; bloating Room schema with brick-level rows
- **Rule:** The only persisted data is `completed_dates: List<Long>` (timestamps of daily completions) and `cycle_started_at: Long`. At render time, `dayIndex = completed_dates.size()` — this is the count of distinct calendar days (by local date, not UTC) on which completion occurred, capped at 30. Brick positions are computed from `dayIndex * (T/30)` into the model's brick grid definition. Failed/grayed state is a render-time flag (`isGrayed: Boolean`), not a separate data row. If day index changes (e.g. reinstall with restored data), the visual state recovers from the raw completion data — no brick position drift.

### AD-4 — Model data is read-only, bundled in APK

- **Binds:** FR-4, FR-10; NFR-4
- **Prevents:** network calls at model-select time; runtime modification of model data; needing internet permission for any feature
- **Rule:** Each model is a single JSON file containing `BrickGrid { bricks: [{x: Float, y: Float, z: Float, r: Int, g: Int, b: Int}] }` plus metadata `{slug, displayName, totalBricks, thumbnailPath}` placed in `src/main/assets/models/{slug}/model.json`. A `ModelRegistry` singleton (housed in `data/repository/`) loads all models at first cold start into an in-memory cache. Brick grid is deserialized with `kotlinx.serialization.json`. No network fetch. No runtime asset mutation.

### AD-5 — Single-activity architecture

- **Binds:** navigation (FR-1→FR-12)
- **Prevents:** multiple Filament Engine instances colliding across Activity boundaries; fragment lifecycle complexity
- **Rule:** One Activity. All screens are Fragments or Compose destinations navigated via `NavController` using a sealed `Route` class. The Filament `UiHelper` + `SurfaceView` lives inside the Day View fragment only. Gallery Detail renders the model using the same `ModelRenderer` class but creates its own Filament `Engine`/`Scene` pair in its own lifecycle — Gallery and Day View are never visible simultaneously, so resource contention does not occur. The Activity owns nothing Filament-specific.

**Routes:**
```kotlin
sealed class Route(val path: String) {
    object Onboarding : Route("onboarding")
    object Setup : Route("setup/{modelSlug?}")
    object DayView : Route("day")
    object Gallery : Route("gallery")
    data class GalleryDetail(val cycleId: Long) : Route("gallery/$cycleId")
    object Preferences : Route("preferences")
}
```

### AD-6 — Zero-network runtime

- **Binds:** NFR-4
- **Prevents:** accidental internet permission; dependency on remote services that introduce latency, failure modes, or privacy exposure
- **Rule:** `AndroidManifest.xml` declares only `POST_NOTIFICATIONS` permission. No Retrofit, OkHttp, Firebase, or any network library in `build.gradle`. No `INTERNET` permission. The app is fully offline after installation. Crash reporting libraries (if used) must support offline-only mode or be excluded.

## Consistency Conventions

| Concern | Convention |
|---|---|---|
| Naming (entities) | `CycleState`, `HabitEntry`, `ModelDefinition`, `BrickGrid`, `RenderState` |
| Naming (files) | One class per file. ViewModels in `.viewmodel.`, Repos in `.data.`, Models in `.model.`, Views in `.ui.` |
| IDs | Cycle: `Long` (auto-generated Room PK). Model: `String` slug (e.g. `optimus-prime`). Date: `Long` (epoch millis, UTC for storage, local for display). |
| State mutation | ViewModels use `MutableStateFlow` internally, expose read-only `StateFlow`. Repositories expose `Flow<T>` from Room. |
| Error handling | ViewModels catch-and-map to sealed `UiState<T>`: `Loading | Success(data) | Error(message)`. Never crash on a data miss — show a placeholder. |
| Entity→Domain mapping | `CycleEntity.toDomain(): CycleState` and `CycleState.toEntity(): CycleEntity` extension functions in the `data/local/entity/` package. One field→one field; add a new field to both simultaneously. |

## Stack

| Name | Version | Purpose |
|---|---|---|
| Kotlin | 2.1.x | Language |
| AGP | 8.8.x | Android build |
| Gradle | 8.12.x | Build system |
| KSP | 2.1.x-1.0.x | Annotation processing for Room + Hilt |
| Filament | 1.74.0 | 3D rendering engine |
| Room | 2.7.x | Cycle + completion date persistence |
| DataStore | 1.1.x | Preferences (reminder time, notification flag) |
| Compose (Material 3) | 2026 stable | UI toolkit (preferred; Fragments substitutable per AD-1 note) |
| Navigation Compose | 2.8.x | Navigation |
| Hilt | 2.53.x | Dependency injection |
| Lottie | 6.6.x | Day-30 celebration animation (NFR-5) |
| Kotlinx Serialization | 1.7.x | Model JSON asset deserialization |
| Kotlinx Coroutines | 1.9.x | Async |

[ASSUMPTION: Compose is preferred. If the author is more comfortable with Fragments, substitutable — the MVVM separation is the binding constraint, not the UI toolkit. Lottie is a placeholder — a Compose animation or simple particle View also works; pick the simplest thing that looks good.]

## Structural Seed

### Context View

```mermaid
graph TB
    subgraph "Device"
        App[Brickly App<br/>Single Activity]
        SQLite[(Room SQLite<br/>cycle state)]
        Assets[APK Assets<br/>model definitions]
        Notification[Android Notification<br/>Manager]
    end

    User((User)) -->|tap, rotate, zoom| App
    App -->|render| Display[Screen]
    App -->|schedule| Notification
    Notification -->|trigger at reminder time| App
```

### Core Entity Relationship

```mermaid
erDiagram
    CYCLE ||--o{ COMPLETED_DATE : has
    CYCLE {
        long id PK
        string habitName
        string modelSlug
        long startedAt
        int dayCount
        string status "active|completed|failed"
    }
    COMPLETED_DATE {
        long id PK
        long cycleId FK
        long completedAt
    }
    MODEL_DEFINITION ||--o{ CYCLE : selected
    MODEL_DEFINITION {
        string slug PK
        string displayName
        int totalBricks
        string thumbnailPath
    }
    PREFERENCES {
        string reminderTime "HH:mm"
        bool notificationsGranted
    }
```

Note: `PREFERENCES` lives in DataStore, not Room. Only `CYCLE` and `COMPLETED_DATE` are Room entities.

### Source Tree

```text
app/
  src/
    main/
      java/com/brickly/
        BricklyApp.kt                  # Application class, Hilt entry
        MainActivity.kt                # Single Activity, NavHost
        navigation/
          NavGraph.kt                  # Route definitions
        ui/
          onboarding/                  # FR-1
          setup/                       # FR-2—FR-5
          dayview/                     # FR-6—FR-9, Filament viewport
          gallery/                     # FR-10
          preferences/                 # FR-12
        viewmodel/
          OnboardingViewModel.kt
          SetupViewModel.kt
          DayViewModel.kt
          GalleryViewModel.kt
          PreferencesViewModel.kt
        data/
          repository/
            CycleRepository.kt
            ModelRepository.kt        # includes ModelRegistry
            PreferencesRepository.kt  # wraps DataStore
          local/
            BricklyDatabase.kt        # Room database
            dao/
              CycleDao.kt
            entity/
              CycleEntity.kt
              CompletedDateEntity.kt
        model/
          CycleState.kt                # domain model
          ModelDefinition.kt           # asset metadata
          BrickGrid.kt                 # brick position data
          RenderState.kt               # state consumed by Filament view
        render/
          ModelRenderer.kt             # Filament Scene + RenderableManager
          BrickInstance.kt             # single brick transform + color
          CameraController.kt          # orbit + pinch controls
        notification/
          ReminderScheduler.kt         # FR-11
      assets/
        models/
          optimus-prime/
            model.json                 # metadata
            grid.bin                   # brick grid (x,y,z,color)
          castle/
            ...
```

## Capability → Architecture Map

| Capability / Area | Lives in | Governed by |
|---|---|---|
| Onboarding | `ui/onboarding/` | AD-1, AD-5 |
| Setup (habit + model) | `ui/setup/` | AD-1, AD-4 |
| Day View + check-in | `ui/dayview/`, `render/` | AD-1, AD-2, AD-3 |
| Miss detection | `viewmodel/DayViewModel.kt` | AD-3 |
| Model rendering | `render/ModelRenderer.kt` | AD-2, AD-3, AD-4 |
| Gallery | `ui/gallery/` | AD-1, AD-3 |
| Reminders | `notification/ReminderScheduler.kt` | AD-6 |
| Preferences | `ui/preferences/` | AD-1 |

## Deferred

| Decision | Why deferred |
|---|---|
| IAP model pack download mechanism | No functional impact on v1 core loop. When v1 has bundled models only, there is nothing to download. Revisit with monetization implementation. |
| Manual brick placement (interactive mode) | Scoped out of v1 per PRD §6.2. When picked up, the interactive transform system will need camera raycasting, brick snapping, and undo — a significant addition to the render layer. |
| Cloud sync / backup | Scoped out of v1. When picked up, a `SyncAdapter` or WorkManager job will serialize cycle data to an opaque blob; the `derived brick state` rule (AD-3) makes this simpler since only completion timestamps and cycle metadata need sync. |
| Crash reporting | Defer until first beta. If included, must not add `INTERNET` permission; consider a log-to-file approach with manual export. |
| Widgets / Wear OS | No watch UI in v1. The feature is just views on existing data — no architecture changes needed when picked up. |
| Lint / style config | Deferred to first CI setup. Standard Kotlin + detekt/ktlint config. |
