# Screens

Design canvas (light and dark, interactive prototype): https://claude.ai/artifact/Cr12C3k9WcJtZKK2aTi8XK

| Screen | Feature module | NavKey | Content |
|---|---|---|---|
| Home | `:feature:home` | `HomeKey` | Monthly summary card (spent vs budget, remaining, days left), today and daily average, category breakdown bar, latest transactions |
| Add expense | `:feature:expense` | `AddExpenseKey` / `EditExpenseKey(id)` | Amount, category grid, payment method (Cash, Card, Yape/Plin) segmented control, date, note, save |
| Transactions | `:feature:transactions` | `TransactionsKey` | Search, category filter chips, list grouped by day with daily totals |
| Statistics | `:feature:statistics` | `StatisticsKey` | Period selector (week/month/year), category donut with legend, 6-month bar chart, month-over-month insight |
| Budgets | `:feature:budgets` | `BudgetsKey` | Monthly total progress, status summary chips, per-category budget rows with status |

Global UI: `LiquidBottomBar` with the quick-action menu (New expense → `AddExpenseKey`, Budget). Recurring expense is planned after 1.0 (ADR-0011).

Every screen ships `@PreviewLightDark` previews of its stateless composable.
