# Recurring expense form

- Date: 2026-12-20
- Status: In progress
- Branch: `feature/recurring-expense-form`
- Modules: `:core:designsystem`, `:feature:recurring:impl`
- Related ADRs: 0003, 0012

## Goal

The "Nuevo gasto fijo" form from the canvas (roadmap 6.5). It covers creating, editing, pausing and resuming, and deleting a recurring expense, and adds the third quick action, "Gasto fijo". The cycles are added as they start.

## Muted content color

The canvas uses a gray (`#424B5E` light, `#A3ADBF` dark) for the paused chip and for the text of unselected segments. The code used `onSurfaceVariant`, which is the same in dark mode but lighter in light mode (`#5D6678`).

- `CoinflowExtendedColors.mutedContent` holds the canvas gray in both themes.
- `NextChargeChip` (paused) and `SegmentLabel` (unselected) use it.
- `ColorAccessibilityTest` checks `mutedContent` on `surfaceVariant` and on `surface` (≥ 4.5:1) in both themes.
- `docs/design/design-system.md` lists the new token.

Suggested commit: `fix(designsystem): use the canvas gray for muted content`
