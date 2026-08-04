plugins {
    id("wzbase.android.library")
    id("wzbase.android.hilt")
}

android {
    namespace = "com.wavez.base.remoteconfig"
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
