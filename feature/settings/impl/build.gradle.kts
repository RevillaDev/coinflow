plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.settings.impl"
}

dependencies {
    implementation(project(":feature:settings:api"))
    implementation(project(":feature:recurring:api"))
}
