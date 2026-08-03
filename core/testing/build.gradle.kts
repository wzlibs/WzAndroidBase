plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.testing"
}

dependencies {
    api(project(":core:common"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)

    testImplementation(libs.turbine)
}
