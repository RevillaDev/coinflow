# 0012. Release 1.1: settings and recurring expenses

- Status: Accepted
- Date: 2026-12-11

## Context

Version 1.0 is integrated into `main`; publishing waits for Play Console access. The "After 1.0" list held four items: recurring expenses, custom categories, CSV export and backup, and a home screen widget. Shipping them together would delay the next release, and the canvas already has screens for recurring expenses and a settings hub.

## Decision

1. **Version**: the next release is **1.1.0**. It only adds features and keeps the data through a Room migration, so it is a minor version. A 2.0 would only follow a change that breaks compatibility.
2. **Scope of 1.1**:
   - a Settings screen, opened from a gear button in the Home header;
   - recurring expenses: a list with the month's total and the upcoming charges, a form to create and edit them, pause and delete;
   - the third quick action, "Gasto fijo", in the liquid menu.
3. **Frequency**: monthly only, on a day from 1 to 31. In a month without that day (31 in a 30-day month, 29 to 31 in February), the charge falls on the month's last day.
4. **Registering**: due charges become normal expenses by themselves. Each time the app starts, a use case creates every charge due up to today that has not been registered yet, dated on its real day. A paused recurring expense creates nothing, and resuming it does not create the months it was paused.
5. **Later releases**: custom categories (1.2), CSV export and backup (1.3) and the widget (1.4), each decided in its own ADR.

## Consequences

- `:core:database` gains a `recurring_expenses` table and a column on `expenses` that links a generated expense to its recurring expense. That needs the first Room migration (version 1 to 2) and a migration test.
- The app must register due charges before Home reads the month, so the month's totals already include them.
- Registering only when the app starts means a charge appears the next time the user opens the app, not at midnight. The widget in 1.4 can add background work (WorkManager) if it needs it.
- The canvas "Nuevo gasto fijo" artboards drop the weekly and yearly options.

## Alternatives considered

- Weekly, yearly or every-N-days frequencies: more rules and screens with no current need.
- Ask before registering each charge: one more step every month for payments that do not change.
- Reminder notifications only: the user would still type every charge by hand.
- Everything from the "After 1.0" list in 1.1: one long release instead of small ones.
