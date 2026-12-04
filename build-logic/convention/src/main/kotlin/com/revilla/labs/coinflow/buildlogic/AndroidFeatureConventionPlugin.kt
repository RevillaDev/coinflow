package com.revilla.labs.coinflow.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("coinflow-android-library"))
            pluginManager.apply(libs.pluginId("coinflow-android-compose"))
            pluginManager.apply(libs.pluginId("coinflow-hilt"))

            dependencies {
                add("implementation", project(":core:model"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:ui"))
                add("implementation", project(":core:navigation"))

                add("implementation", libs.library("androidx-navigation3-runtime"))
                add("implementation", libs.library("androidx-lifecycle-viewmodel-ktx"))
                add("implementation", libs.library("androidx-lifecycle-livedata-ktx"))
                add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
                add("implementation", libs.library("androidx-compose-runtime-livedata"))
                add("implementation", libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
                add("implementation", libs.library("kotlinx-coroutines-android"))

                add("testImplementation", project(":core:testing"))
                add("testImplementation", libs.library("androidx-arch-core-testing"))
            }
        }
    }
}
