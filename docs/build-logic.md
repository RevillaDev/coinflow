# Build logic

Shared Gradle configuration lives in the included build `build-logic/` as convention plugins. A module applies one or two plugins and only declares what is specific to it (namespace, its own project dependencies). Versions always come from `gradle/libs.versions.toml`.

## Plugins

| Plugin id | Applies | Adds | Use in |
|---|---|---|---|
| `coinflow.android.application` | `com.android.application`, SDK and Java levels | JUnit, AndroidX JUnit, test runner, Espresso | `:app` |
| `coinflow.android.library` | `com.android.library`, SDK and Java levels | JUnit, coroutines-test, AndroidX JUnit, test runner | Every Android library module |
| `coinflow.android.compose` | Compose compiler, `buildFeatures.compose` | Compose BOM, UI, graphics, tooling preview, Material 3, UI test libraries, Espresso 3.7.0 (Compose UI tests pull an older Espresso transitively that fails on recent Android versions) | `:app`, `:core:designsystem`, `:core:ui` (included in `coinflow.android.feature`) |
| `coinflow.hilt` | KSP, Hilt Gradle plugin | `hilt-android`, `hilt-compiler`, `hilt-android-testing` | `:app`, `:core:data`, `:core:database` (included in `coinflow.android.feature`) |
| `coinflow.android.room` | KSP, Room Gradle plugin, schema export to `schemas/`, `schemas/` added to the `androidTest` assets for migration tests | Room runtime, ktx, compiler, testing | `:core:database` |
| `coinflow.jvm.library` | `org.jetbrains.kotlin.jvm`, Java 11 | Coroutines core, JUnit, coroutines-test | `:core:model`, `:core:domain` |
| `coinflow.feature.api` | `coinflow.android.library`, Kotlin serialization | `api` Navigation 3 runtime and serialization core | `:feature:*:api` |
| `coinflow.android.feature` | `coinflow.android.library`, `coinflow.android.compose`, `coinflow.hilt` | `:core:model`, `:core:domain`, `:core:designsystem`, `:core:ui`, `:core:navigation`, Navigation 3 runtime, ViewModel, LiveData, Compose LiveData, lifecycle Compose, `hiltViewModel`, coroutines; tests: `:core:testing`, arch core-testing | `:feature:*:impl` |

Shared values (`compileSdk`/`targetSdk` 37, `minSdk` 26, Java 11, test runner) are in `CoinflowBuildConfig`.

## Examples

```kotlin
// feature/budgets/impl/build.gradle.kts
plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.budgets"
}

dependencies {
    implementation(project(":feature:budgets:api"))
}
```

```kotlin
// core/database/build.gradle.kts
plugins {
    alias(libs.plugins.coinflow.android.library)
    alias(libs.plugins.coinflow.hilt)
    alias(libs.plugins.coinflow.android.room)
}

android {
    namespace = "com.revilla.labs.coinflow.core.database"
}

dependencies {
    implementation(project(":core:model"))
}
```

```kotlin
// core/model/build.gradle.kts
plugins {
    alias(libs.plugins.coinflow.jvm.library)
}
```

## Rules

- Every module has its own `.gitignore` with `/build` so generated outputs are never committed.
- Do not repeat in a module what a convention plugin already configures (SDK levels, Java version, Compose setup, Hilt/Room/KSP setup, common test libraries).
- A new cross-cutting setting goes into a convention plugin, not into individual modules.
- Convention plugins read versions and plugin ids from the version catalog (`libs.library(...)`, `libs.pluginId(...)`); no hard-coded coordinates.
- `coinflow.android.feature` depends on the `:core:*` modules; it can only be applied once those modules exist.
