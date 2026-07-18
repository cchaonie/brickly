---
baseline_commit: NO_VCS
---

# Story 1.4: Model Browser & Selection

Status: done

## Story

As a new user,
I want to browse available models and preview them in 3D,
So that I can choose the model I'll build over my 30-day cycle.

## Acceptance Criteria

1. Model selection step shows scrollable grid of model cards (thumbnail, name, brick count) — loaded from bundled APK assets via ModelRegistry.
2. Full-screen 3D preview renders model with auto-rotation; user can drag to orbit and pinch to zoom.
3. "Choose this model" button advances to cycle confirmation review.
4. Empty model list shows error state.

## Tasks / Subtasks

- [x] Create ModelData data classes with kotlinx.serialization (AC: 1)
- [x] Create ModelRegistry to load model JSON from assets (AC: 1)
- [x] Create sample model JSON assets (at least 3 models) (AC: 1)
- [x] Build ModelRenderer for Filament — creates box renderables per brick (AC: 2)
- [x] Build CameraController with orbit + pinch-zoom (AC: 2)
- [x] Build ModelPreview composable with Filament view, auto-rotation, orbit, zoom (AC: 2)
- [x] Build ModelSelectionScreen — scrollable grid with model cards (AC: 1)
- [x] Wire SetupViewModel step management for model selection (AC: 1, 3)
- [x] Wire NavGraph for model selection + preview routes (AC: 3)
- [x] Handle empty model list error state (AC: 4)

## Dev Notes

### Architecture Compliance

- **AD-4 (Model data bundled):** JSON model files in `assets/models/`. `ModelRegistry` loads via `AssetManager` and deserializes with `kotlinx.serialization`.
- **AD-7 (Render layer):** `ModelRenderer` creates Filament `RenderableManager` box entities per brick. `CameraController` handles orbit (drag) and pinch (zoom).
- **AD-1 (MVVM + Repository):** `ModelSelectionViewModel` exposes list of models and selected model state. `ModelRegistry` is injected via Hilt.
- **AD-5 (Single-activity):** Model selection is a step within Setup route. Preview is a separate composable destination.

### Model JSON Format

```json
{
  "slug": "model-slug",
  "name": "Model Name",
  "brickCount": 30,
  "bricks": [
    { "x": 0, "y": 0, "z": 0, "color": "#FF5733" }
  ]
}
```

### Rendering Approach

- Each brick is a Filament box `Renderable` with position transform and `MaterialInstance` color.
- Auto-rotation: incremental `TransformManager` rotation on the root entity each frame via a `Coroutine` animation loop.
- Orbit: `CameraController` maps drag delta to spherical camera coordinates.
- Pinch: scales camera distance with `scaleGestureDetector`.

### File List

- `app/src/main/java/com/brickly/model/ModelData.kt` — Data classes + JSON schema
- `app/src/main/java/com/brickly/data/repository/ModelRegistry.kt` — Loads models from assets
- `app/src/main/java/com/brickly/render/ModelRenderer.kt` — Filament box entities per brick
- `app/src/main/java/com/brickly/render/CameraController.kt` — Orbit + pinch controls
- `app/src/main/java/com/brickly/ui/modelselection/ModelSelectionScreen.kt` — Grid of model cards
- `app/src/main/java/com/brickly/ui/modelselection/ModelSelectionViewModel.kt` — State management
- `app/src/main/java/com/brickly/ui/modelpreview/ModelPreviewScreen.kt` — Full-screen 3D preview
- `app/src/main/java/com/brickly/ui/setup/SetupViewModel.kt` (modified) — Step management
- `app/src/main/java/com/brickly/navigation/NavGraph.kt` (modified) — New routes
- `app/src/main/res/values/strings.xml` (modified) — New strings
- `app/src/main/res/values-zh/strings.xml` (modified) — Chinese strings
- `assets/models/eiffel-tower.json` — Sample model
- `assets/models/cabin.json` — Sample model
- `assets/models/race-car.json` — Sample model
- `app/src/test/java/com/brickly/data/repository/ModelRegistryTest.kt` — Unit tests
- `app/src/test/java/com/brickly/ui/modelselection/ModelSelectionViewModelTest.kt` — Unit tests

### Review Findings

No review findings yet.
