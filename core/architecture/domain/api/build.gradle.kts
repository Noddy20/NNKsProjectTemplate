plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.serialization)
    alias(libs.plugins.lib.test)
}

dependencies {
    api(projects.core.multiThreading.api)
    implementation(projects.core.architecture.data.api)
    implementation(projects.core.ktx.kotlinKtx)
}
