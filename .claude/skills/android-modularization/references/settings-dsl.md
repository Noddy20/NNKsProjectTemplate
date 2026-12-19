# settings.gradle.kts structure

The settings file has four parts, always in this order:
1. Feature previews.
2. Plugin management, with the build-logic included build.
3. Repositories.
4. The module DSL and the module tree.

Keep the module tree the same shape as the folder tree, so a reader can find any module's folder from settings at a glance.

## Full template

```kotlin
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

rootProject.name = "<ProjectName>"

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
    product("<product-name>")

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
    parentModule("features") {
        parentModule("home") {
            parentModule("presentation") {
                mainModules("api", "implementation")
            }
            parentModule("domain") {
                mainModules("api", "implementation")
            }
            parentModule("data") {
                mainModules("api", "implementation")
            }
        }
    }
}
```

## How the helpers work

- **`modules { }`** is the entry point. It starts a `ModuleScope` at the root path (`""`) and passes Gradle's `include` as the action that registers each module.
- **`parentModule(name) { }`** adds one path segment for everything inside its block. It doesn't create a module itself, only a grouping. Nesting `parentModule("features") { parentModule("home") { ... } }` produces paths that start with `:features:home`.
- **`mainModules(vararg names)`** includes one real module per name under the current path. `mainModules("api", "implementation")` inside `features → home → data` includes `:features:home:data:api` and `:features:home:data:implementation`.
- **`product(name)`** is shorthand for `product → <name> → app`, which includes `:product:<name>:app`. Call it once per product. Several products (for example, a demo app) can share the same core and features.
- **`@DslMarker`** stops an inner block from silently calling an outer scope's functions, which would put a module under the wrong parent.
- **`private`** on the helpers keeps them local to the settings script.

Gradle maps each path to a folder automatically: `:features:home:data:api` → `features/home/data/api/`. So you don't need any `projectDir` overrides. Just create the folders.

## Adding entries

**A new feature:** add it inside `parentModule("features")`. List its layers in the order presentation, domain, data, to match the existing entries:

```kotlin
parentModule("currency-list") {
    parentModule("presentation") { mainModules("api", "implementation") }
    parentModule("domain") { mainModules("api", "implementation") }
    parentModule("data") { mainModules("api", "implementation") }
}
```

**A split core module:** `parentModule("<name>") { mainModules("api", "implementation") }` inside `parentModule("core")`.

**A standalone core module:** `mainModules("<name>")` inside `parentModule("core")`. Group related modules under a parent, as `ktx` does.

**Naming:** module names are kebab-case (`currency-list`, `date-time-utils`). The typesafe accessor turns them into camelCase, for example `projects.features.currencyList.domain.api`.

## Things to avoid

- Flat `include(":features:x:data:api")` calls. They break the tree-shaped readability, and they're the old style used in PayPayTask.
- Declaring a parent path as a module, for example `mainModules("home")` next to `parentModule("home")`. Parents are grouping folders only.
- Forgetting `includeBuild("build-logic")` in `pluginManagement`. Without it, none of the `convention.*` plugin IDs resolve.
