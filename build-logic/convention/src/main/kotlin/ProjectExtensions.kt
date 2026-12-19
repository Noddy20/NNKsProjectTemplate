import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow {
        IllegalStateException("Missing '$alias' in gradle/libs.versions.toml")
    }

/**
 * Where a lib.* plugin puts its libraries: an api module exposes them to the
 * modules that depend on it, every other module keeps them to itself.
 */
internal val Project.libConfiguration: String
    get() = if (ModuleInfo(path).kind == ModuleKind.API) "api" else "implementation"

internal val Project.isAndroid: Boolean
    get() = pluginManager.hasPlugin("com.android.library") || pluginManager.hasPlugin("com.android.application")

internal val Project.isJvm: Boolean
    get() = pluginManager.hasPlugin("org.jetbrains.kotlin.jvm")

/** lib.* plugins come after the module's convention.* plugin in the plugins block. */
internal fun Project.requireAndroid(pluginId: String) {
    if (!isAndroid) {
        throw GradleException(
            "$pluginId needs an Android module. In $path, apply it after convention.android.library, " +
                "convention.implementation or convention.android.application."
        )
    }
}

internal fun Project.requireKotlin(pluginId: String) {
    if (!isAndroid && !isJvm) {
        throw GradleException("$pluginId needs a module type first. In $path, apply it after a convention.* plugin.")
    }
}

internal fun Project.addLibs(configuration: String, vararg aliases: String) {
    aliases.forEach { dependencies.add(configuration, libs.lib(it)) }
}
