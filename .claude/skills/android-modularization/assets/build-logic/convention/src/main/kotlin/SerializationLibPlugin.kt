import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.serialization: kotlinx.serialization compiler plugin and JSON. Android or plain Kotlin. */
class SerializationLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.serialization")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            addLibs(libConfiguration, "kotlinx-serialization-json")
        }
    }
}
