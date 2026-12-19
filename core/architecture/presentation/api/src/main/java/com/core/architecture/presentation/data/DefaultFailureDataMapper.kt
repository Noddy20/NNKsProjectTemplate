package com.core.architecture.presentation.data

import com.core.architecture.domain.data.FailureResult
import com.core.architecture.domain.data.FailureResult.NoDataFound
import com.core.architecture.domain.data.FailureResult.NoInternet
import com.core.architecture.domain.data.FailureResult.ServerError
import com.core.architecture.domain.data.FailureResult.UnknownError
import com.core.architecture.domain.mapper.Mapper
import com.core.architecture.presentation.api.R
import com.core.architecture.presentation.model.FailureData

open class DefaultFailureDataMapper : Mapper<FailureResult, FailureData> {

    override suspend fun invoke(from: FailureResult): FailureData = when (from) {
        is ServerError -> from.mapServerError()
        NoDataFound -> mapNoDataFound()
        NoInternet -> mapNoInternet()
        UnknownError -> mapUnknownError()
    }

    protected open fun ServerError.mapServerError() = FailureData(
        FailureData.FailureResourceId(
            title = R.string.error_server_title,
            message = R.string.error_server_message
        ),
        FailureData.FailureResource(
            title = title,
            message = message
        )
    )

    protected open fun mapNoDataFound() = FailureData(
        failureResourceId = FailureData.FailureResourceId(
            title = R.string.error_no_data_title,
            message = R.string.error_no_data_message
        )
    )

    protected open fun mapNoInternet() = FailureData(
        failureResourceId = FailureData.FailureResourceId(
            title = R.string.error_no_internet_title,
            message = R.string.error_no_internet_message
        )
    )

    protected open fun mapUnknownError() = FailureData(
        failureResourceId = FailureData.FailureResourceId(
            title = R.string.error_unknown_title,
            message = R.string.error_unknown_message
        )
    )
}
