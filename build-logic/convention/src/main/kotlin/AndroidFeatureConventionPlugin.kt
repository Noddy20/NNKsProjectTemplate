import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * A feature's presentation module, api or implementation:
 * :features:<feature>:presentation:api or :features:<feature>:presentation:implementation.
 * Applies the module type (convention.android.library, or convention.implementation
 * which adds Hilt) and lib.compose, lib.navigation, lib.lifecycle,
 * lib.serialization and lib.coroutines.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val module = ModuleInfo(path)
            val isPresentation = module.layerRank == LAYERS.indexOf("presentation")
            if (module.group != "features" || !isPresentation || module.kind == ModuleKind.STANDALONE) {
                throw GradleException(
                    "convention.android.feature is only for ':features:<feature>:presentation:api' " +
                        "and ':features:<feature>:presentation:implementation', not '$path'."
                )
            }

            if (module.kind == ModuleKind.IMPLEMENTATION) {
                pluginManager.apply(ImplementationConventionPlugin::class.java)
            } else {
                pluginManager.apply(AndroidLibraryConventionPlugin::class.java)
            }
            pluginManager.apply(ComposeLibPlugin::class.java)
            pluginManager.apply(NavigationLibPlugin::class.java)
            pluginManager.apply(LifecycleLibPlugin::class.java)
            pluginManager.apply(SerializationLibPlugin::class.java)
            pluginManager.apply(CoroutinesLibPlugin::class.java)
        }
    }
}
