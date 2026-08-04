import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Convention plugin that wires Hilt + KSP into an Android module: applies the Hilt and KSP Gradle
 * plugins and adds the `hilt-android`/`hilt-compiler` dependencies (the same 4-line boilerplate
 * every module used to repeat). Applies to both application and library modules.
 *
 * Versions are hardcoded to match `gradle/libs.versions.toml` (`hilt`); keep them in sync when
 * bumping the catalog.
 */
class WzBaseAndroidHiltConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.dagger.hilt.android")
            pluginManager.apply("com.google.devtools.ksp")

            dependencies {
                add("implementation", "com.google.dagger:hilt-android:2.60.1")
                add("ksp", "com.google.dagger:hilt-compiler:2.60.1")
            }
        }
    }
}
