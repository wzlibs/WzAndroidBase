plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.ui"
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    api(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    api(libs.androidx.appcompat)
    api(libs.androidx.activity.ktx)
    api(libs.androidx.fragment.ktx)
    api(libs.androidx.lifecycle.runtime.ktx)
    api(libs.androidx.recyclerview)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(project(":core:testing"))
}
