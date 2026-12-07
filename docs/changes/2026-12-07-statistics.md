# Statistics

- Date: 2026-12-07
- Status: In progress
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

- Pending.

## Cycle 2 — ViewModel

- Pending.

## Cycle 3 — Screen

- Pending.

## Docs updated

- [x] roadmap
