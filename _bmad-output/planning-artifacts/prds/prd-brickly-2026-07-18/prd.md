---
title: Brickly
status: final
created: 2026-07-18
updated: 2026-07-18
---

# PRD: Brickly
*Working title — TBD.*

## 0. Document Purpose

This PRD defines the v1 scope for Brickly, an Android-native habit tracking app that uses 3D Lego-like model building as the primary motivational mechanic. It builds on the [product brief](/Users/chris/Code/brickly/_bmad-output/planning-artifacts/briefs/brief-brickly-2026-07-18/brief.md). It is scoped for a solo/small-team build and assumes intermediate Android engineering capability. Sections are organized by feature clusters with globally numbered FRs. All assumptions are surfaced in §9.

## 1. Vision

Brickly turns the daily habit into a physical thing you are building. Each day you complete your habit, you earn bricks that automatically assemble toward a 3D model—a landmark, a vehicle, a character. If you miss a single day at any point, the entire build is lost and grayed out permanently. The stakes are real. The reward is visual. Over 30 days, a pile of virtual bricks becomes something you built, one day at a time. Brickly is for people who found every other habit tracker boring.

## 2. Target User

### 2.1 Jobs To Be Done

- "I want to stick with a habit long enough for it to become automatic, and I need a reason to come back every day."
- "Checking boxes feels pointless. I want to *make* something."
- "I need consequences that actually hurt when I skip, not just a number that resets."
- "I enjoy building models (Lego, gunpla) and want that feeling from my phone."

### 2.2 Non-Users (v1)

- Users who need multiple concurrent habits tracked simultaneously.
- Users who want social features, leaderboards, or competition.
- Users who prefer gentle/forgiving habit tracking (Finch-like).

### 2.3 Key User Journeys

- **UJ-1. Chen sets up his first habit and starts building.**
  - **Persona + context:** Chen, 28, has tried three habit trackers and quit each within two weeks. He downloads Brickly after seeing a friend's completed Optimus Prime model.
  - **Entry state:** First launch. No account. No data. Notification prompt on first habit creation.
  - **Path:**
    1. Onboarding screen: "Build something. One habit, one model, 30 days. Miss a day and you lose it all." → Tap "Start."
    2. Input habit name (free text, ≤99 chars). Pick a daily reminder time. Grant notification permission.
    3. Browse model gallery (~10 models). Tap a model to preview it (3D, auto-rotating). Tap "Choose this model."
    4. Confirmation screen: habit name, model name, reminder time. "Your 30 days start now."
    5. Day 1 notification arrives at reminder time. Chen marks habit complete. Day 1 bricks snap into place on the model automatically. He rotates the viewport to see the progress.
  - **Climax:** The model shows visible progress—it's no longer an empty foundation. Chen feels a sense of ownership.
  - **Resolution:** App returns to day view. 29 days remaining.
  - **Edge case:** Chen dismisses the permission dialog. The app shows a rationale screen ("Reminders are how Brickly helps you stay on track") and offers a second prompt. If still denied, habits can be created without reminders, with an in-app indicator showing "No reminder set."

- **UJ-2. Chen misses a day and loses the model.**
  - **Persona + context:** Same Chen, day 14. He had a late work night and forgot to open the app.
  - **Entry state:** App opens on day 15 to find the model grayed out. A modal: "You missed day 14. This model is lost."
  - **Path:**
    1. Chen taps "I understand" on the loss modal.
    2. The model remains visible but fully desaturated—a graveyard in the gallery.
    3. Chen can start a new cycle with the same or a different habit and model.
  - **Climax:** The visual of the grayed-out half-built model is more affecting than a streak counter resetting.
  - **Resolution:** Chen starts a new cycle, determined not to let it happen again.
  - **Edge case:** Chen hasn't opened the app for 3 days. First launch shows the loss state with date info: "You last checked in on [date]. Day [N] was missed."

- **UJ-3. Chen completes 30 days and admires his work.**
  - **Persona + context:** Chen, day 30 at reminder time. He marks his habit complete for the 30th consecutive day.
  - **Entry state:** Day 30 completion screen. The model is fully assembled and fully colored for the first time.
  - **Path:**
    1. Confetti / celebration animation. "Complete! 30 days, one model."
    2. Option to view the finished model in the gallery or start a new cycle.
    3. Gallery: the finished model sits in a lit showcase view, with build date and streak stamp.
  - **Climax:** The model is a trophy—irrefutable evidence of 30 days of discipline.
  - **Resolution:** Chen can start a new cycle. His completed model lives in the gallery permanently (until device loss).

## 3. Glossary

- **Cycle** — A 30-day habit period tied to one model. Exactly one active cycle per user at any time.
- **Brick** — A single 3D building unit. `T` bricks total per model; `T/30` bricks earned per daily habit completion.
- **Model** — A 3D object composed of bricks (voxelized from a source mesh). Each model has a fixed brick count `T`.
- **Gallery** — Local collection of completed (full-color) and failed (grayed) models from past cycles.
- **Viewport** — 3D rendering surface where the model appears. Supports drag-to-rotate and pinch-to-zoom.
- **Day View** — The primary daily screen showing habit name, completion button, model progress, and day count.

## 4. Features

### 4.1 First-Launch Onboarding

**Description:** One-time flow that establishes the core concept, requests notification permission, and places the user into their first cycle setup. Realizes UJ-1 step 1.

**Functional Requirements:**

#### FR-1: Onboarding screen

New user sees a single screen explaining the core mechanic: one habit, one model, 30 days, total loss on miss. A single "Start" button begins the flow.

**Consequences (testable):**
- On first launch after install, showing onboarding is the only entry point.
- Tapping "Start" advances to habit creation (FR-3).
- No "skip onboarding" option in v1.

**Out of Scope:**
- Account creation, email collection, or any authentication wall.

### 4.2 Habit & Model Setup

**Description:** User defines the single habit they want to build and chooses the model that will represent their progress. Realizes UJ-1 steps 2–4.

**Functional Requirements:**

#### FR-2: Notification permission request

Before the first habit can be created, the app requests `POST_NOTIFICATIONS` permission (Android 13+). If denied, shows a rationale dialog and requests again. If denied again, permits habit creation without reminders; an in-app badge indicates "Reminders off."

**Consequences (testable):**
- Permission request fires once, triggered by first habit creation attempt.
- After second denial, the habit creation flow continues without reminder selection.
- User can later enable notifications from Android Settings or an in-app preferences screen.

#### FR-3: Create habit

User inputs a free-text habit name (max 99 characters, trimmed). User selects a daily reminder time via a time picker (if notifications granted).

**Consequences (testable):**
- Empty or whitespace-only input is rejected.
- Input over 99 characters is prevented at the UI level (keyboard dismisses or character counter blocks).
- Reminder time selection is optional if notifications denied; required if granted.

#### FR-4: Browse and select model

User sees a scrollable gallery of available models. Each model card shows a thumbnail, name, and brick count `T`. Tapping a card opens a full-screen 3D preview (auto-rotating, no interaction). Tap "Choose this model" to confirm selection.

**Consequences (testable):**
- Gallery loads from bundled model data (no network required for v1).
- Preview renders the model with a neutral background and auto-rotate animation.
- Confirmation returns to setup review screen.

#### FR-5: Cycle confirmation and launch

Review screen shows: habit name, model name/thumbnail, reminder time (or "No reminder" badge), day count (1/30). Tap "Start 30 Days" → cycle begins. Day view (FR-6) opens.

**Consequences (testable):**
- Start is disabled until a habit is set AND a model is selected.
- After start, `cycle_started_at` is persisted locally. 30-day countdown begins.
- Model selection is locked for the duration of the cycle.

### 4.3 Day View & Habit Check-In

**Description:** The primary daily screen. User checks in once per day, earns bricks, and sees model progress update. Realizes UJ-1 step 5—UJ-3.

**Functional Requirements:**

#### FR-6: Display day view

Shows: current day number (N/30), habit name, a large "Complete Today" button, reminder time info, and the 3D viewport with the model (or partial model) rendered.

**Consequences (testable):**
- Day view is the default screen after cycle start.
- If today is already completed, the button shows "Done ✓" and is non-interactive.
- Viewport shows a placeholder message ("Start a cycle to begin building") if no active cycle exists.

#### FR-7: Complete daily habit

User taps "Complete Today." System records completion timestamp and awards `T/30` bricks. Bricks are automatically placed on the model in the viewport (pre-determined snap positions per day). A brief placement animation plays (bricks fly in / snap into place). Day count advances to N+1.

**Consequences (testable):**
- Only one completion per calendar day (UTC day boundary at app discretion, e.g., user's local timezone).
- The completion button resets after the day boundary (e.g., 4:00 AM local time — standard habit tracker convention).
- Placement animation is ≤1 second and non-blocking (user can rotate viewport during animation).
- `completed_dates` list is persisted locally.

#### FR-8: Missed-day detection

On app open, if the latest `completed_date` is not today and not yesterday (accounting for 4 AM rollover), the cycle is flagged as missed. The model grays out permanently. A modal explains the loss. User can dismiss and view the failed model in gallery, then start a new cycle.

**Rationale:** Total loss is the defining bet of the product. It rejects the "skip-friendly" segment in exchange for emotional stakes. Users who slip once and churn are an accepted cost — the mechanic depends on the loss hurting enough to prevent future slips. Early retention data (SM-1) will validate this trade-off.

**Consequences (testable):**
- Miss detection runs on every foreground app open AND at notification-triggered launch.
- Grayed model preserves all brick positions but desaturates entirely.
- No partial recovery, no "buy back" mechanic. The loss is final.
- Late notification taps (user taps a reminder after the cycle has been missed) open the loss modal instead of the Day View.

#### FR-9: Day 30 completion

On the 30th completion, a celebration animation plays. The model renders fully colored for the first time. A "View in Gallery" button and "Start New Cycle" button are presented.

**Consequences (testable):**
- Celebration animation is a one-time playback per cycle (confetti/particle effect, see NFRs).
- Model renders in full color in both the Day View and the Gallery.

### 4.4 Gallery

**Description:** Persistent collection of all past cycles—completed (full-color) and failed (grayed). Realizes UJ-3 resolution.

**Functional Requirements:**

#### FR-10: Display gallery

Cycle list sorted by completion/termination date (newest first). Each entry shows: model name, date range, day count achieved, status badge ("Complete" or "Failed"). Tapping opens a detail view with the 3D model (rotatable, zoomable) and cycle metadata.

**Consequences (testable):**
- Gallery is accessible via toolbar icon on the Day View.
- Empty state: "No cycles yet. Start your first cycle!" with a CTA.
- Failed models are visually distinct (desaturated thumbnail, "Failed" badge).

### 4.5 Notification System

**Description:** Daily reminder push notification at the user-chosen time. Realizes the daily re-engagement loop.

**Functional Requirements:**

#### FR-11: Send daily reminder

At the user-chosen reminder time, a notification is sent: "Time for your habit — {habit name}. Day {N} of 30." Tapping the notification opens the Day View.

**Consequences (testable):**
- Notification fires only for active cycles.
- If today is already completed, no notification fires.
- Uses Android `NotificationManager` with a `PendingIntent` to the main activity.

### 4.6 Preferences

**Description:** Simple settings screen.

**Functional Requirements:**

#### FR-12: Manage preferences

Accessible from Day View. Contains: habit name (read-only during active cycle), reminder time (editable), notification grant status, app version, and "Delete all data" (with confirmation dialog).

**Out of Scope:**
- Account, cloud sync, multi-device.

### 4.7 Cross-Cutting NFRs

- **NFR-1 (Performance):** 3D viewport must maintain 60 FPS on devices with OpenGL ES 3.0+. The model at full size is ~5,000–15,000 bricks (worst case); use instanced rendering per the Filament recommendation.
- **NFR-2 (Battery):** Render the viewport only when the screen is visible and the model fragment is on-screen. Pause render loop when app backgrounds.
- **NFR-3 (Storage):** All data is device-local SQLite (via Room). Gallery images are not stored as bitmaps—model state is stored as completion data and regenerated in the viewport from the brick grid definition.
- **NFR-4 (Permissions):** No permissions beyond `POST_NOTIFICATIONS`. No internet, no location, no camera.
- **NFR-5 (Celebration animation):** Lightweight particle or Lottie animation. No full-screen video. Must not stutter on mid-range devices.

## 5. Non-Goals (Explicit)

See §6.2. All items there are explicit non-goals for v1.

## 6. MVP Scope

### 6.1 In Scope

- Android native app (Kotlin, Filament/SceneView 3D)
- One-time onboarding with notification permission flow
- Free-text habit creation (≤99 chars) with daily reminder time
- Curated model gallery (~10 bundled models) with 3D preview
- 30-day cycle with daily check-in and automatic brick placement
- Hard fail on missed day: permanent gray-out
- Day 30 completion celebration
- Local gallery of completed + failed cycles
- Daily reminder push notifications
- Preferences screen (reminder time, data deletion)
- Freemium monetization: app free, model packs as in-app purchases

### 6.2 Out of Scope for MVP

- Manual brick placement (deferred post-v1)
- User-generated or community model creation (v2)
- Social features, sharing, leaderboards (v2)
- iOS (deferred post-v1)
- Cloud sync / accounts (v2)
- Subscriptions (deferred unless IAP data suggests it)
- AI coaching or personalization (v3+)
- Wear OS / widgets (v2 consideration)

## 7. Success Metrics

**Primary**
- **SM-1**: Day-30 retention > 48% (market average; crossing this validates the mechanic). Validates FR-6—FR-9.
- **SM-2**: ≥1 model completed per active user per 60 days (core loop engagement). Validates whole cycle.

**Secondary**
- **SM-3**: Daily habit completion rate ≥ 70% for active users (the mechanic actually builds habits). Validates FR-7.
- **SM-4**: IAP conversion rate > 5% (model pack revenue). Validates monetization assumption.
- **SM-5**: App Store rating ≥ 4.5 (quality signal). Validates NFR-1—NFR-5.

**Counter-metrics (do not optimize)**
- **SM-C1**: Average session time (do not optimize for longer sessions — Brickly should be a 30-second interaction, not a 10-minute engagement).

## 8. Open Questions

1. **Model creation pipeline:** Who creates the initial ~10 models? Internal (Blender + voxelization) or freelance 3D artists? Budget and timeline needed.
2. **Brick count per model:** What is the range of `T`? 1,000–15,000? Lower `T` = fewer bricks per day = possibly underwhelming progress; higher `T` = more 3D data and longer shader time.
3. **4 AM rollover convention:** Standard habit tracker convention (day resets at 4 AM). Confirm this works for the target audience or prefer strict midnight.

## 9. Assumptions Index

- §4.2 (FR-4): Model gallery is bundled with the app — no network required for v1 model selection.
- §4.3 (FR-9): Celebration animation is particle/Lottie-based, not full-screen video.
- §4.7 (NFR-4): No internet permission needed — device-local only.
- §6.1: Freemium model — app is free, additional model packs are one-time IAP.
- §6.1: ~10 bundled models are feasible within v1 budget and timeline.
