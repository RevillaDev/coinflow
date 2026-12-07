plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.expense.impl"
}

dependencies {
    implementation(project(":feature:expense:api"))
}
