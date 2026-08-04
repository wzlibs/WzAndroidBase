plugins {
    id("wzbase.android.library")
    id("wzbase.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.wavez.base.network"
}

dependencies {
    api(project(":core:common"))

    api(libs.retrofit.core)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    api(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    api(libs.kotlinx.serialization.json)
    api(libs.androidx.lifecycle.process)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
}
