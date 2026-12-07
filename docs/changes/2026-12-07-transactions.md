# Transactions

- Date: 2026-12-07
- Status: In progress
- Branch: `feature/transactions`
- Modules: `:feature:transactions:impl`, `:app`
- Related ADRs: 0001, 0006, 0010

## Goal

The full history of expenses: search by note, filter by category and read it grouped by day with each day's total. Tapping an expense opens it for editing. Design: canvas artboards "Movimientos" (light and dark).

## Scope and TDD cycles

1. **History** — `ObserveTransactionsUseCase` in `:feature:transactions:impl` builds a `TransactionHistory` from every expense (JVM tests).
2. **ViewModel** — `TransactionsViewModel`: search text and category filter are its state; tapping an expense emits `NavigateToEditExpense` (JVM tests).
3. **Screen** — stateless `TransactionsScreen`, one composable per file, entry builder; the `TransactionsKey` placeholder is removed (UI tests).

Decisions:

- The list covers every expense, newest first, so the search reaches the whole history. The line above the list shows the number of expenses shown and their total, without the month the design mentions.
- The search matches the note only, ignoring case and accents (`menu` finds "Menú del día"). Category names are localized strings, so they are filtered with the chips, not searched.
- The design's "advanced filters" button is left out of 1.0.

## Cycle 1 — History

### Tests first (red)

- [x] `ObserveTransactionsUseCaseTest` — grouped by day, newest first; each day's total; count and total of what is shown; category filter drops empty days; search ignores case and accents; blank search shows everything; search and category together; nothing matching gives an empty history

The stub returns an empty history with `-1` as count and total. Expected red: 8 JVM tests fail on assertions.

Suggested commit: `test(transactions): add failing tests for the transaction history`

### Implementation (green)

- Maps `observeAllExpenses()` (newest first): filters by category and search, then `groupBy` date, which keeps that order for days and for the expenses inside each day.
- Search text and notes are compared after `normalizedForSearch()` (`SearchText.kt`): trimmed, decomposed with `Normalizer` NFD, combining marks removed, lower case.

Suggested commit: `feat(transactions): group, search and filter the expense history`

## Cycle 2 — ViewModel

- Pending.

## Cycle 3 — Screen

- Pending.

## Docs updated

- [x] roadmap
