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
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
