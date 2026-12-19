import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.navigation: Navigation 3 runtime and UI. */
class NavigationLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireAndroid("lib.navigation")

            addLibs(libConfiguration, "androidx-navigation3-runtime", "androidx-navigation3-ui")
        }
    }
}
