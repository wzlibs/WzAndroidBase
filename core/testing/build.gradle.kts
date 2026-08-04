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

    testImplementation(libs.turbine)
}
