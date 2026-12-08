# Amount card centering

- Date: 2026-12-07
- Status: In progress
- Branch: `feature/amount-card-centering`
- Modules: `:feature:expense:impl`
- Related ADRs: —

## Goal

In the amount card of the expense form, "S/" and the typed amount stay centered under "Monto" while the user types. "S/" also sits on the amount's baseline, as in the design ("Nuevo gasto" artboard: `align-items: baseline`).

## Cause

The amount field has a minimum width of 80 dp and its text is left-aligned. A short amount ("5") is narrower than the field, so the empty space after the digits pushes the visible row off center. The row also centers "S/" vertically instead of aligning it by baseline.

## Tests first (red)

`AddExpenseScreenTest`:

- `aShortAmountStaysCenteredInItsCard`: with amount "5", the middle point between where "S/" starts and where the typed text ends must match the center of the "Monto" label, within 1 dp. The text width comes from the field's `GetTextLayoutResult`, so the empty space inside the field does not count.
- `theCurrencySitsOnTheAmountBaseline`: the first baseline of "S/" and of the amount field must match, within 1 dp.

Both fail with the current card.

Suggested commit: `test(expense): expect the amount row centered and on one baseline`

## Implementation (green)

- Pending.
