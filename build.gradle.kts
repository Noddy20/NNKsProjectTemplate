// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.dagger.hilt.android) apply false
    alias(libs.plugins.kotlin.ksp) apply false
    alias(libs.plugins.kotlinx.serialization) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.spotless)
}

// ktlint for every Kotlin and Gradle Kotlin DSL file in the repo, build-logic included.
// Rules come from .editorconfig. Check: ./gradlew spotlessCheck, fix: ./gradlew spotlessApply
spotless {
    val ktlintVersion = libs.versions.ktlint.get()
    val excluded = listOf("**/build/**", "**/.gradle/**", "**/.kotlin/**")
    kotlin {
        target("**/*.kt")
        targetExclude(excluded)
        ktlint(ktlintVersion).customRuleSets(listOf(libs.compose.rules.ktlint.get().toString()))
    }
    kotlinGradle {
        target("**/*.kts")
        targetExclude(excluded)
        ktlint(ktlintVersion)
    }
}
