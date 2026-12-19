plugins {
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.lib.serialization)
}

dependencies {
    api(projects.core.multiThreading.api)
    api(projects.core.ktx.kotlinKtx)
    api(projects.core.networkClient.api)
}
