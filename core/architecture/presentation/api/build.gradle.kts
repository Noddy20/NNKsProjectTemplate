plugins {
    id("convention.android.library")
    id("convention.hilt")
    id("convention.android.compose")
    alias(libs.plugins.kotlinx.serialization)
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
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(projects.core.ktx.androidKtx)
    api(projects.core.logger)
    api(projects.core.multiThreading.api)
    api(projects.core.architecture.domain.api)

    implementation(libs.androidx.activity.compose)
    api(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(libs.coroutines.android)
    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.android.compiler)

    api(libs.kotlinx.serialization.json)

    api(libs.androidx.lifecycle.runtime.ktx)
    api(libs.lifecycle.viewmodel.ktx)
}
