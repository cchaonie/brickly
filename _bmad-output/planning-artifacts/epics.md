---
stepsCompleted: [step-01-validate-prerequisites, step-02-design-epics, step-03-create-stories, step-04-final-validation]
inputDocuments:
  - prd: planning-artifacts/prds/prd-brickly-2026-07-18/prd.md
  - architecture: planning-artifacts/architecture/architecture-brickly-2026-07-18/ARCHITECTURE-SPINE.md
---

# Brickly - Epic Breakdown

## Overview

This document provides the complete epic and story breakdown for Brickly, decomposing the requirements from the PRD and Architecture into implementable stories.

## Requirements Inventory

### Functional Requirements

FR-1: Onboarding screen — new user sees core mechanic explanation, single "Start" button.
FR-2: Notification permission request — two-attempt flow before habit creation; permits without reminders on second denial.
FR-3: Create habit — free text ≤99 chars; daily reminder time picker (if notifications granted).
FR-4: Browse and select model — scrollable gallery of ~10 models with 3D auto-rotating preview and thumbnail.
FR-5: Cycle confirmation and launch — review screen with habit name, model, reminder time; "Start 30 Days" button.
FR-6: Display day view — day number, habit name, "Complete Today" button, reminder info, 3D viewport.
FR-7: Complete daily habit — one completion per calendar day; T/30 bricks auto-placed with animation; 4 AM rollover.
FR-8: Missed-day detection — on app open, if >1 day gap, cycle fails permanently; model grayed out; loss modal.
FR-9: Day 30 completion — celebration animation, fully colored model, "View in Gallery" and "Start New Cycle" buttons.
FR-10: Display gallery — sorted list of past cycles with model name, date range, status badge; 3D detail view.
FR-11: Send daily reminder — notification at chosen time with habit name and day count; opens Day View on tap.
FR-12: Manage preferences — habit name (read-only), reminder time (editable), notification status, app version, delete all data.

### Non-Functional Requirements

NFR-1: 3D viewport must maintain 60 FPS on OpenGL ES 3.0+ devices. 5k–15k bricks max; use instanced rendering.
NFR-2: Render viewport only when screen is visible and model fragment is on-screen. Pause on background.
NFR-3: All data device-local SQLite via Room. No bitmap storage — model state derived from completion data.
NFR-4: No permissions beyond POST_NOTIFICATIONS. No internet, location, or camera.
NFR-5: Celebration animation is lightweight (Lottie/particles). No full-screen video. Must not stutter on mid-range devices.

### Additional Requirements (Architecture)

- **Project setup**: Kotlin 2.1, AGP 8.8, Gradle 8.12, KSP, Hilt dependency injection.
- **MVVM + Repository**: Every screen has a ViewModel; data flows one direction via StateFlow.
- **Single-activity**: One Activity, NavController with sealed Route class for navigation.
- **Filament 1.74 integration**: Lifecycle-managed Engine/Scene per fragment; RenderState data class for viewport state.
- **Room database**: CycleEntity + CompletedDateEntity; BricklyDatabase with CycleDao.
- **DataStore**: Preferences (reminder time, notification flag) — not in Room.
- **Model assets**: JSON format with kotlinx.serialization; bundled in APK; ModelRegistry in data/repository/.
- **Render layer**: ModelRenderer with instanced rendering; CameraController for orbit/pinch.
- **Notification**: ReminderScheduler with PendingIntent to MainActivity.
- **Lottie animation**: For Day-30 celebration (NFR-5).
- **Zero-network**: No INTERNET permission; no Retrofit/OkHttp/Firebase.

### UX Design Requirements

None — UX design was not produced for this project.

### FR Coverage Map

| FR | Epic | Description |
|---|---|---|
| FR-1 | Epic 1 | Onboarding screen |
| FR-2 | Epic 1 | Notification permission request |
| FR-3 | Epic 1 | Create habit |
| FR-4 | Epic 1 | Browse and select model |
| FR-5 | Epic 1 | Cycle confirmation and launch |
| FR-6 | Epic 2 | Display day view |
| FR-7 | Epic 2 | Complete daily habit |
| FR-8 | Epic 2 | Missed-day detection |
| FR-9 | Epic 2 | Day 30 completion |
| FR-11 | Epic 2 | Send daily reminder |
| FR-10 | Epic 3 | Display gallery |
| FR-13 | Epic 3 | Model browser (current model full preview + available models) |
| FR-12 | Epic 3 | Manage preferences |

## Epic List

### Epic 1: Onboarding & Setup
User can understand the app, set their first habit, choose a model, and launch their first 30-day cycle.
**FRs covered:** FR-1, FR-2, FR-3, FR-4, FR-5

### Story 1.1: Project Scaffolding

As a developer,
I want the Android project initialized with Kotlin, Filament, Room, Hilt, Navigation, and DataStore,
So that I can build features on a consistent, working foundation.

**Acceptance Criteria:**

**Given** the project directory is empty
**When** I run the initial Gradle setup
**Then** the project compiles with Kotlin 2.1, AGP 8.8, Gradle 8.12
**And** dependencies resolve: Filament 1.74, Room 2.7, Hilt 2.53, Navigation Compose 2.8, DataStore 1.1, Kotlinx Serialization 1.7, Lottie 6.6

**Given** the app is installed on a device
**When** it launches
**Then** a blank Compose activity renders with Filament's `UiHelper` surface initialized (empty scene, grey background)

**Given** the app runs
**When** Android Studio syncs
**Then** Hilt application class is configured, Room database skeleton exists with `CycleDao`, and the sealed `Route` navigation graph compiles with all 6 routes

**Given** the app supports i18n
**When** the system language is English
**Then** all UI strings load from `values/strings.xml` (English)
**And** when the system language is Simplified Chinese, all UI strings load from `values-zh/strings.xml`
**And** the app follows the system locale automatically — no in-app language picker in v1

### Story 1.2: Onboarding Screen

As a new user,
I want to see a single screen explaining the core mechanic,
So that I understand what Brickly does before I start.

**Acceptance Criteria:**

**Given** the user launches Brickly for the first time
**When** the app opens
**Then** the onboarding screen displays text loaded from `@string/onboarding_title` and `@string/onboarding_description`
**And** a single "Start" button with `@string/onboarding_start` is the only interactive element
**And** the text renders correctly in both English and Simplified Chinese based on system locale

**Given** the user has already completed onboarding
**When** the app opens
**Then** the onboarding screen is never shown again (flag stored in DataStore)

**Given** the user taps "Start"
**When** the navigation fires
**Then** the user advances to the Setup screen (Route.Setup)

### Story 1.3: Notification Permission & Habit Creation

As a new user,
I want to grant notification permission and create my habit,
So that Brickly can remind me daily and know what I'm working on.

**Acceptance Criteria:**

**Given** the user tapped "Start" on the onboarding screen
**When** the Setup screen opens
**Then** the habit name input field is displayed with a hint from `@string/habit_input_hint`
**And** a time picker for daily reminder is shown if notification permission has not been decided yet

**Given** the user taps the habit input field
**When** they type a name exceeding 99 characters
**Then** the input is blocked at the UI level
**And** empty or whitespace-only input is rejected with a validation message

**Given** the user attempts to create a habit for the first time
**When** the notification permission has not been granted yet
**Then** `POST_NOTIFICATIONS` permission is requested (Android 13+)
**And** if denied, a rationale dialog is shown with text from `@string/notification_rationale_title` and `@string/notification_rationale_message`, then permission is requested a second time
**And** if denied again, habit creation proceeds without reminder selection, and an in-app badge shows text from `@string/reminders_off`
**And** all dialog and badge text is localized in both English and Simplified Chinese

**Given** notification permission is granted
**When** the user selects a reminder time
**Then** the time is stored in DataStore and the Next button becomes enabled

**Given** the user has entered a valid habit name
**When** they tap "Next"
**Then** the screen advances to the model selection step

### Story 1.4: Model Browser & Selection

As a new user,
I want to browse available models and preview them in 3D,
So that I can choose the model I'll build over my 30-day cycle.

**Acceptance Criteria:**

**Given** the user has entered a habit name
**When** they reach the model selection step
**Then** a scrollable grid of model cards is displayed, each showing a thumbnail, name, and brick count
**And** the model data is loaded from bundled APK assets via `ModelRegistry` — no network required

**Given** the user taps a model card
**When** the preview opens
**Then** a full-screen 3D view renders the model with auto-rotation animation
**And** the user can drag to rotate and pinch to zoom the preview
**And** a "Choose this model" button is shown

**Given** the user taps "Choose this model"
**When** the model is selected
**Then** the screen advances to the cycle confirmation review

**Given** the model list is empty (no assets found)
**When** the selection screen loads
**Then** an error state is displayed

### Story 1.5: Cycle Launch

As a new user,
I want to review my choices and launch my first 30-day cycle,
So that my habit tracking and model building begins.

**Acceptance Criteria:**

**Given** the user has selected a habit name and a model
**When** the confirmation screen opens
**Then** the screen displays: habit name, model thumbnail, reminder time (or localised "Reminders off" badge), and "Day 1 of 30"
**And** a "Start 30 Days" button is enabled

**Given** the user taps "Start 30 Days"
**When** the cycle launches
**Then** a new `CycleEntity` is inserted into Room with `status: active`, `startedAt: now`, and `dayCount: 0`
**And** the user is navigated to the Day View screen (Route.DayView)
**And** the daily reminder notification is scheduled via `ReminderScheduler`

**Given** the user navigates back from the confirmation screen
**When** they return to model selection
**Then** their previously selected habit name and model choice are preserved

## Epic 2: Daily Habit Cycle

User can complete habits daily, see brick-by-brick model progress, receive reminders, and experience cycle completion or failure.
**FRs covered:** FR-6, FR-7, FR-8, FR-9, FR-11

### Story 2.1: Day View

As a user with an active cycle,
I want to see my daily progress in the Day View,
So that I know my current day number, habit name, and can see my model taking shape.

**Acceptance Criteria:**

**Given** the user has an active cycle
**When** they open the app or navigate to the Day View
**Then** the screen displays: current day number (N/30), habit name from the active cycle, a "Complete Today" button, reminder time info, and the 3D viewport rendering the model at current progress

**Given** the user has an active cycle and today is already completed
**When** the Day View loads
**Then** the "Complete Today" button shows a checkmark and is non-interactive

**Given** the user has no active cycle
**When** the Day View loads
**Then** a placeholder message is shown: "Start a cycle to begin building" with a CTA to navigate to Setup

**Given** the user is on the Day View
**When** they drag their finger on the viewport
**Then** the camera orbits around the model
**And** when they pinch, the camera zooms in/out
**And** the interaction feels smooth at 60 FPS (NFR-1)

### Story 2.2: Daily Check-In & Brick Placement

As a user with an active cycle,
I want to mark my habit as complete and see bricks automatically placed on my model,
So that I feel progress every day.

**Acceptance Criteria:**

**Given** the user has an active cycle and today is not yet completed
**When** they tap "Complete Today"
**Then** a completion timestamp is recorded in `completed_dates` (Room)
**And** `T/30` bricks snap into place on the model in the viewport with a ≤1 second placement animation
**And** the user can rotate the viewport during the animation (non-blocking)

**Given** the user has already completed today
**When** they tap "Complete Today"
**Then** nothing happens — the button is disabled

**Given** it is a new day (after 4 AM local time rollover — standard habit tracker convention)
**When** the user opens the app
**Then** the "Complete Today" button is re-enabled for the new day

**Given** the user completes the habit
**When** the last completion made `dayIndex == 30`
**Then** the cycle transitions to the Day 30 completion flow (Story 2.4) instead of the normal Day View

### Story 2.3: Missed-Day Detection

As a user with an active cycle,
I want to be notified if I miss a day,
So that I understand the consequence and can decide to start a new cycle.

**Acceptance Criteria:**

**Given** the user has an active cycle and has not completed today or yesterday
**When** they open the app (foreground or notification-triggered launch)
**Then** the cycle is flagged as `failed` in Room
**And** the model in the viewport renders fully desaturated (grayed out)
**And** a modal is displayed explaining the loss

**Given** the loss modal is displayed
**When** the user taps the acknowledgment button
**Then** the modal dismisses and the user can view the failed model in the gallery
**And** they can tap "Start New Cycle" to begin again

**Given** a cycle has failed
**When** the user starts a new cycle
**Then** the old cycle remains in the gallery as a failed entry (desaturated thumbnail)

**Given** the user taps a reminder notification after the cycle has been missed
**When** the app opens
**Then** the loss modal is shown instead of the Day View

### Story 2.4: Day 30 Completion Celebration

As a user who completed 30 consecutive days,
I want to see a celebration animation and my fully colored model,
So that I feel a sense of accomplishment.

**Acceptance Criteria:**

**Given** the user completes their habit on day 30
**When** the completion is recorded
**Then** a celebration animation plays (Lottie or particle effect, per NFR-5 — must not stutter on mid-range devices)
**And** the model renders in full color for the first time
**And** "View in Gallery" and "Start New Cycle" buttons are presented

**Given** the celebration animation has played once
**When** the user returns to the Day View later
**Then** the animation does not replay (one-time per cycle)

**Given** the user taps "View in Gallery"
**When** the gallery opens
**Then** the completed model is shown in full color with its build date and status badge "Complete"

**Given** the user taps "Start New Cycle"
**When** the flow initiates
**Then** they are taken to the Setup screen to choose a new habit and model

### Story 2.5: Daily Reminder Notifications

As a user with an active cycle,
I want to receive a daily push notification at my chosen reminder time,
So that I don't forget to complete my habit.

**Acceptance Criteria:**

**Given** the user has an active cycle with a reminder time set
**When** the reminder time is reached
**Then** a notification is sent: "Time for your habit — {habit name}. Day {N} of 30."
**And** tapping the notification opens the Day View (via `PendingIntent` to `MainActivity`)

**Given** the user has already completed today's habit
**When** the reminder time is reached
**Then** no notification is sent

**Given** the user has no active cycle
**When** the reminder time is reached
**Then** no notification is sent

**Given** the user changes their reminder time in Preferences
**When** the new time is saved
**Then** the existing scheduled notification is cancelled and a new one is scheduled at the new time
## Epic 3: Gallery, Model Browser & Preferences

User can browse all available models, view the current model in full-screen preview, review past cycles (completed or failed), and manage settings.
**FRs covered:** FR-10, FR-12, FR-13

### Story 3.1: Gallery

As a user,
I want to see a list of all my past cycles,
So that I can review my completed models and learn from failed attempts.

**Acceptance Criteria:**

**Given** the user has completed or failed at least one cycle
**When** they navigate to the Gallery
**Then** a list of past cycles is displayed, sorted by completion/termination date (newest first)
**And** each row shows: model name, date range, day count achieved, and a status badge ("Complete" or "Failed")

**Given** the user has no past cycles
**When** the Gallery opens
**Then** an empty state is shown: "No cycles yet. Start your first build!" with a CTA to Setup

**Given** the user had a failed cycle
**When** the Gallery displays it
**Then** the thumbnail is desaturated and a "Failed" badge is shown

**Given** the user taps a cycle entry
**When** the detail view opens
**Then** the model is rendered in 3D (rotatable, zoomable) with its current state (full-color if completed, desaturated if failed)
**And** cycle metadata is displayed: habit name, date range, day count, status

### Story 3.2: Model Browser

As a user,
I want to browse all available models and see my current model in full preview,
So that I can plan my next cycle and appreciate my current build.

**Acceptance Criteria:**

**Given** the user is in the Model Browser
**When** they open the screen
**Then** a grid of all available models is displayed, each with thumbnail, name, and brick count
**And** the currently active model (if any) is visually highlighted

**Given** the user taps any model
**When** the full-screen preview opens
**Then** the model renders in 3D (auto-rotating, with orbit and pinch controls)
**And** if it is the currently active model, the current progress (N/30) is shown

**Given** the user has no active cycle and taps a model
**When** the preview closes
**Then** a "Start Cycle with This Model" CTA is shown (navigates to Setup)

**Given** the user has an active cycle and taps a different model
**When** the preview closes
**Then** the model is shown as "Available for Next Cycle"

### Story 3.3: Preferences

As a user,
I want to manage my app settings,
So that I can adjust my reminder time or reset my data.

**Acceptance Criteria:**

**Given** the user opens Preferences
**When** the screen loads
**Then** they see: habit name (read-only, shows current habit if active), reminder time (editable time picker), notification grant status, app version, and "Delete all data"

**Given** the user has an active cycle
**When** they view Preferences
**Then** the habit name field is displayed as read-only text (cannot be changed mid-cycle)

**Given** the user changes the reminder time
**When** they save
**Then** the new time is persisted in DataStore and the notification schedule is updated via `ReminderScheduler`

**Given** the user taps "Delete all data"
**When** the confirmation dialog is shown
**Then** on confirmation, all Room tables and DataStore entries are cleared
**And** the app resets to the onboarding state on next launch
