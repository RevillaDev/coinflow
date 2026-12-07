plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.home.impl"
}

dependencies {
    implementation(project(":feature:home:api"))
}
