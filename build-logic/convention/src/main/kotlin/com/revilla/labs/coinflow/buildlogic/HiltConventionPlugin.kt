package com.revilla.labs.coinflow.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class HiltConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            whenAndroidPluginApplied {
                pluginManager.apply(libs.pluginId("ksp"))
                pluginManager.apply(libs.pluginId("hilt"))

                dependencies {
                    add("implementation", libs.library("hilt-android"))
                    add("ksp", libs.library("hilt-compiler"))
                    add("androidTestImplementation", libs.library("hilt-android-testing"))
                    add("kspAndroidTest", libs.library("hilt-compiler"))
                }
            }
        }
    }
}
