---
baseline_commit: NO_VCS
---

# Story 1.2: Onboarding Screen

Status: done

## Story

As a new user,
I want to see a single screen explaining the core mechanic,
So that I understand what Brickly does before I start.

## Acceptance Criteria

1. Onboarding screen displays title and description from string resources.
2. Single "Start" button navigates to Setup screen.
3. Onboarding shown only once (flag in DataStore).
4. i18n: English + Simplified Chinese.

## Tasks / Subtasks

- [x] Create OnboardingScreen composable (AC: 1, 2)
- [x] Create OnboardingViewModel with DataStore flag (AC: 3)
- [x] Wire navigation to Setup route (AC: 2)
- [x] Add i18n strings (AC: 4)

## Dev Agent Record

Implemented as part of Story 1.1 (scaffolding) + wired in Story 1.3 (NavGraph). OnboardingViewModel reads/writes `onboardingCompleted` flag via UserPreferencesRepository.
