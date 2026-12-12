# Recurring expense data

- Date: 2026-12-11
- Status: In progress
- Branch: `feature/recurring-expense-data`
- Modules: `:core:model`, `:core:database`, `:core:domain`, `:core:data`, `:core:testing`
- Related ADRs: 0005, 0012

## Goal

Store recurring expenses and link the expenses they generate, keeping every expense saved by 1.0 (roadmap 6.1).

## Cycles

1. **Model**: `RecurringExpense` with its rules, and `Expense.recurringExpenseId` (JVM tests).
2. **Database**: `recurring_expenses` table and DAO, a `recurring_expense_id` column on `expenses`, and migration 1 → 2 (instrumented DAO and migration tests).
3. **Repository**: `RecurringExpenseRepository` in `:core:domain`, its Room implementation and mappers in `:core:data`, and a fake in `:core:testing` (JVM tests).

## Cycle 1 — Model

`RecurringExpense(id, name, amount, category, paymentMethod, dayOfMonth, startMonth, lastRegisteredMonth, isPaused)`:

- `dayOfMonth` is 1 to 31, the amount is positive and the name is not blank.
- `startMonth` is the first month to charge.
- `lastRegisteredMonth` is the last month already turned into an expense. It lives on the recurring expense, not in the generated expenses, so deleting a generated expense does not make it come back.
- `chargeDateIn(month)` returns the charge date in that month: the day itself, or the month's last day when the month is shorter (ADR 0012).

`Expense` gains `recurringExpenseId: Long? = null`. It is null for expenses typed by hand.

### Tests first (red)

`RecurringExpenseTest`, 8 tests:

- a positive amount is created;
- a zero amount is rejected;
- a blank name is rejected;
- days 0 and 32 are rejected;
- the charge falls on its day in December;
- day 31 falls on 30 November;
- day 30 falls on 28 February 2027 and 29 February 2028.

The stub has no checks and always answers the 1st, so 7 fail. The first one passes, as a guard.

Suggested commit: `test(model): add failing tests for recurring expenses`

Red result: 8 tests, 7 failures, as expected.

### Implementation (green)

- `init` rejects a non-positive amount, a blank name and a day outside 1 to 31.
- `chargeDateIn(month)` is `month.atDay(minOf(dayOfMonth, month.lengthOfMonth()))`.

Suggested commit: `feat(model): add recurring expenses with the last-day rule`

## Cycle 2 — Database

- Pending.
