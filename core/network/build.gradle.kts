plugins {
    id("wz.android.library")
    id("wz.kotlin.serialization")
    id("wz.android.hilt")
}

android {
    namespace = "com.wz.base.network"
}

dependencies {
    implementation(project(":core:common"))
    api(libs.retrofit.core)
    api(libs.retrofit.converter.kotlinx.serialization)
    api(libs.okhttp.core)
    api(libs.okhttp.logging.interceptor)
    api(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.okhttp.mockwebserver)
}
