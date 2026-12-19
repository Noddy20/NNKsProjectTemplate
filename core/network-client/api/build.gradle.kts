plugins {
    id("convention.jvm.library")
}

dependencies {
    api(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
}
