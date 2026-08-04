plugins {
    id("wz.android.library")
    id("wz.android.room")
    id("wz.android.hilt")
}

android {
    namespace = "com.wz.base.database"
}

dependencies {
    implementation(project(":core:common"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.androidx.room.testing)
}
