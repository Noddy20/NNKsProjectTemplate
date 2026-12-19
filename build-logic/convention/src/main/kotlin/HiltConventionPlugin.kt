import org.gradle.api.Plugin
import org.gradle.api.Project

/** Hilt + KSP. Apply after an Android base plugin. */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("com.google.dagger.hilt.android")

            dependencies.add("implementation", libs.lib("dagger-hilt-android"))
            dependencies.add("ksp", libs.lib("dagger-hilt-android-compiler"))
        }
    }
}
