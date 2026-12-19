import java.util.Properties

plugins {
    alias(libs.plugins.convention.implementation)
    alias(libs.plugins.lib.network)
    alias(libs.plugins.lib.coroutines)
}

android {
    val localProperties = Properties()
    val localPropertiesFile = File(rootDir, "secret.properties")
    if (localPropertiesFile.exists() && localPropertiesFile.isFile) {
        localPropertiesFile.inputStream().use {
            localProperties.load(it)
        }
    }

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField(
            "String",
            "BASE_URL",
            "\"" + ProjectConfig.BASE_URL + "\""
        )

        buildConfigField(
            "String",
            "API_KEY",
            "\"" + (localProperties.getProperty("API_KEY") ?: "") + "\""
        )
    }

    buildFeatures {
        buildConfig = true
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
    implementation(projects.core.ktx.kotlinKtx)
    api(projects.core.networkClient.api)
}
