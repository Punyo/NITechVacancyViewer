package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDateTime

data class EventInfo(
    val start: LocalDateTime?,
    val end: LocalDateTime?,
    val eventDescription: String = "",
)
