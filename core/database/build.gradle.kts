plugins {
    alias(libs.plugins.coinflow.android.library)
    alias(libs.plugins.coinflow.android.room)
    alias(libs.plugins.coinflow.hilt)
}

android {
    namespace = "com.revilla.labs.coinflow.core.database"
}

dependencies {
    api(project(":core:model"))
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
