import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Applies the Kotlin serialization plugin and adds `kotlinx-serialization-json` so modules can
 * use `@Serializable` data classes. Version pinned to match `gradle/libs.versions.toml`.
 */
class WzKotlinSerializationConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            dependencies {
                add("implementation", "org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
            }
        }
    }
}
