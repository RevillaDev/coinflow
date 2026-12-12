# Roadmap — Coinflow 1.0

Every item is one `feature/` branch from `main` with its own change record in `docs/changes/` and the TDD cycle (failing tests → developer commit, implementation → developer commit). Scope decisions for 1.0: [ADR-0011](adr/0011-release-1-0-scope.md).

Status: ✅ done · 🔄 in progress · ⬜ pending

## Phase 0 — Project foundation

| # | Branch | Scope | Status |
|---|---|---|---|
| 0.1 | — | `CLAUDE.md`, `docs/`, ADRs 0001–0010 | ✅ |
| 0.2 | `feature/add-dependencies` | Version catalog and root plugins | ✅ |
| 0.3 | `feature/build-logic` | Convention plugins, `:app` migrated | ✅ |
| 0.4 | `feature/roadmap` | This roadmap and ADR-0011 | ✅ |
| 0.5 | `feature/git-attributes` | `.gitattributes` to normalize line endings | ✅ |

## Phase 1 — Shared core (`:core:*`)

| # | Branch | Scope | Tests first | Done when | Status |
|---|---|---|---|---|---|
| 1.1 | `feature/core-model` | `:core:model` (`coinflow.jvm.library`): `Money` (minor units, PEN), fixed `Category` enum (Food, Transport, Utilities, Shopping, Health, Leisure), `PaymentMethod` (Cash, Card, Yape/Plin), `Expense`, `Budget`, `BudgetStatus` | `Money` arithmetic and comparison; budget status rule (< 85 % on track, 85–100 % near limit, > 100 % over budget) | Pure Kotlin models, all tests green | ✅ |
| 1.2 | `feature/core-navigation` | `:core:navigation`: `Navigator`, `EntryBuilder`, `currentTopLevelKey` (`TopLevelDestination` lives in `:app`) | `navigate`, `navigateToTopLevel`, `goBack`, top-level tab derived from a back stack | Navigator tested without Compose | ✅ |
| 1.3 | `feature/core-designsystem` | `:core:designsystem`: `CoinflowTheme` (light/dark "Noche índigo" tokens), typography with downloadable Google Fonts (Space Grotesk, Inter) and system fallback, category colors, `AnimatedSegmentedControl`, category chip, summary card, `LiquidBottomBar` with 2 quick actions (New expense, Budget) | Compose UI tests: segmented selection, quick-action menu open/close and action callbacks | Every component has `@PreviewLightDark` previews; adds `ui-text-google-fonts` | ✅ |
| 1.4 | `feature/core-ui` | `:core:ui`: `ObserveEvents`, `AmountText`, `TransactionRow`, preview sample data | Amount formatting (`S/ 1,234.50`) | Previews light and dark | ✅ |
| 1.5 | `feature/core-testing` | `:core:testing`: `MainDispatcherRule`, test data builders (`anExpense()`, `aBudget()`) | — (test utilities) | Usable from feature tests | ✅ |

## Phase 2 — Data

| # | Branch | Scope | Tests first | Done when | Status |
|---|---|---|---|---|---|
| 2.1 | `feature/core-database` | `:core:database`: `CoinflowDatabase` v1, `ExpenseEntity`, `BudgetEntity`, DAOs, `TypeConverter`s, exported schema | DAO tests with an in-memory database: expenses by month, totals by category, budgets by month | Queries for every screen are covered | ✅ |
| 2.2 | `feature/core-data` | `:core:domain` repository interfaces and shared use cases (`@Inject` via `javax.inject`), `:core:data` implementations, mappers, Hilt bindings; fake repositories in `:core:testing` | Repositories with fake DAOs, entity ↔ domain mappers, use cases | Domain `Flow`s work end to end; adds `javax.inject` | ✅ |

## Phase 3 — App shell

| # | Branch | Scope | Tests first | Done when | Status |
|---|---|---|---|---|---|
| 3.1 | `feature/app-shell` | `CoinflowApplication` (`@HiltAndroidApp`), `MainActivity`, `CoinflowApp` root composable with `rememberNavBackStack`, `LiquidBottomBar` wired, `:api` keys for all features, `TopLevelDestination`, placeholder entries | Selected tab derived from the back stack; quick actions navigate to the right keys | App starts and navigates between placeholder screens | ✅ |

## Phase 4 — Features (one branch per screen, in this order)

| # | Branch | Scope | Why this order | Status |
|---|---|---|---|---|
| 4.1 | `feature/add-expense` | Amount, category, payment method, date, note, save | Every other screen needs data | ✅ |
| 4.2 | `feature/home` | Month summary, budget progress, category breakdown, latest transactions, month picker | Main screen | ✅ |
| 4.3 | `feature/transactions` | Search, category filters, list grouped by day with daily totals | History | ✅ |
| 4.4 | `feature/edit-expense` | Edit and delete from history | Completes expense CRUD | ✅ |
| 4.5 | `feature/budgets` | Monthly total and per-category budgets, status chips, create/edit budget | Uses expense totals | ✅ |
| 4.6 | `feature/statistics` | Period selector, category donut, 6-month trend, month-over-month insight | Needs historical data | ✅ |

Each feature includes: `:feature:<name>:api` and `:impl`, ViewModel tests (Actions → UiState/Events), UI tests of the stateless screen, `@PreviewLightDark` previews, string resources.

## Phase 5 — Release 1.0

| # | Branch | Scope | Status |
|---|---|---|---|
| 5.1 | `feature/accessibility-polish` | Contrast audit, content descriptions, respect "remove animations", empty states | ✅ |
| 5.2 | `feature/release-config` | App icon, R8 rules check, version name | ✅ |
| 5.3 | `release/1.0` (created by the developer) | Stabilization with `bugfix/` branches, then publish. Integrated into `main`; publishing waits for Play Console access | ✅ |

## Phase 6 — Release 1.1: settings and recurring expenses

Decisions: [ADR 0012](adr/0012-release-1-1-recurring-expenses.md). Design: canvas row "Después de 1.0" (Ajustes, Gastos fijos, Nuevo gasto fijo).

| # | Branch | Scope | Tests | Status |
|---|---|---|---|---|
| 6.1 | `feature/recurring-expense-data` | `RecurringExpense` model, Room table and DAO, link from generated expenses, migration 1 → 2, repository | DAO, migration and repository tests | ⬜ |
| 6.2 | `feature/recurring-expense-registration` | Use case that registers due charges (catch-up, last day of short months, paused), run when the app starts | JVM use case tests with `TestCalendar` | ⬜ |
| 6.3 | `feature/settings` | Settings hub with rows for recurring expenses and the privacy note; gear button in the Home header | ViewModel and UI tests | ⬜ |
| 6.4 | `feature/recurring-expenses` | List: month total, upcoming charges, paused items; open one to edit | ViewModel and UI tests | ⬜ |
| 6.5 | `feature/recurring-expense-form` | New and edit form (amount, category, name, day, payment method), pause and delete; third quick action "Gasto fijo" | ViewModel and UI tests | ⬜ |
| 6.6 | `release/1.1` (created by the developer) | Version 1.1.0 (versionCode 2), stabilization with `bugfix/` branches, publish | — | ⬜ |

## After 1.1

| Version | Item | Notes |
|---|---|---|
| 1.2 | Custom categories | Categories move from an enum to a Room table |
| 1.3 | CSV export and backup | Local file export and import |
| 1.4 | Home screen widget | Month summary (4×2) and today (2×2) |
