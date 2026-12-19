enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NNKsProjectTemplate"

@DslMarker
private annotation class ModuleDsl

@ModuleDsl
private class ModuleScope(
    private val parentPath: String,
    private val includeModule: (String) -> Unit
) {
    fun parentModule(name: String, block: ModuleScope.() -> Unit) {
        ModuleScope("$parentPath:$name", includeModule).block()
    }

    fun mainModules(vararg names: String) {
        names.forEach { name ->
            includeModule("$parentPath:$name")
        }
    }

    fun product(name: String) {
        parentModule("product") {
            parentModule(name) {
                mainModules("app")
            }
        }
    }
}

private fun modules(block: ModuleScope.() -> Unit) {
    ModuleScope("") { path -> include(path) }.block()
}

// Project Modules
modules {
    // Product Modules
    product("template")

    // Core Modules
    parentModule("core") {
        parentModule("ktx") {
            mainModules("kotlin-ktx", "android-ktx")
        }

        mainModules("logger")
        mainModules("date-time-utils")
        mainModules("design-system")

        parentModule("multi-threading") {
            mainModules("api", "implementation")
        }

        parentModule("network-client") {
            mainModules("api", "implementation")
        }

        parentModule("architecture") {
            parentModule("data") { mainModules("api") }
            parentModule("domain") { mainModules("api") }
            parentModule("presentation") { mainModules("api") }
        }

        parentModule("storage") {
            mainModules("api", "implementation")
        }

        mainModules("test-utils")
    }

    // Feature Modules
    // Add features with the android-modularization skill, e.g.:
    // parentModule("home") {
    //     parentModule("presentation") { mainModules("api", "implementation") }
    //     parentModule("domain") { mainModules("api", "implementation") }
    //     parentModule("data") { mainModules("api", "implementation") }
    // }
    parentModule("features") {
    }
}
