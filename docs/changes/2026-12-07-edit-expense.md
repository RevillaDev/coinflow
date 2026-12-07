# Edit expense

- Date: 2026-12-07
- Status: In progress
- Branch: `feature/edit-expense`
- Modules: `:core:domain`, `:feature:expense:impl`, `:app`
- Related ADRs: 0001, 0006, 0010

## Goal

Tapping an expense in Home or Transactions opens it in the same form used to add one, with its values filled in. The user saves the changes or deletes the expense after confirming. This completes the expense CRUD.

## Scope and cycles

0. **Shared form** (refactor, no red phase) — the form components move from `add/component/` to `form/component/` so Add expense and Edit expense use the same ones.
1. **Use cases** — `ObserveExpenseUseCase` and `DeleteExpenseUseCase` in `:core:domain` (JVM tests).
2. **ViewModel** — `EditExpenseViewModel` created with the `expenseId` of `EditExpenseKey` through Hilt assisted injection (JVM tests).
3. **Screen** — stateless `EditExpenseScreen` with the shared form, a delete button and a confirmation dialog; entry builder; the last expense placeholder is removed (UI tests).

## Cycle 0 — Shared form

| Before | After |
|---|---|
| `add/component/` | `form/component/` |
| `AddExpenseDimensions` | `ExpenseFormDimensions` |
| `AddExpenseTopBar(onBack)` | `ExpenseFormTopBar(title, onBack)` |
| `SaveExpenseButton(enabled, onClick)` | `SaveExpenseButton(label, enabled, onClick)` |
| Strings `add_expense_amount`, `…_back`, `…_category`, `…_payment_method`, `…_date`, `…_date_today`, `…_note`, `…_note_placeholder`, `…_date_picker_confirm`, `…_date_picker_cancel`, `…_error_amount_zero`, `…_error_saving` | `expense_form_…` (same texts) |

`add_expense_title` and `add_expense_save` stay with Add expense. Behaviour does not change; `AddExpenseViewModelTest` and `AddExpenseScreenTest` are the safety net and only follow the string renames.

Suggested commit: `refactor(expense): share the expense form between add and edit`

## Cycle 1 — Use cases

`ObserveExpenseUseCase(expenseId): Flow<Expense?>` and `DeleteExpenseUseCase(expenseId)` live in `:core:domain` next to `SaveExpenseUseCase`, so any feature can open or delete an expense.

### Tests first (red)

- [x] `ObserveExpenseUseCaseTest` — a stored expense by its id; a missing one is `null`; an update is observed with its new values
- [x] `DeleteExpenseUseCaseTest` — deleting removes only that expense

Stubs: observe returns a placeholder expense with id `-1`, delete does nothing. Expected red: 4 JVM tests fail on assertions.

Suggested commit: `test(core-domain): add failing tests for observing and deleting an expense`

### Implementation (green)

- Both delegate to `ExpenseRepository` (`observeExpense`, `deleteExpense`); they exist so ViewModels depend on use cases, never on repositories.

Suggested commit: `feat(core-domain): observe and delete a single expense`

## Cycle 2 — ViewModel

- Pending.

## Cycle 3 — Screen

- Pending.

## Docs updated

- [x] roadmap
