# NNKs Project Template

A reusable starting point for new Android apps: a modular Gradle setup with
convention plugins, shared core modules and one product app. Features are
added per project.

## Start a new project

Never run the setup on this repository itself: always work on a copy. The
setup rewrites the project's identity in place.

**Requirements:** JDK 17+, Android SDK with platform 37, Python 3.

### Option A: with Claude Code (recommended)

1. Open this folder in Claude Code.
2. Say *"set up a new project from this template"*.
3. Answer the questions: project name, app display name, application ID,
   package, product module name, theme name, min SDK, API base URL, and
   whether to start a fresh git history.
4. Check the preview and confirm. The application ID can't change once the app
   is published on Play.

Claude copies the template to a new folder and applies the values. It then
builds the project, checks the module rules, and removes the setup skill from
the new project.

### Option B: by hand

1. **Copy the template** to a folder that doesn't exist yet:

   ```bash
   rsync -a --exclude .git --exclude build --exclude .gradle --exclude .kotlin \
     --exclude .idea --exclude local.properties ./ ../MyApp/
   ```

   If you used GitHub's *Use this template* and cloned the result, skip this
   step and use the clone's folder as `--root`.

2. **Preview** the changes:

   ```bash
   python3 ../MyApp/.claude/skills/setup-new-project/scripts/setup_project.py \
     --root ../MyApp --gradle-name MyApp --application-id com.example.myapp --dry-run
   ```

3. **Apply** by running the same command without `--dry-run`. Add
   `--fresh-git` to replace the git history with a new `git init`.

4. **Build** and check for leftovers:

   ```bash
   (cd ../MyApp && ./gradlew assembleDebug)
   grep -rn "NNKs\|nnks" ../MyApp --exclude-dir=build --exclude-dir=.git --exclude-dir=.claude
   ```

   The only expected match is the README's "Created from NNKs Project
   Template" line.

5. **Remove the setup skill** from the new project once it builds:

   ```bash
   python3 ../MyApp/.claude/skills/setup-new-project/scripts/setup_project.py \
     --root ../MyApp --finalize
   ```

#### Setup options

| Option | Example | Default |
|---|---|---|
| `--gradle-name` | `MyApp` (no spaces) | required |
| `--application-id` | `com.example.myapp` | required |
| `--display-name` | `"My App"` (launcher label) | the Gradle name |
| `--package` | `com.example.myapp` | the application ID |
| `--product` | `my-app`, giving `product/my-app/app` | the Gradle name, lowercased |
| `--theme` | `MyApp`, giving `MyAppTheme` and `Theme.MyApp` | the Gradle name |
| `--min-sdk` | `26` | `24` |
| `--base-url` | `https://api.example.com/` | `empty` |
| `--fresh-git` | | off |
| `--dry-run` | | off |

### After setup

- Open the new folder in Android Studio and let it sync.
- Create `secret.properties` if the app needs an API key (see
  [Secrets](#secrets)).
- The new project includes this template's MIT `LICENSE`. Replace it or
  delete it if the new app isn't open source.
- Add features with the `android-modularization` skill, then make the first
  commit.

## Structure

```
build-logic/            convention plugins (SDK levels, namespaces, Hilt, Compose, module rules)
product/template/app/   the application module (renamed per project)
core/
  architecture/{data,domain,presentation}/api
  ktx/{kotlin-ktx,android-ktx}
  logger, date-time-utils, design-system, test-utils
  multi-threading/{api,implementation}
  network-client/{api,implementation}
  storage/{api,implementation}
features/               empty, add features per project
```

- Modules are declared with the `modules { }` DSL in `settings.gradle.kts`.
- Every module applies a `convention.*` plugin from `build-logic`. The plugins set the SDK levels and derive the Android namespace from the module path: `com.core.*` for core and `com.feature.*` for features.
- The plugins also enforce the dependency rules when Gradle configures the build. Only the app may depend on `:implementation` modules, api modules depend only on api modules at the same or a lower layer, and core never depends on features.
- Shared constants (SDK levels, Java version, base URL) live in `build-logic/convention/src/main/kotlin/ProjectConfig.kt`.

Use the `android-modularization` skill to add features and core modules.

## Secrets

`core:network-client` reads `API_KEY` from `secret.properties` in the project
root. That file is git-ignored, so create it locally:

```properties
API_KEY=your-key
```

## License

MIT. See [LICENSE](LICENSE).
