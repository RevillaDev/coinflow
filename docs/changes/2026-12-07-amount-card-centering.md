# Amount card centering

- Date: 2026-12-07
- Status: Done
- Branch: `feature/amount-card-centering`
- Modules: `:feature:expense:impl`
- Related ADRs: —

## Goal

The amount card of the expense form matches the "Nuevo gasto" artboards. The row with "S/" and the amount is centered under "Monto", "S/" sits on the amount's baseline, and the sizes are the canvas's.

## Cause

The amount field has a minimum width of 80 dp and its text is left-aligned. A short amount ("5") is narrower than the field, so the empty space after the digits pushes the visible row off center. The row also centers "S/" vertically instead of aligning it by baseline.

## Tests first (red)

`AddExpenseScreenTest`:

- `aShortAmountStaysCenteredInItsCard`: with amount "5", the middle point between where "S/" starts and where the typed text ends must match the center of the "Monto" label, within 1 dp. The text width comes from the field's `GetTextLayoutResult`, so the empty space inside the field does not count.
- `theCurrencySitsOnTheAmountBaseline`: the first baseline of "S/" and of the amount field must match, within 1 dp.

Both failed with the old card:

- The center was off by 95 dp (213.5 against 118.2). The field took its full 220 dp, not its 80 dp minimum, so the row was even further off center than the cause above suggests.
- The baselines were 8 dp apart.

Suggested commit: `test(expense): expect the amount row centered and on one baseline`

## Implementation (green)

The first green version sized the field to its text. The row stayed centered for any amount, but in the emulator it no longer matched the "Nuevo gasto" artboards. The rule is that the screens follow the canvas, so the card now copies the artboard:

- The amount field is a fixed 170 dp wide, like the artboard's input, with the text aligned to the left. The row ("S/", 6 dp, field) is centered as a block.
  - Before, the field grew to 220 dp. That pushed the row off center and was the reported bug.
  - A very short amount still leaves room after the digits, as in the canvas.
- "S/" and the field use `alignByBaseline()` (`align-items: baseline`).
- Sizes from the artboard:
  - "Monto": 13 sp (it was 14).
  - "S/": Space Grotesk 28 sp Medium (it was 24 sp SemiBold).
  - The amount stays at 48 sp SemiBold.
- Add expense and edit expense share `AmountCard`, so both screens get the fix.

The tests follow the design decision:

- `aShortAmountStaysCenteredInItsCard` from the red commit expected the typed text, not the row, to be centered. The canvas does not do that, so it is replaced:
  - `theAmountRowIsCenteredInItsCard`: with "35.90", the row from "S/" to the end of the field is centered under "Monto".
  - `theAmountFieldHasTheDesignWidth`: the field is 170 dp wide, even for "5".
- `theCurrencySitsOnTheAmountBaseline` stays as it was.

Suggested commit: `fix(expense): match the amount card to the design`
