# NNKs Project Template

A reusable starting point for new Android apps: a modular Gradle setup with
convention plugins, shared core modules and one product app. Features are
added per project.

## Start a new project

Never run the setup on this repository itself: always work on a copy. The
setup rewrites the project's identity in place.

**Requirements:** JDK 17+ to start Gradle (it downloads JDK 25 for its daemon if needed), Android SDK with platform 37, Python 3.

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
- Check that the git hooks are on with `git config core.hooksPath`; it should
  print `.githooks`. The setup turns them on when the project has a git
  repository. If you ran `git init` yourself afterwards, run
  `git config core.hooksPath .githooks`.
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
- Every module applies one `convention.*` plugin from `build-logic`, which says what the module is: `jvm.library`, `android.library`, `implementation`, `android.feature` (feature presentation modules) or `android.application`. These set the SDK levels and derive the Android namespace from the module path: `com.core.*` for core and `com.feature.*` for features.
- `lib.*` plugins say what a module uses, and each adds a library group with its setup: `lib.hilt`, `lib.compose`, `lib.room`, `lib.serialization`, `lib.network`, `lib.coroutines`, `lib.navigation`, `lib.lifecycle` and `lib.test`. In an `api` module the libraries are exposed as `api`, elsewhere they're `implementation`.
- Both kinds are applied type-safely from the version catalog:
  ```kotlin
  plugins {
      alias(libs.plugins.convention.implementation)
      alias(libs.plugins.lib.room)
  }
  ```
- The plugins also enforce the dependency rules when Gradle configures the build. Only the app may depend on `:implementation` modules, api modules depend only on api modules at the same or a lower layer, and core never depends on features.
- Shared constants (SDK levels, Java version, base URL) live in `build-logic/convention/src/main/kotlin/ProjectConfig.kt`.

Use the `android-modularization` skill to add features and core modules.

## Code checks

| Check | Run by hand | Runs automatically |
|---|---|---|
| Module dependency rules | any Gradle build | on every build |
| ktlint (through Spotless, with the Compose rules) | `./gradlew spotlessCheck`, fix with `./gradlew spotlessApply` | `pre-commit` hook, when the commit touches `.kt` or `.kts` files |
| Android Lint, warnings count as errors | `./gradlew lint` | `pre-push` hook |
| Compose screenshot tests (Roborazzi) | `./gradlew verifyRoborazziDebug`, re-record with `./gradlew recordRoborazziDebug` | CI Unit tests job |

- ktlint covers every `.kt` and `.kts` file in the repo, `build-logic` included. Its style is set in `.editorconfig` (`android_studio` style, 120 columns, PascalCase allowed for `@Composable` functions).
- Android Lint runs in every module, the pure Kotlin ones too. The convention plugins set it up in `build-logic/.../AndroidLint.kt`, and project-wide severities live in `lint.xml`. The dependency-update checks are off there, because a new library release shouldn't make a push fail.
- **Screenshot tests:** modules that apply `convention.android.screenshot` (the app and `core:design-system` here; add it to feature presentation modules) turn every `@Preview` into a Robolectric screenshot test, with no test code to write. Reference images live in each module's `src/test/screenshots/` and are committed. When CI finds a visual change, it attaches the reference, new and diff images as the `screenshot-diffs` artifact. If the change is intended, run the **Record screenshots** workflow on your branch. Recording on CI avoids font differences between macOS and Linux. Robolectric renders with Android SDK `ProjectConfig.SCREENSHOT_TEST_SDK` (36), because it doesn't support SDK 37 yet.
- The hooks live in `.githooks/`. Turn them on once per clone with `git config core.hooksPath .githooks`. To skip them once, use `git commit --no-verify` or `git push --no-verify`.

## GitHub Actions

| Workflow | Runs | What it does |
|---|---|---|
| `ci.yml` | every push to `main` and every pull request | Validates the Gradle wrapper, then runs four parallel jobs: **ktlint**, **Android Lint**, **Unit tests** (`./gradlew test` including the screenshot tests, with a results table on the run page) and **Build debug**. Configuring the build also enforces the module rules. Failing jobs attach their HTML reports. |
| `record-screenshots.yml` | manually, on a branch | Re-records the screenshot reference images on the CI runner. On `main` it opens a pull request; on any other branch it commits to that branch. Needs **Settings → Actions → General → Allow GitHub Actions to create and approve pull requests** for the pull request. Its commits don't trigger CI, so push again or reopen the pull request to run the checks. |
| `instrumented-tests.yml` | manually, from the Actions tab | Runs `connectedDebugAndroidTest` on an emulator; you pick the API level. Takes 10–15 minutes. |
| `codeql.yml` | pushes and pull requests to `main`, weekly, manually | CodeQL security scan of the Kotlin and Java code; results appear under **Security → Code scanning**. In a private repository it needs GitHub Advanced Security, so it only runs there when the `CODEQL_ENABLED` variable is `true`. |
| `release.yml` | version tags `v*`, manually | Signed release build, GitHub release and optional Google Play upload; see below. |
| `claude-review.yml` | pull requests opened or marked ready; `@claude` comments | Claude reviews the pull request with inline comments, and answers `@claude` requests. Uses your Claude subscription; skips until it's set up, see below. |

CI also catches anything committed or pushed with `--no-verify`. Actions
minutes are free for public repositories; private ones use the account's
monthly allowance.

**Dependabot** (`.github/dependabot.yml`) checks monthly for new versions of
the libraries and plugins in `gradle/libs.versions.toml`, the Gradle wrapper
and the actions, and opens grouped pull requests that CI then checks. Kotlin
and KSP are grouped so they move together. To check right away, open
**Insights → Dependency graph → Dependabot** and click **Check for updates**.

## Release and Google Play

`.github/workflows/release.yml` builds a signed AAB and APK, attaches them to a
GitHub release, and can upload the AAB to Google Play. It runs when you push a
version tag, or by hand from the Actions tab:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

The tag sets `versionName` (`v1.0.0` becomes `1.0.0`). `versionCode` is the
workflow run number plus `VERSION_CODE_OFFSET`. Nothing secret is stored in the
repo: the workflow reads it from GitHub and passes it to Gradle as environment
variables. Without them, a local `./gradlew assembleRelease` still works and
produces an unsigned APK.

### 1. Signing (required)

Create an upload keystore once and keep it safe outside the repo (`*.jks` and
`*.keystore` are git-ignored):

```bash
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
base64 -i upload.jks | pbcopy   # copies the keystore as base64
```

In GitHub, open **Settings → Environments**, create an environment named
`release`, and add these secrets:

| Secret | Value |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | the base64 text copied above |
| `RELEASE_KEYSTORE_PASSWORD` | keystore password |
| `RELEASE_KEY_ALIAS` | key alias, `upload` above |
| `RELEASE_KEY_PASSWORD` | key password |

Repository secrets with the same names also work. An environment lets you add
required reviewers before a release runs. If a secret is missing, the build
job stops and names it.

### 2. Google Play (optional)

The Play job is skipped until you turn it on.

1. Create the app in Play Console and upload its first AAB by hand. Play
   doesn't accept API uploads until the app exists. Turn on Play App Signing.
2. In Google Cloud, create a service account with a JSON key. In Play Console,
   under **Users and permissions**, invite it with release permissions for
   the app.
3. Add the JSON key as the `PLAY_SERVICE_ACCOUNT_JSON` secret in the `release`
   environment.
4. Add these variables under **Settings → Secrets and variables → Actions →
   Variables**:

| Variable | Value | Default |
|---|---|---|
| `PLAY_PUBLISH_ENABLED` | `true` turns the Play upload on | off |
| `PLAY_TRACK` | `internal`, `alpha`, `beta` or `production` | `internal` |
| `PLAY_RELEASE_STATUS` | `completed`, or `draft` while the app is still waiting for its first review | `completed` |
| `VERSION_CODE_OFFSET` | added to the run number, for example the last `versionCode` you uploaded by hand | `0` |

Starting the workflow by hand also lets you pick the track for that run.

## Claude code review

`claude-review.yml` uses a Claude subscription (Pro or higher) instead of an
API key. To turn it on:

1. Install the [Claude GitHub App](https://github.com/apps/claude) on the repository.
2. Run `claude setup-token` locally. It prints a token tied to your subscription.
3. Save it as the repository secret `CLAUDE_CODE_OAUTH_TOKEN` under
   **Settings → Secrets and variables → Actions**. Never commit it.

Claude then reviews each pull request when it's opened or marked ready, and
replies to `@claude ...` comments from people with write access. Drafts and
pull requests from forks are skipped. Reviews count against the subscription's
usage limits, so it doesn't review every push; comment `@claude review` for
another pass. Edit the `prompt` in the workflow to change what it looks for.

## Secrets

`core:network-client` reads `API_KEY` from `secret.properties` in the project
root. That file is git-ignored, so create it locally:

```properties
API_KEY=your-key
```

## License

MIT. See [LICENSE](LICENSE).
