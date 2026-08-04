plugins {
    id("wzbase.android.library")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.wavez.base.ads"
}

dependencies {
    api(project(":core:common"))
    api(libs.adflow.admob)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(project(":core:testing"))
}
