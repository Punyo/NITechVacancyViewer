package com.punyo.nitechvacancyviewer.core.model

sealed class NextEventResult {
    data class Known(val minutes: Int) : NextEventResult()
    object Unknown : NextEventResult()
    object None : NextEventResult()
}
