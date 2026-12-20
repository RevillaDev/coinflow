# Recurring expenses list

- Date: 2026-12-20
- Status: Done
- Branch: `feature/recurring-expenses`
- Modules: `:core:model`, `:core:domain`, `:feature:recurring:api`, `:feature:recurring:impl`, `:app`
- Related ADRs: 0002, 0003, 0012

## Goal

The "Gastos fijos" screen opened from Settings (roadmap 6.4, canvas "GastosFijos"). It shows:
- a card with the monthly total of the active recurring expenses, how many are active and when the next one is due;
- the "Próximos cobros" list, in next charge order, with the paused ones last;
- a note that charges are registered on their own.

Tapping one, or the plus button, opens the form, which arrives in 6.5.

## Cycles

1. **Overview**: `RecurringExpense.nextChargeMonth` and `nextChargeDate`, `RecurringExpensesOverview` and `ObserveRecurringExpensesOverviewUseCase` (JVM tests).
2. **ViewModel**: new `:feature:recurring:impl` module and `RecurringExpensesViewModel` (JVM tests).
3. **Screen and navigation**: `RecurringExpensesScreen`, keys for the form, and the `:app` placeholder moved from the list to the form until 6.5 (UI tests).

## Cycle 1 — Overview

- `RecurringExpense.nextChargeMonth`: the month after `lastRegisteredMonth`, or `startMonth` when nothing was registered yet.
- `RecurringExpense.nextChargeDate`: the charge date in that month, with the last-day rule for short months.
- `RecurringExpensesOverview(today, monthlyTotal, activeCount, daysUntilNextCharge, recurringExpenses)` in `:core:model`.
- `ObserveRecurringExpensesOverviewUseCase` uses the `Clock`. It adds up and counts the active recurring expenses. It orders the active ones by next charge date and then by name, and puts the paused ones last, by name. `daysUntilNextCharge` counts from today to the nearest active charge; it is 0 for a charge that is due and not registered yet, and null without active recurring expenses.

### Tests first (red)

The stubs return the start month and an empty overview.

`RecurringExpenseTest`, 3 new tests:

- without a registered month the next charge is in the start month: passes (guard);
- after a registered month the next charge is in the month that follows: fails;
- the next charge falls on the last day of a short month: fails.

`ObserveRecurringExpensesOverviewUseCaseTest`, 7 tests:

- without recurring expenses the overview is empty: passes (guard);
- only active recurring expenses are counted and added up: fails;
- active ones by next charge date, paused ones last by name: fails;
- the days until the next charge count from today: fails;
- a charge that is due and not registered yet is due today: fails;
- paused recurring expenses have no next charge: fails;
- the overview follows changes: fails.

Suggested commit: `test(domain): add failing tests for the recurring expenses overview`

Red result: 8 of 10 failed, as expected (2 in `RecurringExpenseTest`, 6 in the use case test).

### Implementation (green)

- `nextChargeMonth` is `lastRegisteredMonth?.plusMonths(1) ?: startMonth`, and `nextChargeDate` is `chargeDateIn(nextChargeMonth)`.
- The use case splits the active and paused recurring expenses, sorts the active ones by next charge date and name, and the paused ones by name. The days until the next charge use `ChronoUnit.DAYS`, and are never below 0.
- `RegisterDueRecurringExpensesUseCase` now starts from `nextChargeMonth` instead of repeating the same rule.

Suggested commit: `feat(domain): build the recurring expenses overview with the next charge`

Result: 11 of 11 in `RecurringExpenseTest` and 7 of 7 in the use case test pass, and so do the 10 `RegisterDueRecurringExpensesUseCaseTest` tests.

## Cycle 2 — ViewModel

- New `:feature:recurring:impl` module (`coinflow.android.feature`), included in `settings.gradle.kts`.
- `RecurringExpensesUiState(today, monthlyTotal, activeCount, daysUntilNextCharge, recurringExpenses, isLoading)`.
- `RecurringExpensesAction`: `BackClicked`, `AddClicked` and `RecurringExpenseClicked(recurringExpenseId)`.
- `RecurringExpensesEvent`: `NavigateBack`, `NavigateToNewRecurringExpense` and `NavigateToEditRecurringExpense(recurringExpenseId)`.
- `RecurringExpensesViewModel` turns the overview into the state with `asLiveData` and sends one event for each action.

### Tests first (red)

The stub always shows the default state, which is still loading, and ignores actions. `RecurringExpensesViewModelTest`, 6 tests:

- empty list, loaded, with today's date;
- the overview of the recurring expenses (S/ 134.80, 2 active, 5 days, order Streaming, Internet, Pasaje);
- the list follows changes;
- back → `NavigateBack`;
- add → `NavigateToNewRecurringExpense`;
- a recurring expense → `NavigateToEditRecurringExpense(7)`.

All 6 fail.

Suggested commit: `test(recurring): add failing tests for the recurring expenses view model`

Red result: 6 of 6 failed, as expected.

### Implementation (green)

- `uiState` maps each overview into a loaded `RecurringExpensesUiState` and turns it into LiveData with `asLiveData`.
- `onAction` sends the matching event to the `Channel`.

Suggested commit: `feat(recurring): show the recurring expenses overview and navigate from the list`

Result: 6 of 6 pass.

## Cycle 3 — Screen and navigation

- The canvas gains the "Gastos fijos · vacío" artboards (light and dark). The card shows S/ 0.00 and "Aún no tienes gastos fijos". Below it, a card invites the user to add the first recurring expense, with a "Nuevo gasto fijo" button.
- `AddRecurringExpenseKey` and `EditRecurringExpenseKey(recurringExpenseId)` in `:feature:recurring:api`, for the form in 6.5.
- `RecurringExpensesScreen` follows the canvas "GastosFijos" artboard:
  - the header with back, title and the plus button;
  - the dark card with the monthly total and when the next charge is due ("en 3 días", "mañana" or "hoy"; "Ningún gasto fijo activo" when all are paused);
  - "Próximos cobros" with today's date;
  - the rows, with the category tile, "Mensual · día N", the amount and a chip with the next charge date or "Pausado";
  - the note about how charges are registered.

### Tests first (red)

The screen stub draws nothing. `RecurringExpensesScreenTest`, 14 tests:

- the title is a heading;
- the card shows the total and "2 activos · el próximo vence en 3 días";
- "mañana" for 1 day and singular "1 activo";
- "hoy" for 0 days;
- "Ningún gasto fijo activo" when all are paused;
- "Próximos cobros" and "Hoy, 7 dic";
- a row shows "Mensual · día 10", "S/ 44.90" and "10 dic"; the next one shows "1 ene";
- a paused row shows "Pausado";
- tapping a row reports `RecurringExpenseClicked(1)`;
- tapping plus reports `AddClicked`;
- tapping back reports `BackClicked`;
- the note is shown;
- the empty state;
- the empty state button reports `AddClicked`.

All 14 fail.

Suggested commit: `test(recurring): add failing tests for the recurring expenses screen`

Red result: 14 of 14 failed, as expected.

### Implementation (green)

- `RecurringExpensesScreen` scrolls and puts together these pieces from the `component/` package:
  - `RecurringExpensesTopBar`;
  - `RecurringTotalCard`, with the summary card colors and the due text in the accent color, in bold;
  - `UpcomingChargesSection` with `RecurringExpenseRow` and `NextChargeChip`;
  - `RecurringNote`, or `RecurringEmptyCard` when there are no recurring expenses.
- `RecurringExpensesDimensions` holds the sizes of the artboards:
  - 16dp between sections;
  - a total card with 22dp corners and a 32sp total;
  - 40dp tiles;
  - chips with 8dp corners and 11sp text;
  - an empty-state tile of 56dp.
- Dates show as "10 dic", the short Spanish month without the dot.
- `CoinflowIcons` gains `Pause` and `Info`.
- `recurringEntries` and `RecurringNavigationModule`:
  - back calls `goBack`;
  - plus and the empty state button navigate to `AddRecurringExpenseKey`;
  - a row navigates to `EditRecurringExpenseKey`.
- `:app` depends on `:feature:recurring:impl`. Its placeholder moves from the list to the form keys (`RecurringExpenseFormPlaceholderModule`) until 6.5.
- The paused chip first used `onSurfaceVariant` for its text, slightly lighter than the canvas gray in light mode. The recurring expense form change record adds `extendedColors.mutedContent` with the canvas gray, and the chip uses it.

Suggested commit: `feat(recurring): add the recurring expenses screen`
