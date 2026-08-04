plugins {
    id("wz.android.library")
    id("wz.android.hilt")
}

android {
    namespace = "com.wz.base.ads"
    defaultConfig {
        manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
    }
}

dependencies {
    implementation(project(":core:common"))
    api(libs.adflow.core)
    implementation(libs.adflow.admob)
    api(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
