import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Android Lint settings shared by every module. Lint fails the build on any
 * error or warning; project-wide severities live in the root lint.xml.
 * Run with ./gradlew lint (all modules) or :<module>:lint.
 */
internal fun Project.configureLint(lint: Lint) {
    lint.apply {
        abortOnError = true
        warningsAsErrors = true
        checkReleaseBuilds = false
        lintConfig = isolated.rootProject.projectDirectory.file("lint.xml").asFile
        // To adopt lint in a module with existing issues, add a baseline there:
        // android { lint { baseline = file("lint-baseline.xml") } }
    }
}
