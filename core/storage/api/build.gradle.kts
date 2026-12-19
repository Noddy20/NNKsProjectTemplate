plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.coroutines)
}

dependencies {
    api(libs.datastore.core)
    api(libs.room)
}
