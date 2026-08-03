plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.ads"
}

dependencies {
    api(project(":core:common"))
    api(libs.adflow.admob)

    testImplementation(libs.junit)
}
