# Convention plugins (build-logic)

Build configuration lives in `build-logic/`, an included build. Modules never repeat SDK levels, Java versions, namespaces, or the dependency lists of common library groups. The complete sources are in `assets/build-logic/` next to this file: copy that folder to the project root rather than retyping it.

## Plugins

There are two kinds of plugin, told apart by their prefix:

- **`convention.*` says what a module is.** Every module applies exactly one module-type plugin, first in its `plugins { }` block. These set the SDK levels, namespace and lint, and run the module rules.
- **`lib.*` says what a module uses.** Each adds a group of libraries plus the setup they need (KSP, a compiler plugin, Room's schema folder). Apply them after the module-type plugin; they fail with a clear message otherwise.

Modules apply both kinds type-safely through version-less entries in the version catalog: `alias(libs.plugins.lib.room)`, never `id("lib.room")`. Gradle can't offer `id(lib.room)` without quotes, because the `plugins { }` block can't see code from build-logic.

### Module types

| Plugin | Use for | What it does |
|---|---|---|
| `convention.jvm.library` | data/domain `:api` modules; non-Android core modules (kotlin-ktx, multi-threading api, storage api, architecture data/domain api) | Applies `java-library`, `kotlin.jvm` and `com.android.lint`, sets the Java/Kotlin target from `ProjectConfig`, configures lint, and runs the module rules |
| `convention.android.library` | `:api` or standalone modules that need Android (presentation api, logger, android-ktx, design-system, test-utils) | Applies `com.android.library`, sets the derived namespace, compileSdk (with the minor level), minSdk, the test runner and compileOptions, configures lint, and runs the module rules |
| `convention.implementation` | every `:implementation` module | `convention.android.library` + `lib.hilt`. Refuses to apply to anything that isn't an `:implementation` module |
| `convention.android.feature` | `:features:<feature>:presentation:api` and `:presentation:implementation` | The module type (`convention.android.library` for api, `convention.implementation` for implementation) plus `lib.compose`, `lib.navigation`, `lib.lifecycle`, `lib.serialization` and `lib.coroutines`. Refuses any other path |
| `convention.android.application` | `product/<name>/app` | Applies `com.android.application`, sets compileSdk, minSdk, targetSdk and compileOptions, configures lint, and runs the module rules |
| `convention.android.screenshot` | add-on after `lib.compose` (or `convention.android.feature`) for presentation implementation modules, design-system and the app | Applies Roborazzi and turns every `@Preview` in the module's namespace into a Robolectric screenshot test (SDK `ProjectConfig.SCREENSHOT_TEST_SDK`, Pixel 7). Reference images go in `src/test/screenshots/` and are committed. Record: `recordRoborazziDebug`; verify: `verifyRoborazziDebug` or `test -Proborazzi.test.verify=true` |

### Library groups

In an `:api` module a `lib.*` plugin adds its libraries as `api`, so the modules that use the contract get them too. Everywhere else it adds them as `implementation`. Annotation processors go to `ksp` and test libraries to the test configurations.

| Plugin | Modules | Adds |
|---|---|---|
| `lib.hilt` | Android only. `convention.implementation` applies it; add it by hand only to other modules that need Hilt (presentation api, date-time-utils) | KSP and the Hilt plugin, `hilt-android`, `hilt-android-compiler` (ksp) |
| `lib.compose` | Android only | Compose compiler, `buildFeatures.compose`, the BOM, ui, ui-graphics, ui-tooling-preview, material3, activity-compose; debug: ui-tooling, ui-test-manifest; androidTest: ui-test-junit4 |
| `lib.room` | Android only | KSP and the Room plugin with `schemas/` as the schema folder (commit it), room-runtime, room-ktx, room-compiler (ksp); androidTest: room-testing |
| `lib.serialization` | Android or JVM | The kotlinx.serialization compiler plugin and kotlinx-serialization-json |
| `lib.network` | Android or JVM | `lib.serialization` plus Retrofit, its kotlinx.serialization converter, OkHttp and the logging interceptor |
| `lib.coroutines` | Android or JVM | kotlinx-coroutines-android (Android) or -core (JVM); test: kotlinx-coroutines-test |
| `lib.navigation` | Android only | navigation3-runtime and navigation3-ui |
| `lib.lifecycle` | Android only | lifecycle-runtime-ktx and lifecycle-viewmodel-ktx |
| `lib.test` | Android or JVM | test: junit, mockito-core, mockito-kotlin, kotlinx-coroutines-test; Android also gets core-testing, and androidTest: androidx junit and espresso-core |

A library that belongs to no group (DataStore, for example) stays a plain `implementation(libs.…)` line in the module. A module that only needs a group's runtime types without its setup, such as a JVM api module exposing Room entities, can also use a plain `api(libs.room)` line.

These plugins assume AGP 9 with its built-in Kotlin support, so they don't apply `org.jetbrains.kotlin.android`. Kotlin's JVM target follows `compileOptions`.

## One-time setup in a project

1. Copy `assets/build-logic/` to `<root>/build-logic/`, and `assets/lint.xml` to `<root>/lint.xml` (the lint convention reads it).
2. Add `includeBuild("build-logic")` as the first line inside `pluginManagement { }` in `settings.gradle.kts`.
3. Delete `buildSrc/`. The copied build-logic contains `ProjectConfig`, with `FEATURE_MODULES_BASE_NAMESPACE` and `COMPILE_SDK_MINOR` added, so copy over any project-specific constants first. Module scripts can use `ProjectConfig` only when they apply a convention plugin, because it comes from the plugin jar.
4. Add these entries to `gradle/libs.versions.toml` under `[libraries]`. They're only used by build-logic:
   ```toml
   android-gradlePlugin = { group = "com.android.tools.build", name = "gradle", version.ref = "agp" }
   kotlin-gradlePlugin = { group = "org.jetbrains.kotlin", name = "kotlin-gradle-plugin", version.ref = "kotlin" }
   roborazzi-gradlePlugin = { group = "io.github.takahirom.roborazzi", name = "roborazzi-gradle-plugin", version.ref = "roborazzi" }
   room-gradlePlugin = { group = "androidx.room", name = "room-gradle-plugin", version.ref = "room" }
   ```
   Every library a `lib.*` plugin names must also be in the catalog under the same alias (copy them from NNKs Project Template's `libs.versions.toml`); a missing one fails with `Missing '<alias>' in gradle/libs.versions.toml`. Add the `androidx-room` plugin (`{ id = "androidx.room", version.ref = "room" }`) under `[plugins]`, and one version-less entry for each plugin in build-logic:
   ```toml
   # This project's own plugins from build-logic (no version: they come from the included build).
   convention-jvm-library = { id = "convention.jvm.library" }
   convention-android-library = { id = "convention.android.library" }
   convention-implementation = { id = "convention.implementation" }
   convention-android-application = { id = "convention.android.application" }
   convention-android-feature = { id = "convention.android.feature" }
   convention-android-screenshot = { id = "convention.android.screenshot" }
   lib-hilt = { id = "lib.hilt" }
   lib-compose = { id = "lib.compose" }
   lib-room = { id = "lib.room" }
   lib-serialization = { id = "lib.serialization" }
   lib-network = { id = "lib.network" }
   lib-coroutines = { id = "lib.coroutines" }
   lib-navigation = { id = "lib.navigation" }
   lib-lifecycle = { id = "lib.lifecycle" }
   lib-test = { id = "lib.test" }
   ```
   `convention.android.screenshot` also needs the `roborazzi`, `roborazzi-compose`, `roborazzi-compose-preview-scanner-support`, `composable-preview-scanner`, `robolectric`, `junit` and Compose `ui-test-junit4`/`ui-test-manifest` libraries and the `roborazzi` plugin in the catalog (copy them from NNKs Project Template's `libs.versions.toml`). To leave screenshot tests out, delete `AndroidScreenshotConventionPlugin.kt`, its `register("androidScreenshot")` block and the `compileOnly(libs.roborazzi.gradlePlugin)` line from the copied build-logic, otherwise build-logic won't compile.
5. Make sure the root `build.gradle.kts` declares every third-party plugin the conventions apply, using `apply false`: android-application, android-library, jetbrains-kotlin-jvm, kotlin-compose, dagger-hilt-android, kotlin-ksp, kotlinx-serialization, roborazzi and androidx-room. This puts them on the build's classpath, so the conventions can apply them by ID with a single version.
6. Delete the old `module-type-check.gradle.kts` and any `apply(from = ...)` that references it. The rules now run inside every convention plugin.
7. **Convert every module in the same change.** Once `buildSrc` is gone, any module that still uses `ProjectConfig` without a convention plugin fails with `Unresolved reference 'ProjectConfig'`, so a half-converted build doesn't configure. For each module:
   - Replace its `plugins { }` block with one `convention.*` module type and the `lib.*` groups it uses, all with `alias(libs.plugins.…)`.
   - Delete `namespace`, `compileSdk`, `minSdk`, `compileOptions` and `java { }` blocks, `buildFeatures.compose`, and every dependency line a `lib.*` plugin now adds (Hilt, Compose, Room, serialization, coroutines and so on).
   - Keep anything module-specific, such as `buildConfigField`, `buildFeatures.buildConfig` and `proguardFiles`.
8. Fix `R` imports for namespaces that changed (see below), then run `./gradlew assembleDebug`.
9. Optionally, confirm the rules work by temporarily adding a forbidden dependency, such as a domain implementation depending on a data implementation. `./gradlew help` should fail with a `[module-rules]` message.

This setup was verified end to end on a real multi-module app (AGP 9.5.3, Gradle 9.9.2, Kotlin 2.4.21): all 22 modules converted, `assembleDebug` succeeded, and planted violations failed the configuration phase.

## compileSdk

The conventions set `compileSdk { version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR } }` on every Android module. Recent AndroidX releases (for example, Compose BOM 2026.11) refuse to compile against 37.0 and need 37.1 or later. Setting the minor level only in the app isn't enough, because each library module checks its own compileSdk. To bump it, change `ProjectConfig` and nothing else.

## Android Lint and ktlint

- **Lint** is set up by `AndroidLint.kt` in every convention plugin, so it runs in Android and pure Kotlin modules alike: `abortOnError`, `warningsAsErrors`, and `lintConfig` pointing to the root `lint.xml`. The root `lint.xml` sets `GradleDependency`, `NewerVersionAvailable` and `AndroidGradlePluginVersion` to `ignore`, so a new library release can't fail the build. Copy it from `assets/lint.xml`. Run `./gradlew lint`. To adopt lint in an existing project with many findings, add `android { lint { baseline = file("lint-baseline.xml") } }` to the affected modules instead of loosening the conventions.
- **ktlint** isn't part of build-logic. It runs once from the root `build.gradle.kts` through Spotless (`com.diffplug.spotless`), targeting `**/*.kt` and `**/*.kts` with build folders excluded, plus the `io.nlopez.compose.rules:ktlint` rule set. Style comes from `.editorconfig` (`ktlint_code_style = android_studio`, `max_line_length = 120`, `ktlint_function_naming_ignore_when_annotated_with = Composable`). Pick a Compose rules version whose POM depends on the same ktlint version, otherwise every file fails with `NoClassDefFoundError`.
- **Git hooks** live in `.githooks/` (`pre-commit`: `spotlessCheck` when `.kt`/`.kts` files are staged; `pre-push`: `lint`), switched on with `git config core.hooksPath .githooks`. NNKs Project Template has the reference copies.

## Namespace derivation

`ModuleInfo.namespace` builds the namespace from the module path:
- The base is `ProjectConfig.CORE_MODULES_BASE_NAMESPACE` (`com.core`) for `:core:*` and `FEATURE_MODULES_BASE_NAMESPACE` (`com.feature`) for `:features:*`.
- The remaining segments follow, lowercased with hyphens removed. The `api` and `implementation` segments are dropped.
- `.api` is appended for api modules. This only takes effect for Android api modules, because the namespace is read only by `convention.android.library`. JVM api modules (`convention.jvm.library`) have no Android namespace, so they don't need the suffix and never get one. The suffix exists because two Android library modules with the same namespace fail to build: their generated `R` and `BuildConfig` classes collide.
- Converting an api module between JVM and Android changes nothing in its Kotlin code. It only gains or loses a namespace.

An existing module whose namespace changes, such as `:core:architecture:presentation:api` moving from `com.core.architecture.presentation` to `…presentation.api`, needs any `import <namespace>.R` updated. Search for it before converting the module.

The product app has no derived namespace. It sets `namespace` and `applicationId` itself.

## The module rules check

`ModuleRules.kt` registers a lazy callback on every configuration of the module. Each project dependency is checked as it's declared, against the rules in SKILL.md:
- only the app depends on implementation modules
- core never depends on features
- nothing depends on the app
- no dependency goes up a layer (layers are found by a `data`/`domain`/`presentation` segment anywhere in the path, so the check also covers `core:architecture:*`)

A violation fails the configuration phase with a message that names both modules, the configuration, and the fix:

```
[module-rules] ':features:home:domain:implementation' -> ':features:home:data:implementation' (implementation):
Only product app modules may depend on implementation modules. Depend on ':features:home:data:api' instead.
```

The check only reads its own project's configurations, so it works with `org.gradle.configuration-cache=true` and with project isolation. That's an improvement over the old root-level `subprojects { afterEvaluate { } }` script.

## Module build file examples

```kotlin
// features/home/data/api  (pure contracts)
plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.coroutines)
}
dependencies {
    api(projects.core.architecture.data.api)
}
```

```kotlin
// features/home/data/implementation
plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.serialization)
    alias(libs.plugins.lib.room)
    alias(libs.plugins.lib.test)
}
dependencies {
    api(projects.features.home.data.api)
    implementation(projects.core.networkClient.api)
    implementation(projects.core.storage.api)
    implementation(projects.core.multiThreading.api)
    implementation(projects.core.logger)
    testImplementation(projects.core.testUtils)
}
```

```kotlin
// features/home/presentation/api
plugins {
    alias(libs.plugins.convention.android.feature)
}
dependencies {
    api(projects.core.architecture.presentation.api)
    implementation(projects.features.home.domain.api) // same-or-lower layer api: allowed
}
```

```kotlin
// features/home/presentation/implementation
plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.android.screenshot) // every @Preview becomes a screenshot test
    alias(libs.plugins.lib.test)
}
dependencies {
    api(projects.features.home.presentation.api)
    implementation(projects.features.home.domain.api)
    implementation(projects.features.currencyList.presentation.api) // cross-feature, via api
    implementation(projects.core.designSystem)
    implementation(projects.core.logger)
    testImplementation(projects.core.testUtils)
}
```

```kotlin
// product/<name>/app
plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.lib.compose)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.hilt)
    alias(libs.plugins.lib.test)
    alias(libs.plugins.convention.android.screenshot)
}
android {
    namespace = "com.<product>"          // compileSdk/minSdk/targetSdk come from the convention
    defaultConfig {
        applicationId = "com.<product>"
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation(projects.core.multiThreading.implementation)
    implementation(projects.core.networkClient.implementation)
    implementation(projects.core.storage.implementation)
    implementation(projects.features.home.data.implementation)
    implementation(projects.features.home.domain.implementation)
    implementation(projects.features.home.presentation.implementation)
}
```

## Adding a new convention

Add a plugin only when three or more modules repeat the same block. Use `convention.` for a new module type and `lib.` for a new library group. Register it in `build-logic/convention/build.gradle.kts` under `gradlePlugin.plugins`, and add its version-less `[plugins]` entry to the catalog so modules can `alias` it. Every module-type plugin that applies `com.android.*` or `java-library` must call `enforceModuleRules()`. A `lib.*` plugin starts with `requireAndroid(...)` or `requireKotlin(...)`, adds libraries with `addLibs(libConfiguration, ...)`, and never applies a module type itself.
