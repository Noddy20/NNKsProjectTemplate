plugins {
    id("convention.jvm.library")
    alias(libs.plugins.kotlinx.serialization)
}

dependencies {
    api(libs.kotlinx.serialization.json)
    api(projects.core.multiThreading.api)
    api(projects.core.ktx.kotlinKtx)
    api(projects.core.networkClient.api)
}
