# Coinflow documentation

Offline-first Android expense tracker built with Jetpack Compose, Navigation 3, Hilt and Room.

## Contents

| Document | What it covers |
|---|---|
| [architecture.md](architecture.md) | MVVM + Clean Architecture, SSOT, Action vs Event vs UiState (with the Home example), ViewModel boundary, module map |
| [navigation.md](navigation.md) | Navigation 3: NavKeys, entry builders, Navigator, Hilt integration |
| [testing.md](testing.md) | TDD workflow with checkpoints, test types and conventions |
| [dependencies.md](dependencies.md) | Libraries in use, pending additions and the reason for each |
| [build-logic.md](build-logic.md) | Convention plugins: what each applies and where to use it |
| [git-workflow.md](git-workflow.md) | Branching model (main, feature, release, bugfix, hotfix), naming and merge flow |
| [release.md](release.md) | Upload key, Play App Signing and how to build and check a signed bundle |
| [design/design-system.md](design/design-system.md) | Color tokens (light/dark), typography, components, motion |
| [design/screens.md](design/screens.md) | Screen inventory and link to the design canvas |
| [adr/](adr/README.md) | Architecture Decision Records |
| [changes/](changes/README.md) | Change records, one per task |
| [roadmap.md](roadmap.md) | Phases and branches up to release 1.0, with status |

## How to use these docs

1. Before a task, read the documents related to it.
2. Create the work branch (see [git-workflow.md](git-workflow.md)) and a change record in `changes/` from `changes/TEMPLATE.md`.
3. When a decision changes the architecture, a dependency or a design token, add an ADR and update the related document in the same change.
