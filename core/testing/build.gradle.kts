plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.testing"
}

dependencies {
    api(project(":core:common"))

    testImplementation(libs.junit)
}
