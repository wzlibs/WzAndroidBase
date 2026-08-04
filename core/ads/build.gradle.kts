plugins {
    id("wz.android.library")
    id("wz.android.hilt")
}

android {
    namespace = "com.wz.base.ads"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:remote-config"))
    api(libs.adflow.core)
    implementation(libs.adflow.admob)
    api(libs.kotlinx.coroutines.android)
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.mockito.kotlin)
}
