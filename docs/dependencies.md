# Dependencies

All versions are declared only in `gradle/libs.versions.toml`. Declaring an entry in the catalog does not add it to any module: each module applies only what it needs (through `build-logic` convention plugins). Do not add a library that is not listed here without the developer's approval; when one is approved, add it here with its purpose.

## Toolchain

| Item | Version | Notes |
|---|---|---|
| AGP | 9.5.3 | Built-in Kotlin: modules do not apply `org.jetbrains.kotlin.android` |
| Kotlin | 2.2.10 | Compose, serialization and JVM plugins share this version |
| KSP | 2.3.12 | KSP 2.3.x is independent of the Kotlin version and supports Kotlin 2.2+. 2.3.13 skipped: it has a reported regression with concurrent KSP executions |
| Gradle | 9.6.0 | Wrapper |

## Plugins (catalog `[plugins]`, root `apply false`)

| Alias | Id | Applied by |
|---|---|---|
| `android-application` | `com.android.application` | `:app` |
| `android-library` | `com.android.library` | Android modules |
| `kotlin-jvm` | `org.jetbrains.kotlin.jvm` | `:core:model`, `:core:domain` |
| `kotlin-compose` | `org.jetbrains.kotlin.plugin.compose` | Modules with Compose |
| `kotlin-serialization` | `org.jetbrains.kotlin.plugin.serialization` | `:feature:*:api` (NavKeys), `:app` |
| `ksp` | `com.google.devtools.ksp` | Modules using Hilt or Room |
| `hilt` | `com.google.dagger.hilt.android` | `:app`, `:core:data`, `:core:database`, `:feature:*:impl` |
| `room` | `androidx.room` | `:core:database` |

## Libraries

| Area | Catalog aliases | Version | Purpose |
|---|---|---|---|
| Compose | `androidx-compose-bom` + `ui`, `ui-graphics`, `ui-tooling(-preview)`, `material3` | BOM 2026.02.01 | UI toolkit and previews |
| Compose ↔ LiveData | `androidx-compose-runtime-livedata` | BOM | `observeAsState()` |
| Activity | `androidx-activity-compose` | 1.13.0 | `setContent` in `MainActivity` |
| Core | `androidx-core-ktx` | 1.19.1 | Android KTX |
| Lifecycle | `androidx-lifecycle-runtime-ktx`, `-runtime-compose`, `-viewmodel-ktx`, `-livedata-ktx` | 2.11.0 | ViewModel, LiveData, `asLiveData()`, lifecycle-aware collection |
| ViewModel ↔ Navigation 3 | `androidx-lifecycle-viewmodel-navigation3` | 2.11.0 | `rememberViewModelStoreNavEntryDecorator()` |
| Navigation 3 | `androidx-navigation3-runtime`, `androidx-navigation3-ui` | 1.2.0 | `NavKey`, `NavDisplay`, `EntryProviderScope` |
| Hilt | `hilt-android`, `hilt-compiler` (KSP) | Dagger 2.60.1 | Dependency injection (2.59+ required for AGP 9) |
| Hilt ↔ Compose | `androidx-hilt-lifecycle-viewmodel-compose` | 1.4.0 | `hiltViewModel()` inside Navigation 3 entries |
| Room | `androidx-room-runtime`, `androidx-room-ktx`, `androidx-room-compiler` (KSP) | 2.8.4 | Local database |
| Serialization | `kotlinx-serialization-core` | 1.9.0 | `@Serializable` NavKeys (1.10 requires Kotlin 2.3) |
| Coroutines | `kotlinx-coroutines-core`, `kotlinx-coroutines-android` | 1.11.0 | Flows, Channels for events |

## Testing libraries

| Catalog alias | Version | Purpose |
|---|---|---|
| `junit` | 4.13.2 | JVM unit tests |
| `kotlinx-coroutines-test` | 1.11.0 | `runTest`, `MainDispatcherRule` |
| `androidx-arch-core-testing` | 2.2.0 | `InstantTaskExecutorRule` for `LiveData` |
| `androidx-room-testing` | 2.8.4 | Migration tests |
| `hilt-android-testing` | 2.60.1 | Hilt in instrumented tests |
| `androidx-test-runner`, `androidx-test-rules` | 1.7.0 | Instrumented test runner and rules |
| `androidx-junit`, `androidx-espresso-core` | 1.3.0 / 3.7.0 | AndroidX JUnit and Espresso |
| `androidx-compose-ui-test-junit4`, `-ui-test-manifest` | BOM | Compose UI tests |

## Approved, added when first used

| Library | Catalog alias | Added in | Purpose |
|---|---|---|---|
| `androidx.compose.ui:ui-text-google-fonts` | `androidx-compose-ui-text-google-fonts` (BOM) | `feature/core-designsystem` | Downloadable Space Grotesk and Inter (ADR-0011) |
| `javax.inject:javax.inject:1` | `javax-inject` | `feature/core-data` | `@Inject` in pure Kotlin `:core:domain` (ADR-0011) |

## Notes

- **Room 2.8.x vs Room 3.0:** Room 3 (`androidx.room3`) is a new major version focused on Kotlin Multiplatform and drops the SupportSQLite APIs. This project uses Room 2.8.x because it fully supports `LiveData`/`Flow` on Android without migration work. Revisit in an ADR if needed.
- **Build logic:** `android-gradlePlugin`, `kotlin-gradlePlugin` and `room-gradlePlugin` are `compileOnly` dependencies of `build-logic/convention`; the `coinflow-*` plugin aliases point to the convention plugins (see `build-logic.md`).
- Versions were current on 2026-12-04; check the release notes before upgrading.
