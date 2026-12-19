package com.core.architecture.domain.data

sealed class DataResult<out D> {
    data class Success<D>(val data: D) : DataResult<D>()
    data class Failure<D>(val failureResult: FailureResult) : DataResult<D>()
}
