plugins {
    `kotlin-dsl`
}

group = "com.wavez.base.buildlogic"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    compileOnly("com.android.tools.build:gradle:9.2.1")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.10")
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "wzbase.android.library"
            implementationClass = "WzBaseAndroidLibraryConventionPlugin"
        }
    }
}
