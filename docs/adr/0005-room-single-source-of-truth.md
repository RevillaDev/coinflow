# 0005. Room as the source of persisted data

- Status: Accepted
- Date: 2026-12-04

## Context

The app is fully local. Several screens show the same data (home summary, transactions, statistics, budgets) and must stay consistent after every change.

## Decision

The Room database is the only source of persisted data (UI state follows [ADR-0010](0010-ssot-root-composable-navigation.md)). DAOs expose `Flow`; repositories map entities to domain models and expose those flows; ViewModels turn them into `LiveData` state. Writes always go to the database. Room 2.8.x (`androidx.room`) with KSP and the Room Gradle plugin exporting schemas to `core/database/schemas`.

## Consequences

- Every screen updates automatically after an insert, update or delete.
- No in-memory caches to invalidate.
- Schema changes require migrations and migration tests (`room-testing`).

## Alternatives considered

- Room 3.0 (`androidx.room3`) — KMP-focused major version without SupportSQLite; not needed for an Android-only app today.
- DataStore — not suited for relational data.
