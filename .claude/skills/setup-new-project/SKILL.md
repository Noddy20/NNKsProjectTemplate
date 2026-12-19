---
name: setup-new-project
description: Sets up a new Android project from the NNKs Project Template. Asks for the project name, app display name, application ID, Kotlin package, product module name, theme name, min SDK and API base URL, then runs scripts/setup_project.py to rewrite settings.gradle.kts, the product app module, its packages and folders, the theme and ProjectConfig, builds the result, and then removes itself from the new project. Use this skill whenever the user wants to start, create, bootstrap, initialise or set up a new project or app from this template, or says "use this template", even if they don't mention the template by name.
---

# Set up a new project from NNKs Project Template

This repository is a reusable template. It contains `build-logic` convention plugins, the core modules, one product app module and an empty `features` group. The template's current identity is recorded in `identity.json`, next to this file. `scripts/setup_project.py` replaces that identity everywhere with the new values. Once the new project builds, the script removes this skill from the new project, because it isn't needed after setup. The template keeps its copy.

Module conventions (layers, api/implementation, packages, dependency rules) belong to the `android-modularization` skill. This skill only changes the project's identity, so don't restructure modules here.

## 1. Make sure you're working on a copy

Check where you are before changing anything. Running the setup on the template repository itself would destroy the template.
- If the project root is the template itself (folder `NNKsProjectTemplate` and `identity.json` still says `"gradleName": "NNKsProjectTemplate"`), ask where the new project should live, for example `~/AndroidStudioProjects/<Name>`. Then copy the template there and work on the copy:
  ```bash
  rsync -a --exclude .git --exclude build --exclude .gradle --exclude .kotlin --exclude .idea --exclude local.properties <template>/ <new-root>/
  ```
  The destination must not exist yet. If it does, stop and ask.
- If the user already cloned or copied the template, for example with GitHub's "Use this template", work in that copy.

## 2. Collect the inputs

Read `identity.json` to see the current values. Then ask for the values below, in one message, with suggested defaults the user can accept. Use the AskUserQuestion tool where it fits, and plain questions for free text.

| Input | Example | Rules | Default |
|---|---|---|---|
| Project (Gradle) name | `Pilu` | Letters, digits, `-` or `_`, with no spaces. Spaces turn off Gradle's type-safe `projects.*` accessors, which every module uses. | none: always ask |
| App display name | `Pilu` | Free text, shown as the launcher label | the project name |
| Application ID | `com.pilubox` | Lowercase dotted, at least 2 segments, no Kotlin keywords. **It can't change after the app is published on Play**, so confirm it explicitly. | none: always ask |
| Kotlin package / namespace of the app module | `com.pilubox` | Same rules as the application ID | the application ID |
| Product module name | `pilu` | Lowercase kebab-case. Becomes `product/<name>/app` | the project name, lowercased |
| Theme name | `Pilu` | PascalCase. Becomes `<Name>Theme` and `Theme.<Name>` | the project name |
| Min SDK | `24` | 21–37 | the current value |
| API base URL | `https://api.example.com/` | Used by `core:network-client` as `BuildConfig.BASE_URL` | the current value (`empty`) |
| Start fresh git history? | yes | Deletes `.git` and runs `git init` | yes, for a fresh copy |

Also mention, without blocking on it, that releases are signed and published by `.github/workflows/release.yml` from GitHub secrets (see the README's "Release and Google Play" section), so nothing needs to be set up now. Also mention that `core:network-client` reads `API_KEY` from a git-ignored `secret.properties` file at the project root. If they have a key, they can create that file themselves. Never ask them to paste the key into the chat, and never write it into a tracked file.

## 3. Preview and confirm

Run a dry run and show the identity table it prints:

```bash
python3 <new-root>/.claude/skills/setup-new-project/scripts/setup_project.py --root <new-root> \
  --gradle-name <Name> --display-name "<Display>" --application-id <app.id> \
  [--package <pkg>] [--product <module>] [--theme <Theme>] [--min-sdk <n>] [--base-url <url>] --dry-run
```

Ask the user to confirm, especially the application ID.

## 4. Apply

Run the same command without `--dry-run`, adding `--fresh-git` if the user said yes to fresh history. The script:
- rewrites `rootProject.name` and `product("…")` in `settings.gradle.kts`
- rewrites `namespace` and `applicationId` in the app's `build.gradle.kts`
- rewrites `APPLICATION_ID` in `.github/workflows/release.yml`, which the Google Play upload uses as the package name
- moves `product/<old>` to `product/<new>`, and moves the Kotlin package folders in `main`, `test` and `androidTest`
- rewrites `package` and `import` lines, the theme composable and style names, the `app_name` string and the instrumented-test package assertion
- renames the app's screenshot reference images in `src/test/screenshots/`, whose file names start with the package
- rewrites `MIN_SDK` and `BASE_URL` in `build-logic/.../ProjectConfig.kt`
- turns the template README into a project README on first setup
- updates `identity.json`, then lists any leftover mentions of the old identity
- enables the tracked git hooks with `git config core.hooksPath .githooks` when the project has a git repository: ktlint on commit, Android Lint on push

If the script reports leftovers, look at each one and fix it by hand if it's real.

## 5. Verify

1. Run `./gradlew assembleDebug spotlessCheck lint test -Proborazzi.test.verify=true` in the new project. The setup can change line lengths (longer package or theme names), so if `spotlessCheck` fails, run `./gradlew spotlessApply` and check again.
2. Run `python3 ~/.claude/skills/android-modularization/scripts/check_module_rules.py <new-root>` if that skill is installed.
3. Run `grep -rn "NNKs\|nnks" <new-root> --exclude-dir=build --exclude-dir=.git --exclude-dir=.claude`. The only expected match is the README's "Created from NNKs Project Template" line. On first setup the script turns the template README into a project README.

Fix any failure before going on. If the build fails, keep the setup skill in place so you can rerun the script.

## 6. Remove the setup skill from the new project

Run this only after step 5 passes, and only in the new project:

```bash
python3 <new-root>/.claude/skills/setup-new-project/scripts/setup_project.py --root <new-root> --finalize
```

It deletes `<new-root>/.claude/skills/setup-new-project` (including `identity.json`), removes `.claude/` if that leaves it empty, and drops the setup line from the new project's `CLAUDE.md`. It refuses to run on the template, or on a copy whose identity is still the template's, so the template never loses its skill.

After this, the project has no setup machinery. Renaming it later is a normal refactor: the application ID, the package and `product("…")` in settings.

## 7. Report

Report what changed, the build result and the next steps:
- Open the project in Android Studio.
- Add `secret.properties` if the project needs an API key.
- Add features with the `android-modularization` skill.

Don't commit unless the user asks. If they do, make one initial commit after step 6, so the setup skill never appears in the project's history.

## Notes
- **Core namespaces don't change.** Core modules use the generic `com.core.*` namespaces, and features use `com.feature.*`, on purpose. Only the product app carries the project's own package.
- **The template is only a source.** Never run steps 3–6 on the template repository itself. Improvements to the template, such as new core modules or build-logic changes, are made in the template directly and apply only to projects created afterwards.
