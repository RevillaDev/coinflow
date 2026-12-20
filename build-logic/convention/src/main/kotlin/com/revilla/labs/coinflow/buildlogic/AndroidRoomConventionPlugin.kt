package com.revilla.labs.coinflow.buildlogic

import androidx.room.gradle.RoomExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidRoomConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            whenAndroidPluginApplied {
                pluginManager.apply(libs.pluginId("ksp"))
                pluginManager.apply(libs.pluginId("room"))

                extensions.configure<RoomExtension> {
                    schemaDirectory("$projectDir/schemas")
                }

                pluginManager.withPlugin(libs.pluginId("android-library")) {
                    extensions.configure<LibraryExtension> {
                        sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")
                    }
                }

                dependencies {
                    add("implementation", libs.library("androidx-room-runtime"))
                    add("implementation", libs.library("androidx-room-ktx"))
                    add("ksp", libs.library("androidx-room-compiler"))
                    add("androidTestImplementation", libs.library("androidx-room-testing"))
                }
            }
        }
    }
}
