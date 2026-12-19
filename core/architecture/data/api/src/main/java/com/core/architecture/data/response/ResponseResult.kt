package com.core.architecture.data.response

sealed class ResponseResult<out R> {
    data class Success<R>(val data: R) : ResponseResult<R>()
    data class Failure<R>(val errorResponse: ErrorResponse) : ResponseResult<R>()
}
