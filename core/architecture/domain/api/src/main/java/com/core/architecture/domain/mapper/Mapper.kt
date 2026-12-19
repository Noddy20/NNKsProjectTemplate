package com.core.architecture.domain.mapper

interface Mapper<F, T> {
    suspend operator fun invoke(from: F): T
}
