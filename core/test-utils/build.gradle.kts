plugins {
    alias(libs.plugins.convention.android.library)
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
    api(projects.core.multiThreading.api)
    api(projects.core.ktx.kotlinKtx)

    api(libs.kotlinx.serialization.json)
    api(libs.junit)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui.test.junit4)
    api(libs.mockito.core)
    api(libs.mockito.kotlin)
    api(libs.kotlinx.coroutines.test)
    api(libs.arch.core.testing)
    api(libs.androidx.core.ktx)
}
