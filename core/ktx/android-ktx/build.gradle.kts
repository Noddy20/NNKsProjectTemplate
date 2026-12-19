plugins {
    id("convention.android.library")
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
    implementation(libs.kotlinx.serialization.json)
    implementation(projects.core.networkClient.api)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    api(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
}
