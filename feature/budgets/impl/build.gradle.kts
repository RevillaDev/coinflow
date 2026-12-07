plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.budgets.impl"
}

dependencies {
    implementation(project(":feature:budgets:api"))
}
