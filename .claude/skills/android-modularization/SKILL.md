---
name: android-modularization
description: The user's own Android modularization approach. Covers product/core/features module layout, the data/domain/presentation layers each split into api and implementation modules, the nested module DSL in settings.gradle.kts, build-logic convention plugins, com.core / com.feature package naming, and the dependency rules between modules. Use this skill whenever creating, adding, scaffolding or wiring a feature module or core module, editing settings.gradle.kts module includes, writing or changing a module's build.gradle.kts, deciding which module code belongs in or which module may depend on which, reviewing or auditing module dependencies, setting up convention plugins, or splitting an existing app or module into modules, even if the user only says "add a feature", "new module", "where should this class go" or "check my dependencies".
---

# Android modularization

This is the user's house style for structuring Android apps. Follow it exactly when it covers a decision, because consistency across modules is the main reason the structure exists. When something isn't covered, pick the option most consistent with the rules below, and say what you picked.

## Module layout

```
<root>/
├── build-logic/                 # convention plugins (included build)
├── product/<product-name>/app/  # one Android application module per product
├── core/                        # shared, feature-agnostic modules
│   ├── architecture/{data,domain,presentation}/api
│   ├── <name>/                  # standalone module, e.g. logger, design-system, ktx/kotlin-ktx
│   └── <name>/{api,implementation}   # split module, e.g. storage, network-client, multi-threading
└── features/<feature-name>/
    ├── data/{api,implementation}
    ├── domain/{api,implementation}
    └── presentation/{api,implementation}
```

There are four kinds of module, and the kind is the last path segment:

| Kind | Path ends with | What goes in it | Plugin |
|---|---|---|---|
| api | `:api` | Contracts only: interfaces, models, route keys, DI name constants. Pure Kotlin/JVM wherever possible, and Android only when a contract needs Android types (presentation api usually does). | `convention.jvm.library` or `convention.android.library` |
| implementation | `:implementation` | The implementations of its own api, plus Hilt modules. Always an Android library. Every class is `internal`. | `convention.implementation` (feature presentation: `convention.android.feature`) |
| standalone | anything else, under `core/` | Small utilities with no contract/implementation split, such as logger, ktx, date-time-utils, design-system and test-utils. | JVM or Android library |
| app | `product/<name>/app` | The application, which assembles everything. It is the only module that depends on implementation modules. | `convention.android.application` |

Create the layer modules a feature needs, and always create them as api + implementation pairs. Some modules start out nearly empty. That is intentional: it keeps the structure scalable, so don't merge modules because they're small. A feature with no data of its own may skip the data layer, as long as it's a real decision and not an oversight.

What belongs in each layer:
- **data**: repositories, Retrofit API services, Room DAOs and entities, preferences. Repository interfaces and DAO/entity types live in `data:api`.
- **domain**: use cases, domain models and mappers. Use-case interfaces, models and mapper interfaces live in `domain:api`.
- **presentation**: screens (Compose), ViewModels, view state, events, effects and navigators. Navigation routes live in `presentation:api`.

## Dependency rules

The layer order is **data (lowest) < domain < presentation (highest)**. The rules below are enforced at build time by the convention plugins (`ModuleRules.kt`) and statically by `scripts/check_module_rules.py`.

1. **Only the app depends on implementation modules.** No api, implementation or core module may depend on any `:implementation`. Point the dependency at the matching `:api` instead.
2. **An api module depends only on api modules (or standalone core modules) at the same layer or a lower one.** For example, `presentation:api` → `domain:api` is fine, and so is `domain:api` → another feature's `domain:api`. `data:api` → `domain:api` is not.
3. **Never depend upward.** This applies to every kind of module with a layer: data never sees domain, and domain never sees presentation. Cross-feature dependencies are fine at the same or a lower layer, as long as they go through `:api` modules.
4. **An implementation module exposes its own api with `api(...)`.** Everything else goes on `implementation(...)`. That way the app gets the contracts transitively from the implementation module.
5. **core never depends on features.** Nothing depends on a product app.
6. **Hide implementations.** Mark every class, object and Hilt module in an implementation module `internal`. Consumers can only reach the implementation through the api interface that Hilt provides.

If a requested change would break a rule, don't work around it silently. Explain which rule it breaks and propose the compliant shape. Usually that means moving a contract into an `:api` module, or moving shared code down a layer or into core.

## Packages and namespaces

- **Kotlin packages:** core modules use `com.core.<module>`, and features use `com.feature.<feature>.<layer>`. An api module and its implementation share the same package root. For example, `CurrencyListRepository` in `data:api` and `CurrencyListRemoteRepository` in `data:implementation` are both in `com.feature.currencylist.data.repository`.
- **Path segments become package segments** in lowercase with the hyphens removed: `currency-list` → `currencylist`, and `network-client` → `networkclient`.
- **Android `namespace`** is derived from the module path by the convention plugin, so never set it by hand in a module. Only Android library modules have a namespace. JVM modules (`convention.jvm.library`) have none, so they never need a suffix.
  - An **Android api module** gets a `.api` suffix, because two Android library modules can't share a namespace: their generated `R` and `BuildConfig` classes would collide.
  - A **JVM api module** has no namespace, so nothing can clash with its Android implementation.
  - Examples:
    - `:core:storage:implementation` → `com.core.storage`
    - `:core:storage:api` (JVM) → no namespace
    - `:features:home:presentation:implementation` → `com.feature.home.presentation`
    - `:features:home:presentation:api` (Android) → `com.feature.home.presentation.api`
  - The suffix applies only to the Android namespace. Kotlin packages stay the same in an api module and its implementation, whatever the module type.
- **The product app** sets its own `namespace` and `applicationId`.

## Build files

Every module applies exactly one `convention.*` module type (what the module is; `convention.android.screenshot` is the one optional extra), then any `lib.*` plugins (what it uses: `lib.hilt`, `lib.compose`, `lib.room`, `lib.serialization`, `lib.network`, `lib.coroutines`, `lib.navigation`, `lib.lifecycle`, `lib.test`). Apply them with `alias(libs.plugins.…)`, never `id("…")`. The plugins hold the SDK levels, the Java version, the namespace, the library groups and the dependency-rule check, so don't list a library a `lib.*` plugin already adds. A module's build file should contain only its plugins and its own dependencies. A module that applies no convention plugin skips the rule check, so treat a missing plugin as a bug.

```kotlin
// features/<feature>/domain/implementation/build.gradle.kts
plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.coroutines)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.features.currencyList.domain.api)
    implementation(projects.features.currencyList.data.api)
    implementation(projects.core.multiThreading.api)
    implementation(projects.core.logger)
    testImplementation(projects.core.testUtils)
}
```

Use type-safe project accessors (`projects.core.storage.api`) and the version catalog (`libs.*`). Don't use string paths, hardcoded versions or hardcoded SDK numbers. Shared constants live in `ProjectConfig` inside `build-logic`.

- **Plugin list and full code:** see `references/convention-plugins.md`.
- **Copy-ready plugin sources:** in `assets/build-logic/`.

## settings.gradle.kts

Modules are declared with the nested `modules { }` DSL (`parentModule`, `mainModules`, `product`), never with flat `include(...)` calls. The tree in settings should mirror the folder tree. For the DSL source and how to add entries to it, see `references/settings-dsl.md`.

## Workflows

### Create a feature
1. Pick the feature name (kebab-case) and the layers it needs.
2. Add it to `settings.gradle.kts` under `parentModule("features")`, with an `api` + `implementation` pair for each layer.
3. Create each module's folder, `build.gradle.kts` and `src/main/java/com/feature/<feature>/<layer>/`.
4. Write the contracts in the api modules and the `internal` implementations and Hilt modules in the implementation modules. Templates are in `references/feature-templates.md`.
5. Add each `:implementation` module to the product app's dependencies, and register any navigation entries.
6. Run `python3 <skill>/scripts/check_module_rules.py <project-root>`, then build. Fix any violation before you call the work done.

### Create a core module
- **Decide the shape:** split (api + implementation) when consumers should depend on a contract with a swappable implementation, such as storage, network or threading. Standalone when it's plain utilities with nothing to hide, such as ktx, logger or design-system.
- **Choose the plugin:** prefer `convention.jvm.library` for an api module or a standalone module that doesn't need Android.
- **Hilt scope:** core implementations bind into `SingletonComponent`.
- **Room:** never put a database that lists feature entities in core. See "Room databases" in `references/feature-templates.md`.
- **Wiring:** add the module to settings under `parentModule("core")`. If it's split, add its implementation to the app.

### Review module dependencies
Run `scripts/check_module_rules.py <project-root>`. It reads `settings.gradle.kts` and every `build.gradle.kts` and reports:
- rule violations (errors)
- modules without a convention plugin (warnings)
- Android plugins in data/domain api modules (warnings)
- public top-level declarations in implementation modules (warnings)

Then read the flagged files to confirm each finding before reporting it, because the script works on text and can be fooled by unusual formatting. Report errors first, each with the specific fix.

### Modularize existing code
Follow `references/migration.md`. In short: set up `build-logic` and the settings DSL first, extract core modules bottom-up, then extract one feature at a time from the data layer upward, keeping the app building after every step.

## Reference files
- `references/settings-dsl.md`: the settings DSL source and how to add features, core modules and products.
- `references/convention-plugins.md`: the build-logic setup, each plugin, namespace derivation and the rules check.
- `references/feature-templates.md`: code templates for every layer, Hilt modules and navigation contracts.
- `references/migration.md`: how to modularize an existing app step by step.
- `assets/build-logic/`: complete convention-plugin sources to copy into a project.
- `scripts/check_module_rules.py`: a static checker for the rules.
