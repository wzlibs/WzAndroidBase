plugins {
    id("wzbase.android.library")
    id("wzbase.android.hilt")
}

android {
    namespace = "com.wavez.base.billing"
}

dependencies {
    api(project(":core:common"))
    implementation(project(":core:datastore"))
    api(project(":billing-library"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
