# Statistics

- Date: 2026-12-07
- Status: Done
- Branch: `feature/statistics`
- Modules: `:core:model`, `:feature:home:impl`, `:feature:statistics:impl`, `:app`
- Related ADRs: 0001, 0006, 0010

## Goal

The user sees where the money goes: spending by category for a period (week, month or year) as a donut, the last six months as bars with their average, and how this month compares with the previous one. Design: canvas artboards "Estadísticas" (light and dark).

## Scope and cycles

0. **Shared category share** (refactor, no red phase) — `CategoryShare` moves from `:feature:home:impl` to `:core:model`, because Statistics shows the same thing.
1. **Statistics use case** — `ObserveStatisticsUseCase(period)` (JVM tests).
2. **ViewModel** — `StatisticsViewModel`, the period is its state (JVM tests).
3. **Screen** — `StatisticsScreen` with a donut and a bar chart drawn with `Canvas`, one composable per file; the last placeholder (`StatisticsKey`) is removed (UI tests).

## Cycle 0 — Shared category share

- `CategoryShare(category, amount, percentage)` now lives in `com.revilla.labs.coinflow.core.model` (moved with `git mv`); Home only changes imports.
- Behaviour does not change; Home's 25 JVM and 15 UI tests are the safety net.

Suggested commit: `refactor(core-model): share category shares between home and statistics`

## Cycle 1 — Statistics use case

New module `:feature:statistics:impl` (`coinflow.android.feature`). `ObserveStatisticsUseCase(period)` returns `Statistics`; today comes from the injected `Clock`.

| Value | Rule |
|---|---|
| Period | `WEEK` = the last seven days including today; `MONTH` = this month up to today; `YEAR` = this year up to today |
| `total`, `categoryShares` | Spending of the period, by category, largest first, with whole-number percentages (`CategoryShare`) |
| `monthlyTrend` | The six months ending this month, oldest first; months without spending are zero |
| `monthlyAverage` | The six months' total divided by six, rounded down to the cent |
| `monthComparison` | This month against the previous one: `changePercentage` (negative = less) and this month's largest category; `null` when the previous month has no spending. It does not depend on the period |

### Tests first (red)

- [x] `ObserveStatisticsUseCaseTest` — the month by category with percentages and total; the week covers the last seven days; the year covers this year; the six-month trend with zeros; the monthly average rounded down; the month comparison with its largest category; no comparison without a previous month; a period without spending

The stub returns `-1` as total and average, empty lists and a placeholder comparison. Expected red: 8 JVM tests fail on assertions.

Suggested commit: `test(statistics): add failing tests for the statistics of a period`

### Implementation (green)

- `StatisticsPeriod.datesEndingOn(today)` gives each period's date range.
- The use case combines three repository flows: spending by category for the period, spending by month for the six-month window, and spending by category for this month (for the largest category).
- The trend fills missing months with zero; the average and percentages use whole-number division of minor units; only the month-over-month change uses floating point, to round a percentage.

Suggested commit: `feat(statistics): summarize spending by period, month and trend`

## Cycle 2 — ViewModel

| Type | Content |
|---|---|
| `StatisticsUiState` | `period` (month by default), `total`, `categoryShares`, `monthlyTrend`, `monthlyAverage`, `monthComparison`, `isLoading` |
| `StatisticsAction` | `PeriodSelected(period)` |

Statistics has no navigation of its own, so it has no Event type. The period is the ViewModel's own state; the statistics come from `ObserveStatisticsUseCase(period)` with `asLiveData()`.

### Tests first (red)

- [x] `StatisticsViewModelTest` — starts on this month; the week shows the last seven days; the year shows this year; trend, average and comparison come from the statistics; a new expense updates them by itself

The ViewModel is created in `@Before` after four expenses are stored. The stub exposes the default state and ignores the Action. Expected red: 5 JVM tests fail on assertions.

Suggested commit: `test(statistics): add failing tests for the statistics view model`

### Implementation (green)

- `period` is a `MutableStateFlow`; `flatMapLatest` switches `ObserveStatisticsUseCase` to the chosen period, the result maps to `StatisticsUiState` and is exposed with `asLiveData()`.

Suggested commit: `feat(statistics): switch the statistics period from the view model`

## Cycle 3 — Screen

`StatisticsScreen(uiState, onAction, modifier)` follows the design:

- Title and the period selector (`AnimatedSegmentedControl`: Semana, Mes, Año).
- "Gasto por categoría": a donut drawn with `Canvas` in the categories' chart colors with "Total" and the amount in the middle, and a legend with each category and its percentage. Screen readers hear "Gráfico de dona: Comida 34%, Transporte 19%…". Without spending: "Aún no hay gastos en este periodo".
- "Últimos 6 meses": six bars with their value in whole soles above and the short month below, the current month highlighted, and "Promedio S/ …". Screen readers hear every month with its amount.
- The comparison card: "19% menos que en noviembre." (or "más", or "Igual que en noviembre.") and "Comida es tu mayor gasto este mes."; hidden without a comparison.

The design says "sigue siendo tu mayor gasto"; the app says "es tu mayor gasto este mes", because it does not know last month's largest category.

Wiring (green): `StatisticsKey` entry, Hilt `@IntoSet`, `:app` depends on `:feature:statistics:impl`, and the placeholder package (`PlaceholderScreen`, `placeholderEntries`, `PlaceholderNavigationModule` and their strings) is deleted because no key needs it any more; `CoinflowAppTest` keeps its stand-ins.

### Tests first (red)

- [x] `StatisticsScreenTest` (UI) — tapping a period; the chosen period is selected; the donut's total and legend; the donut's description; the trend's months and average; the trend's description; spending less; spending more; no insight without a comparison; a period without spending

The stub draws an empty `Box`. The "no insight" test first checks that the trend is on screen, so it cannot pass on an empty screen. Expected red: 10 UI tests fail on assertions.

Suggested commit: `test(statistics): add failing tests for the statistics screen`

### Implementation (green)

- `StatisticsScreen` shows a progress indicator while loading, then a scrolling column with room for the liquid bottom bar; the comparison card only appears with a comparison.
- `statistics/component/`, one composable per file with light and dark previews: `PeriodSelector` (wraps `AnimatedSegmentedControl`), `DonutChart` (`Canvas` arcs in chart colors with a small gap, a grey ring when there is nothing, total in the middle, content description), `ShareLegendRow`, `CategoryDonutCard`, `MonthBar`, `MonthlyTrendCard` (bars scaled to the highest month, current month in primary, past months at 35 % alpha, content description), `MonthComparisonCard`; shared values in `StatisticsDimensions`, month names and whole soles in `StatisticsLabels.kt`.
- `CoinflowIcons.Trend` for the comparison card.
- `statisticsEntries()` and `StatisticsNavigationModule` (`@IntoSet`); Statistics navigates nowhere, so its entry builder ignores the `Navigator`.
- `:app` depends on `:feature:statistics:impl`; the `placeholder` package and the `placeholder_coming_soon` string are deleted. `CoinflowAppTest` uses a stand-in for Statistics too. `docs/navigation.md` now describes the one-entry-per-key rule without placeholders.

Suggested commit: `feat(statistics): chart spending by category and by month`

## Docs updated

- [x] roadmap
- [x] navigation
