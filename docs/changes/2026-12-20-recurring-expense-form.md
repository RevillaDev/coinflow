# Recurring expense form

- Date: 2026-12-20
- Status: In progress
- Branch: `feature/recurring-expense-form`
- Modules: `:core:designsystem`, `:core:model`, `:core:domain`, `:feature:recurring:impl`, `:app`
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

## Cycles

1. **Domain**: the first charge month, and the use cases to save, pause or resume, delete and observe one recurring expense (JVM tests).
2. **ViewModel**: `RecurringExpenseFormViewModel` for new and edit (JVM tests).
3. **Screen and navigation**: the form from the canvas, its entries, and the end of the `:app` placeholder (UI tests).
4. **Quick action**: the third quick action, "Gasto fijo" (UI tests in `:app`).

## Cycle 1 — Domain

- `RecurringExpense.firstChargeMonth(dayOfMonth, today)`: this month when its charge date is today or later, otherwise next month. The form uses it for the new recurring expense's `startMonth` and for the note "El primer cobro será el…".
- `SaveRecurringExpenseUseCase`: adds a new one (id 0) or updates an existing one, then runs `RegisterDueRecurringExpensesUseCase`, so a charge due today is registered right away instead of at the next start.
- `SetRecurringExpensePausedUseCase(recurringExpenseId, isPaused)`:
  - pausing sets `isPaused`;
  - resuming clears it and moves `lastRegisteredMonth` to the last month whose charge date is today or earlier, so the months that passed while it was paused are not registered;
  - resuming never moves it back, and never before the start month.
- `DeleteRecurringExpenseUseCase` and `ObserveRecurringExpenseUseCase` call the repository.

### Tests first (red)

The stubs return next month, 0, nothing and `null`.

`RecurringExpenseTest`, 4 new tests:

- the day is still ahead → this month: fails;
- the day is today → this month: fails;
- the day already passed → next month: passes (guard);
- day 31 on 28 February → February: fails.

`SaveRecurringExpenseUseCaseTest`, 4 tests:

- a new one is added and its id returned: fails;
- an existing one is updated: fails;
- a charge due today is registered right away: fails;
- a charge due later is not registered yet: passes (guard).

`SetRecurringExpensePausedUseCaseTest`, 5 tests:

- pausing: fails;
- resuming before this month's charge keeps it: fails;
- resuming skips the charges that fell while paused: fails;
- resuming one that starts later keeps its start month: fails;
- an unknown id changes nothing: passes (guard).

`DeleteRecurringExpenseUseCaseTest` and `ObserveRecurringExpenseUseCaseTest`, 1 test each: fail.

In all, 12 of 15 fail.

Suggested commit: `test(domain): add failing tests for saving, pausing and deleting a recurring expense`

Red result: 12 of 15 failed, as expected.

### Implementation (green)

- `firstChargeMonth` compares this month's charge date, with the last-day rule, against today.
- `SaveRecurringExpenseUseCase` adds or updates, then calls `RegisterDueRecurringExpensesUseCase`.
- `SetRecurringExpensePausedUseCase` reads the recurring expense with `observeRecurringExpense(id).first()` and does nothing if it is missing. When resuming, it takes the last month whose charge date has passed. That month is ignored when it is before the start month, and `lastRegisteredMonth` keeps the later of the two.
- `DeleteRecurringExpenseUseCase` and `ObserveRecurringExpenseUseCase` call the repository.

Suggested commit: `feat(domain): save, pause, resume and delete recurring expenses`
