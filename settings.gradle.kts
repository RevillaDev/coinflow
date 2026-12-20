pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Coinflow"
include(":app")
include(":core:model")
include(":core:navigation")
include(":core:designsystem")
include(":core:ui")
include(":core:testing")
include(":core:database")
include(":core:domain")
include(":core:data")
include(":feature:home:api")
include(":feature:home:impl")
include(":feature:expense:api")
include(":feature:expense:impl")
include(":feature:transactions:api")
include(":feature:transactions:impl")
include(":feature:statistics:api")
include(":feature:statistics:impl")
include(":feature:budgets:api")
include(":feature:budgets:impl")
include(":feature:settings:api")
include(":feature:settings:impl")
include(":feature:recurring:api")
include(":feature:recurring:impl")
