# Add expense

- Date: 2026-12-05
- Status: Done
- Branch: `feature/add-expense`
- Modules: `:core:ui`, `:feature:expense:impl`, `:app`
- Related ADRs: 0001, 0006, 0010

## Goal

The user records an expense: amount, category, payment method, date and an optional note. Saving stores it and returns to the previous screen. Design: canvas artboards "Nuevo gasto" (light and dark).

## Scope and TDD cycles

1. **Amount input** — `AmountInput` in `:core:ui` cleans what the user types and turns it into `Money`. Edit expense and Budgets reuse it (JVM tests).
2. **ViewModel** — `AddExpenseViewModel` with `AddExpenseUiState`, `AddExpenseAction`, `AddExpenseEvent` (JVM tests).
3. **Screen** — stateless `AddExpenseScreen`, `@PreviewLightDark` previews, entry builder and Hilt `@IntoSet`; the `AddExpenseKey` placeholder is removed (UI tests).

## Cycle 1 — Amount input

Rules, independent of the device locale:

- Only digits and one decimal point; a comma counts as a decimal point.
- At most two decimals and seven whole digits (S/ 9,999,999.99).
- Leading zeros are dropped (`0035` → `35`, `00.5` → `0.5`); a lone point becomes `0.`.
- `toMoney` reads the cleaned text as soles: `35` → 3,500, `35.9` → 3,590, `35.` → 3,500; blank text has no value.

### Tests first (red)

- [x] `AmountInputTest` — 8 cleaning rules and 5 reading rules

Stubs: `sanitize` returns an empty string and `toMoney` returns zero. Expected red: 13 JVM tests fail on assertions.

Suggested commit: `test(core-ui): add failing tests for amount input`

### Implementation (green)

- `sanitize` turns commas into points, keeps ASCII digits and the first point, cuts decimals to two and whole digits to seven, and drops leading zeros while keeping one zero before the point.
- `toMoney` cleans the text first, then reads soles and pads cents to two digits, using whole numbers only.

Suggested commit: `feat(core-ui): clean and read typed amounts`

## Cycle 2 — ViewModel

New module `:feature:expense:impl` (`coinflow.android.feature`), shared later with Edit expense. Spanish strings in its `res/values/strings.xml`.

| Type | Content |
|---|---|
| `AddExpenseUiState` | `amount` (cleaned text), `amountErrorRes`, `category`, `paymentMethod` (cash by default), `date`, `isDateToday`, `isDatePickerVisible`, `note`, `isSaving`; `isSaveEnabled` needs an amount, a category and no save in progress |
| `AddExpenseAction` | `AmountChanged`, `CategorySelected`, `PaymentMethodSelected`, `DateClicked`, `DateSelected`, `DatePickerDismissed`, `NoteChanged`, `SaveClicked`, `BackClicked` |
| `AddExpenseEvent` | `NavigateBack`, `ShowError(messageRes)` |

"Today" comes from an injected `java.time.Clock` (provided by `:app` in cycle 3), so tests use `TestCalendar.clock`. A zero amount is a field error (`UiState`); a failed save is a one-off `ShowError` event. Future dates are ignored.

Test support added to `:core:testing`: `TestCalendar.clock` and `FakeExpenseRepository.writeFailure`, which makes the next add or update throw.

### Tests first (red)

- [x] `AddExpenseViewModelTest` — empty form in cash dated today; typed amounts cleaned; save enabled only with amount and category; category and payment method selected; date picker opens; a past date closes it and is shown; a future date is ignored; dismissing closes it; a valid save stores the expense with a trimmed note and navigates back; a zero amount shows a field error and stores nothing; typing clears the error; a failed save shows an error and allows a retry; back navigates back

Events are collected into a list from `backgroundScope`, so a missing event fails an assertion instead of hanging the test. The stub ignores every action and starts with the default state. Tests that check a change back (dismiss, clearing the error) also assert the state before it, so none passes by accident. Expected red: 13 JVM tests fail on assertions.

Suggested commit: `test(add-expense): add failing tests for the add expense view model`

### Implementation (green)

- Every Action changes state through one `updateState { copy(...) }`; typing an amount cleans it with `AmountInput.sanitize` and clears the field error.
- `DateSelected` ignores dates after `LocalDate.now(clock)`; otherwise it sets the date, `isDateToday` and closes the picker.
- `SaveClicked` reads the amount with `AmountInput.toMoney`; zero or empty sets `amountErrorRes`. A valid form sets `isSaving`, calls `SaveExpenseUseCase` with id `0` and a trimmed note, then sends `NavigateBack`. Any failure other than cancellation resets `isSaving` and sends `ShowError`.
- `BackClicked` sends `NavigateBack`.

Suggested commit: `feat(add-expense): fill and save the new expense form`

## Cycle 3 — Screen

`AddExpenseScreen(uiState, onAction, modifier)` follows the design: back button and title, navy amount card with `S/` and a decimal keyboard, 3×2 category grid (`CategoryChip`), payment method `AnimatedSegmentedControl`, date and note rows, and "Guardar gasto" at the bottom. The date row opens a Material 3 `DatePickerDialog` while `isDatePickerVisible`. The amount and note fields carry their label as content description so screen readers and tests can find them.

Wiring (green): entry builder for `AddExpenseKey` with Hilt `@IntoSet`, `ShowError` shown as a toast from the entry, `Clock` provided by `:app`, the `AddExpenseKey` placeholder removed, and `CoinflowAppTest` given its own stand-in for New expense.

### Tests first (red)

- [x] `AddExpenseScreenTest` (UI) — typing an amount reports it; the amount is shown; the amount error is shown; tapping a category reports it; the chosen category is selected; tapping a payment method reports it; today is shown as "Hoy"; tapping the date reports it; cancelling the picker reports it; confirming reports the selected date; typing a note reports it; save is disabled while the form is incomplete; tapping save reports it; tapping back reports it

The stub draws an empty `Box`. Expected red: 14 UI tests fail on assertions.

Suggested commit: `test(add-expense): add failing tests for the add expense screen`

### Implementation (green)

- `AddExpenseScreen` only lays out its children; each child composable has its own file in `add/component/` (`AddExpenseTopBar`, `AmountCard`, `CategorySection`, `PaymentMethodSection`, `FormSection`, `FormRow`, `FormRowIcon`, `DateRow`, `NoteRow`, `SaveExpenseButton`, `ExpenseDatePicker`) with `internal` visibility and its own light and dark previews; shared sizes live in `AddExpenseDimensions`. Together they draw the design with `CategoryChip`, `AnimatedSegmentedControl` and `BasicTextField`s; the form scrolls between the top bar and the save button, which stay in place, and moves above the keyboard (`imePadding`). Dates read `5 dic 2026` (`es-PE`), with "Hoy, …" for today. Light and dark previews for an empty and a filled form.
- `CoinflowIcons` gains `Back`, `Calendar`, `Note` and `Check`.
- `expenseEntries(navigator)` resolves `AddExpenseViewModel` with `hiltViewModel`, observes `uiState`, turns `NavigateBack` into `navigator.goBack()` and `ShowError` into a toast; `ExpenseNavigationModule` contributes it with `@IntoSet`.
- `:app` depends on `:feature:expense:impl`, provides `Clock.systemDefaultZone()` (`ClockModule`) and no longer registers a placeholder for `AddExpenseKey`. `CoinflowAppTest` adds its own stand-in entry for New expense, so it keeps testing navigation without the real screen.

Suggested commit: `feat(add-expense): show the new expense form and open it from the quick action`

## Docs updated

- [x] roadmap
- [x] `CLAUDE.md`: new rule, one composable per file (section 7)
