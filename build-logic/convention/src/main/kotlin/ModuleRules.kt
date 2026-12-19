import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

/**
 * Checks every project dependency this module declares, as it is declared.
 * Only reads this project's own configurations, so it stays compatible with
 * the configuration cache and project isolation.
 */
internal fun Project.enforceModuleRules() {
    val self = ModuleInfo(path)
    configurations.configureEach {
        val configurationName = this.name
        dependencies.withType(ProjectDependency::class.java).configureEach {
            val target = ModuleInfo(this.path)
            violation(self, target)?.let { reason ->
                throw GradleException(
                    "[module-rules] '${self.path}' -> '${target.path}' " +
                        "($configurationName): $reason"
                )
            }
        }
    }
}

internal fun violation(from: ModuleInfo, to: ModuleInfo): String? {
    if (from.path == to.path) return null

    if (to.kind == ModuleKind.APP) {
        return "Nothing may depend on a product app module."
    }
    if (to.kind == ModuleKind.IMPLEMENTATION && from.kind != ModuleKind.APP) {
        val apiPath = to.path.removeSuffix(":implementation") + ":api"
        return "Only product app modules may depend on implementation modules. " +
            "Depend on '$apiPath' instead."
    }
    if (from.group == "core" && to.group == "features") {
        return "Core modules must not depend on feature modules. " +
            "Move the shared code into core instead."
    }
    val fromRank = from.layerRank
    val toRank = to.layerRank
    if (fromRank != null && toRank != null && toRank > fromRank) {
        return "A ${LAYERS[fromRank]} module must not depend on the higher " +
            "${LAYERS[toRank]} layer. Dependencies go to the same layer or lower."
    }
    return null
}
