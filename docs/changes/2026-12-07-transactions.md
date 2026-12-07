# Transactions

- Date: 2026-12-07
- Status: Done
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

| Type | Content |
|---|---|
| `TransactionsUiState` | `query`, `selectedCategory` (`null` = all), `days`, `count`, `total`, `today` (for the "Hoy" / "Ayer" day labels), `isLoading` |
| `TransactionsAction` | `QueryChanged(query)`, `CategorySelected(category?)`, `TransactionClicked(expenseId)` |
| `TransactionsEvent` | `NavigateToEditExpense(expenseId)` |

Search text and category are the ViewModel's own state; the history comes from `ObserveTransactionsUseCase(query, category)` and is exposed with `asLiveData()`, so a saved or edited expense updates the list by itself.

### Tests first (red)

- [x] `TransactionsViewModelTest` — starts with every expense, no search, no category and today's date; days and totals come from the history; typing a search keeps the text and filters; choosing a category selects it and filters; choosing all shows everything again; a new expense appears by itself; tapping an expense navigates to edit it

The ViewModel is created in `@Before` (it uses `asLiveData()`), after three sample expenses are stored. The stub exposes the default state, ignores every action and sends no event. Expected red: 7 JVM tests fail on assertions.

Suggested commit: `test(transactions): add failing tests for the transactions view model`

### Implementation (green)

- `query` and `selectedCategory` are `MutableStateFlow`s; their combination is `flatMapLatest`-ed into `ObserveTransactionsUseCase` and mapped to `TransactionsUiState` (with today's date from the `Clock`), then `asLiveData()`.
- `TransactionClicked` sends `NavigateToEditExpense` through the buffered channel.

Suggested commit: `feat(transactions): search and filter the history from the view model`

## Cycle 3 — Screen

`TransactionsScreen(uiState, onAction, modifier)`: title "Movimientos", search field ("Buscar por nombre o nota"), a horizontal row of category chips ("Todos" plus one per category, navy when selected), a line with the number of expenses and their total, and a lazy list of days. Each day has a header ("Hoy · sáb 5 dic", "Ayer · vie 4 dic", "Jue 3 dic") with its total, and a card of `TransactionRow`s. Empty states: "Aún no registras gastos" with no search or category, "No hay gastos que coincidan" otherwise. One composable per file in `transactions/component/`.

Wiring (green): entry builder for `TransactionsKey` (edit expense with `navigate`), Hilt `@IntoSet`, `:app` depends on `:feature:transactions:impl`, the `TransactionsKey` placeholder is removed and `CoinflowAppTest` gets a stand-in for Transactions.

### Tests first (red)

- [x] `TransactionsScreenTest` (UI) — typing a search; the search text is shown; tapping a category; tapping "Todos"; the chosen category is selected; count and total; "Hoy" and "Ayer"; each day's total; tapping an expense; no search results; empty history

The stub draws an empty `Box`. Expected red: 11 UI tests fail on assertions.

Suggested commit: `test(transactions): add failing tests for the transactions screen`

### Implementation (green)

- `TransactionsScreen` keeps the title, search field and chips fixed; the summary and a `LazyColumn` of day headers and day cards scroll below, with room for the liquid bottom bar.
- `transactions/component/`, one composable per file with light and dark previews: `SearchField`, `CategoryFilterChip`, `CategoryFilterRow` (horizontal scroll, "Todos" first), `HistorySummary` (plural count), `TransactionDayHeader` (heading semantics), `TransactionDayCard` (uses `TransactionRow`), `HistoryEmptyMessage`; shared values in `TransactionsDimensions`, day names in `DayLabels.kt`.
- `CoinflowIcons.Search`.
- `transactionsEntries(navigator)` and `TransactionsNavigationModule` (`@IntoSet`); tapping an expense navigates to `EditExpenseKey`.
- `:app` depends on `:feature:transactions:impl` and no longer registers a placeholder for `TransactionsKey`; `CoinflowAppTest` adds a stand-in entry for Transactions.
- Test fixes: "Salud" is off screen in the chip row, so its test scrolls to it first, as a user would; yesterday now has two expenses so its day total doesn't match a single row's amount.

Suggested commit: `feat(transactions): show the expense history grouped by day`

## Docs updated

- [x] roadmap
