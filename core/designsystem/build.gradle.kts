plugins {
    alias(libs.plugins.coinflow.android.library)
    alias(libs.plugins.coinflow.android.compose)
}

android {
    namespace = "com.revilla.labs.coinflow.core.designsystem"
}

dependencies {
    implementation(libs.androidx.compose.ui.text.google.fonts)
}
