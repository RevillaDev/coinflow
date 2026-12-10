# Budget limit card

- Date: 2026-12-09
- Status: Done
- Branch: `bugfix/budget-limit-card` (from `release/1.0`)
- Modules: `:feature:budgets:impl`
- Related ADRs: —

## Goal

The limit card in the budget form looks like the amount card in the expense form, which already follows the canvas ("Nuevo gasto" artboard). The canvas has no budget form, so the amount card is the reference.

## Cause

`BudgetLimitCard` still has the layout that `AmountCard` had before `feature/amount-card-centering`:

- The field has a minimum width of 80 dp and a maximum of 220 dp, and in practice it takes the maximum. That pushes the row off center.
- "S/" is centered vertically, at 24 sp SemiBold, instead of sitting on the limit's baseline at 28 sp Medium.
- The "Límite del mes" label is 14 sp instead of 13.

## Tests first (red)

New tests in `BudgetFormScreenTest`, with the limit "400.00" unless said otherwise:

- `theLimitRowIsCenteredInItsCard`: the row from "S/" to the end of the field is centered under "Límite del mes", within 1 dp.
- `theLimitFieldHasTheAmountCardWidth`: the field is 170 dp wide, even for "5".
- `theCurrencySitsOnTheLimitBaseline`: "S/" and the limit share their first baseline, within 1 dp.

Two should fail: the width (220 dp today) and the baseline. The row test probably passes already, because the whole row is centered as a block even when the field is 220 dp wide. It stays as a guard for the green change.

Suggested commit: `test(budgets): expect the limit card to match the amount card`

Red result: the width was 220 dp, against 170, and the baselines were 6.7 dp apart. The row test passed, as expected.

## Implementation (green)

`BudgetLimitCard` now follows `AmountCard`:

- The limit field is a fixed 170 dp wide, with the text aligned left. The row is centered as a block, and the 80/220 dp bounds are gone.
- "S/" and the field use `alignByBaseline()`.
- "S/" is Space Grotesk 28 sp Medium, and the "Límite del mes" label is 13 sp.
- The limit keeps its 44 sp, smaller than the amount's 48 sp, so limits in the thousands fit in the 170 dp field.

The two cards are now almost the same composable. Extracting a shared `MoneyInputCard` is left for after 1.0, so this fix stays small.

Suggested commit: `fix(budgets): match the limit card to the amount card`
