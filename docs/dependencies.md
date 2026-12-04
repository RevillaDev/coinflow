# Dependencies

All versions are declared only in `gradle/libs.versions.toml`. Do not add a library that is not listed here without the developer's approval; when one is approved, add it here with its purpose.

## Already in the project

| Library | Purpose |
|---|---|
| Compose BOM, Material 3, UI, tooling | UI toolkit and previews |
| `activity-compose` | `setContent` in `MainActivity` |
| `lifecycle-runtime-ktx` 2.11.0 | Lifecycle base |
| `core-ktx` | Android KTX |
| JUnit 4, AndroidX JUnit, Espresso, Compose UI test | Tests |

## Required by the architecture (to add)

| Library / plugin | Artifact | Purpose |
|---|---|---|
| Navigation 3 | `androidx.navigation3:navigation3-runtime`, `navigation3-ui` (stable 1.2.0) | `NavKey`, `NavDisplay`, `EntryProviderScope` |
| ViewModel ↔ Navigation 3 | `androidx.lifecycle:lifecycle-viewmodel-navigation3` (same version as lifecycle, 2.11.0) | `rememberViewModelStoreNavEntryDecorator` |
| ViewModel / LiveData | `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `lifecycle-runtime-compose` | ViewModel, `LiveData`, `asLiveData()`, lifecycle-aware collection |
| LiveData in Compose | `androidx.compose.runtime:runtime-livedata` (from the Compose BOM) | `observeAsState()` |
| Hilt | `com.google.dagger:hilt-android`, `hilt-compiler` (KSP), Gradle plugin `com.google.dagger.hilt.android` — Dagger **2.59 or newer** (first version with AGP 9 support) | Dependency injection |
| Hilt ↔ Compose / Navigation 3 | `androidx.hilt:hilt-lifecycle-viewmodel-compose` | `hiltViewModel()` inside Navigation 3 entries, assisted injection with `creationCallback` |
| Room | `androidx.room:room-runtime`, `room-ktx`, `room-compiler` (KSP), Room Gradle plugin `androidx.room` (2.8.x stable) | Local database (SSOT); schema export to `schemas/` |
| KSP | `com.google.devtools.ksp` (version matching the project's Kotlin version) | Annotation processing for Hilt and Room |
| Kotlin Serialization | plugin `org.jetbrains.kotlin.plugin.serialization`, `kotlinx-serialization-core` | `@Serializable` NavKeys |
| Coroutines | `kotlinx-coroutines-android` | Flows, Channels for events |

## Testing (to add)

| Library | Purpose |
|---|---|
| `kotlinx-coroutines-test` | `runTest`, `MainDispatcherRule` |
| `androidx.arch.core:core-testing` | `InstantTaskExecutorRule` for `LiveData` |
| `androidx.room:room-testing` | Migration tests |
| `com.google.dagger:hilt-android-testing` | Hilt in instrumented tests |
| `androidx.test:runner`, `androidx.test:rules` | Instrumented test runner and rules |

## Notes

- **Room 2.8.x vs Room 3.0:** Room 3 (`androidx.room3`) is a new major version focused on Kotlin Multiplatform and drops the SupportSQLite APIs. This project uses Room 2.8.x for now because it fully supports `LiveData`/`Flow` on Android without migration work. Revisit in an ADR if needed.
- **AGP 9:** Kotlin support is built in, so modules do not apply `org.jetbrains.kotlin.android`. The Hilt Gradle plugin requires Dagger 2.59+.
- Versions above were current at the time of writing (December 2026); check the AndroidX release notes before adding them.
