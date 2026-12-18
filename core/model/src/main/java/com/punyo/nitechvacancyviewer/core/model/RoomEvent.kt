package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDateTime

data class RoomEvent(
    val start: LocalDateTime?,
    val end: LocalDateTime?,
    val eventDescription: String = "",
)
