import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.hilt: Hilt with KSP. convention.implementation applies it for you. */
class HiltLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireAndroid("lib.hilt")
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("com.google.dagger.hilt.android")

            addLibs("implementation", "dagger-hilt-android")
            addLibs("ksp", "dagger-hilt-android-compiler")
        }
    }
}
