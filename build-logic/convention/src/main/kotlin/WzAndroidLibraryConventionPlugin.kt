import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class WzAndroidLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply(WzAndroidConventionPlugin::class.java)

            extensions.configure<LibraryExtension> {
                compileSdk = WZ_COMPILE_SDK

                defaultConfig {
                    minSdk = WZ_MIN_SDK
                }

                compileOptions {
                    sourceCompatibility = WZ_JAVA_VERSION
                    targetCompatibility = WZ_JAVA_VERSION
                }

                buildFeatures {
                    buildConfig = true
                    viewBinding = true
                }

                testOptions {
                    unitTests.isReturnDefaultValues = true
                }
            }
        }
    }
}
