plugins {
    id("wzbase.android.library")
    id("wzbase.android.hilt")
}

android {
    namespace = "com.wavez.base.ads"
}

dependencies {
    api(project(":core:common"))
    api(libs.adflow.admob)

    testImplementation(libs.junit)
    testImplementation(project(":core:testing"))
}
