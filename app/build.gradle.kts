plugins {
    alias(libs.plugins.coinflow.android.application)
    alias(libs.plugins.coinflow.android.compose)
    alias(libs.plugins.coinflow.hilt)
}

android {
    namespace = "com.revilla.labs.coinflow"

    defaultConfig {
        applicationId = "com.revilla.labs.coinflow"
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":feature:home:api"))
    implementation(project(":feature:home:impl"))
    implementation(project(":feature:expense:api"))
    implementation(project(":feature:expense:impl"))
    implementation(project(":feature:transactions:api"))
    implementation(project(":feature:transactions:impl"))
    implementation(project(":feature:statistics:api"))
    implementation(project(":feature:statistics:impl"))
    implementation(project(":feature:budgets:api"))
    implementation(project(":feature:budgets:impl"))
    implementation(project(":feature:settings:api"))
    implementation(project(":feature:settings:impl"))
    implementation(project(":feature:recurring:api"))
    implementation(project(":feature:recurring:impl"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.ui)
}
