---
name: Brickly
status: final
sources:
  - prd: planning-artifacts/prds/prd-brickly-2026-07-18/prd.md
  - architecture: planning-artifacts/architecture/architecture-brickly-2026-07-18/ARCHITECTURE-SPINE.md
updated: 2026-07-18
---

# Brickly — Experience Spine

## Foundation

Single-surface Android mobile (portrait), light mode only in v1. Material 3 via Jetpack Compose is the UI system; `DESIGN.md` is the visual identity reference. This spine owns behavior, interaction, state, and flow. i18n: Simplified Chinese + English, following system locale.

## Information Architecture

| Surface | Reached from | Purpose |
|---|---|---|
| Onboarding | App first launch | Explain core mechanic, dismissible forever |
| Setup | Onboarding "Start" | Create habit, pick model, launch cycle |
| Model picker | Setup step | Browse + preview models, select one |
| Cycle confirm | Model selected | Review + launch 30-day cycle |
| Day View | Setup complete / notification tap | Daily check-in, viewport, model progress |
| Gallery | Day View toolbar | Past cycles (completed + failed) |
| Gallery detail | Gallery row tap | 3D model review + cycle metadata |
| Model Browser | Gallery or Day View nav | Browse all models, current model preview |
| Preferences | Day View toolbar | Reminder time, notification status, delete data |
| Loss modal | App open after missed day | Acknowledge failure, start new cycle |
| Celebration | Day 30 completion | Full-color model, animation, next actions |

Navigation: Linear flow for setup (onboarding → setup → model → confirm → Day View). Day View is the home screen. Gallery and Preferences accessible via toolbar. Dialogs (loss modal, delete confirm) overlay the current surface. No bottom nav in v1 — single-purpose toolbar icons suffice for the surface count.

→ Composition reference: `mockups/key-day-view.html`, `mockups/key-model-picker.html`, `mockups/key-loss-modal.html`. Spine wins on conflict.

## Voice and Tone

Brickly speaks like a workshop foreman — direct, clear, no fluff. The model does the motivating; the app just enables it.

| Context | English | Chinese |
|---|---|---|
| Onboarding title | "Build something. One habit, one model, 30 days." | "搭点什么。一个习惯、一个模型、30 天。" |
| Loss modal | "You missed day {N}. This model is lost." | "你错过了第 {N} 天。这个模型已失效。" |
| Complete Today button | "Complete Today" | "今日完成" |
| Day 30 celebration | "Complete! 30 days, one model." | "完成了！30 天，一个模型。" |
| Empty gallery | "No cycles yet. Start your first build!" | "还没有周期。开始你的第一次搭建吧！" |
| Reminder notification | "Time for your habit — {name}. Day {N} of 30." | "该完成你的习惯了——{name}。第 {N}/30 天。" |

Never: exclamation marks in failure states, gamification slang ("level up," "points"), streak counter language, upbeat encouragement on loss.

## Component Patterns

Behavioral. Visual specs live in `DESIGN.md.Components`.

| Component | Use | Behavioral rules |
|---|---|---|
| Complete Today button | Day View | Tap → record completion, play placement animation, advance day. On completion state: non-interactive, success color, checkmark. Resets on new day (4 AM). |
| Loss modal | Cycle fail | App open triggers detection. Single screen, can't dismiss without acknowledging. Two CTAs: "I understand" (closes) + "Start New Cycle" (navigates to Setup). |
| Model card | Model picker, Model Browser | Tap → full-screen 3D preview. In Model Browser, current active model is highlighted with "Current" badge. |
| Gallery row | Gallery | Tap → Gallery Detail (3D viewport + metadata). Failed rows show desaturated thumbnail + "Failed" badge. |
| Placeholder viewport | Day View (no active cycle) | Show "Start a cycle to begin building" text + CTA to Setup. No 3D scene rendered. |
| Confirmation card | Cycle confirm | Shows habit name, model thumbnail, reminder time (or "No reminder" badge), "Start 30 Days" button. |
| Time picker | Setup, Preferences | Material 3 time picker dialog. AM/PM or 24h format following system locale. |

## State Patterns

| State | Surface | Treatment |
|---|---|---|
| Cold open (active cycle) | Day View | Show day view with model at current progress. Viewport renders existing bricks. |
| Cold open (missed) | Loss modal | Detection runs on open. Show loss modal before Day View. |
| Cold open (no cycle) | Day View | Show placeholder + CTA. No viewport scene. |
| Day completed | Day View | Button shows "Done ✓" non-interactive. Model unchanged until next day. |
| Day 30 completed | Celebration | Overlay animation on full-color model. Buttons appear after animation. |
| Gallery empty | Gallery | "No cycles yet" + CTA button to Setup. |
| Notification denied | Setup, Preferences | "Reminders off" badge shown. No time picker if denied. |
| Model picker empty | Model picker | Error state: no models found. App-level failure — should not occur in normal use. |

## Interaction Primitives

- Tap to act. Long-press reserved for system text operations.
- **Viewport:** Single-finger drag to orbit camera. Pinch to zoom. Two-finger drag to pan (if needed). No tap-to-place interactions in v1 — placement is automatic.
- **Completion animation:** ≤1 second. Bricks fly in from off-screen and snap into position. Non-blocking — user can orbit/zoom during animation.
- **Day boundary:** Standard 4 AM rollover. Button state refreshes on app open after the boundary.
- **Notification tap:** Opens Day View directly (or loss modal if cycle failed).
- **Banned in v1:** swipe gestures for navigation, carousels, pull-to-refresh, haptic feedback on completion, parallax or hero animations.

## Accessibility Floor

Behavioral. Visual contrast lives in `DESIGN.md`.

- TalkBack: every interactive element labeled with content description. Completion button announces state change ("Done" / "Complete Today").
- Dynamic type honored per `{typography.title}`, `{typography.body}`, `{typography.meta}` tokens. No truncated controls at largest setting.
- Reduce Motion: skip placement animation. Show bricks at final position immediately.
- Tap targets ≥ 48dp on all interactive elements.
- Focus traversal follows reading order (top to bottom) on every surface.
- Viewport gesture description: TalkBack surface announces "3D model. Drag to rotate. Pinch to zoom." when focus lands on viewport.
- Loss modal content description conveys both the loss and the available actions. No purely visual indication of failure — text covers it.

## Key Flows

### Flow 1 — First run (Chen, downloads after seeing a friend's completed model)

1. Chen opens Brickly for the first time.
2. Onboarding screen: "Build something. One habit, one model, 30 days. Miss a day and you lose it all." Tap "Start."
3. Setup screen: text field for habit name (≤99 chars). System time picker. Notification permission requested — if denied, rationale dialog shows, second attempt, then proceeds without reminders.
4. Model picker: scrollable grid of thumbnail cards. Chen taps Optimus Prime → full-screen 3D preview (auto-rotating). Tap "Choose this model."
5. Confirmation: "Read 30 minutes a day" + Optimus Prime thumbnail + "14:00" + "Day 1 of 30." Tap "Start 30 Days."
6. **Climax:** Day View opens. Viewport shows the empty foundation. "Day 1 of 30" at top. "Complete Today" button is the only action. The model sits empty — waiting for bricks.
7. Chen closes the app. 14:00 notification fires.

### Flow 2 — Daily check-in (Chen, morning coffee, day 14)

1. Chen taps the notification. App opens to Day View.
2. Viewport shows the model 13/30 complete — about halfway built.
3. Chen taps "Complete Today."
4. **Climax:** T/30 bricks fly into place with a snap animation (≤1s). The model is visibly more complete. Day count advances to "Day 15 of 30."
5. Chen rotates the viewport to admire the progress, then closes the app.

Edge case: Chen already completed today → button shows "Done ✓", non-interactive. Edge case: Chen opens app without notification → same day view, no change until new day.

### Flow 3 — Miss a day (Chen, busy week, opens on day 17 after last check-in on day 14)

1. Chen opens the app, expecting the Day View.
2. Instead, the Loss modal appears: "You missed day 15. This model is lost."
3. Chen reads the text. The model behind the modal is grayed out — he can see it through the translucent overlay.
4. **Climax:** Chen taps "I understand." The modal dismisses. The Day View shows the grayed model. The "Complete Today" button is gone, replaced with "Start New Cycle."
5. Chen taps "Start New Cycle" → returns to Setup for a new attempt. The failed cycle is in the Gallery with a desaturated thumbnail and "Failed" badge.

Edge case: Chen hasn't opened the app for 5 days → same loss modal, date info shows "You last checked in on [date]." Edge case: Chen taps a stale notification after loss → same loss modal, not Day View.

### Flow 4 — Complete 30 days (Chen, day 30, taps Complete Today one last time)

1. Chen taps "Complete Today" on day 30.
2. The last bricks snap into place. The model is fully assembled for the first time — every brick in full color.
3. Celebration animation plays (Lottie particle/confetti effect, ≤2s).
4. **Climax:** The overlay resolves. Two buttons: "View in Gallery" and "Start New Cycle." The model beneath is a trophy — fully colored, fully built.
5. Chen taps "View in Gallery." The model is in the gallery list with "Complete" badge, full-color thumbnail, and the date range. He rotates the model, takes in the detail.
6. Chen taps back to Day View. "Start New Cycle" is the only option. His finished model is a permanent gallery entry.

### Flow 5 — Browse models mid-cycle (Chen, day 14, curious what to build next)

1. Chen opens the Model Browser from the toolbar.
2. Grid of all available models. His current Optimus Prime is highlighted with "Current" badge.
3. Chen taps a castle model → full-screen 3D preview rotates.
4. **Climax:** The preview shows "Available for Next Cycle" — no disruption to his current build.
5. Chen closes the preview. He's still in the Model Browser. He knows what he'll build when this cycle ends.
