---
title: 'Brickly'
status: review
created: 2026-07-18
updated: 2026-07-18
---

# Product Brief: Brickly

## Executive Summary

Most habit trackers fail because checking a box is not intrinsically rewarding. Brickly replaces the checkbox with a 3D Lego-like build: every day a user completes their habit, they earn bricks to build toward a model—Optimus Prime, a castle, a spaceship. Miss one day and the build collapses, the progress grays out permanently. The stakes are real, the reward is visual, and the motivation is one of the most primal human drives: the desire to finish what you started building. Brickly is a native Android app, focused on a single clean loop: set a habit, build a model, finish the cycle.

## The Problem

- 52% of habit-tracking users abandon within 30 days. The checkbox offers no emotional pull.
- Existing gamified trackers (Habitica, Finch, Forest) abstract progress into bars or sprites—you don't _feel_ the construction.
- The most effective retention mechanic—loss aversion—is underexploited in mainstream apps. Losing a streak on Streaks is just a number; it doesn't _hurt_.
- Users want to build something real, not maintain a score.

## The Solution

Brickly turns a 30-day habit cycle into a physical construction project.

1. User sets one habit and picks one 3D model to build.
2. Each day they complete the habit, they earn `T/30` bricks (where `T` = total bricks for the model).
3. In a 3D viewport, they drag-rotate the camera and place each brick at a chosen position.
4. If they miss a day, the cycle terminates. The partial model is grayed out permanently—no restart, no recovery.
5. Finish all 30 days → the model is complete, fully colored, and added to the user's gallery.

## What Makes This Different

| Dimension       | Brickly          | Habitica     | Finch          | Streaks       |
| --------------- | ---------------- | ------------ | -------------- | ------------- |
| Metaphor        | 3D construction  | RPG          | Virtual pet    | Chain         |
| Loss aversion   | Total build loss | HP damage    | None           | Streak resets |
| Visual reward   | Full 3D model    | Pixel sprite | Bird animation | Number        |
| Brick placement | Player-chosen    | N/A          | N/A            | N/A           |

The combination of **active construction** (you place every brick yourself) + **total loss on failure** does not exist in any current habit app. That's the core differentiation.

## Who This Serves

**Primary:** Adults 18–35 who have tried habit tracking and quit. They want to build better routines but find existing tools boring. They enjoy Lego, Minecraft, or model-building as a hobby. The "build something cool" hook pulls them back.

**Secondary:** Older teens developing study or fitness habits. The model library (transformers, landmarks, fantasy builds) appeals to this demographic.

## Success Criteria

- **Day-30 retention > 48%** (current market average is 48%; beating this proves the mechanic works)
- **≥1 model completed per active user per 60 days** (core loop is being used)
- **App Store rating ≥ 4.5** (quality bar)
- **Daily habit completion rate ≥ 70% for active users** (the mechanic actually builds habits)
- **IAP conversion rate > 5%** (model packs drive revenue)

## Scope

**[ASSUMPTION] v1 model library:** ~10 curated models (landmarks, vehicles, characters). Future models via IAP or community creation.

**v1 includes:**

- Native Android app (iOS deferred post-v1)
- One active habit + one active model at a time
- 3D viewport with drag-to-rotate camera, pinch-to-zoom
- Brick-by-brick placement on a grid snapped to model voxels
- Curated starter model pack (~10 models)
- Hard fail on missed day: progress grayed out, cycle closed
- Gallery of completed models
- Push notifications (daily reminder)
- Freemium model: app free, additional model packs as IAP

**Explicitly out of v1:**

- User-generated model creation
- Social features, friends, leaderboards
- Multiple concurrent habits/models
- Subscriptions
- Cloud sync / accounts (device-local initially)
- AI coach / personalization
- Apple Watch / Wear OS

## Risks & Constraints

- **3D viewport on mobile is technically demanding.** Performance (low-end devices, battery), touch interaction precision, and render quality for brick-level placement all need careful engineering.
- **Model content cost.** Each curated model requires 3D modeling + voxelization to brickify. Initial library of ~10 models represents a non-trivial upfront investment.
- **Loss aversion could backfire.** Total build loss is a strong motivator for some, but may cause avoidance churn in users prone to perfectionism. Monitor early retention data to validate.
- **Device-local storage limits gallery growth.** Without cloud sync, users lose their gallery on device loss. v1 accepts this tradeoff; cloud accounts are a likely v2 requirement.

## Vision

Brickly becomes the habit tracker for people who hated habit trackers. In 2–3 years, the model marketplace supports community creators, seasonal build events (build a haunted house in October), and collaborative builds where friends each contribute bricks through their own habits. The long-term ambition: a gallery you're genuinely proud to show—proof of what you built, one day at a time.
