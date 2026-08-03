plugins {
    id("wzbase.android.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.wavez.base.ads.compose"
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":ads"))
    api(project(":core:designsystem"))
    api(libs.adflow.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
}
