package com.core.architecture.data.response

import kotlinx.serialization.Serializable

sealed interface ErrorResponse {
    @Serializable
    data class ServerError(val code: String?, val description: String?): ErrorResponse {
        fun isErrorDataAvailable(): Boolean {
            return code.isNullOrBlank().not() && description.isNullOrBlank().not()
        }
    }
    data object NoDataFound : ErrorResponse
    data object NoInternet : ErrorResponse
    data object UnknownError : ErrorResponse
}
