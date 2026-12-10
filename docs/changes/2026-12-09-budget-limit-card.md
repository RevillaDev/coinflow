# Budget limit card

- Date: 2026-12-09
- Status: In progress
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

## Implementation (green)

- Pending.
