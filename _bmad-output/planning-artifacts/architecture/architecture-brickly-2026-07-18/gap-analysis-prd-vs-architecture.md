# Gap Analysis: PRD vs Architecture Spine

**Generated:** 2026-07-18
**Source PRD:** `prd-brickly-2026-07-18/prd.md`
**Architecture:** `architecture-brickly-2026-07-18/ARCHITECTURE-SPINE.md`
**Evaluator:** agent

---

## Method

Each FR (1–12) and NFR (1–5) from the PRD was checked against the architecture's invariants (AD-1–AD-6), source tree, entity relationship diagram, and capability map. A requirement is "covered" only if the architecture provides a structural home or explicit rule for its testable consequences.

---

## FR Coverage

### FR-1: Onboarding screen
**Status: Covered**
- `ui/onboarding/` package, AD-5 (single-activity nav routes it), OnboardingViewModel exists.
- "No skip" rule is a business constraint that lives in OnboardingViewModel by default.

### FR-2: Notification permission request
**Status: GAP**
- AD-6 declares `POST_NOTIFICATIONS` in manifest. ReminderScheduler covers the scheduling side.
- **Missing:** The two-attempt UX flow (rationale screen after first denial, second prompt, "Reminders off" badge). The architecture has no rule, no UI component, and no ViewModel state for the denial pathway.

### FR-3: Create habit
**Status: Partial gap**
- SetupViewModel, habitName on CycleEntity.
- **Missing:** No architecture-level rule for 99-char max length, empty/whitespace rejection, or the conditional reminder-time requirement (required if notifications granted, optional if denied).

### FR-4: Browse and select model
**Status: Covered**
- AD-4 (bundled assets, ModelRegistry, ModelDefinition). `ui/setup/` with 3D preview. Model gallery in capability map.

### FR-5: Cycle confirmation and launch
**Status: Covered (implicit)**
- SetupViewModel writes CycleEntity with `startedAt`. AD-4 locks model selection (models are read-only).
- "Start disabled until habit + model selected" is a UI invariant that lives in SetupViewModel but is not explicitly called out in architecture rules.

### FR-6: Display day view
**Status: Covered**
- `ui/dayview/` + AD-2 (Filament lifecycle) + AD-3 (render state from completion data). DayViewModel in source tree.

### FR-7: Complete daily habit
**Status: Partial gap**
- AD-3 covers derived brick state. DayViewModel records `completed_dates`.
- **Missing:** Placement animation (≤1s, non-blocking, bricks fly in / snap into place). Architecture has no animation layer, no rule for animation timing or non-blocking behavior.

### FR-8: Missed-day detection
**Status: Covered**
- AD-3 defines gray flag as render-time state. DayViewModel holds detection logic. Late notification tap → loss modal is a downstream rule but naturally lives in DayViewModel.

### FR-9: Day 30 completion
**Status: Partial gap**
- AD-2, AD-3 bind FR-9. Full-color render is the default (gray is the exception).
- **Missing:** Celebration animation mechanism (see NFR-5). No component or rule for one-time confetti/particle playback.

### FR-10: Display gallery
**Status: Covered**
- `ui/gallery/`, GalleryViewModel, AD-1. ERD supports cycle status query. Empty state and failed/complete badges are UI-level but the structure supports them.

### FR-11: Send daily reminder
**Status: Covered (implicit)**
- `notification/ReminderScheduler.kt`, AD-6. PendingIntent to main activity.
- "Suppress if today already completed" is a business rule not called out in architecture, but naturally lives in ReminderScheduler.

### FR-12: Manage preferences
**Status: Covered**
- `ui/preferences/`, PreferencesViewModel. Editable reminder time, read-only habit name during active cycle, "Delete all data" with confirmation. Structure supports it.

---

## NFR Coverage

### NFR-1: Performance (60 FPS, instanced rendering)
**Status: Partial gap**
- AD-2 binds NFR-1 and manages Filament lifecycle.
- **Missing:** No architecture rule committing to instanced rendering for the 5k–15k brick worst case. No 60 FPS target stated.

### NFR-2: Battery (render only when visible, pause on bg)
**Status: Covered**
- AD-2: Engine created in onResume / destroyed in onPause. This directly addresses the battery constraint.

### NFR-3: Storage (Room, no brick bitmaps)
**Status: Covered**
- AD-3 explicitly: "Brick state is derived, never stored." Room schema stores only `completed_dates` and `cycle_started_at`. No bitmap persistence.

### NFR-4: Permissions (only POST_NOTIFICATIONS)
**Status: Covered**
- AD-6: Manifest declares only `POST_NOTIFICATIONS`. No INTERNET, no network libraries, fully offline.

### NFR-5: Celebration animation (lightweight, no full-screen video)
**Status: GAP**
- **Not addressed anywhere in the architecture.** No component, no rule, no library choice, no performance constraint for the celebration animation. The architecture is silent on how Day-30 completion is visually communicated beyond "full color."

---

## Summary

| Category | Count |
|---|---|
| Fully covered | FR-1, FR-4, FR-6, FR-8, FR-10, FR-12, NFR-2, NFR-3, NFR-4 |
| Partial gap (minor) | FR-3, FR-5, FR-7, FR-9, NFR-1 |
| Real gap (unaddressed) | **FR-2** (notification denial UX flow), **NFR-5** (celebration animation) |

The two real gaps should be resolved before implementation:

1. **FR-2 gap** blocks a defined user journey (UJ-1 step 2 edge case). Add an AD or convention for the two-attempt permission flow and the "Reminders off" badge.
2. **NFR-5 gap** risks the Day-30 moment falling flat or being over-engineered mid-sprint. Add an AD or stack entry specifying the animation approach (Lottie + lightweight particle system, no full-screen video).
