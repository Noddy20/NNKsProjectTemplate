plugins {
    id("convention.android.application")
    id("convention.android.compose")
    id("convention.android.screenshot")
}

// Release signing and versioning come from environment variables, which
// .github/workflows/release.yml sets from the repository's secrets. Without
// RELEASE_KEYSTORE_PATH the release build is left unsigned.
fun env(name: String): String? = providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }

fun requireEnv(name: String): String = env(name) ?: error("$name must be set when RELEASE_KEYSTORE_PATH is set")

val releaseKeystorePath = env("RELEASE_KEYSTORE_PATH")

android {
    // compileSdk, minSdk, targetSdk and compileOptions come from convention.android.application
    namespace = "com.nnks.template"

    defaultConfig {
        applicationId = "com.nnks.template"
        versionCode = env("VERSION_CODE")?.toInt() ?: 1
        versionName = env("VERSION_NAME") ?: "1.0"
    }

    signingConfigs {
        if (releaseKeystorePath != null) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = requireEnv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = requireEnv("RELEASE_KEY_ALIAS")
                keyPassword = requireEnv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (releaseKeystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
