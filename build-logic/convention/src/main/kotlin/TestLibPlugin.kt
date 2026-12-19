import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * lib.test: unit-test libraries (JUnit, Mockito, coroutines-test), plus
 * core-testing and the AndroidX test runner and Espresso in Android modules.
 */
class TestLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireKotlin("lib.test")

            addLibs("testImplementation", "junit", "mockito-core", "mockito-kotlin", "kotlinx-coroutines-test")
            if (isAndroid) {
                addLibs("testImplementation", "arch-core-testing")
                addLibs("androidTestImplementation", "androidx-junit", "androidx-espresso-core")
            }
        }
    }
}
