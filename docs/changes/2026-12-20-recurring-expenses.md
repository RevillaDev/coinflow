# Recurring expenses list

- Date: 2026-12-20
- Status: In progress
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
