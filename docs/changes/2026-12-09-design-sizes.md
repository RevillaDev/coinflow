# Design sizes

- Date: 2026-12-09
- Status: In progress
- Branch: `bugfix/design-sizes` (from `release/1.0`)
- Modules: `:feature:home:impl`, `:feature:budgets:impl`, `:feature:statistics:impl`
- Related ADRs: 0008

## Goal

Fix the remaining text sizes that differ from the canvas, from the review done at the start of the stabilization.

| Where | Canvas | App |
|---|---|---|
| Home, "Hoy" and "Promedio diario" values | Space Grotesk 20 px | 24 sp (`headlineSmall`) |
| Budgets, overall amount | Space Grotesk 26 px | 24 sp |
| Budgets, category name in each row | Inter 14 px semibold | 15 sp (`titleSmall`) |
| Statistics, total in the donut | Space Grotesk 17 px, whole soles ("S/ 2,184") | Inter 15 sp, with cents |

## Tests first (red)

- `HomeScreenTest.theDailyStatsUseTheDesignSize`: "S/ 48.00" and "S/ 99.30" at 20 sp.
- `BudgetsScreenTest.theOverallAmountUsesTheDesignSize`: "S/ 2,184.50" at 26 sp.
- `BudgetsScreenTest.aCategoryBudgetNameUsesTheListSize`: "Comida" at 14 sp.
- `StatisticsScreenTest.theDonutTotalUsesTheDesignSize`: "S/ 2,184" at 17 sp.
- `StatisticsScreenTest.theDonutShowsTheTotalAndTheLegend` now expects "S/ 2,184", without cents, as in the canvas.

All five should fail.

Suggested commit: `test(ui): expect the remaining text sizes from the design`

## Implementation (green)

- Pending.
