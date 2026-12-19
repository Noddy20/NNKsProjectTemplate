package com.core.architecture.domain.mapper

import com.core.architecture.data.response.ErrorResponse
import com.core.architecture.domain.data.FailureResult
import com.core.ktx.kotlinktx.Empty
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorResponseMapperImplTest {

    private val mapper = ErrorResponseMapperImpl()

    @Test
    fun `should return no data found failure data when no data found error response mapped`() = runBlocking {
        val result = mapper.invoke(ErrorResponse.NoDataFound)

        assertEquals(FailureResult.NoDataFound, result)
    }

    @Test
    fun `should return no internet failure data when no internet error response mapped`() = runBlocking {
        val result = mapper.invoke(ErrorResponse.NoInternet)

        assertEquals(FailureResult.NoInternet, result)
    }

    @Test
    fun `should return unknown failure data when unknown error response mapped`() = runBlocking {
        val result = mapper.invoke(ErrorResponse.UnknownError)

        assertEquals(FailureResult.UnknownError, result)
    }

    @Test
    fun `should return unknown failure data when server error response contains null values`() = runBlocking {
        val result = mapper.invoke(ErrorResponse.ServerError(code = null, description = null))

        assertEquals(FailureResult.UnknownError, result)
    }

    @Test
    fun `should return unknown failure data when server error response contains empty values`() = runBlocking {
        val result = mapper.invoke(
            ErrorResponse.ServerError(
                code = String.Empty,
                description = String.Empty
            )
        )

        assertEquals(FailureResult.UnknownError, result)
    }

    @Test
    fun `should return server failure data when server error response contains values`() = runBlocking {
        val result = mapper.invoke(
            ErrorResponse.ServerError(
                code = "No data!",
                description = "No data found, symbol may be delisted"
            )
        )

        assertEquals(
            FailureResult.ServerError(
                title = "No data!",
                message = "No data found, symbol may be delisted"
            ),
            result
        )
    }
}
