import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.compose: Compose compiler, the BOM, Material 3, previews and Compose UI tests. */
class ComposeLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireAndroid("lib.compose")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.findByType(LibraryExtension::class.java)?.buildFeatures?.compose = true
            extensions.findByType(ApplicationExtension::class.java)?.buildFeatures?.compose = true

            val bom = dependencies.platform(libs.lib("androidx-compose-bom"))
            dependencies.add(libConfiguration, bom)
            dependencies.add("androidTestImplementation", bom)
            addLibs(
                libConfiguration,
                "androidx-compose-ui",
                "androidx-compose-ui-graphics",
                "androidx-compose-ui-tooling-preview",
                "androidx-compose-material3",
                "androidx-activity-compose"
            )
            addLibs("debugImplementation", "androidx-compose-ui-tooling", "androidx-compose-ui-test-manifest")
            addLibs("androidTestImplementation", "androidx-compose-ui-test-junit4")
        }
    }
}
