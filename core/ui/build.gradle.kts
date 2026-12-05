plugins {
    alias(libs.plugins.coinflow.android.library)
    alias(libs.plugins.coinflow.android.compose)
}

android {
    namespace = "com.revilla.labs.coinflow.core.ui"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:designsystem"))
    implementation(libs.androidx.lifecycle.runtime.compose)
}
