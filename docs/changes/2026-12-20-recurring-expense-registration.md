# Recurring expense registration

- Date: 2026-12-20
- Status: Done
- Branch: `feature/recurring-expense-registration`
- Modules: `:core:domain`, `:app`
- Related ADRs: 0012

## Goal

Due charges become expenses by themselves when the app starts (roadmap 6.2, ADR 0012).

## Rules

For each recurring expense that is not paused, from the month after `lastRegisteredMonth` (or from `startMonth` if it never ran) up to the current month:

- the charge date is `chargeDateIn(month)`, its day or the month's last day;
- a charge on or before today becomes an expense: the recurring amount, category and payment method, the name as the note, and `recurringExpenseId`;
- `lastRegisteredMonth` is saved after each charge, so a second run, or a run after a crash, does not add it twice;
- a charge after today waits for a later run.

## Tests first (red)

`RegisterDueRecurringExpensesUseCase` is a stub that does nothing. `RegisterDueRecurringExpensesUseCaseTest` runs with `TestCalendar` (today is 5 December 2026), 10 tests:

| Test | Expected | Red |
|---|---|---|
| a charge due this month becomes an expense with the recurring values | 1 December, every value and the link | fails |
| a charge later this month is not registered yet | nothing on day 10 | passes (guard) |
| a charge due today is registered | 5 December | fails |
| every missed month is registered on its own date | 3 Oct, 3 Nov, 3 Dec | fails |
| a month without the day is charged on its last day | 30 November | fails |
| the last registered month is saved on the recurring expense | December | fails |
| months already registered are not registered again | only 3 Dec, after two runs | fails |
| a paused recurring expense registers nothing | — | passes (guard) |
| a recurring expense that starts next month registers nothing | — | passes (guard) |
| each recurring expense registers its own charges | Alquiler → 1, Gimnasio → 2 | fails |

Suggested commit: `test(domain): add failing tests for registering due recurring expenses`

Red result: 10 tests, 7 failures, as expected.

## Implementation (green)

- `RegisterDueRecurringExpensesUseCase` reads the recurring expenses once (`first()`) and skips the paused ones. For each one it walks the months as the rules say, adds each due charge and saves `lastRegisteredMonth` right after it.
- `MainActivity` runs the use case in `repeatOnLifecycle(STARTED)`. It runs when the app opens and every time it comes back to the foreground, so a charge that falls due while the app stays in the background is registered on return. Repeated runs add nothing new.
- Home, Transactions, Statistics and Budgets observe Room, so the new expenses appear by themselves after the use case runs.
- There is no automated test for the activity trigger. Check it on the emulator:
  1. Build this branch: `MainActivity` gained an `@Inject` and a `launch`, so the app must compile.
  2. Insert a recurring expense whose day has passed.
  3. Reopen the app and confirm the expense appears.

  Until 6.5 there is no screen to create recurring expenses. The emulator check can wait for the form, and the JVM tests cover the rules.

Suggested commit: `feat(domain): register due recurring expenses when the app starts`
