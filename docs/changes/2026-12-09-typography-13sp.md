# Secondary text at 13 sp

- Date: 2026-12-09
- Status: Done
- Branch: `bugfix/typography-13sp` (from `release/1.0`)
- Modules: `:core:designsystem`, `:feature:home:impl`, `:feature:transactions:impl`, `:feature:statistics:impl`, `:feature:budgets:impl`, `:feature:expense:impl`
- Related ADRs: 0008

## Goal

The canvas sets secondary text (labels, summaries, hints) at 13 px. The typography had no 13 sp style, so those texts used `bodyMedium` at 14 sp. `bodySmall` becomes Inter 13 sp regular and takes over every secondary text the canvas draws at 13 px.

| Where | Text in the canvas |
|---|---|
| Summary card (Home) | "Gastado este mes", "de S/ … presupuestados", "Te quedan …", "Quedan … días" |
| Home header | "Resumen del mes" |
| Transactions | the count and the total under the filters |
| Statistics | both lines of the month comparison |
| Budgets | "… · total", "…% usado", "de S/ …", and the hint without an overall budget |
| Expense form | the "Fecha" and "Nota" labels, plus the "Monto" label that used to set 13 sp by hand |
| Budget form | the "Límite del mes" label that used to set 13 sp by hand |

## Tests first (red)

- `CoinflowTypographyTest`: `secondary text uses the body font at 13 sp regular` (bodySmall). It is 12 sp today.
- UI tests read the font size from each text's `TextLayoutResult` (unmerged tree):
  - `SummaryCardTest.theSecondaryTextsUseTheSecondarySize`;
  - `HomeScreenTest.theMonthSummaryLabelUsesTheSecondarySize`;
  - `TransactionsScreenTest.theCountAndTotalUseTheSecondarySize`;
  - `StatisticsScreenTest.theComparisonUsesTheSecondarySize`;
  - `BudgetsScreenTest.theOverallBudgetDetailsUseTheSecondarySize`;
  - `AddExpenseScreenTest.theFormRowLabelsUseTheSecondarySize`.

All seven should fail with 12 sp (JVM) or 14 sp (UI).

Suggested commit: `test(designsystem): expect secondary text at 13 sp`

Red result: the JVM test failed at 12 sp and the six UI tests at 14 sp, as expected.

## Implementation (green)

- `CoinflowTypography.bodySmall` is now Inter 13 sp regular with an 18 sp line height. It used to be Material's 12 sp.
- `bodyMedium` becomes `bodySmall` in these components:
  - `SummaryCard`, 4 texts;
  - `HomeHeader`;
  - `HistorySummary`, 2 texts;
  - `MonthComparisonCard`, 2 texts;
  - `OverallBudgetCard`, 4 texts, including the hint shown without an overall budget;
  - `FormRow`.

  Texts that were already semibold keep their `fontWeight`.
- `AmountCard` and `BudgetLimitCard` drop their own `LabelFontSize` and use `bodySmall`.
- `EmptyState`'s hint already used `bodySmall`, so it grows from 12 to 13 sp.
- `bodyMedium` (14 sp) stays for list text and field values, as in the canvas. Error messages under the cards also stay at 14 sp, because the canvas has none.
- `docs/design/design-system.md` adds `bodySmall` to the typography table.

Suggested commit: `fix(designsystem): set secondary text at 13 sp as in the design`
