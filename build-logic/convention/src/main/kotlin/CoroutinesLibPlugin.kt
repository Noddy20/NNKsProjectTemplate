import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.coroutines: kotlinx-coroutines-android in Android modules, -core in plain Kotlin ones, and -test. */
class CoroutinesLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.coroutines")

            addLibs(libConfiguration, if (isAndroid) "coroutines-android" else "coroutines-core")
            addLibs("testImplementation", "kotlinx-coroutines-test")
        }
    }
}
