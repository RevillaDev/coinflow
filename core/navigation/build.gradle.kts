plugins {
    alias(libs.plugins.coinflow.android.library)
}

android {
    namespace = "com.revilla.labs.coinflow.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
}
