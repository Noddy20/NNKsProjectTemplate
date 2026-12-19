import org.gradle.api.Plugin
import org.gradle.api.Project

/** lib.network: Retrofit with the kotlinx.serialization converter, and OkHttp. Includes lib.serialization. */
class NetworkLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.network")
            pluginManager.apply(SerializationLibPlugin::class.java)

            addLibs(
                libConfiguration,
                "retrofit",
                "retrofit-kotlinx-serialization-converter",
                "okhttp",
                "okhttp-logging-interceptor"
            )
        }
    }
}
