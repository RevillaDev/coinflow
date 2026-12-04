# Project guidelines and documentation

- Date: 2026-12-04
- Status: Done
- Branch: `main` (initial setup, before the branching rule existed)
- Modules: none (documentation only)
- Related ADRs: 0001–0008

## Goal

Define the rules for working on Coinflow and document the architecture, navigation, testing, dependencies and design system before writing code.

## Scope

- In scope: `CLAUDE.md`, `docs/` structure, initial ADRs, design system, screen inventory and Git branching model.
- Out of scope: Gradle modules, dependencies and code (next changes).

## Next steps

1. Add the missing dependencies listed in `docs/dependencies.md` to the version catalog.
2. Create `build-logic` convention plugins.
3. Create `:core:*` modules and the first feature module (`:feature:home`).
