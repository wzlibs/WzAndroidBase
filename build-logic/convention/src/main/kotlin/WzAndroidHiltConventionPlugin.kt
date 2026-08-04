import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Wires Hilt + KSP into an Android module: applies the Hilt and KSP plugins and adds the
 * `hilt-android`/`hilt-compiler` dependencies. Versions are hardcoded to match
 * `gradle/libs.versions.toml` (`hilt`); keep them in sync when bumping the catalog.
 */
class WzAndroidHiltConventionPlugin : Plugin<Project> {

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
