plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly: the real plugin versions come from the root build's
    // `apply false` declarations, so the two never diverge.
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
}

// Each id also has a version-less entry in gradle/libs.versions.toml [plugins], so modules
// apply it type-safely: alias(libs.plugins.lib.room). Add both when you add a plugin.
gradlePlugin {
    plugins {
        // Module types: what a module is
        register("jvmLibrary") {
            id = "convention.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "convention.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("implementation") {
            id = "convention.implementation"
            implementationClass = "ImplementationConventionPlugin"
        }
        register("androidApplication") {
            id = "convention.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidFeature") {
            id = "convention.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidScreenshot") {
            id = "convention.android.screenshot"
            implementationClass = "AndroidScreenshotConventionPlugin"
        }
        // Library groups: what a module uses
        register("libHilt") {
            id = "lib.hilt"
            implementationClass = "HiltLibPlugin"
        }
        register("libCompose") {
            id = "lib.compose"
            implementationClass = "ComposeLibPlugin"
        }
        register("libRoom") {
            id = "lib.room"
            implementationClass = "RoomLibPlugin"
        }
        register("libSerialization") {
            id = "lib.serialization"
            implementationClass = "SerializationLibPlugin"
        }
        register("libNetwork") {
            id = "lib.network"
            implementationClass = "NetworkLibPlugin"
        }
        register("libCoroutines") {
            id = "lib.coroutines"
            implementationClass = "CoroutinesLibPlugin"
        }
        register("libNavigation") {
            id = "lib.navigation"
            implementationClass = "NavigationLibPlugin"
        }
        register("libLifecycle") {
            id = "lib.lifecycle"
            implementationClass = "LifecycleLibPlugin"
        }
        register("libTest") {
            id = "lib.test"
            implementationClass = "TestLibPlugin"
        }
    }
}
