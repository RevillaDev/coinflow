plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.transactions.impl"
}

dependencies {
    implementation(project(":feature:transactions:api"))
    implementation(project(":feature:expense:api"))
}
