# Edit expense

- Date: 2026-12-07
- Status: Done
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

`EditExpenseViewModel` is a `@HiltViewModel(assistedFactory = …)` created with `@AssistedInject` and `@Assisted expenseId`; the entry builder passes `EditExpenseKey.expenseId` through `hiltViewModel(creationCallback = { factory -> factory.create(id) })`.

| Type | Content |
|---|---|
| `EditExpenseUiState` | The Add expense form fields plus `isDeleteConfirmationVisible` and `isLoading`; save is enabled only once the expense is loaded |
| `EditExpenseAction` | The form Actions plus `DeleteClicked`, `DeleteConfirmed`, `DeleteDismissed` |
| `EditExpenseEvent` | `NavigateBack`, `ShowError(messageRes)` |

The stored expense fills the form once, when it is first read, so later database changes never overwrite what the user is typing. A missing expense (deleted meanwhile) sends `NavigateBack`. The confirmation dialog is `UiState`, as `CLAUDE.md` asks for dialogs.

Supporting changes:

- `AmountInput.fromMoney(amount)` in `:core:ui` turns a stored amount into editable text (`2184.50`, no thousands separator, two decimals).
- `FakeExpenseRepository.writeFailure` now also makes the next delete throw.
- Strings `edit_expense_*` (title, save, delete, confirmation, delete error).

### Tests first (red)

- [x] `AmountInputTest` — a stored amount becomes editable text without separators; always two decimals
- [x] `EditExpenseViewModelTest` — the form starts with the stored expense; a missing expense navigates back; typed amounts are cleaned; a future date is ignored; saving updates the expense with its id and navigates back; a zero amount shows the error and keeps the stored expense; a failed save shows an error and allows a retry; delete asks for confirmation; confirming removes it and navigates back; dismissing keeps it; a failed delete shows an error; back navigates back

The ViewModel is created in `@Before`, after an expense is stored. Stubs: `fromMoney` returns an empty string; the ViewModel exposes the default state, ignores every action and sends no event. Expected red: 2 JVM tests in `:core:ui` and 12 in `:feature:expense:impl` fail on assertions.

Suggested commit: `test(edit-expense): add failing tests for the edit expense view model`

### Implementation (green)

- `init` reads the expense once with `observeExpense(id).first()`; `null` sends `NavigateBack`, otherwise the form is filled (amount through `AmountInput.fromMoney`) and `isLoading` turns off.
- Form Actions behave like Add expense: cleaned amounts, future dates ignored, zero amounts as a field error.
- Save and delete share `runReportingFailure`: on success `NavigateBack`, on any failure but cancellation `ShowError` (saving re-enables the button).
- `AmountInput.fromMoney` splits minor units into soles and two-digit cents and refuses negative amounts.

Known duplication: the form handling (amount, category, payment method, date, note, validation) is the same in `AddExpenseViewModel` and `EditExpenseViewModel`. It can move to a shared form state later if a third form appears.

Suggested commit: `feat(edit-expense): load, save and delete an expense from the edit form`

## Cycle 3 — Screen

`EditExpenseScreen(uiState, onAction, modifier)`: the shared form under the title "Editar gasto", with "Guardar cambios" and an outlined "Eliminar gasto" button at the bottom. While the expense loads only the top bar and a progress indicator show. While `isDeleteConfirmationVisible`, an alert asks "¿Eliminar este gasto?" with "Eliminar" and "Cancelar".

To avoid repeating the form in both screens, the fields (amount card, category, payment method, date and note) become one `ExpenseFormFields` composable in `form/component/`, used by Add expense and Edit expense; `AddExpenseScreenTest` keeps checking Add expense.

Wiring (green): `EditExpenseKey` entry with `hiltViewModel<EditExpenseViewModel, EditExpenseViewModel.Factory>(creationCallback = { factory -> factory.create(key.expenseId) })`, `ShowError` as a toast, and the `EditExpenseKey` placeholder removed.

### Tests first (red)

- [x] `EditExpenseScreenTest` (UI) — the stored expense under its title; typing an amount; tapping save; tapping delete; confirming the deletion; cancelling it; the form hidden while loading; tapping back

The stub draws an empty `Box`. Expected red: 8 UI tests fail on assertions.

Suggested commit: `test(edit-expense): add failing tests for the edit expense screen`

### Implementation (green)

- `ExpenseFormFields` (`form/component/`) groups the amount card, category, payment method, date and note; `AddExpenseScreen` and `EditExpenseScreen` both use it, and both keep the top bar fixed and the buttons at the bottom.
- `EditExpenseScreen` shows a progress indicator while loading, then the form, "Guardar cambios" and "Eliminar gasto"; the date picker and `DeleteExpenseDialog` appear from their `UiState` flags.
- `edit/component/`: `DeleteExpenseButton` (outlined, error color) and `DeleteExpenseDialog`, each in its own file with light and dark previews.
- `expenseEntries` registers `EditExpenseKey` with the assisted factory (`factory.create(key.expenseId)`); `docs/navigation.md` now shows that call.
- `:app` no longer registers a placeholder for `EditExpenseKey`; its `placeholder_edit_expense` string is gone. Only Statistics, Budgets and New budget are placeholders now.

Suggested commit: `feat(edit-expense): edit and delete an expense from home and transactions`

## Docs updated

- [x] roadmap
- [x] navigation
