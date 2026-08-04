plugins {
    id("wzbase.android.library.compose")
}

android {
    namespace = "com.wavez.base.designsystem"
}

dependencies {
    api(project(":core:common"))
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(project(":core:testing"))
}
