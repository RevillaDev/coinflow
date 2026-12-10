# Design sizes

- Date: 2026-12-09
- Status: Done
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

Red result: all five failed. Home 24 sp, overall amount 24 sp, category name 15 sp, and no "S/ 2,184" in the donut.

## Implementation (green)

- `DailyStatCard`: the value uses `headlineSmall` (Space Grotesk) at 20 sp, with a 26 sp line height.
- `OverallBudgetCard`: the spent amount uses `headlineSmall` at 26 sp, with a 32 sp line height.
- `CategoryBudgetRow`: the category name uses `bodyMedium` semibold (14 sp), not `titleSmall`.
- `DonutChart`: the total uses `headlineSmall` at 17 sp, with a 22 sp line height. It shows whole soles through the new `statistics_whole_amount` string ("S/ %1$s") and `wholeSoles()`. The donut's spoken description is unchanged.

Suggested commit: `fix(ui): match the remaining text sizes to the design`
