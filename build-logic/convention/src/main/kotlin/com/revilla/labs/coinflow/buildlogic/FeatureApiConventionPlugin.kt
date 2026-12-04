package com.revilla.labs.coinflow.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class FeatureApiConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("coinflow-android-library"))
            pluginManager.apply(libs.pluginId("kotlin-serialization"))

            dependencies {
                add("api", libs.library("androidx-navigation3-runtime"))
                add("api", libs.library("kotlinx-serialization-core"))
            }
        }
    }
}
