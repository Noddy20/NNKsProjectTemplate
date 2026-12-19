plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.lib.hilt)
    alias(libs.plugins.lib.compose)
    alias(libs.plugins.lib.navigation)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.serialization)
    alias(libs.plugins.lib.coroutines)
}

android {
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = ProjectConfig.IS_MINIFY_ENABLED_FOR_RELEASE
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    api(projects.core.ktx.androidKtx)
    api(projects.core.logger)
    api(projects.core.multiThreading.api)
    api(projects.core.architecture.domain.api)
}
