---
name: Brickly
status: final
colors:
  surface-base: '#F8F7F4'
  surface-raised: '#FFFFFF'
  ink-primary: '#1C1B1E'
  ink-secondary: '#6B6A6E'
  ink-disabled: '#B8B7BB'
  accent: '#E85D38'
  accent-pressed: '#CC4A2A'
  accent-soft: '#FEF1ED'
  success: '#3B9E6D'
  fail: '#C43E3E'
  fail-soft: '#FEF0F0'
  border-hairline: '#E4E3E6'
  surface-viewport: '#EDECEF'
typography:
  title-large:
    note: 'Android Headline Small · 24sp · Medium weight'
  title:
    note: 'Android Title Medium · 16sp · Medium weight'
  body:
    note: 'Android Body Large · 16sp · Regular weight'
  meta:
    note: 'Android Body Small · 12sp · Regular weight'
  button:
    note: 'Android Label Large · 14sp · Medium weight'
rounded:
  sm: 8px
  md: 12px
  lg: 16px
spacing:
  '1': 4dp
  '2': 8dp
  '3': 12dp
  '4': 16dp
  '5': 24dp
  '6': 32dp
  '7': 48dp
---

## Brand & Style

Brickly is a habit tracker shaped like a construction project. Every day the user completes their habit, a brick snaps onto their model. Miss one day and the entire build grays out permanently. The visual language follows: clean surfaces that let the 3D model command attention, restrained color that makes progress feel earned, and deliberate warmth in the accent color that turns the model's final reveal into a real moment. The app is a workshop, not a dashboard.

## Colors

The palette keeps the background quiet so the model can be loud.

- **Warm off-white (`#F8F7F4`)** is the primary canvas. Slightly warm to soften the clinical feel of a white mobile app.
- **Pure white (`#FFFFFF`)** for cards, dialogs, and raised surfaces.
- **Viewport back (`#EDECEF`)** — a light gray specifically for the 3D viewport area, distinguishing it from the UI surface.
- **Ember (`#E85D38`)** is the single chromatic accent. Used for the "Complete Today" primary action, the progress indicator, and celebration highlights. Never used for decoration.
- **Success green (`#3B9E6D`)** reserved exclusively for the "Done ✓" state and the complete badge in gallery.
- **Fail red (`#C43E3E`)** reserved for the "Failed" badge and the loss modal.
- **Ink (`#1C1B1E`)** for primary body text.
- **Hairline (`#E4E3E6`)** for dividers and card outlines at the lowest legible contrast.

Avoid: gradients (the 3D model is the gradient), multiple accent colors, saturated feature highlights, or any color that competes with the model's brick colors.

## Typography

Material 3 type scale via Compose. Dynamic type honored at every level — the largest accessibility setting must render legibly without truncation.

| Role | Compose token | Weight | Size |
|---|---|---|---|
| Screen title | `Headline Small` | Medium | 24sp |
| Day count ("Day 14 of 30") | `Title Medium` | Medium | 16sp |
| Habit name | `Body Large` | Regular | 16sp |
| Button label | `Label Large` | Medium | 14sp |
| Meta / badges | `Body Small` | Regular | 12sp |

All text uses `ink-primary` or `ink-secondary` per the information hierarchy. No all-caps labels, no display sizes in v1.

## Layout & Spacing

Scale: 4 / 8 / 12 / 16 / 24 / 32 / 48 dp. Android standard margins (16dp). Single-column portrait always.

The Day View is the anchor layout: viewport takes the top ~60% of the screen, compact action bar sits below it. The viewport area is intentionally dominant — the model is the reward, not the UI.

## Elevation & Depth

Cards use `surface-raised` distinguished from `surface-base` by tone, not shadow. Subtle shadows (ambient + key at Material 3 level 1) reserved for dialogs and bottom sheets. Never use shadows on the viewport itself.

## Shapes

`rounded/sm` (8px) for cards and dialogs. `rounded/md` (12px) for the viewport container. `rounded/lg` (16px) for the Complete Today button. Nothing fully pill-shaped; the aesthetic is clean-cornered workshop surface.

## Components

- **Complete Today button** — Full-width, `accent` fill, `rounded/lg`. Title: "Complete Today". On completion: swaps to `success` fill with checkmark, non-interactive.
- **Day count badge** — `ink-secondary` text "Day N of 30". Positioned above viewport or in the action bar.
- **Habit name label** — `title` weight `ink-primary`. Shows the user's custom text.
- **Model thumbnail card** — `surface-raised`, `rounded/sm`. Shows static thumbnail, model name, brick count `T`. No live 3D in cards.
- **Loss modal** — Centered dialog, `surface-raised`. Fail red icon/text only — no secondary actions beyond acknowledge + "Start New Cycle".
- **Progress indicator** — Not a bar. The model itself IS the progress indicator. No secondary progress visualization.
- **Toolbar icon** — Simple line icon for Gallery access. Top-right in Day View.
- **Empty state** — `surface-base`, centered illustration area + `body` text + `accent` CTA button.
- **Celebration overlay** — Full-screen transparent overlay, Lottie animation plays once, model beneath renders in full color. Two buttons ("View in Gallery" and "Start New Cycle") on `surface-raised` at the bottom.

## Do's and Don'ts

| Do | Don't |
|---|---|
| Single accent color, reserved for primary action | Multiple accent colors competing with the model |
| Model IS the progress visualization | Secondary progress bars, charts, or streak counters |
| Viewport as the dominant Day View element | Compress the viewport to fit more UI |
| Clean off-white surfaces that frame the model | Busy backgrounds, gradients, patterns behind the viewport |
| Platform-native navigation patterns | Custom gesture navigation overrides |
