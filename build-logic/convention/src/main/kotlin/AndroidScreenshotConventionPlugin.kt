import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.AndroidComponentsExtension
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Compose screenshot tests with Roborazzi. Apply after an Android base plugin
 * and convention.android.compose. Every @Preview in the module's namespace
 * becomes a Robolectric screenshot test, so there is no test code to write.
 *
 * Reference images: src/test/screenshots (committed).
 *   Record:  ./gradlew recordRoborazziDebug
 *   Verify:  ./gradlew verifyRoborazziDebug
 *   Compare: ./gradlew compareRoborazziDebug (writes diff images, never fails)
 */
class AndroidScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("io.github.takahirom.roborazzi")

            val android = extensions.getByType(CommonExtension::class.java)
            android.testOptions.unitTests.isIncludeAndroidResources = true

            extensions.configure<RoborazziExtension> {
                outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
                generateComposePreviewRobolectricTests {
                    enable.set(true)
                    includePrivatePreviews.set(true)
                    robolectricConfig.set(
                        mapOf(
                            "sdk" to "[${ProjectConfig.SCREENSHOT_TEST_SDK}]",
                            "qualifiers" to "RobolectricDeviceQualifiers.Pixel7"
                        )
                    )
                }
            }
            // The app module sets its namespace in its own build file, so read it once the DSL is final.
            extensions.getByType(AndroidComponentsExtension::class.java).finalizeDsl { dsl ->
                val namespace = when (dsl) {
                    is ApplicationExtension -> dsl.namespace
                    is LibraryExtension -> dsl.namespace
                    else -> null
                }
                extensions.getByType(RoborazziExtension::class.java)
                    .generateComposePreviewRobolectricTests.packages
                    .set(listOf(requireNotNull(namespace) { "$path has no namespace" }))
            }

            dependencies.add("testImplementation", libs.lib("roborazzi"))
            dependencies.add("testImplementation", libs.lib("roborazzi-compose"))
            dependencies.add("testImplementation", libs.lib("roborazzi-compose-preview-scanner-support"))
            dependencies.add("testImplementation", libs.lib("composable-preview-scanner"))
            dependencies.add("testImplementation", libs.lib("robolectric"))
            dependencies.add("testImplementation", libs.lib("junit"))
            dependencies.add("testImplementation", dependencies.platform(libs.lib("androidx-compose-bom")))
            dependencies.add("testImplementation", libs.lib("androidx-compose-ui-test-junit4"))
            dependencies.add("debugImplementation", libs.lib("androidx-compose-ui-test-manifest"))
        }
    }
}
