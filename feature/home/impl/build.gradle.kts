plugins {
    alias(libs.plugins.coinflow.android.feature)
}

android {
    namespace = "com.revilla.labs.coinflow.feature.home.impl"
}

dependencies {
    implementation(project(":feature:home:api"))
    implementation(project(":feature:expense:api"))
    implementation(project(":feature:statistics:api"))
    implementation(project(":feature:transactions:api"))
    implementation(project(":feature:settings:api"))
}
