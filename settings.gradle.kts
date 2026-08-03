pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            metadataSources {
                mavenPom()
                artifact()
                ignoreGradleMetadataRedirection()
            }
        }
    }
}

rootProject.name = "WzAndroidBase"

val localAdFlow = file("../adflow-android")
if (localAdFlow.isDirectory) {
    includeBuild(localAdFlow) {
        dependencySubstitution {
            substitute(module("com.github.wzlibs.adflow:admob")).using(project(":adflow-admob"))
            substitute(module("com.github.wzlibs.adflow:compose")).using(project(":adflow-compose"))
        }
    }
}

include(":app")
include(":core:common")
include(":core:testing")
include(":core:network")
include(":core:datastore")
include(":core:ui")
include(":core:designsystem")
include(":ads")
include(":ads-compose")
