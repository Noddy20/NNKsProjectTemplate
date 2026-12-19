import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Product app. The app module still sets its own namespace and applicationId,
 * plus versionCode and versionName.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                compileSdk {
                    version = release(ProjectConfig.COMPILE_SDK) {
                        minorApiLevel = ProjectConfig.COMPILE_SDK_MINOR
                    }
                }

                defaultConfig {
                    minSdk = ProjectConfig.MIN_SDK
                    targetSdk = ProjectConfig.TARGET_SDK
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
