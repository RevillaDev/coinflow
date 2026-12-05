# Core database

- Date: 2026-12-05
- Status: Done
- Branch: `feature/core-database`
- Modules: `:core:database`
- Related ADRs: 0005

## Goal

The Room database that every screen reads from: expenses and budgets, the queries each screen needs, and an exported schema for future migrations.

## Scope

- In scope: `CoinflowDatabase` v1, `ExpenseEntity`, `BudgetEntity`, `ExpenseDao`, `BudgetDao`, type converters, query results `CategoryTotal` and `MonthTotal`, Hilt module, exported schema in `core/database/schemas`.
- Out of scope: mapping entities to domain models and repositories (item 2.2). Search by text and category filters run in the domain layer, because category labels are localized strings that SQL can't match.

## Storage decisions

| Value | Column | Why |
|---|---|---|
| Amount | `amount_minor_units INTEGER` | Exact cents, no floating point |
| Date | `date INTEGER` (epoch day), indexed | Range queries and ordering by number; month grouping with `strftime` |
| Month | `month TEXT` (`2026-12`) | Readable, sorts correctly, same format `strftime('%Y-%m')` produces |
| Category, payment method | `TEXT` persisted id (`food`, `mobile_wallet`) | Ids never change; enum names may be renamed |
| Budget scope | `scope TEXT` (`overall` or a category id) | One unique index on `(month, scope)` guarantees one budget per scope and month; a nullable category column would allow duplicate overall budgets because SQLite treats `NULL`s as distinct |

Unknown stored ids fail fast with `IllegalStateException` instead of silently turning into another category.

## Tests first (red)

JVM (`src/test`):

- [x] `DateConvertersTest` — a date is stored as its epoch day and read back; a month is stored as `yyyy-MM` and read back
- [x] `ModelConvertersTest` — categories, payment methods and budget scopes are stored by their persisted ids and read back; unknown ids are rejected

Instrumented with an in-memory database (`src/androidTest`):

- [x] `ExpenseDaoTest` — insert and observe by id, update, delete, all expenses newest first, same day most recently added first, date range including both ends, totals by category largest first, monthly totals oldest first
- [x] `BudgetDaoTest` — budgets of one month only, overall and category budgets share a month, saving the same month and scope replaces the budget, delete

The converter stubs return fixed values and the DAO queries end in `AND 0` (or `WHERE 0`), so they compile against the real schema but return nothing; `BudgetDao.save` ignores conflicts. Expected red: 13 JVM tests and 12 instrumented tests fail on assertions.

Suggested commit: `test(core-database): add failing tests for converters and daos`

## Implementation (green)

- Converters store dates as epoch days, months as ISO `yyyy-MM`, and categories, payment methods and budget scopes by persisted id; unknown ids throw `IllegalStateException`.
- Expense lists are ordered by `date DESC, id DESC`, so expenses of the same day show the most recently added first.
- `observeTotalsByCategory` groups the range by category, largest first; `observeMonthlyTotals` groups it by `strftime('%Y-%m', …)`, oldest month first. Months without expenses are left out; the statistics screen fills them with zero.
- `BudgetDao.save` uses `REPLACE`, so saving a budget for an existing month and scope replaces it.
- `DatabaseModule` (Hilt, `SingletonComponent`) provides the single `CoinflowDatabase` (`coinflow.db`) and both DAOs. The module applies `coinflow.hilt`.

Suggested commit: `feat(core-database): store expenses and budgets with room`

## Docs updated

- [x] roadmap
- [x] architecture
