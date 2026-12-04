# Add dependencies to the version catalog

- Date: 2026-12-04
- Status: In progress
- Branch: `feature/add-dependencies`
- Modules: none (root build configuration only)
- Related ADRs: 0003, 0004, 0005, 0006

## Goal

Declare every library and Gradle plugin the architecture needs in `gradle/libs.versions.toml`, and register the plugins in the root `build.gradle.kts` with `apply false`, so modules can apply only what they need in the next change.

## Scope

- In scope: version catalog entries (versions, libraries, plugins) and root plugin declarations with `apply false`; `docs/dependencies.md` updated with the chosen versions.
- Out of scope: applying plugins or adding dependencies to any module, `build-logic` convention plugins, new modules (next change: `feature/build-logic`).

## Tests first (red)

Not applicable: this change adds build configuration only and has no behaviour to test. Verification is a successful Gradle sync and `./gradlew help` in Android Studio.

## Implementation (green)

- Added versions: Navigation 3, lifecycle (shared), androidx Hilt, Dagger/Hilt, Room, KSP, kotlinx-serialization, kotlinx-coroutines, arch core-testing, androidx test runner/rules.
- Added libraries for app/feature code and tests.
- Added plugins: android-library, kotlin-jvm, kotlin-serialization, ksp, hilt, room; registered in the root build file with `apply false`.

Suggested commit: `build: add architecture dependencies to version catalog`

## Docs updated

- [x] dependencies
