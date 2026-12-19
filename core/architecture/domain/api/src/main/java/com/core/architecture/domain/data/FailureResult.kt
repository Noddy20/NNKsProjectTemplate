package com.core.architecture.domain.data

sealed interface FailureResult {
    data class ServerError(val title: String, val message: String) : FailureResult
    data object NoDataFound : FailureResult
    data object NoInternet : FailureResult
    data object UnknownError : FailureResult
}
