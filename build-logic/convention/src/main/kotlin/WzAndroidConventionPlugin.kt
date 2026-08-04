import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Shared Kotlin JVM target configuration for all Android modules.
 * AGP 9 has built-in Kotlin support, so `org.jetbrains.kotlin.android` is NOT applied here;
 * the `kotlin {}` block targets the extension AGP registers.
 */
abstract class WzAndroidConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
        }
    }
}

/**
 * Common Android DSL defaults. Kept as constants for the two concrete plugins to apply;
 * AGP 9 marks many CommonExtension members `@HiddenInDefinition`, so they must be accessed
 * through the concrete LibraryExtension/ApplicationExtension receivers.
 */
internal const val WZ_COMPILE_SDK = 37
internal const val WZ_MIN_SDK = 24
internal val WZ_JAVA_VERSION = JavaVersion.VERSION_17
