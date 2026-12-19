package com.core.architecture.domain.mapper

import com.core.architecture.data.response.ErrorResponse
import com.core.architecture.domain.data.FailureResult

interface ErrorResponseMapper : Mapper<ErrorResponse, FailureResult> {
    companion object {
        fun getMapper(): ErrorResponseMapper = ErrorResponseMapperImpl()
    }
}

internal class ErrorResponseMapperImpl : ErrorResponseMapper {

    override suspend fun invoke(from: ErrorResponse): FailureResult = when (from) {
        ErrorResponse.NoDataFound -> FailureResult.NoDataFound

        ErrorResponse.NoInternet -> FailureResult.NoInternet

        is ErrorResponse.ServerError -> {
            val (code, description) = from
            if (code.isNullOrBlank() || description.isNullOrBlank()) {
                FailureResult.UnknownError
            } else {
                FailureResult.ServerError(title = code, message = description)
            }
        }

        ErrorResponse.UnknownError -> FailureResult.UnknownError
    }
}
