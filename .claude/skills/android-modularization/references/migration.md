# Modularizing an existing app

The goal is to reach the target structure in small steps, keeping the app building and running after each one. Don't move everything at once. A broken build that spans twenty modules is far harder to fix than twenty small moves.

## 0. Survey first

Before you move any code, map what's there and share the plan with the user:
- Read `settings.gradle.kts`, every `build.gradle.kts` and the package tree of the app module.
- Group the code into three buckets:
  - **Core:** feature-agnostic code, such as networking setup, the database and preferences, dispatchers, logging, extensions, theme/design system, base classes and test helpers.
  - **Features:** user-facing flows, usually one per screen group or package.
  - **Product:** the Application class, the main activity, the navigation host and app-level DI.
- For each feature, list its data, domain and presentation classes, and note where today's code mixes layers, such as a ViewModel calling Retrofit directly.
- Note the cross-feature references. Each one becomes an api dependency, and each must point at the same layer or a lower one. If feature A's domain needs feature B's presentation, that's a design problem: raise it rather than encoding it.

## 1. Build infrastructure

1. Add `build-logic/` (see `convention-plugins.md`) and the settings DSL (see `settings-dsl.md`).
2. Move the existing app to `product/<name>/app`, and switch it to `convention.android.application`.
3. Build. Nothing has been extracted yet, so this step only proves the plumbing works.

## 2. Core, bottom-up

Extract the modules that depend on nothing else first. A typical order:
1. `core:ktx:*` and `core:logger`
2. `core:multi-threading`
3. `core:architecture:*`
4. `core:network-client` and `core:storage`
5. `core:design-system`
6. `core:test-utils`

For each module:
1. Create it, then move the files and change their packages to `com.core.<module>`.
2. In split modules, extract an interface into `:api`, keep the implementation `internal` in `:implementation`, and bind it in a `SingletonComponent` Hilt module.
3. Make the app depend on the new module, and depend on its `:implementation` for split modules.
4. Build.

## 3. One feature at a time, data upward

For each feature:
1. **data:** move repositories, services, DAOs and entities. Put interfaces in `:api` and `internal` implementations plus the Hilt module in `:implementation`. Build.
2. **domain:** if the existing code has no use cases, create them now, even thin ones that delegate to the repository, because the presentation layer must not see data-layer types. Build.
3. **presentation:** move the screens and ViewModels. Expose a route in `:api` and contribute an `internal` navigator. Point the ViewModels at use-case interfaces. Build.
4. Add the three `:implementation` modules to the app, and remove the old code from the app.
5. Run the feature's tests, plus `scripts/check_module_rules.py`.

Do the feature with the fewest inbound references first. Its api modules can't depend on features that haven't been extracted yet, and the app module can't be depended on. So while a dependency target still lives in the app, move the shared contract into an `:api` module before going on.

## 4. Finish

- Delete empty packages from the app. The app should hold only the Application class, the host activity, the navigation host and the theme wiring.
- Delete `buildSrc/` and any old `module-type-check.gradle.kts`.
- Run the checker and the full build, and update the project README's module section.

## Common traps

- **Resource references:** moving a class that uses `R.string.x` means the resource moves with it, and its import becomes the new module's namespace `R`. Shared strings and drawables belong in `core:design-system`.
- **Hilt entry points:** `@HiltAndroidApp` and `@AndroidEntryPoint` stay in the app or the feature's presentation implementation. Hilt modules in library modules are picked up automatically once the app depends on those modules.
- **Making things public to fix a compile error:** if another module needs a type that's internal to an implementation, the fix is to move a contract to `:api`, not to drop `internal`.
- **Circular needs between two features:** move the shared contract down a layer, or into a core module.
