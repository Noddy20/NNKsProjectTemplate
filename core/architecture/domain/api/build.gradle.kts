plugins {
    id("convention.jvm.library")
    alias(libs.plugins.kotlinx.serialization)
}

dependencies {
    api(projects.core.multiThreading.api)
    api(libs.kotlinx.serialization.json)
    implementation(projects.core.architecture.data.api)
    implementation(projects.core.ktx.kotlinKtx)
    testImplementation(libs.junit)
}
