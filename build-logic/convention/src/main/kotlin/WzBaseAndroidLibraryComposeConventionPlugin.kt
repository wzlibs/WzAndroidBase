import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Convention plugin for Compose-enabled Android library modules: wraps `wzbase.android.library`,
 * applies the Kotlin Compose compiler plugin, enables `buildFeatures.compose`, and adds the
 * Compose BOM + ui/foundation/foundation-layout/material3 dependencies. Module-specific Compose
 * dependencies (e.g. lifecycle-runtime-compose) stay declared in the module.
 *
 * Versions are hardcoded to match `gradle/libs.versions.toml` (`composeBom`); keep them in sync
 * when bumping the catalog. Compose runtime artifacts (ui/foundation/foundation-layout/material3)
 * are resolved via the BOM, so no version is needed here.
 */
class WzBaseAndroidLibraryComposeConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("wzbase.android.library")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.configure<LibraryExtension> {
                buildFeatures {
                    compose = true
                }
            }

            dependencies {
                add("api", platform("androidx.compose:compose-bom:2026.02.01"))
                add("api", "androidx.compose.ui:ui")
                add("api", "androidx.compose.foundation:foundation")
                add("api", "androidx.compose.foundation:foundation-layout")
                add("implementation", "androidx.compose.material3:material3")
            }
        }
    }
}
