# Build logic convention plugins

- Date: 2026-12-04
- Status: In progress
- Branch: `feature/build-logic`
- Modules: `build-logic` (included build), `:app`
- Related ADRs: 0002

## Goal

Share Gradle configuration through convention plugins so every module applies only what it needs with one line, and `:app` stops duplicating Android and Compose setup.

## Scope

- In scope: `build-logic/convention` with the plugins `coinflow.android.application`, `coinflow.android.library`, `coinflow.android.compose`, `coinflow.hilt`, `coinflow.android.room`, `coinflow.jvm.library`, `coinflow.feature.api`, `coinflow.android.feature`; version catalog entries for the Gradle plugin artifacts and the convention plugin ids; `:app` migrated to the convention plugins; `docs/build-logic.md`.
- Out of scope: creating `:core:*` and `:feature:*` modules (next change), applying Hilt to `:app` (needs `CoinflowApplication`).

## Tests first (red)

Not applicable: build configuration only, no runtime behaviour. Verification: Gradle sync, `./gradlew :app:assembleDebug` and `./gradlew test` succeed with the migrated `:app`.

## Implementation (green)

- Included `build-logic` from `settings.gradle.kts` (`pluginManagement { includeBuild("build-logic") }`).
- Shared SDK and Java levels in `CoinflowBuildConfig`.
- `:app` uses `coinflow.android.application` + `coinflow.android.compose`; only app-specific settings remain in its build file.

Suggested commit: `build: add build-logic convention plugins and migrate app`

## Docs updated

- [x] build-logic guide, dependencies, CLAUDE.md modules section
