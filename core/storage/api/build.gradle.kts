plugins {
    id("convention.jvm.library")
}

dependencies {
    api(libs.datastore.core)
    api(libs.room)
    api(libs.coroutines.core)
}
