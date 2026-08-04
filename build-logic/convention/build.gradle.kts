plugins {
    `kotlin-dsl`
}

group = "com.wz.base.buildlogic"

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
            id = "wz.android.library"
            implementationClass = "WzAndroidLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "wz.android.application"
            implementationClass = "WzAndroidApplicationConventionPlugin"
        }
        register("androidHilt") {
            id = "wz.android.hilt"
            implementationClass = "WzAndroidHiltConventionPlugin"
        }
        register("androidRoom") {
            id = "wz.android.room"
            implementationClass = "WzAndroidRoomConventionPlugin"
        }
        register("kotlinSerialization") {
            id = "wz.kotlin.serialization"
            implementationClass = "WzKotlinSerializationConventionPlugin"
        }
    }
}
