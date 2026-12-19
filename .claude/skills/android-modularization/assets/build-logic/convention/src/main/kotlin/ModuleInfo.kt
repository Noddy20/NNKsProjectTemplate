/** What kind of module a Gradle path is, derived only from the path. */
internal enum class ModuleKind { API, IMPLEMENTATION, STANDALONE, APP }

/** Layer order: a module may only depend on its own layer or a lower one. */
internal val LAYERS = listOf("data", "domain", "presentation")

internal class ModuleInfo(val path: String) {
    val segments: List<String> = path.removePrefix(":").split(":")

    /** First segment: "core", "features" or "product". */
    val group: String = segments.first()

    val kind: ModuleKind = when {
        group == "product" -> ModuleKind.APP
        segments.last() == "api" -> ModuleKind.API
        segments.last() == "implementation" -> ModuleKind.IMPLEMENTATION
        else -> ModuleKind.STANDALONE
    }

    /** 0 = data, 1 = domain, 2 = presentation, null = module has no layer. */
    val layerRank: Int? = segments.firstNotNullOfOrNull { segment ->
        LAYERS.indexOf(segment).takeIf { it >= 0 }
    }

    /**
     * Android namespace; read only by Android plugins. JVM api modules have
     * no namespace, so the ".api" suffix only ever applies to Android api
     * modules, where it stops a clash with the implementation's R/BuildConfig.
     *
     * :core:storage:implementation          -> com.core.storage
     * :core:<x>:api  (Android library)       -> com.core.<x>.api
     * :features:home:presentation:api        -> com.feature.home.presentation.api
     * :core:ktx:android-ktx                  -> com.core.ktx.androidktx
     */
    val namespace: String
        get() {
            val base = when (group) {
                "core" -> ProjectConfig.CORE_MODULES_BASE_NAMESPACE
                "features" -> ProjectConfig.FEATURE_MODULES_BASE_NAMESPACE
                else -> error("No derived namespace for $path: set namespace in the module itself")
            }
            val parts = segments.drop(1)
                .filterNot { it == "api" || it == "implementation" }
                .map { it.replace("-", "").lowercase() }
            val suffix = if (kind == ModuleKind.API) listOf("api") else emptyList()
            return (listOf(base) + parts + suffix).joinToString(".")
        }
}
