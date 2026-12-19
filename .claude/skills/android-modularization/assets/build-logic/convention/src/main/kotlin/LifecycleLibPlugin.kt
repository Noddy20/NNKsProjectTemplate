import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.lifecycle: Lifecycle runtime and ViewModel. */
class LifecycleLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireAndroid("lib.lifecycle")

            addLibs(libConfiguration, "androidx-lifecycle-runtime-ktx", "lifecycle-viewmodel-ktx")
        }
    }
}
