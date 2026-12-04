# Core model

- Date: 2026-12-04
- Status: Done
- Branch: `feature/core-model`
- Modules: `:core:model`
- Related ADRs: 0001, 0011

## Goal

Pure Kotlin domain models shared by every layer: money in minor units, fixed categories, payment methods, expenses, budgets and the budget status rule.

## Scope

- In scope: `Money` (minor units of PEN; `plus`, `minus`, ordering, `sum`), `Category` (6 fixed categories with persisted ids), `PaymentMethod` (cash, card, mobile wallet for Yape/Plin), `Expense` (amount must be positive), `Budget` with `BudgetScope` (overall or per category), `BudgetStatus` rule.
- Out of scope: formatting amounts (`:core:ui`), parsing user input (`feature/add-expense`), persistence (`:core:database`).

## Tests first (red)

- [x] `MoneyTest` — addition, subtraction to negative, ordering, sum, empty sum
- [x] `BudgetStatusTest` — < 85 % on track, exactly 85 % and exactly 100 % near limit, > 100 % over budget, zero limit with and without spending
- [x] `CategoryTest` / `PaymentMethodTest` — persisted ids are stable, lookup by id, unknown id
- [x] `ExpenseTest` — positive amount accepted, zero and negative rejected

Production code has minimal stubs so the tests compile and fail on assertions. Some tests pass with the stubs because the stub happens to return the expected value (`sum of no amounts is zero`, `on track` cases, `unknown id`, `positive amount`).

Suggested commit: `test(core-model): add failing tests for domain models`

## Implementation (green)

- `Money`: value class over `Long` minor units with `plus`, `minus`, natural ordering and `Iterable<Money>.sum()`.
- `BudgetStatus.of`: integer percentage comparison (`spent × 100 ≥ limit × 85`), zero spending is always on track.
- `Category` / `PaymentMethod`: persisted ids and `fromId` lookup.
- `Expense`: `init` rejects non-positive amounts.
- `.gitignore` with `/build` for `:core:model` and `build-logic/convention` (rule added to `CLAUDE.md` and `docs/build-logic.md`).

Suggested commit: `feat(core-model): add money, categories, payment methods, expenses and budgets`

## Docs updated

- [x] architecture (domain conventions: persisted ids, budget status rule)
