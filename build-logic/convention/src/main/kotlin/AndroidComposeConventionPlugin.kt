import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

/** Compose add-on. Apply after an Android base plugin. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.findByType(LibraryExtension::class.java)?.buildFeatures?.compose = true
            extensions.findByType(ApplicationExtension::class.java)?.buildFeatures?.compose = true

            val bom = dependencies.platform(libs.lib("androidx-compose-bom"))
            dependencies.add("implementation", bom)
            dependencies.add("androidTestImplementation", bom)
            dependencies.add("implementation", libs.lib("androidx-compose-ui"))
            dependencies.add("implementation", libs.lib("androidx-compose-ui-graphics"))
            dependencies.add("implementation", libs.lib("androidx-compose-ui-tooling-preview"))
            dependencies.add("implementation", libs.lib("androidx-compose-material3"))
            dependencies.add("debugImplementation", libs.lib("androidx-compose-ui-tooling"))
        }
    }
}
