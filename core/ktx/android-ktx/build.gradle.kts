plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.lib.serialization)
    alias(libs.plugins.lib.lifecycle)
    alias(libs.plugins.lib.navigation)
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
    api(projects.core.ktx.kotlinKtx)
    implementation(projects.core.logger)
    api(libs.androidx.core.ktx)
    implementation(projects.core.networkClient.api)
    api(platform(libs.androidx.compose.bom))
}
