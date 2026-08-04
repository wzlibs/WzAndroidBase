plugins {
    id("wz.android.library")
}

android {
    namespace = "com.wz.base.designsystem"
}

dependencies {
    implementation(libs.androidx.appcompat)
    api(libs.androidx.material)

    testImplementation(libs.junit)
}
