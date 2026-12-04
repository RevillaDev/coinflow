package com.revilla.labs.coinflow.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension

internal fun ApplicationExtension.configureAndroidApplication() {
    compileSdk = CoinflowBuildConfig.COMPILE_SDK
    defaultConfig {
        minSdk = CoinflowBuildConfig.MIN_SDK
        targetSdk = CoinflowBuildConfig.TARGET_SDK
        testInstrumentationRunner = CoinflowBuildConfig.TEST_INSTRUMENTATION_RUNNER
    }
    compileOptions {
        sourceCompatibility = CoinflowBuildConfig.JAVA_VERSION
        targetCompatibility = CoinflowBuildConfig.JAVA_VERSION
    }
}

internal fun LibraryExtension.configureAndroidLibrary() {
    compileSdk = CoinflowBuildConfig.COMPILE_SDK
    defaultConfig {
        minSdk = CoinflowBuildConfig.MIN_SDK
        testInstrumentationRunner = CoinflowBuildConfig.TEST_INSTRUMENTATION_RUNNER
    }
    compileOptions {
        sourceCompatibility = CoinflowBuildConfig.JAVA_VERSION
        targetCompatibility = CoinflowBuildConfig.JAVA_VERSION
    }
    testOptions {
        targetSdk = CoinflowBuildConfig.TARGET_SDK
    }
    lint {
        targetSdk = CoinflowBuildConfig.TARGET_SDK
    }
}
