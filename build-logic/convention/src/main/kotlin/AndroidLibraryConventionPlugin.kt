import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Android library with derived namespace. AGP 9 has built-in Kotlin, so no
 * kotlin-android plugin is applied; Kotlin's JVM target follows compileOptions.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                namespace = ModuleInfo(path).namespace
                compileSdk {
                    version = release(ProjectConfig.COMPILE_SDK) {
                        minorApiLevel = ProjectConfig.COMPILE_SDK_MINOR
                    }
                }

                defaultConfig {
                    minSdk = ProjectConfig.MIN_SDK
                    testInstrumentationRunner = ProjectConfig.ANDROID_TEST_INSTRUMENTATION
                }
                compileOptions {
                    sourceCompatibility = ProjectConfig.JAVA_KOTLIN_VERSION
                    targetCompatibility = ProjectConfig.JAVA_KOTLIN_VERSION
                }
                configureLint(lint)
            }

            enforceModuleRules()
        }
    }
}
