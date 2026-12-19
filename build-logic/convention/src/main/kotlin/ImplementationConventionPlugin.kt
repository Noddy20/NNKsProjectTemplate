import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

/** Every `:implementation` module: Android library + Hilt. */
class ImplementationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            if (ModuleInfo(path).kind != ModuleKind.IMPLEMENTATION) {
                throw GradleException(
                    "convention.implementation is only for ':implementation' modules, not '$path'."
                )
            }
            pluginManager.apply(AndroidLibraryConventionPlugin::class.java)
            pluginManager.apply(HiltConventionPlugin::class.java)
        }
    }
}
