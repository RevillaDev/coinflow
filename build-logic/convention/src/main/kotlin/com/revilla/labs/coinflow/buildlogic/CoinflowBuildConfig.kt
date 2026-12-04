package com.revilla.labs.coinflow.buildlogic

import org.gradle.api.JavaVersion

internal object CoinflowBuildConfig {
    const val COMPILE_SDK = 37
    const val TARGET_SDK = 37
    const val MIN_SDK = 26
    const val TEST_INSTRUMENTATION_RUNNER = "androidx.test.runner.AndroidJUnitRunner"
    val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_11
}
