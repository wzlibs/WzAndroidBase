plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.testing"
}

dependencies {
    api(project(":core:common"))
    api(project(":core:billing"))
    api(project(":core:ads"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.hilt.android.testing)
    api(libs.androidx.test.core.ktx)
    api(libs.androidx.test.runner)

    testImplementation(libs.turbine)
}
