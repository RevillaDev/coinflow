# Add expense

- Date: 2026-12-05
- Status: In progress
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

- Pending.

## Cycle 3 — Screen

- Pending.

## Docs updated

- [x] roadmap
