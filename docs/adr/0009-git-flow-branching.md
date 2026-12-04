# 0009. Branching model: main, feature, release, bugfix, hotfix

- Status: Accepted
- Date: 2026-12-04

## Context

Changes must be reviewed and committed by the developer, and fixing a release must not block or mix with ongoing feature work. A separate `develop` branch adds overhead the project does not need.

## Decision

- `main` is the integration branch; there is no `develop` branch.
- `feature/<short-name>` branches start from `main` and are merged back into `main`.
- `release/x.x` branches start from `main` to prepare and publish a version.
- `bugfix/<short-name>` (bugs while stabilizing) and `hotfix/<short-name>` (urgent fixes after publishing) start from a `release/x.x` branch and are merged into it; release fixes are merged back into `main`.
- The AI assistant may create and switch to `feature/`, `bugfix/` and `hotfix/` branches, but never creates releases, commits, merges, rebases or pushes.

## Consequences

- Each change record maps to exactly one branch.
- The history shows the TDD commit pairs per branch.
- Release fixes must be merged back into `main` to avoid regressions in the next release.

## Alternatives considered

- Classic Git Flow with `develop` — extra integration branch not needed for this project.
- Trunk-based development — needs feature flags and CI discipline not yet in place.
