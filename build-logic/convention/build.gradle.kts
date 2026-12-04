import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.revilla.labs.coinflow.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.coinflow.android.application.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.coinflow.android.library.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.coinflow.android.compose.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.AndroidComposeConventionPlugin"
        }
        register("hilt") {
            id = libs.plugins.coinflow.hilt.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.HiltConventionPlugin"
        }
        register("androidRoom") {
            id = libs.plugins.coinflow.android.room.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.AndroidRoomConventionPlugin"
        }
        register("jvmLibrary") {
            id = libs.plugins.coinflow.jvm.library.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.JvmLibraryConventionPlugin"
        }
        register("featureApi") {
            id = libs.plugins.coinflow.feature.api.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.FeatureApiConventionPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.coinflow.android.feature.get().pluginId
            implementationClass = "com.revilla.labs.coinflow.buildlogic.AndroidFeatureConventionPlugin"
        }
    }
}
