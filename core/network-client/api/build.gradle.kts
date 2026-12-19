plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.serialization)
}

dependencies {
    api(libs.retrofit)
}
