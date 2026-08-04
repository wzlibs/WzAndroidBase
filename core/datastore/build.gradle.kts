plugins {
    id("wzbase.android.library")
    id("wzbase.android.hilt")
}

android {
    namespace = "com.wavez.base.datastore"
}

dependencies {
    api(project(":core:common"))
    api(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
