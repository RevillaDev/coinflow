plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.recurring.impl"
}

dependencies {
    implementation(project(":feature:recurring:api"))
}
