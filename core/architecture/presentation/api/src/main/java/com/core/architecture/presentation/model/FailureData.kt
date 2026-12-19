package com.core.architecture.presentation.model

import androidx.annotation.StringRes

typealias FailureTitle = String
typealias FailureMessage = String
typealias FailureTitleId = Int
typealias FailureMessageId = Int

data class FailureData(
    val failureResourceId: FailureResourceId,
    val failureResource: FailureResource? = null
) {
    data class FailureResourceId(
        @StringRes val title: FailureTitleId,
        @StringRes val message: FailureMessageId
    )

    data class FailureResource(
        val title: FailureTitle,
        val message: FailureMessage
    )
}
