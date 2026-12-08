# Accessibility polish

- Date: 2026-12-07
- Status: Done
- Branch: `feature/accessibility-polish`
- Modules: `:core:designsystem`, `:feature:home:impl`, `:feature:transactions:impl`, `:feature:statistics:impl`, `:feature:budgets:impl`, `:feature:expense:impl`
- Related ADRs: 0008, 0011

## Goal

Before 1.0, the app works with TalkBack, large text and "Remove animations". Charts and progress bars have enough contrast. Every empty screen tells the user what to do next.

## Audit

| Area | Finding | Cycle |
|---|---|---|
| Text contrast | Every text pair already meets 4.5:1 (`ColorAccessibilityTest`) | — |
| Graphic contrast | In the light theme, three colors are below 3:1 against what they sit on. The near-limit budget bar `#F2A93B` on its track `#E6E9F1` is 1.64:1. The Food chart color `#F2A93B` on white is 2.00:1. The Transport chart color `#37B6E9` on white is 2.33:1. The dark theme passes | 1 |
| Content descriptions | Every icon-only button has a label, and decorative icons have none. The amounts, the donut and the bar chart have spoken descriptions | — |
| Headings | Only the transaction day headers are headings, so TalkBack cannot jump between screens' titles | 2 |
| Empty states | Each screen has a one-line message but no next step | 3 |
| Remove animations | All motion uses `animate*AsState` with springs and tweens. Compose scales these by the system animator duration scale, so with "Remove animations" they finish at once. Nothing uses `withFrameNanos` or infinite transitions | 4 |

## Scope and cycles

1. **Graphic contrast**: graphics (bars, chart colors, the summary progress) meet 3:1 against what they sit on, in both themes (JVM tests).
2. **Headings**: screen titles are semantic headings (UI tests).
3. **Empty states**: one shared `EmptyState` with a message and a hint (UI tests).
4. **Remove animations**: a guard test that the quick-action menu opens without waiting when the animation scale is zero (UI test).

## Cycle 1 — Graphic contrast

WCAG 1.4.11 asks for 3:1 between a graphic that carries meaning and the colors next to it.

### Tests first (red)

`ColorAccessibilityTest` gains `graphicPairs` for each theme. It covers:

- the on-track, near-limit and over-limit bars against their track (`surfaceVariant`);
- the summary card accent against its track;
- each category chart color against `surface`.

Expected failures:

- `every light theme graphic meets the non-text minimum`, listing the near-limit bar (1.64:1), the Food chart (2.00:1) and the Transport chart (2.33:1).

The dark test already passes. It stays as a guard, so a later dark change cannot break it.

Suggested commit: `test(designsystem): check graphic contrast in both themes`

### Implementation (green)

- New light-only tokens: `AmberDeep` `#C2700A` and `CyanDeep` `#168BBD`.
  - The light near-limit bar uses `AmberDeep`: 3.08:1 on its track and 3.74:1 on white.
  - The light Food chart uses `AmberDeep`: 3.74:1 on white.
  - The light Transport chart uses `CyanDeep`: 3.84:1 on white.
- The dark theme keeps `#F2A93B` and `#37B6E9`.
- `docs/design/design-system.md` has the new values and lists what `ColorAccessibilityTest` checks.

Suggested commit: `fix(designsystem): deepen light chart and near-limit colors`

## Cycle 2 — Headings

TalkBack can jump from heading to heading, so every screen title and every section title is a semantic heading.

| Screen | Headings |
|---|---|
| Home | The month ("Diciembre 2026"), "Por categoría", "Últimos movimientos" |
| Transactions | "Movimientos" (day headers already are) |
| Statistics | "Estadísticas", "Gasto por categoría", "Últimos 6 meses" |
| Budgets | "Presupuestos" |
| Budget form | "Nuevo presupuesto" / "Editar presupuesto" |
| Add expense, edit expense | "Nuevo gasto", "Editar gasto" |

### Tests first (red)

- Each screen test gains one test that looks for its texts with `hasText(...) and isHeading()`.
- Home: `theMonthAndItsSectionsAreHeadings`.
- Statistics: `theTitleAndTheChartsAreHeadings`.
- Transactions, Budgets, budget form, add expense and edit expense: `theTitleIsAHeading`.
- No text is a heading yet, so all 7 tests fail because no node is found.

Suggested commit: `test(a11y): expect screen and section titles to be headings`

### Implementation (green)

- `Modifier.semantics { heading() }` is on the title text of:
  - `HomeHeader` and Home's `SectionHeader`, which covers "Por categoría" and "Últimos movimientos";
  - `TransactionsScreen`;
  - `StatisticsScreen`, `CategoryDonutCard` and `MonthlyTrendCard`;
  - `BudgetsHeader` and `BudgetFormTopBar`;
  - `ExpenseFormTopBar`, which both expense screens share.
- The form field labels (`FormSection`: "Monto", "Categoría"…) stay plain text. They label one field each and are not sections to jump to.
- `docs/design/design-system.md` gains an Accessibility section with the heading rule.

Suggested commit: `feat(a11y): mark screen and section titles as headings`

## Cycle 3 — Empty states

Every empty list says what to do next. One shared `EmptyState(message, hint)` in `:core:designsystem` shows the message and a hint. It merges both into one node, so TalkBack reads them together.

| Screen | Message | Hint |
|---|---|---|
| Home, no expenses this month | Aún no hay gastos este mes | Toca + y elige Nuevo gasto para registrar uno. |
| Transactions, no expenses | Aún no registras gastos | Toca + y elige Nuevo gasto para registrar el primero. |
| Transactions, no matches | No hay gastos que coincidan | Prueba con otra palabra o categoría. |
| Budgets, no category budgets | Aún no tienes presupuestos por categoría | Toca + para crear uno. |
| Statistics, no spending in the period | Aún no hay gastos en este periodo | Elige otro periodo o registra un gasto. |

### Tests first (red)

- `EmptyState` is a stub that draws an empty `Box`.
- `EmptyStateTest`, 2 tests:
  - `theMessageAndTheHintAreShown`;
  - `screenReadersReadTheMessageAndTheHintTogether`, which needs one node with both texts.
- One test per empty case looks for a single node with the message and its hint:
  - Home: `anEmptyMonthSuggestsAddingAnExpense`;
  - Transactions: `anEmptyHistorySuggestsAddingAnExpense` and `aSearchWithoutResultsSuggestsAnotherSearch`;
  - Budgets: `withoutCategoryBudgetsItSuggestsAddingOne`;
  - Statistics: `aPeriodWithoutSpendingSuggestsAnotherPeriod`.
- Expected: all 7 fail because no node is found. The existing message tests keep passing.

Suggested commit: `test(a11y): expect empty states with a hint read as one`

### Implementation (green)

- `EmptyState` is a centered `Column` with `semantics(mergeDescendants = true)`.
  - The message is `titleSmall` in `onSurface`.
  - The hint is `bodySmall` in `onSurfaceVariant`.
  - Both pairs are already checked on `surface` and `background`.
  - Callers add their own padding.
- New strings: `home_no_expenses_hint`, `transactions_empty_hint`, `transactions_no_results_hint`, `budgets_empty_hint` and `statistics_empty_hint`.
- Where it is used:
  - `LatestTransactionsSection` (Home);
  - `HistoryEmptyMessage` (Transactions), which picks the empty or no-results texts;
  - `CategoryBudgetsCard` (Budgets);
  - `CategoryDonutCard` (Statistics).
- `docs/design/design-system.md` gains the empty-state rule.

Suggested commit: `feat(a11y): suggest a next step on every empty list`

## Cycle 4 — Remove animations

All motion uses `animate*AsState`. Compose runs it with the window's `MotionDurationScale`, which follows the system animator duration scale. With "Remove animations" the scale is zero and each animation ends on its first frame. Nothing needs to change, so this cycle adds guard tests only. They pass from the start and fail if someone later drives motion by hand.

### Guard tests

- `LiquidBottomBarWithoutAnimationsTest.closingTheMenuHidesTheQuickActionsAtOnce`:
  - the rule runs with a `MotionDurationScale` of zero;
  - the menu starts open and "Nuevo gasto" is shown;
  - after closing it and advancing the clock 100 ms, the quick action is gone.
- `LiquidBottomBarTest.closingTheMenuAnimatesTheQuickActionsAway` is the control. With normal motion the quick action still exists 100 ms after closing, because the spring has not settled. This proves the guard really measures the animation scale.
- `docs/testing.md` explains:
  - how to test motion without animations;
  - how to run a single test class;
  - which emulator settings keep instrumented tests fast.
- `docs/design/design-system.md` adds the motion rule.

Suggested commit: `test(designsystem): guard the liquid menu against removed animations`
