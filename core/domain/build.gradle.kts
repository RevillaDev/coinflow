plugins {
    alias(libs.plugins.coinflow.jvm.library)
}

dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)
    api(libs.javax.inject)
    testImplementation(project(":core:testing"))
}
