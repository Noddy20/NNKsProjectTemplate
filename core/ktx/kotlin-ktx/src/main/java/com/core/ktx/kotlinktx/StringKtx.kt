package com.core.ktx.kotlinktx

val String.Companion.Empty
    get() = ""

fun String?.toDoubleOrDefault(default: Double) = this?.toDoubleOrNull() ?: default
