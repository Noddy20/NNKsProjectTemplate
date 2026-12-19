# NNKs Project Template

- To start a new project from this template, use the `setup-new-project` project skill. Never run its setup script against the template repository itself.
- For anything about modules (adding features or core modules, build files, settings entries, dependencies), follow the `android-modularization` skill. Don't hand-write `namespace`, SDK levels or Hilt/KSP wiring in module build files, because the `build-logic` convention plugins provide them.
- Build with `./gradlew assembleDebug`. A `[module-rules]` failure means a dependency breaks the module rules, so fix the dependency rather than the check.
- Module build files apply one `convention.*` module type, then the `lib.*` groups they use, always with `alias(libs.plugins.…)`. Don't add a library a `lib.*` plugin already adds. A new plugin needs both its registration in `build-logic/convention/build.gradle.kts` and a version-less `[plugins]` entry in `gradle/libs.versions.toml`.
- Before committing, run `./gradlew spotlessApply` and make sure `./gradlew spotlessCheck lint` passes; the git hooks run the same checks. Fix lint findings in code instead of suppressing them or adding a baseline, unless the user agrees.
- Every `@Preview` in a module with `convention.android.screenshot` is a screenshot test. After adding or changing a preview, run `./gradlew recordRoborazziDebug` and commit the images under `src/test/screenshots/`; CI fails on images that are missing or different. Never re-record just to make a failing check pass without looking at the diff.
