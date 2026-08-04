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
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.20")
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "wzbase.android.library"
            implementationClass = "WzBaseAndroidLibraryConventionPlugin"
        }
        register("androidHilt") {
            id = "wzbase.android.hilt"
            implementationClass = "WzBaseAndroidHiltConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "wzbase.android.library.compose"
            implementationClass = "WzBaseAndroidLibraryComposeConventionPlugin"
        }
    }
}
