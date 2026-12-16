package com.punyo.nitechvacancyviewer.application.enums

sealed interface FetchRoomsResult {
    data object Success : FetchRoomsResult

    data class Failure(
        val reason: FetchFailureReason,
    ) : FetchRoomsResult
}

sealed interface FetchFailureReason {
    data object NetworkUnavailable : FetchFailureReason

    data class HttpError(
        val statusCode: Int,
    ) : FetchFailureReason

    data object LayoutChanged : FetchFailureReason
}
