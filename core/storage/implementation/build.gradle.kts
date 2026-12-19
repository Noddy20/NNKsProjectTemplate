plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.room)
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
    implementation(projects.core.ktx.androidKtx)
    implementation(projects.core.logger)
    implementation(projects.core.multiThreading.api)

    api(projects.core.storage.api)

    implementation(libs.datastore.preferences)
}
