plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.statistics.impl"
}

dependencies {
    implementation(project(":feature:statistics:api"))
}
