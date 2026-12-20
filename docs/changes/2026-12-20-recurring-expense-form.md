# Recurring expense form

- Date: 2026-12-20
- Status: Done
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

Result: 15 of 15 pass.

## Cycle 2 — ViewModel

One view model for new and edit, like the budget form. `RecurringExpenseFormViewModel` is created with an assisted `recurringExpenseId`, which is `null` for a new one.

- `RecurringExpenseFormUiState`:
  - the fields: amount, category, name, day of the month and payment method;
  - the next charge date for the note;
  - `isPaused`, `isEditing`, the day picker and the delete confirmation;
  - `isSaving` and `isLoading`.
  - Saving is enabled with an amount, a category and a name that is not blank.
- `RecurringExpenseFormAction`: field changes, the day picker, save, pause, resume, delete with confirmation, and back.
- `RecurringExpenseFormEvent`: `NavigateBack` and `ShowError(messageRes)`.
- Rules:
  - A new one starts with today's day. Its `startMonth` is `RecurringExpense.firstChargeMonth(day, today)`.
  - An edit keeps its id, `lastRegisteredMonth` and pause. If it was never charged, a new day also moves its `startMonth`, so changing the day to one that already passed does not charge it today.
  - Pausing and resuming are stored right away and go back to the list.
  - Delete asks first.
  - Save and delete failures show an error.

### Tests first (red)

The stub always shows the default state, which is still loading, and ignores actions. `RecurringExpenseFormViewModelTest`, 20 tests:

- a new one starts empty with today's day and its first charge;
- amount, category and name enable saving;
- a blank name keeps saving disabled: passes (guard);
- the day picker shows and hides;
- a day still ahead charges first this month;
- a day that already passed charges first next month;
- the payment method;
- saving a new one stores it and navigates back;
- the name is saved without surrounding spaces;
- a zero amount shows an error and saves nothing;
- a failed save shows an error;
- editing starts with the stored values;
- editing a missing one navigates back;
- saving an edit keeps its id, registered month and pause;
- a new day for one never charged moves its first charge;
- pausing, and resuming, store and navigate back;
- deleting asks first, and dismissing keeps it;
- confirming the delete removes it and navigates back;
- back navigates back.

19 of 20 fail.

Suggested commit: `test(recurring): add failing tests for the recurring expense form view model`

Red result: 19 of 20 failed, as expected.

### Implementation (green)

- A new form starts with today's day and its first charge, and is loaded right away. An edit loads the stored recurring expense once with `observeRecurringExpense(id).first()`, keeps it, and goes back if it is missing.
- `startMonthFor(day)`:
  - uses `RecurringExpense.firstChargeMonth` for a new one and for one never charged;
  - keeps the stored start month otherwise.
- The next charge preview follows the same rule. After a registered month, it is the month that follows.
- Saving trims the name and builds the `RecurringExpense`. On an edit it keeps `lastRegisteredMonth` and `isPaused`.
- Saving, pausing, resuming and deleting go back on success and show an error on failure, as in the budget form.

Suggested commit: `feat(recurring): add the recurring expense form view model`

Result: 20 of 20 pass.

## Cycle 3 — Screen and navigation

- New canvas artboards, light and dark:
  - **Editar gasto fijo**: the same form as "Nuevo gasto fijo", with the note about the next charge, "Guardar cambios", and a row with "Pausar" (tonal) and "Eliminar" (outlined in the error color);
  - **Día de cobro**: a dialog with a 7-column grid of days 1 to 31, the selected day in the primary color, the last-day note and "Cancelar".
- A paused recurring expense shows "Reanudar" instead of "Pausar", and the note "Está pausado: no se registra ningún cobro hasta que lo reanudes."
- The payment method row opens a menu with the three methods.
- The delete confirmation is an `AlertDialog`, like the budget one.

### Tests first (red)

The screen stub draws nothing. `RecurringExpenseFormScreenTest`, 21 tests:

- the new form's title;
- amount, category, name and payment changes are reported;
- the amount error;
- the chosen category is selected;
- the day row and the day picker (choose, cancel);
- the first-charge note;
- save is disabled until the form is complete, and reported when enabled;
- a new form has no pause or delete: passes (guard);
- an edit shows its title, the next-charge note and "Guardar cambios";
- pause, and resume with the paused note;
- delete, confirm and cancel;
- back.

20 of 21 fail.

Suggested commit: `test(recurring): add failing tests for the recurring expense form screen`

Red result: 20 of 21 failed, as expected.

### Implementation (green)

- `RecurringExpenseFormScreen` has a top bar, a scrolling body and a bottom area:
  - the body holds the amount card, the category pills (they scroll to the screen edge), the name, day and payment rows, and the note;
  - the bottom area holds save and, on an edit, pause or resume and delete.
- Components in `form/component/`, one per file:
  - `RecurringExpenseFormTopBar` and `RecurringAmountCard`;
  - `RecurringCategorySection` and `RecurringCategoryPill`;
  - `RecurringFormRow`, `RecurringFormRowValue`, and the name, day and payment rows built on them;
  - `RecurringFormNote`;
  - `SaveRecurringExpenseButton`, `PauseResumeButton` and `DeleteRecurringExpenseButton`;
  - `DayOfMonthPickerDialog` with `DayOfMonthCell`, and `DeleteRecurringExpenseDialog`.
  - `RecurringExpenseFormDimensions` holds the sizes of the artboards.
- The payment menu keeps whether it is open in `rememberSaveable`, as UI-only state; the chosen method goes through `PaymentMethodSelected`.
- The name placeholder uses `mutedContent`.
- `CoinflowIcons` gains `Card`, `Trash` and `Play`.
- `RecurringExpenseFormEntry` creates the view model with its assisted factory. It navigates back and shows errors as a `Toast`, like the budget form. `recurringEntries` registers `AddRecurringExpenseKey` and `EditRecurringExpenseKey`.
- The `:app` placeholder (`RecurringExpenseFormPlaceholderModule`, `RecurringExpenseFormPlaceholder` and its string) is removed.

Suggested commit: `feat(recurring): add the recurring expense form screen`

Result: 21 of 21 pass.

## Cycle 4 — Quick action

The canvas Home menu already shows three actions: "Nuevo gasto" on the left, "Gasto fijo" on top and "Presupuesto" on the right. `LiquidMotion` already places three actions in those slots, in that order.

- `QuickAction.NEW_RECURRING_EXPENSE` between `NEW_EXPENSE` and `NEW_BUDGET`, with `AddRecurringExpenseKey`, the `Recurring` icon and the label "Gasto fijo".

### Tests first (red)

The label string exists, but `QuickAction` does not have the new entry yet. `CoinflowAppTest`:
- gains a stand-in for `AddRecurringExpenseKey`;
- gains one test: the "Gasto fijo" quick action opens the new recurring expense without the bottom bar. It fails.

Suggested commit: `test(app): add a failing test for the recurring expense quick action`

Red result: 1 of 8 failed, as expected (the 7 earlier `CoinflowAppTest` tests pass).

### Implementation (green)

- `QuickAction.NEW_RECURRING_EXPENSE` opens `AddRecurringExpenseKey`. The liquid menu puts it in the top slot, as in the canvas.

Suggested commit: `feat(app): add the recurring expense quick action`

## Checks before merging

On the emulator:
- create a recurring expense for today's day and check that it appears in Movimientos right away;
- create one for a later day and check that it does not;
- reopen the app after changing the emulator date past its day, and check that the charge is registered once;
- pause it, move the date past another charge day, resume it, and check that the skipped month is not registered.
