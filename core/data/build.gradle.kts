plugins {
    alias(libs.plugins.coinflow.android.library)
    alias(libs.plugins.coinflow.hilt)
}

android {
    namespace = "com.revilla.labs.coinflow.core.data"
}

dependencies {
    api(project(":core:domain"))
    implementation(project(":core:database"))
    testImplementation(project(":core:testing"))
}
