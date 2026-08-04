plugins {
    id("wz.android.library")
    id("wz.android.hilt")
}

android {
    namespace = "com.wz.base.update"
}

dependencies {
    implementation(project(":core:common"))
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
