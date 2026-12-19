import org.gradle.api.JavaVersion

object ProjectConfig {
    const val COMPILE_SDK = 37

    /** Minor API level; some AndroidX releases (e.g. Compose BOM 2026.11) need 37.1+. */
    const val COMPILE_SDK_MINOR = 2
    const val MIN_SDK = 24
    const val TARGET_SDK = 37

    // Android SDK that Robolectric emulates for screenshot tests. Robolectric
    // usually trails the newest SDK; raise this once it supports COMPILE_SDK.
    const val SCREENSHOT_TEST_SDK = 36
    const val IS_MINIFY_ENABLED_FOR_RELEASE = false
    const val ANDROID_TEST_INSTRUMENTATION = "androidx.test.runner.AndroidJUnitRunner"
    val JAVA_KOTLIN_VERSION = JavaVersion.VERSION_11

    const val CORE_MODULES_BASE_NAMESPACE = "com.core"
    const val FEATURE_MODULES_BASE_NAMESPACE = "com.feature"
    const val BASE_URL = "empty"
}
