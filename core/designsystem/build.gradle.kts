plugins {
    id("wzbase.android.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.wavez.base.designsystem"
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":core:common"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
