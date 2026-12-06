plugins {
    alias(libs.plugins.coinflow.jvm.library)
}

dependencies {
    api(project(":core:model"))
    api(project(":core:domain"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
